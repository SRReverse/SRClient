package libnoiseforjava.util;

import java.lang.reflect.Array;
import libnoiseforjava.exception.ExceptionInvalidParam;

/* JADX INFO: loaded from: classes2.dex */
public class ImageCafe {
    ColorCafe borderValue;
    int height;
    ColorCafe[][] imageCafeColors;
    int width;

    public ImageCafe(int width, int height) throws ExceptionInvalidParam {
        setSize(width, height);
        this.borderValue = new ColorCafe(0, 0, 0, 0);
        this.imageCafeColors = (ColorCafe[][]) Array.newInstance((Class<?>) ColorCafe.class, width, height);
    }

    public ColorCafe getValue(int x, int y) {
        return (x < 0 || x >= this.width || y < 0 || y >= this.height) ? this.borderValue : this.imageCafeColors[x][y];
    }

    public void setSize(int width, int height) throws ExceptionInvalidParam {
        if (width < 0 || height < 0) {
            throw new ExceptionInvalidParam("Invalid Parameter in ImageCafe");
        }
        this.width = width;
        this.height = height;
    }

    public void setValue(int x, int y, ColorCafe value) {
        if (x >= 0 && x < this.width && y >= 0 && y < this.height) {
            this.imageCafeColors[x][y] = value;
        }
    }

    public ColorCafe getBorderValue() {
        return this.borderValue;
    }

    public int getHeight() {
        return this.height;
    }

    public int getWidth() {
        return this.width;
    }

    public void setBorderValue(ColorCafe borderValue) {
        this.borderValue = borderValue;
    }
}
