package mobi.sr.game.ui.garage;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.VerticalGroup;
import com.badlogic.gdx.utils.Array;
import java.util.Comparator;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.HExpandableContainer;
import mobi.sr.game.ui.base.SRScrollPane;
import mobi.sr.game.utils.SquareMathUtils;
import mobi.sr.logic.quests.IQuestListener;
import mobi.sr.logic.quests.Quest;
import mobi.sr.logic.quests.UserQuests;

/* JADX INFO: loaded from: classes3.dex */
public class QuestList extends Container implements IQuestListener {
    private QuestListListener listener;
    private SRScrollPane pane;
    private UserQuests quests;
    private final Array<HExpandableContainer<QuestWidget>> widgets;
    private static final Comparator<Actor> COMPARATOR = new Comparator<Actor>() { // from class: mobi.sr.game.ui.garage.QuestList.1
        @Override // java.util.Comparator
        public int compare(Actor o1, Actor o2) {
            HExpandableContainer<QuestWidget> container1 = (HExpandableContainer) o1;
            HExpandableContainer<QuestWidget> container2 = (HExpandableContainer) o2;
            QuestWidget widget1 = container1.getWidget();
            QuestWidget widget2 = container2.getWidget();
            Quest quest1 = widget1.getQuest();
            Quest quest2 = widget2.getQuest();
            if (quest1 == null && quest2 == null) {
                return 0;
            }
            if (quest1 != null && quest2 == null) {
                return -1;
            }
            if (quest1 == null && quest2 != null) {
                return 1;
            }
            if (quest1.isCompleted() && quest2.isCompleted()) {
                return SquareMathUtils.signum(quest1.getId() - quest2.getId());
            }
            if (quest1.isCompleted()) {
                return -1;
            }
            if (quest2.isCompleted()) {
                return 1;
            }
            return SquareMathUtils.signum(quest1.getId() - quest2.getId());
        }
    };
    private final QuestWidget.QuestWidgetListener questWidgetListener = new QuestWidget.QuestWidgetListener() { // from class: mobi.sr.game.ui.garage.QuestList.2
        @Override // mobi.sr.game.ui.garage.QuestWidget.QuestWidgetListener
        public void goClicked(QuestWidget sender) {
            if (QuestList.this.listener != null) {
                QuestList.this.listener.goClicked(sender);
            }
        }

        @Override // mobi.sr.game.ui.garage.QuestWidget.QuestWidgetListener
        public void completeClicked(QuestWidget sender) {
            QuestList.this.removeQuest(sender);
            if (QuestList.this.listener != null) {
                QuestList.this.listener.completeClicked(sender);
            }
        }
    };
    private VerticalGroup root = new VerticalGroup();

    public interface QuestListListener {
        void completeClicked(QuestWidget questWidget);

        void goClicked(QuestWidget questWidget);
    }

    public QuestList() {
        this.root.space(16.0f);
        Table t = new Table() { // from class: mobi.sr.game.ui.garage.QuestList.3
            @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.utils.Cullable
            public void setCullingArea(Rectangle cullingArea) {
                super.setCullingArea(cullingArea);
                QuestList.this.root.setCullingArea(cullingArea);
            }
        };
        t.add(this.root).expand().top();
        this.pane = new SRScrollPane(t);
        this.pane.setFillParent(true);
        addActor(this.pane);
        this.widgets = new Array<>();
    }

    public static QuestList newInstance() {
        QuestList instance = new QuestList();
        return instance;
    }

    /* JADX WARN: Multi-variable type inference failed */
    private void print() {
        for (Actor actor : getChildren()) {
            Quest quest = ((QuestWidget) ((HExpandableContainer) actor).getWidget()).getQuest();
            System.out.println(quest.isCompleted() ? "[1]" : "[0]");
        }
        System.out.println();
    }

    private void sortWidgets() {
        this.root.getChildren().sort(COMPARATOR);
        invalidate();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return 1450.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return 820.0f;
    }

    public UserQuests getQuests() {
        return this.quests;
    }

    public HExpandableContainer<QuestWidget> findWidgetById(long questId) {
        for (HExpandableContainer<QuestWidget> container : this.widgets) {
            if (container.getWidget().getQuestId() == questId) {
                return container;
            }
        }
        return null;
    }

    private void addQuest(Quest quest) {
        QuestWidget widget = QuestWidget.newInstance(quest);
        HExpandableContainer<QuestWidget> container = new HExpandableContainer<>(widget);
        this.root.addActor(container);
        this.widgets.add(container);
        widget.setListener(this.questWidgetListener);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removeQuest(QuestWidget widget) {
        final HExpandableContainer<QuestWidget> container = (HExpandableContainer) widget.getParent();
        this.widgets.removeValue(container, true);
        container.setTouchable(Touchable.disabled);
        container.getWidget().setListener(null);
        container.foldAnimate(new CompleteHandler() { // from class: mobi.sr.game.ui.garage.QuestList.4
            @Override // mobi.sr.game.ui.base.CompleteHandler
            public void onComplete() {
                container.remove();
            }
        });
    }

    public void setQuests(UserQuests quests) {
        this.root.clear();
        this.widgets.clear();
        this.quests = quests;
        for (Quest quest : quests.getQuests()) {
            if (!quest.isFinished() && quest.isVisible(SRGame.getInstance().getUser())) {
                addQuest(quest);
            }
        }
        sortWidgets();
    }

    public void setListener(QuestListListener listener) {
        this.listener = listener;
    }

    @Override // mobi.sr.logic.quests.IQuestListener
    public void onComplete(Quest quest) {
        HExpandableContainer<QuestWidget> container;
        if (quest != null && (container = findWidgetById(quest.getId())) != null) {
            container.getWidget().updateWidget();
            sortWidgets();
        }
    }
}
