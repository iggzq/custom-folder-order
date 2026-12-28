# Custom Folder Order

<p align="center">
  <img src="assets/icon-128.png" width="128" height="128" alt="Custom Folder Order icon"/>
</p>

[English](README.md)

一个 WebStorm / IntelliJ Platform 插件，用于在 **Project 视图** 中按自定义规则对文件夹排序，并提供独立的子文件夹排序窗口。

## 功能

- **全局排序规则**：配置一组文件夹名称或通配符模式（例如 `src, components, hooks, utils`），对所有目录生效。
- **目录级覆盖**：为项目相对路径单独配置顺序，例如 `src/features`。
- **独立排序窗口**：在 Project 视图中右键文件夹，选择 `Custom Folder Order > Arrange Subfolders...`，在独立窗口中调整该文件夹下所有直接子文件夹的顺序。支持拖拽排序和 `Move to Top` / `Move Up` / `Move Down` / `Move to Bottom`。
- **快捷操作**：Project 视图右键菜单提供 `Move Folder Up`、`Move Folder Down` 和 `Reset Folder Order Here`。
- **设置界面**：`Settings | Tools | Custom Folder Order`，可启用/关闭自定义排序并编辑规则表。
- **项目级持久化**：规则保存在项目目录的 `.idea/customFolderOrder.xml` 中，可随项目提交到版本库并共享给团队。

## 安装

### 从构建好的插件包安装

1. 构建插件（见[构建](#构建)）或下载 release 包。
2. 在 WebStorm 中打开 `Settings | Plugins`，点击齿轮图标，选择 `Install Plugin from Disk...`。
3. 选择 `build/distributions/custom-folder-order-0.1.0.zip`，然后重启 WebStorm。

### 手动安装（macOS 示例）

```bash
unzip -o build/distributions/custom-folder-order-0.1.0.zip \
  -d "$HOME/Library/Application Support/JetBrains/WebStorm2026.1/plugins"
```

解压后重启 WebStorm。

`./gradlew runIde` 启动的是插件开发沙箱，**不会**把插件安装到日常使用的 WebStorm 中。

## 使用说明

### 在窗口中调整子文件夹顺序

1. 在 Project 视图中右键一个文件夹。
2. 打开 `Custom Folder Order > Arrange Subfolders...`。
3. 通过拖拽或按钮调整子文件夹顺序。
4. 点击 `Save Order`，将当前顺序保存为所选文件夹的目录级规则。

### 快捷操作

- `Move Folder Up` / `Move Folder Down`：把当前文件夹在同级文件夹中上移/下移，并保存父目录的显式顺序规则。
- `Reset Folder Order Here`：移除当前文件夹父目录的目录级规则，回退到全局规则或默认排序。
- `Custom Folder Order Settings...`：打开设置页面。

## 规则语法

在 `Settings | Tools | Custom Folder Order` 中编辑规则表：

| Directory | 含义 |
| --- | --- |
| `*` | 对所有目录生效 |
| 空字符串 / `.` | 仅对项目根目录生效 |
| `src/components` | 仅对该项目相对路径目录生效 |

`Folder Order` 是逗号分隔的文件夹名称或通配符模式列表：

- `*` 匹配任意字符序列，`?` 匹配单个字符（例如 `src*`、`*.test`、`test?`）。
- 匹配不区分大小写。
- 模式按配置顺序依次匹配，首个命中的模式决定文件夹优先级。
- 命中的文件夹按规则顺序排在前面；未命中的文件夹保持默认自然顺序。
- 目录级规则会完全覆盖该目录的全局 `*` 规则。
- 排序只影响 Project 视图展示，不修改文件系统；文件排序以及 `Folders Always on Top` 等默认行为保持不变。

示例：配置 `* => src, components, hooks` 后，每层目录中的 `src` 排在最前，其次是 `components`，再是 `hooks`，其余文件夹保持默认顺序。

## 构建

环境要求：

- JDK 17（Gradle toolchain 自动检测）
- Gradle Wrapper（9.2.1）
- 本地开发需要 WebStorm 2026.1+

构建时优先使用本地 WebStorm：macOS 下默认使用 `/Applications/WebStorm.app`（如果存在）。也可以通过 Gradle 属性或环境变量指定：

```bash
./gradlew test -PwebstormPath=/path/to/WebStorm.app
./gradlew buildPlugin -PwebstormPath=/path/to/WebStorm.app
# 或者
WEBSTORM_HOME=/path/to/WebStorm.app ./gradlew test
```

如果没有可用的本地 WebStorm 路径（例如在 CI 中），Gradle 会通过 IntelliJ Platform 仓库解析匹配的 `webstorm("2026.1.2")` 依赖。

常用命令：

```bash
./gradlew test                  # 运行单元测试
./gradlew buildPlugin           # 构建插件 ZIP
./gradlew verifyPluginStructure # 校验插件结构
./gradlew runIde                # 启动沙箱 WebStorm
```

构建产物位于 `build/distributions/custom-folder-order-0.1.0.zip`。

## 兼容性

- 目标版本：WebStorm 2026.1+（`since-build = 261`，已在 WebStorm 2026.1.2 上验证）
- 依赖：`com.intellij.modules.platform` 和内置 `JavaScript` 插件

## 项目结构

```text
src/main/kotlin/com/foldersort/
├── actions/       Project 视图右键菜单 Action 与选中文件夹解析
├── folder/        基于 VFS 的子文件夹排序操作
├── model/         规则数据模型、通配符匹配与排序逻辑
├── projectview/   比较器封装与 Project View 比较器生命周期服务
├── settings/      持久化设置服务与设置页面
├── startup/       项目启动 Activity
├── ui/            Arrange Subfolders 窗口与列表拖拽处理器
└── util/          项目相对路径工具
```

## 实现原理

- `ProjectViewComparatorService` 监听 Project View 生命周期事件，在每次树更新前通过 `AbstractProjectViewPane.installComparator(...)` 安装自定义比较器。
- `FolderOrderComparator` 包装默认的 `GroupByTypeComparator`，只对存在匹配规则的文件夹应用自定义优先级，其余情况完全交给平台比较器。
- 排序规则只影响 Project 视图展示，不会重命名或移动磁盘上的文件和目录。

## 开源协议

本项目采用 [MIT License](LICENSE)。

## 发布到 JetBrains Marketplace

首次发布需要登录 [JetBrains Marketplace 作者页面](https://plugins.jetbrains.com/author/me)，创建 Vendor Profile 并手动上传插件，同时填写开源协议（MIT）、源码地址和标签。

仓库首次上传完成后，后续版本可以通过 Gradle 发布：

```bash
./gradlew publishPlugin -PintellijPlatformPublishingToken=<your-marketplace-token>
# 或者设置环境变量 JETBRAINS_MARKETPLACE_TOKEN
```
