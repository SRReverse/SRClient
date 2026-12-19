package mobi.sr.logic.quests.handlers;

import mobi.sr.logic.quests.IQuestHandler;
import mobi.sr.logic.quests.Quest;
import mobi.sr.logic.user.User;
import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes3.dex */
public class Handler_EVENING implements IQuestHandler {
    Handler_EVENING() {
    }

    @Override // mobi.sr.logic.quests.IQuestHandler
    public boolean onEvent(User user, Quest invoker, int method, Object... args) {
        return user.getWorld().getCurrentDayState() == TimesOfDay.EVENING;
    }

    @Override // mobi.sr.logic.quests.IQuestHandler
    public boolean isTrigger() {
        return true;
    }
}
