package libnoiseforjava.model;

import libnoiseforjava.module.ModuleBase;

/* JADX INFO: loaded from: classes2.dex */
public class Cylinder {
    static final /* synthetic */ boolean $assertionsDisabled;
    ModuleBase module;

    static {
        $assertionsDisabled = !Cylinder.class.desiredAssertionStatus();
    }

    public Cylinder() {
        this.module = new ModuleBase(1);
    }

    Cylinder(ModuleBase module) {
        this.module = module;
    }

    public double getValue(double angle, double height) {
        if (!$assertionsDisabled && this.module == null) {
            throw new AssertionError();
        }
        double x = Math.cos(Math.toRadians(angle));
        double z = Math.sin(Math.toRadians(angle));
        return this.module.getValue(x, height, z);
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
