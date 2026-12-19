package mobi.sr.game.ui.notify.events;

import mobi.sr.logic.quests.Quest;

/* JADX INFO: loaded from: classes.dex */
@Deprecated
public class OnQuestCompleteEvent {
    private Quest quest;

    public OnQuestCompleteEvent(Quest quset) {
        this.quest = quset;
    }

    public Quest getQuest() {
        return this.quest;
    }
}
