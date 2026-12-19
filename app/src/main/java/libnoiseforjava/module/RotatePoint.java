package libnoiseforjava.module;

import libnoiseforjava.exception.ExceptionInvalidParam;

/* JADX INFO: loaded from: classes2.dex */
public class RotatePoint extends ModuleBase {
    static final /* synthetic */ boolean $assertionsDisabled;
    static final double DEFAULT_ROTATE_X = 0.0d;
    static final double DEFAULT_ROTATE_Y = 0.0d;
    static final double DEFAULT_ROTATE_Z = 0.0d;
    double x1Matrix;
    double x2Matrix;
    double x3Matrix;
    double xAngle;
    double y1Matrix;
    double y2Matrix;
    double y3Matrix;
    double yAngle;
    double z1Matrix;
    double z2Matrix;
    double z3Matrix;
    double zAngle;

    static {
        $assertionsDisabled = !RotatePoint.class.desiredAssertionStatus();
    }

    public RotatePoint(ModuleBase sourceModule) throws ExceptionInvalidParam {
        super(1);
        setSourceModule(0, sourceModule);
        setAngles(0.0d, 0.0d, 0.0d);
    }

    @Override // libnoiseforjava.module.ModuleBase
    public double getValue(double x, double y, double z) {
        if (!$assertionsDisabled && this.sourceModules[0] == null) {
            throw new AssertionError();
        }
        double nx = (this.x1Matrix * x) + (this.y1Matrix * y) + (this.z1Matrix * z);
        double ny = (this.x2Matrix * x) + (this.y2Matrix * y) + (this.z2Matrix * z);
        double nz = (this.x3Matrix * x) + (this.y3Matrix * y) + (this.z3Matrix * z);
        return this.sourceModules[0].getValue(nx, ny, nz);
    }

    public void setAngles(double xAngle, double yAngle, double zAngle) {
        double xCos = Math.cos(Math.toRadians(xAngle));
        double yCos = Math.cos(Math.toRadians(yAngle));
        double zCos = Math.cos(Math.toRadians(zAngle));
        double xSin = Math.sin(Math.toRadians(xAngle));
        double ySin = Math.sin(Math.toRadians(yAngle));
        double zSin = Math.sin(Math.toRadians(zAngle));
        this.x1Matrix = (ySin * xSin * zSin) + (yCos * zCos);
        this.y1Matrix = xCos * zSin;
        this.z1Matrix = (ySin * zCos) - ((yCos * xSin) * zSin);
        this.x2Matrix = ((ySin * xSin) * zCos) - (yCos * zSin);
        this.y2Matrix = xCos * zCos;
        this.z2Matrix = (((-yCos) * xSin) * zCos) - (ySin * zSin);
        this.x3Matrix = (-ySin) * xCos;
        this.y3Matrix = xSin;
        this.z3Matrix = yCos * xCos;
        this.xAngle = xAngle;
        this.yAngle = yAngle;
        this.zAngle = zAngle;
    }

    public double getXAngle() {
        return this.xAngle;
    }

    public double getYAngle() {
        return this.yAngle;
    }

    public double getZAngle() {
        return this.zAngle;
    }

    public void setXAngle(double xAngle) {
        setAngles(xAngle, this.yAngle, this.zAngle);
    }

    public void SetYAngle(double yAngle) {
        setAngles(this.xAngle, yAngle, this.zAngle);
    }

    public void SetZAngle(double zAngle) {
        setAngles(this.xAngle, this.yAngle, zAngle);
    }
}
