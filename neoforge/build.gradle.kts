// NeoForge loader subproject for examplemod. CONTINUATION.md C1 scaffold.
// runClient validated by Allay's A2 fix (fml.startup.Client + userdev runs).

plugins {
    id("me.roundaround.allay")
}

sourceSets.main.get().java.srcDir(layout.projectDirectory.dir("../common/src/main/java"))
sourceSets.main.get().resources.srcDir(layout.projectDirectory.dir("../common/src/main/resources"))
