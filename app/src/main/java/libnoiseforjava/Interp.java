package libnoiseforjava;

/* JADX INFO: loaded from: classes2.dex */
public class Interp {
    public static double cubicInterp(double n0, double n1, double n2, double n3, double a) {
        double p = (n3 - n2) - (n0 - n1);
        double q = (n0 - n1) - p;
        double r = n2 - n0;
        return (p * a * a * a) + (q * a * a) + (r * a) + n1;
    }

    public static double linearInterp(double n0, double n1, double a) {
        return ((1.0d - a) * n0) + (a * n1);
    }

    public static double SCurve3(double a) {
        return a * a * (3.0d - (2.0d * a));
    }

    static double SCurve5(double a) {
        double a3 = a * a * a;
        double a4 = a3 * a;
        double a5 = a4 * a;
        return ((6.0d * a5) - (15.0d * a4)) + (10.0d * a3);
    }
}
