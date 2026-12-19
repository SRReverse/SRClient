package libnoiseforjava.module;

import libnoiseforjava.exception.ExceptionInvalidParam;

/* JADX INFO: loaded from: classes2.dex */
public class Add extends ModuleBase {
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !Add.class.desiredAssertionStatus();
    }

    public Add(ModuleBase sourceModuleOne, ModuleBase sourceModuleTwo) throws ExceptionInvalidParam {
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
        return this.sourceModules[1].getValue(x, y, z) + this.sourceModules[0].getValue(x, y, z);
    }
}
