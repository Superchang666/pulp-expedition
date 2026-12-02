package com.liink.expedition.lwjgl3;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.liink.expedition.app.PulpExpeditionGame;

/** Desktop / Steam target entry point (LWJGL3). */
public final class Lwjgl3Launcher {
  private Lwjgl3Launcher() {}

  public static void main(String[] args) {
    if (StartupHelper.startNewJvmIfRequired()) {
      return;
    }
    createApplication();
  }

  private static void createApplication() {
    new Lwjgl3Application(new PulpExpeditionGame(), getDefaultConfiguration());
  }

  private static Lwjgl3ApplicationConfiguration getDefaultConfiguration() {
    Lwjgl3ApplicationConfiguration conf = new Lwjgl3ApplicationConfiguration();
    conf.setTitle("Pulp Expedition");
    conf.useVsync(true);
    conf.setForegroundFPS(Lwjgl3ApplicationConfiguration.getDisplayMode().refreshRate + 1);
    conf.setWindowedMode(1280, 720);
    conf.setWindowSizeLimits(800, 480, -1, -1);
    return conf;
  }
}
