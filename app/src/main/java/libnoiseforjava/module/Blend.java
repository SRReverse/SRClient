package libnoiseforjava.module;

import libnoiseforjava.Interp;
import libnoiseforjava.exception.ExceptionInvalidParam;

/* JADX INFO: loaded from: classes2.dex */
public class Blend extends ModuleBase {
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !Blend.class.desiredAssertionStatus();
    }

    public Blend(ModuleBase sourceModuleOne, ModuleBase sourceModuleTwo, ModuleBase sourceModuleThree) throws ExceptionInvalidParam {
        super(3);
        setSourceModule(0, sourceModuleOne);
        setSourceModule(1, sourceModuleTwo);
        setSourceModule(2, sourceModuleThree);
    }

    @Override // libnoiseforjava.module.ModuleBase
    public double getValue(double x, double y, double z) {
        if (!$assertionsDisabled && this.sourceModules[0] == null) {
            throw new AssertionError();
        }
        if (!$assertionsDisabled && this.sourceModules[1] == null) {
            throw new AssertionError();
        }
        if (!$assertionsDisabled && this.sourceModules[2] == null) {
            throw new AssertionError();
        }
        double v0 = this.sourceModules[0].getValue(x, y, z);
        double v1 = this.sourceModules[1].getValue(x, y, z);
        double alpha = (this.sourceModules[2].getValue(x, y, z) + 1.0d) / 2.0d;
        return Interp.linearInterp(v0, v1, alpha);
    }
}
