package mobi.sr.common.enums;

/* JADX INFO: loaded from: classes2.dex */
public enum Day {
    SUNDAY(1),
    MONDAY(2),
    TUESDAY(3),
    WEDNESDAY(4),
    THURSDAY(5),
    FRIDAY(6),
    SATURDAY(7);

    private int id;

    Day(int id) {
        this.id = id;
    }

    public int getId() {
        return this.id;
    }

    public static Day getById(int typeId) {
        for (Day type : values()) {
            if (type.getId() == typeId) {
                return type;
            }
        }
        return SUNDAY;
    }
}
