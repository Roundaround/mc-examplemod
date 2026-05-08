// Fabric loader subproject for examplemod. CONTINUATION.md C2 wires the full
// Allay DSL surface here; C3 will add the library{} block to bundle Trove.

import me.roundaround.allay.devworld.PrepareDevWorldTask

plugins {
    id("me.roundaround.allay")
}

allay {
    // Library bundling (SPEC §5.4 / Phase 11). Requested module set
    // {config-gui} closes transitively to {config-gui, config, gui,
    // observables, core} via moduleDependencies; perLoader=true selects
    // the per-loader artifact ID pattern (trove-fabric-{module}). Trove
    // 5.0.0 must be present in Maven Local — see ../trove for the
    // upstream build.
    library {
        coordinates.set("me.roundaround:trove")
        version.set("5.0.0")
        local.set(true)
        perLoader.set(true)
        modules.set(setOf("config-gui"))
        moduleDependencies.set(mapOf(
            "config-gui"  to setOf("config", "gui", "observables"),
            "config"      to setOf("core", "observables"),
            "core"        to emptySet(),
            "gui"         to emptySet(),
            "network"     to emptySet(),
            "observables" to emptySet(),
        ))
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

sourceSets.main.get().java.srcDir(layout.projectDirectory.dir("../common/src/main/java"))
sourceSets.main.get().resources.srcDir(layout.projectDirectory.dir("../common/src/main/resources"))

// PrepareDevWorld customization (SPEC §5.11). Demonstrates the no-DSL property
// override path — `tasks.named<PrepareDevWorldTask>("prepareDevWorld") { ... }`
// is the documented surface. Override one default to prove the wiring.
tasks.named<PrepareDevWorldTask>("prepareDevWorld") {
    optionsTxtSoundMusic.set(0.25)
}
