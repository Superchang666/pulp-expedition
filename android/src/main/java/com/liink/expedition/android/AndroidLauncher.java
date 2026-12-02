package com.liink.expedition.android;

import android.os.Bundle;
import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import com.liink.expedition.app.PulpExpeditionGame;

/** Android phone/tablet entry point. Landscape-first for tactics UI. */
public class AndroidLauncher extends AndroidApplication {
  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    AndroidApplicationConfiguration config = new AndroidApplicationConfiguration();
    config.useImmersiveMode = true;
    config.useAccelerometer = false;
    config.useCompass = false;
    initialize(new PulpExpeditionGame(), config);
  }
}
