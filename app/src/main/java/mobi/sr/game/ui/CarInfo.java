package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.game.SRGame;
import mobi.sr.game.logic.CarClasses;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.base.BaseCar;

/* JADX INFO: loaded from: classes3.dex */
public abstract class CarInfo extends Table {
    private AdaptiveLabel air;
    private AdaptiveLabel airValue;
    private AdaptiveLabel drive;
    private AdaptiveLabel driveValue;
    private AdaptiveLabel enginePower;
    private AdaptiveLabel enginePowerValue;
    private Header header;
    private AdaptiveLabel hp;
    private AdaptiveLabel hpMass;
    private AdaptiveLabel hpMassValue;
    private AdaptiveLabel hpValue;
    private Table icons;
    private AdaptiveLabel mainGear;
    private AdaptiveLabel mainGearValue;
    private AdaptiveLabel mass;
    private AdaptiveLabel massValue;
    private AdaptiveLabel odometr;
    private AdaptiveLabel odometrValue;
    private AdaptiveLabel rpm;
    private AdaptiveLabel rpmValue;
    private Transmission transmission;
    private AdaptiveLabel volume;
    private AdaptiveLabel volumeValue;
    private AdaptiveLabel wheelBase;
    private AdaptiveLabel wheelBaseValue;
    private WheelDrive wheelDrive;

    protected CarInfo() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        NinePatchDrawable drawable = new NinePatchDrawable(atlasCommon.createPatch("car_info_bg"));
        drawable.setTopHeight(0.0f);
        drawable.setBottomHeight(0.0f);
        drawable.setLeftWidth(0.0f);
        drawable.setRightWidth(0.0f);
        setBackground(drawable);
        this.header = Header.newInstance();
        AdaptiveLabel.AdaptiveLabelStyle styleYellow = new AdaptiveLabel.AdaptiveLabelStyle();
        styleYellow.font = fontTahoma;
        styleYellow.fontColor = new Color(-390918913);
        styleYellow.fontSize = 30.0f;
        AdaptiveLabel.AdaptiveLabelStyle styleGray = new AdaptiveLabel.AdaptiveLabelStyle();
        styleGray.font = fontTahoma;
        styleGray.fontColor = Color.LIGHT_GRAY;
        styleGray.fontSize = 28.0f;
        AdaptiveLabel.AdaptiveLabelStyle styleWhite = new AdaptiveLabel.AdaptiveLabelStyle();
        styleWhite.font = fontTahoma;
        styleWhite.fontColor = Color.WHITE;
        styleWhite.fontSize = 30.0f;
        this.hpMass = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_CAR_INFO_HP_MASS", new Object[0]), styleYellow);
        this.hpMass.setAlignment(8);
        this.hpMassValue = AdaptiveLabel.newInstance("", styleYellow);
        this.hpMassValue.setAlignment(8);
        this.hp = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_CAR_INFO_HP", new Object[0]), styleGray);
        this.hp.setAlignment(8);
        this.hpValue = AdaptiveLabel.newInstance("", styleWhite);
        this.hpValue.setAlignment(8);
        this.rpm = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_CAR_INFO_RPM", new Object[0]), styleGray);
        this.rpm.setAlignment(16);
        this.rpmValue = AdaptiveLabel.newInstance("", styleWhite);
        this.rpmValue.setAlignment(8);
        this.mass = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_CAR_INFO_MASS", new Object[0]), styleGray);
        this.mass.setAlignment(16);
        this.massValue = AdaptiveLabel.newInstance("", styleWhite);
        this.massValue.setAlignment(8);
        this.wheelBase = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_CAR_INFO_WHEEL_BASE", new Object[0]), styleGray);
        this.wheelBase.setAlignment(16);
        this.wheelBaseValue = AdaptiveLabel.newInstance("", styleWhite);
        this.wheelBaseValue.setAlignment(8);
        this.mainGear = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_CAR_INFO_MAIN_GEAR", new Object[0]), styleGray);
        this.mainGear.setAlignment(8);
        this.mainGearValue = AdaptiveLabel.newInstance(styleWhite);
        this.mainGearValue.setAlignment(8);
        this.drive = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_CAR_INFO_DRIVE", new Object[0]), styleGray);
        this.drive.setAlignment(8);
        this.driveValue = AdaptiveLabel.newInstance(styleWhite);
        this.driveValue.setAlignment(8);
        this.air = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_CAR_INFO_AIR", new Object[0]), styleGray);
        this.air.setAlignment(8);
        this.airValue = AdaptiveLabel.newInstance(styleWhite);
        this.airValue.setAlignment(8);
        this.volume = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_CAR_INFO_VOLUME", new Object[0]), styleGray);
        this.volume.setAlignment(8);
        this.volumeValue = AdaptiveLabel.newInstance(styleWhite);
        this.volumeValue.setAlignment(8);
        this.odometr = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_CAR_INFO_ODOMETR", new Object[0]), styleGray);
        this.odometr.setAlignment(8);
        this.odometrValue = AdaptiveLabel.newInstance(styleWhite);
        this.odometrValue.setAlignment(8);
        this.enginePower = AdaptiveLabel.newInstance("PwrC", styleGray);
        this.enginePower.setAlignment(8);
        this.enginePowerValue = AdaptiveLabel.newInstance(styleWhite);
        this.enginePowerValue.setAlignment(8);
        this.icons = new Table();
        this.icons.left();
        this.wheelDrive = WheelDrive.newInstance();
        this.transmission = Transmission.newInstance(atlasCommon, fontTahoma);
        AdaptiveLabel.AdaptiveLabelStyle styleGears = new AdaptiveLabel.AdaptiveLabelStyle();
        styleGears.font = fontTahoma;
        styleGears.fontColor = Color.WHITE;
        styleGears.fontSize = 42.0f;
        this.icons.add(this.wheelDrive).padRight(16.0f);
        this.icons.add(this.transmission);
        this.icons.left().top();
        top();
        add(this.header).height(82.0f).growX().pad(16.0f).row();
        Table labels = new Table();
        labels.columnDefaults(0).padTop(8.0f).padLeft(20.0f).padRight(4.0f).left().expandX();
        labels.columnDefaults(1).padTop(8.0f).padRight(20.0f).left();
        labels.add(this.hpMass).padTop(15.0f);
        labels.add(this.hpMassValue).padTop(15.0f).row();
        labels.add(this.hp).padTop(15.0f);
        labels.add(this.hpValue).padTop(15.0f).row();
        labels.add(this.rpm).padTop(15.0f);
        labels.add(this.rpmValue).padTop(15.0f).row();
        labels.add(this.mass);
        labels.add(this.massValue).row();
        labels.add(this.drive);
        labels.add(this.driveValue).row();
        labels.add(this.volume);
        labels.add(this.volumeValue).row();
        labels.add(this.air);
        labels.add(this.airValue).row();
        labels.add(this.odometr);
        labels.add(this.odometrValue).row();
        add(labels).growX().row();
        add(this.icons).padTop(32.0f).padLeft(16.0f).padRight(16.0f).grow().row();
        setEmpty();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
    }

    protected void setInfo(BaseCar baseCar) {
        if (baseCar != null) {
            setModel(SRGame.getInstance().getCarName(baseCar.getBaseId()));
            setHpMass(baseCar.getHp(), baseCar.getCarMass());
            setHp(baseCar.getHp(), baseCar.getConfig().MAX_HP_RPM);
            setRpm(baseCar.getMaxRpm());
            setMass(baseCar.getCarMass());
            setClass(baseCar.getCarClass());
            setWheelBase(baseCar.getChassisWidth());
            setWheelDrive(baseCar.getDriveTraction());
            setTransmission(baseCar.getGearsCount());
            setMainGear(baseCar.getMainGear());
            setDrive(baseCar.getDrive());
            setAir(baseCar.getCx());
            setVolume(baseCar.getEngineVolume());
            setOdometr(0);
            setEnginePower(baseCar.getConfig().getEnginePowerCoefficient());
            return;
        }
        setEmpty();
    }

    protected void setInfo(UserCar userCar) {
        if (userCar != null) {
            setModel(SRGame.getInstance().getCarName(userCar.getBaseId()));
            setHpMass(userCar.getHp(), userCar.getCarMass());
            setHp(userCar.getHp(), userCar.getConfig().MAX_HP_RPM);
            setRpm(userCar.getMaxRpm());
            setMass(userCar.getCarMass());
            setClass(userCar.getCarClass());
            setWheelBase(userCar.getChassisWidth());
            float driveTraction = userCar.getConfig().DRIVE_TRACTION;
            setWheelDrive(driveTraction);
            int gears = userCar.getConfig().GEARS;
            setTransmission(gears);
            float mainGear = userCar.getTransmissionSlot().isEmpty() ? userCar.getBaseCar().getMainGear() : userCar.getTransmissionSlot().getBaseUpgrade().getMainGear();
            setMainGear(mainGear);
            setDrive(userCar.getConfig().TIRES_FRICTION + userCar.getConfig().FRONT_TIRES_FRICTION);
            setAir(userCar.getConfig().CX);
            setVolume(userCar.getConfig().ENGINE_VOLUME);
            setOdometr(userCar.getOdometr());
            setEnginePower(userCar.getConfig().getEnginePowerCoefficient());
            return;
        }
        setEmpty();
    }

    private void setEmpty() {
        setModel("null");
        setHpMass(0.0f, 1.0f);
        setHp(0.0f, 0);
        setRpm(0.0f);
        setMass(0.0f);
        setClass("-");
        setWheelBase(0.0f);
        setWheelDrive(-1.0f);
        setTransmission(0);
        setMainGear(0.0f);
        setDrive(0.0f);
        setAir(0.0f);
        setVolume(0.0f);
        setOdometr(0);
        setEnginePower(0.0f);
    }

    public void setModel(String model) {
        this.header.setModel(model);
    }

    public void setClass(String clazz) {
        this.header.setClass(clazz);
    }

    public void setHpMass(float hp, float mass) {
        this.hpMassValue.setFormatText("%.0f", Float.valueOf(hp / (0.001f * mass)));
    }

    public void setHp(float hp, int rpm) {
        this.hpValue.setFormatText("%.0f / %d", Float.valueOf(hp), Integer.valueOf(rpm));
    }

    public void setRpm(float rpm) {
        this.rpmValue.setFormatText("%.0f", Float.valueOf(rpm));
    }

    public void setMass(float mass) {
        this.massValue.setFormatText("%.0f", Float.valueOf(mass));
    }

    public void setWheelBase(float wheelBase) {
        this.wheelBaseValue.setFormatText("%.0f", Float.valueOf(wheelBase));
    }

    public void setMainGear(float mainGear) {
        this.mainGearValue.setText(SRUtils.formatFloat1(mainGear));
    }

    public void setDrive(float drive) {
        this.driveValue.setText(SRUtils.formatFloat2(10.0f * drive));
    }

    public void setAir(float air) {
        this.airValue.setText(SRUtils.formatFloat2(air));
    }

    public void setVolume(float volume) {
        this.volumeValue.setText(SRUtils.formatFloat1(volume));
    }

    public void setOdometr(int odometr) {
        this.odometrValue.setFormatText("%.1f", Float.valueOf(odometr * 0.001f));
    }

    public void setEnginePower(float power) {
        this.enginePowerValue.setFormatText("%.1f", Float.valueOf(power));
    }

    public void setWheelDrive(float driveTraction) {
        if (!(driveTraction >= 0.0f)) {
            this.wheelDrive.setType(null);
            return;
        }
        if (driveTraction == 0.0f) {
            this.wheelDrive.setType(WheelDrive.WheelDriveType.FWD);
        } else if (driveTraction == 100.0f) {
            this.wheelDrive.setType(WheelDrive.WheelDriveType.RWD);
        } else {
            this.wheelDrive.setType(WheelDrive.WheelDriveType.AWD);
        }
    }

    public void setTransmission(int gears) {
        this.transmission.setGears(gears);
    }

    public static class Header extends Table {
        private Cell<?> cellClass;
        private Image iconClass;
        private AdaptiveLabel labelClass;
        private AdaptiveLabel model;
        private final TextureAtlas atlas = SRGame.getInstance().getAtlasCommon();

        private Header() {
            DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
            AdaptiveLabel.AdaptiveLabelStyle styleModel = new AdaptiveLabel.AdaptiveLabelStyle();
            styleModel.font = fontTahoma;
            styleModel.fontColor = Color.WHITE;
            styleModel.fontSize = 40.0f;
            this.model = AdaptiveLabel.newInstance("", styleModel);
            this.model.setAlignment(8);
            this.model.setWrap(true);
            this.iconClass = new Image();
            this.iconClass.setScaling(Scaling.stretch);
            AdaptiveLabel.AdaptiveLabelStyle styleClass = new AdaptiveLabel.AdaptiveLabelStyle();
            styleClass.font = fontTahoma;
            styleClass.fontColor = Color.WHITE;
            styleClass.fontSize = 40.0f;
            this.labelClass = AdaptiveLabel.newInstance(styleClass);
            add(this.model).grow();
            this.cellClass = add().padLeft(8.0f).size(80.0f);
        }

        public static Header newInstance() {
            Header instance = new Header();
            return instance;
        }

        public void setModel(String model) {
            this.model.setText(model);
        }

        public void setClass(String clazz) {
            String key = clazz.toLowerCase();
            if (CarClasses.CLASSES_LARGE.containsKey(key)) {
                this.labelClass.setText("");
                this.iconClass.setRegion(this.atlas.findRegion(CarClasses.CLASSES_LARGE.get(key)));
                this.cellClass.setActor(this.iconClass);
            } else {
                this.labelClass.setText(clazz);
                this.iconClass.setDrawable(null);
                this.cellClass.setActor(this.labelClass);
            }
        }
    }

    public static class Transmission extends Table {
        private final TextureAtlas atlas;
        private AdaptiveLabel label;
        private TransmissionType type;
        private Image icon = new Image();

        public enum TransmissionType {
            MT_6("icon_transmission_mt6", "6");

            public String icon;
            public String label;

            TransmissionType(String icon, String label) {
                this.icon = icon;
                this.label = label;
            }
        }

        protected Transmission(TextureAtlas atlas, DistanceFieldFont font) {
            this.atlas = atlas;
            this.icon.setScaling(Scaling.fit);
            this.icon.setMinPref(true);
            AdaptiveLabel.AdaptiveLabelStyle style = new AdaptiveLabel.AdaptiveLabelStyle();
            style.font = font;
            style.fontColor = Color.WHITE;
            style.fontSize = 42.0f;
            this.label = AdaptiveLabel.newInstance(style);
            add(this.icon).padRight(16.0f);
            add(this.label);
        }

        public static Transmission newInstance(TextureAtlas atlas, DistanceFieldFont font) {
            Transmission instance = new Transmission(atlas, font);
            return instance;
        }

        public TransmissionType getType() {
            return this.type;
        }

        private void setType(TransmissionType type, int gears) {
            this.type = type;
            if (type != null) {
                this.icon.setRegion(this.atlas.findRegion(type.icon));
                this.label.setValue(gears);
            } else {
                this.icon.setDrawable(null);
                this.label.setEmptyText();
            }
        }

        public void setGears(int gears) {
            if (gears > 0) {
                setType(TransmissionType.MT_6, gears);
            } else {
                setType(null, 0);
            }
        }
    }
}
