package mobi.sr.game.ui.notify.events;

/* JADX INFO: loaded from: classes3.dex */
public class OnServerShotdownEvent {
    private int seconds;

    public OnServerShotdownEvent(int seconds) {
        this.seconds = seconds;
    }

    public int getSeconds() {
        return this.seconds;
    }
}
