package mobi.square.common.hash;

import java.io.IOException;
import java.io.InputStream;
import java.util.zip.Checksum;

/* JADX INFO: loaded from: classes2.dex */
public final class CRC32 {
    private CRC32() {
    }

    public static String hashCRC32String(String str) {
        if (str == null) {
            return null;
        }
        Checksum checksum = new java.util.zip.CRC32();
        byte[] bytes = str.getBytes();
        checksum.update(bytes, 0, bytes.length);
        return String.format("%08x", Long.valueOf(checksum.getValue()));
    }

    public static long hashCRC32(String str) {
        if (str == null) {
            return 0L;
        }
        Checksum checksum = new java.util.zip.CRC32();
        byte[] bytes = str.getBytes();
        checksum.update(bytes, 0, bytes.length);
        return checksum.getValue();
    }

    public static long hashCRC32(byte[] bytes) {
        Checksum checksum = new java.util.zip.CRC32();
        checksum.update(bytes, 0, bytes.length);
        return checksum.getValue();
    }

    public static long hashCRC32(InputStream stream) throws IOException {
        byte[] buffer = new byte[65536];
        Checksum checksum = new java.util.zip.CRC32();
        while (true) {
            int cnt = stream.read(buffer);
            if (cnt != -1) {
                checksum.update(buffer, 0, cnt);
            } else {
                return checksum.getValue();
            }
        }
    }
}
