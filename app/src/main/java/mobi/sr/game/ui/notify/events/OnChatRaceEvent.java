package mobi.sr.game.ui.notify.events;

import mobi.sr.logic.race.RaceResult;
import mobi.sr.logic.user.UserInfo;

/* JADX INFO: loaded from: classes3.dex */
public class OnChatRaceEvent {
    private UserInfo info;
    private RaceResult result;

    public OnChatRaceEvent(UserInfo info, RaceResult result) {
        this.info = info;
        this.result = result;
    }

    public RaceResult getResult() {
        return this.result;
    }

    public UserInfo getInfo() {
        return this.info;
    }
}
