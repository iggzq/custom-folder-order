# Custom Folder Order

<p align="center">
  <img src="assets/icon-128.png" width="128" height="128" alt="Custom Folder Order icon"/>
</p>

[简体中文](README.zh-CN.md)

A WebStorm / IntelliJ Platform plugin that lets you sort folders in the **Project view** using custom per-directory rules and a dedicated subfolder ordering window.

## Features

- **Global folder order**: define an ordered list of folder names or wildcard patterns (for example `src, components, hooks, utils`) that applies to every directory.
- **Directory-specific overrides**: configure a different order for a project-relative directory such as `src/features`.
- **Arrange Subfolders window**: right-click a folder in the Project view and open `Custom Folder Order > Arrange Subfolders...` to reorder all of its direct subfolders in a dedicated window. Supports drag-and-drop and `Move to Top` / `Move Up` / `Move Down` / `Move to Bottom`.
- **Quick actions**: `Move Folder Up`, `Move Folder Down`, and `Reset Folder Order Here` in the Project view context menu.
- **Settings page**: `Settings | Tools | Custom Folder Order` to enable/disable custom ordering and edit rules.
- **Project-level persistence**: rules are stored in `.idea/customFolderOrder.xml` and can be committed and shared with the project.

## Installation

### From a built plugin archive

1. Build the plugin (see [Building](#building)) or download a release archive.
2. In WebStorm open `Settings | Plugins`, click the gear icon, and choose `Install Plugin from Disk...`.
3. Select `build/distributions/custom-folder-order-0.1.0.zip` and restart WebStorm.

### Manual installation (macOS example)

```bash
unzip -o build/distributions/custom-folder-order-0.1.0.zip \
  -d "$HOME/Library/Application Support/JetBrains/WebStorm2026.1/plugins"
```

Restart WebStorm after extracting the archive.

`./gradlew runIde` starts a sandboxed development instance and does **not** install the plugin into your regular WebStorm installation.

## Usage

### Arrange subfolders in a window

1. Right-click a folder in the Project view.
2. Open `Custom Folder Order > Arrange Subfolders...`.
3. Drag folders or use the reorder buttons to set the order.
4. Click `Save Order` to persist the order as a directory-specific rule for the selected folder.

### Quick folder actions

- `Move Folder Up` / `Move Folder Down` move the selected folder among its siblings and save the resulting order for its parent directory.
- `Reset Folder Order Here` removes the directory-specific rule of the selected folder's parent, falling back to the global rule or default ordering.
- `Custom Folder Order Settings...` opens the settings page.

## Rule syntax

Rules are edited in `Settings | Tools | Custom Folder Order`:

| Directory | Meaning |
| --- | --- |
| `*` | Applies to every directory |
| empty / `.` | Applies to the project root only |
| `src/components` | Applies to that project-relative directory only |

`Folder Order` is a comma-separated list of folder names or wildcard patterns:

- `*` matches any sequence of characters, `?` matches one character (for example `src*`, `*.test`, `test?`).
- Matching is case-insensitive.
- Patterns are evaluated in order; the first matching pattern determines the folder's rank.
- Listed folders appear first in the configured order; unmatched folders keep the default natural order.
- A directory-specific rule fully overrides the global `*` rule for that directory.
- Only folder ordering changes. File ordering and options such as `Folders Always on Top` keep their default behavior.

Example: `* => src, components, hooks` puts `src` first in every directory, then `components`, then `hooks`, and leaves all other folders in their default order.

## Building

Requirements:

- JDK 17 (Gradle toolchain auto-detection)
- Gradle wrapper (9.2.1)
- WebStorm 2026.1+ for local development

The build prefers a local WebStorm installation. By default it uses `/Applications/WebStorm.app` on macOS when present. Override it with a Gradle property or environment variable:

```bash
./gradlew test -PwebstormPath=/path/to/WebStorm.app
./gradlew buildPlugin -PwebstormPath=/path/to/WebStorm.app
# or
WEBSTORM_HOME=/path/to/WebStorm.app ./gradlew test
```

When no local WebStorm path is available (for example in CI), Gradle resolves the matching `webstorm("2026.1.2")` artifact through the IntelliJ Platform repositories.

Common commands:

```bash
./gradlew test                  # run unit tests
./gradlew buildPlugin           # build the plugin ZIP
./gradlew verifyPluginStructure # validate plugin structure
./gradlew runIde                # start a sandboxed WebStorm instance
```

The plugin archive is written to `build/distributions/custom-folder-order-0.1.0.zip`.

## Compatibility

- Target: WebStorm 2026.1+ (`since-build = 261`, verified against WebStorm 2026.1.2)
- Dependencies: `com.intellij.modules.platform` and the bundled `JavaScript` plugin

## Project structure

```text
src/main/kotlin/com/foldersort/
├── actions/       Project View context-menu actions and folder selection resolution
├── folder/        VFS-backed subfolder ordering operations
├── model/         Rule data model, wildcard matching, and ordering logic
├── projectview/   Comparator wrapper and Project View comparator lifecycle service
├── settings/      Persistent settings service and settings page
├── startup/       Project startup activity
├── ui/            Arrange Subfolders dialog and list drag-and-drop handler
└── util/          Project-relative path helpers
```

## How it works

- `ProjectViewComparatorService` listens to Project View lifecycle events and installs a custom comparator via `AbstractProjectViewPane.installComparator(...)` right before tree updates.
- `FolderOrderComparator` wraps the default `GroupByTypeComparator` and applies custom ranks only when a matching folder rule exists; all other comparisons are delegated to the platform comparator.
- Ordering rules are purely presentational: no files or directories are renamed or moved on disk.

## License

This project is licensed under the [MIT License](LICENSE).

## Publishing to JetBrains Marketplace

The first plugin release must be uploaded manually from the [JetBrains Marketplace author profile](https://plugins.jetbrains.com/author/me) together with the vendor profile, license (MIT), source code URL, and tags.

After the first release exists, subsequent versions can be uploaded with Gradle:

```bash
./gradlew publishPlugin -PintellijPlatformPublishingToken=<your-marketplace-token>
# or set JETBRAINS_MARKETPLACE_TOKEN in the environment
```
