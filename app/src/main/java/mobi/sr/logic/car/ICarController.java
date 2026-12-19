package mobi.sr.logic.car;

import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.sr.common.proto.compiled.Paint;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;

/* JADX INFO: loaded from: classes3.dex */
public interface ICarController {
    void configMuffler(long j, float f, float f2) throws GameException;

    void configShiftLamps(long j, int i, int i2, int i3) throws GameException;

    void configTransmission(long j, int i, List<CarSettings.GearSetting> list) throws GameException;

    void configUpgrade(long j, long j2, float f) throws GameException;

    void configUpgrades(long j, float f, float f2, float f3, float f4, float f5) throws GameException;

    List<CarUpgrade> installUpgrade(long j, long j2, UpgradeSlotType upgradeSlotType) throws GameException;

    void loadSetting(long j, int i) throws GameException;

    void paintCar(long j, Paint.PaintCommandsProto paintCommandsProto) throws GameException;

    List<CarUpgrade> uninstallUpgrade(long j, UpgradeSlotType upgradeSlotType) throws GameException;

    void updateWheelPosition(long j, float f, float f2, float f3, float f4) throws GameException;

    void upgradeEngine(long j, ACar.EngineUpgradeType engineUpgradeType) throws GameException;

    void washCar(long j) throws GameException;
}
