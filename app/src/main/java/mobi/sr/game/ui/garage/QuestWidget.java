package mobi.sr.game.ui.garage;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.ui.MoneyWidget;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.ui.tournament.LootWidget;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.loot.LootList;
import mobi.sr.logic.loot.base.BaseLoot;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.quests.Quest;
import mobi.sr.logic.quests.base.BaseQuest;
import mobi.sr.logic.quests.handlers.QuestHandlerType;

/* JADX INFO: loaded from: classes3.dex */
public class QuestWidget extends Container {
    private Control control;
    private Description description;
    private Image icon;
    private QuestWidgetListener listener;
    private Quest quest;
    private final TextureAtlas atlas = SRGame.getInstance().getAtlasCommon();
    private final TextureAtlas atlasQuest = SRGame.getInstance().getAtlas("atlas/Quest.pack");
    private Table root = new Table();

    public interface QuestWidgetListener {
        void completeClicked(QuestWidget questWidget);

        void goClicked(QuestWidget questWidget);
    }

    public QuestWidget() {
        this.root.setFillParent(true);
        this.root.setBackground(new TextureRegionDrawable(this.atlas.findRegion("quest_bg")));
        addActor(this.root);
        this.icon = new Image();
        this.icon.setScaling(Scaling.fit);
        this.description = Description.newInstance();
        this.control = Control.newInstance();
        Table t = this.root;
        t.add(this.icon).padLeft(16.0f).size(220.0f);
        t.add(this.description).padLeft(24.0f).padRight(24.0f).grow().left();
        t.add(this.control).padRight(24.0f).growY();
        addListeners();
    }

    private void addListeners() {
        this.control.setListener(new Control.ControlListener() { // from class: mobi.sr.game.ui.garage.QuestWidget.1
            @Override // mobi.sr.game.ui.garage.QuestWidget.Control.ControlListener
            public void goClicked() {
                if (QuestWidget.this.listener != null) {
                    QuestWidget.this.listener.goClicked(QuestWidget.this);
                }
            }

            @Override // mobi.sr.game.ui.garage.QuestWidget.Control.ControlListener
            public void completeClicked() {
                if (QuestWidget.this.listener != null) {
                    QuestWidget.this.listener.completeClicked(QuestWidget.this);
                }
            }
        });
    }

    public static QuestWidget newInstance(Quest quest) {
        QuestWidget instance = new QuestWidget();
        instance.setQuest(quest);
        return instance;
    }

    @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        Quest quest = this.quest;
        if (quest != null) {
            this.icon.setRegion(this.atlasQuest.findRegion(quest.getIco()));
            this.description.update(quest);
            this.control.update(quest);
        } else {
            this.icon.setEmpty();
            this.description.update(null);
            this.control.update(null);
        }
    }

    public int getQuestId() {
        return (this.quest != null ? Integer.valueOf(this.quest.getId()) : null).intValue();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return this.root.getPrefWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.root.getPrefHeight();
    }

    public Quest getQuest() {
        return this.quest;
    }

    public void setQuest(Quest quest) {
        this.quest = quest;
        updateWidget();
    }

    public void setListener(QuestWidgetListener listener) {
        this.listener = listener;
    }

    public static class Description extends Table {
        private Award award;
        private AdaptiveLabel description;
        private AdaptiveLabel name;

        public Description() {
            DistanceFieldFont font = SRGame.getInstance().getFontTahoma();
            AdaptiveLabel.AdaptiveLabelStyle styleName = new AdaptiveLabel.AdaptiveLabelStyle();
            styleName.font = font;
            styleName.fontColor = new Color(-19563521);
            styleName.fontSize = 64.0f;
            this.name = AdaptiveLabel.newInstance(styleName);
            AdaptiveLabel.AdaptiveLabelStyle styleDesc = new AdaptiveLabel.AdaptiveLabelStyle();
            styleDesc.font = font;
            styleDesc.fontColor = Color.WHITE;
            styleDesc.fontSize = 32.0f;
            this.description = AdaptiveLabel.newInstance(styleDesc);
            this.description.setWrap(true);
            this.award = Award.newInstance();
            add(this.name).left().padTop(16.0f).padBottom(8.0f).row();
            add(this.description).grow().padBottom(8.0f).left().row();
            add(this.award).expandY().left().padBottom(16.0f);
        }

        public static Description newInstance() {
            Description instance = new Description();
            return instance;
        }

        public void update(Quest quest) {
            if (quest != null) {
                this.name.setText(quest.getName());
                this.description.setText(quest.getDesc());
                this.award.update(quest);
            } else {
                this.name.setEmptyText();
                this.description.setEmptyText();
                this.award.update(null);
            }
        }
    }

    public static class Award extends Table {
        private AdaptiveLabel exp;
        private MoneyWidget price;

        public Award() {
            DistanceFieldFont font = SRGame.getInstance().getFontTahoma();
            AdaptiveLabel.AdaptiveLabelStyle styleExp = new AdaptiveLabel.AdaptiveLabelStyle();
            styleExp.font = font;
            styleExp.fontColor = new Color(-1381312001);
            styleExp.fontSize = 36.0f;
            this.exp = AdaptiveLabel.newInstance(styleExp);
            MoneyWidget.MoneyWidgetStyle stylePrice = MoneyWidget.MoneyWidgetStyle.newColoredDefault();
            stylePrice.fontSize = 36.0f;
            this.price = MoneyWidget.newInstance(stylePrice, Money.EMPTY, true);
            left();
        }

        public static Award newInstance() {
            Award instance = new Award();
            return instance;
        }

        public void update(Quest quest) {
            clear();
            if (quest != null) {
                this.exp.setFormatText("%s: %d", SRGame.getInstance().getString("L_QUEST_WIDGET_EXP", new Object[0]), Integer.valueOf(quest.getExp()));
                add(this.exp).padRight(24.0f);
                if (!SRUtils.moneyIsZero(quest.getMoney())) {
                    this.price.setPrice(quest.getMoney());
                    add(this.price).padRight(24.0f);
                }
                if (quest.isHasLoot()) {
                    LootList loot = quest.getLoot();
                    for (BaseLoot lootItem : loot.getList()) {
                        LootWidget widget = LootWidget.newInstance(lootItem, 60.0f);
                        widget.hideText();
                        widget.updateWidget();
                        add(widget).padRight(5.0f);
                    }
                }
            }
        }
    }

    public static class Control extends Table {
        private SRTextButton buttonComplete;
        private SRTextButton buttonGo;
        private ControlListener listener;
        private AdaptiveLabel progress;

        public interface ControlListener {
            void completeClicked();

            void goClicked();
        }

        public Control() {
            DistanceFieldFont font = SRGame.getInstance().getFontTahoma();
            AdaptiveLabel.AdaptiveLabelStyle styleProgress = new AdaptiveLabel.AdaptiveLabelStyle();
            styleProgress.font = font;
            styleProgress.fontColor = Color.WHITE;
            styleProgress.fontSize = 38.0f;
            this.progress = AdaptiveLabel.newInstance("XXX", styleProgress);
            this.buttonGo = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_QUEST_WIDGET_GO", new Object[0]));
            this.buttonComplete = SRTextButton.newButton(SRTextButton.ButtonColor.GREEN, SRGame.getInstance().getString("L_QUEST_WIDGET_COMPLETE", new Object[0]), 26.0f);
            this.buttonComplete.setSoundClick(SRGame.getInstance().getSound(SRSounds.QUEST_FINISH));
            addListeners();
        }

        private void addListeners() {
            this.buttonGo.addObserver(new IObserver() { // from class: mobi.sr.game.ui.garage.QuestWidget.Control.1
                @Override // mobi.sr.game.utils.observer.IObserver
                public void onEvent(Object sender, int event, Object... objects) {
                    if (event == 1 && Control.this.listener != null) {
                        Control.this.listener.goClicked();
                    }
                }
            });
            this.buttonComplete.addObserver(new IObserver() { // from class: mobi.sr.game.ui.garage.QuestWidget.Control.2
                @Override // mobi.sr.game.utils.observer.IObserver
                public void onEvent(Object sender, int event, Object... objects) {
                    if (event == 1 && Control.this.listener != null) {
                        Control.this.listener.completeClicked();
                    }
                }
            });
        }

        public static Control newInstance() {
            Control instance = new Control();
            return instance;
        }

        public void update(Quest quest) {
            clear();
            if (quest != null) {
                if (quest.isFinished()) {
                    add(this.buttonComplete);
                    this.buttonComplete.setDisabled(true);
                    return;
                }
                if (quest.isCompleted()) {
                    add(this.buttonComplete);
                    this.buttonComplete.setDisabled(false);
                    return;
                }
                BaseQuest baseQuest = quest.getBase();
                if (baseQuest.getHandlers().contains(QuestHandlerType.LOGIN)) {
                    add(this.buttonComplete);
                    this.buttonComplete.setDisabled(true);
                    return;
                }
                this.progress.setFormatText("%d/%d", Integer.valueOf(quest.getCounter()), Integer.valueOf(quest.getMaxCounter()));
                add(this.progress).padBottom(16.0f).row();
                add(this.buttonGo);
                if (quest.isAviableToPerform(SRGame.getInstance().getUser())) {
                    this.buttonGo.setDisabled(false);
                } else {
                    this.buttonGo.setDisabled(true);
                }
            }
        }

        public void setListener(ControlListener listener) {
            this.listener = listener;
        }
    }
}
