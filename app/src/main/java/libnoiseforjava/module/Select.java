package libnoiseforjava.module;

import libnoiseforjava.Interp;
import libnoiseforjava.exception.ExceptionInvalidParam;
import libnoiseforjava.exception.ExceptionNoModule;

/* JADX INFO: loaded from: classes2.dex */
public class Select extends ModuleBase {
    static final /* synthetic */ boolean $assertionsDisabled;
    static final double DEFAULT_SELECT_EDGE_FALLOFF = 0.0d;
    static final double DEFAULT_SELECT_LOWER_BOUND = -1.0d;
    static final double DEFAULT_SELECT_UPPER_BOUND = 1.0d;
    double edgeFalloff;
    double lowerBound;
    double upperBound;

    static {
        $assertionsDisabled = !Select.class.desiredAssertionStatus();
    }

    public Select(ModuleBase sourceModuleOne, ModuleBase sourceModuleTwo, ModuleBase sourceModuleThree) throws ExceptionInvalidParam {
        super(3);
        setSourceModule(0, sourceModuleOne);
        setSourceModule(1, sourceModuleTwo);
        setSourceModule(2, sourceModuleThree);
        this.edgeFalloff = DEFAULT_SELECT_EDGE_FALLOFF;
        this.lowerBound = DEFAULT_SELECT_LOWER_BOUND;
        this.upperBound = DEFAULT_SELECT_UPPER_BOUND;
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
        double controlValue = this.sourceModules[2].getValue(x, y, z);
        if (!(this.edgeFalloff > DEFAULT_SELECT_EDGE_FALLOFF)) {
            if (controlValue < this.lowerBound || controlValue > this.upperBound) {
                return this.sourceModules[0].getValue(x, y, z);
            }
            return this.sourceModules[1].getValue(x, y, z);
        }
        if (controlValue < this.lowerBound - this.edgeFalloff) {
            return this.sourceModules[0].getValue(x, y, z);
        }
        if (controlValue < this.lowerBound + this.edgeFalloff) {
            double lowerCurve = this.lowerBound - this.edgeFalloff;
            double upperCurve = this.lowerBound + this.edgeFalloff;
            double alpha = Interp.SCurve3((controlValue - lowerCurve) / (upperCurve - lowerCurve));
            return Interp.linearInterp(this.sourceModules[0].getValue(x, y, z), this.sourceModules[2].getValue(x, y, z), alpha);
        }
        if (controlValue < this.upperBound - this.edgeFalloff) {
            return this.sourceModules[1].getValue(x, y, z);
        }
        if (controlValue < this.upperBound + this.edgeFalloff) {
            double lowerCurve2 = this.upperBound - this.edgeFalloff;
            double upperCurve2 = this.upperBound + this.edgeFalloff;
            double alpha2 = Interp.SCurve3((controlValue - lowerCurve2) / (upperCurve2 - lowerCurve2));
            return Interp.linearInterp(this.sourceModules[1].getValue(x, y, z), this.sourceModules[0].getValue(x, y, z), alpha2);
        }
        return this.sourceModules[0].getValue(x, y, z);
    }

    public void setBounds(double lowerBound, double upperBound) {
        if (!$assertionsDisabled && !(lowerBound < upperBound)) {
            throw new AssertionError();
        }
        this.lowerBound = lowerBound;
        this.upperBound = upperBound;
        setEdgeFalloff(this.edgeFalloff);
    }

    public void setEdgeFalloff(double edgeFalloff) {
        double boundSize = this.upperBound - this.lowerBound;
        if (edgeFalloff > boundSize / 2.0d) {
            double edgeFalloff2 = boundSize / 2.0d;
        }
    }

    public ModuleBase getControlModule() throws ExceptionNoModule {
        if (this.sourceModules == null || this.sourceModules[2] == null) {
            throw new ExceptionNoModule("Could not retrieve a source module from a noise module.");
        }
        return this.sourceModules[2];
    }

    public double getEdgeFalloff() {
        return this.edgeFalloff;
    }

    public double getLowerBound() {
        return this.lowerBound;
    }

    public double getUpperBound() {
        return this.upperBound;
    }

    public void setControlModule(ModuleBase controlModule) {
        if (!$assertionsDisabled && this.sourceModules == null) {
            throw new AssertionError();
        }
        this.sourceModules[2] = controlModule;
    }
}
