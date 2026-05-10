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
- [x] **C2** — every Allay DSL surface wired on each loader (variants, constants, annotations, modrinth, curseforge, release, prepareDevWorld). Common code carries 3 mixins + 1 injected interface; the four `@Entrypoint(MAIN/CLIENT/SERVER/PRE_LAUNCH)` lifecycle classes + `ModMenuIntegration` (`@Entrypoint(MOD_MENU)`) live under `fabric/src/` because the non-MAIN slots have no FML manifest analog. On NeoForge the `@Mod("examplemod")` class on `NeoForgeMod` is auto-recognized as the MAIN entrypoint (Allay folds every `@Mod`-annotated class FQN into the `main` bucket and validates that exactly one such class exists with a value matching `mod_id`), so `processAnnotations` reports `5 entrypoints, 3 mixins, 1 injected interfaces` on Fabric and `1 entrypoints, 3 mixins, 1 injected interfaces` on NeoForge (the count is the size of the `main` bucket — pre-`@Mod`-recognition this said `0 entrypoints`). Forge configures but `compileJava` fails because no Forge release for MC 26.1 has shipped yet (`net.minecraftforge:forge:*` 26.1-compatible coord is unavailable on `https://maven.minecraftforge.net/`); revisit when Forge ships a 26.1 release.
- [x] **C3** — Trove bundled via `library { coordinates = "me.roundaround:trove"; perLoader = true; modules = setOf("config-gui") }` on fabric/ and neoforge/. ExampleModConfig (4 option types) + ExampleModConfigScreen + Fabric ModMenuIntegration in source. Verified against the four CONTINUATION.md C3 contracts: relocated namespace (244 classes Fabric / 203 NeoForge), merged lang (70 keys, zero unexpanded `${modId}`), rewritten mixin configs (consumer + Trove originals), library FMJs stripped.
- [~] **C4** — partial. The OpenGL-required `runClient` launches are maintainer-only smoke tests (this scaffold can't run them from CI / a headless inspection session), but the surrounding task wiring is fully validated:
  - **`:fabric:variantJars`** produces `examplemod-0.1.0+26.1-{ALPHA,BETA}.jar` under `build/variants/`. `javap` on the extracted `Constants.class` from each variant confirms `ACTIVE_VARIANT` initializer rewritten to the matching enum case (`Variant.BASE` / `Variant.ALPHA` / `Variant.BETA`).
  - **`:fabric:updateInterfaceInjections`** scans 19 source files, resolves `Mountable -> [GameEntity]`, and writes `custom.loom:injected_interfaces` into the source `fabric.mod.json`.
  - **`:neoforge:updateInterfaceInjections`** does the symmetric NeoForge-side work: appends `interfaceInjections = "META-INF/interface_injections.json"` to the `[[mods]]` table and writes the sidecar JSON.
  - **`:fabric:runClient`** task config inspected via probe init script — `mainClass = net.fabricmc.loader.impl.launch.knot.KnotClient`, JVM args + `-Dfabric.development=true` + native lib path, standard Mojang launcher program-arg shape, deps wired to `assemble`/`fetchAssets`/`extractNatives`.
  - **`:neoforge:runClient`** task config — `mainClass = net.neoforged.fml.startup.Client`, JVM args include the four FML flags pulled from userdev `runs.client.jvmArgs` (`--enable-native-access`, two `--add-opens`/`--add-exports`, `--sun-misc-unsafe-memory-access`), program args `--version 26.1.2.41-beta --assetIndex {resolved-from-metadata} --assetsDir {abs-path}` from userdev `runs.client.args`, `MOD_CLASSES` env var wired via the named `EnvVarCallable` for `{source_roots}` substitution at task time.
  - Forge stays blocked on the missing 26.1 release artifact — neither runClient nor variantJars can run there until Forge ships.

## Per-loader registry: `examplemod:example_block`

Each loader uses its own idiomatic registry mechanism, sharing the same `Identifier` + `ResourceKey` instances from `common/.../content/ExampleModIds`:

| Loader | Init point | Registry pattern |
|---|---|---|
| Fabric | `@Entrypoint(MAIN)` no-arg constructor (Allay's contract) | `Registry.register(BuiltInRegistries.BLOCK / .ITEM, ResourceKey, instance)` — eager. Block + BlockItem instances are static-final fields on `FabricBlocks`, constructed at class-init time with their `ResourceKey` baked into `BlockBehaviour.Properties` / `Item.Properties` via `.setId(...)`. `ModMain`'s constructor calls `FabricBlocks.register()`. |
| NeoForge | `@Mod("examplemod")` constructor `(IEventBus modBus, ModContainer container)` — auto-recognized as MAIN by Allay (no `@Entrypoint(MAIN)` needed) and validated against `mod_id` at `populateModResources` time. | `DeferredRegister.Blocks` + `DeferredRegister.Items` keyed on the namespace; `registerSimpleBlock(name, Supplier<Properties>)` and `registerSimpleBlockItem(DeferredHolder)` defer instance construction until NeoForge's `RegisterEvent` fan-out. `NeoForgeMod` constructor calls `NeoForgeBlocks.register(modBus)` to bind both DeferredRegisters to the consumer mod bus. |
| Forge | `@Mod("examplemod")` no-arg constructor (Forge convention) — same `@Mod`-as-MAIN auto-recognition as NeoForge. | `DeferredRegister<Block>` / `<Item>` via `ForgeRegistries.BLOCKS` / `ForgeRegistries.ITEMS`; `RegistryObject<T>` instead of `DeferredBlock<T>`; mod bus accessed via `FMLJavaModLoadingContext.get().getModEventBus()`. Currently a placeholder — won't compile until Forge ships an MC 26.1 release. |

Block resources (blockstate, models, lang entry) live in `common/src/main/resources/` and ship to all three loader JARs unchanged. The block model parents `minecraft:block/cube_all` with `minecraft:block/stone` as the texture, so no custom PNG is required — the block visually looks like stone but has its own ID, registration entry, and lang label (`Example Block`). Allay's lang merger picks up the consumer's `block.examplemod.example_block` entry via the multi-source-dir fix in upstream Allay (commit `a54cdbf`); the bundled `assets/examplemod/lang/en_us.json` carries 71 keys total (70 from Trove + this one).

`runClient` on NeoForge is unblocked by Allay's A2 fix
(`net.neoforged.fml.startup.Client` + userdev `runs.{type}` integration). Forge
remains pending end-to-end verification — `runClient` may need ad-hoc debugging
when first wired.
