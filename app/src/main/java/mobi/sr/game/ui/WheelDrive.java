package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.common.enums.DriveType;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class WheelDrive extends Image {
    private final TextureAtlas atlas;
    private WheelDriveType type;

    public enum WheelDriveType {
        RWD("icon_drive_rwd"),
        FWD("icon_drive_fwd"),
        AWD("icon_drive_awd");

        public final String icon;

        WheelDriveType(String icon) {
            this.icon = icon;
        }
    }

    protected WheelDrive(TextureAtlas atlas) {
        this.atlas = atlas;
        setScaling(Scaling.fit);
        setMinPref(true);
    }

    public static WheelDrive newInstance(TextureAtlas atlas) {
        WheelDrive instance = new WheelDrive(atlas);
        return instance;
    }

    public static WheelDrive newInstance() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        WheelDrive instance = new WheelDrive(atlasCommon);
        return instance;
    }

    public WheelDriveType getType() {
        return this.type;
    }

    public void setType(WheelDriveType type) {
        this.type = type;
        if (type != null) {
            setRegion(this.atlas.findRegion(type.icon));
        } else {
            setEmpty();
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
