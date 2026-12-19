package libnoiseforjava.module;

import libnoiseforjava.exception.ExceptionInvalidParam;

/* JADX INFO: loaded from: classes2.dex */
public class Clamp extends ModuleBase {
    static final /* synthetic */ boolean $assertionsDisabled;
    static final double DEFAULT_CLAMP_LOWER_BOUND = -1.0d;
    static final double DEFAULT_CLAMP_UPPER_BOUND = 1.0d;
    double lowerBound;
    double upperBound;

    static {
        $assertionsDisabled = !Clamp.class.desiredAssertionStatus();
    }

    public Clamp(ModuleBase sourceModule) throws ExceptionInvalidParam {
        super(1);
        setSourceModule(0, sourceModule);
        this.lowerBound = DEFAULT_CLAMP_LOWER_BOUND;
        this.upperBound = DEFAULT_CLAMP_UPPER_BOUND;
    }

    @Override // libnoiseforjava.module.ModuleBase
    public double getValue(double x, double y, double z) {
        if (!$assertionsDisabled && this.sourceModules[0] == null) {
            throw new AssertionError();
        }
        double value = this.sourceModules[0].getValue(x, y, z);
        if (value < this.lowerBound) {
            return this.lowerBound;
        }
        if (value > this.upperBound) {
            return this.upperBound;
        }
        return value;
    }

    public void setBounds(double lowerBound, double upperBound) {
        if (!$assertionsDisabled && !(lowerBound < upperBound)) {
            throw new AssertionError();
        }
        this.lowerBound = lowerBound;
        this.upperBound = upperBound;
    }
}
