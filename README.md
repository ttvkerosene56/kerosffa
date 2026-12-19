# Kero's FFA

A lobby-portal free-for-all plugin for Paper 1.21.11+.

## Features

- Ops define lobby portal blocks in `config.yml`.
- Standing on or inside a configured portal block teleports the player to the FFA map.
- No join or leave command is required.
- Players fight until death, then respawn at their pre-portal lobby location with their previous inventory, armor, and game mode.
- Configurable FFA spawn points, starting kit, game mode, server name, and messages.
- Supports separate per-server configuration for forked installations.

## Build

```bash
mvn package
```

The plugin jar is generated at `target/keros-ffa-1.1.0.jar`.

## Setup

1. Copy the jar into the server's `plugins` folder.
2. Start the server once to generate `plugins/KerosFFA/config.yml`.
3. Set `portal-blocks` to the materials used for the lobby portal.
4. Place those blocks in the lobby.
5. Configure the FFA `spawns`, `kit`, and `server-name`.
6. Run `/ffa reload` or restart the server.

Portal blocks can be any Bukkit material, for example:

```yaml
portal-blocks:
  - NETHER_PORTAL
  - END_PORTAL
```

The plugin checks both the block a player is standing in and the block directly below them. After death, players must step off a portal block before they can enter again.

FFA spawn entries use `world_name,x,y,z`, for example:

```yaml
spawns:
  - "ffa_world,0,64,0"
  - "ffa_world,10,64,10"
  - "ffa_world,-10,64,-10"
```

Kit entries use a Bukkit material name with an optional amount, such as `IRON_SWORD`, `BOW`, or `ARROW:16`. If `spawns` is empty, players use the world spawn.

## Commands

| Command | Permission | Description |
| --- | --- | --- |
| `/ffa list` | `kerosffa.list` | List online FFA players |
| `/ffa reload` | `kerosffa.reload` | Reload portal blocks, spawns, kit, and messages |

## Per-server forks

Copy this repository for each server you operate, then change `server-name`, `portal-blocks`, `spawns`, `kit`, and `messages` in `src/main/resources/config.yml`. You can also change the plugin name and package in `plugin.yml` and the Java sources when creating a distinct fork.
