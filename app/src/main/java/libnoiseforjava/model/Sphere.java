package libnoiseforjava.model;

import libnoiseforjava.module.ModuleBase;

/* JADX INFO: loaded from: classes2.dex */
public class Sphere {
    static final /* synthetic */ boolean $assertionsDisabled;
    ModuleBase module;

    static {
        $assertionsDisabled = !Sphere.class.desiredAssertionStatus();
    }

    public Sphere() {
        this.module = new ModuleBase(1);
    }

    Sphere(ModuleBase module) {
        this.module = module;
    }

    public double getValue(double lat, double lon) {
        if (!$assertionsDisabled && this.module == null) {
            throw new AssertionError();
        }
        double r = Math.cos(Math.toRadians(lat));
        double x = r * Math.cos(Math.toRadians(lon));
        double y = Math.sin(Math.toRadians(lat));
        double z = r * Math.sin(Math.toRadians(lon));
        return this.module.getValue(x, y, z);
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
