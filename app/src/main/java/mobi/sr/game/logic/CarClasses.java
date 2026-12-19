package mobi.sr.game.logic;

import java.util.HashMap;

/* JADX INFO: loaded from: classes3.dex */
public final class CarClasses {
    public static final HashMap<String, String> CLASSES_LARGE;
    public static final HashMap<String, String> CLASSES = new HashMap<>();

    private CarClasses() {
    }

    static {
        CLASSES.put("a", "car_class_a");
        CLASSES.put("b", "car_class_b");
        CLASSES.put("c", "car_class_c");
        CLASSES.put("d", "car_class_d");
        CLASSES.put("e", "car_class_e");
        CLASSES.put("f", "car_class_f");
        CLASSES.put("g", "car_class_g");
        CLASSES.put("h", "car_class_h");
        CLASSES.put("i", "car_class_i");
        CLASSES.put("j", "car_class_j");
        CLASSES.put("k", "car_class_k");
        CLASSES.put("l", "car_class_l");
        CLASSES_LARGE = new HashMap<>();
        CLASSES_LARGE.put("a", "car_class_a_large");
        CLASSES_LARGE.put("b", "car_class_b_large");
        CLASSES_LARGE.put("c", "car_class_c_large");
        CLASSES_LARGE.put("d", "car_class_d_large");
        CLASSES_LARGE.put("e", "car_class_e_large");
        CLASSES_LARGE.put("f", "car_class_f_large");
        CLASSES_LARGE.put("g", "car_class_g_large");
        CLASSES_LARGE.put("h", "car_class_h_large");
        CLASSES_LARGE.put("i", "car_class_i_large");
        CLASSES_LARGE.put("j", "car_class_j_large");
        CLASSES_LARGE.put("k", "car_class_k_large");
        CLASSES_LARGE.put("l", "car_class_l_large");
    }

    private static String key(String clazz) {
        if (clazz == null) {
            return null;
        }
        return clazz.trim().toLowerCase();
    }

    public static String getClassIcon(String clazz) {
        return CLASSES.get(key(clazz));
    }

    public static String getClassLargeIcon(String clazz) {
        return CLASSES_LARGE.get(key(clazz));
    }
}
