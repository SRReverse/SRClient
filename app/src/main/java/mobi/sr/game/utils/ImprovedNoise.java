package mobi.sr.game.utils;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.net.HttpStatus;
import com.esotericsoftware.reflectasm.shaded.org.objectweb.asm.Opcodes;
import libnoiseforjava.NoiseGen;

/* JADX INFO: loaded from: classes3.dex */
public final class ImprovedNoise {
    private double persistence;
    private static final int[] p = new int[512];
    private static final int[] permutation = {151, 160, 137, 91, 90, 15, 131, 13, 201, 95, 96, 53, Opcodes.MONITORENTER, 233, 7, 225, Opcodes.F2L, 36, 103, 30, 69, Opcodes.D2I, 8, 99, 37, 240, 21, 10, 23, 190, 6, 148, Input.Keys.F4, Opcodes.ISHL, 234, 75, 0, 26, Opcodes.MULTIANEWARRAY, 62, 94, Input.Keys.F9, 219, 203, Opcodes.LNEG, 35, 11, 32, 57, Opcodes.RETURN, 33, 88, 237, 149, 56, 87, Opcodes.FRETURN, 20, Opcodes.LUSHR, Opcodes.L2I, Opcodes.LOOKUPSWITCH, 168, 68, Opcodes.DRETURN, 74, Opcodes.IF_ACMPEQ, 71, Opcodes.I2F, Opcodes.F2I, 48, 27, Opcodes.IF_ACMPNE, 77, 146, Opcodes.IFLE, 231, 83, 111, 229, Opcodes.ISHR, 60, 211, 133, 230, 220, 105, 92, 41, 55, 46, Input.Keys.F2, 40, Input.Keys.F1, 102, Opcodes.D2L, 54, 65, 25, 63, Opcodes.IF_ICMPLT, 1, 216, 80, 73, 209, 76, 132, Opcodes.NEW, 208, 89, 18, Opcodes.RET, 200, 196, Opcodes.I2D, 130, Opcodes.INEG, Opcodes.NEWARRAY, Opcodes.IF_ICMPEQ, 86, Opcodes.IF_ICMPLE, 100, 109, Opcodes.IFNULL, Opcodes.LRETURN, Opcodes.INVOKEDYNAMIC, 3, 64, 52, 217, 226, Input.Keys.F7, 124, Opcodes.LSHR, 5, HttpStatus.SC_ACCEPTED, 38, 147, Opcodes.FNEG, 126, 255, 82, 85, 212, HttpStatus.SC_MULTI_STATUS, HttpStatus.SC_PARTIAL_CONTENT, 59, 227, 47, 16, 58, 17, Opcodes.INVOKEVIRTUAL, Opcodes.ANEWARRAY, 28, 42, 223, Opcodes.INVOKESPECIAL, Opcodes.TABLESWITCH, 213, Opcodes.DNEG, Input.Keys.F5, 152, 2, 44, Opcodes.IFNE, Opcodes.IF_ICMPGT, 70, 221, 153, 101, Opcodes.IFLT, Opcodes.GOTO, 43, Opcodes.IRETURN, 9, 129, 22, 39, Input.Keys.F10, 19, 98, 108, 110, 79, 113, 224, 232, Opcodes.GETSTATIC, Opcodes.INVOKEINTERFACE, 112, 104, 218, Input.Keys.F3, 97, 228, Input.Keys.F8, 34, 242, Opcodes.INSTANCEOF, 238, 210, 144, 12, Opcodes.ATHROW, Opcodes.PUTSTATIC, Opcodes.IF_ICMPGE, 241, 81, 51, 145, 235, Input.Keys.F6, 14, 239, 107, 49, Opcodes.CHECKCAST, 214, 31, Opcodes.PUTFIELD, Opcodes.IFNONNULL, 106, Opcodes.IFGT, Opcodes.INVOKESTATIC, 84, 204, Opcodes.ARETURN, Opcodes.DREM, Opcodes.LSHL, 50, 45, 127, 4, 150, Input.Keys.F11, Opcodes.L2D, 236, HttpStatus.SC_RESET_CONTENT, 93, 222, 114, 67, 29, 24, 72, Input.Keys.COLON, Opcodes.F2D, 128, Opcodes.MONITOREXIT, 78, 66, 215, 61, Opcodes.IFGE, 180};
    private int seed = 0;
    private double frequency = 1.0d;
    private double lacunarity = 1.0d;
    private int octaveCount = 1;

    static {
        for (int i = 0; i < 256; i++) {
            int[] iArr = p;
            int i2 = permutation[i];
            iArr[i] = i2;
            p[i + 256] = i2;
        }
    }

    private static double noise(double x, double y, double z) {
        int X = ((int) Math.floor(x)) & 255;
        int Y = ((int) Math.floor(y)) & 255;
        int Z = ((int) Math.floor(z)) & 255;
        double x2 = x - Math.floor(x);
        double y2 = y - Math.floor(y);
        double z2 = z - Math.floor(z);
        double u = fade(x2);
        double v = fade(y2);
        double w = fade(z2);
        int A = p[X] + Y;
        int AA = p[A] + Z;
        int AB = p[A + 1] + Z;
        int B = p[X + 1] + Y;
        int BA = p[B] + Z;
        int BB = p[B + 1] + Z;
        return lerp(w, lerp(v, lerp(u, grad(p[AA], x2, y2, z2), grad(p[BA], x2 - 1.0d, y2, z2)), lerp(u, grad(p[AB], x2, y2 - 1.0d, z2), grad(p[BB], x2 - 1.0d, y2 - 1.0d, z2))), lerp(v, lerp(u, grad(p[AA + 1], x2, y2, z2 - 1.0d), grad(p[BA + 1], x2 - 1.0d, y2, z2 - 1.0d)), lerp(u, grad(p[AB + 1], x2, y2 - 1.0d, z2 - 1.0d), grad(p[BB + 1], x2 - 1.0d, y2 - 1.0d, z2 - 1.0d))));
    }

    private static double fade(double t) {
        return t * t * t * ((((6.0d * t) - 15.0d) * t) + 10.0d);
    }

    private static double lerp(double t, double a, double b) {
        return ((b - a) * t) + a;
    }

    private static double grad(int hash, double x, double y, double z) {
        double v;
        int h = hash & 15;
        double u = h < 8 ? x : y;
        if (h < 4) {
            v = y;
        } else {
            v = (h == 12 || h == 14) ? x : z;
        }
        if ((h & 1) != 0) {
            u = -u;
        }
        if ((h & 2) != 0) {
            v = -v;
        }
        return u + v;
    }

    public void setSeed(int seed) {
        this.seed = seed;
    }

    public void setFrequency(double frequency) {
        this.frequency = frequency;
    }

    public void setPersistence(double persistence) {
        this.persistence = persistence;
    }

    public void setLacunarity(double lacunarity) {
        this.lacunarity = lacunarity;
    }

    public void setOctaveCount(int octaveCount) {
        this.octaveCount = octaveCount;
    }

    public double getValue(double x, double y, double z) {
        double value = 0.0d;
        double curPersistence = 1.0d;
        double offset = this.seed;
        double x2 = x * this.frequency;
        double y2 = y * this.frequency;
        double z2 = z * this.frequency;
        for (int curOctave = 0; curOctave < this.octaveCount; curOctave++) {
            double nx = NoiseGen.MakeInt32Range(x2 + offset);
            double ny = NoiseGen.MakeInt32Range(y2 + offset);
            double nz = NoiseGen.MakeInt32Range(z2 + offset);
            double signal = noise(nx, ny, nz);
            value += signal * curPersistence;
            x2 *= this.lacunarity;
            y2 *= this.lacunarity;
            z2 *= this.lacunarity;
            curPersistence *= this.persistence;
        }
        return value;
    }
}
