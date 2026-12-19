package mobi.sr.game.ui.carinfo;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.ColorSchema;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Image;
import mobi.sr.logic.car.UserCar;

/* JADX INFO: loaded from: classes3.dex */
public class CarMainInfo extends Table {
    private Image carClass;
    private CarInfoWheelDrive carInfoWheelDrive;
    private GearItem gearItem;
    private AdaptiveLabel carName = AdaptiveLabel.newInstance("--", SRGame.getInstance().getFontCenturyGothicRegular(), ColorSchema.HEADER_WHITE_COLOR, 40.0f);

    public CarMainInfo() {
        this.carName.setAlignment(8);
        add(this.carName).growX().padLeft(10.0f).padBottom(10.0f).colspan(3);
        row().height(58.0f);
        this.carClass = new Image();
        this.carInfoWheelDrive = CarInfoWheelDrive.newInstance();
        this.gearItem = new GearItem();
        add(this.carClass).width(152.0f).growX().padTop(10.0f);
        add(this.carInfoWheelDrive).width(152.0f).growX().padTop(10.0f);
        add(this.gearItem).width(152.0f).growX().padTop(10.0f);
    }

    public void update(UserCar userCar) {
        UserCar userCar2 = SRGame.getInstance().getUser().getGarage().getCurrentCar();
        setCarName(SRGame.getInstance().getCarName(userCar2.getBaseId()));
        setCarClass(userCar2.getCarClass());
        setWheelDrive(userCar2.getConfig().DRIVE_TRACTION);
        setGears(userCar2.getConfig().GEARS);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Table
    public void reset() {
        setCarName("--");
        setCarClass("A");
        setWheelDrive(0.0f);
        setGears(0);
    }

    private void setCarClass(String carClass) {
        TextureAtlas common = SRGame.getInstance().getAtlasCommon();
        TextureRegion region = common.findRegion("car_info_class_" + carClass);
        if (region == null) {
            region = common.findRegion("car_info_class_A");
        }
        this.carClass.setRegion(region);
    }

    private void setCarName(String carName) {
        this.carName.setText(carName);
    }

    private void setWheelDrive(float driveTraction) {
        if (!(driveTraction >= 0.0f)) {
            this.carInfoWheelDrive.setType(null);
            return;
        }
        if (driveTraction == 0.0f) {
            this.carInfoWheelDrive.setType(CarInfoWheelDrive.WheelDriveType.FWD);
        } else if (driveTraction == 100.0f) {
            this.carInfoWheelDrive.setType(CarInfoWheelDrive.WheelDriveType.RWD);
        } else {
            this.carInfoWheelDrive.setType(CarInfoWheelDrive.WheelDriveType.AWD);
        }
    }

    private void setGears(int gears) {
        this.gearItem.setGears(gears);
    }
}
