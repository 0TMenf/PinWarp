# PinWarp ⛳

**A full-featured warp system for your server — 100% GUI driven, no commands to memorize!**

PinWarp is a modern warp plugin for Bukkit/Spigot servers: players can create their own warps, charge teleport fees, rent pinned slots, rate warps with stars, and compete for the ranking with a heat system. It supports **BungeeCord / Velocity cross-server teleportation**, **MySQL / SQLite / YAML storage backends**, **MiniMessage formatting**, **pre-teleport commands**, **offset random teleporting** and **full data backups** — with full Bedrock player support via Floodgate forms.

> Requires Spigot / Paper 1.20+ (Java 17+).

---

## ✨ Features

| Feature | Description |
|---|---|
| 🖱️ Full GUI | Main menu / warp actions / rating / teleport confirm / payment — all in GUI |
| 💾 3 storage backends | YAML (default) / SQLite (zero-config local) / MySQL (cross-server shared), switchable in config — **with automatic migration in any direction since 1.4.1** |
| ⭐ Warp rating | 1-5 star ratings; one rating per player per warp, can be changed or removed |
| 🔥 Heat system | heat = visits + upvotes − downvotes + paid boosts; lists sorted by heat |
| 💰 Paid upvote/downvote | Spend money or points to raise/lower a warp's heat and ranking |
| 🌐 Cross-server | Teleport between servers on BungeeCord / Velocity networks |
| 📜 Pre-teleport commands | Console commands executed before teleporting, with `%player%` `%warp%` placeholders |
| 🎨 MiniMessage | Toggleable support for gradients, rainbows and hex colors |
| 🗂️ Backups | One-command or automatic full backups into the `backUp` folder with auto-cleanup |
| 🎲 Offset teleporting | Per-warp offset radius — players land at a random safe spot in range |
| 🎫 Teleport fees | Owners set prices; income can go to the owner; free whitelist + `pinwarp.free` permission |
| 📱 Bedrock support | Floodgate players get native Bedrock form UIs |
| 🏷️ Pinned slots | Rent the top slots of the warp list for a configurable number of days |
| 🪝 Integrations | Vault (economy), PlayerPoints (points), PlaceholderAPI |

---

## 📦 Installation

### Game servers
1. Drop `PinWarp-1.4.0.jar` into the `plugins` folder of every server.
2. (Optional) Install **Vault + an economy plugin**, **PlayerPoints**, **PlaceholderAPI** and/or **floodgate**.
3. Restart the server.

### Proxy (optional, for cross-server)
- BungeeCord: put `PinWarp-Proxy-Bungee-1.4.0.jar` into the proxy's `plugins` folder.
- Velocity: put `PinWarp-Proxy-Velocity-1.4.0.jar` into the proxy's `plugins` folder.
- On each server set `cross-server.server-name` to the name registered on the proxy and enable `cross-server.enable: true`.
- Shared data: set `storage.type` to `MYSQL` and point every server at the same database.

---

## 🖥️ Player usage (100% GUI)

1. Type `/pw` to open the main menu.
2. **Left-click a warp to teleport instantly**; **right-click a warp** to open the action menu:
   - ✔ **Teleport** (paid warps show a confirmation with the price and your balance)
   - ⭐ **Rate** (1-5 stars, removable)
   - ▲ **Upvote** / ▼ **Downvote** (paid heat changes)
3. Bottom row of the main menu: **Create / Rename / Change icon / My warps / Delete**.

Commands remain available for power users and admins:

| Command | Description |
|---|---|
| `/pw` | Open the warp menu |
| `/pw create <name>` | Create a warp at your position |
| `/pw list [page]` | Text list |
| `/pw tp <name>` | Teleport directly |
| `/pw setprice <name> <price>` | Set the teleport price |
| `/pw me` | My warps |
| `/pw top` | Pin one of my warps |
| `/pw admin ...` | Admin commands (see below) |

### Admin commands
```
/pw admin delete <warp>              Force delete a warp
/pw admin seticon <warp> <material|hand>  Change icon
/pw admin setprice <warp> <price>    Change teleport price
/pw admin offset <warp> <radius>     Set offset radius (random teleport)
/pw admin info <warp>                Show details (heat, ratings, ...)
/pw admin untop <warp>               Remove a pin
/pw admin backup                     Full backup into backUp/
/pw admin reload                     Reload config and data
```

---

## 🔐 Permissions

| Permission | Default | Description |
|---|---|---|
| `pinwarp.use` | true | Use the warp system |
| `pinwarp.free` | false | Free teleport to paid warps |
| `pinwarp.admin` | op | All admin permissions (children below) |
| `pinwarp.admin.delete` / `.seticon` / `.setprice` / `.offset` / `.info` / `.untop` / `.backup` / `.reload` | op | Individual admin actions |

---

## ⚙️ Key configuration (config.yml)

```yaml
storage:
  type: YAML          # YAML / SQLITE / MYSQL

minimessage:
  enable: false       # MiniMessage gradients / rainbows / hex colors

rating:
  enable: true

heat:
  enable: true
  up-amount: 10
  vault:
    up-price: 500
    down-price: 500

teleport:
  commands: []        # e.g. "effect give %player% minecraft:slow_falling 10 0"

teleport-cost:
  enable: true
  pay-owner: true
  free-whitelist: []

cross-server:
  enable: false
  server-name: server1

offset:
  default-radius: 0
  max-radius: 50

backup:
  on-enable: true
  keep: 10
```

Switching storage (free migration): change `storage.type`, restart the server. If the new storage is empty, the plugin automatically detects data in any other backend (MySQL / SQLite / YAML) and imports warps, prices, ratings and heat in full; the source is marked as migrated (renamed files/tables). Disable with `storage.migrate: false`.

---

## 🌐 How cross-server works

- Warps remember the server they were created on. Clicking a warp hosted on another server routes the player through the proxy (via the `pinwarp:proxy` plugin-message channel handled by PinWarp-Proxy) and teleports them on arrival.
- Combine with **MySQL storage** so all servers read/write the same warp data.

---

## 🗂️ Backups

- Automatic on every server start into `plugins/PinWarp/backUp/backup-<timestamp>.zip`.
- Manual: `/pw admin backup`.
- Only the most recent `backup.keep` archives are kept.

---

## 🤝 Compatibility

| Plugin | Purpose | Required? |
|---|---|---|
| Vault | Money economy | Optional |
| PlayerPoints | Points economy | Optional |
| PlaceholderAPI | Placeholders | Optional |
| floodgate | Bedrock forms | Optional |
| PinWarp-Proxy | Cross-server teleport | Required for cross-server |

## 📄 License

See the LICENSE file in the repository.

## 💬 Support

Open an issue with your console error and server version.
