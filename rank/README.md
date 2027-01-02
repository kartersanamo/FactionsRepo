# rank

Server ranks for Display, the `/ranks` GUI, and Permission.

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

1. Builder
2. Helper
3. Moderator
4. Senior Moderator
5. Junior Administrator
6. Administrator
7. Senior Administrator
8. Manager
9. Developer
10. Owner

Media ranks, lowest to highest:

1. Streamer
2. Youtuber
3. Partner

Player ranks and Helper-and-above staff ranks inherit the rank below them. Builder is cosmetic staff: it sits under
Helper, inherits nothing, and grants no extra permissions. Media ranks are display-only: they are not staff, not on
the player progression ladder, inherit nothing, and grant no extra permissions. Youtuber shows as `&c&lYou&f&lTube`.
Permission nodes follow the inherit chain. New players start as Member.

`/ranks` shows only the player ladder. Hover a rank to see its perks and commands. Those lines live under `perks` and
`commands` in `plugins/Rank/config.yml`. Media ranks are assigned with `/setrank` and skipped by `/promoterank`
and `/demoterank`.

## Runtime

- Config: `plugins/Rank/config.yml`
- Player ranks: `rank` MySQL database
- Tab and display names use `{prefix}&r{color}{ign}`, for example `&4&lOwner &r&4sanamomc`
- Public chat uses `&8&l<{color}&l{display-name}&8&l> {color}{ign}`, for example `&8&l<&4&lOwner&8&l> &4sanamomc`
- Youtuber tab and display names use `&c&lYou&f&lTube &r&c{ign}`
- Nametag prefixes stay within 16 characters, including color codes, because 1.8 clients disconnect on longer team
  prefixes. Long staff rank names are shortened on the nametag only.
- Display applies chat, tab names, display names, and nametags from these rank formats.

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

`/setrank` accepts ids, display names, and aliases such as `sequoia+`, `mod`, `admin`, and `yt`.

## API

```java
RankAPI.getRank(uuid);
RankAPI.getDisplayName(uuid);
RankAPI.

getChatName(uuid);
RankAPI.getRanks();
RankAPI.inheritChain("sequoia-plus");
RankAPI.setRank(uuid, name, "elder");
RankAPI.storedPlayers();
```

`PlayerRankChangeEvent` fires after a rank change so Permission and Display can refresh that player.
