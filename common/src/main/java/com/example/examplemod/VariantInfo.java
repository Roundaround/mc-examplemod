package com.example.examplemod;

import com.example.examplemod.generated.Constants;
import com.example.examplemod.generated.Variant;

// Consumer of the generated Variant enum (SPEC §5.10). VariantJarsTask
// rewrites Constants.ACTIVE_VARIANT at JAR-assembly time so each per-variant
// JAR carries the right value. The BASE pair and the user-declared variants
// (ALPHA, BETA) all appear as enum cases.
public final class VariantInfo {

    private VariantInfo() {
    }

    public static String describe() {
        Variant active = Constants.ACTIVE_VARIANT;
        return switch (active) {
            case BASE -> "stable";
            case ALPHA -> "alpha (early-access features enabled)";
            case BETA -> "beta (release-candidate features enabled)";
        };
    }
}
