package de.tum.cit.fop.maze.ui.console;

import de.tum.cit.fop.maze.GameScreen;
import de.tum.cit.fop.maze.objects.dynamicObjects.GameEntity;
import de.tum.cit.fop.maze.objects.dynamicObjects.mobs.Enemy;
import de.tum.cit.fop.maze.objects.dynamicObjects.mobs.states.DeadState;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.Player;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Handles commands:
 * - tracks available commands in a HashMap.
 * - upon receiving commands, handles their execution.
 *
 * @author Andrii Synelnyk
 */
public class GameCommandHandler {
    private final GameScreen screen;
    private final Map<String, Consumer<String[]>> commands;

    /**
     * Constructor for command handler.
     * Initializes the current screen and a hashmap for the commands.
     * Registers available commands in the HashMap.
     *
     * @param screen is the current game screen.
     */
    public GameCommandHandler(GameScreen screen) {
        this.screen = screen;
        this.commands = new HashMap<>();
        registerCommands();
    }

    /**
     * Puts available commands in a Hashmap {@code commands}.
     */
    private void registerCommands() {
        commands.put("/heal", args -> {
            Player player = screen.getPlayer();
            player.getPlayerStats().currentHealth = player.getPlayerStats().maxHealth;
            System.out.println("Console: Player healed.");
        });

        commands.put("/noclip", args -> {
            Player player = screen.getPlayer();
            player.setNoClip(true);
            System.out.println("Console: NoClip enabled.");

        });

        commands.put("/clip", args -> {
            Player player = screen.getPlayer();
            player.setNoClip(false);
            System.out.println("Console: NoClip disabled.");
        });

        commands.put("/ignore", args -> {
            Player player = screen.getPlayer();
            player.setPlayerIgnored(true);
            System.out.println("Console: Player is now ignored by traps and enemies.");
        });


        commands.put("/no_ignore", args -> {
            Player player = screen.getPlayer();
            player.setPlayerIgnored(false);
            System.out.println("Console: Player is visible to traps and enemies again.");
        });

        commands.put("/give_key", args -> {
            Player player = screen.getPlayer();
            player.setHasKey(true);
            System.out.println("Console: Key given to player.");
        });

        commands.put("/give_coins", args -> {
            try {
                if (args.length > 0) {
                    int amount = Integer.parseInt(args[0]);
                    screen.getPlayer().addCoins(amount);
                }
                else {
                    System.out.println("Console: Usage /give_coins <amount>");
                }
            } catch (NumberFormatException e) {
                System.out.println("Console: Invalid number format. Use an integer.");
            }
        });

        commands.put("/set_level", args -> {
            try {
                if (args.length > 0) {
                    int newLevel = Integer.parseInt(args[0]);
                    Player player = screen.getPlayer();

                    if (newLevel > 0 && newLevel <= player.getPlayerStats().maxLevel) {
                        player.getPlayerStats().levelPoints += (newLevel - player.getPlayerStats().currentLevel);
                        player.getPlayerStats().currentLevel = newLevel;
                        player.getPlayerStats().xpToNextLevel = player.getPlayerStats().currentLevel * 100;
                        if ( player.getPlayerStats().currentLevel >=  player.getPlayerStats().maxLevel) {
                            player.getPlayerStats().exp =  player.getPlayerStats().xpToNextLevel;
                        }
                        else{
                            player.getPlayerStats().exp =  0;
                        }
                    }
                    else {
                        System.out.println("Console: Level must be between 1 and " + player.getPlayerStats().maxLevel);
                    }
                } else {
                    System.out.println("Console: Usage /set_level <level>");
                }
            } catch (NumberFormatException e) {
                System.out.println("Console: Invalid number format. Use an integer.");
            }
        });

        commands.put("/kill", args -> {
            int killedMobs = 0;
            List<GameEntity> entities = screen.getGameState().getGameEntities();

            for (GameEntity entity : entities) {
                if (entity instanceof Enemy) {
                    Enemy enemy = (Enemy) entity;
                    if (!(enemy.getCurrentState() instanceof DeadState)) {
                        enemy.changeState(new DeadState());
                        killedMobs++;
                    }
                }
            }
            System.out.println("Console: Killed " + killedMobs + " mobs.");
        });

        commands.put("/show_hitbox", args -> {
            List<GameEntity> entities = screen.getGameState().getGameEntities();
            for (GameEntity entity : entities) {
                if (entity instanceof Enemy) {
                    ((Enemy) entity).setShowHitbox(true);
                }
            }

            screen.getPlayer().setShowHitbox(true);

            screen.getGameState().getCurrentLevel().getTrapManager().setTrapsShowHitbox(true);

            screen.getGameState().getCurrentLevel().getLootManager().setLootShowHitbox(true);

            System.out.println("Console: Hitboxes shown.");
        });

        commands.put("/hide_hitbox", args -> {
            List<GameEntity> entities = screen.getGameState().getGameEntities();
            for (GameEntity entity : entities) {
                if (entity instanceof Enemy) {
                    ((Enemy) entity).setShowHitbox(false);
                }
            }

            screen.getPlayer().setShowHitbox(false);

            screen.getGameState().getCurrentLevel().getTrapManager().setTrapsShowHitbox(false);

            screen.getGameState().getCurrentLevel().getLootManager().setLootShowHitbox(true);

            System.out.println("Console: Hitboxes hidden.");
        });

        commands.put("/show_enemy_vision", args -> {
            System.out.println("/show_enemyVision_true");
            List<GameEntity> entities = screen.getGameState().getGameEntities();
            for (GameEntity entity : entities) {
                if (entity instanceof Enemy) {
                    ((Enemy) entity).setShowVisionRadius(true);
                }
            }
            System.out.println("Console: Enemy vision radius hidden.");
        });

        commands.put("/hide_enemy_vision", args -> {
            List<GameEntity> entities = screen.getGameState().getGameEntities();
            for (GameEntity entity : entities) {
                if (entity instanceof Enemy) {
                    ((Enemy) entity).setShowVisionRadius(false);
                }
            }
            System.out.println("Console: Enemy vision radius hidden.");
        });
    }

    /**
     * Receives a command and ensures its execution if such command exits.
     *
     * @param command is the received command.
     */
    public void handle(String command) {
        if (command.isBlank()) return;

        String[] parts = command.trim().split("\\s+");
        String firstCommand = parts[0].toLowerCase();

        String[] args = Arrays.copyOfRange(parts, 1, parts.length);
        commands.getOrDefault(firstCommand,
                a -> System.out.println("Unknown command: " + command)
        ).accept(args);
    }
}
