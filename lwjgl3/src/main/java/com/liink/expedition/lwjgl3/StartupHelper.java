package com.liink.expedition.lwjgl3;

/**
 * Placeholder for gdx-liftoff style JVM restart helpers (mainly macOS).
 * Linux/Windows Steam builds do not need a restart.
 */
public final class StartupHelper {
  private StartupHelper() {}

  public static boolean startNewJvmIfRequired() {
    return false;
  }
}
