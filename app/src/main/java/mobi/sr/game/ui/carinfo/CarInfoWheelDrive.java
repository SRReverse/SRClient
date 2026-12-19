package mobi.sr.game.ui.carinfo;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.common.enums.DriveType;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class CarInfoWheelDrive extends Container {
    private final TextureAtlas atlas;
    private Image icon;
    private WheelDriveType type;

    public enum WheelDriveType {
        RWD("icon_car_info_drive_rwd"),
        FWD("icon_car_info_drive_fwd"),
        AWD("icon_car_info_drive_awd");

        public final String icon;

        WheelDriveType(String icon) {
            this.icon = icon;
        }
    }

    protected CarInfoWheelDrive(TextureAtlas atlas) {
        this.atlas = atlas;
        Image bg = new Image(atlas.findRegion("car_main_info_item_bg"));
        bg.setFillParent(true);
        addActor(bg);
        this.icon = new Image();
        addActor(this.icon);
        this.icon.setFillParent(true);
        this.icon.setScaling(Scaling.fit);
        this.icon.setMinPref(true);
    }

    public static CarInfoWheelDrive newInstance() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        CarInfoWheelDrive instance = new CarInfoWheelDrive(atlasCommon);
        return instance;
    }

    public WheelDriveType getType() {
        return this.type;
    }

    public void setType(WheelDriveType type) {
        this.type = type;
        if (type != null) {
            this.icon.setRegion(this.atlas.findRegion(type.icon));
        } else {
            this.icon.setEmpty();
        }
    }

    public void setDriveType(DriveType driveType) {
        if (driveType == null) {
            setType(null);
            return;
        }
        if (driveType == DriveType.ALL) {
            setType(null);
            return;
        }
        if (driveType == DriveType.FRONT) {
            setType(WheelDriveType.FWD);
            return;
        }
        if (driveType == DriveType.REAR) {
            setType(WheelDriveType.RWD);
        } else if (driveType == DriveType.FULL) {
            setType(WheelDriveType.AWD);
        } else {
            setType(null);
        }
    }
}
