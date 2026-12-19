package libnoiseforjava.module;

import libnoiseforjava.exception.ExceptionInvalidParam;

/* JADX INFO: loaded from: classes2.dex */
public class Invert extends ModuleBase {
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !Invert.class.desiredAssertionStatus();
    }

    public Invert(ModuleBase sourceModule) throws ExceptionInvalidParam {
        super(1);
        setSourceModule(0, sourceModule);
    }

    @Override // libnoiseforjava.module.ModuleBase
    public double getValue(double x, double y, double z) {
        if ($assertionsDisabled || this.sourceModules[0] != null) {
            return -this.sourceModules[0].getValue(x, y, z);
        }
        throw new AssertionError();
    }
}
