package libnoiseforjava.module;

/* JADX INFO: loaded from: classes2.dex */
public class Cylinders extends ModuleBase {
    static final double DEFAULT_CYLINDERS_FREQUENCY = 1.0d;
    double frequency;

    public Cylinders() {
        super(0);
        this.frequency = DEFAULT_CYLINDERS_FREQUENCY;
    }

    @Override // libnoiseforjava.module.ModuleBase
    public double getValue(double x, double y, double z) {
        double x2 = x * this.frequency;
        double z2 = z * this.frequency;
        double distFromCenter = Math.sqrt((x2 * x2) + (z2 * z2));
        double distFromSmallerSphere = distFromCenter - Math.floor(distFromCenter);
        double distFromLargerSphere = DEFAULT_CYLINDERS_FREQUENCY - distFromSmallerSphere;
        double nearestDist = Math.min(distFromSmallerSphere, distFromLargerSphere);
        return DEFAULT_CYLINDERS_FREQUENCY - (4.0d * nearestDist);
    }

    public double getFrequency() {
        return this.frequency;
    }

    public void setFrequency(double frequency) {
        this.frequency = frequency;
    }
}
