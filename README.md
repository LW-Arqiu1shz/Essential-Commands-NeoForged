# Essential Commands NeoForged

> 本分支 / This branch: **26.1.2NeoForge**

[中文](#中文) · [English](#english)

> 原作者 / Original author：**John Paul R.**（[John-Paul-R/Essential-Commands](https://github.com/John-Paul-R/Essential-Commands)）
> NeoForge 移植 / NeoForge port：**Arqiu-owo** · License: `MIT` — see [LICENSE](LICENSE)

---

## 中文

这是 John Paul R. 的 Fabric 模组 [Essential Commands](https://github.com/John-Paul-R/Essential-Commands) 的**非官方** NeoForge 移植版。
本仓库是原仓库的 fork：各移植分支都从原作者 `26.x` 分支的提交 `29df793`（0.42.0）开始，移植改动都在这之后的提交里。

**移植版的问题请到[本仓库的 Issues](../../issues) 反馈，不要去打扰原作者。**

### 功能

和原版 0.42.0 相同的一整套服务端命令，例如：

- 传送请求：`/tpa`、`/tpahere`、`/tpaccept`、`/tpdeny`、`/tpcancel`、`/tptoggle`
- 家与地标：`/home`、`/warp`、`/spawn`、`/back`、`/randomteleport`（`/rtp`）、`/top`、`/bed`
- 玩家：`/nickname`（支持颜色、渐变等标签）、`/fly`、`/invuln`、`/afk`、`/feed`、`/heal`、`/repair`、`/near`
- 随身工作台：`/workbench`、`/anvil`、`/enderchest`、`/stonecutter`、`/grindstone`、`/wastebin`
- 服务器：`/motd`、`/rules`、`/gametime`、`/essentialcommands config reload`

配置文件是 `config/EssentialCommands.properties`，说明见原作者的 [配置文档](https://github.com/John-Paul-R/Essential-Commands/wiki/Config-Documentation)。
消息会按每个玩家的游戏语言发送（自带中文）。

**只需要装在服务端**（单人和局域网只要房主装）。客户端装上只会多出模组列表里的图标和中文介绍。

### 和原版的不同

原版用到的几个 Fabric 专用库在 NeoForge 上没有，移植版用模组内自带的小实现代替：

- **权限**：不支持 LuckPerms 等权限模组，只按原版 OP 等级判断。
- **MOTD 占位符**：只支持 `%player:name%`、`%player:displayname%`、`%essential_commands:nickname%`、`%server:online%`、`%server:max_players%`、`%server:motd%`。
- **文字标签**：昵称和 MOTD 支持颜色、`<b>` `<i>` `<u>` `<st>` `<obf>`、`<gradient>`、`<rainbow>`，MOTD 里还能用 `<url>` 和 `<hover>`。
- 去掉了 Melius Vanish 联动和 Modrinth 更新检查。

### 支持的版本

| 分支 | Minecraft | 加载器 |
|---|---|---|
| [`26.1.2NeoForge`](../../tree/26.1.2NeoForge) | 26.1.2 | NeoForge 26.1.2.103+ |
| [`26.3NeoForge`](../../tree/26.3NeoForge) | 26.3 | NeoForge 26.3.0.101+ |
| [`1.21.1NeoForge`](../../tree/1.21.1NeoForge) | 1.21.1 | NeoForge 21.1+ |

每个版本是一个**分支**（`26.1.2NeoForge` 是默认分支），分支根目录就是 Gradle 工程。1.21.1 版是从 0.42.0 反向移植的，功能和 26.x 版相同。

原作者的 Fabric 版本在其它分支上（例如 [`26.x`](../../tree/26.x)），和原仓库一样。

### 自己编译

需要 **Gradle 9.7+**（仓库里没有附带 Gradle Wrapper）和对应的 JDK（26.x 用 JDK 25，1.21.1 用 JDK 21）。切换到想要的版本分支，在根目录运行 `gradle build`，jar 会生成在 `build/libs/` 里。

---

## English

An **unofficial** NeoForge port of John Paul R.'s Fabric mod [Essential Commands](https://github.com/John-Paul-R/Essential-Commands).
This repository is a fork of the original: the port branches start from the author's `26.x` commit `29df793` (0.42.0), and all port changes are in the commits after it.

**Please report problems with the port in [this repository's Issues](../../issues), not to the original author.**

### Features

The same set of server-side commands as the original 0.42.0, for example:

- Teleport requests: `/tpa`, `/tpahere`, `/tpaccept`, `/tpdeny`, `/tpcancel`, `/tptoggle`
- Homes and warps: `/home`, `/warp`, `/spawn`, `/back`, `/randomteleport` (`/rtp`), `/top`, `/bed`
- Players: `/nickname` (with color and gradient tags), `/fly`, `/invuln`, `/afk`, `/feed`, `/heal`, `/repair`, `/near`
- Portable stations: `/workbench`, `/anvil`, `/enderchest`, `/stonecutter`, `/grindstone`, `/wastebin`
- Server: `/motd`, `/rules`, `/gametime`, `/essentialcommands config reload`

The config file is `config/EssentialCommands.properties`; see the author's [config documentation](https://github.com/John-Paul-R/Essential-Commands/wiki/Config-Documentation).
Messages are sent in each player's game language.

**Server-side only** (in single player or LAN only the host needs it). On a client it only adds the icon and translated description in the mod list.

### Differences from the original

A few Fabric-only libraries used by the original don't exist on NeoForge, so the port uses small built-in replacements:

- **Permissions**: permission mods such as LuckPerms are not supported; vanilla op levels are used.
- **MOTD placeholders**: only `%player:name%`, `%player:displayname%`, `%essential_commands:nickname%`, `%server:online%`, `%server:max_players%`, `%server:motd%`.
- **Text tags**: nicknames and the MOTD support colors, `<b>` `<i>` `<u>` `<st>` `<obf>`, `<gradient>` and `<rainbow>`; the MOTD also supports `<url>` and `<hover>`.
- Melius Vanish integration and the Modrinth update checker were removed.

### Supported versions

| Branch | Minecraft | Loader |
|---|---|---|
| [`26.1.2NeoForge`](../../tree/26.1.2NeoForge) | 26.1.2 | NeoForge 26.1.2.103+ |
| [`26.3NeoForge`](../../tree/26.3NeoForge) | 26.3 | NeoForge 26.3.0.101+ |
| [`1.21.1NeoForge`](../../tree/1.21.1NeoForge) | 1.21.1 | NeoForge 21.1+ |

Each version is a **branch** (`26.1.2NeoForge` is the default); the branch root is the Gradle project. The 1.21.1 version is a backport of 0.42.0 with the same features as the 26.x versions.

The author's Fabric versions stay on the other branches (for example [`26.x`](../../tree/26.x)), as in the original repository.

### Building

Requires **Gradle 9.7+** (no Gradle Wrapper is included) and the matching JDK (JDK 25 for 26.x, JDK 21 for 1.21.1). Check out the branch you want and run `gradle build` in its root; the jar is written to `build/libs/`.

---

## 贡献者 / Contributors

- **John Paul R.** and the [Essential Commands contributors](https://github.com/John-Paul-R/Essential-Commands/graphs/contributors) — 原模组 / Original mod
- **Arqiu-owo** — NeoForge 移植、调试 / NeoForge port and testing
- **Claude**（Anthropic）— 移植程序 / Port programming

## License / 许可证

[MIT](LICENSE) — Copyright 2021 John Paul Rutigliano. 移植改动同样以 MIT 发布 / Port changes are released under the same MIT license.
