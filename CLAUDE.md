# Quark

A small framework for Minecraft plugin developers: a runtime Maven dependency manager, annotation-driven configs, a logger facade, an update checker, thin platform adapters and a Gradle plugin that also runs dev servers. Java 17 libraries plus one Kotlin Gradle plugin in one Gradle build. Every module is optional, and Quark is shaded and relocated into each plugin.

## Architecture

| Module | Responsibility |
| ------ | -------------- |
| `common/` (`quark-common`) | `SemanticVersion`, the `QuarkLogger` contract and its JUL default. |
| `lib/dependency/` (`quark-dependency`) | `LibraryManager`: resolve, download, relocate and load Maven dependencies; own ASM relocator. |
| `lib/logger/` (`quark-logger`) | SLF4J and Log4j adapters for `QuarkLogger`, the global debug switch. |
| `lib/update/` (`quark-update`) | `UpdateChecker` with Modrinth, Hangar, GitHub, Spigot, Reposilite and JSON-URL providers. |
| `lib/config/core/` (`quark-config`) | `QuarkConfig`, the `ConfigNode` tree, serializers, migrations, validation, `BackendProvider`. |
| `lib/config/format-yaml/` (`quark-config-yaml`) | YAML on snakeyaml-engine, loaded at runtime. |
| `lib/config/validator/` (`quark-config-validator`) | `@NotNull`, `@Min`, `@Max`, `@Pattern`, `@Check`. |
| `lib/config/serdes-bukkit/` (`quark-config-serdes-bukkit`) | Bukkit types: ItemStack, Location, Sound, Component. |
| `platform/api/` (`quark-platform-api`) | `Platform`, `Scheduler`, `PlatformVersion`, `Platform.detect()`. |
| `platform/{bukkit,paper,velocity,bungee}/` | One adapter each: platform, scheduler, class loader appender, update notifier. |
| `bom/` (`quark-bom`) | Pins every module to one version. |
| `gradle/plugin/` | `org.bxteam.quark`: modules, manifest, relocation, dev servers, plugin descriptors. |
| `build-logic/` | Convention plugins: `quark.base`, `quark.published`, `quark.platform`, `quark.bom`. |

- `lib/*` depends on `quark-common` only and talks to the world through JDK types (`Executor`, `CompletableFuture`, `Path`). Only `platform/` imports server APIs.
- Optional pieces are wired with `ServiceLoader`, never with a hard reference: a module on the class path switches itself on.
- Heavy runtime dependencies (snakeyaml-engine, ASM) are not shipped: they come from the class path or `quark-dependency`.

## Commands

```bash
./gradlew build --configuration-cache                           # compile, javadoc, unit and Gradle functional tests
./gradlew checkArtifactSize --configuration-cache               # common + platform-api + dependency + paper under 200 KB
./gradlew :quark-config:test --tests '*SerdesTest*'             # one module, one class
./gradlew :quark-gradle-plugin:test                             # TestKit tests
./gradlew publishToMavenLocal                                   # try a change in a real plugin
```

The pull request check runs `build` and `checkArtifactSize` with the configuration cache. A new module is added to `bom/` and to `gradle/plugin/build.gradle.kts`, whose functional tests publish every module first.

## Working on Tasks

- If the message is a question, investigate and answer only. Edit files only when asked to fix or implement.
- Stay within the scope of the request. Mention related problems you notice instead of fixing them.
- Fix the cause, not the symptom. No special-case constants or hardcoded lists to make one case work.
- When a change can't be verified without running the app, say so.
- Trust the user's reports about what they observed in the running app.
- Don't edit `CLAUDE.md` or `AGENTS.md` unless asked. Decisions, plans and progress don't belong in them.

## Code Guidelines

### Comments

- NO file-header banners and NO divider comments (`// --- helpers ---`).
- Avoid inline comments. Add one only where the code is genuinely non-obvious: a footgun, a wire-format quirk, a reason a thing is done backwards. One line, two at most.
- Why a thing is done this way, or the trap it avoids, is that one short comment at the code, not a paragraph and not an entry here.
- Doc comments on public items are fine; keep them to a sentence.

### Style

- There is no formatter; match the file you are editing. Four spaces, `final` utility classes, records for models, no Lombok.
- `requireNonNull(x, "X cannot be null")` on public entry points; `@NotNull`/`@Nullable` from JetBrains annotations.
- Every public type and method in a published module has Javadoc; `javadoc` runs in `build`.
- Breaking a published API means `@Deprecated(forRemoval = true)` first, not a silent change.
- In the Gradle plugin, extension state is `Property`/`ListProperty`/`SetProperty`, tasks use `tasks.register`, and nothing touches the network during configuration.

### User-facing strings

English, and they say what to do next: log lines, exception messages and Gradle errors alike.

### Testing

Tests sit next to each module in `src/test`. Resolver and relocator tests run against `FakeMavenRepository`, never the network; the Gradle plugin is tested with TestKit. One test per real trap, not one per method.

## Bash Guidelines

- Don't pipe output through `head`/`tail`/`less` to truncate — use tool-native flags (`git log -n 10`, `./gradlew build --console=plain`). Read the full output.
- Don't create scratch files (scripts, notes) unless asked.
- When given failures, just fix them — don't argue about who introduced them.
