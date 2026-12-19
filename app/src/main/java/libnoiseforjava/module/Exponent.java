package libnoiseforjava.module;

import libnoiseforjava.exception.ExceptionInvalidParam;

/* JADX INFO: loaded from: classes2.dex */
public class Exponent extends ModuleBase {
    static final /* synthetic */ boolean $assertionsDisabled;
    static final double DEFAULT_EXPONENT = 1.0d;
    double exponent;

    static {
        $assertionsDisabled = !Exponent.class.desiredAssertionStatus();
    }

    public Exponent(ModuleBase sourceModule) throws ExceptionInvalidParam {
        super(1);
        setSourceModule(0, sourceModule);
        this.exponent = DEFAULT_EXPONENT;
    }

    @Override // libnoiseforjava.module.ModuleBase
    public double getValue(double x, double y, double z) {
        if (!$assertionsDisabled && this.sourceModules[0] == null) {
            throw new AssertionError();
        }
        double value = this.sourceModules[0].getValue(x, y, z);
        return (Math.pow(Math.abs((DEFAULT_EXPONENT + value) / 2.0d), this.exponent) * 2.0d) - DEFAULT_EXPONENT;
    }

    public double getExponent() {
        return this.exponent;
    }

    public void setExponent(double exponent) {
        this.exponent = exponent;
    }
}
