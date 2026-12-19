package mobi.sr.game.ui.tournament;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Scaling;
import java.util.List;
import mobi.sr.game.SRGame;
import mobi.sr.game.logic.CarClasses;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.tournament.Tournament;
import mobi.sr.logic.tournament.TournamentStatus;
import mobi.sr.logic.tournament.TournamentTopItem;
import mobi.sr.logic.tournament.UserTournament;

/* JADX INFO: loaded from: classes3.dex */
public class TournamentWidget extends Container {
    private Image background;
    private SRTextButton buttonContinueGreen;
    private SRTextButton buttonContinueYellow;
    private SRTextButton buttonMoreInfo;
    private CompletedWidget completedWidget;
    private final Drawable drawableBgActive;
    private final Drawable drawableBgFuture;
    private final Drawable drawableBgLose;
    private final Drawable drawableBgNormal;
    private final Drawable drawableBgPast;
    private final Drawable drawableBgWin;
    private InProgressWidget inProgressWidget;
    private AdaptiveLabel labelTitle;
    private TournamentWidgetListener listener;
    private Table root;
    private ScheduledWidget scheduledWidget;
    private AdaptiveLabel.AdaptiveLabelStyle styleTitleBlack;
    private AdaptiveLabel.AdaptiveLabelStyle styleTitleGray;
    private AdaptiveLabel.AdaptiveLabelStyle styleTitleWhite;
    private AdaptiveLabel.AdaptiveLabelStyle styleTitleYellow;
    private Tournament tournament;
    private boolean updateTimerEnd;
    private boolean updateTimerStart;
    private UserTournament userTournament;
    private WinWidget winWidget;

    public interface TournamentWidgetListener {
        void continueClicked(TournamentWidget tournamentWidget);

        void moreInfoClicked(TournamentWidget tournamentWidget);
    }

    private TournamentWidget() {
        TextureAtlas atlasTournament = SRGame.getInstance().getAtlas("atlas/Tournament.pack");
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        this.drawableBgActive = new TextureRegionDrawable(atlasTournament.findRegion("tournament_widget_active_bg"));
        this.drawableBgFuture = new TextureRegionDrawable(atlasTournament.findRegion("tournament_widget_future_bg"));
        this.drawableBgLose = new TextureRegionDrawable(atlasTournament.findRegion("tournament_widget_lose_bg"));
        this.drawableBgNormal = new TextureRegionDrawable(atlasTournament.findRegion("tournament_widget_normal_bg"));
        this.drawableBgPast = new TextureRegionDrawable(atlasTournament.findRegion("tournament_widget_past_bg"));
        this.drawableBgWin = new TextureRegionDrawable(atlasTournament.findRegion("tournament_widget_win_bg"));
        this.background = new Image();
        this.background.setFillParent(true);
        this.background.setDrawable(this.drawableBgPast);
        addActor(this.background);
        this.root = new Table();
        this.root.setFillParent(true);
        this.root.pad(52.0f, 50.0f, 40.0f, 50.0f);
        addActor(this.root);
        AdaptiveLabel.AdaptiveLabelStyle styleTitleBase = new AdaptiveLabel.AdaptiveLabelStyle();
        styleTitleBase.font = fontTahoma;
        styleTitleBase.fontSize = 32.0f;
        this.styleTitleBlack = new AdaptiveLabel.AdaptiveLabelStyle(styleTitleBase);
        this.styleTitleBlack.fontColor = Color.BLACK;
        this.styleTitleGray = new AdaptiveLabel.AdaptiveLabelStyle(styleTitleBase);
        this.styleTitleGray.fontColor = new Color(2088863231);
        this.styleTitleWhite = new AdaptiveLabel.AdaptiveLabelStyle(styleTitleBase);
        this.styleTitleWhite.fontColor = Color.WHITE;
        this.styleTitleYellow = new AdaptiveLabel.AdaptiveLabelStyle(styleTitleBase);
        this.styleTitleYellow.fontColor = new Color(-977153);
        this.labelTitle = AdaptiveLabel.newInstance(this.styleTitleGray);
        this.labelTitle.setAlignment(1);
        this.scheduledWidget = ScheduledWidget.newInstance();
        this.inProgressWidget = InProgressWidget.newInstance();
        this.completedWidget = CompletedWidget.newInstance();
        this.winWidget = WinWidget.newInstance();
        this.buttonMoreInfo = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_TOURNAMENT_WIDGET_MORE_INFO", new Object[0]), 20.0f);
        this.buttonContinueGreen = SRTextButton.newButton(SRTextButton.ButtonColor.GREEN, SRGame.getInstance().getString("L_TOURNAMENT_WIDGET_CONTINUE", new Object[0]), 20.0f);
        this.buttonContinueYellow = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_TOURNAMENT_WIDGET_CONTINUE", new Object[0]), 20.0f);
        this.updateTimerEnd = false;
        this.updateTimerStart = false;
        addListeners();
    }

    private void addListeners() {
        this.buttonMoreInfo.addObserver(new IObserver() { // from class: mobi.sr.game.ui.tournament.TournamentWidget.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && TournamentWidget.this.listener != null) {
                    TournamentWidget.this.listener.moreInfoClicked(TournamentWidget.this);
                }
            }
        });
        this.buttonContinueGreen.addObserver(new IObserver() { // from class: mobi.sr.game.ui.tournament.TournamentWidget.2
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && TournamentWidget.this.listener != null) {
                    TournamentWidget.this.listener.continueClicked(TournamentWidget.this);
                }
            }
        });
        this.buttonContinueYellow.addObserver(new IObserver() { // from class: mobi.sr.game.ui.tournament.TournamentWidget.3
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && TournamentWidget.this.listener != null) {
                    TournamentWidget.this.listener.continueClicked(TournamentWidget.this);
                }
            }
        });
    }

    public static TournamentWidget newInstance(UserTournament userTournament) {
        TournamentWidget instance = new TournamentWidget();
        instance.setUserTournament(userTournament);
        return instance;
    }

    public static TournamentWidget newInstance(Tournament tournament) {
        TournamentWidget instance = new TournamentWidget();
        instance.setTournament(tournament);
        return instance;
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        if (this.updateTimerEnd && getUserTournament() != null) {
            long time = getUserTournament().getRemainTime();
            this.inProgressWidget.setRemainTime(time);
            if (time == 0) {
                this.updateTimerEnd = false;
            }
        }
        if (this.updateTimerStart && getUserTournament() != null) {
            long time2 = getUserTournament().getRemainTime();
            this.scheduledWidget.setRemainTime(time2);
            if (time2 == 0) {
                this.updateTimerStart = false;
            }
        }
    }

    private static final int getPlace(List<TournamentTopItem> top, long userId) {
        if (top == null) {
            return -1;
        }
        if (top.size() >= 1 && top.get(0).getId() == userId) {
            return 1;
        }
        if (top.size() < 2 || top.get(1).getId() != userId) {
            return (top.size() < 3 || top.get(2).getId() != userId) ? -1 : 3;
        }
        return 2;
    }

    @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        this.updateTimerEnd = false;
        this.updateTimerStart = false;
        this.root.clear();
        this.root.top();
        this.background.setDrawable(this.drawableBgPast);
        UserTournament userTournament = getUserTournament();
        Tournament tournament = getTournament();
        if (tournament != null) {
            TournamentStatus status = tournament.getStatus();
            Table t = this.root;
            this.labelTitle.setText(tournament.getName());
            t.add(this.labelTitle).height(78.0f).padBottom(24.0f).growX().row();
            if (status == TournamentStatus.SCHEDULED) {
                this.updateTimerStart = true;
                this.background.setDrawable(this.drawableBgFuture);
                this.labelTitle.setStyle(this.styleTitleWhite);
                if (userTournament != null) {
                    this.scheduledWidget.setRemainTime(userTournament.getRemainTime());
                } else {
                    this.scheduledWidget.setRemainTime(0L);
                }
                this.scheduledWidget.setCarClasses(tournament.getBase().getCarClass());
                this.scheduledWidget.setHpt(tournament.getBase().getHpt());
                t.add(this.scheduledWidget).grow().top().row();
                t.add(this.buttonMoreInfo).padTop(8.0f).row();
                return;
            }
            if (status == TournamentStatus.IN_PROGRESS) {
                this.inProgressWidget.updateWidget(userTournament);
                if (userTournament != null) {
                    this.updateTimerEnd = true;
                }
                if (userTournament.isRegistered()) {
                    if (userTournament.isCanByuTry() || !userTournament.isLost()) {
                        this.background.setDrawable(this.drawableBgActive);
                        this.labelTitle.setStyle(this.styleTitleYellow);
                        t.add(this.inProgressWidget).grow().top().row();
                        if (userTournament.isCanRace(SRGame.getInstance().getUser())) {
                            t.add(this.buttonContinueGreen).padTop(8.0f).row();
                            return;
                        }
                        return;
                    }
                    this.background.setDrawable(this.drawableBgLose);
                    this.labelTitle.setStyle(this.styleTitleYellow);
                    t.add(this.inProgressWidget).grow().top().row();
                    t.add(this.buttonContinueYellow).padTop(8.0f).row();
                    return;
                }
                this.background.setDrawable(this.drawableBgNormal);
                this.labelTitle.setStyle(this.styleTitleYellow);
                t.add(this.inProgressWidget).grow().top().row();
                if (userTournament.isCanRegister(SRGame.getInstance().getUser())) {
                    t.add(this.buttonMoreInfo).padTop(8.0f).row();
                    return;
                }
                return;
            }
            if (status == TournamentStatus.FINISHED) {
                List<TournamentTopItem> top = tournament.getTop();
                int place = getPlace(top, SRGame.getInstance().getUser().getId());
                if (place >= 1 && place <= 3) {
                    this.background.setDrawable(this.drawableBgWin);
                    this.labelTitle.setStyle(this.styleTitleBlack);
                    this.winWidget.setPlace(place);
                    t.add(this.winWidget).grow().row();
                    t.add(this.buttonMoreInfo).padTop(8.0f).row();
                    return;
                }
                this.background.setDrawable(this.drawableBgPast);
                this.labelTitle.setStyle(this.styleTitleGray);
                t.add(this.completedWidget).grow().row();
                t.add(this.buttonMoreInfo).padTop(8.0f).row();
                return;
            }
            if (status == TournamentStatus.NONE || status == null) {
            }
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

    public void setUserTournament(UserTournament userTournament) {
        if (userTournament != null) {
            this.userTournament = userTournament;
            this.tournament = userTournament.getTournament();
        } else {
            this.userTournament = null;
            this.tournament = null;
        }
        updateWidget();
    }

    public void setTournament(Tournament tournament) {
        this.userTournament = null;
        this.tournament = tournament;
        updateWidget();
    }

    public UserTournament getUserTournament() {
        return this.userTournament;
    }

    public Tournament getTournament() {
        return this.tournament;
    }

    public void setListener(TournamentWidgetListener listener) {
        this.listener = listener;
    }

    public static class RequiredParametersWidget extends Table {
        private AdaptiveLabel labelClasses;
        private AdaptiveLabel labelHpt;
        private Table listClasses;
        private AdaptiveLabel.AdaptiveLabelStyle styleClassWhite;
        private AdaptiveLabel.AdaptiveLabelStyle styleTextBlue;
        private AdaptiveLabel.AdaptiveLabelStyle styleTextYellow;
        private final TextureAtlas atlas = SRGame.getInstance().getAtlasCommon();

        public RequiredParametersWidget() {
            DistanceFieldFont font = SRGame.getInstance().getFontTahoma();
            this.styleClassWhite = new AdaptiveLabel.AdaptiveLabelStyle();
            this.styleClassWhite.font = font;
            this.styleClassWhite.fontColor = Color.WHITE;
            this.styleClassWhite.fontSize = 32.0f;
            this.styleTextYellow = new AdaptiveLabel.AdaptiveLabelStyle();
            this.styleTextYellow.font = font;
            this.styleTextYellow.fontColor = new Color(-1042433);
            this.styleTextYellow.fontSize = 34.0f;
            this.styleTextBlue = new AdaptiveLabel.AdaptiveLabelStyle();
            this.styleTextBlue.font = font;
            this.styleTextBlue.fontColor = new Color(-1983119361);
            this.styleTextBlue.fontSize = 34.0f;
            this.labelClasses = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_TOURNAMENT_WIDGET_REQ_CLASS", new Object[0]), this.styleTextYellow);
            this.labelClasses.setAlignment(1);
            this.listClasses = new Table();
            this.listClasses.defaults().padLeft(12.0f).padRight(12.0f);
            this.listClasses.left();
            this.labelHpt = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_TOURNAMENT_WIDGET_REQ_HPT", new Object[0]), this.styleTextYellow);
            this.labelHpt.setAlignment(1);
        }

        public static RequiredParametersWidget newInstance() {
            RequiredParametersWidget instance = new RequiredParametersWidget();
            return instance;
        }

        public void setStyleBlue() {
            this.labelClasses.setStyle(this.styleTextBlue);
            this.labelHpt.setStyle(this.styleTextBlue);
        }

        public void setStyleYellow() {
            this.labelClasses.setStyle(this.styleTextYellow);
            this.labelHpt.setStyle(this.styleTextYellow);
        }

        public void setCarClasses(List<String> list) {
            clear();
            this.listClasses.clear();
            if (list != null && !list.isEmpty()) {
                add(this.labelClasses).padBottom(10.0f).row();
                add(this.listClasses).center().row();
                for (String carClass : list) {
                    String icon = CarClasses.getClassLargeIcon(carClass);
                    if (icon != null) {
                        Image image = new Image();
                        image.setRegion(this.atlas.findRegion(icon));
                        this.listClasses.add(image).size(64.0f).padRight(8.0f);
                    } else {
                        AdaptiveLabel label = AdaptiveLabel.newInstance(carClass.toUpperCase().trim(), this.styleClassWhite);
                        this.listClasses.add(label).size(64.0f).padRight(8.0f);
                    }
                }
            }
        }

        public void setCarHpt(int hpt) {
            if (hpt > 0) {
                this.labelHpt.setFormatText(SRGame.getInstance().getString("L_TOURNAMENT_WIDGET_REQ_HPT", new Object[0]), Integer.valueOf(hpt));
                add(this.labelHpt).padBottom(10.0f).row();
            }
        }
    }

    public static class TimerWidget extends Table {
        private SRUtils.FormattedTime formattedTime;
        private AdaptiveLabel labelDay;
        private AdaptiveLabel labelDayText;
        private AdaptiveLabel labelHour;
        private AdaptiveLabel labelMin;
        private AdaptiveLabel labelSec;
        private AdaptiveLabel labelSp1;
        private AdaptiveLabel labelSp2;
        private AdaptiveLabel labelTitle;
        private Table table;
        private int tsec;

        protected TimerWidget(String title, Color colorTitle, Color colorTimer) {
            DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
            DistanceFieldFont fontNeuropol = SRGame.getInstance().getFontNeuropol();
            AdaptiveLabel.AdaptiveLabelStyle styleTitle = new AdaptiveLabel.AdaptiveLabelStyle();
            styleTitle.font = fontTahoma;
            styleTitle.fontColor = colorTitle;
            styleTitle.fontSize = 34.0f;
            this.labelTitle = AdaptiveLabel.newInstance(title, styleTitle);
            this.table = new Table();
            add(this.labelTitle).padTop(24.0f).padBottom(16.0f).row();
            add(this.table);
            AdaptiveLabel.AdaptiveLabelStyle styleTimer = new AdaptiveLabel.AdaptiveLabelStyle();
            styleTimer.font = fontNeuropol;
            styleTimer.fontColor = colorTimer;
            styleTimer.fontSize = 48.0f;
            AdaptiveLabel.AdaptiveLabelStyle styleDayText = new AdaptiveLabel.AdaptiveLabelStyle();
            styleDayText.font = fontTahoma;
            styleDayText.fontColor = colorTimer;
            styleDayText.fontSize = 24.0f;
            this.labelDay = AdaptiveLabel.newInstance(styleTimer);
            this.labelDayText = AdaptiveLabel.newInstance(styleDayText);
            this.labelHour = AdaptiveLabel.newInstance(styleTimer);
            this.labelHour.setAlignment(1);
            this.labelSp1 = AdaptiveLabel.newInstance(":", styleTimer);
            this.labelMin = AdaptiveLabel.newInstance(styleTimer);
            this.labelMin.setAlignment(1);
            this.labelSp2 = AdaptiveLabel.newInstance(":", styleTimer);
            this.labelSec = AdaptiveLabel.newInstance(styleTimer);
            this.labelSec.setAlignment(1);
            this.formattedTime = new SRUtils.FormattedTime();
            this.tsec = -1;
        }

        public static TimerWidget newInstance(String title, Color colorTitle, Color colorTimer) {
            TimerWidget instance = new TimerWidget(title, colorTitle, colorTimer);
            return instance;
        }

        public void setRemainTime(long time) {
            SRUtils.FormattedTime ft = this.formattedTime;
            SRUtils.formatTime(ft, time);
            if (this.tsec != ft.timeSec) {
                this.tsec = (int) ft.timeSec;
                this.table.clear();
                if (ft.timeDay > 0) {
                    this.labelDay.setValue(ft.timeDay);
                    if (ft.timeDay == 1) {
                        this.labelDayText.setText(SRGame.getInstance().getString("L_DATE_DAY", new Object[0]));
                    } else {
                        this.labelDayText.setText(SRGame.getInstance().getString("L_DATE_DAYS", new Object[0]));
                    }
                    this.table.add(this.labelDay).row();
                    this.table.add(this.labelDayText).row();
                    return;
                }
                if (ft.partHour > 0) {
                    this.labelHour.setFormatText("%02d", Long.valueOf(ft.partHour));
                    this.table.add(this.labelHour).minWidth(110.0f);
                    this.table.add(this.labelSp1);
                }
                this.labelMin.setFormatText("%02d", Long.valueOf(ft.partMin));
                this.table.add(this.labelMin).minWidth(110.0f);
                this.table.add(this.labelSp2);
                this.labelSec.setFormatText("%02d", Long.valueOf(ft.partSec));
                this.table.add(this.labelSec).minWidth(110.0f);
            }
        }
    }

    public static class InProgressWidget extends Table {
        private Image imageLine;
        private AdaptiveLabel labelHasNoTryes;
        private AdaptiveLabel labelRegistered;
        private AdaptiveLabel labelUnsuitableCar;
        private RequiredParametersWidget requiredParametersWidget;
        private Table tableUnsuitable;
        private TimerWidget timerWidget;

        private InProgressWidget() {
            TextureAtlas atlasTournament = SRGame.getInstance().getAtlas("atlas/Tournament.pack");
            DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
            this.timerWidget = TimerWidget.newInstance(SRGame.getInstance().getString("L_TOURNAMENT_WIDGET_TIMER_END", new Object[0]), new Color(-39582977), new Color(-1179137));
            this.imageLine = new Image();
            this.imageLine.setRegion(atlasTournament.findRegion("line_yellow"));
            this.imageLine.setScaling(Scaling.stretch);
            AdaptiveLabel.AdaptiveLabelStyle styleRegistered = new AdaptiveLabel.AdaptiveLabelStyle();
            styleRegistered.font = fontTahoma;
            styleRegistered.fontColor = new Color(-1713299969);
            styleRegistered.fontSize = 28.0f;
            this.labelRegistered = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_TOURNAMENT_WIDGET_REGISTERED", new Object[0]), styleRegistered);
            this.labelRegistered.setAlignment(1);
            this.labelRegistered.setWrap(true);
            AdaptiveLabel.AdaptiveLabelStyle styleHasNoTryes = new AdaptiveLabel.AdaptiveLabelStyle();
            styleHasNoTryes.font = fontTahoma;
            styleHasNoTryes.fontColor = new Color(-50331393);
            styleHasNoTryes.fontSize = 28.0f;
            this.labelHasNoTryes = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_TOURNAMENT_WIDGET_HAS_NO_TRYES", new Object[0]), styleHasNoTryes);
            this.labelHasNoTryes.setAlignment(1);
            this.labelHasNoTryes.setWrap(true);
            this.tableUnsuitable = new Table();
            this.tableUnsuitable.background(new NinePatchDrawable(atlasTournament.createPatch("frame_red_bg")));
            this.requiredParametersWidget = RequiredParametersWidget.newInstance();
            this.requiredParametersWidget.setStyleYellow();
            AdaptiveLabel.AdaptiveLabelStyle styleUnsuitableCar = new AdaptiveLabel.AdaptiveLabelStyle();
            styleUnsuitableCar.font = fontTahoma;
            styleUnsuitableCar.fontColor = new Color(-117374465);
            styleUnsuitableCar.fontSize = 28.0f;
            this.labelUnsuitableCar = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_TOURNAMENT_WIDGET_UNSUITABLE_CAR", new Object[0]), styleUnsuitableCar);
            this.labelUnsuitableCar.setAlignment(1);
            this.labelUnsuitableCar.setWrap(true);
        }

        public static InProgressWidget newInstance() {
            InProgressWidget instance = new InProgressWidget();
            return instance;
        }

        public void updateWidget(UserTournament userTournament) {
            clear();
            top();
            if (userTournament != null) {
                this.timerWidget.setRemainTime(userTournament.getRemainTime());
                add(this.timerWidget).padBottom(36.0f).row();
                if (userTournament.isRegistered()) {
                    add(this.imageLine).padBottom(36.0f).row();
                    if (userTournament.isCanByuTry() || !userTournament.isLost()) {
                        if (userTournament.isCanRace(SRGame.getInstance().getUser())) {
                            add(this.labelRegistered).expandY().fillX().padBottom(36.0f).row();
                            return;
                        }
                        this.requiredParametersWidget.setCarClasses(userTournament.getTournament().getBase().getCarClass());
                        this.requiredParametersWidget.setCarHpt(userTournament.getTournament().getBase().getHpt());
                        this.tableUnsuitable.clear();
                        this.tableUnsuitable.add(this.requiredParametersWidget).padTop(24.0f).row();
                        this.tableUnsuitable.add(this.labelUnsuitableCar).growX().expandY().row();
                        add(this.tableUnsuitable).grow().padLeft(32.0f).padRight(32.0f).padBottom(18.0f).row();
                        return;
                    }
                    add(this.labelHasNoTryes).expandY().fillX().padBottom(36.0f).row();
                    return;
                }
                this.requiredParametersWidget.setCarClasses(userTournament.getTournament().getBase().getCarClass());
                this.requiredParametersWidget.setCarHpt(userTournament.getTournament().getBase().getHpt());
                if (userTournament.isCanRegister(SRGame.getInstance().getUser())) {
                    add(this.imageLine).padBottom(36.0f).row();
                    add(this.requiredParametersWidget).row();
                } else {
                    this.tableUnsuitable.clear();
                    this.tableUnsuitable.add(this.requiredParametersWidget).padTop(24.0f).row();
                    this.tableUnsuitable.add(this.labelUnsuitableCar).growX().expandY().row();
                    add(this.tableUnsuitable).grow().padLeft(32.0f).padRight(32.0f).padBottom(18.0f).row();
                }
            }
        }

        public void setRemainTime(long time) {
            this.timerWidget.setRemainTime(time);
        }
    }

    public static class ScheduledWidget extends Table {
        private Image imageLine;
        private RequiredParametersWidget requiredParametersWidget;
        private TimerWidget timerWidget;

        private ScheduledWidget() {
            TextureAtlas atlasTournament = SRGame.getInstance().getAtlas("atlas/Tournament.pack");
            this.timerWidget = TimerWidget.newInstance(SRGame.getInstance().getString("L_TOURNAMENT_WIDGET_TIMER_START", new Object[0]), new Color(-1983119361), Color.WHITE);
            this.imageLine = new Image();
            this.imageLine.setRegion(atlasTournament.findRegion("line_blue"));
            this.imageLine.setScaling(Scaling.stretch);
            this.requiredParametersWidget = RequiredParametersWidget.newInstance();
            this.requiredParametersWidget.setStyleBlue();
            add(this.timerWidget).row();
            add(this.imageLine).padTop(26.0f).padBottom(26.0f).row();
            add(this.requiredParametersWidget).row();
        }

        public static ScheduledWidget newInstance() {
            ScheduledWidget instance = new ScheduledWidget();
            return instance;
        }

        public static TimerWidget newInstance(String title, Color colorTitle, Color colorTimer) {
            return TimerWidget.newInstance(title, colorTitle, colorTimer);
        }

        public void setRemainTime(long time) {
            this.timerWidget.setRemainTime(time);
        }

        public void setCarClasses(List<String> list) {
            this.requiredParametersWidget.setCarClasses(list);
        }

        public void setHpt(int hpt) {
            this.requiredParametersWidget.setCarHpt(hpt);
        }
    }

    public static class CompletedWidget extends Table {
        private AdaptiveLabel labelCompleted;
        private Image lineCompletedDown;
        private Image lineCompletedUp;

        private CompletedWidget() {
            TextureAtlas atlasTournament = SRGame.getInstance().getAtlas("atlas/Tournament.pack");
            DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
            this.lineCompletedUp = new Image();
            this.lineCompletedUp.setScaling(Scaling.stretch);
            this.lineCompletedUp.setMinPref(true);
            this.lineCompletedUp.setRegion(atlasTournament.findRegion("completed_line"));
            AdaptiveLabel.AdaptiveLabelStyle styleCompleted = new AdaptiveLabel.AdaptiveLabelStyle();
            styleCompleted.font = fontTahoma;
            styleCompleted.fontColor = Color.WHITE;
            styleCompleted.fontSize = 72.0f;
            this.labelCompleted = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_TOURNAMENT_WIDGET_COMPLETED", new Object[0]), styleCompleted);
            this.labelCompleted.setAlignment(1);
            this.lineCompletedDown = new Image();
            this.lineCompletedDown.setScaling(Scaling.stretch);
            this.lineCompletedDown.setMinPref(true);
            this.lineCompletedDown.setRegion(atlasTournament.findRegion("completed_line"));
            add(this.lineCompletedUp).expandY().bottom().padBottom(12.0f).row();
            add(this.labelCompleted).row();
            add(this.lineCompletedDown).expandY().top().padTop(12.0f).row();
        }

        public static CompletedWidget newInstance() {
            CompletedWidget instance = new CompletedWidget();
            return instance;
        }
    }

    public static class WinWidget extends Table {
        private AdaptiveLabel labelWin;
        private AdaptiveLabel labelWinPlace;
        private int place;

        private WinWidget() {
            DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
            AdaptiveLabel.AdaptiveLabelStyle styleWin = new AdaptiveLabel.AdaptiveLabelStyle();
            styleWin.font = fontTahoma;
            styleWin.fontColor = new Color(204648447);
            styleWin.fontSize = 64.0f;
            this.labelWin = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_TOURNAMENT_WIDGET_WIN", new Object[0]), styleWin);
            this.labelWin.setAlignment(1);
            AdaptiveLabel.AdaptiveLabelStyle styleWinPlace = new AdaptiveLabel.AdaptiveLabelStyle();
            styleWinPlace.font = fontTahoma;
            styleWinPlace.fontColor = new Color(204648447);
            styleWinPlace.fontSize = 36.0f;
            this.labelWinPlace = AdaptiveLabel.newInstance(styleWinPlace);
            this.labelWinPlace.setAlignment(1);
            this.labelWinPlace.setWrap(true);
        }

        public static WinWidget newInstance() {
            WinWidget instance = new WinWidget();
            return instance;
        }

        public int getPlace() {
            return this.place;
        }

        public void setPlace(int place) {
            this.place = place;
            clear();
            if (place == 1) {
                this.labelWinPlace.setText(SRGame.getInstance().getString("L_TOURNAMENT_WIDGET_WIN_PLACE_1", new Object[0]));
                add(this.labelWin).padBottom(8.0f).expand().bottom().row();
                add(this.labelWinPlace).padBottom(12.0f).expandY().growX().top().row();
            } else if (place == 2) {
                this.labelWinPlace.setText(SRGame.getInstance().getString("L_TOURNAMENT_WIDGET_WIN_PLACE_2", new Object[0]));
                add(this.labelWin).padBottom(8.0f).expand().bottom().row();
                add(this.labelWinPlace).padBottom(12.0f).expandY().growX().top().row();
            } else if (place == 3) {
                this.labelWinPlace.setText(SRGame.getInstance().getString("L_TOURNAMENT_WIDGET_WIN_PLACE_3", new Object[0]));
                add(this.labelWin).padBottom(8.0f).expand().bottom().row();
                add(this.labelWinPlace).padBottom(12.0f).expandY().growX().top().row();
            }
        }
    }
}
