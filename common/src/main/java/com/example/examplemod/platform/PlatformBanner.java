package com.example.examplemod.platform;

import com.example.examplemod.platform.services.IPlatformHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Common-side entry point for the SPI demo. Each loader subproject's
 * MAIN-entrypoint calls {@link #logActivePlatform()}, and the resolved
 * platform name comes back loader-correct because the ServiceLoader picks
 * up whichever {@code IPlatformHelper} impl is on the active loader's
 * classpath via its
 * {@code META-INF/services/com.example.examplemod.platform.services.IPlatformHelper}
 * entry.
 *
 * <p>The point this demonstrates: common-source code calls a service
 * method without referencing any loader-specific symbol. Adding a new
 * loader is a new subproject + impl + META-INF/services file; the
 * common code does not change.
 */
public final class PlatformBanner {
  private static final Logger LOGGER = LoggerFactory.getLogger("examplemod");

  private PlatformBanner() {
  }

  public static void logActivePlatform() {
    LOGGER.info("[examplemod] platform = {}",
        Services.load(IPlatformHelper.class).getPlatformName());
  }
}
