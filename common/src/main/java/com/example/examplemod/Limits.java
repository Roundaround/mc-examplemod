package com.example.examplemod;

import com.example.examplemod.generated.Constants;

// Consumer of the generated Constants class (SPEC §5.7). Reads the
// build-script-declared MAX_ENTITIES via the constants {} DSL block in each
// loader's build.gradle.kts. Compilation depends on `generateConstants`
// having run; Allay wires that via `srcDir(taskProvider)` so the dep is
// implicit through the source-set graph.
public final class Limits {
    public static final int MAX_ENTITIES = Constants.MAX_ENTITIES;
    public static final String DEBUG_NAMESPACE = Constants.DEBUG_NAMESPACE;

    private Limits() {
    }
}
