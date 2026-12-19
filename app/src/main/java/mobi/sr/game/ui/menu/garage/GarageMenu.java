package mobi.sr.game.ui.menu.garage;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.common.enums.UserType;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.CarNumberWidget;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.ImageButton;
import mobi.sr.game.ui.base.SRScrollPane;
import mobi.sr.game.ui.base.ScaleContainer;
import mobi.sr.game.ui.garage.GarageCarInfo;
import mobi.sr.game.ui.garage.HighlightButton;
import mobi.sr.game.ui.garage.main.CarInfoButton;
import mobi.sr.game.ui.garage.main.RaceHighlightButton;
import mobi.sr.game.ui.garage.main.SendToSocButton;
import mobi.sr.game.ui.garage.main.TournamentHighlightButton;
import mobi.sr.game.ui.garage.main.UpgradeWindowButton;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.ui.menu.engine.DynoButton;
import mobi.sr.game.ui.utils.SendListener;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.garage.Garage;
import mobi.sr.logic.tournament.ITournamentListener;
import mobi.sr.logic.tournament.Tournament;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class GarageMenu extends MenuBase implements IObserver, ITournamentListener {
    private HighlightButton buttonBank;
    private HighlightButton buttonBar;
    private HighlightButton buttonCity;
    private HighlightButton buttonInventory;
    private HighlightButton buttonMail;
    private ImageButton buttonNext;
    private ImageButton buttonPrev;
    private HighlightButton buttonRace;
    private RaceHighlightButton buttonRaceChallenge;
    private RaceHighlightButton buttonRaceNormal;
    private RaceHighlightButton buttonRaceTime;
    private RaceHighlightButton buttonRaceTop;
    private HighlightButton buttonSystemBank;
    private HighlightButton buttonTaxi;
    private TournamentHighlightButton buttonTournament;
    private HighlightButton buttonTuning;
    private HighlightButton buttonUpgrade;
    private boolean buttonsRaceVisible;
    private boolean buttonsUpgradeVisibleStage2;
    private GarageCarInfo carInfo;
    private CarInfoButton carInfoButton;
    private CarNumberWidget carNumberWidget;
    private ScaleContainer<CarNumberWidget> containerCarNumberWidget;
    private DynoButton dynoButton;
    private GarageMenuListener listener;
    private SRScrollPane pane;
    private SendToSocButton postToSocialButton;
    private SendListener sendListener;
    private Table table;
    private UpgradeWindowButton upgradeWindowButton;

    /* JADX INFO: loaded from: classes.dex */
    public static abstract class GarageMenuListener extends MenuBase.AbstractMenuBaseListener {
        public abstract void bankClicked();

        public abstract void barClicked();

        public abstract void chatClicked();

        public abstract void cityClicked();

        public abstract void dynoButtonClicked();

        public abstract void inventoryClicked();

        public abstract void inviteClicked();

        public abstract void mailClicked();

        public abstract void nextCar();

        public abstract void prevCar();

        public abstract void raceChallengeClicked();

        public abstract void raceNormalClicked();

        public abstract void raceTimeClicked();

        public abstract void raceTopClicked();

        public abstract void systemClicked();

        public abstract void tasksClicked();

        public abstract void taxiClicked();

        public abstract void topClicked();

        public abstract void tournamentClicked();

        public abstract void tuningClicked();

        @Deprecated
        public abstract void upgradeBodyClicked();

        @Deprecated
        public abstract void upgradeEngineClicked();

        public abstract void upgradeSelectClicked();

        @Deprecated
        public abstract void upgradeSuspensionClicked();

        public abstract void upgradeWindowButtonClicked();
    }

    public GarageMenu(GameStage stage) {
        super(stage, false);
        SRGame.getInstance().getPlatformApi();
        this.buttonRace = HighlightButton.newInstance(HighlightButton.HighlightButtonColor.GREEN, "icon_main_menu_race", SRGame.getInstance().getString("L_MAIN_MENU_RACE", new Object[0]), 20.0f);
        this.buttonRace.setPrefWidth(192.0f);
        this.buttonRace.setPrefHeight(220.0f);
        this.buttonRace.pack();
        this.buttonRaceNormal = RaceHighlightButton.newInstance(RaceHighlightButton.RaceHighlightButtonType.NORMAL);
        this.buttonRaceTop = RaceHighlightButton.newInstance(RaceHighlightButton.RaceHighlightButtonType.TOP);
        this.buttonRaceTime = RaceHighlightButton.newInstance(RaceHighlightButton.RaceHighlightButtonType.TIME);
        this.buttonRaceChallenge = RaceHighlightButton.newInstance(RaceHighlightButton.RaceHighlightButtonType.CHALLENGE);
        this.buttonRaceNormal.setVisible(false);
        this.buttonRaceTop.setVisible(false);
        this.buttonRaceTime.setVisible(false);
        this.buttonRaceChallenge.setVisible(false);
        this.buttonCity = HighlightButton.newInstance("icon_main_menu_city", SRGame.getInstance().getString("L_MAIN_MENU_CITY", new Object[0]));
        this.buttonTournament = TournamentHighlightButton.newInstance();
        this.buttonTaxi = HighlightButton.newInstance("icon_main_menu_taxi", SRGame.getInstance().getString("L_MAIN_MENU_TAXI", new Object[0]));
        this.buttonTuning = HighlightButton.newInstance("icon_main_menu_tuning", SRGame.getInstance().getString("L_MAIN_MENU_TUNING", new Object[0]));
        this.buttonUpgrade = HighlightButton.newInstance("icon_main_menu_upgrade", SRGame.getInstance().getString("L_MAIN_MENU_UPGRADE", new Object[0]));
        this.buttonBar = HighlightButton.newInstance("icon_main_menu_bar", SRGame.getInstance().getString("L_MAIN_MENU_BAR", new Object[0]));
        this.buttonMail = HighlightButton.newInstance("icon_main_menu_mail", SRGame.getInstance().getString("L_MAIN_MENU_MAIL", new Object[0]));
        this.buttonInventory = HighlightButton.newInstance("icon_main_menu_inventory", SRGame.getInstance().getString("L_MAIN_MENU_INVENTORY", new Object[0]));
        this.buttonBank = HighlightButton.newInstance("icon_main_menu_bank", SRGame.getInstance().getString("L_MAIN_MENU_BANK", new Object[0]));
        this.buttonSystemBank = HighlightButton.newInstance("icon_main_menu_bank", "System");
        this.buttonTuning.setVisible(false);
        this.upgradeWindowButton = UpgradeWindowButton.newInstance();
        addActor(this.upgradeWindowButton);
        this.carInfoButton = CarInfoButton.newInstance();
        this.carInfoButton.setName("first_action");
        this.postToSocialButton = SendToSocButton.newInstance();
        addActor(this.postToSocialButton);
        this.carInfo = GarageCarInfo.newInstance();
        this.carInfo.setName("second_action");
        addActor(this.carInfo);
        this.carNumberWidget = CarNumberWidget.newInstance();
        this.containerCarNumberWidget = new ScaleContainer<>(this.carNumberWidget);
        this.containerCarNumberWidget.setSize(330.0f, 70.0f);
        addActor(this.containerCarNumberWidget);
        this.dynoButton = DynoButton.newInstance();
        addActor(this.dynoButton);
        TextureAtlas atlas = (TextureAtlas) SRGame.getInstance().getResource().get("atlas/Common.pack");
        this.buttonPrev = ImageButton.newInstance(new TextureRegionDrawable(atlas.findRegion("button_shop_prev")), (Drawable) null);
        this.buttonPrev.setSize(this.buttonPrev.getPrefWidth(), this.buttonPrev.getPrefHeight());
        addActor(this.buttonPrev);
        this.buttonNext = ImageButton.newInstance(new TextureRegionDrawable(atlas.findRegion("button_shop_next")), (Drawable) null);
        this.buttonNext.setSize(this.buttonNext.getPrefWidth(), this.buttonNext.getPrefHeight());
        addActor(this.buttonNext);
        this.table = new Table();
        this.table.setX(0.0f);
        this.table.setY(0.0f);
        this.table.setWidth(getWidth());
        this.table.bottom().left();
        addActor(this.table);
        Table t = this.table;
        this.pane = new SRScrollPane(t);
        this.pane.setHeight((this.buttonRace.getHeight() + 8.0f) * 4.0f);
        this.pane.setTouchable(Touchable.childrenOnly);
        t.addActor(this.buttonRaceChallenge);
        t.addActor(this.buttonRaceTime);
        t.addActor(this.buttonRaceTop);
        t.addActor(this.buttonRaceNormal);
        t.addActor(this.buttonTuning);
        t.add(this.buttonRace).pad(4.0f).bottom();
        t.add(this.buttonCity).pad(4.0f).bottom();
        t.add(this.buttonTournament).pad(4.0f).bottom();
        t.add(this.buttonUpgrade).pad(4.0f).bottom();
        t.add(this.buttonMail).pad(4.0f).bottom();
        t.add(this.buttonInventory).pad(4.0f).bottom();
        t.add(this.buttonBank).pad(4.0f).bottom();
        if (SRGame.getInstance().getUser().getInfo().getType() == UserType.ADMIN) {
            t.add(this.buttonSystemBank).pad(4.0f).bottom();
        }
        addActor(this.pane);
        this.buttonsRaceVisible = false;
        this.buttonsUpgradeVisibleStage2 = false;
        addListeners();
    }

    public void dispose() {
        this.buttonTournament.dispose();
    }

    private void addListeners() {
        super.setListener(new MenuBase.MenuBaseListener() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.1
            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void backClicked() {
                GarageMenu.this.buttonClicked(new Runnable() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.1.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (GarageMenu.this.listener != null) {
                            GarageMenu.this.listener.backClicked();
                        }
                    }
                });
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onShow() {
                if (GarageMenu.this.listener != null) {
                    GarageMenu.this.listener.onShow();
                }
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onHide() {
                if (GarageMenu.this.listener != null) {
                    GarageMenu.this.listener.onHide();
                }
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onPreShow() {
                if (GarageMenu.this.listener != null) {
                    GarageMenu.this.listener.onPreShow();
                }
            }
        });
        this.upgradeWindowButton.setListener(new UpgradeWindowButton.UpgradeWindowButtonListener() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.2
            @Override // mobi.sr.game.ui.base.buttons.SRRoundButton.RoundButtonListener
            public void clicked() {
                if (GarageMenu.this.listener != null) {
                    GarageMenu.this.listener.upgradeWindowButtonClicked();
                }
            }
        });
        this.buttonRace.addListener(new ClickListener() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.3
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (GarageMenu.this.buttonsRaceVisible) {
                    GarageMenu.this.hideRaceButtons();
                } else {
                    GarageMenu.this.showRaceButtons();
                }
            }
        });
        this.buttonRaceNormal.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.4
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    GarageMenu.this.buttonClicked(new Runnable() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.4.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (GarageMenu.this.listener != null) {
                                GarageMenu.this.listener.raceNormalClicked();
                            }
                        }
                    });
                }
            }
        });
        this.buttonRaceTop.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.5
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    GarageMenu.this.buttonClicked(new Runnable() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.5.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (GarageMenu.this.listener != null) {
                                GarageMenu.this.listener.raceTopClicked();
                            }
                        }
                    });
                }
            }
        });
        this.buttonRaceTime.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.6
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    GarageMenu.this.buttonClicked(new Runnable() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.6.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (GarageMenu.this.listener != null) {
                                GarageMenu.this.listener.raceTimeClicked();
                            }
                        }
                    });
                }
            }
        });
        this.buttonRaceChallenge.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.7
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    GarageMenu.this.buttonClicked(new Runnable() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.7.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (GarageMenu.this.listener != null) {
                                GarageMenu.this.listener.raceChallengeClicked();
                            }
                        }
                    });
                }
            }
        });
        this.buttonCity.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.8
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    GarageMenu.this.buttonClicked(new Runnable() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.8.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (GarageMenu.this.listener != null) {
                                GarageMenu.this.listener.cityClicked();
                            }
                        }
                    });
                }
            }
        });
        this.buttonTournament.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.9
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    GarageMenu.this.buttonClicked(new Runnable() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.9.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (GarageMenu.this.listener != null) {
                                GarageMenu.this.listener.tournamentClicked();
                            }
                        }
                    });
                }
            }
        });
        this.buttonTaxi.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.10
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    GarageMenu.this.buttonClicked(new Runnable() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.10.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (GarageMenu.this.listener != null) {
                                GarageMenu.this.listener.taxiClicked();
                            }
                        }
                    });
                }
            }
        });
        this.buttonTuning.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.11
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    GarageMenu.this.buttonClicked(new Runnable() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.11.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (GarageMenu.this.listener != null) {
                                GarageMenu.this.listener.tuningClicked();
                            }
                        }
                    });
                }
            }
        });
        this.buttonUpgrade.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.12
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    GarageMenu.this.buttonClicked(new Runnable() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.12.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (GarageMenu.this.listener != null) {
                                GarageMenu.this.listener.upgradeSelectClicked();
                            }
                        }
                    });
                }
            }
        });
        this.buttonBar.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.13
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    GarageMenu.this.buttonClicked(new Runnable() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.13.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (GarageMenu.this.listener != null) {
                                GarageMenu.this.listener.barClicked();
                            }
                        }
                    });
                }
            }
        });
        this.buttonMail.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.14
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    GarageMenu.this.buttonClicked(new Runnable() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.14.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (GarageMenu.this.listener != null) {
                                GarageMenu.this.listener.mailClicked();
                            }
                        }
                    });
                }
            }
        });
        this.buttonInventory.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.15
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    GarageMenu.this.buttonClicked(new Runnable() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.15.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (GarageMenu.this.listener != null) {
                                GarageMenu.this.listener.inventoryClicked();
                            }
                        }
                    });
                }
            }
        });
        this.buttonBank.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.16
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    GarageMenu.this.buttonClicked(new Runnable() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.16.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (GarageMenu.this.listener != null) {
                                GarageMenu.this.listener.bankClicked();
                            }
                        }
                    });
                }
            }
        });
        this.buttonSystemBank.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.17
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    GarageMenu.this.buttonClicked(new Runnable() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.17.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (GarageMenu.this.listener != null) {
                                GarageMenu.this.listener.systemClicked();
                            }
                        }
                    });
                }
            }
        });
        this.buttonPrev.addListener(new ClickListener() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.18
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (GarageMenu.this.listener != null) {
                    GarageMenu.this.listener.prevCar();
                }
            }
        });
        this.buttonNext.addListener(new ClickListener() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.19
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (GarageMenu.this.listener != null) {
                    GarageMenu.this.listener.nextCar();
                }
            }
        });
        this.carInfoButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.20
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    GarageMenu.this.buttonClicked(new Runnable() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.20.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (GarageMenu.this.carInfo.isVisible()) {
                                GarageMenu.this.hideCarInfo();
                            } else {
                                GarageMenu.this.showCarInfo();
                            }
                        }
                    });
                }
            }
        });
        this.dynoButton.setListener(new DynoButton.DynoButtonListener() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.21
            @Override // mobi.sr.game.ui.base.buttons.SRRoundButton.RoundButtonListener
            public void clicked() {
                if (GarageMenu.this.listener != null) {
                    GarageMenu.this.listener.dynoButtonClicked();
                }
            }
        });
        this.postToSocialButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.22
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    GarageMenu.this.buttonClicked(new Runnable() { // from class: mobi.sr.game.ui.menu.garage.GarageMenu.22.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (GarageMenu.this.sendListener != null) {
                                GarageMenu.this.sendListener.sent();
                            }
                        }
                    });
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void buttonClicked(Runnable action) {
        if (action == null) {
            throw new IllegalArgumentException("action cannot be null");
        }
        float timeWait = 0.0f;
        boolean needsWait = false | this.buttonsRaceVisible;
        if (this.buttonsRaceVisible) {
            timeWait = Math.max(0.0f, 0.35f);
            hideRaceButtons();
        }
        if (needsWait) {
            Touchable lastTouchable = getTouchable();
            setTouchable(Touchable.disabled);
            addAction(Actions.sequence(Actions.delay(timeWait), Actions.touchable(lastTouchable), Actions.run(action)));
            return;
        }
        action.run();
    }

    public void updateInfo(UserCar car) {
        if (car == null) {
            this.containerCarNumberWidget.setVisible(false);
            this.upgradeWindowButton.update(null);
        } else {
            this.carInfo.setInfo(car);
            this.containerCarNumberWidget.setVisible(true);
            this.carNumberWidget.setCarNumber(car.getNumber());
            this.upgradeWindowButton.update(car);
        }
        if (SRGame.getInstance().getUser().getGarage().getCars().size() > 1) {
            this.buttonNext.setVisible(true);
            this.buttonPrev.setVisible(true);
        } else {
            this.buttonNext.setVisible(false);
            this.buttonPrev.setVisible(false);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showRaceButtons() {
        float x = this.buttonRace.getX();
        float y = (this.buttonRace.getY() + this.buttonRace.getHeight()) - this.buttonRaceNormal.getHeight();
        float height = this.buttonRaceNormal.getHeight();
        this.buttonRaceNormal.setPosition(x, y);
        this.buttonRaceTop.setPosition(x, y);
        this.buttonRaceTime.setPosition(x, y);
        this.buttonRaceChallenge.setPosition(x, y);
        this.buttonRaceNormal.setVisible(true);
        this.buttonRaceTop.setVisible(true);
        this.buttonRaceTime.setVisible(true);
        this.buttonRaceChallenge.setVisible(true);
        this.buttonRaceNormal.setTouchable(Touchable.disabled);
        this.buttonRaceTop.setTouchable(Touchable.disabled);
        this.buttonRaceTime.setTouchable(Touchable.disabled);
        this.buttonRaceChallenge.setTouchable(Touchable.disabled);
        this.buttonRaceNormal.clearActions();
        this.buttonRaceTop.clearActions();
        this.buttonRaceTime.clearActions();
        this.buttonRaceChallenge.clearActions();
        this.buttonRaceNormal.addAction(Actions.sequence(Actions.moveTo(x, ((height + 4.0f) * 4.0f) + y, 0.35f, Interpolation.exp10), Actions.touchable(Touchable.enabled)));
        this.buttonRaceChallenge.addAction(Actions.sequence(Actions.moveTo(x, ((height + 4.0f) * 3.0f) + y, 0.35f, Interpolation.exp10), Actions.touchable(Touchable.enabled)));
        this.buttonRaceTop.addAction(Actions.sequence(Actions.moveTo(x, ((height + 4.0f) * 2.0f) + y, 0.35f, Interpolation.exp10), Actions.touchable(Touchable.enabled)));
        this.buttonRaceTime.addAction(Actions.sequence(Actions.moveTo(x, ((height + 4.0f) * 1.0f) + y, 0.35f, Interpolation.exp10), Actions.touchable(Touchable.enabled)));
        this.buttonRaceNormal.setEnableAutoControl(true);
        this.buttonRaceTop.setEnableAutoControl(true);
        this.buttonRaceTime.setEnableAutoControl(true);
        this.buttonRaceChallenge.setEnableAutoControl(true);
        this.buttonRaceNormal.showCooldown();
        this.buttonRaceTop.showCooldown();
        this.buttonRaceTime.showCooldown();
        this.buttonRaceChallenge.showCooldown();
        this.buttonsRaceVisible = true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hideRaceButtons() {
        float x = this.buttonRace.getX();
        float y = (this.buttonRace.getY() + this.buttonRace.getHeight()) - this.buttonRaceNormal.getHeight();
        this.buttonRaceNormal.setTouchable(Touchable.disabled);
        this.buttonRaceTop.setTouchable(Touchable.disabled);
        this.buttonRaceTime.setTouchable(Touchable.disabled);
        this.buttonRaceChallenge.setTouchable(Touchable.disabled);
        this.buttonRaceNormal.clearActions();
        this.buttonRaceTop.clearActions();
        this.buttonRaceTime.clearActions();
        this.buttonRaceChallenge.clearActions();
        this.buttonRaceNormal.addAction(Actions.sequence(Actions.moveTo(x, y, 0.35f, Interpolation.exp10), Actions.visible(false)));
        this.buttonRaceTop.addAction(Actions.sequence(Actions.moveTo(x, y, 0.35f, Interpolation.exp10), Actions.visible(false)));
        this.buttonRaceTime.addAction(Actions.sequence(Actions.moveTo(x, y, 0.35f, Interpolation.exp10), Actions.visible(false)));
        this.buttonRaceChallenge.addAction(Actions.sequence(Actions.moveTo(x, y, 0.35f, Interpolation.exp10), Actions.visible(false)));
        this.buttonRaceNormal.setEnableAutoControl(false);
        this.buttonRaceTop.setEnableAutoControl(false);
        this.buttonRaceTime.setEnableAutoControl(false);
        this.buttonRaceChallenge.setEnableAutoControl(false);
        this.buttonRaceNormal.hideCooldown();
        this.buttonRaceTop.hideCooldown();
        this.buttonRaceTime.hideCooldown();
        this.buttonRaceChallenge.hideCooldown();
        this.buttonsRaceVisible = false;
    }

    @Override // mobi.sr.game.ui.menu.MenuBase, mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        this.buttonRace.setHighlighted((this.buttonRaceNormal.isDisabled() && this.buttonRaceTop.isDisabled() && this.buttonRaceTime.isDisabled() && this.buttonRaceChallenge.isDisabled()) ? false : true);
    }

    public UpgradeWindowButton getUpgradeWindowButton() {
        return this.upgradeWindowButton;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        float width = getWidth();
        float height = getHeight();
        this.pane.setWidth(width - this.pane.getX());
        this.upgradeWindowButton.setPosition(width - 500.0f, height - 270.0f);
        this.carInfoButton.setPosition(width - 720.0f, height - 250.0f);
        this.postToSocialButton.setPosition(width - 720.0f, height - 250.0f);
        this.dynoButton.setPosition(width - 300.0f, height - 350.0f);
        this.containerCarNumberWidget.setPosition(15.0f, ((getHeight() - this.carInfo.getHeight()) - this.containerCarNumberWidget.getHeight()) - 5.0f);
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        updateInfo(SRGame.getInstance().getUser().getGarage().getCurrentCar());
        super.show(handler);
        float width = getWidth();
        float height = getHeight();
        this.pane.setSize(width, height);
        this.pane.setPosition(0.0f, -this.pane.getHeight());
        this.buttonRace.setPosition(4.0f, -this.pane.getHeight());
        this.pane.addAction(Actions.moveTo(0.0f, 0.0f, 0.2f, VISIBLE_INTERPOLATION));
        this.buttonRace.addAction(Actions.moveTo(4.0f, 4.0f, 0.2f, VISIBLE_INTERPOLATION));
        this.upgradeWindowButton.show();
        this.carInfoButton.show();
        this.postToSocialButton.show();
        this.dynoButton.show();
        this.buttonPrev.setPosition(-this.buttonPrev.getWidth(), (height * 0.5f) - (this.buttonPrev.getHeight() * 0.5f));
        this.buttonNext.setPosition(width, (height * 0.5f) - (this.buttonNext.getHeight() * 0.5f));
        this.carInfo.setPosition(0.0f, getHeight());
        this.carInfo.hideWidget();
        this.carNumberWidget.addAction(Actions.alpha(0.0f));
        this.carNumberWidget.setVisible(false);
        showSelectCarButtons();
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        this.pane.addAction(Actions.moveTo(0.0f, -this.pane.getHeight(), 0.2f, VISIBLE_INTERPOLATION));
        this.buttonRace.addAction(Actions.moveTo(4.0f, -this.pane.getHeight(), 0.2f, VISIBLE_INTERPOLATION));
        if (this.buttonsRaceVisible) {
            hideRaceButtons();
        }
        hideCarInfo();
        this.upgradeWindowButton.hide();
        this.carInfoButton.hide();
        this.postToSocialButton.hide();
        this.dynoButton.hide();
        hideSelectCarButtons();
    }

    public void showCarInfoWidget() {
        if (this.carInfo.isHiding()) {
            showCarInfo();
        } else {
            hideCarInfo();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hideCarInfo() {
        this.carInfo.hideWidget();
        this.carNumberWidget.clearActions();
        this.carNumberWidget.addAction(Actions.sequence(Actions.alpha(0.0f, 0.2f), Actions.hide()));
        this.upgradeWindowButton.show();
        this.dynoButton.show();
        this.postToSocialButton.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showCarInfo() {
        try {
            updateInfo(SRGame.getInstance().getUser().getGarage().getCurrentCar());
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.containerCarNumberWidget.setPosition(15.0f, ((getHeight() - this.carInfo.getHeight()) - this.containerCarNumberWidget.getHeight()) - 5.0f);
        this.carInfo.showWidget();
        this.carNumberWidget.clearActions();
        this.carNumberWidget.addAction(Actions.sequence(Actions.show(), Actions.alpha(1.0f, 0.2f)));
        this.upgradeWindowButton.hide();
        this.dynoButton.hide();
        this.postToSocialButton.hide();
    }

    public boolean isCarInfoVisible() {
        return this.carInfo.isVisible();
    }

    private void hideSelectCarButtons() {
        float width = getWidth();
        float height = getHeight();
        this.buttonPrev.clearActions();
        this.buttonNext.clearActions();
        this.buttonPrev.addAction(Actions.moveTo(-this.buttonPrev.getWidth(), (height * 0.5f) - (this.buttonNext.getHeight() * 0.5f)));
        this.buttonNext.addAction(Actions.moveTo(width, (height * 0.5f) - (this.buttonNext.getHeight() * 0.5f)));
    }

    private void showSelectCarButtons() {
        float width = getWidth();
        float height = getHeight();
        this.buttonPrev.clearActions();
        this.buttonNext.clearActions();
        this.buttonPrev.addAction(moveToAction(16.0f, (height * 0.5f) - (this.buttonPrev.getHeight() * 0.5f)));
        this.buttonNext.addAction(moveToAction((width - this.buttonNext.getWidth()) - 20.0f, (height * 0.5f) - (this.buttonNext.getHeight() * 0.5f)));
    }

    public void setUnreadMessagesCount(int unreadCount) {
        this.buttonMail.setHighlighted(unreadCount > 0);
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public float getBorderLeft() {
        return super.getBorderLeft();
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public float getBorderRight() {
        return super.getBorderRight();
    }

    public void setListener(GarageMenuListener listener) {
        this.listener = listener;
    }

    @Override // mobi.sr.logic.tournament.ITournamentListener
    public void onTournamentStart(Tournament tournament) {
        this.buttonTournament.onTournamentStart(tournament);
    }

    @Override // mobi.sr.logic.tournament.ITournamentListener
    public void onTournamentSchedule(Tournament tournament) {
        this.buttonTournament.onTournamentSchedule(tournament);
    }

    @Override // mobi.sr.logic.tournament.ITournamentListener
    public void onTournamentFinish(Tournament tournament) {
        this.buttonTournament.onTournamentFinish(tournament);
    }

    @Override // mobi.sr.game.utils.observer.IObserver
    public void onEvent(Object object, int event, Object... params) {
        if (object instanceof User) {
            updateInfo(((User) object).getGarage().getCurrentCar());
        } else if (object instanceof Garage) {
            updateInfo(((Garage) object).getCurrentCar());
        }
    }

    public void setSendListener(SendListener listener) {
        this.sendListener = listener;
    }
}
