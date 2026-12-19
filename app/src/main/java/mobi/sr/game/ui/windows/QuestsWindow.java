package mobi.sr.game.ui.windows;

import mobi.sr.game.SRGame;
import mobi.sr.game.ui.garage.QuestList;
import mobi.sr.game.ui.garage.QuestWidget;
import mobi.sr.logic.quests.IQuestListener;
import mobi.sr.logic.quests.Quest;
import mobi.sr.logic.quests.UserQuests;

/* JADX INFO: loaded from: classes3.dex */
public class QuestsWindow extends TitleWindowBase implements IQuestListener {
    private QuestList list;
    private QuestsWindowListener listener;

    public interface QuestsWindowListener extends WindowBase.WindowBaseListener {
        void completeClicked(QuestWidget questWidget);

        void goClicked(QuestWidget questWidget);
    }

    public QuestsWindow() {
        super(SRGame.getInstance().getString("L_QUESTS_WINDOW_TITLE", new Object[0]));
        this.list = QuestList.newInstance();
        getRoot().add(this.list).padTop(16.0f).padBottom(16.0f);
        pack();
        addListeners();
    }

    private void addListeners() {
        this.list.setListener(new QuestList.QuestListListener() { // from class: mobi.sr.game.ui.windows.QuestsWindow.1
            @Override // mobi.sr.game.ui.garage.QuestList.QuestListListener
            public void goClicked(QuestWidget sender) {
                if (QuestsWindow.this.listener != null) {
                    QuestsWindow.this.listener.goClicked(sender);
                }
            }

            @Override // mobi.sr.game.ui.garage.QuestList.QuestListListener
            public void completeClicked(QuestWidget sender) {
                if (QuestsWindow.this.listener != null) {
                    QuestsWindow.this.listener.completeClicked(sender);
                }
            }
        });
    }

    public void setQuests(UserQuests quests) {
        this.list.setQuests(quests);
    }

    public void setListener(QuestsWindowListener listener) {
        super.setListener((WindowBase.WindowBaseListener) listener);
        this.listener = listener;
    }

    @Override // mobi.sr.logic.quests.IQuestListener
    public void onComplete(Quest quest) {
        this.list.onComplete(quest);
    }
}
