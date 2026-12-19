package mobi.sr.logic.car;

import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.sr.common.errors.Error;
import mobi.sr.common.net.methods.Methods;
import mobi.sr.common.proto.compiled.Paint;
import mobi.sr.logic.car.paint.CmdProtoParser;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class CarController implements ICarController {
    static final /* synthetic */ boolean $assertionsDisabled;
    private final User parent;

    static {
        $assertionsDisabled = !CarController.class.desiredAssertionStatus();
    }

    public CarController(User parent) {
        this.parent = parent;
    }

    @Override // mobi.sr.logic.car.ICarController
    public void upgradeEngine(long carId, ACar.EngineUpgradeType upgradeType) throws GameException {
        checkCar(carId);
        ACar.EngineUpgrade upgrade = this.parent.getGarage().getCurrentCar().getEngineUpgrade(upgradeType);
        if (upgrade == null) {
            throw new GameException(Error.UPGRADE_NOT_FOUND);
        }
        if (!this.parent.getMoney().checkMoney(upgrade.getUpgradeCost())) {
            throw new GameException(Error.NOT_ENOUGHT_MONEY);
        }
        if (!upgrade.isMaxLevel()) {
            this.parent.getMoney().withdraw(upgrade.getUpgradeCost());
            upgrade.setLevel(upgrade.getLevel() + 1);
        }
        this.parent.getGarage().getCurrentCar().updateConfig();
        this.parent.getQuests().notifyQuests(this.parent, Methods.upgradeEngine.getId(), new Object[0]);
    }

    @Override // mobi.sr.logic.car.ICarController
    public List<CarUpgrade> installUpgrade(long carId, long upgradeId, UpgradeSlotType slot) throws GameException {
        if (!$assertionsDisabled && upgradeId <= 0) {
            throw new AssertionError();
        }
        UserCar car = checkCar(carId);
        if (!this.parent.getInventory().isHasUpgrade(upgradeId)) {
            throw new GameException(Error.UPGRADE_NOT_FOUND);
        }
        CarUpgrade upgradeToInstall = this.parent.getInventory().popUpgrade(upgradeId);
        if (!$assertionsDisabled && upgradeToInstall == null) {
            throw new AssertionError();
        }
        UpgradeSlot<?> upgradeSlot = car.getUpgradeSlot(slot);
        List<CarUpgrade> removedUpgrades = upgradeSlot.installUpgrade(upgradeToInstall, car);
        for (CarUpgrade removed : removedUpgrades) {
            this.parent.getInventory().putUpgrade(removed);
        }
        car.updateConfig();
        this.parent.getQuests().notifyQuests(this.parent, Methods.installUpgrade.getId(), new Object[0]);
        return removedUpgrades;
    }

    @Override // mobi.sr.logic.car.ICarController
    public List<CarUpgrade> uninstallUpgrade(long carId, UpgradeSlotType slot) throws GameException {
        UserCar car = checkCar(carId);
        UpgradeSlot<?> upgradeSlot = car.getUpgradeSlot(slot);
        List<CarUpgrade> removedUpgrades = upgradeSlot.uninstallUpgrade(car);
        for (CarUpgrade carUpgrade : removedUpgrades) {
            this.parent.getInventory().putUpgrade(carUpgrade);
        }
        car.updateConfig();
        this.parent.getQuests().notifyQuests(this.parent, Methods.uninstallUpgrade.getId(), new Object[0]);
        return removedUpgrades;
    }

    @Override // mobi.sr.logic.car.ICarController
    public void configUpgrade(long carId, long upgradeId, float value) throws GameException {
        if (!$assertionsDisabled && upgradeId <= 0) {
            throw new AssertionError();
        }
        UserCar car = checkCar(carId);
        CarUpgrade upgrade = car.getInstalledUpgradeById(upgradeId);
        if (upgrade == null) {
            throw new GameException(Error.UPGRADE_NOT_FOUND);
        }
        upgrade.setCurrent(value);
        car.getSetting().updateActiveSetting(car);
        car.updateConfig();
        this.parent.getQuests().notifyQuests(this.parent, Methods.configUpgrade.getId(), new Object[0]);
    }

    @Override // mobi.sr.logic.car.ICarController
    public void configUpgrades(long carId, float frontSpring, float frontSuspension, float rearSpring, float rearSuspension, float clirence) throws GameException {
        UserCar car = checkCar(carId);
        if (car.isCanConfigFrontSpring()) {
            car.getFrontSpringSlot().getUpgrade().setCurrent(frontSpring);
        }
        if (car.isCanConfigFrontSuspension()) {
            car.getFrontSuspensionSlot().getUpgrade().setCurrent(frontSuspension);
        }
        if (car.isCanConfigRearSpring()) {
            car.getRearSpringSlot().getUpgrade().setCurrent(rearSpring);
        }
        if (car.isCanConfigRearSuspension()) {
            car.getRearSuspensionSlot().getUpgrade().setCurrent(rearSuspension);
        }
        if (car.isCanConfigClirence()) {
            car.getPneumoSlot().getUpgrade().setCurrent(clirence);
        }
        car.getSetting().updateActiveSetting(car);
        car.updateConfig();
        this.parent.getQuests().notifyQuests(this.parent, Methods.configUpgrades.getId(), new Object[0]);
    }

    @Override // mobi.sr.logic.car.ICarController
    public void configTransmission(long carId, int gearSet, List<CarSettings.GearSetting> settings) throws GameException {
        UserCar car = checkCar(carId);
        car.getSetting().setupTransmissionSettings(settings, gearSet);
        car.updateConfig();
        this.parent.getQuests().notifyQuests(this.parent, Methods.configTransmission.getId(), new Object[0]);
    }

    @Override // mobi.sr.logic.car.ICarController
    public void paintCar(long carId, Paint.PaintCommandsProto commandsProto) throws GameException {
        UserCar car = checkCar(carId);
        CmdProtoParser.applyCommandsFromProto(commandsProto, car.getPaint());
        mobi.sr.logic.car.paint.Paint carPaint = car.getPaint();
        if (!this.parent.getMoney().checkMoney(carPaint.getWrapper().getTotalCost())) {
            carPaint.removeWrapper();
            throw new GameException(Error.NOT_ENOUGHT_MONEY);
        }
        carPaint.applyWrapperChanges();
        this.parent.getMoney().withdraw(carPaint.getWrapper().getTotalCost());
        this.parent.getQuests().notifyQuests(this.parent, Methods.paintCar.getId(), new Object[0]);
    }

    @Override // mobi.sr.logic.car.ICarController
    public void washCar(long carId) throws GameException {
        UserCar car = checkCar(carId);
        car.setDirtiness(0.0f);
        this.parent.getQuests().notifyQuests(this.parent, Methods.washCar.getId(), new Object[0]);
    }

    @Override // mobi.sr.logic.car.ICarController
    public void loadSetting(long carId, int settingId) throws GameException {
        UserCar car = checkCar(carId);
        car.getSetting().loadSetting(settingId, car);
        this.parent.getQuests().notifyQuests(this.parent, Methods.loadSetting.getId(), new Object[0]);
    }

    @Override // mobi.sr.logic.car.ICarController
    public void updateWheelPosition(long carId, float frontX, float frontY, float rearX, float rearY) throws GameException {
        UserCar car = checkCar(carId);
        car.setFrontWheelX(frontX);
        car.setFrontWheelY(frontY);
        car.setRearWheelX(rearX);
        car.setRearWheelY(rearY);
    }

    @Override // mobi.sr.logic.car.ICarController
    public void configMuffler(long carId, float offsetX, float offsetY) throws GameException {
        UserCar car = checkCar(carId);
        car.getSetting().setMufflerOffset(offsetX, offsetY);
    }

    @Override // mobi.sr.logic.car.ICarController
    public void configShiftLamps(long carId, int yellowZone, int greenZone, int redZone) throws GameException {
        UserCar car = checkCar(carId);
        car.getSetting().setupShiftLamp(yellowZone, greenZone, redZone);
        car.updateConfig();
    }

    public UserCar checkCar(long carId) throws GameException {
        if (carId <= 0) {
            throw new GameException(Error.INVALID_CAR_ID);
        }
        UserCar result = this.parent.getGarage().getCurrentCar();
        if (result == null || this.parent.getGarage().getCurrentCar().getId() != carId) {
            throw new GameException(Error.INVALID_CAR);
        }
        return result;
    }
}
