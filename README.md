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
- [x] **C2** — every Allay DSL surface wired on each loader (variants, constants, annotations, modrinth, curseforge, release, prepareDevWorld). Common code carries 4 entrypoints, 3 mixins, 1 injected interface; `processAnnotations` is green on Fabric and NeoForge. Forge configures but `compileJava` fails because no Forge release for MC 26.1 has shipped yet (`net.minecraftforge:forge:*` 26.1-compatible coord is unavailable on `https://maven.minecraftforge.net/`); revisit when Forge ships a 26.1 release.
- [x] **C3** — Trove bundled via `library { coordinates = "me.roundaround:trove"; perLoader = true; modules = setOf("config-gui") }` on fabric/ and neoforge/. ExampleModConfig (4 option types) + ExampleModConfigScreen + Fabric ModMenuIntegration in source. Verified against the four CONTINUATION.md C3 contracts: relocated namespace (244 classes Fabric / 203 NeoForge), merged lang (70 keys, zero unexpanded `${modId}`), rewritten mixin configs (consumer + Trove originals), library FMJs stripped.
- [~] **C4** — partial. The OpenGL-required `runClient` launches are maintainer-only smoke tests (this scaffold can't run them from CI / a headless inspection session), but the surrounding task wiring is fully validated:
  - **`:fabric:variantJars`** produces `examplemod-0.1.0+26.1-{ALPHA,BETA}.jar` under `build/variants/`. `javap` on the extracted `Constants.class` from each variant confirms `ACTIVE_VARIANT` initializer rewritten to the matching enum case (`Variant.BASE` / `Variant.ALPHA` / `Variant.BETA`).
  - **`:fabric:updateInterfaceInjections`** scans 19 source files, resolves `Mountable -> [GameEntity]`, and writes `custom.loom:injected_interfaces` into the source `fabric.mod.json`.
  - **`:neoforge:updateInterfaceInjections`** does the symmetric NeoForge-side work: appends `interfaceInjections = "META-INF/interface_injections.json"` to the `[[mods]]` table and writes the sidecar JSON.
  - **`:fabric:runClient`** task config inspected via probe init script — `mainClass = net.fabricmc.loader.impl.launch.knot.KnotClient`, JVM args + `-Dfabric.development=true` + native lib path, standard Mojang launcher program-arg shape, deps wired to `assemble`/`fetchAssets`/`extractNatives`.
  - **`:neoforge:runClient`** task config — `mainClass = net.neoforged.fml.startup.Client`, JVM args include the four FML flags pulled from userdev `runs.client.jvmArgs` (`--enable-native-access`, two `--add-opens`/`--add-exports`, `--sun-misc-unsafe-memory-access`), program args `--version 26.1.2.41-beta --assetIndex {resolved-from-metadata} --assetsDir {abs-path}` from userdev `runs.client.args`, `MOD_CLASSES` env var wired via the named `EnvVarCallable` for `{source_roots}` substitution at task time.
  - Forge stays blocked on the missing 26.1 release artifact — neither runClient nor variantJars can run there until Forge ships.

`runClient` on NeoForge is unblocked by Allay's A2 fix
(`net.neoforged.fml.startup.Client` + userdev `runs.{type}` integration). Forge
remains pending end-to-end verification — `runClient` may need ad-hoc debugging
when first wired.
