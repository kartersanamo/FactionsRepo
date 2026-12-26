# factionsrealm

Realm metadata for a factions or dev backend: identity, map start, and grace. Install this jar on factions/dev only.
Hub does not load this plugin.

## Build

```bash
mvn -pl factionsrealm -am package
```

Install `core/target/Core.jar` and `factionsrealm/target/FactionsRealm.jar`. Depends on Core at runtime (`plugin.yml`
`depend: [Core]`).

Main class: `com.kartersanamo.factionsrealm.FactionsRealmPlugin`.

## Runtime

- Config: `plugins/FactionsRealm/config.yml`

| Key                                   | Purpose                                                |
|---------------------------------------|--------------------------------------------------------|
| `identity.game` / `theme` / `version` | Display name pieces, e.g. Factions / Nature / 1.8.9    |
| `map.started-at`                      | Unix millis. `0` stamps now on first enable            |
| `grace.duration-hours`                | Map grace length from `started-at`. `0` disables grace |
| `hub-server`                          | Bungee name Hub listens on. Default `hub`              |

Other plugins on the same backend can read `FactionsRealmPlugin.getInstance()` for start time, age, identity, and
`FactionsRealmPlugin.isGrace()`. Faction grace (`/f grace`) stays in the Faction module.

## Hub lookup

Hub asks this plugin for status over BungeeCord `Forward` on channel `FactionsRealm`. A player must be online on both
Hub and the factions/dev server for a live query. Hub caches the last status so age still displays after that.
Set an existing map's `map.started-at` before first enable if you do not want it stamped to now.
