// Umbrella project for examplemod (AL-001 DSL hoist). Applies the Allay
// plugin so the shared `allay { ... }` block below registers on the root
// `AllayExtension`, then Allay's umbrella-mode detection short-circuits
// past the compile/run/publish configurator chain (the root has no
// `loader_version` and has three Gradle subprojects — see Allay's
// AllayPlugin#isUmbrellaProject).
//
// Each loader subproject's plugin-apply wires its `AllayExtension` to
// inherit every managed Property's value from this root extension via
// `Property.convention(parentProvider)`. The result: keys whose values
// are identical across fabric/, neoforge/, forge/ live once here, and
// per-loader build.gradle.kts only carries genuine loader-specific
// overrides.
//
// What inherits today:
//   description / authors / repository                    (AL-001 follow-on, 2026-05-17)
//   library.{version, perLoader}
//   annotations.{enabled, entrypoints.enabled, mixins.enabled,
//                injectedInterfaces.enabled}             (AL-036, 2026-05-17)
//   modrinth.{projectId, dependencies.{required,
//             optional, incompatible, embedded}}          (AL-036 follow-on, 2026-05-17)
//   curseforge.{projectId, dependencies.{required, …}}    (AL-036 follow-on, 2026-05-17)
//   release.{descriptionFile, changelogFile, versionType, gameVersions,
//            loaders, sourcesJar}
//   constants — umbrella's `Constants.java` is written into a shared
//               `{umbrellaBuildDir}/generated/sources/java/constants-common/`
//               dir; each loader subproject's main source set adds that
//               dir as a srcDir so the file is compiled into every
//               loader output (AL-035, 2026-05-17). Per-loader subprojects
//               can still declare their own `constants { … }` block for
//               loader-specific values — they write `{Loader}Constants.java`
//               (FabricConstants, NeoForgeConstants, ForgeConstants) into
//               their own per-subproject generated dir.
//
// Dependency-set inheritance is *additive*: umbrella's
// `required("fabric-api")` and a loader's `required("modmenu")` merge
// to `[fabric-api, modmenu]` rather than the loader's value
// replacing the umbrella's. See SPEC §4.0 for the addAll-vs-convention
// implementation note.

plugins {
    id("me.roundaround.allay")
}

allay {
    // Identity-level mod metadata (AL-001 follow-on, 2026-05-17). The
    // patcher writes these into the loader's manifest at populate time:
    //   description → fabric.mod.json `description` /
    //                 NeoForge & Forge [[mods]].description
    //   authors     → fabric.mod.json `authors` (JSON array) /
    //                 NeoForge & Forge [[mods]].authors (comma-joined
    //                 string — those schemas store it as one string,
    //                 not an array)
    //   repository  → fabric.mod.json `contact.sources` /
    //                 NeoForge & Forge [[mods]].sourceURL
    // An authored manifest field always wins over the DSL value, so a
    // consumer who needs Fabric's richer [{name, contact}] author shape
    // can author authors in fabric.mod.json and leave authors here as
    // a fallback for the TOML loaders.
    description.set("Every-Allay-feature multi-loader integration example.")
    authors.set(listOf("Roundaround"))
    repository.set("https://github.com/Roundaround/examplemod")

    // Library bundling (SPEC §5.4 / Phase 11). `version` pins the
    // me.roundaround:trove-bom:5.0.0+26.1 platform Allay adds to
    // `troveBundle`, so per-module deps (declared on each loader's
    // troveBundle configuration below) resolve version-less through
    // the BOM. `perLoader=true` turns on the dep-substitution rule
    // that rewrites me.roundaround:trove-{module} →
    // me.roundaround:trove-{loader}-{module} at resolution time.
    library {
        version.set("5.0.0")
        perLoader.set(true)
    }

    // Modrinth (SPEC §5.14). projectId is a placeholder slug — real
    // publishing requires `modrinth_token` in gradle.properties. The
    // dependency sets now inherit additively (AL-036 follow-on:
    // `SetProperty.addAll` capture), so the umbrella can declare deps
    // shared across all three loaders and per-loader subprojects can
    // augment them. examplemod's only Modrinth dep — fabric-api — is
    // Fabric-specific, so it stays in fabric/build.gradle.kts rather
    // than the umbrella; nothing to hoist here yet.
    modrinth {
        projectId.set("examplemod")
    }

    // CurseForge (SPEC §5.14). projectId left UNSET → silent skip per
    // SPEC §5.14; uncomment when a real CF project ID is in hand.
    curseforge {
        // projectId.set(0)
    }

    // Release metadata (SPEC §4.8). Description / changelog files
    // referenced here drive Modrinth / CurseForge page rendering at
    // publishMod time. All six release fields are managed Properties,
    // so the umbrella's values flow into every loader subproject.
    release {
        versionType.set("beta")
        descriptionFile.set(file("README.md"))
        sourcesJar.set(true)
    }

    // Constants (SPEC §4.2 / §5.7 — AL-035). The umbrella's
    // generateConstants writes a single `Constants` class with these
    // shared fields into `{umbrellaBuildDir}/generated/sources/java/
    // constants-common/`; each loader subproject's main source set
    // pulls that dir in via srcDir so the file is compiled into every
    // loader output. The umbrella class omits LOADER / LOADER_VERSION
    // (loader-agnostic by construction); per-loader subprojects with
    // their own `constants { … }` block emit `{Loader}Constants`
    // alongside, with LOADER / LOADER_VERSION included.
    constants {
        put("MAX_ENTITIES", 256)
        put("FEATURE_FLAG", true)
        put("DEBUG_NAMESPACE", "examplemod")
    }
}
