package mobi.sr.logic.quests;

import mobi.square.common.exception.GameException;

/* JADX INFO: loaded from: classes3.dex */
public interface IQuestController {
    void applyQuestAward(QuestAward questAward) throws GameException;

    Quest completeQuest(int i) throws GameException;

    void updateQuests();
}
