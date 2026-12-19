package mobi.sr.game.logic.events;

/* JADX INFO: loaded from: classes3.dex */
public class OnRatingChangedEvent {
    private int rating;

    public OnRatingChangedEvent(int rating) {
        this.rating = rating;
    }

    public int getRating() {
        return this.rating;
    }
}
