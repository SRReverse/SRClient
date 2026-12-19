package libnoiseforjava.module;

import libnoiseforjava.exception.ExceptionInvalidParam;

/* JADX INFO: loaded from: classes2.dex */
public class TranslatePoint extends ModuleBase {
    static final /* synthetic */ boolean $assertionsDisabled;
    static final double DEFAULT_TRANSLATE_POINT_X = 0.0d;
    static final double DEFAULT_TRANSLATE_POINT_Y = 0.0d;
    static final double DEFAULT_TRANSLATE_POINT_Z = 0.0d;
    double xTranslation;
    double yTranslation;
    double zTranslation;

    static {
        $assertionsDisabled = !TranslatePoint.class.desiredAssertionStatus();
    }

    public TranslatePoint(ModuleBase sourceModule) throws ExceptionInvalidParam {
        super(1);
        setSourceModule(0, sourceModule);
        this.xTranslation = 0.0d;
        this.yTranslation = 0.0d;
        this.zTranslation = 0.0d;
    }

    @Override // libnoiseforjava.module.ModuleBase
    public double getValue(double x, double y, double z) {
        if ($assertionsDisabled || this.sourceModules[0] != null) {
            return this.sourceModules[0].getValue(this.xTranslation + x, this.yTranslation + y, this.zTranslation + z);
        }
        throw new AssertionError();
    }

    public double getXTranslation() {
        return this.xTranslation;
    }

    public double getYTranslation() {
        return this.yTranslation;
    }

    public double getZTranslation() {
        return this.zTranslation;
    }

    public void setTranslation(double translation) {
        this.xTranslation = translation;
        this.yTranslation = translation;
        this.zTranslation = translation;
    }

    public void setTranslation(double xTranslation, double yTranslation, double zTranslation) {
        this.xTranslation = xTranslation;
        this.yTranslation = yTranslation;
        this.zTranslation = zTranslation;
    }

    public void setXTranslation(double xTranslation) {
        this.xTranslation = xTranslation;
    }

    public void setYTranslation(double yTranslation) {
        this.yTranslation = yTranslation;
    }

    public void setZTranslation(double zTranslation) {
        this.zTranslation = zTranslation;
    }
}
