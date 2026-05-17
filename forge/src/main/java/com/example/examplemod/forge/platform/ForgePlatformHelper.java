package com.example.examplemod.forge.platform;

import com.example.examplemod.platform.services.IPlatformHelper;

public final class ForgePlatformHelper implements IPlatformHelper {
  @Override
  public String getPlatformName() {
    return "Forge";
  }
}
