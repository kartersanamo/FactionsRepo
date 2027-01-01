# rank

Server ranks for chat, nametags, tab color, the `/ranks` GUI, and Permission.

## Build

```bash
mvn -pl rank -am package
```

Install `core/target/Core.jar`, `database/target/Database.jar`, and `rank/target/Rank.jar`. Rank depends on Core and
Database at runtime (`plugin.yml` `depend: [Core, Database]`).

Main class: `com.kartersanamo.rank.RankPlugin`.

## Ladder

Player ranks, lowest to highest:

1. Member
2. Sprout
3. Bloom
4. Grove
5. Cedar
6. Sequoia
7. Sequoia+
8. Elder

Staff ranks, lowest to highest:

1. Helper
2. Moderator
3. Senior Moderator
4. Junior Administrator
5. Administrator
6. Senior Administrator
7. Manager
8. Developer
9. Owner

Each rank inherits the one below it. Permission nodes follow that chain. New players start as Member.

`/ranks` shows only the player ladder. Hover a rank to see its perks and commands. Those lines live under `perks` and
`commands` in `plugins/Rank/config.yml`.

## Runtime

- Config: `plugins/Rank/config.yml`
- Player ranks: `rank` MySQL database
- Chat, tab, display names, and nametags use `{color}&l{Rank} &r&f{ign}`, for example `&4&lOwner &r&fsanamomc`
- Nametag prefixes stay within 16 characters, including color codes, because 1.8 clients disconnect on longer team
  prefixes. Long staff rank names are shortened on the nametag only.

## Commands

| Command                    | Purpose                                     |
|----------------------------|---------------------------------------------|
| `/rank [player]`           | Open the ranks GUI, or show a player's rank |
| `/rank info [player]`      | Show a player's rank                        |
| `/ranks`                   | Open the player ranks GUI with perks        |
| `/ranks list`              | List player ranks and perks in chat         |
| `/setrank <player> <rank>` | Set a player's rank (`rank.admin`)          |
| `/promoterank <player>`    | Move a player up one rank (`rank.admin`)    |
| `/demoterank <player>`     | Move a player down one rank (`rank.admin`)  |
| `/rankplugin reload`       | Reload rank config (`rank.admin`)           |

`/setrank` accepts ids, display names, and aliases such as `sequoia+`, `mod`, and `admin`.

## API

```java
RankAPI.getRank(uuid);
RankAPI.getDisplayName(uuid);
RankAPI.getRanks();
RankAPI.inheritChain("sequoia-plus");
RankAPI.setRank(uuid, name, "elder");
```

`PlayerRankChangeEvent` fires after a rank change so Permission can refresh that player.
