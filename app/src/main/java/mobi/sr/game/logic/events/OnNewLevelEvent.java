package mobi.sr.game.logic.events;

import mobi.sr.logic.user.LevelUpAward;

/* JADX INFO: loaded from: classes3.dex */
public class OnNewLevelEvent {
    private LevelUpAward award;

    public OnNewLevelEvent(LevelUpAward award) {
        this.award = award;
    }

    public LevelUpAward getAward() {
        return this.award;
    }
}
