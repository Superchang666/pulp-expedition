package com.liink.expedition.i18n;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.I18NBundle;
import java.util.MissingResourceException;

/** Thin wrapper around libGDX {@link I18NBundle} with preference persistence. */
public final class Text {
  private static final String PREFS = "pulp_expedition";
  private static final String KEY_LANG = "language";

  private GameLanguages language;
  private I18NBundle bundle;

  public Text() {
    GameLanguages loaded = defaultLanguage();
    try {
      Preferences prefs = Gdx.app.getPreferences(PREFS);
      loaded = GameLanguages.fromCode(prefs.getString(KEY_LANG, loaded.code));
    } catch (Exception e) {
      Gdx.app.error("Text", "Could not read language preference, using default", e);
    }
    language = loaded;
    reload();
  }

  private static GameLanguages defaultLanguage() {
    String sys = LocaleHelper.systemLanguageTag();
    return GameLanguages.fromCode(sys);
  }

  public GameLanguages language() {
    return language;
  }

  public void setLanguage(GameLanguages language) {
    this.language = language;
    reload();
    Preferences prefs = Gdx.app.getPreferences(PREFS);
    prefs.putString(KEY_LANG, language.code);
    prefs.flush();
  }

  public void cycleLanguage() {
    setLanguage(language.next());
  }

  private void reload() {
    FileHandle base = Gdx.files.internal("i18n/messages");
    bundle = I18NBundle.createBundle(base, language.locale, "UTF-8");
  }

  public String get(String key) {
    try {
      return bundle.get(key);
    } catch (MissingResourceException e) {
      Gdx.app.error("Text", "Missing key: " + key);
      return key;
    }
  }

  public String format(String key, Object... args) {
    try {
      return bundle.format(key, args);
    } catch (MissingResourceException e) {
      Gdx.app.error("Text", "Missing key: " + key);
      return key;
    }
  }

  /** Avoids depending on Android Locale APIs at class-load time. */
  private static final class LocaleHelper {
    private LocaleHelper() {}

    static String systemLanguageTag() {
      try {
        return java.util.Locale.getDefault().toLanguageTag();
      } catch (Throwable t) {
        return "en";
      }
    }
  }
}
