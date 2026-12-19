package libnoiseforjava.util;

import libnoiseforjava.exception.ExceptionInvalidParam;

/* JADX INFO: loaded from: classes2.dex */
public class RendererNormalMap {
    double bumpHeight;
    ImageCafe destImageCafe;
    boolean isWrapEnabled;
    NoiseMap sourceNoiseMap;

    public RendererNormalMap() throws ExceptionInvalidParam {
        this.bumpHeight = 1.0d;
        this.isWrapEnabled = false;
        this.destImageCafe = new ImageCafe(0, 0);
        this.sourceNoiseMap = new NoiseMap(0, 0);
    }

    public RendererNormalMap(int height, int width) throws ExceptionInvalidParam {
        this.bumpHeight = 1.0d;
        this.isWrapEnabled = false;
        this.destImageCafe = new ImageCafe(height, width);
        this.sourceNoiseMap = new NoiseMap(height, width);
    }

    public ColorCafe calcNormalColor(double nc, double nr, double nu, double bumpHeight) {
        double nc2 = nc * bumpHeight;
        double nr2 = nr * bumpHeight;
        double nu2 = nu * bumpHeight;
        double ncr = nc2 - nr2;
        double ncu = nc2 - nu2;
        double d = Math.sqrt((ncu * ncu) + (ncr * ncr) + 1.0d);
        double vxc = (nc2 - nr2) / d;
        double vyc = (nc2 - nu2) / d;
        double vzc = 1.0d / d;
        int xc = ((int) Math.floor((1.0d + vxc) * 127.5d)) & 255;
        int yc = ((int) Math.floor((1.0d + vyc) * 127.5d)) & 255;
        int zc = ((int) Math.floor((1.0d + vzc) * 127.5d)) & 255;
        return new ColorCafe(xc, yc, zc, 255);
    }

    public void render() throws ExceptionInvalidParam {
        int xRightOffset;
        int yUpOffset;
        if (this.sourceNoiseMap == null || this.destImageCafe == null || this.sourceNoiseMap.getWidth() <= 0 || this.sourceNoiseMap.getHeight() <= 0) {
            throw new ExceptionInvalidParam("Invalid Parameter in RendererNormalMap");
        }
        int width = this.sourceNoiseMap.getWidth();
        int height = this.sourceNoiseMap.getHeight();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (this.isWrapEnabled) {
                    if (x == width - 1) {
                        xRightOffset = -(width - 1);
                    } else {
                        xRightOffset = 1;
                    }
                    if (y == height - 1) {
                        yUpOffset = -(height - 1);
                    } else {
                        yUpOffset = 1;
                    }
                } else {
                    if (x == width - 1) {
                        xRightOffset = 0;
                    } else {
                        xRightOffset = 1;
                    }
                    if (y == height - 1) {
                        yUpOffset = 0;
                    } else {
                        yUpOffset = 1;
                    }
                }
                double nc = this.sourceNoiseMap.getValue(x, y);
                double nr = this.sourceNoiseMap.getValue(x + xRightOffset, y);
                double nu = this.sourceNoiseMap.getValue(x, y + yUpOffset);
                this.destImageCafe.setValue(x, y, calcNormalColor(nc, nr, nu, this.bumpHeight));
            }
        }
    }

    public void enableWrap(boolean enable) {
        this.isWrapEnabled = enable;
    }

    public double getBumpHeight() {
        return this.bumpHeight;
    }

    public boolean isWrapEnabled() {
        return this.isWrapEnabled;
    }

    public void setBumpHeight(double bumpHeight) {
        this.bumpHeight = bumpHeight;
    }

    public void setDestImage(ImageCafe destImage) {
        this.destImageCafe = destImage;
    }

    public void setSourceNoiseMap(NoiseMap sourceNoiseMap) {
        this.sourceNoiseMap = sourceNoiseMap;
    }

    public ImageCafe getDestImageCafe() {
        return this.destImageCafe;
    }

    public NoiseMap getSourceNoiseMap() {
        return this.sourceNoiseMap;
    }

    public void setDestImageCafe(ImageCafe destImageCafe) {
        this.destImageCafe = destImageCafe;
    }
}
