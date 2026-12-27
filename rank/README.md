# rank

Server rank registry. Defines the ranks Permission can grant nodes to, stores each player's rank, and exposes `RankAPI`.

## Build

```bash
mvn -pl rank -am package
```

Install `core/target/Core.jar`, `database/target/Database.jar`, and `rank/target/Rank.jar`. Rank depends on Core and
Database at runtime (`plugin.yml` `depend: [Core, Database]`).

Main class: `com.kartersanamo.rank.RankPlugin`.

## Runtime

- Config: `plugins/Rank/config.yml`
- Player ranks: `rank` MySQL database
- Permission nodes are stored and applied by the Permission plugin, using this rank list and inherit chain

## Commands

| Command                    | Purpose                            |
|----------------------------|------------------------------------|
| `/rank [player]`           | Show a player's rank               |
| `/ranks`                   | List ranks from config             |
| `/setrank <player> <rank>` | Set a player's rank (`rank.admin`) |
| `/rankplugin reload`       | Reload rank config (`rank.admin`)  |

## API

```java
RankAPI.getRank(uuid);
RankAPI.getRanks();
RankAPI.inheritChain("vip");
RankAPI.setRank(uuid, name, "admin");
```

`PlayerRankChangeEvent` fires after a rank change so Permission can refresh that player.
