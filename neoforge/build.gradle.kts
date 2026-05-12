// NeoForge loader subproject for examplemod. C2 wiring mirrors fabric/'s DSL
// surface; runClient is unblocked by Allay's A2 fix (fml.startup.Client +
// userdev runs.{type} integration).

import me.roundaround.allay.devworld.PrepareDevWorldTask

plugins {
    id("me.roundaround.allay")
}

// Same shape as fabric/ — see that file's comments for the contract.
// perLoader=true rewrites me.roundaround:trove-{module} →
// me.roundaround:trove-neoforge-{module} at resolution time.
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

// Same shape as fabric/'s troveBundle block — see that file's comments
// for the contract. perLoader=true rewrites to
// me.roundaround:trove-neoforge-{module} at resolution time.
dependencies {
    "troveBundle"("me.roundaround:trove-config-gui")
    "troveBundle"("me.roundaround:trove-network")
}

sourceSets.main.get().java.srcDir(layout.projectDirectory.dir("../common/src/main/java"))
sourceSets.main.get().resources.srcDir(layout.projectDirectory.dir("../common/src/main/resources"))

tasks.named<PrepareDevWorldTask>("prepareDevWorld") {
    optionsTxtSoundMusic.set(0.25)
}
