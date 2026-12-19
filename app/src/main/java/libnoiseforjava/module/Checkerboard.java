package libnoiseforjava.module;

import libnoiseforjava.NoiseGen;

/* JADX INFO: loaded from: classes2.dex */
public class Checkerboard extends ModuleBase {
    public Checkerboard() {
        super(0);
    }

    @Override // libnoiseforjava.module.ModuleBase
    public double getValue(double x, double y, double z) {
        int ix = (int) Math.floor(NoiseGen.MakeInt32Range(x));
        int iy = (int) Math.floor(NoiseGen.MakeInt32Range(y));
        int iz = (int) Math.floor(NoiseGen.MakeInt32Range(z));
        if (((ix % 2 == 1) ^ (iy % 2 == 1)) ^ (iz % 2 == 1)) {
            return -1.0d;
        }
        return 1.0d;
    }
}
