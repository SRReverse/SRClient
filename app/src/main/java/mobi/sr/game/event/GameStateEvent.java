package mobi.sr.game.event;

/* JADX INFO: loaded from: classes3.dex */
public class GameStateEvent {
    private State state;

    public enum State {
        PAUSED,
        RESUMED
    }

    public GameStateEvent(State state) {
        this.state = state;
    }

    public State getState() {
        return this.state;
    }
}
