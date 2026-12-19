package libnoiseforjava.module;

/* JADX INFO: loaded from: classes2.dex */
public class Const extends ModuleBase {
    static final double DEFAULT_CONST_VALUE = 0.0d;
    double constValue;

    public Const() {
        super(0);
        this.constValue = 0.0d;
    }

    @Override // libnoiseforjava.module.ModuleBase
    public double getValue(double x, double y, double z) {
        return this.constValue;
    }

    public void setConstValue(double constValue) {
        this.constValue = constValue;
    }
}
