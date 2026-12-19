package mobi.sr.game.ui.garage.main;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.garage.HighlightButton;
import mobi.sr.logic.challenge.ChallengeItem;
import mobi.sr.logic.challenge.Challenges;
import mobi.sr.logic.race.RaceType;
import mobi.sr.logic.user.TimersAndCounters;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class RaceHighlightButton extends HighlightButton {
    private Cooldown cooldown;
    private boolean isCooldownShown;
    private boolean isCooldownVisible;
    private boolean isEnableAutoControl;
    private RaceHighlightButtonType type;

    public enum RaceHighlightButtonType {
        NORMAL("icon_main_menu_race_normal", "L_MAIN_MENU_RACE_NORMAL", RaceType.RACE),
        TOP("icon_main_menu_race_top", "L_MAIN_MENU_RACE_TOP", RaceType.POINTS),
        TIME("icon_main_menu_race_time", "L_MAIN_MENU_RACE_TIME", RaceType.TIME),
        CHALLENGE("icon_main_menu_race_challenge", "L_MAIN_MENU_RACE_CHALLENGE", RaceType.CHALLENGE);

        public final String icon;
        public final String key;
        public final RaceType type;

        RaceHighlightButtonType(String icon, String key, RaceType type) {
            this.icon = icon;
            this.key = key;
            this.type = type;
        }
    }

    private RaceHighlightButton(RaceHighlightButtonType type) {
        super(HighlightButton.HighlightButtonColor.YELLOW, type.icon, SRGame.getInstance().getString(type.key, new Object[0]));
        this.type = type;
        this.cooldown = Cooldown.newInstance();
        this.cooldown.setVisible(false);
        this.cooldown.setAlpha(0.0f);
        addActor(this.cooldown);
        this.isCooldownShown = false;
        this.isCooldownVisible = false;
        this.isEnableAutoControl = false;
        invalidate();
        updateWidget();
    }

    public static RaceHighlightButton newInstance(RaceHighlightButtonType type) {
        RaceHighlightButton instance = new RaceHighlightButton(type);
        return instance;
    }

    @Override // mobi.sr.game.ui.garage.HighlightButton, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        if (isVisible() || getActions().size > 0) {
            updateWidget();
        }
    }

    @Override // mobi.sr.game.ui.garage.HighlightButton, mobi.sr.game.ui.base.Button, com.badlogic.gdx.scenes.scene2d.ui.Button, com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
    }

    public void updateWidget() {
        RaceType raceType = this.type.type;
        if (raceType == RaceType.RACE) {
            User user = SRGame.getInstance().getUser();
            if (user.getFuel().isFuelEnought(5)) {
                setDisabled(false);
                this.isCooldownVisible = false;
                if (this.isEnableAutoControl && this.isCooldownShown) {
                    hideCooldown();
                    return;
                }
                return;
            }
            setDisabled(true);
            this.isCooldownVisible = true;
            if (this.isEnableAutoControl && !this.isCooldownShown) {
                showCooldown();
            }
            this.cooldown.setNotEnoughFuel();
            return;
        }
        if (raceType == RaceType.POINTS) {
            updateCooldown(TimersAndCounters.TimerType.RATING_RACE);
            return;
        }
        if (raceType == RaceType.TIME) {
            updateCooldown(TimersAndCounters.TimerType.TIME_RACE);
            return;
        }
        if (raceType == RaceType.CHALLENGE) {
            Challenges challenges = SRGame.getInstance().getUser().getChallenges(false);
            if (challenges != null) {
                ChallengeItem target = null;
                for (ChallengeItem item : challenges.getChallengeList()) {
                    if (item.isActive()) {
                        if (target == null) {
                            target = item;
                        } else if (target.getTryes() == 0 && item.getTryes() > 0) {
                            target = item;
                        } else if (target.getTimer() > item.getTimer()) {
                            target = item;
                        }
                    }
                }
                if (target == null) {
                    setDisabled(true);
                    this.isCooldownVisible = false;
                    if (this.isEnableAutoControl && this.isCooldownShown) {
                        hideCooldown();
                        return;
                    }
                    return;
                }
                if (target.getTryes() == 0) {
                    setDisabled(true);
                    this.isCooldownVisible = true;
                    this.cooldown.setNoTryes();
                    if (this.isEnableAutoControl && !this.isCooldownShown) {
                        showCooldown();
                        return;
                    }
                    return;
                }
                if (target.getTimer() > 0) {
                    setDisabled(true);
                    this.isCooldownVisible = true;
                    this.cooldown.setTime(target.getTimer());
                    if (this.isEnableAutoControl && !this.isCooldownShown) {
                        showCooldown();
                        return;
                    }
                    return;
                }
                setDisabled(false);
                this.isCooldownVisible = false;
                this.cooldown.setTime(0L);
                if (this.isEnableAutoControl && this.isCooldownShown) {
                    hideCooldown();
                    return;
                }
                return;
            }
            setDisabled(true);
            this.isCooldownVisible = true;
            if (this.isEnableAutoControl && this.isCooldownShown) {
                hideCooldown();
            }
        }
    }

    private void updateCooldown(TimersAndCounters.TimerType timerType) {
        TimersAndCounters timersAndCounters = SRGame.getInstance().getUser().getTimersAndCounters();
        if (timersAndCounters.isCounterAvailable(timerType)) {
            setDisabled(false);
            this.isCooldownVisible = false;
            if (this.isEnableAutoControl && this.isCooldownShown) {
                hideCooldown();
                return;
            }
            return;
        }
        setDisabled(true);
        int count = timersAndCounters.getCountRemain(timerType);
        if (count > 0) {
            this.cooldown.setTime(timersAndCounters.getNextTime(timerType));
        } else {
            this.cooldown.setNoTryes();
        }
        this.isCooldownVisible = true;
        if (this.isEnableAutoControl && !this.isCooldownShown) {
            showCooldown();
        }
    }

    private boolean isEnableAutoControl() {
        return this.isEnableAutoControl;
    }

    public void setEnableAutoControl(boolean isEnableAutoControl) {
        this.isEnableAutoControl = isEnableAutoControl;
    }

    public void showCooldown() {
        if (this.isCooldownVisible && !this.isCooldownShown) {
            this.cooldown.clearActions();
            this.cooldown.setVisible(true);
            this.cooldown.addAction(Actions.alpha(1.0f, 0.35f, Interpolation.exp10In));
            this.isCooldownShown = true;
        }
    }

    public void hideCooldown() {
        if (this.isCooldownShown) {
            this.cooldown.clearActions();
            this.cooldown.addAction(Actions.sequence(Actions.alpha(0.0f, 0.35f, Interpolation.exp10Out), Actions.visible(false)));
            this.isCooldownShown = false;
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public void setVisible(boolean visible) {
        super.setVisible(visible);
    }

    @Override // mobi.sr.game.ui.garage.HighlightButton, com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        if (this.cooldown != null) {
            float width = getWidth();
            float height = getHeight();
            this.cooldown.setPosition(16.0f + width, (height - this.cooldown.getHeight()) * 0.5f);
        }
    }
}
