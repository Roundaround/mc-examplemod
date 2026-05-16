// NeoForge loader subproject for examplemod. Allay DSL surface inherits
// from the umbrella's `allay {}` block at ../build.gradle.kts (AL-001
// DSL hoist) — see fabric/build.gradle.kts for the contract.

import me.roundaround.allay.devworld.PrepareDevWorldTask

plugins {
    id("me.roundaround.allay")
}

// perLoader=true (inherited) rewrites me.roundaround:trove-{module} →
// me.roundaround:trove-neoforge-{module} at resolution time.
repositories {
    exclusiveContent {
        forRepository { mavenLocal() }
        filter { includeModuleByRegex("me\\.roundaround", "trove(-.+)?") }
    }
}

allay {
    // Non-managed DSL — re-declared per loader until ConstantsExtension /
    // AnnotationsExtension become managed types (next phase of AL-001).
    constants {
        put("MAX_ENTITIES", 256)
        put("FEATURE_FLAG", true)
        put("DEBUG_NAMESPACE", "examplemod")
    }

    annotations {
        entrypoints { setEnabled(true) }
        mixins { setEnabled(true) }
        injectedInterfaces { setEnabled(true) }
    }

    // No modrinth.dependencies block — the loader ships its own platform API,
    // so we don't depend on fabric-api at the Modrinth metadata layer.
}

dependencies {
    "troveBundle"("me.roundaround:trove-config-gui")
    "troveBundle"("me.roundaround:trove-network")
}

sourceSets.main.get().java.srcDir(layout.projectDirectory.dir("../common/src/main/java"))
sourceSets.main.get().resources.srcDir(layout.projectDirectory.dir("../common/src/main/resources"))

tasks.named<PrepareDevWorldTask>("prepareDevWorld") {
    optionsTxtSoundMusic.set(0.25)
}
