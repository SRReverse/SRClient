package libnoiseforjava.module;

import libnoiseforjava.exception.ExceptionInvalidParam;

/* JADX INFO: loaded from: classes2.dex */
public class ScalePoint extends ModuleBase {
    static final /* synthetic */ boolean $assertionsDisabled;
    static final double DEFAULT_SCALE_POINT_X = 1.0d;
    static final double DEFAULT_SCALE_POINT_Y = 1.0d;
    static final double DEFAULT_SCALE_POINT_Z = 1.0d;
    double xScale;
    double yScale;
    double zScale;

    static {
        $assertionsDisabled = !ScalePoint.class.desiredAssertionStatus();
    }

    public ScalePoint(ModuleBase sourceModule) throws ExceptionInvalidParam {
        super(1);
        setSourceModule(0, sourceModule);
        this.xScale = 1.0d;
        this.yScale = 1.0d;
        this.zScale = 1.0d;
    }

    @Override // libnoiseforjava.module.ModuleBase
    public double getValue(double x, double y, double z) {
        if ($assertionsDisabled || this.sourceModules[0] != null) {
            return this.sourceModules[0].getValue(this.xScale * x, this.yScale * y, this.zScale * z);
        }
        throw new AssertionError();
    }

    public double getXScale() {
        return this.xScale;
    }

    public double getYScale() {
        return this.yScale;
    }

    public double getZScale() {
        return this.zScale;
    }

    public void setScale(double scale) {
        this.xScale = scale;
        this.yScale = scale;
        this.zScale = scale;
    }

    public void setScale(double xScale, double yScale, double zScale) {
        this.xScale = xScale;
        this.yScale = yScale;
        this.zScale = zScale;
    }

    public void setXScale(double xScale) {
        this.xScale = xScale;
    }

    public void setYScale(double yScale) {
        this.yScale = yScale;
    }

    public void setZScale(double zScale) {
        this.zScale = zScale;
    }
}
