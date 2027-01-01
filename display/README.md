# display

Scoreboard, tab list, chat, and nametags.

## Build

```bash
mvn -pl display -am package
```

Install `core/target/Core.jar`, `rank/target/Rank.jar`, and `display/target/Display.jar`. Display depends on Core and
Rank at runtime (`plugin.yml` `depend: [Core, Rank]`).

On factions, also install Economy, Faction, and FactionsRealm. On hub, also install Hub. Display loads after those
plugins when they are present.

When Faction is enabled, public chat prefixes the speaker's faction tag, colored by the viewer's relation:
own faction green, ally light purple, truce aqua, enemy red, and neutral white. The tag includes the speaker's
faction role prefix, for example `&8&l[&a***BHello&8&l] &8&l<&4&lOwner&8&l> &4sanamomc &8&l» &fTest message`.
Players with no faction omit the brackets.

Main class: `com.kartersanamo.display.DisplayPlugin`.

## Runtime

Tab names, display names, and nametags use the player's rank format, for example
`&4&lOwner &r&4sanamomc`. Public chat uses the bracketed rank format from Rank, for example
`&8&l<&4&lOwner&8&l> &4sanamomc &8&l» &fTest message`. Nametag prefixes stay within 16 characters,
including color codes.

### Factions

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

### Hub

When Hub is enabled, Display uses the hub sidebar and tab list: player name, rank, network counts, and per-server
online status. The factions sidebar is not shown on hub.
