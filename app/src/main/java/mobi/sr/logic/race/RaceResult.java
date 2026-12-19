package mobi.sr.logic.race;

/* JADX INFO: loaded from: classes3.dex */
public enum RaceResult {
    NONE(0),
    WIN(1),
    LOST(2),
    DRAW(3);

    private int id;

    RaceResult(int id) {
        this.id = 0;
        this.id = id;
    }

    public int getId() {
        return this.id;
    }

    public static RaceResult getById(int id) {
        for (RaceResult result : values()) {
            if (result.getId() == id) {
                return result;
            }
        }
        return NONE;
    }
}
