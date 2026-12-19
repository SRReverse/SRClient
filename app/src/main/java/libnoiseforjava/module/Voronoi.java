package libnoiseforjava.module;

import libnoiseforjava.NoiseGen;

/* JADX INFO: loaded from: classes2.dex */
public class Voronoi extends ModuleBase {
    static final double DEFAULT_VORONOI_DISPLACEMENT = 1.0d;
    static final double DEFAULT_VORONOI_FREQUENCY = 1.0d;
    static final int DEFAULT_VORONOI_SEED = 0;
    private static final double SQRT_3 = 1.7320508075688772d;
    double displacement;
    boolean enableDistance;
    double frequency;
    int seed;

    public Voronoi() {
        super(0);
        this.displacement = 1.0d;
        this.enableDistance = false;
        this.frequency = 1.0d;
        this.seed = 0;
    }

    @Override // libnoiseforjava.module.ModuleBase
    public double getValue(double x, double y, double z) {
        double value;
        double x2 = x * this.frequency;
        double y2 = y * this.frequency;
        double z2 = z * this.frequency;
        int xInt = x2 > 0.0d ? (int) x2 : ((int) x2) - 1;
        int yInt = y2 > 0.0d ? (int) y2 : ((int) y2) - 1;
        int zInt = z2 > 0.0d ? (int) z2 : ((int) z2) - 1;
        double minDist = 2.147483647E9d;
        double xCandidate = 0.0d;
        double yCandidate = 0.0d;
        double zCandidate = 0.0d;
        for (int zCur = zInt - 2; zCur <= zInt + 2; zCur++) {
            for (int yCur = yInt - 2; yCur <= yInt + 2; yCur++) {
                for (int xCur = xInt - 2; xCur <= xInt + 2; xCur++) {
                    double xPos = ((double) xCur) + NoiseGen.ValueNoise3D(xCur, yCur, zCur, this.seed);
                    double yPos = ((double) yCur) + NoiseGen.ValueNoise3D(xCur, yCur, zCur, this.seed + 1);
                    double zPos = ((double) zCur) + NoiseGen.ValueNoise3D(xCur, yCur, zCur, this.seed + 2);
                    double xDist = xPos - x2;
                    double yDist = yPos - y2;
                    double zDist = zPos - z2;
                    double dist = (xDist * xDist) + (yDist * yDist) + (zDist * zDist);
                    if (dist < minDist) {
                        minDist = dist;
                        xCandidate = xPos;
                        yCandidate = yPos;
                        zCandidate = zPos;
                    }
                }
            }
        }
        if (this.enableDistance) {
            double xDist2 = xCandidate - x2;
            double yDist2 = yCandidate - y2;
            double zDist2 = zCandidate - z2;
            value = (Math.sqrt(((xDist2 * xDist2) + (yDist2 * yDist2)) + (zDist2 * zDist2)) * SQRT_3) - 1.0d;
        } else {
            value = 0.0d;
        }
        return (this.displacement * NoiseGen.ValueNoise3D((int) Math.floor(xCandidate), (int) Math.floor(yCandidate), (int) Math.floor(zCandidate), this.seed)) + value;
    }

    public void enableDistance(boolean enable) {
        this.enableDistance = enable;
    }

    public double getDisplacement() {
        return this.displacement;
    }

    public double GetFrequency() {
        return this.frequency;
    }

    public int getSeed() {
        return this.seed;
    }

    public boolean IsDistanceEnabled() {
        return this.enableDistance;
    }

    public void setDisplacement(double displacement) {
        this.displacement = displacement;
    }

    public void setFrequency(double frequency) {
        this.frequency = frequency;
    }

    public void setSeed(int seed) {
        this.seed = seed;
    }
}
