package mobi.sr.logic.quests.handlers;

import mobi.sr.common.net.methods.Methods;
import mobi.sr.logic.quests.IQuestHandler;
import mobi.sr.logic.quests.Quest;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class Handler_INAPP_PURCHASE implements IQuestHandler {
    Handler_INAPP_PURCHASE() {
    }

    @Override // mobi.sr.logic.quests.IQuestHandler
    public boolean onEvent(User user, Quest invoker, int method, Object... args) {
        if (method == Methods.inappPurchase.getId()) {
            invoker.updateCounter(1);
        }
        return true;
    }

    @Override // mobi.sr.logic.quests.IQuestHandler
    public boolean isTrigger() {
        return false;
    }
}
