package libnoiseforjava;

/* JADX INFO: loaded from: classes2.dex */
public class NoiseGen {
    private static /* synthetic */ int[] $SWITCH_TABLE$libnoiseforjava$NoiseGen$NoiseQuality = null;
    static final int SEED_NOISE_GEN = 1013;
    static final int SHIFT_NOISE_GEN = 8;
    static final int X_NOISE_GEN = 1619;
    static final int Y_NOISE_GEN = 31337;
    static final int Z_NOISE_GEN = 6971;

    public enum NoiseQuality {
        QUALITY_FAST,
        QUALITY_STD,
        QUALITY_BEST;

        /* JADX INFO: renamed from: values, reason: to resolve conflict with enum method */
        public static NoiseQuality[] valuesCustom() {
            NoiseQuality[] noiseQualityArrValuesCustom = values();
            int length = noiseQualityArrValuesCustom.length;
            NoiseQuality[] noiseQualityArr = new NoiseQuality[length];
            System.arraycopy(noiseQualityArrValuesCustom, 0, noiseQualityArr, 0, length);
            return noiseQualityArr;
        }
    }

    static /* synthetic */ int[] $SWITCH_TABLE$libnoiseforjava$NoiseGen$NoiseQuality() {
        int[] iArr = $SWITCH_TABLE$libnoiseforjava$NoiseGen$NoiseQuality;
        if (iArr == null) {
            iArr = new int[NoiseQuality.valuesCustom().length];
            try {
                iArr[NoiseQuality.QUALITY_BEST.ordinal()] = 3;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[NoiseQuality.QUALITY_FAST.ordinal()] = 1;
            } catch (NoSuchFieldError e2) {
            }
            try {
                iArr[NoiseQuality.QUALITY_STD.ordinal()] = 2;
            } catch (NoSuchFieldError e3) {
            }
            $SWITCH_TABLE$libnoiseforjava$NoiseGen$NoiseQuality = iArr;
        }
        return iArr;
    }

    public static double GradientCoherentNoise3D(double x, double y, double z, int seed, NoiseQuality noiseQuality) {
        int x0 = x > 0.0d ? (int) x : ((int) x) - 1;
        int x1 = x0 + 1;
        int y0 = y > 0.0d ? (int) y : ((int) y) - 1;
        int y1 = y0 + 1;
        int z0 = z > 0.0d ? (int) z : ((int) z) - 1;
        int z1 = z0 + 1;
        double xs = 0.0d;
        double ys = 0.0d;
        double zs = 0.0d;
        switch ($SWITCH_TABLE$libnoiseforjava$NoiseGen$NoiseQuality()[noiseQuality.ordinal()]) {
            case 1:
                xs = x - ((double) x0);
                ys = y - ((double) y0);
                zs = z - ((double) z0);
                break;
            case 2:
                xs = Interp.SCurve3(x - ((double) x0));
                ys = Interp.SCurve3(y - ((double) y0));
                zs = Interp.SCurve3(z - ((double) z0));
                break;
            case 3:
                xs = Interp.SCurve5(x - ((double) x0));
                ys = Interp.SCurve5(y - ((double) y0));
                zs = Interp.SCurve5(z - ((double) z0));
                break;
        }
        double n0 = GradientNoise3D(x, y, z, x0, y0, z0, seed);
        double n1 = GradientNoise3D(x, y, z, x1, y0, z0, seed);
        double ix0 = Interp.linearInterp(n0, n1, xs);
        double n2 = GradientNoise3D(x, y, z, x0, y1, z0, seed);
        double n3 = GradientNoise3D(x, y, z, x1, y1, z0, seed);
        double ix1 = Interp.linearInterp(n2, n3, xs);
        double iy0 = Interp.linearInterp(ix0, ix1, ys);
        double n4 = GradientNoise3D(x, y, z, x0, y0, z1, seed);
        double n5 = GradientNoise3D(x, y, z, x1, y0, z1, seed);
        double ix2 = Interp.linearInterp(n4, n5, xs);
        double n6 = GradientNoise3D(x, y, z, x0, y1, z1, seed);
        double n7 = GradientNoise3D(x, y, z, x1, y1, z1, seed);
        double ix3 = Interp.linearInterp(n6, n7, xs);
        double iy1 = Interp.linearInterp(ix2, ix3, ys);
        return Interp.linearInterp(iy0, iy1, zs);
    }

    public static double GradientNoise3D(double fx, double fy, double fz, int ix, int iy, int iz, int seed) {
        VectorTable vectorTable = new VectorTable();
        int vectorIndex = ((ix * X_NOISE_GEN) + (iy * Y_NOISE_GEN) + (iz * Z_NOISE_GEN) + (seed * 1013)) & (-1);
        int vectorIndex2 = (vectorIndex ^ (vectorIndex >> 8)) & 255;
        double xvGradient = vectorTable.getRandomVectors(vectorIndex2, 0);
        double yvGradient = vectorTable.getRandomVectors(vectorIndex2, 1);
        double zvGradient = vectorTable.getRandomVectors(vectorIndex2, 2);
        double xvPoint = fx - ((double) ix);
        double yvPoint = fy - ((double) iy);
        double zvPoint = fz - ((double) iz);
        return ((xvGradient * xvPoint) + (yvGradient * yvPoint) + (zvGradient * zvPoint)) * 2.12d;
    }

    public static int IntValueNoise3D(int x, int y, int z, int seed) {
        int n = ((x * X_NOISE_GEN) + (y * Y_NOISE_GEN) + (z * Z_NOISE_GEN) + (seed * 1013)) & Integer.MAX_VALUE;
        int n2 = n ^ (n >> 13);
        return ((((n2 * n2 * 60493) + 19990303) * n2) + 1376312589) & Integer.MAX_VALUE;
    }

    public static double ValueCoherentNoise3D(double x, double y, double z, int seed, NoiseQuality noiseQuality) {
        int x0 = x > 0.0d ? (int) x : ((int) x) - 1;
        int x1 = x0 + 1;
        int y0 = y > 0.0d ? (int) y : ((int) y) - 1;
        int y1 = y0 + 1;
        int z0 = z > 0.0d ? (int) z : ((int) z) - 1;
        int z1 = z0 + 1;
        double xs = 0.0d;
        double ys = 0.0d;
        double zs = 0.0d;
        switch ($SWITCH_TABLE$libnoiseforjava$NoiseGen$NoiseQuality()[noiseQuality.ordinal()]) {
            case 1:
                xs = x - ((double) x0);
                ys = y - ((double) y0);
                zs = z - ((double) z0);
                break;
            case 2:
                xs = Interp.SCurve3(x - ((double) x0));
                ys = Interp.SCurve3(y - ((double) y0));
                zs = Interp.SCurve3(z - ((double) z0));
                break;
            case 3:
                xs = Interp.SCurve5(x - ((double) x0));
                ys = Interp.SCurve5(y - ((double) y0));
                zs = Interp.SCurve5(z - ((double) z0));
                break;
        }
        double n0 = ValueNoise3D(x0, y0, z0, seed);
        double n1 = ValueNoise3D(x1, y0, z0, seed);
        double ix0 = Interp.linearInterp(n0, n1, xs);
        double n2 = ValueNoise3D(x0, y1, z0, seed);
        double n3 = ValueNoise3D(x1, y1, z0, seed);
        double ix1 = Interp.linearInterp(n2, n3, xs);
        double iy0 = Interp.linearInterp(ix0, ix1, ys);
        double n4 = ValueNoise3D(x0, y0, z1, seed);
        double n5 = ValueNoise3D(x1, y0, z1, seed);
        double ix2 = Interp.linearInterp(n4, n5, xs);
        double n6 = ValueNoise3D(x0, y1, z1, seed);
        double n7 = ValueNoise3D(x1, y1, z1, seed);
        double ix3 = Interp.linearInterp(n6, n7, xs);
        double iy1 = Interp.linearInterp(ix2, ix3, ys);
        return Interp.linearInterp(iy0, iy1, zs);
    }

    public static double ValueNoise3D(int x, int y, int z, int seed) {
        return 1.0d - (((double) IntValueNoise3D(x, y, z, seed)) / 1.073741824E9d);
    }

    public static double MakeInt32Range(double n) {
        if (n >= 1.073741824E9d) {
            return ((n % 1.073741824E9d) * 2.0d) - 1.073741824E9d;
        }
        if (n <= -1.073741824E9d) {
            return ((n % 1.073741824E9d) * 2.0d) + 1.073741824E9d;
        }
        return n;
    }
}
