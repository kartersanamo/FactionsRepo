# permission

Rank permission manager. Stores permission nodes on ranks from the Rank plugin and applies them to players.

This is the core of LuckPerms-style rank permissions: grant, deny, inherit, wildcards, and live checks.

## Build

```bash
mvn -pl permission -am package
```

Install `core/target/Core.jar`, `database/target/Database.jar`, `rank/target/Rank.jar`, and
`permission/target/Permission.jar`. Permission depends on Core, Database, and Rank (`plugin.yml`
`depend: [Core, Database, Rank]`).

Main class: `com.kartersanamo.permission.PermissionPlugin`.

## Runtime

- Config: `plugins/Permission/config.yml`
- Rank nodes: `permission` MySQL database
- A player receives the nodes of their Rank, plus every rank in that rank's inherit chain
- `*` grants every node. `plugin.*` grants that plugin's nodes. A more specific node overrides a wildcard
- First enable seeds `owner` with `*` when the permission table is empty

## Commands

All `/perm` commands require `permission.admin` (op by default). Aliases: `/perms`, `/permission`.
`/permmanager` opens the permission GUI. Owner rank can open it even without `permission.admin`.
Aliases: `/pmanager`, `/permgui`.

| Command                                   | Purpose                                  |
|-------------------------------------------|------------------------------------------|
| `/perm`                                   | Help                                     |
| `/permmanager`                            | Open the permission manager GUI          |
| `/perm ranks`                             | List ranks and node counts               |
| `/perm list [rank]`                       | List a rank's nodes                      |
| `/perm info <player>`                     | Show a player's rank and effective nodes |
| `/perm give <rank> <permission>`          | Grant a node                             |
| `/perm take <rank> <permission>`          | Remove a node                            |
| `/perm deny <rank> <permission>`          | Explicitly deny a node                   |
| `/perm check <player\|rank> <permission>` | Check a node                             |
| `/perm clear <rank>`                      | Clear a rank's own nodes                 |
| `/perm reload`                            | Reload Rank config and permission data   |

## API

```java
PermissionAPI.has(player, "core.commands.fly");
PermissionAPI.

give("sequoia","home.extra");
PermissionAPI.

checkRank("administrator","factions.admin");
```

Other plugins should keep using Bukkit `player.hasPermission(...)`. Permission injects those checks.
