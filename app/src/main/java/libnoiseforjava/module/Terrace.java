package libnoiseforjava.module;

import libnoiseforjava.Interp;
import libnoiseforjava.Misc;
import libnoiseforjava.exception.ExceptionInvalidParam;

/* JADX INFO: loaded from: classes2.dex */
public class Terrace extends ModuleBase {
    static final /* synthetic */ boolean $assertionsDisabled;
    int controlPointCount;
    double[] controlPoints;
    boolean invertTerraces;

    static {
        $assertionsDisabled = !Terrace.class.desiredAssertionStatus();
    }

    public Terrace(ModuleBase sourceModule) throws ExceptionInvalidParam {
        super(1);
        setSourceModule(0, sourceModule);
        this.controlPointCount = 0;
        this.invertTerraces = false;
        this.controlPoints = new double[0];
    }

    public void addControlPoint(double value) throws ExceptionInvalidParam {
        int insertionPos = findInsertionPos(value);
        insertAtPos(insertionPos, value);
    }

    public void clearAllControlPoints() {
        this.controlPoints = null;
        this.controlPointCount = 0;
    }

    public int findInsertionPos(double value) throws ExceptionInvalidParam {
        int insertionPos = 0;
        while (insertionPos < this.controlPointCount && !(value < this.controlPoints[insertionPos])) {
            if (value != this.controlPoints[insertionPos]) {
                insertionPos++;
            } else {
                throw new ExceptionInvalidParam("Invalid Parameter in Terrace Noise Moduled");
            }
        }
        return insertionPos;
    }

    @Override // libnoiseforjava.module.ModuleBase
    public double getValue(double x, double y, double z) {
        if (!$assertionsDisabled && this.sourceModules[0] == null) {
            throw new AssertionError();
        }
        if (!$assertionsDisabled && this.controlPointCount < 2) {
            throw new AssertionError();
        }
        double sourceModuleValue = this.sourceModules[0].getValue(x, y, z);
        int indexPos = 0;
        while (indexPos < this.controlPointCount && !(sourceModuleValue < this.controlPoints[indexPos])) {
            indexPos++;
        }
        int index0 = Misc.ClampValue(indexPos - 1, 0, this.controlPointCount - 1);
        int index1 = Misc.ClampValue(indexPos, 0, this.controlPointCount - 1);
        if (index0 == index1) {
            return this.controlPoints[index1];
        }
        double value0 = this.controlPoints[index0];
        double value1 = this.controlPoints[index1];
        double alpha = (sourceModuleValue - value0) / (value1 - value0);
        if (this.invertTerraces) {
            alpha = 1.0d - alpha;
            value0 = value1;
            value1 = value0;
        }
        return Interp.linearInterp(value0, value1, alpha * alpha);
    }

    public void insertAtPos(int insertionPos, double value) {
        double[] newControlPoints = new double[this.controlPointCount + 1];
        for (int i = 0; i < this.controlPointCount; i++) {
            if (i < insertionPos) {
                newControlPoints[i] = this.controlPoints[i];
            } else {
                newControlPoints[i + 1] = this.controlPoints[i];
            }
        }
        this.controlPoints = newControlPoints;
        this.controlPointCount++;
        this.controlPoints[insertionPos] = value;
    }

    void makeControlPoints(int controlPointCount) throws ExceptionInvalidParam {
        if (controlPointCount < 2) {
            throw new ExceptionInvalidParam("Invalid Parameter in Terrace Noise Module");
        }
        clearAllControlPoints();
        double terraceStep = 2.0d / (((double) controlPointCount) - 1.0d);
        double curValue = -1.0d;
        for (int i = 0; i < controlPointCount; i++) {
            addControlPoint(curValue);
            curValue += terraceStep;
        }
    }

    public double[] getControlPointArray() {
        return this.controlPoints;
    }

    public int getControlPointCount() {
        return this.controlPointCount;
    }

    public void invertTerraces(boolean invert) {
        if (invert) {
            this.invertTerraces = invert;
        }
    }

    public boolean isTerracesInverted() {
        return this.invertTerraces;
    }
}
