package mobi.square.common.locale;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/* JADX INFO: loaded from: classes2.dex */
public class GameLocale {
    private static Map<String, Locale> locales = new HashMap();

    static {
        locales.put("ru", new Locale("ru", "RU"));
        locales.put("en", new Locale("en", "US"));
        locales.put("ua", new Locale("ua", "UA"));
    }

    public static Locale get(String lang) {
        if (lang == null) {
            throw new IllegalArgumentException("Lang is null");
        }
        String key = lang.toLowerCase();
        if (locales.containsKey(key)) {
            return locales.get(key);
        }
        throw new IllegalArgumentException("Locale not found: " + lang);
    }
}
