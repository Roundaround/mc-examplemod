# examplemod

Every-Allay-feature multi-loader integration example. Lives at the workspace root (sibling to `allay/`, `trove/`, etc.) rather than under `allay/examples/` because it exercises the full surface across three loaders and a real bundled library — the smaller targeted examples already have homes:

- `allay/examples/sample-consumer/` — single-loader DSL-surface demonstration.
- `allay/examples/trove-bundle-test/` — Phase 11 library-bundling pipeline regression target.

This project's purpose is the maintainer-only `runClient` smoke and the visual end-to-end demonstration of Allay + Trove, and it is **not a published mod**.

## Layout

```
examplemod/
  settings.gradle.kts        # registers fabric, neoforge, forge subprojects
  build.gradle.kts           # umbrella allay {} block — shared
                             #   library.{version, perLoader}, modrinth.projectId,
                             #   release.{versionType, descriptionFile, sourcesJar}
                             #   flow into every loader subproject via Property
                             #   convention inheritance
  gradle.properties          # shared identity hoisted in : group_id, mod_id, mod_version,
                             #   minecraft_version — visible to every loader subproject
                             #   via AllayProperties' subproject→root fallback
  common/                    # loader-agnostic source, src-merged into each loader project
    src/main/{java,resources}/
  fabric/
    build.gradle.kts         # applies me.roundaround.allay; carries loader-specific or
                             #   non-managed DSL (constants Map, annotations booleans,
                             #   modrinth.dependencies); managed DSL inherited from root
    gradle.properties        # loader=fabric, loader_version + loader-specific add-ons
                             #   (fabric_version, mod_menu_version)
    src/main/java/com/example/examplemod/fabric/...
  neoforge/                  # loader=neoforge, loader_version — NeoForge 26.1+ (fml.startup.Client entry)
  forge/                     # loader=forge, loader_version — Forge 26.1+ (FMLJavaModLoadingContext entry)
```

`common/` is **not** a Gradle subproject — its contents are wired into each loader subproject via `sourceSets.main.{java,resources}.srcDir(...)` and compiled three times. This mirrors Trove's layout (`trove/modules/{module}/common/`) and avoids the "common runtime artifact" trap.

## Running

Each loader's `runClient` launches the dev game (needs OpenGL on the host):

```sh
./gradlew :fabric:runClient
./gradlew :neoforge:runClient
./gradlew :forge:runClient
```

The first invocation pulls down ~100 MB of Mojang artifacts (game JAR, libraries, asset index, asset objects); subsequent runs are cheap.

## Per-loader registry: `examplemod:example_block`

Each loader uses its own idiomatic registry mechanism, sharing the same `Identifier` + `ResourceKey` instances from `common/.../content/ExampleModIds`:

| Loader | Init point | Registry pattern |
|---|---|---|
| Fabric | `@Entrypoint(MAIN)` no-arg constructor (Allay's contract) | `Registry.register(BuiltInRegistries.BLOCK / .ITEM, ResourceKey, instance)` — eager. Block + BlockItem instances are static-final fields on `FabricBlocks`, constructed at class-init time with their `ResourceKey` baked into `BlockBehaviour.Properties` / `Item.Properties` via `.setId(...)`. `ModMain`'s constructor calls `FabricBlocks.register()`. |
| NeoForge | `@Mod("examplemod")` constructor `(IEventBus modBus, ModContainer container)` — auto-recognized as MAIN by Allay (no `@Entrypoint(MAIN)` needed) and validated against `mod_id` at `populateModResources` time. | `DeferredRegister.Blocks` + `DeferredRegister.Items` keyed on the namespace; `registerSimpleBlock(name, Supplier<Properties>)` and `registerSimpleBlockItem(DeferredHolder)` defer instance construction until NeoForge's `RegisterEvent` fan-out. `NeoForgeMod` constructor calls `NeoForgeBlocks.register(modBus)` to bind both DeferredRegisters to the consumer mod bus. |
| Forge | `@Mod("examplemod")` constructor `(FMLJavaModLoadingContext context)` — the mod bus is reached through `context.getModBusGroup()`, and mod-bus events via each event type's static `BUS` field or `Event.getBus(busGroup)`. Same `@Mod`-as-MAIN auto-recognition as NeoForge. | `DeferredRegister.create(ForgeRegistries.BLOCKS / .ITEMS, namespace)` + `RegistryObject<T>`-returning `register(name, Supplier)`; bound via `DeferredRegister.register(BusGroup)`. `ForgeMod` calls `ForgeBlocks.register(context.getModBusGroup())`. Creative-tab insertion via `BuildCreativeModeTabContentsEvent.BUS`. |

Block resources (blockstate, models, lang entry) live in `common/src/main/resources/` and ship to all three loader JARs unchanged. The block model parents `minecraft:block/cube_all` with `minecraft:block/stone` as the texture, so no custom PNG is required — the block visually looks like stone but has its own ID, registration entry, and lang label (`Example Block`). Allay's lang merger picks up the consumer's `block.examplemod.example_block` entry via the multi-source-dir fix in upstream Allay (commit `a54cdbf`); the bundled `assets/examplemod/lang/en_us.json` carries 71 keys total (70 from Trove + this one).

`runClient` on NeoForge is unblocked by Allay's A2 fix
(`net.neoforged.fml.startup.Client` + userdev `runs.{type}` integration). All
three loaders `build` cleanly; the `runClient` launches are maintainer-only
OpenGL smoke tests.

## Per-loader runtime dispatch: Java SPI / `ServiceLoader`

Sibling pattern to the per-loader registry above, for the case where common
code needs to *call into* loader-specific code (rather than emit shared
registry data). The shape is:

| Piece | Lives in | Role |
|---|---|---|
| `IPlatformHelper` | `common/.../platform/services/` | Interface that names what common code wants the loader to do. |
| `Services` | `common/.../platform/` | Tiny lookup helper around `ServiceLoader.load(...).findFirst().orElseThrow(...)`. |
| `{Fabric,NeoForge,Forge}PlatformHelper` | `{loader}/.../platform/` | One impl per loader subproject. |
| `META-INF/services/com.example.examplemod.platform.services.IPlatformHelper` | `{loader}/src/main/resources/` | Tells the JDK which class to instantiate. One file per loader subproject, naming that loader's impl. |
| Call site | `common/.../platform/PlatformBanner.java` (called from each loader's MAIN entrypoint) | `Services.load(IPlatformHelper.class).getPlatformName()` — no per-loader branch, no `if (FabricLoader.isInstalled())`. |

The JDK's `ServiceLoader` scans the active classpath for `META-INF/services/<fqn>`
files, instantiates the class each names via its public no-arg constructor, and
returns the result. Each loader subproject ships exactly one impl; when `runClient`
launches under that loader, only that loader's JAR + its services entry is on the
classpath, so the lookup resolves loader-correctly with no further coordination.

What this buys over the shared-source-only path: the shared-source path covers
"common code that compiles against vanilla MC only" (the existing `ExampleModIds`
constants, the `Mountable` injected interface, the three mixin classes, the
config + config-screen scaffolding). The moment common code needs to talk to a
loader-specific API surface — `FabricLoader.getInstance()`,
`net.neoforged.bus.api.IEventBus`, `net.minecraftforge.eventbus.api.bus.BusGroup` —
the common module can't `import` any of them without breaking the build for the
other two loaders. SPI dispatch carries the loader-specific symbol *inside* the
loader-subproject impl, leaving common code with a vanilla-MC-only API surface
(`String getPlatformName()` here, but in real mods typically methods returning
loader-neutral types like `Path`, `Component`, `Identifier`, or wrapped event-bus
references).

This is a stock JDK feature, **not an Allay feature** — Allay does not need to do
anything special for it to work. The `META-INF/services/<fqn>` file is part of the
loader subproject's resources, processed by stock Gradle, ends up in the assembled
JAR via the same `processResources` pipeline the FMJ / TOML manifests use.
Verifiable via `jar tf` on the assembled JARs:

```sh
unzip -p fabric/build/libs/examplemod-0.1.0+26.1.jar \
  META-INF/services/com.example.examplemod.platform.services.IPlatformHelper
# -> com.example.examplemod.fabric.platform.FabricPlatformHelper

unzip -p neoforge/build/libs/examplemod-0.1.0+26.1.jar \
  META-INF/services/com.example.examplemod.platform.services.IPlatformHelper
# -> com.example.examplemod.neoforge.platform.NeoForgePlatformHelper
```

The call site logs `[examplemod] platform = Fabric` (resp. `NeoForge` / `Forge`)
at the start of each `runClient` so the dispatch is observable in the log
output. Reference shape: jaredlll08's MultiLoader-Template — its
[`Services.java`](https://github.com/jaredlll08/MultiLoader-Template/blob/26.1.2/common/src/main/java/com/example/examplemod/platform/Services.java)
and per-loader
[`META-INF/services/...IPlatformHelper`](https://github.com/jaredlll08/MultiLoader-Template/blob/26.1.2/fabric/src/main/resources/META-INF/services/com.example.examplemod.platform.services.IPlatformHelper)
registrations.

## Generated sources: `Constants` and `BundleInfo`

After a build each loader subproject carries two generated source roots:

- `build/generated/sources/java/constants/com/example/examplemod/generated/Constants.java`
  — the **consumer-side** identity class. Lives in `examplemod`'s namespace, contains
  `GROUP_ID`, `MOD_ID`, `VERSION`, `MINECRAFT_VERSION`, `FULL_VERSION`,
  `GRADLE_PLUGIN_VERSION`, `LOADER`, `LOADER_VERSION`, plus any user-defined values from
  the `allay { constants { put(...) } }` block. The mod's own source code reads it
  directly.
- `build/generated/sources/java/bundle-info/me/roundaround/trove/gen/BundleInfo.java`
  — the **library-side** identity class. Lives in *Trove's* namespace and only exists
  because this consumer opts into bundling a library (`libBundle(...)`). Allay's
  `generateBundleInfo` task emits it with the same consumer identity fields, so that
  Trove's compiled code can read them at runtime.

The two classes serve complementary roles, not duplicate ones:

| | `Constants` | `BundleInfo` |
|---|---|---|
| Namespace | Consumer (`com.example.examplemod.generated`) | Library (`me.roundaround.trove.gen`) — relocated to `com.example.examplemod.trove.gen` in the shipped JAR |
| Readers | The consumer mod's own source code | The bundled library's compiled bytecode |
| Why it exists | Compile-time access to identity + user-defined constants | The library is built **standalone** (no consumer exists yet at library-publish time), so its source code cannot reference a consumer class by name. The library reads its own `BundleInfo` stub at compile time; Shadow's Phase 11e relocation rewrites the FQN at consumer-build time so the bytecode resolves to the consumer-specific copy at runtime. |
| Loader info? | Yes — `LOADER` + `LOADER_VERSION` (per-loader value) | No — the library declares its loader axis at its own publish coordinates |

See Allay's `GenerateBundleInfoTask` / `GenerateConstantsTask` javadocs for the full design rationale.

## Loader coverage

This branch targets Minecraft 26.3 and builds on **Fabric only**, because neither
NeoForge nor Forge has shipped a 26.3 build yet. The `neoforge/` and `forge/`
subprojects stay in-tree and re-enter `settings.gradle.kts` the moment upstream
catches up — the mod's own code is unchanged either way, which is the point of
the loader-neutral surface.

The `26.2` and `26.1` branches build on all three loaders and are the place to
look for a worked tri-loader example. This mirrors Trove's own support matrix; a
Minecraft line ships with whichever loaders have a build for it rather than
waiting for the slowest one.
