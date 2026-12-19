package mobi.sr.logic.car.upgrades;

import mobi.sr.logic.database.BrakeDatabase;
import mobi.sr.logic.database.BrakePadDatabase;
import mobi.sr.logic.database.CamshaftDatabase;
import mobi.sr.logic.database.DifferentialDatabase;
import mobi.sr.logic.database.DiskDatabase;
import mobi.sr.logic.database.EcuDatabase;
import mobi.sr.logic.database.EngineDatabase;
import mobi.sr.logic.database.ExhaustDatabase;
import mobi.sr.logic.database.IntakeDatabase;
import mobi.sr.logic.database.PartDatabase;
import mobi.sr.logic.database.PneumoDatabase;
import mobi.sr.logic.database.SpringDatabase;
import mobi.sr.logic.database.SuspensionDatabase;
import mobi.sr.logic.database.TimingGearDatabase;
import mobi.sr.logic.database.TiresDatabase;
import mobi.sr.logic.database.TransmissionDatabase;
import mobi.sr.logic.database.TuningDatabase;
import mobi.sr.logic.database.Turbo1Database;
import mobi.sr.logic.database.Turbo2Database;

/* JADX INFO: loaded from: classes3.dex */
public class UpgradeFactory {
    public static Upgrade createUpgrade(int baseId, UpgradeType type) {
        switch (type) {
            case HOOD_PART:
            case TRUNK_PART:
            case ROOF_PART:
            case WHEEL_PART:
            case FRAME_PART:
                return PartDatabase.get(baseId);
            case FRONT_BUMPER:
            case REAR_BUMPER:
            case CENTER_BUMPER:
            case SPOILER:
            case HEADLIGHT:
            case NEON:
            case NEON_DISK:
                return TuningDatabase.get(baseId);
            case SPRING:
                return SpringDatabase.get(baseId);
            case SUSPENSION:
                return SuspensionDatabase.get(baseId);
            case DISK:
                return DiskDatabase.get(baseId);
            case TIRES:
                return TiresDatabase.get(baseId);
            case BRAKE:
                return BrakeDatabase.get(baseId);
            case BRAKE_PAD:
                return BrakePadDatabase.get(baseId);
            case PNEUMATIC_SUSPENSION:
                return PneumoDatabase.get(baseId);
            case TURBO_1:
                return Turbo1Database.get(baseId);
            case TURBO_2:
                return Turbo2Database.get(baseId);
            case TRANSMISSION:
                return TransmissionDatabase.get(baseId);
            case DIFFERENTIAL:
                return DifferentialDatabase.get(baseId);
            case ENGINE:
                return EngineDatabase.get(baseId);
            case AIR_FILTER:
            case INTERCOOLER:
            case PIPES:
            case INTAKE_MAINFOLD:
            case WESTGATE:
                return IntakeDatabase.get(baseId);
            case EXHAUST_MAINFOLD:
            case EXHAUST_OUTLET:
            case EXHAUST_MUFFLER:
                return ExhaustDatabase.get(baseId);
            case TIMING_GEAR:
                return TimingGearDatabase.get(baseId);
            case CAMSHAFTS:
                return CamshaftDatabase.get(baseId);
            case ECU:
                return EcuDatabase.get(baseId);
            default:
                throw new IllegalArgumentException("Деталь с типом " + type + " не определена в фабрике!");
        }
    }

    public static boolean isUpgradeExist(int baseId, UpgradeType type) {
        if (type == UpgradeType.NONE) {
            return false;
        }
        Upgrade upgrade = createUpgrade(baseId, type);
        return upgrade != null;
    }
}
