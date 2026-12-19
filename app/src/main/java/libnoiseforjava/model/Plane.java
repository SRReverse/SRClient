package libnoiseforjava.model;

import libnoiseforjava.module.ModuleBase;

/* JADX INFO: loaded from: classes2.dex */
public class Plane {
    static final /* synthetic */ boolean $assertionsDisabled;
    ModuleBase module;

    static {
        $assertionsDisabled = !Plane.class.desiredAssertionStatus();
    }

    public Plane() {
        this.module = new ModuleBase(1);
    }

    public Plane(ModuleBase module) {
        this.module = module;
    }

    public double getValue(double x, double z) {
        if ($assertionsDisabled || this.module != null) {
            return this.module.getValue(x, 0.0d, z);
        }
        throw new AssertionError();
    }

    public ModuleBase getModule() {
        if ($assertionsDisabled || this.module != null) {
            return this.module;
        }
        throw new AssertionError();
    }

    public void setModule(ModuleBase module) {
        this.module = module;
    }
}
