package libnoiseforjava.module;

import libnoiseforjava.NoiseGen;
import libnoiseforjava.exception.ExceptionInvalidParam;

/* JADX INFO: loaded from: classes2.dex */
public class Perlin extends ModuleBase {
    static final double DEFAULT_PERLIN_FREQUENCY = 1.0d;
    static final double DEFAULT_PERLIN_LACUNARITY = 2.0d;
    static final int DEFAULT_PERLIN_OCTAVE_COUNT = 6;
    static final double DEFAULT_PERLIN_PERSISTENCE = 0.5d;
    static final int DEFAULT_PERLIN_SEED = 0;
    static final int PERLIN_MAX_OCTAVE = 30;
    double frequency;
    double lacunarity;
    NoiseGen.NoiseQuality noiseQuality;
    int octaveCount;
    double persistence;
    int seed;
    static final NoiseGen.NoiseQuality DEFAULT_PERLIN_QUALITY = NoiseGen.NoiseQuality.QUALITY_STD;

    public Perlin() {
        super(0);
        this.frequency = DEFAULT_PERLIN_FREQUENCY;
        this.lacunarity = DEFAULT_PERLIN_LACUNARITY;
        this.noiseQuality = DEFAULT_PERLIN_QUALITY;
        this.octaveCount = 6;
        this.persistence = DEFAULT_PERLIN_PERSISTENCE;
        this.seed = 0;
    }

    @Override // libnoiseforjava.module.ModuleBase
    public double getValue(double x, double y, double z) {
        double value = 0.0d;
        double curPersistence = DEFAULT_PERLIN_FREQUENCY;
        double x2 = x * this.frequency;
        double y2 = y * this.frequency;
        double z2 = z * this.frequency;
        for (int curOctave = 0; curOctave < this.octaveCount; curOctave++) {
            double nx = NoiseGen.MakeInt32Range(x2);
            double ny = NoiseGen.MakeInt32Range(y2);
            double nz = NoiseGen.MakeInt32Range(z2);
            int curSeed = (this.seed + curOctave) & (-1);
            double signal = NoiseGen.GradientCoherentNoise3D(nx, ny, nz, curSeed, this.noiseQuality);
            value += signal * curPersistence;
            x2 *= this.lacunarity;
            y2 *= this.lacunarity;
            z2 *= this.lacunarity;
            curPersistence *= this.persistence;
        }
        return value;
    }

    public double getFrequency() {
        return this.frequency;
    }

    public double getLacunarity() {
        return this.lacunarity;
    }

    public NoiseGen.NoiseQuality getNoiseQuality() {
        return this.noiseQuality;
    }

    public int getOctaveCount() {
        return this.octaveCount;
    }

    public double getPersistence() {
        return this.persistence;
    }

    public int getSeed() {
        return this.seed;
    }

    public void setFrequency(double frequency) {
        this.frequency = frequency;
    }

    public void setLacunarity(double lacunarity) {
        this.lacunarity = lacunarity;
    }

    public void setNoiseQuality(NoiseGen.NoiseQuality noiseQuality) {
        this.noiseQuality = noiseQuality;
    }

    public void setOctaveCount(int octaveCount) throws ExceptionInvalidParam {
        if (octaveCount < 1 || octaveCount > 30) {
            throw new ExceptionInvalidParam("Invalid parameter In Perlin Noise Module");
        }
        this.octaveCount = octaveCount;
    }

    public void setPersistence(double persistence) {
        this.persistence = persistence;
    }

    public void setSeed(int seed) {
        this.seed = seed;
    }
}
