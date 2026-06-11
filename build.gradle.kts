// Umbrella project for examplemod. Applies the Allay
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
//   displayName / description / authors / repository /
//   homepage / issues / icon / logoFile
//   annotations.{enabled, entrypoints.enabled, mixins.enabled,
//                injectedInterfaces.enabled}            
//   modrinth.{projectId, dependencies.{required,
//             optional, incompatible, embedded}}         
//   curseforge.{projectId, dependencies.{required, …}}   
//   release.{descriptionFile, changelogFile, changelogDir, changelog(...),
//            versionType, gameVersions, loaders, sourcesJar (Maven),
//            uploadSourcesJar (Modrinth/CF, default false),
//            minecraftVersions("a".."b")}
//   constants — umbrella's `Constants.java` is written into a shared
//               `{umbrellaBuildDir}/generated/sources/java/constants-common/`
//               dir; each loader subproject's main source set adds that
//               dir as a srcDir so the file is compiled into every
//               loader output. Per-loader subprojects
//               can still declare their own `constants { … }` block for
//               loader-specific values — they write `{Loader}Constants.java`
//               (FabricConstants, NeoForgeConstants, ForgeConstants) into
//               their own per-subproject generated dir.
//
// Library bundling moved out of both the DSL and the property surface
// entirely. Each loader subproject declares its own `libBundle` deps in
// its build.gradle.kts directly — see fabric/build.gradle.kts for the
// shape. Allay derives per-library identity from the resolved artifact
// metadata at JAR-assembly time.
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
    // Identity-level mod metadata. The
    // patcher writes these into the loader's manifest at populate time:
    // Manifest mapping:
    //   displayName → Fabric `name` / NeoForge & Forge [[mods]].displayName
    //   description → Fabric `description` / NeoForge & Forge [[mods]].description
    //   authors     → Fabric `authors` (JSON array) / NeoForge & Forge [[mods]].authors
    //   repository  → Fabric `contact.sources` / NeoForge & Forge [[mods]].sourceURL
    //   homepage    → Fabric `contact.homepage` / NeoForge & Forge [[mods]].displayURL
    //   issues      → Fabric `contact.issues` / NeoForge & Forge issueTrackerURL
    //   icon        → Fabric `icon` / fallback for NeoForge & Forge logoFile
    //   logoFile    → NeoForge & Forge [[mods]].logoFile (falls back to icon)
    // An authored manifest field always wins over the DSL value.
    displayName.set("Example Mod")
    description.set("Every-Allay-feature multi-loader integration example.")
    authors.set(listOf("Roundaround"))
    repository.set("https://github.com/Roundaround/examplemod")
    homepage.set("https://github.com/Roundaround/examplemod")
    issues.set("https://github.com/Roundaround/examplemod/issues")

    // Modrinth (SPEC §5.14). projectId is a placeholder slug — real
    // publishing requires `modrinth_token` in gradle.properties. The
    // dependency sets now inherit additively, so the umbrella can declare deps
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
        sourcesJar.set(true)            // sources JAR with the Maven publication
        // uploadSourcesJar.set(true)   // opt-in: ALSO attach sources to Modrinth/CF (default off)
        // Declare the compatible MC span with Kotlin range syntax. Expands to
        // every release in the window (26.1, 26.1.1, 26.1.2) for platform
        // game_versions and renders the version title as "… for 26.1-26.1.2 …".
        minecraftVersions("26.1".."26.1.2")
        // Inline changelog — each entry becomes a markdown bullet on the
        // Modrinth/CurseForge version page. Wins over changelogFile if both set.
        changelog(
            "Ported the integration example to the new Allay publish DSL",
            "Demonstrate multi-MC + multi-loader + inline changelog",
        )
    }

    // Constants (SPEC §4.2 / §5.7 — ). The umbrella's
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
