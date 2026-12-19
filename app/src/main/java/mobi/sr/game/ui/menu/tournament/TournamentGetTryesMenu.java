package mobi.sr.game.ui.menu.tournament;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.MoneyWidget;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.tournament.ITournamentListener;
import mobi.sr.logic.tournament.Tournament;
import mobi.sr.logic.tournament.UserTournament;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class TournamentGetTryesMenu extends MenuBase implements ITournamentListener, IObserver {
    private Image background;
    private BottomPanel bottomPanel;
    private InfoWidget infoTryesRemain;
    private InfoWidget infoWins;
    private TournamentGetTryesMenuListener listener;
    private UserTournament userTournament;

    public static abstract class TournamentGetTryesMenuListener extends MenuBase.AbstractMenuBaseListener {
        public abstract void okClicked();

        public abstract void refuseClicked();

        public abstract void takeClicked();

        public abstract void tournamentFinished(Tournament tournament);
    }

    public TournamentGetTryesMenu(GameStage stage) {
        super(stage, false);
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlas("atlas/Common.pack");
        TextureAtlas atlasTournament = SRGame.getInstance().getAtlas("atlas/Tournament.pack");
        this.background = new Image();
        this.background.setFillParent(true);
        this.background.setRegion(atlasCommon.findRegion("menu_bg_red"));
        addActor(this.background);
        this.background.toBack();
        this.bottomPanel = BottomPanel.newInstance(atlasTournament);
        addActor(this.bottomPanel);
        this.infoTryesRemain = InfoWidget.newInstance(atlasTournament, SRGame.getInstance().getString("L_TOURNAMENT_GET_TRYES_MENU_TRYES_REMAIN", new Object[0]), new Color(-550145));
        addActor(this.infoTryesRemain);
        this.infoWins = InfoWidget.newInstance(atlasTournament, SRGame.getInstance().getString("L_TOURNAMENT_GET_TRYES_MENU_WINS", new Object[0]), new Color(-1359019777));
        addActor(this.infoWins);
        this.userTournament = null;
        addListeners();
        SRGame.getInstance().getGlobalBus().subscribe(this);
    }

    private void addListeners() {
        this.bottomPanel.setListener(new BottomPanel.BottomPanelListener() { // from class: mobi.sr.game.ui.menu.tournament.TournamentGetTryesMenu.1
            @Override // mobi.sr.game.ui.menu.tournament.TournamentGetTryesMenu.BottomPanel.BottomPanelListener
            public void takeClicked() {
                User user = SRGame.getInstance().getUser();
                Money price = TournamentGetTryesMenu.this.userTournament.getTournament().getBase().getTryCost();
                if (user.getMoney().checkMoney(price)) {
                    if (TournamentGetTryesMenu.this.listener != null) {
                        TournamentGetTryesMenu.this.listener.takeClicked();
                    }
                } else if (SRUtils.moneyIsNotEnoughDollar(user, price)) {
                    TournamentGetTryesMenu.this.stage.showNotEnoughMoney(price);
                }
            }

            @Override // mobi.sr.game.ui.menu.tournament.TournamentGetTryesMenu.BottomPanel.BottomPanelListener
            public void refuseClicked() {
                if (TournamentGetTryesMenu.this.listener != null) {
                    TournamentGetTryesMenu.this.listener.refuseClicked();
                }
            }

            @Override // mobi.sr.game.ui.menu.tournament.TournamentGetTryesMenu.BottomPanel.BottomPanelListener
            public void okClicked() {
                if (TournamentGetTryesMenu.this.listener != null) {
                    TournamentGetTryesMenu.this.listener.okClicked();
                }
            }
        });
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        float width = getWidth();
        float height = getHeight();
        this.bottomPanel.setSize(width, this.bottomPanel.getPrefHeight());
        this.bottomPanel.setPosition(0.0f, -this.bottomPanel.getHeight());
        float infoY = this.bottomPanel.getHeight() + (((height - this.bottomPanel.getHeight()) - this.infoTryesRemain.getHeight()) * 0.5f);
        this.infoTryesRemain.setPosition(-this.infoTryesRemain.getWidth(), infoY);
        this.infoWins.setPosition(width, infoY);
        this.bottomPanel.addAction(moveToAction(0.0f, 0.0f));
        this.infoTryesRemain.addAction(moveToAction(((width * 0.5f) - this.infoTryesRemain.getWidth()) - 32.0f, infoY));
        this.infoWins.addAction(moveToAction((width * 0.5f) + 32.0f, infoY));
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float width = getWidth();
        float height = getHeight();
        float infoY = this.bottomPanel.getHeight() + (((height - this.bottomPanel.getHeight()) - this.infoTryesRemain.getHeight()) * 0.5f);
        this.bottomPanel.addAction(moveToAction(0.0f, -this.bottomPanel.getHeight()));
        this.infoTryesRemain.addAction(moveToAction(-this.infoTryesRemain.getWidth(), infoY));
        this.infoWins.addAction(moveToAction(width, infoY));
    }

    @Override // mobi.sr.logic.tournament.ITournamentListener
    public void onTournamentStart(Tournament tournament) {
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

    @Override // mobi.sr.game.utils.observer.IObserver
    public void onEvent(Object sender, int event, Object... objects) {
        if (isVisible() && (sender instanceof User)) {
            this.bottomPanel.updateBuyButton();
        }
    }

    public UserTournament getUserTournament() {
        return this.userTournament;
    }

    public void setUserTournament(UserTournament userTournament) {
        this.userTournament = userTournament;
        if (this.userTournament != null) {
            this.infoTryesRemain.setValue(this.userTournament.getTryesLeft());
            this.infoWins.setValue(this.userTournament.getPoints());
            this.bottomPanel.setUserTournament(userTournament);
        } else {
            this.infoTryesRemain.setValue(0);
            this.infoWins.setValue(0);
            this.bottomPanel.setUserTournament(null);
        }
    }

    public void setListener(TournamentGetTryesMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }

    public void dispose() {
        SRGame.getInstance().getGlobalBus().unsubscribe(this);
    }

    public static class InfoWidget extends Container {
        private Image background;
        private AdaptiveLabel labelText;
        private AdaptiveLabel labelValue;
        private Image line;
        private Table root;

        private InfoWidget(TextureAtlas atlas, String text, Color color) {
            DistanceFieldFont fontNeuropol = SRGame.getInstance().getFontNeuropol();
            this.background = new Image();
            this.background.setFillParent(true);
            this.background.setRegion(atlas.findRegion("info_widget_bg"));
            addActor(this.background);
            this.root = new Table();
            this.root.setFillParent(true);
            addActor(this.root);
            AdaptiveLabel.AdaptiveLabelStyle styleText = new AdaptiveLabel.AdaptiveLabelStyle();
            styleText.font = fontNeuropol;
            styleText.fontColor = new Color(-6553345);
            styleText.fontSize = 42.0f;
            this.labelText = AdaptiveLabel.newInstance(text, styleText);
            this.labelText.setAlignment(1);
            this.labelText.setWrap(true);
            this.line = new Image();
            this.line.setRegion(atlas.findRegion("info_widget_line"));
            AdaptiveLabel.AdaptiveLabelStyle styleValue = new AdaptiveLabel.AdaptiveLabelStyle();
            styleValue.font = fontNeuropol;
            styleValue.fontColor = color;
            styleValue.fontSize = 64.0f;
            this.labelValue = AdaptiveLabel.newInstance(styleValue);
            this.labelValue.setAlignment(1);
            Table t = this.root;
            t.add(this.labelText).expand(1, 1).fillX().row();
            t.add(this.line).growX().row();
            t.add(this.labelValue).expand(1, 1).fillX();
        }

        public static InfoWidget newInstance(TextureAtlas atlas, String text, Color color) {
            InfoWidget instance = new InfoWidget(atlas, text, color);
            instance.pack();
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

        public void setValue(int value) {
            this.labelValue.setValue(value);
        }
    }

    public static class BottomPanel extends Container {
        private Image background;
        private SRTextButton buttonOk;
        private SRTextButton buttonRefuse;
        private SRTextButton buttonTake;
        private AdaptiveLabel labelGetTrues2;
        private AdaptiveLabel labelGetTryes1;
        private AdaptiveLabel labelNotEnough;
        private Image line;
        private BottomPanelListener listener;
        private MoneyWidget price;
        private Table root;
        private Sound soundBuy;
        private Sound soundClick;
        private Table tableButtons;
        private Table tableInfo;
        private UserTournament userTournament;

        public interface BottomPanelListener {
            void okClicked();

            void refuseClicked();

            void takeClicked();
        }

        private BottomPanel(TextureAtlas atlas) {
            DistanceFieldFont fontNeuropol = SRGame.getInstance().getFontNeuropol();
            this.soundClick = SRGame.getInstance().getSound(SRSounds.BUTTON_CLICK);
            this.soundBuy = SRGame.getInstance().getSound(SRSounds.BUY);
            this.background = new Image();
            this.background.setFillParent(true);
            this.background.setRegion(atlas.findRegion("get_tryes_bg"));
            this.background.setScaling(Scaling.stretch);
            addActor(this.background);
            this.root = new Table();
            this.root.setFillParent(true);
            addActor(this.root);
            this.line = new Image();
            this.line.setRegion(atlas.findRegion("get_tryes_line"));
            AdaptiveLabel.AdaptiveLabelStyle styleMsg = new AdaptiveLabel.AdaptiveLabelStyle();
            styleMsg.font = fontNeuropol;
            styleMsg.fontColor = new Color(-4194049);
            styleMsg.fontSize = 36.0f;
            this.labelGetTryes1 = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_TOURNAMENT_GET_TRYES_MENU_GET_TRYES_P1", new Object[0]), styleMsg);
            this.labelGetTrues2 = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_TOURNAMENT_GET_TRYES_MENU_GET_TRYES_P2", new Object[0]), styleMsg);
            this.labelNotEnough = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_TOURNAMENT_GET_TRYES_MENU_NOT_ENOUGH", new Object[0]), styleMsg);
            MoneyWidget.MoneyWidgetStyle stylePrice = MoneyWidget.MoneyWidgetStyle.newFlatDefault();
            stylePrice.font = fontNeuropol;
            stylePrice.fontSize = 36.0f;
            stylePrice.fontColorMoney = styleMsg.fontColor;
            stylePrice.fontColorDollar = styleMsg.fontColor;
            this.price = MoneyWidget.newInstance(stylePrice, Money.EMPTY, true);
            this.price.setCheckMoney(true);
            this.buttonTake = SRTextButton.newButton(SRTextButton.ButtonColor.GREEN, SRGame.getInstance().getString("L_TOURNAMENT_GET_TRYES_MENU_TAKE", new Object[0]), 24.0f);
            this.buttonTake.setSoundClick(null);
            this.buttonRefuse = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_TOURNAMENT_GET_TRYES_MENU_REFUSE", new Object[0]), 24.0f);
            this.buttonOk = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_TOURNAMENT_GET_TRYES_MENU_OK", new Object[0]));
            this.tableInfo = new Table();
            this.tableButtons = new Table();
            Table t = this.root;
            t.add(this.line).growX().height(2.0f).row();
            t.add(this.tableInfo).expand().row();
            t.add(this.tableButtons).expand();
            addListeners();
        }

        private void addListeners() {
            this.buttonTake.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.tournament.TournamentGetTryesMenu.BottomPanel.1
                @Override // mobi.sr.game.utils.observer.IObserver
                public void onEvent(Object sender, int event, Object... objects) {
                    if (event == 1) {
                        User user = SRGame.getInstance().getUser();
                        if (user.getMoney().checkMoney(BottomPanel.this.price.getPrice())) {
                            if (BottomPanel.this.soundBuy != null) {
                                BottomPanel.this.soundBuy.play();
                            }
                        } else if (BottomPanel.this.soundClick != null) {
                            BottomPanel.this.soundClick.play();
                        }
                        if (BottomPanel.this.listener != null) {
                            BottomPanel.this.listener.takeClicked();
                        }
                    }
                }
            });
            this.buttonRefuse.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.tournament.TournamentGetTryesMenu.BottomPanel.2
                @Override // mobi.sr.game.utils.observer.IObserver
                public void onEvent(Object sender, int event, Object... objects) {
                    if (event == 1 && BottomPanel.this.listener != null) {
                        BottomPanel.this.listener.refuseClicked();
                    }
                }
            });
            this.buttonOk.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.tournament.TournamentGetTryesMenu.BottomPanel.3
                @Override // mobi.sr.game.utils.observer.IObserver
                public void onEvent(Object sender, int event, Object... objects) {
                    if (event == 1 && BottomPanel.this.listener != null) {
                        BottomPanel.this.listener.okClicked();
                    }
                }
            });
        }

        public static BottomPanel newInstance(TextureAtlas atlas) {
            BottomPanel instance = new BottomPanel(atlas);
            return instance;
        }

        public void setUserTournament(UserTournament userTournament) {
            this.tableInfo.clear();
            this.tableButtons.clear();
            this.userTournament = userTournament;
            if (userTournament != null) {
                if (userTournament.isCanByuTry()) {
                    this.tableInfo.add(this.labelGetTryes1);
                    this.price.setPrice(userTournament.getTournament().getBase().getTryCost());
                    this.tableInfo.add(this.price).padLeft(8.0f);
                    this.tableInfo.add(this.labelGetTrues2);
                    this.tableButtons.add(this.buttonTake).padRight(64.0f);
                    this.tableButtons.add(this.buttonRefuse).padLeft(64.0f);
                    updateBuyButton();
                    return;
                }
                this.tableInfo.add(this.labelNotEnough);
                this.tableButtons.add(this.buttonOk);
                return;
            }
            this.tableInfo.add(this.labelNotEnough);
            this.tableButtons.add(this.buttonOk);
        }

        public void updateBuyButton() {
            if (this.userTournament == null || !this.userTournament.isCanByuTry()) {
                this.buttonTake.setDisabled(true);
                return;
            }
            User user = SRGame.getInstance().getUser();
            Money price = this.userTournament.getTournament().getBase().getTryCost();
            if (user.getMoney().checkMoney(price)) {
                this.buttonTake.setDisabled(false);
            } else if (SRUtils.moneyIsNotEnoughDollar(user, price)) {
                this.buttonTake.setDisabled(false);
            } else {
                this.buttonTake.setDisabled(true);
            }
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.background.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.background.getPrefHeight();
        }

        public void setListener(BottomPanelListener listener) {
            this.listener = listener;
        }
    }
}
