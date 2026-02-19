package de.tum.cit.fop.maze.objects.dynamicObjects.mobs;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import de.tum.cit.fop.maze.map.Level;
import de.tum.cit.fop.maze.objects.dynamicObjects.GameEntity;
import de.tum.cit.fop.maze.objects.dynamicObjects.CharacterAnimation;
import de.tum.cit.fop.maze.objects.dynamicObjects.mobs.states.*;
import de.tum.cit.fop.maze.utils.PathFinder;
import de.tum.cit.fop.maze.utils.RaycastUtils;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.Player;
import de.tum.cit.fop.maze.utils.GameConfig;
import de.tum.cit.fop.maze.utils.TileCollider;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents an enemy entity in the game.
 * Handles the enemy's logic, including movement, collision detection,
 * State management (Patrol, Chase, Dead, Search), loading assets, rendering.
 *
 * @author Andrii Synelnyk
 */
public class Enemy implements GameEntity {
    private static final float KNOCKBACK_FORCE = 7.0f; // Power of knockback
    private static final float Drag = 10.0f; //Force that resists motion

    private final TileCollider tileCollider;
    private final EnemyStats enemyStats; // Enemy stats
    private final Vector2 originalSpawnPos; // Original base position (for revival)

    private EnemyState currentState; // In what state enemy currently is : patrol, chase, search, dead
    private boolean lootDropped = false; // To know if enemy has already dropped a loot when it died.

    private CharacterAnimation animator; // A class that use an array of textureRegion to change textures. Used for animation.

    private Vector2 pos; // Current position of the enemy
    private Vector2 basePos; // Current base position (changes if the enemy finds a new location)
    private Vector2 vel; // Velocity vector
    private Vector2 lastPos; //  Position of an enemy at last check

    private Vector2 lastSeenPlayer; // Player's latest coordinates
    private List<Vector2> path; // Path for patrolling / bypath
    private boolean usingPath = false; // Are we currently bypassing an obstacle

    private Rectangle hitbox; // The size of an enemy hitbox, that is used for collision, pathfinding and other stuff.

    private float timer = 0.0f; // Timer for patrol, search and death
    private float stuckTimer = 0.0f; // Check interval timer
    private float knockbackTimer = 0.0f; // Time, during which enemy doesn't control itself
    private float attackTimer = 0.0f; // Timer for attack CD
    private float damageTimer = 0.0f; // Timer for showing thar enemy was hit

    /*
     * These booleans are used for a console command.
     * If it's true then cheat is used.
     * If it's false then the game is normal.
     */
    private boolean showVisionRadius = false; // It shows enemy's detection radius of a pleyer.
    private boolean showHitbox = false; // Show hitbox of an enemy
    private static Texture visionRadiusTexture; // It is texture that we use for drawing vision radius of an enemy
    private static Texture hitboxTexture; // It is texture that we use for drawing hitbox of an enemy

    /**
     * Constructs a new Enemy object at the specified position.
     * Initializes the enemy's stats, position, hitbox, textures that used for commands and declare new variables.
     * Sets the initial state to {@link PatrolState}.
     *
     * @param x the initial x-coordinate of the enemy
     * @param y the initial y-coordinate of the enemy
     */
    public Enemy(float x, float y) {
        this.enemyStats = new EnemyStats();
        this.originalSpawnPos = new Vector2(x, y);

        this.pos = new Vector2(x, y);
        this.basePos = new Vector2(x, y);
        this.vel = new Vector2(0, 0);
        this.lastPos = new Vector2(x, y);

        path = new ArrayList<>();

        // Small hitbox for legs
        this.hitbox = new Rectangle(x + GameConfig.ENEMY_HITBOX_OFFSET_X, y + GameConfig.ENEMY_HITBOX_OFFSET_Y, GameConfig.ENEMY_HITBOX_WIDTH, GameConfig.ENEMY_HITBOX_HEIGHT);

        this.tileCollider = new TileCollider();

        Pixmap pixmap; // Used it fow drawing different shapes

        // Create a circle for vision radius (donut)
        int size = 512;
        pixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        pixmap.setBlending(Pixmap.Blending.None);
        pixmap.setColor(Color.WHITE);
        pixmap.fillCircle(size / 2, size / 2, size / 2); // Whole circle
        pixmap.setColor(Color.CLEAR);
        int borderThickness = 4;
        pixmap.fillCircle(size / 2, size / 2, (size / 2) - borderThickness); // Delete inner circle with little bit smaller radius, so we would have a donut
        visionRadiusTexture = new Texture(pixmap);
        visionRadiusTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pixmap.dispose();

        // A white pixel that we use to draw an enemy hitbox
        pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        hitboxTexture = new Texture(pixmap);
        pixmap.dispose();

        // Start in Patrol
        changeState(new PatrolState());
    }

    /**
     * Updates the enemy's logic, including movement, state, and collision.
     * This method is called every frame. It updates timers, handles knockback physics,
     * delegates logic to the current state, checks for player attacks, and resolves collisions with the level.
     *
     * @param entities A list of game entities (unused here)
     * @param level    The current game level used for collision and player finding
     * @param dt       The time delta between frames
     */
    @Override
    public void update(List<GameEntity> entities, Level level, float dt) {
        updateTimers(dt);

        hitbox.setPosition(pos.x + GameConfig.ENEMY_HITBOX_OFFSET_X, pos.y + GameConfig.ENEMY_HITBOX_OFFSET_Y);

        // Pushes the enemy out of the wall immediately if it spawned inside or got stuck
        // tileCollider.resolve(level, hitbox, pos, vel);

        Player player = level.findPlayer();
        if (player == null)
            return;

        if (player.isPlayerIgnored() && currentState instanceof ChaseState) {
            returnToPatrol();
        }

        if (knockbackTimer > 0) {
            /* Plan A:
             * The enemy was pushed. He flies by inertia.
             * We do not zero the speed, but on the contrary - we gradually reduce it (use friction)
            */
            vel.scl((float) Math.exp(-Drag * dt));
        } else {
            /* Plan B:
             * Enemy controls itself.
             * Reset speed before AI calculation
            */
            vel.set(0, 0);

            // Enemy state logic
            if (currentState != null) {
                currentState.update(this, level, player, dt);
            }
        }
        if (currentState instanceof ChaseState) {
            tryHitPlayer(player);
        }

        float desiredSpeed = vel.len();

        // Wall sliding if it hit the angle
        Vector2 stepX = new Vector2(vel.x * dt, 0);
        tileCollider.resolve(level, hitbox, pos, stepX);
        Vector2 stepY = new Vector2(0, vel.y * dt);
        tileCollider.resolve(level, hitbox, pos, stepY);

        if (stepX.x == 0 && vel.x != 0) vel.x = 0;
        if (stepY.y == 0 && vel.y != 0) vel.y = 0;

        if (vel.len() > 0 && vel.len() < desiredSpeed) {
            vel.setLength(desiredSpeed);
        }
    }

    /**
     * Updates internal timers for attack, damage, and knockback.
     * @param dt The time delta to decrease the timers by
     */
    private void updateTimers(float dt) {
        if (attackTimer > 0) {
            attackTimer -= dt;
        }

        if (damageTimer > 0) {
            damageTimer -= dt;
        }

        if (knockbackTimer > 0) {
            knockbackTimer -= dt;
        }
    }


    /**
     * Attempts to deal damage to the player.
     * Checks for collision between the enemy and player hitboxes. If overlapping and attack cooldown is ready,
     * applies damage to the player and pushes the enemy back slightly.
     * If cheat command is on, then we ignore player and don't damage him.
     *
     * @param player The player entity to attack
     */
    private void tryHitPlayer(Player player) {
        if (player.isPlayerIgnored()) { // Ignore player when command is on
            return;
        }

        if (!hitbox.overlaps(player.getHitbox()))
            return;
        if (hitbox.overlaps(player.getHitbox())) {
            if (attackTimer <= 0) {
                player.damage(enemyStats.damage);
                attackTimer = enemyStats.attackCooldown; // Make CD
                Gdx.app.log("Enemy", "Enemy hit player!");
            }

            // Small push
            Vector2 knockback = pos.cpy().sub(player.getHitbox().x, player.getHitbox().y).nor().scl(2.5f);
            vel.add(knockback);
        }
    }

    /**
     * Applies damage to the enemy from the player.
     * Calculates knockback direction, reduces health, and transitions to {@link DeadState} if health reaches zero.
     * Also updates the player's kill count.
     *
     * @param player The player entity dealing the damage
     */
    public void damage(Player player) {
        if (damageTimer <= 0) {
            enemyStats.currentHealth -= player.getPlayerStats().damage;
            damageTimer = 0.3f;

            Vector2 knockbackDir = new Vector2(pos).sub(player.getPos()).nor();
            vel.set(knockbackDir).scl(KNOCKBACK_FORCE);
            knockbackTimer = 0.3f;

            if (enemyStats.currentHealth <= 0) {
                player.getPlayerStats().killCount += 1;
                // Change state of the enemy to dead
                changeState(new DeadState());
            }
        }
    }

    /**
     * Renders the enemy sprite and debug visuals.
     * Draws the enemy's animation frame based on velocity and it's Health bar in percentage of maximum HP.
     * Also draws visual indicators for damage (red tint), vision radius (if enabled),
     * patrol radius (if enabled), baseHitbox (if enabled) and hitboxes (if enabled).
     *
     * @param spriteBatch The SpriteBatch used for drawing
     * @param dt          The time delta used for animation state time
     */
    @Override
    public void render(SpriteBatch spriteBatch, float dt) {
        if (currentState instanceof DeadState)
            return;

        // Draw enemy
        TextureRegion frame = animator.getFrame(vel, dt);
        /*
         * Colors, Enemy under effects.
         * Red color component (0.0 to 1.0).
         * Green color component.
         * Blue color component.
         * Alpha value (Transparency: 1 = Opaque, 0 = Invisible).
         * If Red = Green = Blue = 1.0f, then it's white, so color is the same
         */
        float red = 1f;
        float green = 1f;
        float blue = 1f;
        float alpha = 0.5f;

        if (damageTimer > 0) { // When enemy was hit by player
            red = 1f;
            green = 0.7f;
            blue = 0.7f; // Slightly Red
        }
        spriteBatch.setColor(red, green, blue, alpha);
        spriteBatch.draw(frame, pos.x, pos.y, 1, 1);

        // Draw HP bar
        if (enemyStats.currentHealth < enemyStats.maxHealth) {
            float hpPercentage = (float) enemyStats.currentHealth / enemyStats.maxHealth;

            float width = GameConfig.ENEMY_HITBOX_WIDTH;
            float height = 0.1f;
            float xOffset = pos.x + (1.0f - width) / 2f;
            float yOffset = pos.y + 1.1f;

            spriteBatch.setColor(0f, 0f, 0f, 0.5f); // Black Background
            spriteBatch.draw(hitboxTexture, xOffset, yOffset, width, height);
            spriteBatch.setColor(1f, 0f, 0f, 0.7f); // Red hp Bar
            spriteBatch.draw(hitboxTexture, xOffset, yOffset, width * hpPercentage, height);
        }

        // Draw vision radius of enemy
        if (showVisionRadius) {
            spriteBatch.setColor(1f, 1f, 0f, 0.5f); // Yellow

            float r = enemyStats.visionRadius; // Radius of cycle
            float diameter = enemyStats.visionRadius * 2; // Diameter of cycle
            float centerX = hitbox.x + (hitbox.width / 2); // Center by X coordinate
            float centerY = hitbox.y + (hitbox.height / 2); // Center by Y coordinate

            spriteBatch.draw(visionRadiusTexture, centerX + (hitbox.width / 2) -  r, centerY -  r, diameter, diameter);
        }

        // Draw hitbox
        if (showHitbox) {
            spriteBatch.setColor(0f, 1f, 0f, 0.5f); // Green
            spriteBatch.draw(hitboxTexture, basePos.x, basePos.y, 1, 1); // Base hitbox

            float r = enemyStats.patrolRadius;
            float diameter = r * 2;
            float centerX = basePos.x + 0.5f; // Center by X coordinate
            float centerY = basePos.y + 0.5f; // Center by Y coordinate
            spriteBatch.draw(visionRadiusTexture, centerX - r, centerY - r, diameter, diameter); // Patrol radius

            spriteBatch.setColor(1f, 0f, 0f, 0.5f); // Red
            spriteBatch.draw(hitboxTexture, hitbox.x, hitbox.y, hitbox.width, hitbox.height); // Enemy collision hitbox
        }
        spriteBatch.setColor(Color.WHITE);
    }

    /**
     * Loads the visual assets for the enemy.
     * @param assetManager The AssetManager used to retrieve the textures
     */
    @Override public void loadAssets(AssetManager assetManager) {
        Texture enemyTexture = assetManager.get(GameConfig.FILE_MOBS);
        enemyTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        this.animator = new CharacterAnimation(enemyTexture, 0, 0, 16, 16, 0.2f);

    }

    /**
     * Gets the collision hitbox of the enemy.
     * If the enemy is in the DeadState, returns a hitbox far off-screen to prevent collisions.
     *
     * @return the rectangle representing the enemy's hitbox
     */
    @Override public Rectangle getHitbox() {
        //If dead, remove the hitbox far away
        if (currentState instanceof DeadState)
            return new Rectangle(-1000, -1000, 0, 0);
        return hitbox;
    }

    // ----- Helpers for States -----
    /**
     * Changes the current state of the enemy.
     * Exits the current state and enters the new state.*
     *
     * @param newState the new state to transition to
     */
    public void changeState(EnemyState newState) {
        if (currentState != null) {
            currentState.exit(this);
        }
        currentState = newState;
        currentState.enter(this);
    }

    /**
     * Checks if the enemy is stuck.
     * Determines if the enemy has moved significantly in the last 0.2 seconds.
     *
     * @param dt The time delta
     * @return true if the distance moved is less than 0.05, indicating the enemy is stuck
     */
    public boolean checkIfStuck(float dt) {
        stuckTimer -= dt;
        if (stuckTimer <= 0) {
            stuckTimer = 0.2f;
            float distMoved = pos.dst(lastPos);
            lastPos.set(pos);
            return distMoved < 0.05f;
        }
        return false;
    }

    /**
     * Returns the enemy to the patrol state.
     * Resets the base position to the current position and clears the last seen player location.
     */
    public void returnToPatrol() {
        basePos.set(pos);
        lastSeenPlayer = null;
        changeState(new PatrolState());
    }

    /**
     * Calculates a path to a specific target location using helper class {@link PathFinder}.
     *
     * @param level  The current level used for pathfinding
     * @param target The target coordinates
     */
    public void calculatePathTo(Level level, Vector2 target) {
        Vector2 center = new Vector2();
        hitbox.getCenter(center);
        path = PathFinder.findPath(level, center, target);
    }

    /**
     * Moves the enemy along the calculated path.
     * Moves towards the next node in the path list and removes the node when reached.
     *
     * @param speed The movement speed
     */
    public void moveAlongPath(float speed) {
        if (path == null || path.isEmpty()) {
            return;
        }

        Vector2 target = path.get(0);
        Vector2 dir = target.cpy().sub(pos).nor();
        vel.set(dir).scl(speed);

        if (pos.dst(target) < 0.3f) {
            path.remove(0);
        }
    }

    /**
     * Checks if the enemy can see the player.
     * Verifies if the player is within the vision radius and if there is a clear line of sight
     * to the player's hitbox.
     *
     * @param level  The current level used for raycasting
     * @param player The player to check visibility for
     * @return true if the player is visible, false otherwise
     */
    public boolean canSeePlayer(Level level, Player player) {
        if (player.isPlayerIgnored()) { // Ignore player when command is on
            return false;
        }

        if (pos.dst(player.getHitbox().x, player.getHitbox().y) > enemyStats.visionRadius) {
            return false;
        }

        Vector2 enemyCenter = new Vector2();
        this.hitbox.getCenter(enemyCenter);

        // throw a line between a center of an enemy and player hitbox
        return RaycastUtils.hasLineOfSightToHitbox(level,enemyCenter,player.getHitbox());
    }
    // ----- END -----

    // Getters and Setters
    public EnemyStats getEnemyStats() {
        return enemyStats;
    }
    
    public Vector2 getOriginalSpawnPos() {
        return originalSpawnPos;
    }

    public EnemyState getCurrentState() {
        return currentState;
    }

    public boolean isLootDropped() {
        return lootDropped;
    }

    public Vector2 getPos() {
        return pos;
    }

    public Vector2 getBasePos() {
        return basePos;
    }

    public Vector2 getVel() {
        return vel;
    }

    public Vector2 getLastPos() {
        return lastPos;
    }

    public Vector2 getLastSeenPlayer() {
        return lastSeenPlayer;
    }

    public List<Vector2> getPath() {
        return path;
    }

    public boolean isUsingPath() {
        return usingPath;
    }

    public float getTimer() {
        return timer;
    }

    public float getStuckTimer() {
        return stuckTimer;
    }

    public float getKnockbackTimer() {
        return knockbackTimer;
    }

    public float getAttackTimer() {
        return attackTimer;
    }

    public float getDamageTimer() {
        return damageTimer;
    }

    public boolean isShowVisionRadius() {
        return showVisionRadius;
    }

    public boolean isShowHitbox() {
        return showHitbox;
    }

    public void setLootDropped(boolean lootDropped) {
        this.lootDropped = lootDropped;
    }

    public void setPos(Vector2 pos) {
        this.pos.set(pos).cpy();
    }

    public void setBasePos(Vector2  basePos) {
        this.basePos.set(basePos).cpy();
    }

    public void setVel(Vector2 vel) {
        this.vel.set(vel).cpy();
    }

    public void setLastPos(Vector2 lastPos) {
        this.lastPos.set(lastPos).cpy();
    }

    public void  setLastSeenPlayer(Vector2 LastSeenPlayer) {
        if (LastSeenPlayer == null) {
            this.lastSeenPlayer = null;
        } else {
            if (this.lastSeenPlayer == null) {
                this.lastSeenPlayer = new Vector2(LastSeenPlayer);
            } else {
                this.lastSeenPlayer.set(LastSeenPlayer);
            }
        }
    }

    public void setPath(List<Vector2> path) {
        this.path = path;
    }

    public void setUsingPath(boolean vel) {
        this.usingPath = vel;
    }

    public void setTimer(float t) {
        this.timer = t;
    }

    public void setStuckTimer(float t) {
        this.stuckTimer = t;
    }

    public void setKnockbackTimer(float t) {
        this.knockbackTimer = t;
    }

    public void setAttackTimer(float t) {
        this.attackTimer = t;
    }

    public void setDamageTimer(float t) {
        this.damageTimer = t;
    }

    public void setShowVisionRadius(boolean show) {
        this.showVisionRadius = show;
    }

    public void setShowHitbox(boolean show) {
        showHitbox = show;
    }

}
