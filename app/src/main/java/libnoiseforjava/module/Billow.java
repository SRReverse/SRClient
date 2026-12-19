package libnoiseforjava.module;

import libnoiseforjava.NoiseGen;

/* JADX INFO: loaded from: classes2.dex */
public class Billow extends ModuleBase {
    static final int BILLOW_MAX_OCTAVE = 30;
    static final double DEFAULT_BILLOW_FREQUENCY = 1.0d;
    static final double DEFAULT_BILLOW_LACUNARITY = 2.0d;
    static final int DEFAULT_BILLOW_OCTAVE_COUNT = 6;
    static final double DEFAULT_BILLOW_PERSISTENCE = 0.5d;
    static final int DEFAULT_BILLOW_SEED = 0;
    double frequency;
    double lacunarity;
    NoiseGen.NoiseQuality noiseQuality;
    int octaveCount;
    double persistence;
    int seed;
    static final NoiseGen.NoiseQuality DEFAULT_BILLOW_QUALITY = NoiseGen.NoiseQuality.QUALITY_STD;

    public Billow() {
        super(0);
        this.frequency = DEFAULT_BILLOW_FREQUENCY;
        this.lacunarity = DEFAULT_BILLOW_LACUNARITY;
        this.noiseQuality = DEFAULT_BILLOW_QUALITY;
        this.octaveCount = 6;
        this.persistence = DEFAULT_BILLOW_PERSISTENCE;
        this.seed = 0;
    }

    @Override // libnoiseforjava.module.ModuleBase
    public double getValue(double x, double y, double z) {
        double value = 0.0d;
        double curPersistence = DEFAULT_BILLOW_FREQUENCY;
        double x2 = x * this.frequency;
        double y2 = y * this.frequency;
        double z2 = z * this.frequency;
        for (int curOctave = 0; curOctave < this.octaveCount; curOctave++) {
            double nx = NoiseGen.MakeInt32Range(x2);
            double ny = NoiseGen.MakeInt32Range(y2);
            double nz = NoiseGen.MakeInt32Range(z2);
            int calcSeed = (this.seed + curOctave) & (-1);
            double signal = NoiseGen.GradientCoherentNoise3D(nx, ny, nz, calcSeed, this.noiseQuality);
            value += ((DEFAULT_BILLOW_LACUNARITY * Math.abs(signal)) - DEFAULT_BILLOW_FREQUENCY) * curPersistence;
            x2 *= this.lacunarity;
            y2 *= this.lacunarity;
            z2 *= this.lacunarity;
            curPersistence *= this.persistence;
        }
        return value + DEFAULT_BILLOW_PERSISTENCE;
    }

    public double getFrequency() {
        return this.frequency;
    }

    public double getLacunarity() {
        return this.lacunarity;
    }

    public double getPersistence() {
        return this.persistence;
    }

    public int getOctaveCount() {
        return this.octaveCount;
    }

    public int getSeed() {
        return this.seed;
    }

    public NoiseGen.NoiseQuality getNoiseQuality() {
        return this.noiseQuality;
    }

    public void setFrequency(double frequency) {
        this.frequency = frequency;
    }

    public void setLacunarity(double lacunarity) {
        this.lacunarity = lacunarity;
    }

    public void setPersistence(double persistence) {
        this.persistence = persistence;
    }

    public void setOctaveCount(int octaveCount) {
        this.octaveCount = octaveCount;
    }

    public void setSeed(int seed) {
        this.seed = seed;
    }

    public void setNoiseQuality(NoiseGen.NoiseQuality noiseQuality) {
        this.noiseQuality = noiseQuality;
    }
}
