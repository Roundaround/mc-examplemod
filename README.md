# examplemod

Every-Allay-feature multi-loader integration example. Lives at the workspace root (sibling to `allay/`, `trove/`, etc.) rather than under `allay/examples/` because it exercises the full surface across three loaders and a real bundled library — the smaller targeted examples already have homes:

- `allay/examples/sample-consumer/` — single-loader DSL-surface demonstration.
- `allay/examples/trove-bundle-test/` — Phase 11 library-bundling pipeline regression target.

This project's purpose is the maintainer-only `runClient` smoke and the visual end-to-end demonstration of Allay + Trove, and it is **not a published mod**.

## Layout

```
examplemod/
  settings.gradle.kts        # registers fabric, neoforge, forge subprojects
  gradle.properties          # shared identity (group_id, mod_version, minecraft_version)
  common/                    # loader-agnostic source, src-merged into each loader project
    src/main/{java,resources}/
  fabric/
    build.gradle.kts         # applies me.roundaround.allay; loader=fabric
    gradle.properties        # mod_id=examplemod, loader=fabric, fabric_version, mod_menu_version
    src/main/java/com/example/examplemod/fabric/...
  neoforge/                  # loader=neoforge; NeoForge 26.1+ (fml.startup.Client entry)
  forge/                     # loader=forge; least-validated of the three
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
- [x] **C3** — Trove bundled via `library { coordinates = "me.roundaround:trove"; perLoader = true; modules = setOf("config-gui") }` on fabric/ and neoforge/. ExampleModConfig (4 option types) + ExampleModConfigScreen + Fabric ModMenuIntegration in source. Verified against the four CONTINUATION.md C3 contracts: relocated namespace (244 classes Fabric / 203 NeoForge), merged lang (70 keys, zero unexpanded `${modId}`), rewritten mixin configs (consumer + Trove originals), library FMJs stripped.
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

## Forge bring-up

As of 2026-05-09 Forge 26.1 has shipped — eight builds, latest `26.1-62.0.9`,
listed at https://files.minecraftforge.net/net/minecraftforge/forge/index_26.1.html.
The earlier "no Forge release for MC 26.1" caveat in this README and in
`forge/gradle.properties` was stale and has been corrected. Allay's
dep-resolution + `LoaderUserdevLibrariesValueSource` chain handle
`net.minecraftforge:forge:26.1-62.0.9` cleanly; `:forge:compileJava` makes
it past dep resolution and into javac, where it then fails for these
source-side reasons:

1. **`loader_version` coord-format quirk.** Forge's maven coord uses the
   `{mc}-{forge}` convention (`net.minecraftforge:forge:26.1-62.0.9`),
   unlike NeoForge whose version string already encodes the MC version
   (`26.1.X.Y`). `forge/gradle.properties` therefore has to spell out the
   full `26.1-62.0.9` for `loader_version` today. The cleaner fix is on
   the Allay side: `LoaderProfile.FORGE.launcherCoordinate(...)` should
   prefix `minecraft_version-` automatically so consumers can keep
   `loader_version=62.0.9`. Tracked separately from this scaffold.
2. **Forge 26.1's API has converged toward NeoForge's, but
   `ForgeMod.java` / `ForgeBlocks.java` still use pre-26.1 idioms.**
   Compile errors center on `net.minecraftforge.eventbus.api.IEventBus`,
   `net.minecraftforge.registries.{DeferredRegister, ForgeRegistries,
   RegistryObject}`, and `FMLJavaModLoadingContext.get().getModEventBus()`
   — all gone in 26.1. The replacement shape is almost certainly a
   near-mirror of `NeoForgeMod.java` / `NeoForgeBlocks.java`, but
   verifying the exact 26.1 package layout is its own piece of work.
3. **Trove isn't bundled on the Forge subproject.** `fabric/build.gradle.kts`
   and `neoforge/build.gradle.kts` both apply
   `library { coordinates = "me.roundaround:trove"; perLoader = true; modules = setOf("config-gui") }`,
   but `forge/build.gradle.kts` doesn't. `common/`'s `ExampleModConfig` /
   `ExampleModConfigScreen` import `me.roundaround.trove.*` symbols, so
   on the Forge classpath they resolve to nothing. Adding the same
   `library { … }` block on Forge is the trivially symmetric fix once
   Trove publishes a Forge variant.

The order to actually unblock Forge end-to-end is roughly: (1) → (2) →
(3) → re-run `:forge:processAnnotations` (already passes its scanner
contract once the source compiles, since `@Mod("examplemod")` on
`ForgeMod` is recognized via the Forge-specific descriptor) → `:forge:runClient`.
