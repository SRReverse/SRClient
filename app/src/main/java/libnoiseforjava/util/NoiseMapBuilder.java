package libnoiseforjava.util;

import libnoiseforjava.exception.ExceptionInvalidParam;
import libnoiseforjava.module.ModuleBase;

/* JADX INFO: loaded from: classes2.dex */
public class NoiseMapBuilder {
    int callback;
    int destHeight;
    NoiseMap destNoiseMap;
    int destWidth;
    ModuleBase sourceModule;

    public NoiseMapBuilder() throws ExceptionInvalidParam {
        this.callback = 0;
        this.destHeight = 0;
        this.destWidth = 0;
        this.destNoiseMap = new NoiseMap(1, 1);
        this.sourceModule = new ModuleBase(0);
    }

    public NoiseMapBuilder(int height, int width) throws ExceptionInvalidParam {
        this.callback = 0;
        this.destHeight = 0;
        this.destWidth = 0;
        this.destNoiseMap = new NoiseMap(height, width);
        this.sourceModule = new ModuleBase(0);
    }

    public void build() throws ExceptionInvalidParam {
    }

    public double getDestHeight() {
        return this.destHeight;
    }

    public double getDestWidth() {
        return this.destWidth;
    }

    public void setDestNoiseMap(NoiseMap destNoiseMap) {
        this.destNoiseMap = destNoiseMap;
    }

    public void setSourceModule(ModuleBase sourceModule) {
        this.sourceModule = sourceModule;
    }

    public void setDestSize(int destWidth, int destHeight) {
        this.destWidth = destWidth;
        this.destHeight = destHeight;
    }

    public NoiseMap getDestNoiseMap() {
        return this.destNoiseMap;
    }

    void setCallback(int callback) {
        this.callback = callback;
    }
}
