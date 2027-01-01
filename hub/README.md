# hub

Lobby plugin: join inventory and clickable hub items.

## Build

```bash
mvn -pl hub -am package
```

Install `core/target/Core.jar`, `database/target/Database.jar`, `rank/target/Rank.jar`, `display/target/Display.jar`,
and `hub/target/Hub.jar`. Hub depends on Core, Database, and Rank at runtime (`plugin.yml`
`depend: [Core, Database, Rank]`). Display draws the hub sidebar and tab list.

Main class: `com.kartersanamo.hub.HubPlugin`.

## Runtime

- Config: `plugins/Hub/config.yml`
- Realm cache: `hub` MySQL database

On join, Hub sends the hardcoded welcome lines with `%player%` and branding placeholders, clears the inventory, and
gives
`HubItems.SERVER_SELECTOR` in slot 4. "terms of service" and "privacy policy" in that message open the URLs from
`Brand`. Items are identified with Core NBT ids, not material type.

## Custom items

One class per item under `com.kartersanamo.hub.item`, listed on the `HubItems` enum. Register the enum in
`HubPlugin.onEnable`:

```java
CustomItems.register(this, HubItems.class);
```

Name, lore, and material live on the item class. Pass the slot when giving. The selector overrides Core restriction
flags so it cannot be moved, dropped, picked up, crafted, or used on entities:

```java
HubItems.SERVER_SELECTOR.give(player, 4);
```

| Item            | Enum                       | Id                |
|-----------------|----------------------------|-------------------|
| Server selector | `HubItems.SERVER_SELECTOR` | `server-selector` |

The selector menu sends players to Bungee servers `dev-1` and `dev-2` with `BungeeUtil.connect`. Those names must match
the proxy config.

Factions age and identity come from `FactionsRealm` on the backend named by `factions-server` (default `dev-1`). Hub
forwards a query on channel `FactionsRealm` and caches the last reply in the `hub` database. A player must
be online on that backend for a live refresh. Install `FactionsRealm.jar` on factions/dev, not on Hub.
