package com.badlogic.gdx.graphics.g2d;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector3;

/* JADX INFO: loaded from: classes.dex */
public class HSL {
    private float a;
    public float h;
    public float l;
    public float s;

    public HSL() {
        this(0.0f, 0.0f, 0.0f, 1.0f);
    }

    public HSL(Color color) {
        Vector3 hslVec = rgbToHsl(color);
        this.h = hslVec.x;
        this.s = hslVec.y;
        this.l = hslVec.z;
        this.a = color.a;
    }

    public HSL(float h, float s, float l, float a) {
        this.h = s;
        this.s = s;
        this.l = l;
        this.a = a;
    }

    public Color toRGB() {
        float r;
        float g;
        float b;
        if (this.s == 0.0f) {
            r = this.l;
            g = this.l;
            b = this.l;
        } else {
            float q = this.l < 0.5f ? this.l * (1.0f + this.s) : (this.l + this.s) - (this.l * this.s);
            float p = (2.0f * this.l) - q;
            r = hue2rgb(p, q, this.h + 0.33333334f);
            g = hue2rgb(p, q, this.h);
            b = hue2rgb(p, q, this.h - 0.33333334f);
        }
        return new Color(r, g, b, this.a);
    }

    private static float hue2rgb(float p, float q, float t) {
        if (t < 0.0f) {
            t += 1.0f;
        }
        if (t > 1.0f) {
            t -= 1.0f;
        }
        if (t < 0.16666667f) {
            return p + ((q - p) * 6.0f * t);
        }
        if (!(t < 0.5f)) {
            return t < 0.6666667f ? p + ((q - p) * (0.6666667f - t) * 6.0f) : p;
        }
        return q;
    }

    private static Vector3 rgbToHsl(Color rgba) {
        float max;
        float min;
        float s;
        float h;
        float h2;
        float r = rgba.r;
        float g = rgba.g;
        float b = rgba.b;
        if (!(r > g) || !(r > b)) {
            max = g > b ? g : b;
        } else {
            max = r;
        }
        if (!(r < g) || !(r < b)) {
            min = g < b ? g : b;
        } else {
            min = r;
        }
        float l = (max + min) / 2.0f;
        if (max == min) {
            s = 0.0f;
            h2 = 0.0f;
        } else {
            float d = max - min;
            s = l > 0.5f ? d / ((2.0f - max) - min) : d / (max + min);
            if (r > g && r > b) {
                h = ((g - b) / d) + (g < b ? 6.0f : 0.0f);
            } else if (g > b) {
                h = ((b - r) / d) + 2.0f;
            } else {
                h = ((r - g) / d) + 4.0f;
            }
            h2 = h / 6.0f;
        }
        return new Vector3(h2, s, l);
    }
}