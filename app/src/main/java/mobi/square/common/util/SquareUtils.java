package mobi.square.common.util;

/* JADX INFO: loaded from: classes2.dex */
public final class SquareUtils {
    private SquareUtils() {
    }

    public static String humanReadableByteCount(long bytes, boolean si) {
        int unit = si ? 1000 : 1024;
        if (bytes < unit) {
            return bytes + " B";
        }
        int exp = (int) (Math.log(bytes) / Math.log(unit));
        String pre = (si ? "KMGTPE" : "KMGTPE").charAt(exp - 1) + (si ? "" : "i");
        return String.format("%.3f %sB", Double.valueOf(bytes / Math.pow(unit, exp)), pre);
    }

    public static boolean equalsWithNulls(Object a, Object b) {
        if (a == b) {
            return true;
        }
        if (a == null || b == null) {
            return false;
        }
        return a.equals(b);
    }

    public static String unquote(String s) {
        if (s != null) {
            if ((s.startsWith("\"") && s.endsWith("\"")) || (s.startsWith("'") && s.endsWith("'"))) {
                return s.substring(1, s.length() - 1);
            }
            return s;
        }
        return s;
    }

    public static boolean isEmptyOrNull(String str) {
        return str == null || str.isEmpty();
    }
}
