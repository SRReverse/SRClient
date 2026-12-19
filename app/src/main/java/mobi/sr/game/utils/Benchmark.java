package mobi.sr.game.utils;

/* JADX INFO: loaded from: classes3.dex */
public class Benchmark {
    private String name;
    private long time;

    public void begin(String name) {
        this.name = name;
        this.time = System.currentTimeMillis();
    }

    public void end() {
        long current = System.currentTimeMillis();
        if (this.name != null) {
            System.out.println(this.name + ": " + (current - this.time) + " ms.");
        } else {
            System.out.println((current - this.time) + " ms.");
        }
    }
}
