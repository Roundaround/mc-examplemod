// Fabric loader subproject for examplemod. Most Allay DSL inherits from
// the umbrella's `allay {}` block at ../build.gradle.kts (AL-001 DSL
// hoist) — only loader-specific overrides and non-managed sub-blocks
// (constants Map, annotations booleans, modrinth dependencies Set) live
// here.

import me.roundaround.allay.devworld.PrepareDevWorldTask

plugins {
    id("me.roundaround.allay")
}

// Repository selection is the consumer's responsibility now that the
// retired `library.local` flag is gone — exclusiveContent restricts
// mavenLocal to me.roundaround:trove-* (so it doesn't shadow other
// deps) and prevents other repos from serving those coords (so the
// locally-published version always wins). Trove 5.0.0 must be present
// in Maven Local for the bundle to resolve — see ../trove.
repositories {
    exclusiveContent {
        forRepository { mavenLocal() }
        filter { includeModuleByRegex("me\\.roundaround", "trove(-.+)?") }
    }
}

allay {
    // Constants (SPEC §5.7) — emitted as
    // `com.example.examplemod.generated.Constants` alongside the always-
    // included GROUP_ID / MOD_ID / VERSION fields. Non-managed Map →
    // re-declared per loader (the umbrella's constants block isn't
    // inherited under AL-001 phase 1).
    constants {
        put("MAX_ENTITIES", 256)
        put("FEATURE_FLAG", true)
        put("DEBUG_NAMESPACE", "examplemod")
    }

    // Annotation processing (SPEC §5.6). All three on by default;
    // calling setEnabled(true) explicitly so the toggle path is
    // exercised. Non-managed booleans → re-declared per loader.
    annotations {
        entrypoints { setEnabled(true) }
        mixins { setEnabled(true) }
        injectedInterfaces { setEnabled(true) }
    }

    modrinth {
        // Fabric-specific Modrinth deps. modrinth.projectId is inherited
        // from the umbrella; only the per-loader dependency set lives
        // here. NeoForge/Forge consumers don't need fabric-api — the
        // loader ships its own platform API — and they don't ship
        // ModMenu, so this block is Fabric-only.
        dependencies {
            required("fabric-api")
            optional("modmenu")
        }
    }
}

// Per-module Trove deps on the `troveBundle` configuration Allay
// created at plugin-apply from `library_id`. Version-less by design:
// the trove-bom platform Allay adds to `troveBundle` (from
// library.version inherited from the umbrella) pins each module at
// 5.0.0+26.1 via its <dependencyManagement> block. perLoader=true
// (also inherited) rewrites these to me.roundaround:trove-fabric-{module}
// at resolution time. Transitive closure (config → core, observables;
// config-gui → config, gui, observables) flows from each module's
// published POM per Trove SPEC §3.4.
dependencies {
    "troveBundle"("me.roundaround:trove-config-gui")
    "troveBundle"("me.roundaround:trove-network")
}

sourceSets.main.get().java.srcDir(layout.projectDirectory.dir("../common/src/main/java"))
sourceSets.main.get().resources.srcDir(layout.projectDirectory.dir("../common/src/main/resources"))

// PrepareDevWorld customization (SPEC §5.11). Demonstrates the no-DSL
// property override path — `tasks.named<PrepareDevWorldTask>(...) { ... }`
// is the documented surface.
tasks.named<PrepareDevWorldTask>("prepareDevWorld") {
    optionsTxtSoundMusic.set(0.25)
}
