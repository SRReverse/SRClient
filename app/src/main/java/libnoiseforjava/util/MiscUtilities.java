package libnoiseforjava.util;

/* JADX INFO: loaded from: classes2.dex */
public class MiscUtilities {
    public static short blendChannel(int red, int red2, float alpha) {
        double c0 = ((double) red) / 255.0d;
        double c1 = ((double) red2) / 255.0d;
        return (short) (((((double) alpha) * c1) + (((double) (1.0f - alpha)) * c0)) * 255.0d);
    }

    public static ColorCafe linearInterpColor(ColorCafe color0, ColorCafe color1, float alpha) {
        ColorCafe color = new ColorCafe(blendChannel(color0.red, color1.red, alpha), blendChannel(color0.green, color1.green, alpha), blendChannel(color0.blue, color1.blue, alpha), blendChannel(color0.alpha, color1.alpha, alpha));
        return color;
    }
}
