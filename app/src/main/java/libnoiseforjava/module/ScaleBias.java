package libnoiseforjava.module;

import libnoiseforjava.exception.ExceptionInvalidParam;

/* JADX INFO: loaded from: classes2.dex */
public class ScaleBias extends ModuleBase {
    static final /* synthetic */ boolean $assertionsDisabled;
    static final double DEFAULT_BIAS = 0.0d;
    static final double DEFAULT_SCALE = 1.0d;
    double bias;
    double scale;

    static {
        $assertionsDisabled = !ScaleBias.class.desiredAssertionStatus();
    }

    public ScaleBias(ModuleBase sourceModule) throws ExceptionInvalidParam {
        super(1);
        setSourceModule(0, sourceModule);
        this.bias = DEFAULT_BIAS;
        this.scale = DEFAULT_SCALE;
    }

    @Override // libnoiseforjava.module.ModuleBase
    public double getValue(double x, double y, double z) {
        if ($assertionsDisabled || this.sourceModules[0] != null) {
            return (this.sourceModules[0].getValue(x, y, z) * this.scale) + this.bias;
        }
        throw new AssertionError();
    }

    public double getBias() {
        return this.bias;
    }

    public double getScale() {
        return this.scale;
    }

    public void setBias(double bias) {
        this.bias = bias;
    }

    public void setScale(double scale) {
        this.scale = scale;
    }
}
