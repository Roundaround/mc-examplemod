// Forge loader subproject for examplemod. The least-validated of the three
// loaders; runClient may need ad-hoc debugging in C4. The DSL surface is
// identical to neoforge/'s otherwise.

import me.roundaround.allay.devworld.PrepareDevWorldTask

plugins {
    id("me.roundaround.allay")
}

// Same shape as fabric/ and neoforge/ — see fabric/'s comments for the
// contract. perLoader=true rewrites me.roundaround:trove-{module} →
// me.roundaround:trove-forge-{module} at resolution time. The
// declaration is inert today: Trove's Forge-axis JARs don't exist yet
// (workspace TASKS.md P5) and the matching `troveBundle(...)` deps
// (workspace TASKS.md F4) are still gated on the source-side Forge 26.1
// bring-up (F1+F2). Landing the block now keeps M2's surface symmetric
// across all three loaders so F4 is a deps-only addition.
repositories {
    exclusiveContent {
        forRepository { mavenLocal() }
        filter { includeModuleByRegex("me\\.roundaround", "trove(-.+)?") }
    }
}

allay {
    library {
        version.set("5.0.0")
        perLoader.set(true)
    }

    constants {
        put("MAX_ENTITIES", 256)
        put("FEATURE_FLAG", true)
        put("DEBUG_NAMESPACE", "examplemod")
    }

    variants {
        create("ALPHA", "BETA")
    }

    annotations {
        entrypoints { setEnabled(true) }
        mixins { setEnabled(true) }
        injectedInterfaces { setEnabled(true) }
    }

    modrinth {
        projectId.set("examplemod")
    }

    curseforge {
        // projectId.set(0)
    }

    release {
        versionType.set("beta")
        descriptionFile.set(rootProject.file("README.md"))
        sourcesJar.set(true)
    }
}

// Same shape as fabric/'s and neoforge/'s troveBundle blocks — see
// fabric/'s comments for the contract. perLoader=true rewrites to
// me.roundaround:trove-forge-{module} at resolution time.
// Resolution fails today: Trove's Forge-axis JARs don't exist yet
// (workspace TASKS.md P5). Landing the deps now keeps M3's surface
// symmetric across all three loaders; the failure surfaces only when
// :forge:build resolves troveBundle (M5 / F5 territory).
dependencies {
    "troveBundle"("me.roundaround:trove-config-gui")
    "troveBundle"("me.roundaround:trove-network")
}

sourceSets.main.get().java.srcDir(layout.projectDirectory.dir("../common/src/main/java"))
sourceSets.main.get().resources.srcDir(layout.projectDirectory.dir("../common/src/main/resources"))

tasks.named<PrepareDevWorldTask>("prepareDevWorld") {
    optionsTxtSoundMusic.set(0.25)
}
