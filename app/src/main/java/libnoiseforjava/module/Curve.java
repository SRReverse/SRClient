package libnoiseforjava.module;

import libnoiseforjava.Interp;
import libnoiseforjava.Misc;
import libnoiseforjava.exception.ExceptionInvalidParam;

/* JADX INFO: loaded from: classes2.dex */
public class Curve extends ModuleBase {
    static final /* synthetic */ boolean $assertionsDisabled;
    int controlPointCount;
    ControlPoint[] controlPoints;

    static {
        $assertionsDisabled = !Curve.class.desiredAssertionStatus();
    }

    public Curve(ModuleBase sourceModule) throws ExceptionInvalidParam {
        super(1);
        setSourceModule(0, sourceModule);
        this.controlPointCount = 0;
        this.controlPoints = new ControlPoint[1];
        this.controlPoints[0] = new ControlPoint(0.0d, 0.0d);
    }

    public void addControlPoint(double inputValue, double outputValue) throws ExceptionInvalidParam {
        int insertionPos = findInsertionPos(inputValue);
        insertAtPos(insertionPos, inputValue, outputValue);
    }

    public void clearAllControlPoints() {
        this.controlPoints = null;
        this.controlPointCount = 0;
    }

    public int findInsertionPos(double inputValue) throws ExceptionInvalidParam {
        int insertionPos = 0;
        while (insertionPos < this.controlPointCount && !(inputValue < this.controlPoints[insertionPos].inputValue)) {
            if (inputValue != this.controlPoints[insertionPos].inputValue) {
                insertionPos++;
            } else {
                throw new ExceptionInvalidParam("Invalid Parameter in Curve");
            }
        }
        return insertionPos;
    }

    @Override // libnoiseforjava.module.ModuleBase
    public double getValue(double x, double y, double z) {
        if (!$assertionsDisabled && this.sourceModules[0] == null) {
            throw new AssertionError();
        }
        if (!$assertionsDisabled && this.controlPointCount < 4) {
            throw new AssertionError();
        }
        double sourceModuleValue = this.sourceModules[0].getValue(x, y, z);
        int indexPos = 0;
        while (indexPos < this.controlPointCount && !(sourceModuleValue < this.controlPoints[indexPos].inputValue)) {
            indexPos++;
        }
        int index0 = Misc.ClampValue(indexPos - 2, 0, this.controlPointCount - 1);
        int index1 = Misc.ClampValue(indexPos - 1, 0, this.controlPointCount - 1);
        int index2 = Misc.ClampValue(indexPos, 0, this.controlPointCount - 1);
        int index3 = Misc.ClampValue(indexPos + 1, 0, this.controlPointCount - 1);
        if (index1 == index2) {
            return this.controlPoints[index1].outputValue;
        }
        double input0 = this.controlPoints[index1].inputValue;
        double input1 = this.controlPoints[index2].inputValue;
        double alpha = (sourceModuleValue - input0) / (input1 - input0);
        return Interp.cubicInterp(this.controlPoints[index0].outputValue, this.controlPoints[index1].outputValue, this.controlPoints[index2].outputValue, this.controlPoints[index3].outputValue, alpha);
    }

    public void insertAtPos(int insertionPos, double inputValue, double outputValue) {
        ControlPoint[] newControlPoints = new ControlPoint[this.controlPointCount + 1];
        for (int t = 0; t < this.controlPointCount + 1; t++) {
            newControlPoints[t] = new ControlPoint();
        }
        for (int i = 0; i < this.controlPointCount; i++) {
            if (i < insertionPos) {
                newControlPoints[i] = this.controlPoints[i];
            } else {
                newControlPoints[i + 1] = this.controlPoints[i];
            }
        }
        this.controlPoints = newControlPoints;
        this.controlPointCount++;
        this.controlPoints[insertionPos].inputValue = inputValue;
        this.controlPoints[insertionPos].outputValue = outputValue;
    }
}
