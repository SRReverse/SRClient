package libnoiseforjava.module;

import libnoiseforjava.exception.ExceptionInvalidParam;
import libnoiseforjava.exception.ExceptionNoModule;

/* JADX INFO: loaded from: classes2.dex */
public class Displace extends ModuleBase {
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !Displace.class.desiredAssertionStatus();
    }

    public Displace(ModuleBase sourceModuleOne, ModuleBase sourceModuleTwo, ModuleBase sourceModuleThree, ModuleBase sourceModuleFour) throws ExceptionInvalidParam {
        super(4);
        setSourceModule(0, sourceModuleOne);
        setSourceModule(1, sourceModuleTwo);
        setSourceModule(2, sourceModuleThree);
        setSourceModule(3, sourceModuleFour);
    }

    @Override // libnoiseforjava.module.ModuleBase
    public double getValue(double x, double y, double z) {
        if (!$assertionsDisabled && this.sourceModules[0] == null) {
            throw new AssertionError();
        }
        if (!$assertionsDisabled && this.sourceModules[1] == null) {
            throw new AssertionError();
        }
        if (!$assertionsDisabled && this.sourceModules[2] == null) {
            throw new AssertionError();
        }
        if (!$assertionsDisabled && this.sourceModules[3] == null) {
            throw new AssertionError();
        }
        double xDisplace = x + this.sourceModules[1].getValue(x, y, z);
        double yDisplace = y + this.sourceModules[2].getValue(x, y, z);
        double zDisplace = z + this.sourceModules[3].getValue(x, y, z);
        return this.sourceModules[0].getValue(xDisplace, yDisplace, zDisplace);
    }

    public ModuleBase getXDisplaceModule() throws ExceptionNoModule {
        if (this.sourceModules == null || this.sourceModules[1] == null) {
            throw new ExceptionNoModule("Could not retrieve a source module from a noise module.");
        }
        return this.sourceModules[1];
    }

    public ModuleBase getYDisplaceModule() throws ExceptionNoModule {
        if (this.sourceModules == null || this.sourceModules[2] == null) {
            throw new ExceptionNoModule("Could not retrieve a source module from Displace noise module.");
        }
        return this.sourceModules[2];
    }

    public ModuleBase getZDisplaceModule() throws ExceptionNoModule {
        if (this.sourceModules == null || this.sourceModules[3] == null) {
            throw new ExceptionNoModule("Could not retrieve a source module from Displace noise module.");
        }
        return this.sourceModules[3];
    }

    public void setDisplaceModules(ModuleBase xDisplaceModule, ModuleBase yDisplaceModule, ModuleBase zDisplaceModule) {
        setXDisplaceModule(xDisplaceModule);
        setYDisplaceModule(yDisplaceModule);
        setZDisplaceModule(zDisplaceModule);
    }

    public void setXDisplaceModule(ModuleBase xDisplaceModule) {
        if (!$assertionsDisabled && this.sourceModules == null) {
            throw new AssertionError();
        }
        this.sourceModules[1] = xDisplaceModule;
    }

    public void setYDisplaceModule(ModuleBase yDisplaceModule) {
        if (!$assertionsDisabled && this.sourceModules == null) {
            throw new AssertionError();
        }
        this.sourceModules[2] = yDisplaceModule;
    }

    public void setZDisplaceModule(ModuleBase zDisplaceModule) {
        if (!$assertionsDisabled && this.sourceModules == null) {
            throw new AssertionError();
        }
        this.sourceModules[3] = zDisplaceModule;
    }
}
