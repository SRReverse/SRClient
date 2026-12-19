package mobi.sr.logic.quests.handlers;

import mobi.sr.logic.quests.IQuestHandler;
import mobi.sr.logic.quests.Quest;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class Handler_21_23 implements IQuestHandler {
    Handler_21_23() {
    }

    @Override // mobi.sr.logic.quests.IQuestHandler
    public boolean onEvent(User user, Quest invoker, int method, Object... args) {
        return user.getWorld().getHour() >= 21 && user.getWorld().getHour() <= 23;
    }

    @Override // mobi.sr.logic.quests.IQuestHandler
    public boolean isTrigger() {
        return true;
    }
}
