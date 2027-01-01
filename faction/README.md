# faction

Core factions plugin: faction entities, players, claims, relations, and `/f` commands.

## Build

```bash
mvn -pl faction -am package
```

Install `core/target/Core.jar`, `database/target/Database.jar`, `rank/target/Rank.jar`, `economy/target/Economy.jar`,
and `faction/target/Faction.jar`. ACF is shaded from the parent POM (`com.kartersanamo.libs.aikar`). Faction depends on
Core, Database, Rank, and Economy (`plugin.yml` `depend: [Core, Database, Rank, Economy]`).

Main class: `com.kartersanamo.faction.FactionPlugin` (`plugin.yml`).

## Runtime

- Persists to the `faction` MySQL database (load on enable, save on disable and after changes). An existing
  `factions.yml` is imported once, then renamed to `factions.yml.migrated`.
- Config: `plugins/Faction/config.yml`. `power-per-member` is the max power each main member adds (default 20).
  Shield windows use `shield.duration-hours` (default 7), `shield.first-activation-delay-hours` (default 24), and
  `shield.timezone`. Award amounts and intervals live under `base-points`, `pvp-points`, and `expedition-points`.
  `/f top` opens `FTopGUI`, ranked by Base Points, with PVP and Expedition boards.
- Player text is hardcoded in `Messages`. `/f reload` reloads faction data and config from disk.
- Claim protection (bypass via `/f bypass`).
- Autoclaim, faction/ally chat, and fly-in-claims via `FactionListener`.

## Messaging API

Commands own player messages. Mutation APIs on `FactionSystem` return `FactionResult`; subcommands map each outcome to a
hardcoded message key. Query helpers (`getFaction`, `hasInvite`, `isValidFactionName`, etc.) stay boolean/`null`.

```java
FactionResult result = factionSystem.setHome(player);
switch (result) {
    case SUCCESS:
        msg(player, "home.set");
        break;
    case NOT_YOUR_CLAIM:
        msg(player, "home.not-your-claim");
        break;
    // ...
}

// Listeners / non-command code may still use:
factionSystem.getMessages().send(player, "claim.protected");
factionSystem.broadcastToFaction(faction, "announce.format", "player", name, "message", text);
```

Placeholders use `%name%`. `%prefix%` is always injected.

## Commands

Membership: `create`, `join`, `leave`, `disband`, `invite`, `alt`, `invites`, `deinvite`, `open`, `roster`, `reserve`

Roles: `kick`, `ban`, `promote`, `coleader`, `mod`, `owner`, `ownerlist`, `defaultrank`, `title`, `perms`

Relations: `ally`, `enemy`, `truce`, `peaceful`

Relation colors (via `FactionSystem.getRelation` / `getRelationColor`): self green, ally light purple, truce aqua, enemy
red, neutral white. Public chat tags come from `FactionSystem.getChatTag`, for example `&8&l[&a***Hello&8&l]`, including
the speaker's role prefix.

Claims: `claim [radius]`, `unclaim [radius]`, `unclaimall`, `autoclaim`, `map`, `showclaims`, `seechunk`, `setbase`,
`shield [time]`, `setcore`, `core`,
`corner`, `safeunclaimall`, `warzoneunclaimall`

Teleport: `sethome`, `Home`, `delhome`, `setwarp`, `warp`, `stuck`, `wild`, `fly`, `near`, `coords`

Economy: `money`, `power`, `powerboost`, `points`, `tnt`, `tntfill`, `vault`, `chest`, `viewchest`, `boosters`, `givebooster`, `upgrades`, `setmaxvaults`

Info: `show`/`who`, `help`, `list`, `top [base|pvp|expedition|land|power]`, `desc`, `tag`, `rules`, `announce`, `chat`,
`scoreboard`, `logins`, `logs`, `status`, `version`. Hover a member name on `/f who` to see username, rank, balance,
last seen, and power.

Admin: `saveall`, `reload`, `bypass`, `chatspy`, `config`, `debug`, `grace`, `permanent`, `strikes`,
`/factioncore view|regen`

Misc: `bundle`

## Package layout

| Package | Purpose |
|---------|---------|
| `com.kartersanamo.faction` | Plugin bootstrap (`FactionPlugin`) |
| `com.kartersanamo.faction.commands.faction.membership` | Create, join, leave, invites, roster, open/reserve |
| `com.kartersanamo.faction.commands.faction.role` | Ranks, promote, kick/ban, permissions, titles |
| `com.kartersanamo.faction.commands.faction.relation` | Ally, enemy, truce, peaceful |
| `com.kartersanamo.faction.commands.faction.claim` | Claim/unclaim, map, seechunk, corner |
| `com.kartersanamo.faction.commands.faction.teleport` | Homes, warps, stuck, wild, fly, coords, near |
| `com.kartersanamo.faction.commands.faction.economy` | Money, vaults, chest, TNT, power, boosters, upgrades |
| `com.kartersanamo.faction.commands.faction.info` | Show, list, top, help, chat, tag, rules, logs |
| `com.kartersanamo.faction.commands.faction.admin` | Reload, save, config, debug, bypass, strikes, grace |
| `com.kartersanamo.faction.commands.faction.misc` | Bundle |
| `com.kartersanamo.faction.systems` | `FactionSystem` facade (public API) delegating to the subsystems below |

`systems` subsystems (each takes a `FactionRegistry`):

| Class               | Purpose                                                                                    |
|---------------------|--------------------------------------------------------------------------------------------|
| `FactionRegistry`   | Shared state (factions, claims, invites, reserved names), lookups, persistence, broadcasts |
| `MembershipService` | Create/leave/disband, invites, join, kick/ban, open, description, rules, rename            |
| `RoleService`       | Default rank, titles, promote, set role, transfer leadership                               |
| `RelationService`   | Ally/enemy/truce relations, peaceful, permanent, grace                                     |
| `ClaimService`      | Claim/unclaim, unclaim all, base claim, `canBuild`                                         |
| `HomeWarpService`   | Home, warps, wild/stuck/corner teleport locations                                          |
| `EconomyService`    | Money, TNT, points, power boost, strikes, max vaults                                       |
| `CoreService`       | Faction Core placement, pickup, and raids                                                  |
| `PointAwardService` | Activity point awards from `config.yml`; requires a placed core                            |
| `ShieldService`     | Timed faction shields, 24h first-activation delay, base-claim explosion lock               |
