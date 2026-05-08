// Forge loader subproject for examplemod. CONTINUATION.md C1 scaffold.
// Forge 26.1's userdev shape is unverified end-to-end (see Allay SPEC §5.16);
// runClient may need ad-hoc debugging when first wired in C4.

plugins {
    id("me.roundaround.allay")
}

sourceSets.main.get().java.srcDir(layout.projectDirectory.dir("../common/src/main/java"))
sourceSets.main.get().resources.srcDir(layout.projectDirectory.dir("../common/src/main/resources"))
