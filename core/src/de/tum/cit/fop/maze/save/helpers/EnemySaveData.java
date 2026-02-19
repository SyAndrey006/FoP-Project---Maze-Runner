package de.tum.cit.fop.maze.save.helpers;

import de.tum.cit.fop.maze.objects.dynamicObjects.mobs.Enemy;
import de.tum.cit.fop.maze.objects.dynamicObjects.mobs.states.*;
import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;

/**
 * Save {@link Enemy} entity.
 * Stores all critical information required to reconstruct an enemy.
 *
 * @author Andrii Synelnyk
 */
public class EnemySaveData {
    //public Vector2 originalSpawnPos; Don't know if we need this
    public int maxHealth;
    public int currentHealth;
    public int damage;

    public String currentStateName; // For example "PatrolState" або "ChaseState"
    private boolean lootDropped;

    public Vector2 pos;
    public Vector2 basePos;
    public Vector2 vel;
    public Vector2 lastPos;

    public boolean hasLastSeenPlayer;
    public Vector2 lastSeenPlayer;
    public ArrayList<Vector2> path;
    private boolean usingPath;

    public float timer;
    public float stuckTimer;
    private float knockbackTimer;
    public float attackTimer;
    public float damageTimer;

    private boolean showVisionRadius;
    private boolean showHitbox;

    /**
     * Default constructor.
     */
    public EnemySaveData() {}

    /**
     * Creates an EnemySaveData instance from an existing Enemy.
     *
     * @param enemy The enemy entity to save.
     * @return The populated data object.
     */
    public static EnemySaveData saveFrom(Enemy enemy) {
        EnemySaveData data = new EnemySaveData();

        //data.originalSpawnPos = enemy.getOriginalSpawnPos();

        data.maxHealth = enemy.getEnemyStats().maxHealth;
        data.currentHealth = enemy.getEnemyStats().currentHealth;
        data.damage = enemy.getEnemyStats().damage;

        if (enemy.getCurrentState() != null) {
            data.currentStateName = enemy.getCurrentState().getClass().getSimpleName();
        }

        data.lootDropped = enemy.isLootDropped();

        data.pos = enemy.getPos().cpy();
        data.basePos = enemy.getBasePos().cpy();
        data.vel = enemy.getVel().cpy();
        data.lastPos = enemy.getLastPos().cpy();

        if (enemy.getLastSeenPlayer() != null) {
            data.hasLastSeenPlayer = true;
            data.lastSeenPlayer = enemy.getLastSeenPlayer();
        }
        else {
            data.hasLastSeenPlayer = false;
        }

        if (enemy.getPath() != null) {
            data.path = new ArrayList<>();
            for (Vector2 p  : enemy.getPath()) {
                data.path.add(p.cpy());
            }
        }
        data.usingPath = enemy.isUsingPath();

        data.timer = enemy.getTimer();
        data.stuckTimer = enemy.getStuckTimer();
        data.knockbackTimer = enemy.getKnockbackTimer();
        data.attackTimer = enemy.getAttackTimer();
        data.damageTimer = enemy.getDamageTimer();

        data.showVisionRadius = enemy.isShowVisionRadius();
        data.showHitbox = enemy.isShowHitbox();

        return data;
    }

    /**
     * Applies the saved data to an existing Enemy.
     * @param enemy The enemy entity to update.
     */
    public void saveTo(Enemy enemy) {

        //enemy.setOriginalSpawnPos(originalSpawnPos);

        enemy.getEnemyStats().maxHealth = this.maxHealth;
        enemy.getEnemyStats().currentHealth = this.currentHealth;
        enemy.getEnemyStats().damage = this.damage;

        if (this.currentStateName != null) {
            switch (this.currentStateName) {
                case "PatrolState" -> enemy.changeState(new PatrolState());
                case "ChaseState" -> enemy.changeState(new ChaseState());
                case "DeadState" -> enemy.changeState(new DeadState());
                case "SearchState" -> enemy.changeState(new SearchState());
                default -> enemy.changeState(new PatrolState());
            }
        }
        enemy.setLootDropped(lootDropped);

        enemy.setPos(pos);
        enemy.setBasePos(basePos);
        enemy.setVel(vel);
        enemy.setLastPos(lastPos);

        if (hasLastSeenPlayer){
            enemy.setLastSeenPlayer(new Vector2(lastSeenPlayer));
        }
        else {
            enemy.setLastSeenPlayer(null);
        }

        if (this.path != null) {
            ArrayList<Vector2> newPath = new ArrayList<>();
            for (Vector2 p : this.path) {
                newPath.add(p.cpy());
            }
            enemy.setPath(newPath);
        }
        else {
            enemy.setPath(null);
        }
        enemy.setUsingPath(usingPath);

        enemy.setTimer(timer);
        enemy.setStuckTimer(stuckTimer);
        enemy.setKnockbackTimer(knockbackTimer);
        enemy.setAttackTimer(attackTimer);
        enemy.setDamageTimer(damageTimer);

        enemy.setShowVisionRadius(showVisionRadius);
        enemy.setShowHitbox(showHitbox);

    }

}
