package mobi.sr.logic.quests;

import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public interface IQuestHandler {
    boolean isTrigger();

    boolean onEvent(User user, Quest quest, int i, Object... objArr);
}
