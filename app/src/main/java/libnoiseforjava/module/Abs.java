package libnoiseforjava.module;

import libnoiseforjava.exception.ExceptionInvalidParam;

/* JADX INFO: loaded from: classes2.dex */
public class Abs extends ModuleBase {
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !Abs.class.desiredAssertionStatus();
    }

    Abs(ModuleBase sourceModule) throws ExceptionInvalidParam {
        super(1);
        setSourceModule(0, sourceModule);
    }

    @Override // libnoiseforjava.module.ModuleBase
    public double getValue(double x, double y, double z) {
        if ($assertionsDisabled || this.sourceModules[0] != null) {
            return Math.abs(this.sourceModules[0].getValue(x, y, z));
        }
        throw new AssertionError();
    }
}
