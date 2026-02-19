package de.tum.cit.fop.maze.objects.dynamicObjects.player;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.map.Level;
import de.tum.cit.fop.maze.objects.dynamicObjects.CharacterAnimation;
import de.tum.cit.fop.maze.objects.dynamicObjects.GameEntity;
import de.tum.cit.fop.maze.utils.TileCollider;
import de.tum.cit.fop.maze.objects.dynamicObjects.mobs.Enemy;
import de.tum.cit.fop.maze.objects.traps.Trap;
import de.tum.cit.fop.maze.objects.traps.trapTypes.BounceTrap;
import de.tum.cit.fop.maze.ui.audio.SfxId;
import de.tum.cit.fop.maze.utils.CameraSingleton;
import de.tum.cit.fop.maze.utils.GameConfig;
import de.tum.cit.fop.maze.utils.Services;

import java.util.List;

/**
 * Represents the main player character in the game.
 * Handles all player-related logic.
 */
public class Player implements GameEntity {
    private final static float Drag = 10.0f; // A constant friction value used to gradually slow down the player's movement.

    private final PlayerInputProcessor inputProcessor; // Handles and translates physical key presses into player actions.
    private final TileCollider tileCollider; // Manages collision detection and resolution with the static environment.
    private PlayerStats playerStats; // Stores core character attributes like health, stamina, level, and coins.

    private CharacterAnimation walkAnimator; // Control the playback of walking animations.
    private CharacterAnimation attackAnimator; // Control the playback of combat animations.
    private TextureRegion shieldTexture; // Texture for displayed when the protective shield is active.

    private Vector2 pos; // Vectors representing the player's current world position.
    private Vector2 vel; // Vectors representing the player's current movement velocity.

    private InputDirection lastInputDir; // Tracks the most recent movement direction
    private Rectangle hitbox; // The size of a player hitbox, that is used for collision detection.

    // These variables are used to control the movement direction of the player
    private boolean leftPressed = false;
    private boolean rightPressed = false;
    private boolean upPressed = false;
    private boolean downPressed = false;
    private boolean sprintPressed = false;
    private boolean attackQueued = false;

    private InputDirection currentAttackDir; // The direction where to attack.
    private Rectangle attackHitbox; // A temporary rectangle used to detect combat collisions with enemies or traps.
    private float currentAttackOffsetX = 0f; // Offset for player attack hitbox.
    private float currentAttackOffsetY = 0f; // Offset for player attack hitbox


    private float shieldTimer = 0.0f; // Tracks the remaining duration of Invisibility from a shield.
    private float staminaRegenTimer = 0.0f; // A delay timer that prevents immediate stamina recovery after sprinting and zoom.
    private float attackTimer = 0.0f; // Timer for attacks.
    private float attackPersistenceTimer = 0.0f; // Timer for how long the attack hitbox remains active.
    private float invertTimer = 0.0f; // Tracks the remaining duration of the inverted controls effect.
    private float stunTimer = 0.0f; // Tracks the remaining duration of the stunned state.
    private float damageTimer = 0.0f; // Controls the duration of the visual hit effect.

    private boolean inverted = false; // If player currently inverted.
    private boolean stunned = false; // If player currently stunned.
    private boolean hasKey = false; // key needed to finish the game
    private boolean levelDone = false; // A flag to trigger if level is done.

    /*
     * These booleans are used for a console command.
     * If it's true then cheat is used.
     * If it's false then the game is normal.
     * These commands are only for current level
     */
    private boolean showHitbox = false; // Show hitbox of a player
    private static Texture hitboxTexture; // It is texture that we use for drawing hitbox of a player

    public float hitSfxCooldown; // Cooldown for the hit sound effect to prevent spamming.

    private enum InputDirection {
        Up,
        Down,
        Left,
        Right,
    }

    /**
     * Constructs a new Player at the specified coordinates.
     * Initializes the player's stats, input processor, physics vectors, and collision hitbox.
     *
     * @param x The initial X coordinate in the world.
     * @param y The initial Y coordinate in the world.
     */
    public Player(float x, float y) {
        this.pos = new Vector2(x, y);
        this.vel = new Vector2();
        this.playerStats = new PlayerStats();

        this.lastInputDir = InputDirection.Down;

        this.inputProcessor = new PlayerInputProcessor(this);

        Gdx.input.setInputProcessor(inputProcessor);

        // Create player hitbox for only legs
        this.hitbox = new Rectangle(x + GameConfig.PLAYER_HITBOX_OFFSET_X, y + GameConfig.PLAYER_HITBOX_OFFSET_Y,
                GameConfig.HITBOX_WIDTH, GameConfig.HITBOX_HEIGHT);
        this.tileCollider = new TileCollider();

        Pixmap pixmap; // Used it fow drawing different shapes

        // A white pixel that we use to draw a player hitbox
        pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        hitboxTexture = new Texture(pixmap);
        pixmap.dispose();

        hitSfxCooldown = 0f;

    }

    /**
     * Updates internal state flags for movement, sprinting, and attacking when keys are pressed.
     * @param keycode The key code of the pressed key.
     */
    public void keyDown(int keycode) {
        var controlScheme = MazeRunnerGame.controlScheme;
        if (keycode == controlScheme.Up) {
            lastInputDir = InputDirection.Up;
            upPressed = true;
        }
        if (keycode == controlScheme.Down) {
            lastInputDir = InputDirection.Down;
            downPressed = true;
        }
        if (keycode == controlScheme.Left) {
            lastInputDir = InputDirection.Left;
            leftPressed = true;
        }
        if (keycode == controlScheme.Right) {
            lastInputDir = InputDirection.Right;
            rightPressed = true;
        }
        if (keycode == controlScheme.Sprint) {
            sprintPressed = true;
        }
        if (keycode == controlScheme.Attack) {
            attackQueued = true;
        }
    }

    /**
     * Updates internal state flags when keys are released.
     * @param keycode The key code of the released key.
     */
    public void keyUp(int keycode) {
        var controlScheme = MazeRunnerGame.controlScheme;
        if (keycode == controlScheme.Up) {
            upPressed = false;
        }
        if (keycode == controlScheme.Down) {
            downPressed = false;
        }
        if (keycode == controlScheme.Left) {
            leftPressed = false;
        }
        if (keycode == controlScheme.Right) {
            rightPressed = false;
        }
        if (keycode == controlScheme.Sprint) {
            sprintPressed = false;
        }
    }

    /**
     * Updates the player's logic.
     * Processes input to calculate movement vector, handles inversion and stun.
     * Updates physics such as acceleration, sprinting, drag and handle stamina.
     * Resolves collisions with the map using {@link TileCollider}.
     * Manages combat logic.
     * Updates the camera position to follow the player.
     *
     * @param entities A list of all game entities (enemies, etc.) to check for interactions.
     * @param level    The current level map for collision detection.
     * @param dt       Time delta since last frame.
     */
    @Override
    public void update(List<GameEntity> entities, final Level level, float dt) {
        updateTimers(dt);

        OrthographicCamera camera = CameraSingleton.getInstance();
        // compile the direction vector
        Vector2 inputVec = new Vector2();
        if (!stunned) {
            if (upPressed) {
                inputVec.y += 1.0f;
            }
            if (downPressed) {
                inputVec.y -= 1.0f;
            }
            if (rightPressed) {
                inputVec.x += 1.0f;
            }
            if (leftPressed) {
                inputVec.x -= 1.0f;
            }
            if (inverted) {
                inputVec.scl(-1);
            }
        }
        else {
            vel.set(0, 0);
        }

        // If the player moves, update the gaze direction
        if (inputVec.len2() > 0) {
            if (Math.abs(inputVec.x) > Math.abs(inputVec.y)) {
                if (inputVec.x > 0){
                    lastInputDir = InputDirection.Right;
                }
                else{
                    lastInputDir = InputDirection.Left;
                }
            } else {
                if (inputVec.y > 0){
                    lastInputDir = InputDirection.Up;
                }
                else{
                    lastInputDir = InputDirection.Down;
                }
            }
        }

        inputVec = inputVec.nor();

        // choose acceleration based on whether the player can and is sprinting
        float Acc = playerStats.PlayerAcc;
        if (sprintPressed && playerStats.currentStamina > 0.0) {
            if (!playerStats.noClip && !stunned) { // If we have no clip we can run infinitely
                playerStats.currentStamina -= playerStats.staminaDrainRate * dt;
            }
            if (playerStats.currentStamina < 0.0) { // We can't have less than 0 stamina
                playerStats.currentStamina = 0.0f;
            }
            staminaRegenTimer = playerStats.staminaRegenDelay;
            Acc = playerStats.PlayerSprintAcc;
        }

        // Calculate speed and collision
        if (playerStats.noClip){ // When player is a ghost, player runs faster
            Acc *= 2;
        }
        Vector2 acc = inputVec.cpy().scl(Acc * dt);
        vel.add(acc);
        vel.scl((float) Math.exp(-Drag * dt));

        hitbox.setPosition(pos.x + GameConfig.PLAYER_HITBOX_OFFSET_X, pos.y + GameConfig.PLAYER_HITBOX_OFFSET_Y);

        Vector2 step = new Vector2(vel).scl(dt);

        if (playerStats.noClip) { // If player has noClip on then he can go through the walls
            pos.add(step);
            hitbox.setPosition(pos.x + GameConfig.PLAYER_HITBOX_OFFSET_X, pos.y + GameConfig.PLAYER_HITBOX_OFFSET_Y);
        } else {
            tileCollider.resolve(level, hitbox, pos, step);
            if (step.x == 0f)
                vel.x = 0f;
            if (step.y == 0f)
                vel.y = 0f;
        }


        if (attackQueued && attackTimer <= 0 && attackHitbox == null && !stunned) {
            createAttackHitbox();

            attackQueued = false;
            attackTimer = playerStats.attackCooldown;
            attackPersistenceTimer = playerStats.attackPersistence;
        }
        else if (stunned) {
            attackQueued = false;
        }

        // Attack damage
        if (attackHitbox != null) {
            attackHitbox.setPosition(pos.x + currentAttackOffsetX, pos.y + currentAttackOffsetY); // Update damage hitbox
            hitSfxCooldown = Math.max(0f, hitSfxCooldown - dt);

            if (hitSfxCooldown <= 0f) {
                hitSfxCooldown = 0.24f; // tweak 0.08–0.20
                Services.sfxManager.play(SfxId.HIT);
            }

            // Enemy Collision
            for (GameEntity entity : entities) {
                if (entity instanceof Enemy) {
                    Enemy enemy = (Enemy) entity;
                    if (pos.dst(enemy.getPos()) > 2.0f) continue;

                    if (attackHitbox.overlaps(enemy.getHitbox())) {
                        Gdx.app.log("Player", "Damaging enemy");
                        enemy.damage(this);
                    }
                }
            }

            // Trap collision
            for (Trap trap : level.getTrapManager().getTraps().values()) {
                if (trap instanceof BounceTrap) {
                    BounceTrap bounceTrap = (BounceTrap) trap;
                    if (attackHitbox.overlaps(bounceTrap.getHitbox())) {
                        bounceTrap.disableTrap(5.0f);
                    }
                }
            }

            if (attackPersistenceTimer <= 0) {
                attackHitbox = null;
            }
        }

        camera.position.set(new Vector3(pos.x, pos.y, 0));

    }

    /**
     * Updates all active timers.
     * @param dt Time delta.
     */
    private void updateTimers(float dt) {
        // Stamina
        if (staminaRegenTimer > 0){
            staminaRegenTimer -= dt;
        }

        // Stamina Regen
        if (playerStats.currentStamina < playerStats.maxStamina && staminaRegenTimer <= 0f) {
            playerStats.currentStamina += playerStats.staminaRegenRate * dt;
            if (playerStats.currentStamina > playerStats.maxStamina) { // We can't go more than max stamina
                playerStats.currentStamina = playerStats.maxStamina;
            }
        }

        // Attack CD timer
        if (attackTimer > 0) {
            attackTimer -= dt;
        }

        // Attack hitbox timer
        if (attackPersistenceTimer > 0){
            attackPersistenceTimer -= dt;
        }

        // damage visualisation
        if (damageTimer > 0) {
            damageTimer -= dt;
        }

        // stun
        if (stunned) {
            stunTimer -= dt;
            if (stunTimer <= 0)
                stunned = false;
        }

        // inverse
        if (inverted) {
            invertTimer -= dt;
            if (invertTimer <= 0)
                inverted = false;
        }

        // shield
        if (shieldTimer > 0) {
            shieldTimer -= dt;
        }
    }

    /**
     * Calculates and instantiates the attack hitbox based on the player's facing direction.
     * @author Andrii Synelnyk
     */
    private void createAttackHitbox() {
        float width, height;

        currentAttackDir = lastInputDir;

        switch (currentAttackDir) {
            case Up:
                width = playerStats.attackHitboxWidth;
                height = playerStats.attackHitboxHight;
                currentAttackOffsetX = (GameConfig.UNIT_SCALE - width) /2;
                currentAttackOffsetY = GameConfig.HITBOX_HEIGHT + GameConfig.PLAYER_HITBOX_OFFSET_Y;
                break;

            case Down:
                width = playerStats.attackHitboxWidth;
                height = playerStats.attackHitboxHight;
                currentAttackOffsetX = (GameConfig.UNIT_SCALE - width) /2;
                currentAttackOffsetY = GameConfig.HITBOX_HEIGHT + GameConfig.PLAYER_HITBOX_OFFSET_Y - height;
                break;

            case Left:
                width = playerStats.attackHitboxHight;
                height = playerStats.attackHitboxWidth;
                currentAttackOffsetX = GameConfig.UNIT_SCALE / 2 - width;
                currentAttackOffsetY = GameConfig.PLAYER_HITBOX_OFFSET_Y - (height - GameConfig.ATTACK_HITBOX_WIDTH);
                break;

            case Right:
                width = playerStats.attackHitboxHight;
                height = playerStats.attackHitboxWidth;
                currentAttackOffsetX = GameConfig.UNIT_SCALE / 2;
                currentAttackOffsetY = GameConfig.PLAYER_HITBOX_OFFSET_Y - (height - GameConfig.ATTACK_HITBOX_WIDTH);
                break;
            default: // Down
                width = playerStats.attackHitboxWidth;
                height = playerStats.attackHitboxHight;
                currentAttackOffsetX = (GameConfig.UNIT_SCALE - width) /2;
                currentAttackOffsetY = GameConfig.HITBOX_HEIGHT + GameConfig.PLAYER_HITBOX_OFFSET_Y - height;
                break;

        }

        attackHitbox = new Rectangle(pos.x + currentAttackOffsetX, pos.y + currentAttackOffsetY, width, height);
    }

    /**
     * Restores the attack hitbox with the current parameters.
     * Used for loading the game from saved data.
     */
    public void restoreAttackHitbox() {
        float width, height;
        switch (currentAttackDir) {
            case Up, Down:
                width = playerStats.attackHitboxWidth;
                height = playerStats.attackHitboxHight;
                break;
            case Left, Right:
                width = playerStats.attackHitboxHight;
                height = playerStats.attackHitboxWidth;
                break;
            default:
                width = playerStats.attackHitboxWidth;
                height = playerStats.attackHitboxHight;
        }

        attackHitbox = new Rectangle(pos.x + currentAttackOffsetX, pos.y + currentAttackOffsetY, width, height);
    }

    /**
     * Renders the player entity.
     * Draws the player's shadow, the character sprite of walking or attacking,
     * and applies visual effects for taking damage, stun, inversion and shield.
     * Also draws collision hitbox when showHitbox is on.
     *
     * @param spriteBatch The batch used for drawing.
     * @param dt          Time delta for animation state.
     */
    @Override
    public void render(SpriteBatch spriteBatch, float dt) {
        TextureRegion frame;
        float offestX = 0f;
        float drawWidth = 1f;
        float drawHeight = 2f;

        if (attackHitbox != null) {
            float attackAnimTime = playerStats.attackPersistence - attackPersistenceTimer;

            frame = attackAnimator.getFrameByDirection(getCurrentAttackDir(), attackAnimTime);

            offestX = - GameConfig.UNIT_SCALE / 2; // Correction for frame offset
            drawWidth = 2f; // Correction for fram width
        } else {
            frame = walkAnimator.getFrame(vel, dt);
        }
        // Draw shadow
        if (!playerStats.noClip) { // If player hsa noClip then he is like a ghost and ghosts don't have shadow
            spriteBatch.setColor(0f, 0f, 0f, 0.35f);
            spriteBatch.draw(frame, pos.x + offestX, pos.y + GameConfig.PLAYER_HITBOX_OFFSET_Y, drawWidth, drawHeight / 5f);
            spriteBatch.setColor(Color.WHITE);
        }

        /*
         * Colors, Player under effects.
         * Red color component (0.0 to 1.0).
         * Green color component.
         * Blue color component.
         * Alpha value (Transparency: 1 = Opaque, 0 = Invisible).
         * If Red = Green = Blue = 1.0f, then it's white, so color is the same
         */
        float red = 1f;
        float green = 1f;
        float blue = 1f;
        float alpha = 1f;

        if (damageTimer > 0) { // When player was hit
            red = 1f;
            green = 0.7f;
            blue = 0.7f; // Slightly Red
        } else if (stunned) { // Player under a stun
            red = 0.8f;
            green = 0.8f;
            blue = 1.0f; // Blue
        } else if (inverted) { // Player movement is inverted
            red = 1.0f;
            green = 0.8f;
            blue = 1.0f; // Purple
        }

        if (playerStats.noClip) {// // When a player is a ghost then it is a little bit transparent
            alpha = 0.5f; // 50% transparency
        }

        // Draw a player
        spriteBatch.setColor(red, green, blue, alpha);
        spriteBatch.draw(frame, pos.x + offestX, pos.y, drawWidth, drawHeight);
        spriteBatch.setColor(Color.WHITE);

        // Draw a shield
        if (shieldTimer > 0) {
            boolean flash = (shieldTimer < 1.0f) && ((shieldTimer * 10) % 2 > 1);
            if (!flash) {
                spriteBatch.setColor(1f, 1f, 1f, 0.3f); // 30% transparency
                spriteBatch.draw(shieldTexture, pos.x, pos.y, 1f, 2f);
                spriteBatch.setColor(Color.WHITE);
            }
        }

        // Draw a hitbox
        if (showHitbox) {
            spriteBatch.setColor(1f, 0f, 0f, 0.5f); // Red
            spriteBatch.draw(hitboxTexture, hitbox.x, hitbox.y, hitbox.width, hitbox.height); // Draw a square with point and size of hitbox

            if (attackHitbox != null) {
                spriteBatch.setColor(0f, 0f, 1f, 0.5f); // Blue
                spriteBatch.draw(hitboxTexture, attackHitbox.x, attackHitbox.y, attackHitbox.width, attackHitbox.height);
            }
        }
        spriteBatch.setColor(Color.WHITE);
    }

    /**
     * @return The collision hitbox of the player.
     */
    @Override
    public Rectangle getHitbox() {
        return hitbox;
    }

    /**
     * Loads necessary assets for the player.
     * @param assetManager The game's asset manager.
     */
    @Override
    public void loadAssets(AssetManager assetManager) {
        Texture playerTexture = assetManager.get(GameConfig.FILE_CHARACTER);
        playerTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        this.walkAnimator = new CharacterAnimation(playerTexture, 0, 0, 32, 64, 0.15f);

        this.attackAnimator = new CharacterAnimation(playerTexture, 0, 1, 64, 64, 0.05f);
        this.attackAnimator.setPlayMode(Animation.PlayMode.NORMAL);

        Texture texture = assetManager.get(GameConfig.FILE_SHIELD);
        this.shieldTexture = new TextureRegion(texture);
    }

    public void damage(int amount) {
        if (shieldTimer <= 0 && damageTimer <= 0) {
            amount = Math.min(playerStats.currentHealth, amount); // We can't deal more damage than we have now
            playerStats.currentHealth -= amount;
            playerStats.damageTaken += amount;
            Services.sfxManager.play(SfxId.LIFE_LOST);

            damageTimer = 0.2f;

            if (playerStats.currentHealth < 0) {
                playerStats.currentHealth = 0;
            }

            Gdx.app.log("Player", String.format("Took damage: %d", amount));
        }
    }

    // ----- Trap effects -----
    /**
     * Applies the inverted control effect for a while.
     * @param duration Duration in seconds.
     */
    public void invert(float duration) {
        this.inverted = true;
        this.invertTimer = duration;
    }

    /**
     * Applies the stun effect, stopping all movement.
     * @param duration Duration in seconds.
     */
    public void stun(float duration) {
        this.stunned = true;
        this.stunTimer = duration;
        this.vel.set(0, 0);
    }
    // ----- END -----

    // ----- Effects -----
    /**
     * Heals the player by a specified amount.
     * @param amount Health points to restore.
     */
    public void heal(int amount) { // Heal the player with particular amount of hp
        playerStats.currentHealth += amount;

        if (playerStats.currentHealth > playerStats.maxHealth) {
            playerStats.currentHealth = playerStats.maxHealth;
        }

        Gdx.app.log("Player", "Healed. Lives: " + playerStats.currentHealth);
    }

    /**
     * Instantly fully restores the player's stamina.
     */
    public void regainStamina() { // Make stamina full to run again for long time
        playerStats.currentStamina = playerStats.maxStamina;
        Gdx.app.log("Player", "Stamina is maxed");
    }

    /**
     * Activates a protective shield for a while.
     * @param duration Duration in seconds.
     */
    public void shield(float duration) { // Make a shield around a player to be invulnerable
        playerStats.hasShield = true;
        shieldTimer = duration;
        Gdx.app.log("Player", "Shield activated for a few seconds!");
    }

    /**
     * Adds coins to the player's inventory.
     * @param amount The number of coins to add.
     */
    public void addCoins(int amount) { // Added money to players wallet
        playerStats.coins += amount;
        Gdx.app.log("Player", "Coins: " + playerStats.coins);
    }

    /**
     * Adds experience points and handles leveling up.
     * Checks if the player has enough XP for the next level.
     * If so, increases level, grants skill points, restores health and stamina, and recalculates XP requirement.
     *
     * @param amount The amount of XP to add.
     */
    public void addExp(int amount) {
        if (playerStats.currentLevel >= playerStats.maxLevel) {
            return;
        }
        playerStats.exp += amount;
        Gdx.app.log("Player", "Exp: " + playerStats.exp);
        // lvl up
        while (playerStats.exp >= playerStats.xpToNextLevel && playerStats.currentLevel < playerStats.maxLevel) {
            playerStats.exp -= playerStats.xpToNextLevel;
            playerStats.currentLevel++;
            playerStats.levelPoints++;
            playerStats.xpToNextLevel = playerStats.currentLevel * 100;
            playerStats.currentHealth = playerStats.maxHealth;
            playerStats.currentStamina = playerStats.maxStamina;

            if (playerStats.currentLevel >= playerStats.maxLevel) {
                playerStats.exp = playerStats.xpToNextLevel;
                break;
            }
        }
    }

    /**
     * Flags that the player has collected the key.
     */
    public void collectKey() {
        hasKey = true;
        Gdx.app.log("Player", "Key collected!");
    }
    // ----- End -----
    /**
     * Applies an external force impulse to the player's velocity.
     * @param impulse The force vector to apply.
     */
    public void applyImpulse(Vector2 impulse) {
        this.vel.add(impulse);
    }

    /**
     * Resets all movement input flags to false.
     */
    public void resetMovement() {
        upPressed = downPressed = leftPressed = rightPressed = false;
    }

    /**
     * Checks if the player is dead .
     * @return true if dead, false otherwise.
     */
    public boolean isDead() {
        return playerStats.currentHealth <= 0;
    }


    // Getters and Setters
    public PlayerInputProcessor getInputProcessor() {
        return inputProcessor;
    }

    public PlayerStats getPlayerStats() {
        return playerStats;
    }

    public Vector2 getPos() {
        return pos;
    }

    public Vector2 getVel() {
        return vel;
    }

    public String getLastInputDir() {
        if (lastInputDir != null) {
            return lastInputDir.name();
        }
        return "Down";
    }

    public String getCurrentAttackDir() {
        if (currentAttackDir != null) {
            return currentAttackDir.name();
        }
        return "Down";
    }

    public float getCurrentAttackOffsetX() {
        return currentAttackOffsetX;
    }

    public float getCurrentAttackOffsetY() {
        return currentAttackOffsetY;
    }

    public float getShieldTimer() {
        return shieldTimer;
    }

    public float getStaminaRegenTimer() {
        return staminaRegenTimer;
    }

    public float getAttackTimer() {
        return attackTimer;
    }

    public float getAttackPersistenceTimer() {
        return attackPersistenceTimer;
    }

    public float getInvertTimer() {
        return invertTimer;
    }

    public float getStunTimer() {
        return stunTimer;
    }

    public float getDamageTimer() {
        return damageTimer;
    }

    public boolean isInverted() {
        return inverted;
    }

    public boolean isStunned() {
        return stunned;
    }

    public boolean isHasKey() {
        return hasKey;
    }

    public boolean isLevelDone() {
        return levelDone;
    }

    public boolean isPlayerIgnored() {
        return playerStats.playerIgnored;
    }

    public boolean isShowHitbox() {
        return showHitbox;
    }

    public void setPlayerStats(PlayerStats stats) {
        playerStats = stats;
    }

    public void setPos(Vector2 pos) {
        this.pos.set(pos).cpy();
        // update hitbox so you don't glitch through walls
        this.hitbox.setPosition(pos.x + GameConfig.PLAYER_HITBOX_OFFSET_X, pos.y + GameConfig.PLAYER_HITBOX_OFFSET_Y);
    }

    public void setVel(Vector2 vel) {
        this.vel.set(vel).cpy();
    }

    public void setLastInputDir(String name) {
        if (name != null) {
            try {
                this.lastInputDir = InputDirection.valueOf(name);
            } catch (IllegalArgumentException e) {
                this.lastInputDir = InputDirection.Down;
            }
        } else {
            this.lastInputDir = InputDirection.Down;
        }
    }

    public void setCurrentAttackDir(String name) {
        if (name != null) {
            try {
                this.currentAttackDir = InputDirection.valueOf(name);
            } catch (IllegalArgumentException e) {
                this.currentAttackDir = InputDirection.Down;
            }
        } else {
            this.currentAttackDir = InputDirection.Down;
        }
    }

    public void setCurrentAttackOffsetX(float x) {
        this.currentAttackOffsetX = x;
    }

    public void setCurrentAttackOffsetY(float y) {
        this.currentAttackOffsetY = y;
    }

    public void setShieldTimer(float shieldTimer) {
        this.shieldTimer = shieldTimer;
    }

    public void setStaminaRegenTimer(float staminaRegenTimer) {
        this.staminaRegenTimer = staminaRegenTimer;
    }

    public void setAttackTimer(float attackTimer) {
        this.attackTimer = attackTimer;
    }

    public void setAttackPersistenceTimer(float attackPersistenceTimer) {
        this.attackPersistenceTimer = attackPersistenceTimer;
    }

    public void  setInvertTimer(float invertTimer) {
        this.invertTimer = invertTimer;
    }

    public void setStunTimer(float stunTimer) {
        this.stunTimer = stunTimer;
    }

    public void  setDamageTimer(float damageTimer) {
        this.damageTimer = damageTimer;
    }

    public void setInverted(boolean inverted) {
        this.inverted = inverted;
    }

    public void setStunned(boolean stunned) {
        this.stunned = stunned;
    }

    public void setHasKey(boolean hasKey) {
        this.hasKey = hasKey;
    }

    public void setLevelDone(boolean levelDone) {
        this.levelDone = levelDone;
    }

    public void setShowHitbox(boolean show) {
        showHitbox = show;
    }

    public void setPlayerIgnored(boolean ignored) {
        this.playerStats.playerIgnored = ignored;
    }

    public void setNoClip(boolean enabled) {
        this.playerStats.noClip = enabled;
    }

    public boolean isLeftPressed() {
        return leftPressed;
    }

    public boolean isRightPressed() {
        return rightPressed;
    }

    public boolean isUpPressed() {
        return upPressed;
    }

    public boolean isDownPressed() {
        return downPressed;
    }
}
