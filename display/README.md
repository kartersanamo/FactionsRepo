# display

Scoreboard, tab list, chat, and nametags.

## Build

```bash
mvn -pl display -am package
```

Install `core/target/Core.jar`, `rank/target/Rank.jar`, `economy/target/Economy.jar`, `faction/target/Faction.jar`,
`factionsrealm/target/FactionsRealm.jar`, and `display/target/Display.jar`. Display depends on those plugins at runtime
(`plugin.yml` `depend: [Core, Rank, Economy, Faction, FactionsRealm]`).

Main class: `com.kartersanamo.display.DisplayPlugin`.

## Runtime

The sidebar uses Core branding: primary/secondary colors, and `play.kartersanamo.com`. Title comes from FactionsRealm
identity (`Factions: Nature` by default). The tab header and footer use the same title, IP, ping, TPS, and online count.

With a faction:

```
Factions: Nature
4:14:19 AM | 12/27/26
┌ Player
│ Money: $0
│ Gold: 0
│ KDR: 0.00 (0)
│ Ping: 71ms | 20.0
└
┌ Null
│ Online: 1
│ Rank: #1
└
play.kartersanamo.com
```

Without a faction, the lower box tells the player to `/f create` or join a faction.

Public chat, tab names, display names, and nametags use the player's rank format, for example
`&4&lOwner &r&fsanamomc`. Nametag prefixes stay within 16 characters, including color codes.

Hub already owns its own sidebar and tab header, so Display leaves those to Hub. Chat, tab names, and nametags still
apply on Hub.
