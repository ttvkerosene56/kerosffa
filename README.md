# Kero's FFA

A lobby-portal free-for-all plugin for Paper 1.21.11+.

## Features

- Ops define a rectangular portal region with two corners.
- Standing in or on the portal region teleports the player to the FFA map.
- No join or leave command is required.
- Ops can set a fixed lobby respawn location.
- Ops can add FFA spawn points in-game.
- Players fight until death, then respawn in the lobby with their previous inventory, armor, and game mode.
- Supports separate per-server configuration for forked installations.

## Build

```bash
mvn package
```

The plugin jar is generated at `target/keros-ffa-1.2.0.jar`.

## Setup

1. Copy the jar into the server's `plugins` folder.
2. Start the server once to generate `plugins/KerosFFA/config.yml`.
3. Stand in the lobby world and define the portal region:

   ```text
   /ffa portal set <x1> <y1> <z1> <x2> <y2> <z2>
   ```

4. Optionally set a fixed lobby respawn:

   ```text
   /lobby set <x> <y> <z>
   ```

5. Stand in the FFA world and add spawn points:

   ```text
   /ffa spawn add <x> <y> <z>
   ```

6. Run `/ffa reload` or restart the server.

The portal commands use the player's current world for both corners. The region includes every block between the two corners, similar to a `/fill` selection. The plugin checks both the player's block and the block directly below them.

If no lobby spawn is set, players return to their individual pre-portal location after death. If a lobby spawn is set, everyone returns there instead. After returning, players must step off the portal region before they can enter again.

The commands save locations directly to `plugins/KerosFFA/config.yml`:

```yaml
lobby-spawn: "lobby_world,0,65,0"
portal-from: "lobby_world,0,64,0"
portal-to: "lobby_world,10,70,10"
spawns:
  - "ffa_world,0,64,0"
  - "ffa_world,10,64,10"
```

Location values use `world_name,x,y,z`. Kit entries use a Bukkit material name with an optional amount, such as `IRON_SWORD`, `BOW`, or `ARROW:16`. If `spawns` is empty, players use the current world's spawn.

## Commands

| Command | Permission | Description |
| --- | --- | --- |
| `/ffa portal set <x1> <y1> <z1> <x2> <y2> <z2>` | `kerosffa.admin` | Set the cuboid portal region in the current world |
| `/lobby set <x> <y> <z>` | `kerosffa.admin` | Set the fixed lobby respawn in the current world |
| `/ffa spawn add <x> <y> <z>` | `kerosffa.admin` | Add an FFA spawn in the current world |
| `/ffa list` | `kerosffa.list` | List online FFA players |
| `/ffa reload` | `kerosffa.reload` | Reload locations, kit, and messages |

The `kerosffa.admin` permission defaults to ops.

## Per-server forks

Copy this repository for each server you operate, then change `server-name`, `lobby-spawn`, `portal-from`, `portal-to`, `spawns`, `kit`, and `messages` in `src/main/resources/config.yml`. You can also change the plugin name and package in `plugin.yml` and the Java sources when creating a distinct fork.
