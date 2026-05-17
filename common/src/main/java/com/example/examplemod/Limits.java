package com.example.examplemod;

import com.example.examplemod.generated.Constants;

// Consumer of the generated Constants class (SPEC §5.7). Reads the
// build-script-declared MAX_ENTITIES from the umbrella's `constants { … }`
// block at ../build.gradle.kts; under AL-035, the umbrella generates a
// single `Constants` class into `{umbrellaBuildDir}/generated/sources/
// java/constants-common/`, and each loader subproject's main source set
// adds that dir as a srcDir so this reference resolves at compile time.
public final class Limits {
    public static final int MAX_ENTITIES = Constants.MAX_ENTITIES;
    public static final String DEBUG_NAMESPACE = Constants.DEBUG_NAMESPACE;

    private Limits() {
    }
}
