package libnoiseforjava.module;

import libnoiseforjava.exception.ExceptionInvalidParam;
import libnoiseforjava.exception.ExceptionNoModule;

/* JADX INFO: loaded from: classes2.dex */
public class ModuleBase {
    public int modulesRequired;
    public ModuleBase[] sourceModules;

    public ModuleBase() {
        this.modulesRequired = 0;
    }

    public ModuleBase(int modulesRequired) {
        if (modulesRequired > 0) {
            this.sourceModules = new ModuleBase[modulesRequired];
            for (int i = 0; i < modulesRequired; i++) {
                this.sourceModules[i] = new ModuleBase();
            }
        } else {
            this.sourceModules = null;
        }
        this.modulesRequired = modulesRequired;
    }

    public ModuleBase getSourceModule(int index) throws ExceptionNoModule {
        if (this.sourceModules != null) {
            if (index >= getSourceModuleCount() || index < 0 || this.sourceModules[index] == null) {
                throw new ExceptionNoModule("Could not retrieve a source module from a noise module.");
            }
            return this.sourceModules[index];
        }
        throw new ExceptionNoModule("Could not retrieve a source module from a noise module.");
    }

    public int getSourceModuleCount() {
        return this.modulesRequired;
    }

    public double getValue(double x, double y, double z) {
        return x;
    }

    public void setSourceModule(int index, ModuleBase sourceModule) throws ExceptionInvalidParam {
        if (this.sourceModules != null && (index >= getSourceModuleCount() || index < 0)) {
            throw new ExceptionInvalidParam("Invalid Parameter in ModuleBase");
        }
        this.sourceModules[index] = sourceModule;
    }
}
