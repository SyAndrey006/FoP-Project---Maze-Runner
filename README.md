# Maze Runner Game

## Game Description

The game places the player on a spaceship drifting through space in an unfamiliar environment.
The player is treated as a foreign object and subjected to an evaluation conducted by an unknown higher system.
The evaluation consists of multiple stages that must be completed, while its true nature and purpose remain intentionally unclear.



## Project Structure
**`de.tum.cit.fop.maze`** is a root directory where stored everything. It consists of different components that are divided by logic, rendering, data management and user interface management.


### "Root"
Contains the entry point and core game loop management.
* **`MazeRunnerGame`**: Initialize the engine, load resources like audio and sprites, and manages transition between screens.
* **`GameScreen`**: Implements the main game loop: `updates` and `renders` methods. Handles level (Stage) management: changing level, load-save game; screen management: win - loose conditions.
* **`GameState`**: Express the logic state of the current level. Handles entities and whole map. 
* **`MenuScreen`**: Displays the main menu, handles game mode selection (Campaign/Survival), leaderboard, achievements and setting.


### World generation (map)
Manages map creation, storage, and tile logic.
* **`Level`**: Acts as the central container for the game world, managing the grid of tiles, coordinating entity spawning, and delegating rendering to specific managers.
* **`LevelGenerator`**: Procedurally generates random maps for *"Survival Mode"* using algorithms to place rooms, carve maze corridors, and populate the world with enemies and traps.
* **`LevelParser`**: Parses static `.properties` files to construct *"Campaign"* levels. Reads coordinate-value pairs and determinates map size.
* **`TileMap`**: Manages the tileset texture, splits the source image into individual regions to allow rendering of specific grid cells based on index.
* **`TileType`**: Stores tile types like `Wall`, `Entry`, `Exit`, etc. Provides helper methods for collision checks and ID conversion.
####
* **`TileManager`** - An interface that allows managers to have unique mechanics while being treated the same by game loop.
    * **`EnemyManager`**: Creates new [Enemies.java](core/src/de/tum/cit/fop/maze/objects/dynamicObjects/mobs/Enemy.java), manages and renders their bases, handles visual indicators like flashing when a dead enemy is about to respawn.
    * **`TrapManager`**: Controls the lifecycle of all [Trap.java](core/src/de/tum/cit/fop/maze/objects/traps/Trap.java) in the level. Handles random spawning, updates, and renders of all traps.
    * **`KeyTileManager`**: Manages the logic for spawning the [Key.java](core/src/de/tum/cit/fop/maze/objects/loot/lootType/Key.java). Renders a pedestal on which key is located and pedestal hides when key is taken.
    * **`EntryPointManager`**: Spawns a [Player.java](core/src/de/tum/cit/fop/maze/objects/dynamicObjects/player/Player.java) on this tile.
    * **`ExitManager`**: Manages exit teleportation pads. Renders deactivated texture when player has no key. When player has a key then teleportation pad is activated and player can move to the next level.
    * **`WallManager`** and **`EmptyTileManager`**: Renders walls and outer space (void) of the map.


### Graphics (gfx)
Handles visual effects in the maze.
* **`FullscreenShader` / `StarfieldShader`**: Manages custom shader programs to render visual effects like the animated background.


### Objects 
All objects that are filling the maze.
* **`dynamicObjects`**:
    * **`player`**: Handles user input, physics collisions ([TileCollider.java](core/src/de/tum/cit/fop/maze/objects/dynamicObjects/TileCollider.java)), combat mechanics, and player [statistics](core/src/de/tum/cit/fop/maze/objects/dynamicObjects/player/PlayerStats.java).
    * **`mobs`**:  Handles enemies logic like physics collisions ([TileCollider.java](core/src/de/tum/cit/fop/maze/objects/dynamicObjects/TileCollider.java)), AI using a State Machine pattern ([patrol](core/src/de/tum/cit/fop/maze/objects/dynamicObjects/mobs/states/PatrolState.java), [chase](core/src/de/tum/cit/fop/maze/objects/dynamicObjects/mobs/states/ChaseState.java), [search](core/src/de/tum/cit/fop/maze/objects/dynamicObjects/mobs/states/SearchState.java), [dead](core/src/de/tum/cit/fop/maze/objects/dynamicObjects/mobs/states/DeadState.java) after which enemy drops some [Loot.java](core/src/de/tum/cit/fop/maze/objects/loot/Loot.java)), player tracking [RaycastUtils.java](core/src/de/tum/cit/fop/maze/utils/RaycastUtils.java) and moving along path [PathFinder.java](core/src/de/tum/cit/fop/maze/utils/PathFinder.java).
* **Loot Package**: Defines the base [loot](core/src/de/tum/cit/fop/maze/objects/loot/Loot.java) class that stored in a [LootManager.java](core/src/de/tum/cit/fop/maze/objects/loot/LootManager.java). Loot has specific items like [coins](core/src/de/tum/cit/fop/maze/objects/loot/lootType/Coin.java), [energy drink](core/src/de/tum/cit/fop/maze/objects/loot/lootType/EnergyDrink.java), [exp](core/src/de/tum/cit/fop/maze/objects/loot/lootType/Exp.java), [key](core/src/de/tum/cit/fop/maze/objects/loot/lootType/Key.java), [medkit](core/src/de/tum/cit/fop/maze/objects/loot/lootType/MedKit.java), [shield generator](core/src/de/tum/cit/fop/maze/objects/loot/lootType/ShieldGenerator.java), that provide resources or buffs upon collection.
* **Trap Package**: Defines the core behavior for all [traps](core/src/de/tum/cit/fop/maze/objects/traps/Trap.java), handling collision, visual rendering, and cooldown timers for re-triggering effects. Trap has specific types like [bounce trap](core/src/de/tum/cit/fop/maze/objects/traps/trapTypes/BounceTrap.java), [hole trap](core/src/de/tum/cit/fop/maze/objects/traps/trapTypes/HoleTrap.java), [inverse trap](core/src/de/tum/cit/fop/maze/objects/traps/trapTypes/InverseTrap.java), [spike trap](core/src/de/tum/cit/fop/maze/objects/traps/trapTypes/SpikeTrap.java), [stun trap](core/src/de/tum/cit/fop/maze/objects/traps/trapTypes/StunTrap.java). Where some specific traps have their own mechanics, trigger logic and render. 


### Achievements
Manages the player's progress.
* **`Achievement`**: A data model representing a single unlockable task, containing its unique ID, name, and description.
* **`AchievementManager`**: The core of the achievement system. It tracks relevant gameplay events (such as enemy kills or coin collection), checks whether achievement conditions are met, and saves the player’s progress using the [SaveManager.java](core/src/de/tum/cit/fop/maze/save/SaveManager.java).
### Save
Manages data binding of game data to `.JSON` files.
* **`SaveManager`**: Handles the reading and writing of game data to `.JSON` files, ensuring state persistence across sessions.
* **`GameSaveData`**: Acts as the root Data Transfer Object for the save file, containing global metadata.
* **`SaveData`**: Captures a snapshot of the current level, including the random seed, player stats, and lists of all active entities.
* **`LeaderboardManager`**: Manages the high score system, processing new [ScoreEntry.java](core/src/de/tum/cit/fop/maze/save/helpers/ScoreEntry.java) objects and serializing them to *"leaderboard.json"*.
* **"Helpers" Package**: Contains specialized data structures for packaging specific game objects.


### Screens
Organizes various game states, menus, and user interfaces outside the main gameplay loop.
* **Flow Package**: Handles the game’s narrative flow and overall progression. This package contains Story screens like [IntroScreen.java](core/src/de/tum/cit/fop/maze/screens/flow/story/IntroScreen.java) and [OutroScreen.java](core/src/de/tum/cit/fop/maze/screens/flow/story/OutroScreen.java), level [completing screen](core/src/de/tum/cit/fop/maze/screens/flow/StageClearedScreen.java), as well as [win](core/src/de/tum/cit/fop/maze/screens/flow/VictoryScreen.java) and [loss](core/src/de/tum/cit/fop/maze/screens/flow/GameOverScreen.java) logic that guide the player through the experience.
* **Settings Package**: Provides screens for configuring game preferences. Players can adjust audio volumes via [SoundScreen.java](core/src/de/tum/cit/fop/maze/screens/settings/SettingsScreen.java) and customize key bindings using [RemapKeys.java](core/src/de/tum/cit/fop/maze/screens/settings/RemapKeys.java).
* **Statistics Package**: Displays player progress, including unlocked [achievements](core/src/de/tum/cit/fop/maze/screens/statistics/AchievementsScreen.java) and [high score leaderboards](core/src/de/tum/cit/fop/maze/screens/statistics/LeaderboardScreen.java) loaded from the save system.
* **Upgrades Package**: Manages character progression. It includes a [Shop.java](core/src/de/tum/cit/fop/maze/screens/upgrades/Shop.java) for purchasing supplies and a [SkillTree.java](core/src/de/tum/cit/fop/maze/screens/upgrades/SkillTree.java) for unlocking permanent stat upgrades.
* **Screenbuilder Package**: Contains shared infrastructure for game screens. This package provides base classes such as [AbstractScreen.java](core/src/de/tum/cit/fop/maze/screens/screenbuilder/AbstractScreen.java) and reusable UI effects like the [typewriter-style text animation](core/src/de/tum/cit/fop/maze/screens/screenbuilder/TypewriterAction.java) to ensure consistent screen behavior and appearance across the game.


### User Interface (UI)
Manages the rendering of overlays, and audio feedback systems.
* **Audio Package**: Controls the playback of background music [MusicManager.java](core/src/de/tum/cit/fop/maze/ui/audio/MusicManager.java)  and sound effects [SFXManager.java](core/src/de/tum/cit/fop/maze/ui/audio/SFXManager.java). Synchronizes footstep sounds with player movement [FootstepController.java](core/src/de/tum/cit/fop/maze/ui/audio/FootstepController.java).
* **Console Package**: Provides an in-game [developer terminal](core/src/de/tum/cit/fop/maze/ui/console/CommandLineUI.java) that parses and executes debug commands using [GameCommandHandler.java](core/src/de/tum/cit/fop/maze/ui/console/GameCommandHandler.java).
* **Hud Package**: Renders real-time gameplay information [HUD](core/src/de/tum/cit/fop/maze/ui/hud/Hud.java) and displays temporary popup notifications for unlocked achievements using [AchievementUI.java](core/src/de/tum/cit/fop/maze/ui/hud/AchievementUI.java).
* **Pause Package**: Manages the in-game [pause menu](core/src/de/tum/cit/fop/maze/ui/pause/PauseMenu.java), handling navigation to [settings](core/src/de/tum/cit/fop/maze/screens/settings), [shop](core/src/de/tum/cit/fop/maze/screens/upgrades/Shop.java) and [skill tree](core/src/de/tum/cit/fop/maze/screens/upgrades/SkillTree.java), saving the current game state or loading save.


### Utilities (utils)
Contains collection of helper functions, modules, or classes used throughout the project.
* **`GameConfig`**: Defines central configuration constants for file paths, physics parameters, UI dimensions, and collision hitboxes.
* **`Services`**: Acts as a service locator, providing static access to core global systems like `AssetManager`, [`MusicManager`](core/src/de/tum/cit/fop/maze/ui/audio/MusicManager.java), and [`SFXManager`](core/src/de/tum/cit/fop/maze/ui/audio/SFXManager.java).
* **`LevelOrder`**: Maintains the sequential list of levels to manage progression in *Campaign game*.
* **`CameraSingleton`**: Provides a globally accessible `OrthographicCamera` instance to ensure consistent viewport scaling and rendering across different game screens.
* **`ControlScheme`**: Maps physical keyboard inputs to abstract game actions and handles saving custom key bindings to local files.
* **`TileColider`**: Handling collision detection between moving entities and the static game world.
* **`PathFinder`**: Implements navigation algorithms to calculate paths for AI movement.
* **`RaycastUtils`**: Provides utility methods for line-of-sight calculations.


## Class Hierarchy

#### **`Game`** (LibGDX Abstract Superclass):
* **`MazeRunnerGame`**

#### **`Screen`** (LibGDX Interface):
* **`MenuScreen`**
* **`GameScreen`**
* **`AbstractScreen`**

#### **`Disposable`** (LibGDX Interface):
* **`GameState`**

#### **`AbstractScreen`** (Abstract Superclass):
* **`IntroScreen`**
* **`OutroScreen`**
* **`GameOverScreen`**
* **`StageClearedScreen`**
* **`VictoryScreen`**
* **`RemapKeys`**
* **`SettingsScreen`**
* **`SoundScreen`**
* **`AchievementsScreen`**
* **`LeaderboardScreen`**
* **`Shop`**
* **`SkillTree`**

#### **`TerminalBackground`** (Interface):
* **`IntroScreen`**
* **`OutroScreen`**
* **`GameOverScreen`**
* **`StageClearedScreen`**
* **`VictoryScreen`**

#### **`Action`** (LibGDX Abstract Superclass):
* **`TypewriterAction`**

#### **`FullscreenShader`** (Abstract Superclass):
* **`StarfieldShader`**

#### **`InputProcessor`** (LibGDX Interface):
* **`PlayerInputProcessor`**

#### **`TileManager`** (Interface for maze Tiles management):
* **`EmptyTileManager`**
* **`EnemyManager`**
* **`EntryPointManager`**
* **`ExitManager`**
* **`KeyTileManager`**
* **`TrapManager`**
* **`WallManager`**

#### **`GameEntity`** (Interface for moving entities):
* **`Player`**
* **`Enemy`**

#### **`EnemyState`** (Interface for Enemy AI):
* **`ChaseState`**
* **`DeadState`**
* **`PatrolState`**
* **`SearchState`**

#### **`Loot`** (Abstract Superclass for loot):
* **`Coin`**
* **`EnergyDrink`**
* **`Exp`**
* **`Key`**
* **`MedKit`**
* **`ShieldGenerator`**

#### **`Trap`** (Abstract Superclass for traps):
* **`BounceTrap`**
* **`HoleTrap`**
* **`InverseTrap`**
* **`SpikeTrap`**
* **`StunTrap`**


## [UML Diagram](UMLdiagram.png) <sup><small><small>Click to open</small></small></sup>


## How To Run And Use The Game

### Requirements
- Java 17
- Gradle
- Desktop environment
- IntelliJ IDEA (recommended)

### How To Run The Game
To run the game, open the project in an IDE (e.g. IntelliJ IDEA) and navigate to  
[DesktopLauncher.java](desktop/src/de/tum/cit/fop/maze/DesktopLauncher.java).
This class serves as the entry point of the game. Run this file to start the game.

### Navigation

When the game is launched, the player is presented with the main menu, which offers the following options:
- Campaign
- Survival
- Achievements
- Settings
- Exit

When the player selects Campaign or Survival, they can choose to continue a previous game or start a new one.
In Survival mode, a Leaderboard option is also available.

When starting a new Campaign game, an introductory cutscene is shown.
The cutscene (as well as any other cutscene in the game) can be skipped by pressing any key.
After that, the gameplay begins.

### Gameplay

During gameplay, the player controls a character navigating through a maze.
The objective is to evade or destroy obstacles, collect the required key, and reach the exit without losing all lives.

The game consists of multiple stages that are completed one after another.

The player can pause the game at any time.
From the pause menu, the player can access the skill tree (Adaptation), shop (Supplies), settings, save or load the game, or return to the main menu.

### Controls
Default Controls:

| Action                         | Key        |
|--------------------------------|------------|
| Move Up                        | W          |
| Move Left                      | A          |
| Move Down                      | S          |
| Move Right                     | D          |
| Sprint                         | Left Shift |
| Open Console                   | /          |
| Zoom Out                       | Z          |
| Pause the Game / Close Console | ESC        |

Keys can be remapped in the Settings menu. The ESC key cannot be remapped.



## Features Beyond Minimal Requirements
 
### Combat 
* A complex combat system featuring [Player.java](core/src/de/tum/cit/fop/maze/objects/dynamicObjects/player/Player.java) and [Enemy.java](core/src/de/tum/cit/fop/maze/objects/dynamicObjects/mobs/Enemy.java). 
* Player can attack in all directions. 
* Enemies have several [states](core/src/de/tum/cit/fop/maze/objects/dynamicObjects/mobs/states), which change depending on player's actions in-game. They can attack and receive damage from the player. 
    * Upon being hit, enemies are knocked back, stunned for the duration of knock back, and have their HP decreased. 
    * On death enemies are guaranteed to drop [Coin.java](core/src/de/tum/cit/fop/maze/objects/loot/lootType/Coin.java) and [Exp.java](core/src/de/tum/cit/fop/maze/objects/loot/lootType/Exp.java). They also have a chance to drop consumable items. 
    * After being hit, HP values of enemies are displayed above their heads in the form of a health bar. 
* The combat is dynamic: 
  * Player's strength of attack, HP, attack frequency, attack hitbox etc. can be modified during gameplay via [SkillTree.java](core/src/de/tum/cit/fop/maze/screens/upgrades/SkillTree.java) and consumables from [Shop.java](core/src/de/tum/cit/fop/maze/screens/upgrades/Shop.java) or [Loot.java](core/src/de/tum/cit/fop/maze/objects/loot/Loot.java) from dead enemies.
  * Enemies' HP and attack also increases with each consecutive stage completed.

### Shop
[Shop.java](core/src/de/tum/cit/fop/maze/screens/upgrades/Shop.java) is an alternative way to get consumable items.
* It can be accessed from [PauseMenu.java](core/src/de/tum/cit/fop/maze/ui/pause/PauseMenu.java) by clicking on 'Supplies' button.
* Items can be bought with coins, which are dropped by enemies upon death.
### Presentation
A lot of self-drawn assets, music, sfx, custom programmed shaders, vignette etc.
* Assets in [assets](assets).
* Shaders programmed in [FullscreenShader.java](core/src/de/tum/cit/fop/maze/gfx/FullscreenShader.java) and [StarfieldShader.java](core/src/de/tum/cit/fop/maze/gfx/StarfieldShader.java).
### Achievement Screen
All unlocked achievements can be viewed in [AchievementsScreen.java](core/src/de/tum/cit/fop/maze/screens/statistics/AchievementsScreen.java) from [MenuScreen.java](core/src/de/tum/cit/fop/maze/MenuScreen.java).
* Locked achievements have their names hidden. Their icons are replaced with a lock icon. Descriptions on how to acquire them are visible.
* Unlocked achievements show their perspective icons, names and descriptions.
* Icons: ![achievements.png](assets/textures/achievements/achievements.png)
### Level Ups
Upon reaching an exp threshold, player's lvl goes up by 1.
* Leveling up replenishes maxHP, stamina, gives player 1 lvl Point.
* Lvl Points can be exchanged for upgrades via [SkillTree.java](core/src/de/tum/cit/fop/maze/screens/upgrades/SkillTree.java).
* Each lvl up increases the exp threshold, so leveling up becomes harder with time.
* Exp dropped from enemies increases with stages cleared to make progression more linear while also combating exp farming.

### Stamina
Stamina is a resource that, if not used, replenishes rapidly by itself.
* Can be used for sprinting.
* Can be used to increase FOV for a short period of time.
* Max Value, Drain Rate and Recovery Rate can all be modified via skill tree.
### Cheats (console commands outside of changing basic variables)
Cheats are special commands, that can be parsed into Command Line to grant the game unique properties.
* Handled by [GameCommandHandler.java](core/src/de/tum/cit/fop/maze/ui/console/GameCommandHandler.java).
  

| Special Commands  | Effects                                               |
|-------------------|-------------------------------------------------------|
| /noclip           | Player ignores collision                              |
| /clip             | Player doesn't ignore collision                       |
| /heal             | Heals the player to maxHP                             |
| /ignore           | Traps and enemies ignore player and deal no damage    |
| /no_ignore        | Traps and enemies don't ignore player and deal damage |
| /kill             | Kills all enemies on screen                           |
| /show_hitbox      | Shows player's and enemies' hitboxes                  |
| /hide_hitbox      | Hides player's and enemies' hitboxes                  |
| /show_enemy_vision | Shows enemies' vision radius                          |
| /hide_enemy_vision | Hides enemies' vision radius                          |




