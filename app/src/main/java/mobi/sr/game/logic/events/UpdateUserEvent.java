package mobi.sr.game.logic.events;

import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class UpdateUserEvent {
    private final User user;

    public UpdateUserEvent(User user) {
        this.user = user;
    }

    public User getUser() {
        return this.user;
    }
}
