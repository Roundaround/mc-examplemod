// Fabric loader subproject for examplemod. CONTINUATION.md C1 scaffold.
// C2 will populate this with the full Allay DSL surface; C3 wires Trove.

plugins {
    id("me.roundaround.allay")
}

sourceSets.main.get().java.srcDir(layout.projectDirectory.dir("../common/src/main/java"))
sourceSets.main.get().resources.srcDir(layout.projectDirectory.dir("../common/src/main/resources"))
