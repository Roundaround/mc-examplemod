package com.example.examplemod.platform.services;

/**
 * Loader-axis polymorphism via stock Java SPI. Common code calls
 * {@code Services.load(IPlatformHelper.class).getPlatformName()} and the
 * JDK's ServiceLoader dispatches to the implementation registered in the
 * running loader subproject's
 * {@code META-INF/services/com.example.examplemod.platform.services.IPlatformHelper}
 * file. The Fabric variant returns {@code "Fabric"}, the NeoForge
 * variant returns {@code "NeoForge"}, the Forge variant returns
 * {@code "Forge"} — without any common-side conditional on the loader id.
 *
 * <p>This is the standard "interface in common, impl per loader, look up via
 * ServiceLoader" pattern that multi-loader templates use for any function that
 * must talk to a loader-specific API (Fabric API vs. NeoForge event bus vs.
 * Forge BusGroup, FabricLoader's mod-loaded check vs. FMLEnvironment, etc.).
 * It is a stock JDK feature, not an Allay feature — Allay does not need to do
 * anything special for it to work; the META-INF/services file just rides
 * along in the loader subproject's resources and the JDK picks it up at
 * runtime.
 */
public interface IPlatformHelper {
  /**
   * Human-readable name of the active loader: {@code "Fabric"},
   * {@code "NeoForge"}, or {@code "Forge"}. Used here as the smallest
   * possible visible-output dispatch — call it from any common-source
   * code and you'll get the loader-correct string with no per-call
   * loader gate.
   */
  String getPlatformName();
}
