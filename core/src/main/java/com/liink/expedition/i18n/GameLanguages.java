package com.liink.expedition.i18n;

import java.util.Locale;

/** Supported UI languages. */
public enum GameLanguages {
  ENGLISH(Locale.ENGLISH, "en"),
  CHINESE_SIMPLIFIED(Locale.SIMPLIFIED_CHINESE, "zh_CN");

  public final Locale locale;
  public final String code;

  GameLanguages(Locale locale, String code) {
    this.locale = locale;
    this.code = code;
  }

  public static GameLanguages fromCode(String code) {
    if (code == null) {
      return ENGLISH;
    }
    for (GameLanguages lang : values()) {
      if (lang.code.equalsIgnoreCase(code) || lang.locale.toString().equalsIgnoreCase(code)) {
        return lang;
      }
    }
    if (code.toLowerCase(Locale.ROOT).startsWith("zh")) {
      return CHINESE_SIMPLIFIED;
    }
    return ENGLISH;
  }

  public GameLanguages next() {
    GameLanguages[] all = values();
    return all[(ordinal() + 1) % all.length];
  }
}
