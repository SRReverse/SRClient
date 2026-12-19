package libnoiseforjava.module;

import libnoiseforjava.exception.ExceptionInvalidParam;

/* JADX INFO: loaded from: classes2.dex */
public class Max extends ModuleBase {
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !Max.class.desiredAssertionStatus();
    }

    public Max(ModuleBase sourceModuleOne, ModuleBase sourceModuleTwo) throws ExceptionInvalidParam {
        super(2);
        setSourceModule(0, sourceModuleOne);
        setSourceModule(1, sourceModuleTwo);
    }

    @Override // libnoiseforjava.module.ModuleBase
    public double getValue(double x, double y, double z) {
        if (!$assertionsDisabled && this.sourceModules[0] == null) {
            throw new AssertionError();
        }
        if (!$assertionsDisabled && this.sourceModules[1] == null) {
            throw new AssertionError();
        }
        double v0 = this.sourceModules[0].getValue(x, y, z);
        double v1 = this.sourceModules[1].getValue(x, y, z);
        return Math.max(v0, v1);
    }
}
