package com.example.examplemod.fabric.platform;

import com.example.examplemod.platform.services.IPlatformHelper;

public final class FabricPlatformHelper implements IPlatformHelper {
  @Override
  public String getPlatformName() {
    return "Fabric";
  }
}
