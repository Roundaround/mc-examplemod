// NeoForge loader subproject for examplemod. C2 wiring mirrors fabric/'s DSL
// surface; runClient is unblocked by Allay's A2 fix (fml.startup.Client +
// userdev runs.{type} integration).

import me.roundaround.allay.devworld.PrepareDevWorldTask

plugins {
    id("me.roundaround.allay")
}

allay {
    // Library bundling — same shape as fabric/. perLoader=true selects
    // trove-neoforge-{module} per-loader artifact IDs. Trove must be
    // published to Maven Local first.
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
        // NeoForge consumers generally don't need fabric-api; the loader
        // ships its own platform API.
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

sourceSets.main.get().java.srcDir(layout.projectDirectory.dir("../common/src/main/java"))
sourceSets.main.get().resources.srcDir(layout.projectDirectory.dir("../common/src/main/resources"))

tasks.named<PrepareDevWorldTask>("prepareDevWorld") {
    optionsTxtSoundMusic.set(0.25)
}
