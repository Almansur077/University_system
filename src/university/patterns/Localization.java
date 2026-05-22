package university.patterns;

import university.enums.Language;
import java.util.HashMap;
import java.util.Map;

/**
 * Localization — simple i18n helper.
 * Supports EN/RU/KZ. Used by User.localized() to translate UI strings.
 *
 * Demonstrates real language switching (not just storing a flag).
 */
public final class Localization {
    private Localization() {}

    private static final Map<String, Map<Language, String>> TABLE = new HashMap<>();

    static {
        put("greeting",   "Hello",            "Привет",                 "Сәлем");
        put("transcript", "TRANSCRIPT",       "ЗАЧЁТНАЯ КНИЖКА",        "ТРАНСКРИПТ");
        put("mark_report","Mark Report",      "Отчёт по оценкам",       "Бағалар есебі");
        put("faculty",    "Faculty",          "Факультет",              "Факультет");
        put("year",       "Year",             "Год",                    "Жыл");
        put("gpa",        "GPA",              "Средний балл",           "Орташа балл");
        put("welcome",    "Welcome to KBTU",  "Добро пожаловать в КБТУ","КБТУ-ге қош келдіңіз");
    }

    private static void put(String key, String en, String ru, String kz) {
        Map<Language, String> m = new HashMap<>();
        m.put(Language.EN, en);
        m.put(Language.RU, ru);
        m.put(Language.KZ, kz);
        TABLE.put(key, m);
    }

    /** Returns localized string. Falls back to EN if key missing for language. */
    public static String t(String key, Language lang) {
        Map<Language, String> entry = TABLE.get(key);
        if (entry == null) return key;
        return entry.getOrDefault(lang, entry.get(Language.EN));
    }
}
