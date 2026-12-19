package mobi.sr.common.enums;

/* JADX INFO: loaded from: classes2.dex */
public enum Direction {
    FORWARD(1.0f),
    BACKWARD(-1.0f);

    public final float sign;

    Direction(float sign) {
        this.sign = sign;
    }
}
