package mobi.sr.logic.user;

import mobi.sr.logic.race.RaceResult;

/* JADX INFO: loaded from: classes3.dex */
public interface IUserListener {
    void onChatRace(UserInfo userInfo, RaceResult raceResult);

    void onLevelUp(LevelUpAward levelUpAward);
}
