package mobi.sr.game.ui.viewer;

import mobi.sr.game.ui.viewer.base.CarEntity;
import mobi.sr.logic.car.UserCar;

/* JADX INFO: loaded from: classes3.dex */
public class GaiViewer extends GarageViewerBase {
    private CarEntity leftCar;
    private CarEntity rightCar;

    public static class GaiViewerConfig extends GarageViewerBase.GarageViewerBaseConfig {
    }

    public GaiViewer(GaiViewerConfig config) {
        super(config);
    }

    public void showLeftCar(UserCar userCar) {
        if (this.leftCar != null) {
            this.leftCar.dispose();
            this.leftCar = null;
        }
        this.leftCar = createCar(userCar, getWorldCamera().getWorldX(), 0.5f, 0.0f);
        this.leftCar.getCarControl().setHandBraking(true);
    }

    public void showRightCar(UserCar userCar) {
        if (this.rightCar != null) {
            this.rightCar.dispose();
            this.rightCar = null;
        }
        this.rightCar = createCar(userCar, getWorldCamera().getWorldRight(), 0.5f, 0.0f);
        this.rightCar.setFlip(true);
        this.rightCar.getCarControl().setHandBraking(true);
    }

    public void hideCars() {
        if (this.leftCar != null) {
            this.leftCar.dispose();
            this.leftCar = null;
        }
        if (this.rightCar != null) {
            this.rightCar.dispose();
            this.rightCar = null;
        }
    }
}
