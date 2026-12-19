package mobi.square.common.error;

/* JADX INFO: loaded from: classes2.dex */
public enum Error {
    INFO(1),
    WARNING(2),
    ERROR(3),
    CRITICAL(4),
    EXCEPTION(5);

    private final int value;

    Error(int value) {
        this.value = value;
    }

    public int getNum() {
        return this.value;
    }

    public static boolean isException(int value) {
        return value == EXCEPTION.getNum();
    }
}
