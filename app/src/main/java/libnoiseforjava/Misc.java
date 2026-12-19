package libnoiseforjava;

/* JADX INFO: loaded from: classes2.dex */
public class Misc {
    public static int ClampValue(int value, int lowerBound, int upperBound) {
        if (value < lowerBound) {
            return lowerBound;
        }
        return value > upperBound ? upperBound : value;
    }
}
