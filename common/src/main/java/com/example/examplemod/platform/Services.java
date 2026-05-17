package com.example.examplemod.platform;

import java.util.ServiceLoader;

/**
 * Common-side ServiceLoader lookup helper. Each call is cheap (the JDK
 * caches the loaded services), but holding the loaded instance behind a
 * static field in the caller is also fine; this helper just hides the
 * {@code ServiceLoader.load(...).findFirst().orElseThrow(...)} boilerplate.
 *
 * <p>The error message is intentionally explicit about which file is
 * missing — a forgotten
 * {@code META-INF/services/<fqn>} in one loader subproject is the only way
 * this throws, and the message names the exact path to add.
 */
public final class Services {
  private Services() {
  }

  public static <T> T load(Class<T> service) {
    return ServiceLoader.load(service)
        .findFirst()
        .orElseThrow(() -> new IllegalStateException(
            "No service of type " + service.getName() + " registered. "
                + "Each loader subproject must ship a "
                + "META-INF/services/" + service.getName()
                + " file naming its implementation class."));
  }
}
