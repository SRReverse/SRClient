package libnoiseforjava.util;

import libnoiseforjava.Misc;
import libnoiseforjava.exception.ExceptionInvalidParam;

/* JADX INFO: loaded from: classes2.dex */
public class GradientColor {
    static final /* synthetic */ boolean $assertionsDisabled;
    int gradientPointCount;
    ColorCafe workingColor;
    GradientPoint[] gradientPoints = new GradientPoint[1];

    static {
        $assertionsDisabled = !GradientColor.class.desiredAssertionStatus();
    }

    public GradientColor() {
        this.gradientPoints[0] = new GradientPoint(0.0d, new ColorCafe(0, 0, 0, 0));
    }

    public void addGradientPoint(double gradientPos, ColorCafe gradientColor) throws ExceptionInvalidParam {
        int insertionPos = findInsertionPos(gradientPos);
        insertAtPos(insertionPos, gradientPos, gradientColor);
    }

    public void clear() {
        this.gradientPoints = null;
        this.gradientPointCount = 0;
    }

    public int findInsertionPos(double gradientPos) throws ExceptionInvalidParam {
        int insertionPos = 0;
        while (insertionPos < this.gradientPointCount && !(gradientPos < this.gradientPoints[insertionPos].position)) {
            if (gradientPos != this.gradientPoints[insertionPos].position) {
                insertionPos++;
            } else {
                throw new ExceptionInvalidParam("Invalid Parameter in Gradient Color");
            }
        }
        return insertionPos;
    }

    public ColorCafe getColor(double gradientPos) {
        if (!$assertionsDisabled && this.gradientPointCount < 2) {
            throw new AssertionError();
        }
        int indexPos = 0;
        while (indexPos < this.gradientPointCount && !(gradientPos < this.gradientPoints[indexPos].position)) {
            indexPos++;
        }
        int index0 = Misc.ClampValue(indexPos - 1, 0, this.gradientPointCount - 1);
        int index1 = Misc.ClampValue(indexPos, 0, this.gradientPointCount - 1);
        if (index0 == index1) {
            this.workingColor = this.gradientPoints[index1].color;
            return this.workingColor;
        }
        double input0 = this.gradientPoints[index0].position;
        double input1 = this.gradientPoints[index1].position;
        double alpha = (gradientPos - input0) / (input1 - input0);
        ColorCafe color0 = this.gradientPoints[index0].color;
        ColorCafe color1 = this.gradientPoints[index1].color;
        this.workingColor = MiscUtilities.linearInterpColor(color0, color1, (float) alpha);
        return this.workingColor;
    }

    public void insertAtPos(int insertionPos, double gradientPos, ColorCafe gradientColor) {
        GradientPoint[] newGradientPoints = new GradientPoint[this.gradientPointCount + 1];
        for (int t = 0; t < this.gradientPointCount + 1; t++) {
            newGradientPoints[t] = new GradientPoint();
        }
        for (int i = 0; i < this.gradientPointCount; i++) {
            if (i < insertionPos) {
                newGradientPoints[i] = this.gradientPoints[i];
            } else {
                newGradientPoints[i + 1] = this.gradientPoints[i];
            }
        }
        this.gradientPoints = newGradientPoints;
        this.gradientPointCount++;
        this.gradientPoints[insertionPos].position = gradientPos;
        this.gradientPoints[insertionPos].color = gradientColor;
    }

    public GradientPoint[] getGradientPointArray() {
        return this.gradientPoints;
    }

    public int getGradientPointCount() {
        return this.gradientPointCount;
    }
}
