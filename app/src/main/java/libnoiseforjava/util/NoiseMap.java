package libnoiseforjava.util;

import java.lang.reflect.Array;
import libnoiseforjava.exception.ExceptionInvalidParam;

/* JADX INFO: loaded from: classes2.dex */
public class NoiseMap {
    double borderValue;
    int height;
    double[][] noiseMap;
    int width;

    public NoiseMap(int width, int height) throws ExceptionInvalidParam {
        setSize(width, height);
        this.noiseMap = (double[][]) Array.newInstance((Class<?>) Double.TYPE, width, height);
        this.borderValue = 0.0d;
    }

    public double getValue(int x, int y) {
        return (x < 0 || x >= this.width || y < 0 || y >= this.height) ? this.borderValue : this.noiseMap[x][y];
    }

    public void setSize(int width, int height) throws ExceptionInvalidParam {
        if (width < 1 || height < 1) {
            throw new ExceptionInvalidParam("Invalid parameter in NoiseMap");
        }
        this.width = width;
        this.height = height;
    }

    public void setValue(int x, int y, double value) {
        if (x >= 0 && x < this.width && y >= 0 && y < this.height) {
            this.noiseMap[x][y] = value;
        }
    }

    public double getBorderValue() {
        return this.borderValue;
    }

    public int getHeight() {
        return this.height;
    }

    public int getWidth() {
        return this.width;
    }

    public void setBorderValue(double borderValue) {
        this.borderValue = borderValue;
    }
}
