package libnoiseforjava.module;

import libnoiseforjava.NoiseGen;
import libnoiseforjava.exception.ExceptionInvalidParam;

/* JADX INFO: loaded from: classes2.dex */
public class RidgedMulti extends ModuleBase {
    static final double DEFAULT_RIDGED_FREQUENCY = 1.0d;
    static final double DEFAULT_RIDGED_LACUNARITY = 2.0d;
    static final int DEFAULT_RIDGED_OCTAVE_COUNT = 6;
    static final int DEFAULT_RIDGED_SEED = 0;
    static final int RIDGED_MAX_OCTAVE = 30;
    double frequency;
    double lacunarity;
    NoiseGen.NoiseQuality noiseQuality;
    int octaveCount;
    int seed;
    double[] spectralWeights;
    static final NoiseGen.NoiseQuality DEFAULT_RIDGED_QUALITY = NoiseGen.NoiseQuality.QUALITY_STD;

    public RidgedMulti() {
        super(0);
        this.spectralWeights = new double[30];
        this.frequency = DEFAULT_RIDGED_FREQUENCY;
        this.lacunarity = DEFAULT_RIDGED_LACUNARITY;
        this.noiseQuality = DEFAULT_RIDGED_QUALITY;
        this.octaveCount = 6;
        this.seed = 0;
        calcSpectralWeights();
    }

    public void calcSpectralWeights() {
        double frequency = DEFAULT_RIDGED_FREQUENCY;
        for (int i = 0; i < 30; i++) {
            this.spectralWeights[i] = Math.pow(frequency, -DEFAULT_RIDGED_FREQUENCY);
            frequency *= this.lacunarity;
        }
    }

    @Override // libnoiseforjava.module.ModuleBase
    public double getValue(double x, double y, double z) {
        double x2 = x * this.frequency;
        double y2 = y * this.frequency;
        double z2 = z * this.frequency;
        double value = 0.0d;
        double weight = DEFAULT_RIDGED_FREQUENCY;
        for (int curOctave = 0; curOctave < this.octaveCount; curOctave++) {
            double nx = NoiseGen.MakeInt32Range(x2);
            double ny = NoiseGen.MakeInt32Range(y2);
            double nz = NoiseGen.MakeInt32Range(z2);
            int curSeed = (this.seed + curOctave) & Integer.MAX_VALUE;
            double signal = DEFAULT_RIDGED_FREQUENCY - Math.abs(NoiseGen.GradientCoherentNoise3D(nx, ny, nz, curSeed, this.noiseQuality));
            double signal2 = signal * signal * weight;
            weight = signal2 * DEFAULT_RIDGED_LACUNARITY;
            if (weight > DEFAULT_RIDGED_FREQUENCY) {
                weight = DEFAULT_RIDGED_FREQUENCY;
            }
            if (weight < 0.0d) {
                weight = 0.0d;
            }
            value += this.spectralWeights[curOctave] * signal2;
            x2 *= this.lacunarity;
            y2 *= this.lacunarity;
            z2 *= this.lacunarity;
        }
        return (1.25d * value) - DEFAULT_RIDGED_FREQUENCY;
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

    public int getSeed() {
        return this.seed;
    }

    public void setFrequency(double frequency) {
        this.frequency = frequency;
    }

    public void setLacunarity(double lacunarity) {
        this.lacunarity = lacunarity;
        calcSpectralWeights();
    }

    public void setNoiseQuality(NoiseGen.NoiseQuality noiseQuality) {
        this.noiseQuality = noiseQuality;
    }

    public void setOctaveCount(int octaveCount) throws ExceptionInvalidParam {
        if (octaveCount > 30) {
            throw new ExceptionInvalidParam("An invalid parameter was passed to a libnoise function or method.");
        }
        this.octaveCount = octaveCount;
    }

    public void setSeed(int seed) {
        this.seed = seed;
    }

    public double[] getSpectralWeights() {
        return this.spectralWeights;
    }

    public void setSpectralWeights(double[] spectralWeights) {
        this.spectralWeights = spectralWeights;
    }
}
