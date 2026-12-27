# scoreboard

Per-player factions sidebar. Updates every second.

## Build

```bash
mvn -pl scoreboard -am package
```

Install `core/target/Core.jar` and `scoreboard/target/Scoreboard.jar`. Also install Economy, Faction, and FactionsRealm
when those plugins should fill in live values.

Main class: `com.kartersanamo.scoreboard.ScoreboardPlugin`.

## Runtime

The board uses Core branding: primary/secondary colors, and `play.kartersanamo.com`. Title comes from FactionsRealm
identity (`Factions: Nature` by default).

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

Hub already owns its own sidebar, so this plugin stays off when Hub is enabled.
