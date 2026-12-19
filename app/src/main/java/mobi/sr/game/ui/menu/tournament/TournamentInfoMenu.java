package mobi.sr.game.ui.menu.tournament;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.MoneyWidget;
import mobi.sr.game.ui.UIUtils;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.SRScrollPane;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.ui.menu.MenuTitle;
import mobi.sr.game.ui.notify.events.OnTournamentEvent;
import mobi.sr.game.ui.tournament.LootWidget;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.loot.LootList;
import mobi.sr.logic.loot.base.BaseLoot;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.tournament.ITournamentListener;
import mobi.sr.logic.tournament.Tournament;
import mobi.sr.logic.tournament.UserTournament;
import mobi.sr.logic.tournament.base.BaseTournament;
import net.engio.mbassy.listener.Handler;

/* JADX INFO: loaded from: classes.dex */
public class TournamentInfoMenu extends MenuBase implements ITournamentListener {
    private Image background;
    private BottomPanel bottomPanel;
    private TournamentInfoMenuListener listener;
    private SRScrollPane pane;
    private PlacesInfo placesInfo;
    private Table root;
    private Rules rules;
    private Tournament tournament;
    private UserTournament userTournament;

    /* JADX INFO: loaded from: classes3.dex */
    public interface TournamentInfoMenuListener extends MenuBase.MenuBaseListener {
        void registerClicked();

        void tournamentFinished(Tournament tournament);
    }

    public TournamentInfoMenu(GameStage stage) {
        super(stage, false);
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        TextureAtlas atlasTournament = SRGame.getInstance().getAtlas("atlas/Tournament.pack");
        this.background = new Image();
        this.background.setFillParent(true);
        this.background.setRegion(atlasCommon.findRegion("menu_bg_gray"));
        addActor(this.background);
        this.background.toBack();
        this.root = new Table();
        Table t = new Table();
        t.add(this.root).expand().fillX().top();
        this.pane = new SRScrollPane(t);
        addActor(this.pane);
        this.placesInfo = PlacesInfo.newInstance(atlasTournament);
        this.rules = Rules.newInstance(atlasTournament);
        this.bottomPanel = BottomPanel.newInstance(atlasTournament);
        addActor(this.bottomPanel);
        this.root.add(this.placesInfo).growX().padBottom(64.0f).row();
        this.root.add(this.rules).growX();
        addListeners();
        SRGame.getInstance().getGlobalBus().subscribe(this);
    }

    private void addListeners() {
        this.bottomPanel.setListener(new BottomPanel.BottomPanelListener() { // from class: mobi.sr.game.ui.menu.tournament.TournamentInfoMenu.1
            @Override // mobi.sr.game.ui.menu.tournament.TournamentInfoMenu.BottomPanel.BottomPanelListener
            public void registerClicked() {
                if (TournamentInfoMenu.this.listener != null) {
                    TournamentInfoMenu.this.listener.registerClicked();
                }
            }
        });
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        float width = getWidth();
        this.background.setColor(UIUtils.COLOR_TRANSPARENT_100);
        this.background.addAction(transparent000Action());
        if (this.bottomPanel.isVisible()) {
            this.pane.setPosition(0.0f, this.bottomPanel.getPrefHeight() - 8.0f);
            this.pane.setSize(width, getHeight() - this.pane.getY());
            this.bottomPanel.setSize(width, this.bottomPanel.getPrefHeight());
            this.bottomPanel.setPosition(0.0f, -this.bottomPanel.getHeight());
            this.bottomPanel.addAction(moveToAction(0.0f, 0.0f));
        } else {
            this.pane.setPosition(0.0f, 0.0f);
            this.pane.setSize(width, getHeight());
        }
        this.pane.setColor(UIUtils.COLOR_TRANSPARENT_100);
        this.pane.addAction(transparent000Action());
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        this.background.addAction(transparent100Action());
        this.pane.addAction(transparent100Action());
        if (this.bottomPanel.isVisible()) {
            this.bottomPanel.addAction(moveToAction(0.0f, -this.bottomPanel.getHeight()));
        }
    }

    @Override // mobi.sr.logic.tournament.ITournamentListener
    public void onTournamentStart(Tournament tournament) {
        final UserTournament userTournament;
        if (tournament != null && this.tournament != null && this.tournament.getId() == tournament.getId() && (userTournament = SRGame.getInstance().getUser().getTournaments().getTournament(tournament.getId())) != null) {
            hide(new CompleteHandler() { // from class: mobi.sr.game.ui.menu.tournament.TournamentInfoMenu.2
                @Override // mobi.sr.game.ui.base.CompleteHandler
                public void onComplete() {
                    TournamentInfoMenu.this.setUserTournament(userTournament);
                    TournamentInfoMenu.this.show();
                }
            });
        }
    }

    @Override // mobi.sr.logic.tournament.ITournamentListener
    public void onTournamentFinish(Tournament tournament) {
        if (tournament != null && this.userTournament != null && this.userTournament.getTournamentId() == tournament.getId() && this.listener != null) {
            this.listener.tournamentFinished(tournament);
        }
    }

    @Override // mobi.sr.logic.tournament.ITournamentListener
    public void onTournamentSchedule(Tournament tournament) {
    }

    public Tournament getTournament() {
        return this.tournament;
    }

    public UserTournament getUserTournament() {
        return this.userTournament;
    }

    public void setUserTournament(UserTournament userTournament) {
        this.userTournament = userTournament;
        this.tournament = userTournament != null ? userTournament.getTournament() : null;
        updateWidgets();
    }

    public void setTournament(Tournament tournament) {
        this.userTournament = null;
        this.tournament = tournament;
        updateWidgets();
    }

    private void updateWidgets() {
        this.placesInfo.setTournament(this.tournament);
        if (this.userTournament == null || this.userTournament.isRegistered()) {
            this.bottomPanel.setVisible(false);
        } else {
            this.bottomPanel.setVisible(true);
        }
        if (this.tournament != null) {
            BaseTournament base = this.tournament.getBase();
            this.rules.setPrice(base.getTryCost());
            this.rules.setReqFuel(base.getFuelToRace());
        }
    }

    public void setListener(TournamentInfoMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }

    public void dispose() {
        SRGame.getInstance().getGlobalBus().unsubscribe(this);
    }

    @Handler
    public void onTournamentScheduleEvent(OnTournamentEvent.OnTournamentScheduleEvent event) {
    }

    @Handler
    public void onTournamentStartEvent(OnTournamentEvent.OnTournamentScheduleEvent event) {
        final UserTournament userTournament;
        if (this.tournament != null && this.tournament != null && this.tournament.getId() == this.tournament.getId() && (userTournament = SRGame.getInstance().getUser().getTournaments().getTournament(this.tournament.getId())) != null) {
            hide(new CompleteHandler() { // from class: mobi.sr.game.ui.menu.tournament.TournamentInfoMenu.3
                @Override // mobi.sr.game.ui.base.CompleteHandler
                public void onComplete() {
                    TournamentInfoMenu.this.setUserTournament(userTournament);
                    TournamentInfoMenu.this.show();
                }
            });
        }
    }

    @Handler
    public void onTournamentFinishEvent(OnTournamentEvent.OnTournamentScheduleEvent event) {
        if (this.tournament != null && this.userTournament != null && this.userTournament.getTournamentId() == this.tournament.getId() && this.listener != null) {
            this.listener.tournamentFinished(this.tournament);
        }
    }

    /* JADX INFO: loaded from: classes3.dex */
    public static class BottomPanel extends Container {
        private SRTextButton buttonRegister;
        private BottomPanelListener listener;
        private Table root;
        private Image background = new Image();

        public interface BottomPanelListener {
            void registerClicked();
        }

        private BottomPanel(TextureAtlas atlas) {
            this.background.setFillParent(true);
            this.background.setPatch(atlas.createPatch("bottom_orange_panel_bg"));
            addActor(this.background);
            this.root = new Table();
            this.root.padTop(24.0f);
            this.root.setFillParent(true);
            addActor(this.root);
            this.buttonRegister = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_TOURNAMENT_INFO_MENU_REGISTER", new Object[0]), 21.0f);
            this.root.add(this.buttonRegister);
            addListeners();
        }

        private void addListeners() {
            this.buttonRegister.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.tournament.TournamentInfoMenu.BottomPanel.1
                @Override // mobi.sr.game.utils.observer.IObserver
                public void onEvent(Object sender, int event, Object... objects) {
                    if (event == 1 && BottomPanel.this.listener != null) {
                        BottomPanel.this.listener.registerClicked();
                    }
                }
            });
        }

        public static BottomPanel newInstance(TextureAtlas atlas) {
            BottomPanel instance = new BottomPanel(atlas);
            return instance;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return Math.max(this.root.getPrefWidth(), this.background.getPrefWidth());
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return Math.max(this.root.getPrefHeight(), this.background.getPrefHeight());
        }

        public void setListener(BottomPanelListener listener) {
            this.listener = listener;
        }
    }

    /* JADX INFO: loaded from: classes3.dex */
    public static class NumberWidget extends Container {
        private AdaptiveLabel labelNumber;
        private Image background = new Image();

        private NumberWidget(TextureAtlas atlas, int number) {
            this.background.setFillParent(true);
            this.background.setRegion(atlas.findRegion("rule_number_bg"));
            addActor(this.background);
            DistanceFieldFont font = SRGame.getInstance().getFontTahoma();
            AdaptiveLabel.AdaptiveLabelStyle styleNumber = new AdaptiveLabel.AdaptiveLabelStyle();
            styleNumber.font = font;
            styleNumber.fontColor = Color.BLACK;
            styleNumber.fontSize = 48.0f;
            this.labelNumber = AdaptiveLabel.newInstance(String.valueOf(number), styleNumber);
            this.labelNumber.setAlignment(1);
            this.labelNumber.setFillParent(true);
            addActor(this.labelNumber);
        }

        public static NumberWidget newInstance(TextureAtlas atlas, int number) {
            NumberWidget instance = new NumberWidget(atlas, number);
            return instance;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.background.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.background.getPrefHeight();
        }
    }

    /* JADX INFO: loaded from: classes3.dex */
    public static class Rule extends Table {
        private AdaptiveLabel labelText;
        private NumberWidget number;

        private Rule(TextureAtlas atlas, int number, String text) {
            DistanceFieldFont font = SRGame.getInstance().getFontTahoma();
            this.number = NumberWidget.newInstance(atlas, number);
            AdaptiveLabel.AdaptiveLabelStyle styleText = new AdaptiveLabel.AdaptiveLabelStyle();
            styleText.font = font;
            styleText.fontColor = Color.WHITE;
            styleText.fontSize = 36.0f;
            this.labelText = AdaptiveLabel.newInstance(text, styleText);
            this.labelText.setWrap(true);
            add(this.number).padRight(64.0f);
            add(this.labelText).grow().left();
        }

        public static Rule newInstance(TextureAtlas atlas, int number, String text) {
            Rule instance = new Rule(atlas, number, text);
            return instance;
        }

        public void setFormatText(String format, Object... args) {
            this.labelText.setFormatText(format, args);
        }
    }

    /* JADX INFO: loaded from: classes3.dex */
    public static class Rules extends Container {
        private Rule rule1;
        private Rule rule2;
        private Rule rule3;
        private Rule rule4;
        private Rule rule5;
        private Rule rule6;
        private MenuTitle menuTitle = MenuTitle.newInstance(MenuTitle.MenuTitleColor.ORANGE, SRGame.getInstance().getString("L_TOURNAMENT_INFO_MENU_TITLE_RULES", new Object[0]));
        private Table root = new Table();

        public Rules(TextureAtlas atlas) {
            this.rule1 = Rule.newInstance(atlas, 1, SRGame.getInstance().getString("L_TOURNAMENT_INFO_MENU_RULES_1", new Object[0]));
            this.rule2 = Rule.newInstance(atlas, 2, SRGame.getInstance().getString("L_TOURNAMENT_INFO_MENU_RULES_2", new Object[0]));
            this.rule3 = Rule.newInstance(atlas, 3, SRGame.getInstance().getString("L_TOURNAMENT_INFO_MENU_RULES_3", new Object[0]));
            this.rule4 = Rule.newInstance(atlas, 4, SRGame.getInstance().getString("L_TOURNAMENT_INFO_MENU_RULES_4", new Object[0]));
            this.rule5 = Rule.newInstance(atlas, 5, SRGame.getInstance().getString("L_TOURNAMENT_INFO_MENU_RULES_5", new Object[0]));
            this.rule6 = Rule.newInstance(atlas, 6, SRGame.getInstance().getString("L_TOURNAMENT_INFO_MENU_RULES_6", new Object[0]));
            this.root.setFillParent(true);
            addActor(this.root);
            Table t = this.root;
            t.defaults().padBottom(12.0f);
            t.add(this.menuTitle).expandX().fill(0.5f, 1.0f).row();
            t.add(this.rule1).expandX().fill(0.5f, 1.0f).row();
            t.add(this.rule2).expandX().fill(0.5f, 1.0f).row();
            t.add(this.rule3).expandX().fill(0.5f, 1.0f).row();
            t.add(this.rule4).expandX().fill(0.5f, 1.0f).row();
            t.add(this.rule5).expandX().fill(0.5f, 1.0f).row();
            t.add(this.rule6).expandX().fill(0.5f, 1.0f).row();
        }

        public static Rules newInstance(TextureAtlas atlas) {
            Rules instance = new Rules(atlas);
            return instance;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.root.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.root.getPrefHeight();
        }

        public void setPrice(Money price) {
            this.rule3.setFormatText(SRGame.getInstance().getString("L_TOURNAMENT_INFO_MENU_RULES_3", new Object[0]), SRUtils.moneyToString(price));
        }

        public void setReqFuel(int fuel) {
            this.rule6.setFormatText(SRGame.getInstance().getString("L_TOURNAMENT_INFO_MENU_RULES_6", new Object[0]), Integer.valueOf(fuel));
        }
    }

    /* JADX INFO: loaded from: classes3.dex */
    public static class PlacesInfo extends Container {
        private PlaceInfo placeInfo1;
        private PlaceInfo placeInfo2;
        private PlaceInfo placeInfo3;
        private MenuTitle title;
        private Table root = new Table();

        private PlacesInfo(TextureAtlas atlas) {
            this.root.setFillParent(true);
            addActor(this.root);
            this.title = MenuTitle.newInstance(MenuTitle.MenuTitleColor.ORANGE, SRGame.getInstance().getString("L_TOURNAMENT_INFO_MENU_TITLE", new Object[0]));
            this.placeInfo1 = PlaceInfo.newInstance(atlas, 1);
            this.placeInfo2 = PlaceInfo.newInstance(atlas, 2);
            this.placeInfo3 = PlaceInfo.newInstance(atlas, 3);
            this.root.add(this.title).colspan(3).expandX().fill(0.6f, 1.0f).row();
            this.root.add(this.placeInfo1).top().right();
            this.root.add(this.placeInfo2).top();
            this.root.add(this.placeInfo3).top().left().row();
        }

        public static PlacesInfo newInstance(TextureAtlas atlas) {
            PlacesInfo instance = new PlacesInfo(atlas);
            return instance;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.root.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.root.getPrefHeight();
        }

        public void setTournament(Tournament tournament) {
            BaseTournament base = tournament != null ? tournament.getBase() : null;
            if (base != null) {
                this.placeInfo1.setAward(base.getFirstPlaceAward());
                this.placeInfo1.setUpgrades(base.getFirstPlaceItems());
                this.placeInfo2.setAward(base.getSecondPlaceAward());
                this.placeInfo2.setUpgrades(base.getSecondPlaceItems());
                this.placeInfo3.setAward(base.getThirdPlaceAward());
                this.placeInfo3.setUpgrades(base.getThirdPlaceItems());
                return;
            }
            this.placeInfo1.setAward(null);
            this.placeInfo1.setUpgrades(null);
            this.placeInfo2.setAward(null);
            this.placeInfo2.setUpgrades(null);
            this.placeInfo3.setAward(null);
            this.placeInfo3.setUpgrades(null);
        }
    }

    /* JADX INFO: loaded from: classes3.dex */
    public static class PlaceInfo extends Container {
        private PlaceAwardMoney placeAwardMoney;
        private PlaceAwardUpgrades placeAwardUpgrades = PlaceAwardUpgrades.newInstance();
        private Table root = new Table();

        private PlaceInfo(TextureAtlas atlas, int number) {
            this.placeAwardMoney = PlaceAwardMoney.newInstance(atlas, number);
            this.root.setFillParent(true);
            this.root.add(this.placeAwardMoney).row();
            this.root.add(this.placeAwardUpgrades);
            addActor(this.root);
        }

        public static PlaceInfo newInstance(TextureAtlas atlas, int number) {
            PlaceInfo instance = new PlaceInfo(atlas, number);
            return instance;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.root.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.root.getPrefHeight();
        }

        public void setAward(Money money) {
            this.placeAwardMoney.setAward(money);
        }

        public void setUpgrades(LootList list) {
            this.placeAwardUpgrades.setUpgrades(list);
        }
    }

    /* JADX INFO: loaded from: classes3.dex */
    public static class PlaceAwardMoney extends Container {
        private AdaptiveLabel labelPlaceNumber;
        private AdaptiveLabel labelPlaceText;
        private MoneyWidget price;
        private Table tablePlace;
        private Table tablePrice;

        private PlaceAwardMoney(TextureAtlas atlas, int number) {
            DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
            this.tablePlace = new Table();
            this.tablePlace.setBackground(new TextureRegionDrawable(atlas.findRegion("icon_place_n" + number)));
            AdaptiveLabel.AdaptiveLabelStyle stylePlaceNumber = new AdaptiveLabel.AdaptiveLabelStyle();
            stylePlaceNumber.font = fontTahoma;
            stylePlaceNumber.fontColor = Color.BLACK;
            stylePlaceNumber.fontSize = 96.0f;
            AdaptiveLabel.AdaptiveLabelStyle stylePlaceText = new AdaptiveLabel.AdaptiveLabelStyle();
            stylePlaceText.font = fontTahoma;
            stylePlaceText.fontColor = Color.BLACK;
            stylePlaceText.fontSize = 48.0f;
            this.labelPlaceNumber = AdaptiveLabel.newInstance(String.valueOf(number), stylePlaceNumber);
            this.labelPlaceText = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_TOURNAMENT_INFO_MENU_PLACE", new Object[0]), stylePlaceText);
            this.tablePlace.add(this.labelPlaceNumber).padTop(50.0f).padLeft(12.0f).row();
            this.tablePlace.add(this.labelPlaceText);
            this.tablePrice = new Table();
            this.tablePrice.setBackground(new TextureRegionDrawable(atlas.findRegion("place_award_bg")));
            this.price = MoneyWidget.newInstance();
            this.tablePrice.add(this.price);
            addActor(this.tablePrice);
            addActor(this.tablePlace);
        }

        public static PlaceAwardMoney newInstance(TextureAtlas atlas, int number) {
            PlaceAwardMoney instance = new PlaceAwardMoney(atlas, number);
            return instance;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public void layout() {
            super.layout();
            float width = getWidth();
            float height = getHeight();
            this.tablePlace.pack();
            this.tablePrice.pack();
            this.tablePlace.setPosition((width - this.tablePlace.getWidth()) * 0.5f, height - this.tablePlace.getHeight());
            this.tablePrice.setPosition(((width - this.tablePrice.getWidth()) * 0.5f) + 1.0f, 0.0f);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return Math.max(this.tablePlace.getPrefWidth(), this.tablePrice.getPrefWidth());
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return (this.tablePlace.getPrefHeight() + this.tablePrice.getPrefHeight()) - 34.0f;
        }

        public void setAward(Money money) {
            this.price.setPrice(money);
        }
    }

    /* JADX INFO: loaded from: classes3.dex */
    public static class PlaceAwardUpgrades extends Container {
        private Table root = new Table();

        private PlaceAwardUpgrades() {
            this.root.setFillParent(true);
            this.root.defaults().pad(8.0f);
            addActor(this.root);
        }

        public static PlaceAwardUpgrades newInstance() {
            PlaceAwardUpgrades instance = new PlaceAwardUpgrades();
            return instance;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.root.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.root.getPrefHeight();
        }

        public void setUpgrades(LootList list) {
            this.root.clear();
            if (list != null) {
                Cell<?> cell = null;
                for (BaseLoot loot : list.getList()) {
                    LootWidget widget = LootWidget.newInstance(loot, 150.0f);
                    cell = this.root.add(widget);
                    if (cell.getColumn() == 1) {
                        cell.row();
                    }
                }
                if (cell != null && cell.getColumn() == 0) {
                    this.root.add();
                }
            }
        }
    }
}
