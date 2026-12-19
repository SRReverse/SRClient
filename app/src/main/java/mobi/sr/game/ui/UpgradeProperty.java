package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Array;
import java.util.Arrays;
import java.util.List;
import mobi.square.common.util.SquareUtils;
import mobi.sr.game.SRGame;
import mobi.sr.game.SRKeymap;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.logic.car.base.BaseBrake;
import mobi.sr.logic.car.base.BaseBrakePad;
import mobi.sr.logic.car.base.BaseCamshaft;
import mobi.sr.logic.car.base.BaseDifferential;
import mobi.sr.logic.car.base.BaseDisk;
import mobi.sr.logic.car.base.BaseECU;
import mobi.sr.logic.car.base.BaseExhaust;
import mobi.sr.logic.car.base.BaseIntake;
import mobi.sr.logic.car.base.BasePneumo;
import mobi.sr.logic.car.base.BaseSpring;
import mobi.sr.logic.car.base.BaseSuspension;
import mobi.sr.logic.car.base.BaseTires;
import mobi.sr.logic.car.base.BaseTransmission;
import mobi.sr.logic.car.base.BaseTurbo1;
import mobi.sr.logic.car.base.BaseTurbo2;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeType;
import mobi.sr.logic.money.Money;
import org.apache.commons.lang3.StringUtils;

/* JADX INFO: loaded from: classes3.dex */
public class UpgradeProperty extends Table {
    private Cell<Table> cellTableDifference;
    private Cell<Table> cellTableValue;
    private Object difference;
    private AdaptiveLabel labelName;
    private AdaptiveLabel.AdaptiveLabelStyle styleDifferenceBetter;
    private AdaptiveLabel.AdaptiveLabelStyle styleDifferenceWorse;
    private AdaptiveLabel.AdaptiveLabelStyle styleName;
    private AdaptiveLabel.AdaptiveLabelStyle styleValue;
    private Table tableDifference;
    private Table tableValue;
    private PropertyType type;
    private Object value;

    public UpgradeProperty(PropertyType type, Object value) {
        this(type, value, null);
    }

    public UpgradeProperty(PropertyType type, Object value, Object difference) {
        if (type == null) {
            throw new IllegalArgumentException("type cannot be null");
        }
        init();
        setValue(type, value, difference);
    }

    private void init() {
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        this.styleName = new AdaptiveLabel.AdaptiveLabelStyle();
        this.styleName.font = fontTahoma;
        this.styleName.fontColor = Color.WHITE;
        this.styleName.fontSize = 32.0f;
        this.styleValue = new AdaptiveLabel.AdaptiveLabelStyle();
        this.styleValue.font = fontTahoma;
        this.styleValue.fontColor = new Color(-2916609);
        this.styleValue.fontSize = 32.0f;
        this.styleDifferenceBetter = new AdaptiveLabel.AdaptiveLabelStyle();
        this.styleDifferenceBetter.font = fontTahoma;
        this.styleDifferenceBetter.fontColor = new Color(117375231);
        this.styleDifferenceBetter.fontSize = 32.0f;
        this.styleDifferenceWorse = new AdaptiveLabel.AdaptiveLabelStyle();
        this.styleDifferenceWorse.font = fontTahoma;
        this.styleDifferenceWorse.fontColor = new Color(-16318209);
        this.styleDifferenceWorse.fontSize = 32.0f;
        defaults().padLeft(4.0f).padRight(4.0f);
        this.labelName = AdaptiveLabel.newInstance("", this.styleName);
        add(this.labelName).padLeft(0.0f);
        add().growX();
        this.tableValue = new Table();
        this.tableValue.left();
        this.cellTableValue = add(this.tableValue).minWidth(150.0f);
        this.tableDifference = new Table();
        this.tableDifference.left();
        this.cellTableDifference = add(this.tableDifference);
    }

    public void setEmpty() {
        this.type = null;
        this.value = null;
        this.difference = null;
        updateWidget();
    }

    public void setValue(PropertyType type, Object value) {
        setValue(type, value, null);
    }

    public void setValue(PropertyType type, Object value, Object difference) {
        if (type == null) {
            throw new IllegalArgumentException("type cannot be null");
        }
        this.type = type;
        this.value = value;
        this.difference = difference;
        updateWidget();
    }

    public void setDifference(Object difference) {
        if (!SquareUtils.equalsWithNulls(this.difference, difference)) {
            this.difference = difference;
            updateWidget();
        }
    }

    private void updateWidget() {
        int differenceGears;
        PropertyType type = this.type;
        Object value = this.value;
        Object difference = this.difference;
        if (type == null) {
            this.labelName.setEmptyText();
            return;
        }
        this.labelName.setText(SRGame.getInstance().getString(type.name, new Object[0]));
        this.tableValue.clear();
        this.tableDifference.clear();
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        if (type == PropertyType.PRICE) {
            Money money = (Money) value;
            Image icon1 = new Image(atlasCommon.findRegion(type.icon.concat("_money")));
            Image icon2 = new Image(atlasCommon.findRegion(type.icon.concat("_dollar")));
            Image icon3 = new Image(atlasCommon.findRegion(type.icon.concat("_tournament_points")));
            AdaptiveLabel labelValue1 = AdaptiveLabel.newInstance(this.styleValue);
            AdaptiveLabel labelValue2 = AdaptiveLabel.newInstance(this.styleValue);
            AdaptiveLabel labelValue3 = AdaptiveLabel.newInstance(this.styleValue);
            labelValue1.setValueFormat(money.getMoney());
            labelValue2.setValueFormat(money.getGold());
            labelValue3.setValueFormat(money.getTournamentPoints());
            if (money.getMoney() > 0) {
                this.tableValue.add(icon1).padRight(12.0f);
                this.tableValue.add(labelValue1).padRight(money.getGold() > 0 ? 12.0f : 0.0f);
            }
            if (money.getGold() > 0) {
                this.tableValue.add(icon2).padRight(12.0f);
                this.tableValue.add(labelValue2);
            }
            if (money.getTournamentPoints() > 0) {
                this.tableValue.add(icon3).padRight(12.0f);
                this.tableValue.add(labelValue3);
                return;
            }
            return;
        }
        String textValue = "";
        boolean hasDifference = false;
        boolean better = false;
        String textDifference = "";
        if (value == null) {
            textValue = "null";
        } else {
            switch (type) {
                case TYPE:
                    textValue = ((UpgradeType) value).name();
                    break;
                case ID:
                case PACKED:
                case BASE_ID:
                case ICON:
                    textValue = value.toString();
                    break;
                case WEIGHT_PERCENT:
                case WEIGHT_PERCENT_DELTA:
                    float weightPercent = ((Float) value).floatValue();
                    textValue = SRUtils.formatFloat3(weightPercent) + "%";
                    if (weightPercent > 0.0f) {
                        textValue = SRKeymap.Keystroke.DIVIDER + textValue;
                    }
                    if (difference != null) {
                        float differenceWeightPercent = ((Float) difference).floatValue();
                        if (differenceWeightPercent != weightPercent) {
                            hasDifference = true;
                            float dv = weightPercent - differenceWeightPercent;
                            if (dv <= 0.0f) {
                                better = true;
                                textDifference = SRUtils.formatFloat3(dv) + "%";
                            } else {
                                better = false;
                                textDifference = SRKeymap.Keystroke.DIVIDER + SRUtils.formatFloat3(dv) + "%";
                            }
                        }
                    }
                    break;
                case CONTROL:
                    float control = ((Float) value).floatValue();
                    textValue = SRUtils.formatFloat2(control);
                    if (control > 0.0f) {
                        textValue = SRKeymap.Keystroke.DIVIDER + textValue;
                    }
                    if (difference != null) {
                        float differenceControl = ((Float) difference).floatValue();
                        if (differenceControl != control) {
                            hasDifference = true;
                            float dv2 = control - differenceControl;
                            if (dv2 >= 0.0f) {
                                better = true;
                                textDifference = SRKeymap.Keystroke.DIVIDER + SRUtils.formatFloat2(dv2);
                            } else {
                                better = false;
                                textDifference = SRUtils.formatFloat2(dv2);
                            }
                        }
                    }
                    break;
                case GEARS:
                    int gears = ((Integer) value).intValue();
                    textValue = String.valueOf(gears);
                    if (difference != null && (differenceGears = ((Integer) difference).intValue()) != gears) {
                        hasDifference = true;
                        int dv3 = gears - differenceGears;
                        if (dv3 > 0) {
                            better = true;
                            textDifference = SRKeymap.Keystroke.DIVIDER + dv3;
                        } else {
                            better = false;
                            textDifference = String.valueOf(dv3);
                        }
                    }
                    break;
                case BRAKE_RADIUS_MM:
                case BRAKE_PAD_COEFFICIENT:
                case RIGIDNESS:
                case DUMPING:
                case ROAD_GRIP:
                case HP_ADD:
                    float floatValue1 = ((Float) value).floatValue();
                    textValue = SRUtils.formatFloat1(floatValue1);
                    if (difference != null) {
                        float differenceFloatValue1 = ((Float) difference).floatValue();
                        if (differenceFloatValue1 != floatValue1) {
                            hasDifference = true;
                            float dv4 = floatValue1 - differenceFloatValue1;
                            if (dv4 >= 0.0f) {
                                better = true;
                                textDifference = SRKeymap.Keystroke.DIVIDER + SRUtils.formatFloat1(dv4);
                            } else {
                                better = false;
                                textDifference = SRUtils.formatFloat1(dv4);
                            }
                        }
                    }
                    break;
                case PSI_ADD:
                    float floatValue2 = ((Float) value).floatValue();
                    textValue = SRUtils.formatFloat1(floatValue2);
                    if (difference != null) {
                        float differenceFloatValue2 = ((Float) difference).floatValue();
                        if (differenceFloatValue2 != floatValue2) {
                            hasDifference = true;
                            float dv5 = floatValue2 - differenceFloatValue2;
                            if (dv5 >= 0.0f) {
                                better = true;
                                textDifference = SRKeymap.Keystroke.DIVIDER + SRUtils.formatFloat1(dv5);
                            } else {
                                better = false;
                                textDifference = SRUtils.formatFloat1(dv5);
                            }
                        }
                    }
                    break;
                case PSI_MULTIPLER:
                    float floatValue3 = ((Float) value).floatValue();
                    textValue = SRUtils.formatFloat2(floatValue3);
                    if (difference != null) {
                        float differenceFloatValue3 = ((Float) difference).floatValue();
                        if (differenceFloatValue3 != floatValue3) {
                            hasDifference = true;
                            float dv6 = floatValue3 - differenceFloatValue3;
                            if (dv6 >= 0.0f) {
                                better = true;
                                textDifference = SRKeymap.Keystroke.DIVIDER + SRUtils.formatFloat3(dv6);
                            } else {
                                better = false;
                                textDifference = SRUtils.formatFloat3(dv6);
                            }
                        }
                    }
                    break;
                case TORQUE_ADD:
                    float floatValue4 = ((Float) value).floatValue();
                    textValue = SRUtils.formatFloat2(floatValue4);
                    if (difference != null) {
                        float differenceFloatValue4 = ((Float) difference).floatValue();
                        if (differenceFloatValue4 != floatValue4) {
                            hasDifference = true;
                            float dv7 = floatValue4 - differenceFloatValue4;
                            if (dv7 >= 0.0f) {
                                better = true;
                                textDifference = SRKeymap.Keystroke.DIVIDER + SRUtils.formatFloat3(dv7);
                            } else {
                                better = false;
                                textDifference = SRUtils.formatFloat3(dv7);
                            }
                        }
                    }
                    break;
                case MAX_RPM:
                    float floatValue5 = ((Float) value).floatValue();
                    textValue = SRUtils.formatFloat0(floatValue5);
                    if (difference != null) {
                        float differenceFloatValue5 = ((Float) difference).floatValue();
                        if (differenceFloatValue5 != floatValue5) {
                            hasDifference = true;
                            float dv8 = floatValue5 - differenceFloatValue5;
                            if (dv8 >= 0.0f) {
                                better = true;
                                textDifference = SRKeymap.Keystroke.DIVIDER + SRUtils.formatFloat0(dv8);
                            } else {
                                better = false;
                                textDifference = SRUtils.formatFloat0(dv8);
                            }
                        }
                    }
                    break;
                case TURBO_START_RPM:
                    float floatValue6 = ((Float) value).floatValue();
                    textValue = SRUtils.formatFloat0(floatValue6);
                    if (floatValue6 > 0.0f) {
                        textValue = SRKeymap.Keystroke.DIVIDER + SRUtils.formatFloat0(floatValue6);
                    }
                    if (difference != null) {
                        float differenceFloatValue6 = ((Float) difference).floatValue();
                        if (differenceFloatValue6 != floatValue6) {
                            hasDifference = true;
                            float dv9 = floatValue6 - differenceFloatValue6;
                            if (dv9 >= 0.0f) {
                                better = false;
                                textDifference = SRKeymap.Keystroke.DIVIDER + SRUtils.formatFloat0(dv9);
                            } else {
                                better = true;
                                textDifference = SRUtils.formatFloat0(dv9);
                            }
                        }
                    }
                    break;
                case DISK_RADIUS_INCH:
                case TIRES_RADIUS_INCH:
                case CLEARANCE:
                case MAIN_GEAR:
                    textValue = SRUtils.formatFloat1(((Float) value).floatValue());
                    break;
                case GEARS_LIST:
                    textValue = String.valueOf(value);
                    break;
                case SHIFT_SPEED:
                    float floatValue7 = ((Float) value).floatValue();
                    textValue = SRUtils.formatFloat3(floatValue7);
                    if (difference != null) {
                        float differenceFloatValue7 = ((Float) difference).floatValue();
                        if (differenceFloatValue7 != floatValue7) {
                            hasDifference = true;
                            float dv10 = floatValue7 - differenceFloatValue7;
                            if (dv10 <= 0.0f) {
                                better = true;
                                textDifference = SRUtils.formatFloat3(dv10);
                            } else {
                                better = false;
                                textDifference = SRKeymap.Keystroke.DIVIDER + SRUtils.formatFloat3(dv10);
                            }
                        }
                    }
                    break;
                case DIFFERENTIAL_REAR:
                    float driveTractionRear = ((Float) value).floatValue();
                    textValue = SRUtils.formatFloat1(driveTractionRear) + "%";
                    break;
                case DIFFERENTIAL_FRONT:
                    float driveTractionFront = 100.0f - ((Float) value).floatValue();
                    textValue = SRUtils.formatFloat1(driveTractionFront) + "%";
                    break;
                case SIZE:
                    List<?> tiresList = (List) value;
                    float tiresWidth = ((Float) tiresList.get(0)).floatValue();
                    float tiresSide = ((Float) tiresList.get(1)).floatValue();
                    textValue = String.format("(%s/%s)", SRUtils.formatFloat1(tiresWidth), SRUtils.formatFloat1(tiresSide));
                    break;
                case SETTING:
                    List<?> settingList = (List) value;
                    float settingMin = ((Float) settingList.get(0)).floatValue();
                    float settingMax = ((Float) settingList.get(1)).floatValue();
                    textValue = String.format("%s %s %s %s", SRGame.getInstance().getString("L_PROPERTY_FROM", new Object[0]), SRUtils.formatFloat2(settingMin), SRGame.getInstance().getString("L_PROPERTY_TO", new Object[0]), SRUtils.formatFloat2(settingMax));
                    break;
                case CAR_CLASSES:
                    List<?> classesList = (List) value;
                    for (Object o : classesList) {
                        textValue = textValue.concat((String) o).concat(StringUtils.SPACE);
                    }
                    break;
                case TORQUE_DELTA_LIST:
                    List<?> list = (List) value;
                    for (Object o2 : list) {
                        BaseExhaust.ExhaustPoint point = (BaseExhaust.ExhaustPoint) BaseExhaust.ExhaustPoint.class.cast(o2);
                        textValue = textValue.concat(point.toString()).concat(StringUtils.SPACE);
                    }
                    break;
                case CAMSHAFT_DELTA_LIST:
                case ANTI_LAG:
                case FUEL_CONFIG:
                    textValue = "";
                    break;
            }
        }
        Image icon = null;
        if (type.icon != null && !type.icon.isEmpty()) {
            icon = new Image(atlasCommon.findRegion(type.icon));
        }
        String unit = SRGame.getInstance().getString(type.unit, new Object[0]);
        AdaptiveLabel labelValue = AdaptiveLabel.newInstance(this.styleValue);
        if (!unit.isEmpty()) {
            labelValue.setFormatText("%s %s", textValue, unit);
        } else {
            labelValue.setText(textValue);
        }
        if (icon != null) {
            this.tableValue.add(icon).padRight(12.0f);
        }
        this.tableValue.add(labelValue);
        if (hasDifference) {
            Image iconDifference = new Image();
            iconDifference.setRegion(atlasCommon.findRegion(better ? "property_value_better" : "property_value_worse"));
            AdaptiveLabel labelDifference = AdaptiveLabel.newInstance(textDifference, better ? this.styleDifferenceBetter : this.styleDifferenceWorse);
            this.tableDifference.add(iconDifference).padRight(12.0f);
            this.tableDifference.add(labelDifference);
        }
    }

    public static UpgradeProperty newInstance(PropertyType type, Object value, Object difference) {
        UpgradeProperty instance = new UpgradeProperty(type, value, difference);
        return instance;
    }

    public static UpgradeProperty newInstance(PropertyType type, Object value) {
        return newInstance(type, value, null);
    }

    public Cell<Table> getCellTableValue() {
        return this.cellTableValue;
    }

    public Table getTableValue() {
        return this.tableValue;
    }

    public Cell<Table> getCellTableDifference() {
        return this.cellTableDifference;
    }

    public Table getTableDifference() {
        return this.tableDifference;
    }

    public static Array<UpgradeProperty> getProperties(Upgrade upgrade, boolean addPrice, boolean sellPrice) {
        return getProperties(null, upgrade, null, addPrice, sellPrice);
    }

    public static Array<UpgradeProperty> getProperties(CarUpgrade carUpgrade, boolean addPrice, boolean sellPrice) {
        if (carUpgrade == null) {
            return null;
        }
        return getProperties(carUpgrade, carUpgrade.getBaseUpgrade(), null, addPrice, sellPrice);
    }

    public static Array<UpgradeProperty> getProperties(Upgrade upgrade, Upgrade difference, boolean addPrice, boolean sellPrice) {
        return getProperties(null, upgrade, difference, addPrice, sellPrice);
    }

    public static Array<UpgradeProperty> getProperties(CarUpgrade carUpgrade, Upgrade difference, boolean addPrice, boolean sellPrice) {
        if (carUpgrade == null) {
            return null;
        }
        return getProperties(carUpgrade, carUpgrade.getBaseUpgrade(), difference, addPrice, sellPrice);
    }

    private static Array<UpgradeProperty> getProperties(CarUpgrade carUpgrade, Upgrade upgrade, Upgrade difference, boolean addPrice, boolean sellPrice) {
        if (upgrade == null) {
            return null;
        }
        if (difference != null && upgrade.getType() != difference.getType()) {
            throw new IllegalArgumentException("upgrade and difference have a different types");
        }
        Array<UpgradeProperty> properties = new Array<>();
        if (addPrice) {
            if (sellPrice) {
                properties.add(newInstance(PropertyType.PRICE, upgrade.getSellPrice()));
            } else {
                properties.add(newInstance(PropertyType.PRICE, upgrade.getPrice()));
            }
        }
        if (upgrade.getWeight() != 0.0f) {
            if (difference != null) {
                properties.add(newInstance(PropertyType.WEIGHT_PERCENT, Float.valueOf(upgrade.getWeight()), Float.valueOf(difference.getWeight())));
            } else {
                properties.add(newInstance(PropertyType.WEIGHT_PERCENT, Float.valueOf(upgrade.getWeight())));
            }
        }
        if (upgrade.getControl() != 0.0f) {
            if (difference != null) {
                properties.add(newInstance(PropertyType.CONTROL, Float.valueOf(upgrade.getControl()), Float.valueOf(difference.getControl())));
            } else {
                properties.add(newInstance(PropertyType.CONTROL, Float.valueOf(upgrade.getControl())));
            }
        }
        switch (upgrade.getType()) {
            case BRAKE:
                BaseBrake brake = (BaseBrake) upgrade;
                BaseBrake differenceBrake = (BaseBrake) difference;
                if (differenceBrake != null) {
                    properties.add(newInstance(PropertyType.BRAKE_RADIUS_MM, Float.valueOf(brake.getRadius()), Float.valueOf(differenceBrake.getRadius())));
                } else {
                    properties.add(newInstance(PropertyType.BRAKE_RADIUS_MM, Float.valueOf(brake.getRadius())));
                }
                break;
            case BRAKE_PAD:
                BaseBrakePad brakePad = (BaseBrakePad) upgrade;
                BaseBrakePad differenceBrakePad = (BaseBrakePad) difference;
                if (differenceBrakePad != null) {
                    properties.add(newInstance(PropertyType.BRAKE_PAD_COEFFICIENT, Float.valueOf(brakePad.getCoefficient()), Float.valueOf(differenceBrakePad.getCoefficient())));
                } else {
                    properties.add(newInstance(PropertyType.BRAKE_PAD_COEFFICIENT, Float.valueOf(brakePad.getCoefficient())));
                }
                break;
            case DISK:
                BaseDisk disk = (BaseDisk) upgrade;
                properties.add(newInstance(PropertyType.DISK_RADIUS_INCH, Float.valueOf(disk.getRadius())));
                break;
            case PNEUMATIC_SUSPENSION:
                BasePneumo pneumo = (BasePneumo) upgrade;
                properties.add(newInstance(PropertyType.CLEARANCE, Float.valueOf(pneumo.getClirence())));
                break;
            case SPRING:
                BaseSpring spring = (BaseSpring) upgrade;
                BaseSpring differenceSpring = (BaseSpring) difference;
                if (differenceSpring != null) {
                    properties.add(newInstance(PropertyType.RIGIDNESS, Float.valueOf(spring.getFrequency()), Float.valueOf(differenceSpring.getFrequency())));
                } else {
                    properties.add(newInstance(PropertyType.RIGIDNESS, Float.valueOf(spring.getFrequency())));
                }
                break;
            case SUSPENSION:
                BaseSuspension suspension = (BaseSuspension) upgrade;
                BaseSuspension differenceSuspension = (BaseSuspension) difference;
                if (differenceSuspension != null) {
                    properties.add(newInstance(PropertyType.DUMPING, Float.valueOf(suspension.getDamping()), Float.valueOf(differenceSuspension.getDamping())));
                } else {
                    properties.add(newInstance(PropertyType.DUMPING, Float.valueOf(suspension.getDamping())));
                }
                break;
            case TIRES:
                BaseTires tires = (BaseTires) upgrade;
                BaseTires differenceTires = (BaseTires) difference;
                properties.add(newInstance(PropertyType.TIRES_RADIUS_INCH, Float.valueOf(tires.getRadius())));
                properties.add(newInstance(PropertyType.SIZE, Arrays.asList(Float.valueOf(tires.getWidth()), Float.valueOf(tires.getSide()))));
                if (differenceTires != null) {
                    properties.add(newInstance(PropertyType.ROAD_GRIP, Float.valueOf(tires.getFriction()), Float.valueOf(differenceTires.getFriction())));
                } else {
                    properties.add(newInstance(PropertyType.ROAD_GRIP, Float.valueOf(tires.getFriction())));
                }
                break;
            case TRANSMISSION:
                BaseTransmission transmission = (BaseTransmission) upgrade;
                BaseTransmission differenceTransmission = (BaseTransmission) difference;
                if (differenceTransmission != null) {
                    properties.add(newInstance(PropertyType.GEARS, Integer.valueOf(transmission.getGearsCount()), Integer.valueOf(differenceTransmission.getGearsCount())));
                } else {
                    properties.add(newInstance(PropertyType.GEARS, Integer.valueOf(transmission.getGearsCount())));
                }
                properties.add(newInstance(PropertyType.MAIN_GEAR, Float.valueOf(transmission.getMainGear())));
                if (differenceTransmission != null) {
                    properties.add(newInstance(PropertyType.SHIFT_SPEED, Float.valueOf(transmission.getShiftSpeed()), Float.valueOf(differenceTransmission.getShiftSpeed())));
                } else {
                    properties.add(newInstance(PropertyType.SHIFT_SPEED, Float.valueOf(transmission.getShiftSpeed())));
                }
                break;
            case DIFFERENTIAL:
                BaseDifferential differential = (BaseDifferential) upgrade;
                if (differential.isDriveChange()) {
                    properties.add(newInstance(PropertyType.DIFFERENTIAL_REAR, Float.valueOf(differential.getDriveTraction())));
                    properties.add(newInstance(PropertyType.DIFFERENTIAL_FRONT, Float.valueOf(differential.getDriveTraction())));
                }
                if (!differential.getClasses().isEmpty()) {
                    properties.add(newInstance(PropertyType.CAR_CLASSES, differential.getClasses()));
                }
                break;
            case CAMSHAFTS:
                BaseCamshaft camshaft = (BaseCamshaft) upgrade;
                BaseCamshaft differenceCamshaft = (BaseCamshaft) difference;
                if (differenceCamshaft != null) {
                    if (camshaft.getRpm() != 0.0f || differenceCamshaft.getRpm() != 0.0f) {
                        properties.add(newInstance(PropertyType.MAX_RPM, Float.valueOf(camshaft.getRpm()), Float.valueOf(differenceCamshaft.getRpm())));
                    }
                } else if (camshaft.getRpm() != 0.0f) {
                    properties.add(newInstance(PropertyType.MAX_RPM, Float.valueOf(camshaft.getRpm())));
                }
                if (!camshaft.getClasses().isEmpty()) {
                    properties.add(newInstance(PropertyType.CAR_CLASSES, camshaft.getClasses()));
                }
                break;
            case ECU:
                BaseECU ecu = (BaseECU) upgrade;
                BaseECU differenceEcu = (BaseECU) difference;
                if (differenceEcu != null) {
                    properties.add(newInstance(PropertyType.MAX_RPM, Float.valueOf(ecu.getRpm()), Float.valueOf(differenceEcu.getRpm())));
                } else {
                    properties.add(newInstance(PropertyType.MAX_RPM, Float.valueOf(ecu.getRpm())));
                }
                if (ecu.isAntilag()) {
                    properties.add(newInstance(PropertyType.ANTI_LAG, ""));
                }
                if (ecu.isFuelConfig()) {
                    properties.add(newInstance(PropertyType.FUEL_CONFIG, ""));
                }
                if (!ecu.getClasses().isEmpty()) {
                    properties.add(newInstance(PropertyType.CAR_CLASSES, ecu.getClasses()));
                }
                break;
            case TURBO_1:
                BaseTurbo1 turbo1 = (BaseTurbo1) upgrade;
                BaseTurbo1 differenceTurbo1 = (BaseTurbo1) difference;
                if (differenceTurbo1 != null) {
                    properties.add(newInstance(PropertyType.PSI_ADD, Float.valueOf(turbo1.getPsi()), Float.valueOf(differenceTurbo1.getPsi())));
                    properties.add(newInstance(PropertyType.TURBO_START_RPM, Float.valueOf(turbo1.getStartRpm()), Float.valueOf(differenceTurbo1.getStartRpm())));
                } else {
                    properties.add(newInstance(PropertyType.PSI_ADD, Float.valueOf(turbo1.getPsi())));
                    properties.add(newInstance(PropertyType.TURBO_START_RPM, Float.valueOf(turbo1.getStartRpm())));
                }
                break;
            case TURBO_2:
                BaseTurbo2 turbo2 = (BaseTurbo2) upgrade;
                BaseTurbo2 differenceTurbo2 = (BaseTurbo2) difference;
                if (differenceTurbo2 != null) {
                    properties.add(newInstance(PropertyType.PSI_ADD, Float.valueOf(turbo2.getPsi()), Float.valueOf(differenceTurbo2.getPsi())));
                    properties.add(newInstance(PropertyType.TURBO_START_RPM, Float.valueOf(turbo2.getStartRpm()), Float.valueOf(differenceTurbo2.getStartRpm())));
                } else {
                    properties.add(newInstance(PropertyType.PSI_ADD, Float.valueOf(turbo2.getPsi())));
                    properties.add(newInstance(PropertyType.TURBO_START_RPM, Float.valueOf(turbo2.getStartRpm())));
                }
                break;
            case AIR_FILTER:
            case INTERCOOLER:
            case PIPES:
            case INTAKE_MAINFOLD:
            case WESTGATE:
                BaseIntake intake = (BaseIntake) upgrade;
                BaseIntake intakeDifference = (BaseIntake) difference;
                if (intakeDifference != null) {
                    if (intake.getBoostMultipler() != 0.0f || intakeDifference.getBoostMultipler() != 0.0f) {
                        properties.add(newInstance(PropertyType.PSI_MULTIPLER, Float.valueOf(intake.getBoostMultipler()), Float.valueOf(intakeDifference.getBoostMultipler())));
                    }
                    if (intake.getStartRpm() != 0.0f || intakeDifference.getStartRpm() != 0.0f) {
                        properties.add(newInstance(PropertyType.TURBO_START_RPM, Float.valueOf(intake.getStartRpm()), Float.valueOf(intakeDifference.getStartRpm())));
                    }
                } else {
                    if (intake.getBoostMultipler() != 0.0f) {
                        properties.add(newInstance(PropertyType.PSI_MULTIPLER, Float.valueOf(intake.getBoostMultipler())));
                    }
                    if (intake.getStartRpm() != 0.0f) {
                        properties.add(newInstance(PropertyType.TURBO_START_RPM, Float.valueOf(intake.getStartRpm())));
                    }
                }
                if (!intake.getClasses().isEmpty()) {
                    properties.add(newInstance(PropertyType.CAR_CLASSES, intake.getClasses()));
                }
                break;
            case EXHAUST_MAINFOLD:
            case EXHAUST_OUTLET:
            case EXHAUST_MUFFLER:
                BaseExhaust exhaust = (BaseExhaust) upgrade;
                BaseExhaust exhaustDifference = (BaseExhaust) difference;
                if (exhaustDifference != null) {
                    properties.add(newInstance(PropertyType.TORQUE_ADD, Float.valueOf(exhaust.getTorque()), Float.valueOf(exhaustDifference.getTorque())));
                } else {
                    properties.add(newInstance(PropertyType.TORQUE_ADD, Float.valueOf(exhaust.getTorque())));
                }
                if (!exhaust.getClasses().isEmpty()) {
                    properties.add(newInstance(PropertyType.CAR_CLASSES, exhaust.getClasses()));
                }
                break;
        }
        if (upgrade.getMin() < upgrade.getMax()) {
            properties.add(newInstance(PropertyType.SETTING, Arrays.asList(Float.valueOf(upgrade.getMin()), Float.valueOf(upgrade.getMax()))));
        }
        float maxWidthValue = 0.0f;
        float maxWidthDifference = 0.0f;
        for (UpgradeProperty property : properties) {
            maxWidthValue = Math.max(maxWidthValue, property.getTableValue().getPrefWidth());
            maxWidthDifference = Math.max(maxWidthDifference, property.getTableDifference().getPrefWidth());
        }
        for (UpgradeProperty property2 : properties) {
            property2.getCellTableValue().width(maxWidthValue);
            property2.getCellTableDifference().width(maxWidthDifference);
        }
        return properties;
    }
}
