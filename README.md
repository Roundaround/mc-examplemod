# examplemod

Every-Allay-feature multi-loader integration example. Lives at the workspace root (sibling to `allay/`, `trove/`, etc.) rather than under `allay/examples/` because it exercises the full surface across three loaders and a real bundled library — the smaller targeted examples already have homes:

- `allay/examples/sample-consumer/` — single-loader DSL-surface demonstration.
- `allay/examples/trove-bundle-test/` — Phase 11 library-bundling pipeline regression target.

This project's purpose is the maintainer-only `runClient` smoke and the visual end-to-end demonstration of Allay + Trove, and it is **not a published mod**.

## Layout

```
examplemod/
  settings.gradle.kts        # registers fabric, neoforge, forge subprojects
  build.gradle.kts           # umbrella allay {} block (AL-001 DSL hoist) — shared
                             #   library.{version, perLoader}, modrinth.projectId,
                             #   release.{versionType, descriptionFile, sourcesJar}
                             #   flow into every loader subproject via Property
                             #   convention inheritance
  gradle.properties          # shared identity hoisted in AL-001: group_id, mod_id, mod_version,
                             #   minecraft_version, library_id — visible to every loader subproject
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
  forge/                     # loader=forge, loader_version — least-validated of the three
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

## Status (per CONTINUATION.md C-section)

- [x] **C1** — multi-loader scaffold (this commit).
- [x] **C2** — every Allay DSL surface wired on each loader (variants, constants, annotations, modrinth, curseforge, release, prepareDevWorld). Common code carries 3 mixins + 1 injected interface; the four `@Entrypoint(MAIN/CLIENT/SERVER/PRE_LAUNCH)` lifecycle classes + `ModMenuIntegration` (`@Entrypoint(MOD_MENU)`) live under `fabric/src/` because the non-MAIN slots have no FML manifest analog. On NeoForge the `@Mod("examplemod")` class on `NeoForgeMod` is auto-recognized as the MAIN entrypoint (Allay folds every `@Mod`-annotated class FQN into the `main` bucket and validates that exactly one such class exists with a value matching `mod_id`), so `processAnnotations` reports `5 entrypoints, 3 mixins, 1 injected interfaces` on Fabric and `1 entrypoints, 3 mixins, 1 injected interfaces` on NeoForge (the count is the size of the `main` bucket — pre-`@Mod`-recognition this said `0 entrypoints`). Forge configures and Allay resolves its artifact cleanly (`net.minecraftforge:forge:26.1-62.0.9`, latest stable on https://files.minecraftforge.net/), but `:forge:compileJava` still fails for source-side reasons — see the "Forge bring-up" section below.
- [x] **C3** — Trove bundled via Allay's slim DSL on all three loaders, per the A1–A6 surface that shipped in `allay/main` 2026-05-12. The contract is now spread across three files per loader:
  - Root `gradle.properties` (hoisted in AL-001): `library_id=me.roundaround:trove` — Allay reads this at plugin-apply and creates the `troveBundle` configuration. Every loader subproject sees the value via AllayProperties' subproject→root fallback, so the key lives in one place instead of three.
  - Root `build.gradle.kts` `allay { library { ... } }` (hoisted in AL-001 DSL phase): `version.set("5.0.0")` + `perLoader.set(true)` declared once on the umbrella. Each loader subproject's `AllayExtension` inherits both Properties via `Property.convention(parentProvider)` at plugin-apply, so neither per-loader build file re-declares them.
  - `build.gradle.kts` top-level `dependencies { "troveBundle"("me.roundaround:trove-config-gui"); "troveBundle"("me.roundaround:trove-network") }`. Transitive closure (config → core, observables; config-gui → config, gui, observables) flows from each module's published POM per Trove SPEC §3.4.
  - `build.gradle.kts` top-level `repositories { exclusiveContent { forRepository { mavenLocal() }; filter { includeModuleByRegex("me\\.roundaround", "trove(-.+)?") } } }` — repository selection moved to the consumer in A5, scoped to Trove coords so it doesn't shadow other deps.

  ExampleModConfig (4 option types) + ExampleModConfigScreen + Fabric ModMenuIntegration in source. The four C3 bundling contracts were verified on Fabric (244 relocated classes) and NeoForge (203 relocated classes) under the predecessor DSL: relocated namespace, merged lang (70 keys, zero unexpanded `${modId}`), rewritten mixin configs (consumer + Trove originals), library FMJs stripped. Forge axis is symmetric in the kts surface but resolution fails today — gated on Trove's Forge-axis JARs (workspace TASKS.md P5) and the source-side Forge 26.1 bring-up (F1+F2, see "Forge bring-up" below). M5 (workspace TASKS.md) re-verifies the contracts under the new DSL across all three loaders.
- [~] **C4** — partial. The OpenGL-required `runClient` launches are maintainer-only smoke tests (this scaffold can't run them from CI / a headless inspection session), but the surrounding task wiring is fully validated:
  - **`:fabric:variantJars`** produces `examplemod-0.1.0+26.1-{ALPHA,BETA}.jar` under `build/variants/`. `javap` on the extracted `Constants.class` from each variant confirms `ACTIVE_VARIANT` initializer rewritten to the matching enum case (`Variant.BASE` / `Variant.ALPHA` / `Variant.BETA`).
  - **`:fabric:updateInterfaceInjections`** scans 19 source files, resolves `Mountable -> [GameEntity]`, and writes `custom.loom:injected_interfaces` into the source `fabric.mod.json`.
  - **`:neoforge:updateInterfaceInjections`** does the symmetric NeoForge-side work: appends `interfaceInjections = "META-INF/interface_injections.json"` to the `[[mods]]` table and writes the sidecar JSON.
  - **`:fabric:runClient`** task config inspected via probe init script — `mainClass = net.fabricmc.loader.impl.launch.knot.KnotClient`, JVM args + `-Dfabric.development=true` + native lib path, standard Mojang launcher program-arg shape, deps wired to `assemble`/`fetchAssets`/`extractNatives`.
  - **`:neoforge:runClient`** task config — `mainClass = net.neoforged.fml.startup.Client`, JVM args include the four FML flags pulled from userdev `runs.client.jvmArgs` (`--enable-native-access`, two `--add-opens`/`--add-exports`, `--sun-misc-unsafe-memory-access`), program args `--version 26.1.2.41-beta --assetIndex {resolved-from-metadata} --assetsDir {abs-path}` from userdev `runs.client.args`, `MOD_CLASSES` env var wired via the named `EnvVarCallable` for `{source_roots}` substitution at task time.
  - Forge 26.1 has shipped (latest `26.1-62.0.9`) and Allay's dep-resolution + userdev-libraries chain handle the artifact cleanly; the remaining blocker for `:forge:runClient` / `:forge:variantJars` is the source-side bring-up captured under "Forge bring-up" below.

## Per-loader registry: `examplemod:example_block`

Each loader uses its own idiomatic registry mechanism, sharing the same `Identifier` + `ResourceKey` instances from `common/.../content/ExampleModIds`:

| Loader | Init point | Registry pattern |
|---|---|---|
| Fabric | `@Entrypoint(MAIN)` no-arg constructor (Allay's contract) | `Registry.register(BuiltInRegistries.BLOCK / .ITEM, ResourceKey, instance)` — eager. Block + BlockItem instances are static-final fields on `FabricBlocks`, constructed at class-init time with their `ResourceKey` baked into `BlockBehaviour.Properties` / `Item.Properties` via `.setId(...)`. `ModMain`'s constructor calls `FabricBlocks.register()`. |
| NeoForge | `@Mod("examplemod")` constructor `(IEventBus modBus, ModContainer container)` — auto-recognized as MAIN by Allay (no `@Entrypoint(MAIN)` needed) and validated against `mod_id` at `populateModResources` time. | `DeferredRegister.Blocks` + `DeferredRegister.Items` keyed on the namespace; `registerSimpleBlock(name, Supplier<Properties>)` and `registerSimpleBlockItem(DeferredHolder)` defer instance construction until NeoForge's `RegisterEvent` fan-out. `NeoForgeMod` constructor calls `NeoForgeBlocks.register(modBus)` to bind both DeferredRegisters to the consumer mod bus. |
| Forge | `@Mod("examplemod")` constructor — Forge 26.1's API has converged toward NeoForge's, so the canonical signature is the same `(IEventBus modBus, ModContainer container)` shape NeoForge uses. Same `@Mod`-as-MAIN auto-recognition as NeoForge. | The placeholder still uses the pre-26.1 idioms (`ForgeRegistries.BLOCKS` / `RegistryObject<T>` / `FMLJavaModLoadingContext.get().getModEventBus()`), none of which exist in Forge 26.1; needs a rewrite against the real 26.1 API (likely a near-mirror of `NeoForgeBlocks.java`'s DeferredRegister flow). Does not compile against `26.1-62.0.9`. |

Block resources (blockstate, models, lang entry) live in `common/src/main/resources/` and ship to all three loader JARs unchanged. The block model parents `minecraft:block/cube_all` with `minecraft:block/stone` as the texture, so no custom PNG is required — the block visually looks like stone but has its own ID, registration entry, and lang label (`Example Block`). Allay's lang merger picks up the consumer's `block.examplemod.example_block` entry via the multi-source-dir fix in upstream Allay (commit `a54cdbf`); the bundled `assets/examplemod/lang/en_us.json` carries 71 keys total (70 from Trove + this one).

`runClient` on NeoForge is unblocked by Allay's A2 fix
(`net.neoforged.fml.startup.Client` + userdev `runs.{type}` integration). Forge
remains pending end-to-end verification — `runClient` may need ad-hoc debugging
when first wired.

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
  because this consumer opts into bundling a library (`troveBundle(...)`). Allay's
  `generateBundleInfo` task emits it with the same consumer identity fields, so that
  Trove's compiled code can read them at runtime.

The two classes serve complementary roles, not duplicate ones:

| | `Constants` | `BundleInfo` |
|---|---|---|
| Namespace | Consumer (`com.example.examplemod.generated`) | Library (`me.roundaround.trove.gen`) — relocated to `com.example.examplemod.trove.gen` in the shipped JAR |
| Readers | The consumer mod's own source code | The bundled library's compiled bytecode |
| Why it exists | Compile-time access to identity + user-defined constants | The library is built **standalone** (no consumer exists yet at library-publish time), so its source code cannot reference a consumer class by name. The library reads its own `BundleInfo` stub at compile time; Shadow's Phase 11e relocation rewrites the FQN at consumer-build time so the bytecode resolves to the consumer-specific copy at runtime. |
| Loader info? | Yes — `LOADER` + `LOADER_VERSION` (per-loader value) | No — the library declares its loader axis at its own publish coordinates |

See Allay's `GenerateBundleInfoTask` / `GenerateConstantsTask` javadocs and Allay SPEC §5.7 for the full design rationale.

## Forge bring-up

Forge 26.1 has shipped — eight builds and counting, latest `26.1-62.0.9`,
listed at https://files.minecraftforge.net/net/minecraftforge/forge/index_26.1.html.
The earlier "no Forge release for MC 26.1" caveat in this README and in
`forge/gradle.properties` was stale and has been corrected. Allay's
dep-resolution + `LoaderUserdevLibrariesValueSource` chain handle
`net.minecraftforge:forge:26.1-62.0.9` cleanly (Allay's `LoaderProfile`
auto-prefixes `minecraft_version-` for the Forge coord, so
`loader_version` stays the plain Forge component, e.g. `62.0.9`);
`:forge:compileJava` makes it past dep resolution and into javac, where
it then fails for these source-side reasons:

1. **Forge 26.1's API has converged toward NeoForge's, but
   `ForgeMod.java` / `ForgeBlocks.java` still use pre-26.1 idioms.**
   Compile errors center on `net.minecraftforge.eventbus.api.IEventBus`,
   `net.minecraftforge.registries.{DeferredRegister, ForgeRegistries,
   RegistryObject}`, and `FMLJavaModLoadingContext.get().getModEventBus()`
   — all gone in 26.1. The replacement shape is almost certainly a
   near-mirror of `NeoForgeMod.java` / `NeoForgeBlocks.java`, but
   verifying the exact 26.1 package layout is its own piece of work.
2. **Trove's Forge-axis JARs don't exist yet.** The kts surface on
   `forge/build.gradle.kts` is already symmetric with `fabric/` and
   `neoforge/` (workspace TASKS.md M2 + M3 added `library_id` in
   `gradle.properties`, the slim `library { version; perLoader }` block,
   the consumer-managed `mavenLocal()` repo, and the
   `troveBundle(trove-config-gui, trove-network)` deps). But
   `me.roundaround:trove-forge-{module}` artifacts don't exist in any
   Maven repo today — the Trove Forge-axis port is the remaining v1
   implementation work, broken out as P5.1–P5.5 in the workspace
   TASKS.md. Once Trove publishes those six JARs, `:forge:build`
   resolves `troveBundle` and `common/`'s `me.roundaround.trove.*`
   imports compile.

The order to actually unblock Forge end-to-end is roughly: (1) → (2) →
re-run `:forge:processAnnotations` (already passes its scanner contract
once the source compiles, since `@Mod("examplemod")` on `ForgeMod` is
recognized via the Forge-specific descriptor) → `:forge:runClient`.
