# PinWarp ⛳

**为你的服务器打造的全功能地标系统 —— 全程 GUI 操作，玩家无需记忆任何指令！**

PinWarp 是一款现代化的 Bukkit/Spigot 地标（Warp）插件：玩家可以创建自己的地标、给它定价收费、置顶推广、打分评价、用热力值互相竞争排名。支持 **BungeeCord / Velocity 跨服传送**、**MySQL / SQLite / YAML 三种存储**、**MiniMessage 富文本**、**传送前指令**、**偏移量随机传送** 和 **全量数据备份**，同时兼容基岩版玩家（Floodgate 表单）。

> 支持版本：Spigot / Paper 1.20+（Java 17+ 运行环境）

---

## ✨ 功能总览

| 功能 | 说明 |
|---|---|
| 🖱️ 全程 GUI | 主菜单 / 地标操作 / 评分 / 传送确认 / 支付 全部图形化，无需记忆指令 |
| 💾 三种存储 | YAML（默认）/ SQLite（本地零配置）/ MySQL（跨服共享），配置切换，**1.4.1 起支持任意方向自动迁移** |
| ⭐ 地标评分 | 1-5 星打分，同一玩家同一地标仅一个评分，可修改/撤销 |
| 🔥 热力值系统 | 热力值 = 访问量 + 好评 − 差评 + 付费增量，列表按热力值排序 |
| 💰 付费顶/踩 | 花费金币或点券为地标加/减热力值，让好地标置顶曝光 |
| 🌐 跨服传送 | BungeeCord / Velocity 群组服跨服传送（需配套代理端插件） |
| 📜 传送前指令 | 传送前以控制台执行自定义指令，支持 `%player%` `%warp%` 占位符 |
| 🎨 MiniMessage | 开关式支持 `<gradient>` 渐变、`<rainbow>` 彩虹、十六进制颜色 |
| 🗂️ 全量备份 | 一键/启动时备份到 `backUp` 文件夹，自动清理旧备份 |
| 🎲 偏移随机传送 | 地标可设置偏移半径，玩家落在范围内随机安全点 |
| 🎫 传送收费 | 地标主人定价收费，收入可打给主人；支持免费白名单与 `pinwarp.free` 权限 |
| 📱 基岩版 | Floodgate 玩家自动使用 Bedrock 原生表单 UI |
| 🏷️ 置顶出租 | 付费租用列表顶部置顶位，到期自动下架 |
| 🪝 挂钩 | Vault（经济）、PlayerPoints（点券）、PlaceholderAPI 变量 |

---

## 📦 安装

### 子服（游戏服务器）
1. 下载 `PinWarp-1.4.0.jar` 放入每个子服的 `plugins` 文件夹。
2. （可选）安装 **Vault + 经济插件**、**PlayerPoints**、**PlaceholderAPI**、**floodgate**。
3. 重启服务器。

### 代理端（跨服传送，可选）
- BungeeCord：把 `PinWarp-Proxy-Bungee-1.4.0.jar` 放入代理 `plugins` 文件夹。
- Velocity：把 `PinWarp-Proxy-Velocity-1.4.0.jar` 放入代理 `plugins` 文件夹。
- 每个子服的 `config.yml` 中设置 `cross-server.server-name` 为该服在代理端注册的名称，并开启 `cross-server.enable: true`。
- 多服共享数据：把 `storage.type` 设为 `MYSQL` 并填写数据库信息，所有子服连同一个库即可自动同步地标。

---

## 🖥️ 玩家怎么用（全程 GUI）

1. 输入 `/pw` 打开地标主菜单。
2. **左键点击地标直接传送**；**右键点击地标**打开操作菜单：
   - ✔ **传送**（收费地标会先弹出确认与余额）
   - ⭐ **评分**（1-5 星，可撤销）
   - ▲ **顶** / ▼ **踩**（付费改变热力值排名）
3. 主菜单底部按钮：**创建地标 / 重命名 / 更改图标 / 我的地标 / 删除**。

指令仍然保留，供高级用户与管理员使用：

| 指令 | 说明 |
|---|---|
| `/pw` | 打开地标菜单 |
| `/pw create <名称>` | 创建地标（站在地标点） |
| `/pw list [页码]` | 文字列表 |
| `/pw tp <名称>` | 直接传送 |
| `/pw setprice <名称> <价格>` | 设置传送价格 |
| `/pw me` | 我的地标 |
| `/pw top` | 置顶我的地标 |
| `/pw admin ...` | 管理指令（见下） |

### 管理指令
```
/pw admin delete <地标>          强制删除地标
/pw admin seticon <地标> <材质|hand>  修改图标
/pw admin setprice <地标> <价格>   修改价格
/pw admin offset <地标> <半径>     设置偏移半径（随机传送）
/pw admin info <地标>            查看详情（含热力值/评分）
/pw admin untop <地标>           取消置顶
/pw admin backup                 备份全量数据到 backUp/
/pw admin reload                 重载配置与数据
```

---

## 🔐 权限

| 权限 | 默认 | 说明 |
|---|---|---|
| `pinwarp.use` | true | 使用地标功能 |
| `pinwarp.free` | false | 免费传送收费地标 |
| `pinwarp.admin` | op | 全部管理权限（含下列子权限） |
| `pinwarp.admin.delete` | op | 强制删除地标 |
| `pinwarp.admin.seticon` | op | 修改图标 |
| `pinwarp.admin.setprice` | op | 修改价格 |
| `pinwarp.admin.offset` | op | 设置偏移半径 |
| `pinwarp.admin.info` | op | 查看详情 |
| `pinwarp.admin.untop` | op | 取消置顶 |
| `pinwarp.admin.backup` | op | 备份数据 |
| `pinwarp.admin.reload` | op | 重载插件 |

---

## ⚙️ 常用配置（config.yml）

```yaml
storage:
  type: YAML          # YAML / SQLITE / MYSQL
mysql:
  host: 127.0.0.1
  port: 3306
  database: pinwarp
  username: root
  password: ""

minimessage:
  enable: false       # 开启后语言文件支持 MiniMessage 渐变/彩虹/十六进制

rating:
  enable: true        # 评分功能

heat:
  enable: true        # 热力值与付费顶/踩
  up-amount: 10       # 每次“顶”增加的热力值
  vault:
    up-price: 500     # 金币顶价
    down-price: 500   # 金币踩价

teleport:
  commands: []        # 传送前指令，如 "effect give %player% minecraft:slow_falling 10 0"

teleport-cost:
  enable: true
  pay-owner: true     # 收入打给地标主人
  free-whitelist: []  # 免费传送白名单（玩家名或 UUID）

cross-server:
  enable: false
  server-name: server1  # 本服在代理端的名称

offset:
  default-radius: 0   # 新地标默认偏移半径
  max-radius: 50

backup:
  on-enable: true     # 启动时自动备份
  keep: 10            # 保留最近 10 个备份
```

### 切换存储后端（自由迁移）
1. 修改 `storage.type` 为 `SQLITE`、`MYSQL` 或 `YAML`（任意方向均可）。
2. 重启服务器。
3. 若新存储为空，插件会自动探测其他存储中的数据（MySQL / SQLite / YAML 任意来源）并**全量导入**地标、价格、评分、热力值等全部数据；源数据会被标记为已迁移（YAML/SQLite 重命名文件、MySQL 重命名表），不会重复迁移。
4. 迁移可用 `storage.migrate: false` 关闭；迁移前后都可使用 `/pw admin backup` 备份。

---

## 🌐 跨服传送原理

- 地标创建时会记录所在服务器；玩家点击其他服的地标时，插件通过代理端把玩家切换过去，落地后自动传送到地标。
- 代理端插件负责转发 `pinwarp:proxy` 自定义通道消息（连接请求 + 传送通知）。
- 推荐搭配 **MySQL 存储**：所有子服读写同一个地标库，数据实时一致。

---

## 🗂️ 数据备份

- 自动：服务器每次启动时备份到 `plugins/PinWarp/backUp/backup-时间戳.zip`。
- 手动：`/pw admin backup`。
- 自动保留最近 `backup.keep` 个备份，多余自动清理。
- 备份包含 config.yml、warps.yml、ratings.yml、SQLite 数据库与语言文件。

---

## 🤝 兼容性

| 插件 | 作用 | 是否必需 |
|---|---|---|
| Vault | 金币经济 | 可选（收费/顶踩需要） |
| PlayerPoints | 点券经济 | 可选 |
| PlaceholderAPI | 变量接口 | 可选 |
| floodgate | 基岩版表单 | 可选 |
| PinWarp-Proxy | 跨服传送 | 跨服时必需 |

## 📄 许可证

本项目基于仓库内 LICENSE 所载许可开源。

## 💬 反馈

遇到问题请提交 Issue，附上控制台报错与服务端版本。
