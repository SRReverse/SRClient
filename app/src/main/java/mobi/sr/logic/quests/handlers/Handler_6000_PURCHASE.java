package mobi.sr.logic.quests.handlers;

import mobi.sr.common.net.methods.Methods;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.quests.IQuestHandler;
import mobi.sr.logic.quests.Quest;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class Handler_6000_PURCHASE implements IQuestHandler {
    Handler_6000_PURCHASE() {
    }

    @Override // mobi.sr.logic.quests.IQuestHandler
    public boolean onEvent(User user, Quest invoker, int method, Object... args) {
        if (method == Methods.inappPurchase.getId() && args.length > 0 && (args[0] instanceof Money)) {
            Money money = (Money) Money.class.cast(args[0]);
            if (money.getGold() >= 6000) {
                invoker.updateCounter(1);
            }
        }
        return true;
    }

    @Override // mobi.sr.logic.quests.IQuestHandler
    public boolean isTrigger() {
        return false;
    }
}
