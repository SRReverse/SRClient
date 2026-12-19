package mobi.sr.logic.car.upgrades;

/* JADX INFO: loaded from: classes3.dex */
public enum UpgradeType {
    NONE(0),
    HOOD_PART(1),
    TRUNK_PART(2),
    ROOF_PART(3),
    WHEEL_PART(4),
    FRAME_PART(5),
    FRONT_BUMPER(6),
    REAR_BUMPER(7),
    CENTER_BUMPER(8),
    SPOILER(9),
    HEADLIGHT(10),
    NEON(11),
    NEON_DISK(12),
    SPRING(13),
    SUSPENSION(14),
    DISK(15),
    TIRES(16),
    BRAKE(17),
    BRAKE_PAD(18),
    PNEUMATIC_SUSPENSION(19),
    TURBO_1(20),
    TURBO_2(21),
    TRANSMISSION(22),
    DIFFERENTIAL(23),
    ENGINE(24),
    AIR_FILTER(25),
    INTERCOOLER(26),
    PIPES(27),
    INTAKE_MAINFOLD(28),
    EXHAUST_MAINFOLD(29),
    EXHAUST_OUTLET(30),
    EXHAUST_MUFFLER(31),
    WESTGATE(32),
    TIMING_GEAR(33),
    CAMSHAFTS(34),
    ECU(35);

    private final int index;

    UpgradeType(int index) {
        this.index = index;
    }

    public int getIndex() {
        return this.index;
    }
}
