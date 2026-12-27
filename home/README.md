# home

Player homes plugin: set/teleport/delete homes, GUIs, and admin management.

## Build

```bash
mvn -pl home -am package
```

Install `core/target/Core.jar`, `database/target/Database.jar`, and `home/target/Home.jar`. Home depends on Core and
Database at runtime (`plugin.yml` `depend: [Core, Database]`).

Main class: `com.kartersanamo.home.HomePlugin`.

## Runtime

- Config: `plugins/Home/config.yml`
- Homes: `home` MySQL database. An existing `plugins/Home/homes/` folder is imported once, then renamed to
  `homes.migrated`.
- `/homeplugin reload` reloads config (`home.reload`)

Call sites use the core YAML API: `HomePlugin.config()`. Player text is hardcoded in `HomeMessages` and the command/menu
classes.

## Commands

| Command                      | Purpose                         |
|------------------------------|---------------------------------|
| `/sethome <name>`            | Create or move a home           |
| `/home <name>`               | Teleport to a home              |
| `/deletehome <name>`         | Delete a home (`delhome`, `dh`) |
| `/homes`                     | Open the homes GUI              |
| `/renamehome <name> <new>`   | Rename a home                   |
| `/movehome <name>`           | Move a home to your location    |
| `/edithome <name>`           | Open the manage-home GUI        |
| `/homeinfo <name>`           | Print home details              |
| `/adminhomes [player]`       | Admin GUI (`home.admin`)        |
| `/homeplugin reload`         | Reload config                   |
| `/homeplugin admin [player]` | Same as `/adminhomes`           |
