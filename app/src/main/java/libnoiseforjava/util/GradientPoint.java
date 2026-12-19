package libnoiseforjava.util;

/* JADX INFO: loaded from: classes2.dex */
public class GradientPoint {
    ColorCafe color;
    double position;

    public GradientPoint() {
        this.position = 0.0d;
        this.color = new ColorCafe(0, 0, 0, 0);
    }

    public GradientPoint(double position, ColorCafe color) {
        this.position = position;
        this.color = color;
    }

    public double getPosition() {
        return this.position;
    }

    public ColorCafe getColor() {
        return this.color;
    }

    public void setPosition(double position) {
        this.position = position;
    }

    public void setColor(ColorCafe color) {
        this.color = color;
    }
}
