# Kero's FFA

A configurable free-for-all plugin for Paper 1.21.11+.

## Features

- Join, leave, and list FFA players with `/ffa`.
- Configurable spawn points, starting kit, game mode, server name, and messages.
- Respawns active players at a random configured spawn with a fresh kit.
- Restores each player's previous location, inventory, armor, and game mode when they leave or the plugin stops.
- Supports separate per-server configuration for forked installations.

## Build

```bash
mvn package
```

The plugin jar is generated at `target/keros-ffa-1.0.0.jar`.

## Setup

1. Copy the jar into the server's `plugins` folder.
2. Start the server once to generate `plugins/KerosFFA/config.yml`.
3. Configure the server name, spawn points, and kit.
4. Run `/ffa reload` or restart the server.

Spawn entries use `world_name,x,y,z`, for example:

```yaml
spawns:
  - "world,0,64,0"
  - "world,10,64,10"
  - "world,-10,64,-10"
```

Kit entries use a Bukkit material name with an optional amount, such as `IRON_SWORD`, `BOW`, or `ARROW:16`. If `spawns` is empty, players use the world spawn.

## Commands

| Command | Permission | Description |
| --- | --- | --- |
| `/ffa join` | `kerosffa.join` | Join the FFA |
| `/ffa leave` | `kerosffa.leave` | Leave the FFA and restore your previous state |
| `/ffa list` | `kerosffa.list` | List online FFA players |
| `/ffa reload` | `kerosffa.reload` | Reload the configuration |

## Per-server forks

Copy this repository for each server you operate, then change `server-name`, `spawns`, `kit`, and `messages` in `src/main/resources/config.yml`. You can also change the plugin name and package in `plugin.yml` and the Java sources when creating a distinct fork.
