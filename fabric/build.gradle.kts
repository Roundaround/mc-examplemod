// Fabric loader subproject for examplemod. CONTINUATION.md C2 wires the full
// Allay DSL surface here; C3 will add the library{} block to bundle Trove.

import me.roundaround.allay.devworld.PrepareDevWorldTask

plugins {
    id("me.roundaround.allay")
}

// Library identity comes from `library_id` in gradle.properties; Allay
// reads it at plugin-apply and creates the `troveBundle` configuration.
// Repository selection is the consumer's responsibility now that the
// retired `library.local` flag is gone — this exclusiveContent block
// restricts mavenLocal to me.roundaround:trove-* (so it doesn't shadow
// other deps) and prevents other repos from serving those coords (so
// the locally-published version always wins). Trove 5.0.0 must be
// present in Maven Local for the bundle to resolve — see ../trove.
repositories {
    exclusiveContent {
        forRepository { mavenLocal() }
        filter { includeModuleByRegex("me\\.roundaround", "trove(-.+)?") }
    }
}

allay {
    // Library bundling (SPEC §5.4 / Phase 11). `version` pins the
    // me.roundaround:trove-bom:5.0.0+26.1 platform that Allay adds to
    // `troveBundle`, so per-module deps (declared in the
    // `dependencies { troveBundle(...) }` block at M3) resolve
    // version-less through the BOM. `perLoader=true` turns on the
    // dependency-substitution rule that rewrites
    // me.roundaround:trove-{module} → me.roundaround:trove-fabric-{module}
    // at resolution time (loader=fabric in gradle.properties).
    library {
        version.set("5.0.0")
        perLoader.set(true)
    }

    // Constants (SPEC §5.7) — emitted as `com.example.examplemod.generated.Constants`
    // alongside the always-included GROUP_ID / MOD_ID / VERSION fields.
    constants {
        put("MAX_ENTITIES", 256)
        put("FEATURE_FLAG", true)
        put("DEBUG_NAMESPACE", "examplemod")
    }

    // Variants (SPEC §5.10). BASE + ALPHA + BETA pairs; VariantJarsTask
    // rewrites Constants.ACTIVE_VARIANT at JAR-assembly time so the per-
    // variant JARs each ship with the right enum case.
    variants {
        create("ALPHA", "BETA")
    }

    // Annotation processing (SPEC §5.6). All three on by default; calling
    // setEnabled(true) explicitly here so the toggle path is exercised.
    annotations {
        entrypoints { setEnabled(true) }
        mixins { setEnabled(true) }
        injectedInterfaces { setEnabled(true) }
    }

    // Modrinth (SPEC §5.14). projectId is a placeholder slug — real publishing
    // requires `modrinth_token` in gradle.properties.
    modrinth {
        projectId.set("examplemod")
        dependencies {
            required("fabric-api")
            optional("modmenu")
        }
    }

    // CurseForge (SPEC §5.14). projectId left UNSET → silent skip per SPEC
    // §5.14; uncomment when a real CF project ID is in hand.
    curseforge {
        // projectId.set(0)
        // dependencies {
        //     required(306612)  // fabric-api numeric project ID
        // }
    }

    // Release metadata (SPEC §4.8). Description / changelog files referenced
    // here drive Modrinth / CurseForge page rendering at publishMod time.
    release {
        versionType.set("beta")
        descriptionFile.set(rootProject.file("README.md"))
        sourcesJar.set(true)
    }
}

// Per-module Trove deps on the `troveBundle` configuration Allay
// created at plugin-apply from `library_id`. Version-less by design:
// the trove-bom platform Allay adds to `troveBundle` (from
// library.version) pins each module at 5.0.0+26.1 via its
// <dependencyManagement> block. perLoader=true rewrites these to
// me.roundaround:trove-fabric-{module} at resolution time.
// Transitive closure (config → core, observables; config-gui → config,
// gui, observables) flows from each module's published POM per Trove
// SPEC §3.4.
dependencies {
    "troveBundle"("me.roundaround:trove-config-gui")
    "troveBundle"("me.roundaround:trove-network")
}

sourceSets.main.get().java.srcDir(layout.projectDirectory.dir("../common/src/main/java"))
sourceSets.main.get().resources.srcDir(layout.projectDirectory.dir("../common/src/main/resources"))

// PrepareDevWorld customization (SPEC §5.11). Demonstrates the no-DSL property
// override path — `tasks.named<PrepareDevWorldTask>("prepareDevWorld") { ... }`
// is the documented surface. Override one default to prove the wiring.
tasks.named<PrepareDevWorldTask>("prepareDevWorld") {
    optionsTxtSoundMusic.set(0.25)
}
