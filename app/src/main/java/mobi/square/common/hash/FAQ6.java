package mobi.square.common.hash;

/* JADX INFO: loaded from: classes2.dex */
public final class FAQ6 {
    private FAQ6() {
    }

    public static int hashFAQ6(byte[] data) {
        int hash = 0;
        for (byte b : data) {
            int hash2 = hash + b;
            int hash3 = hash2 + (hash2 << 10);
            hash = hash3 ^ (hash3 >> 6);
        }
        int hash4 = hash + (hash << 3);
        int hash5 = hash4 ^ (hash4 >> 11);
        return hash5 + (hash5 << 15);
    }

    public static String hashFAQ6String(String string) {
        if (string == null) {
            return null;
        }
        return Integer.toHexString(hashFAQ6(string.getBytes()));
    }
}
