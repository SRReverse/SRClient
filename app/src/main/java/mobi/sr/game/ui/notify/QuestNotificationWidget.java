package mobi.sr.game.ui.notify;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.logic.quests.Quest;

/* JADX INFO: loaded from: classes3.dex */
public class QuestNotificationWidget extends InfoNotificationWidget {
    private Quest quest;

    private QuestNotificationWidget() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        setIcon(new TextureRegionDrawable(atlasCommon.findRegion("notify_icon_quest_complete")));
        setTitle(SRGame.getInstance().getString("L_QUEST_NOTIFICATION_WIDGET_TITLE", new Object[0]));
        this.quest = null;
    }

    public static QuestNotificationWidget newInstance() {
        QuestNotificationWidget instance = new QuestNotificationWidget();
        return instance;
    }

    public Quest getQuest() {
        return this.quest;
    }

    public void setQuest(Quest quest) {
        this.quest = quest;
    }
}
