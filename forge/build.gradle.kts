// Forge loader subproject for examplemod. The least-validated of the three
// loaders; runClient may need ad-hoc debugging in C4. The DSL surface is
// identical to neoforge/'s otherwise.

import me.roundaround.allay.devworld.PrepareDevWorldTask

plugins {
    id("me.roundaround.allay")
}

allay {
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

sourceSets.main.get().java.srcDir(layout.projectDirectory.dir("../common/src/main/java"))
sourceSets.main.get().resources.srcDir(layout.projectDirectory.dir("../common/src/main/resources"))

tasks.named<PrepareDevWorldTask>("prepareDevWorld") {
    optionsTxtSoundMusic.set(0.25)
}
