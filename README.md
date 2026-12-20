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
- Rank system, premium kits on cooldowns, and crates that unlock kits (see below).

## Build

```bash
mvn package
```

The plugin jar is generated at `target/keros-ffa-1.3.0.jar`.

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

Location values use `world_name,x,y,z`. Kit entries use a Bukkit material name with an optional amount, such as `IRON_SWORD`, `BOW`, or `ARROW:16`. Entries can also use `altar:<key>` (for example `altar:hyperion`) to give built-in Altar items in the default kit. If `spawns` is empty, players use the current world's spawn.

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

## Ranks, premium kits and crates

Everything lives in `plugins/KerosFFA/premium.yml` (ranks, kits, crates, messages). Player data (ranks, cooldowns, one-time kit uses, crate keys, crate blocks) is saved in `plugins/KerosFFA/data.yml`. `/ffa reload` reloads both.

**Ranks.** There are 3 ranks (`rank1`, `rank2`, `rank3`, lowest to highest) plus "no rank". Rename them by editing `name` in `premium.yml` (and `default-rank-name` for no rank). Keep the ids as they are. A player's rank is the higher of the one set with `/rank set <player> <rank|none>` (id or name works), or the highest `kerosffa.rank.<id>` permission they have, so LuckPerms groups work. Ops count as top rank.

**Kits.** Each kit has a minimum rank (`none` = everyone) and a cooldown in seconds. `/kit` opens the menu.
- In the lobby, picking a kit selects it. It replaces the default kit the next time you enter the FFA, and the cooldown starts then.
- Inside the FFA, picking a kit gives it right away and starts the cooldown.
- Item format: `MATERIAL[:amount[:enchant=level,...]]`, for example `DIAMOND_SWORD::sharpness=3`. Armor is auto-equipped.
- `altar:<key>[:amount]` entries (for example `altar:hyperion`) add built-in Altar items to a kit (code from Altar 1.4.0 by CatAdmirer, in `com.keros.ffa.altar`). Available keys: `hyperion`, `bloodlust`, `frostscythe`, `boneblade`, `nightpiercer`, `vulcancrossbow`, `wandofillusion`, `pureblade`, `windweaver`, `copperpick`, `crazyslots`, `fabricator`, `illusioncore`, `vulcanskull`, `vampireshard`, `hyperionshard`, `wardenheart`, `weaponhandle`, `nightpiercershard`.
- The Altar **ability listeners are bundled too** and registered on enable, so the items work as in Altar. Ability tunables and per-mob illusion settings live at the bottom of `config.yml`. The Wand of Illusion disguises need the [LibsDisguises](https://www.spigotmc.org/resources/libs-disguises.32453/) plugin (with PacketEvents); without it those abilities are disabled with a warning. Altar's block-crafting system (`/altar`, altar blocks and recipes) is not included.
- `crate-only: true` kits can only be used through one-time uses.

**Daily rank rewards.** Each rank gives crate keys once a day (`daily.cooldown-hours`). Set the rewards per rank in `premium.yml` under `daily-rewards` (crate id and amount), so you can change them whenever your prices change, then run `/ffa reload`. Players get the rewards of their current rank only (they don't stack). With `daily.auto-claim: true` keys arrive automatically on join and while online; set it to `false` and players use `/daily`.

**Crate keys** are a saved number per player and crate, not items. Give them with `/crate give`, check them with `/crate keys`.

**Crates.** Right-click or left-click a crate block (or run `/crate open <crate>`) to open a 3-row GUI with the crate's kits in the middle row. Click one to spend 1 key and get **one use** of that kit. A one-time use ignores rank and cooldown and is used up when you get the kit. Winning the same kit twice gives 2 uses. To place a crate, look at a block and run `/crate set <crate>`.

| Command | Permission | Description |
| --- | --- | --- |
| `/kit [name]` | `kerosffa.kit` (default) | Open the kit menu or pick a kit |
| `/kit give <player> <kit> [amount]` | `kerosffa.admin` | Give one-time uses of a kit |
| `/kit reset <player> <kit>` | `kerosffa.admin` | Reset a kit cooldown |
| `/rank` / `/rank list` / `/rank get <player>` | none | View ranks |
| `/rank set <player> <rank\|none>` | `kerosffa.admin` | Set or clear a player's rank |
| `/daily` / `/daily info` | `kerosffa.daily` (default) | Claim your daily reward / see every rank's rewards |
| `/crate keys [player]` | none (`kerosffa.admin` to view others) | Show crate key balances |
| `/crate list` / `/crate open <crate>` | none | List crates / open a crate GUI |
| `/crate give\|take <player> <crate> [amount]` | `kerosffa.admin` | Add or remove crate keys |
| `/crate set <crate>` / `/crate remove` | `kerosffa.admin` | Turn the block you look at into a crate, or remove it |
