package mobi.sr.logic.quests.handlers;

import mobi.sr.common.net.methods.Methods;
import mobi.sr.logic.quests.IQuestHandler;
import mobi.sr.logic.quests.Quest;
import mobi.sr.logic.race.FinishParams;
import mobi.sr.logic.race.RaceResult;
import mobi.sr.logic.race.RaceType;
import mobi.sr.logic.race.award.RaceAward;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class Handler_WIN_IN_ROW implements IQuestHandler {
    Handler_WIN_IN_ROW() {
    }

    @Override // mobi.sr.logic.quests.IQuestHandler
    public boolean onEvent(User user, Quest invoker, int method, Object... args) {
        if (method == Methods.getRaceAward.getId()) {
            if ((args[0] instanceof FinishParams) && (args[1] instanceof RaceAward)) {
                FinishParams params = (FinishParams) FinishParams.class.cast(args[0]);
                RaceAward award = (RaceAward) RaceAward.class.cast(args[1]);
                if (params.getType() == RaceType.RACE) {
                    if (award.getResult() == RaceResult.WIN) {
                        invoker.updateCounter(1);
                    } else {
                        invoker.setCounter(0);
                    }
                }
            } else {
                throw new IllegalArgumentException("args не корректны");
            }
        }
        return true;
    }

    @Override // mobi.sr.logic.quests.IQuestHandler
    public boolean isTrigger() {
        return false;
    }
}
