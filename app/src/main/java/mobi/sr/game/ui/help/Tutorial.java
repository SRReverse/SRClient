package mobi.sr.game.ui.help;

import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.utils.Array;
import mobi.sr.game.SRGame;
import mobi.sr.game.event.DropEvent;
import mobi.sr.game.event.TutorialEvent;
import mobi.sr.game.stages.SRStageBase;
import mobi.sr.game.utils.SRUtils;
import net.engio.mbassy.listener.Handler;

/* JADX INFO: loaded from: classes.dex */
public class Tutorial extends InputListener {
    private TutorialConfig config;
    private String finishedPref;
    private String name;
    private String screenPref;
    private Array<TutorialScreen> screens;
    private Vector2 skipPosition;
    private String skipTitle;
    private SRStageBase stage;
    private TutorialView view;
    private int currentScreen = -1;
    private boolean finished = true;

    public Tutorial(SRStageBase stage, TutorialConfig config, String finishedPref, String screenPref) {
        this.stage = stage;
        this.config = config;
        this.finishedPref = finishedPref;
        this.screenPref = screenPref;
    }

    public String getName() {
        return this.name;
    }

    public void reset() {
        this.currentScreen = -1;
        this.finished = true;
    }

    public Array<TutorialScreen> getScreens() {
        return this.screens;
    }

    @Handler
    public void handleTutorialEvent(TutorialEvent event) {
        switch (event.getType()) {
            case NEXT:
                next();
                break;
            case SKIP:
                end();
                break;
        }
    }

    @Handler
    public void handleDropEvent(DropEvent event) {
        next();
    }

    void start() {
        start(0);
    }

    void start(int screen) {
        this.finished = false;
        this.stage.subscribe(this);
        this.stage.setScrollingDisabled(true);
        this.view = buildView();
        this.view.setPosition(0.0f, 0.0f);
        this.view.setSize(this.stage.getWidth(), this.stage.getHeight());
        this.stage.addActor(this.view);
        applyConfig(this.config);
        if (this.screens.size > screen) {
            this.currentScreen = screen;
            saveScreenIndex();
            this.view.showScreen(screen);
            return;
        }
        end();
    }

    void next() {
        this.currentScreen++;
        if (this.screens.size > this.currentScreen) {
            saveScreenIndex();
            this.view.showScreen(this.currentScreen);
        } else {
            end();
        }
    }

    void end() {
        if (this.stage != null) {
            this.stage.setScrollingDisabled(false);
            Preferences preferences = SRGame.getInstance().getUserPrefs();
            if (preferences != null && this.finishedPref != null) {
                preferences.putBoolean(this.finishedPref, true).flush();
            }
            this.currentScreen = -1;
            this.stage.unsubscribe(this);
            if (this.view != null) {
                this.view.remove();
                this.view = null;
                this.stage = null;
            }
            this.finished = true;
        }
    }

    public boolean isFinished() {
        return this.finished;
    }

    private void saveScreenIndex() {
        Preferences preferences = SRGame.getInstance().getUserPrefs();
        if (preferences != null && this.screenPref != null) {
            preferences.putInteger(this.screenPref, this.currentScreen).flush();
        }
    }

    private void applyConfig(TutorialConfig config) {
        this.name = config.getName();
        this.skipPosition = config.getSkipPosition();
        this.skipTitle = SRGame.getInstance().getHelpString(config.getSkipTitle(), new Object[0]);
        Array<TutorialConfig.TutorialScreenConfig> screenConfigs = config.getScreens();
        this.screens = new Array<>();
        for (int i = 0; i < screenConfigs.size; i++) {
            TutorialScreen screen = applyScreenConfig(screenConfigs.get(i));
            if (screen != null) {
                this.screens.add(screen);
            }
        }
    }

    private TutorialScreen applyScreenConfig(TutorialConfig.TutorialScreenConfig screenConfig) {
        TutorialScreen screen = new TutorialScreen();
        Array<TutorialConfig.TutorialStickerConfig> stickerConfigs = screenConfig.getStickers();
        for (int i = 0; i < stickerConfigs.size; i++) {
            TutorialSticker sticker = applyStickerConfig(stickerConfigs.get(i));
            if (sticker != null) {
                screen.addSticker(sticker);
            }
        }
        SRGame game = SRGame.getInstance();
        screen.setNextButtonTitle(game.getHelpString(screenConfig.getNextTitle(), new Object[0]));
        screen.setNextButtonPosition(screenConfig.getNextPosition());
        screen.setSkip(screenConfig.isSkip());
        screen.setSkipButtonTitle(this.skipTitle);
        screen.setSkipButtonPosition(this.skipPosition);
        screen.setStickerIndex(screenConfig.getNextStickerIndex());
        boolean hasTarget = SRUtils.isEmpty(screenConfig.getActionTarget()) ? false : true;
        Actor target = hasTarget ? findTarget(screenConfig.getActionTarget()) : null;
        if (hasTarget && target == null) {
            return null;
        }
        screen.setActionTarget(target);
        screen.setActionType(screenConfig.getActionType());
        return screen;
    }

    private TutorialSticker applyStickerConfig(TutorialConfig.TutorialStickerConfig stickerConfig) {
        TutorialSticker sticker = new TutorialSticker();
        HelpManager.DataProvider dataProvider = this.stage.getHelpManager().getDataProvider();
        Vector2 position = stickerConfig.getPosition();
        boolean hasTarget = !SRUtils.isEmpty(stickerConfig.getTarget());
        Actor target = hasTarget ? findTarget(stickerConfig.getTarget()) : null;
        if (hasTarget && target == null) {
            return null;
        }
        String topic = stickerConfig.getTopic();
        HelpData helpData = dataProvider.get(HelpConfig.from(new Actor(), topic));
        if ((position == null && target == null) || helpData == null) {
            return null;
        }
        sticker.setPosition(position);
        sticker.setTarget(target);
        sticker.setTitle(helpData.getTitle());
        sticker.setText(helpData.getText());
        sticker.setWidth(stickerConfig.getWidth());
        sticker.setTargetShape(stickerConfig.getTargetShape());
        sticker.setGravity(stickerConfig.getGravity());
        return sticker;
    }

    private Actor findTarget(String target) {
        Group root = this.stage.getRoot();
        Actor actor = findHelpTarget(root, target);
        if (actor == null) {
            return root.findActor(target);
        }
        return actor;
    }

    /* JADX WARN: Multi-variable type inference failed */
    private Actor findHelpTarget(Actor actor, String target) {
        if (SRUtils.isEmpty(target)) {
            return null;
        }
        if (!(actor instanceof HelpTarget) || ((HelpTarget) actor).getHelpConfig() == null || !target.equals(((HelpTarget) actor).getHelpConfig().getName())) {
            if (actor instanceof Group) {
                Array<Actor> actors = ((Group) actor).getChildren();
                for (int i = 0; i < actors.size; i++) {
                    Actor actor2 = findHelpTarget(actors.get(i), target);
                    if (actor2 != null) {
                        return actor2;
                    }
                }
            }
            return null;
        }
        return actor;
    }

    private TutorialView buildView() {
        TutorialView view = new TutorialView(this);
        return view;
    }

    /* JADX INFO: loaded from: classes3.dex */
    public static class TutorialScreen {
        private Actor actionTarget;
        private TutorialConfig.ActionType actionType;
        private Vector2 nextButtonPosition;
        private String nextButtonTitle;
        private boolean skip;
        private Vector2 skipButtonPosition;
        private String skipButtonTitle;
        private int stickerIndex = -1;
        private Array<TutorialSticker> stickers = new Array<>();

        public String getNextButtonTitle() {
            return this.nextButtonTitle;
        }

        public void setNextButtonTitle(String nextButtonTitle) {
            this.nextButtonTitle = nextButtonTitle;
        }

        public Vector2 getNextButtonPosition() {
            return this.nextButtonPosition;
        }

        public void setNextButtonPosition(Vector2 nextButtonPosition) {
            this.nextButtonPosition = nextButtonPosition;
        }

        public String getSkipButtonTitle() {
            return this.skipButtonTitle;
        }

        public void setSkipButtonTitle(String skipButtonTitle) {
            this.skipButtonTitle = skipButtonTitle;
        }

        public Vector2 getSkipButtonPosition() {
            return this.skipButtonPosition;
        }

        public void setSkipButtonPosition(Vector2 skipButtonPosition) {
            this.skipButtonPosition = skipButtonPosition;
        }

        public boolean isSkip() {
            return this.skip;
        }

        public void setSkip(boolean skip) {
            this.skip = skip;
        }

        public Actor getActionTarget() {
            return this.actionTarget;
        }

        public void setActionTarget(Actor actionTarget) {
            this.actionTarget = actionTarget;
        }

        public TutorialConfig.ActionType getActionType() {
            return this.actionType;
        }

        public void setActionType(TutorialConfig.ActionType actionType) {
            this.actionType = actionType;
        }

        public void addSticker(TutorialSticker sticker) {
            this.stickers.add(sticker);
        }

        public Array<TutorialSticker> getStickers() {
            return this.stickers;
        }

        public int getStickerIndex() {
            return this.stickerIndex;
        }

        public void setStickerIndex(int stickerIndex) {
            this.stickerIndex = stickerIndex;
        }

        public String toString() {
            return "TutorialScreen{nextButtonTitle='" + this.nextButtonTitle + "', nextButtonPosition=" + this.nextButtonPosition + ", skipButtonTitle='" + this.skipButtonTitle + "', skipButtonPosition=" + this.skipButtonPosition + ", skip=" + this.skip + ", actionTarget='" + this.actionTarget + "', actionType=" + this.actionType + ", stickerIndex=" + this.stickerIndex + ", stickers=" + this.stickers + '}';
        }
    }

    /* JADX INFO: loaded from: classes3.dex */
    public static class TutorialSticker {
        private TutorialConfig.Gravity gravity;
        private Vector2 position;
        private Actor target;
        private TutorialConfig.TargetShape targetShape;
        private String text;
        private String title;
        private float width;

        public String getTitle() {
            return this.title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getText() {
            return this.text;
        }

        public void setText(String text) {
            this.text = text;
        }

        public Vector2 getPosition() {
            return this.position;
        }

        public void setPosition(Vector2 position) {
            this.position = position;
        }

        public Actor getTarget() {
            return this.target;
        }

        public void setTarget(Actor target) {
            this.target = target;
        }

        public TutorialConfig.TargetShape getTargetShape() {
            return this.targetShape;
        }

        public void setTargetShape(TutorialConfig.TargetShape targetShape) {
            this.targetShape = targetShape;
        }

        public float getWidth() {
            return this.width;
        }

        public void setWidth(float width) {
            this.width = width;
        }

        public TutorialConfig.Gravity getGravity() {
            return this.gravity;
        }

        public void setGravity(TutorialConfig.Gravity gravity) {
            this.gravity = gravity;
        }

        public String toString() {
            return "TutorialSticker{title='" + this.title + "', text='" + this.text + "', position=" + this.position + ", target=" + this.target + ", targetShape=" + this.targetShape + ", width=" + this.width + ", gravity=" + this.gravity + '}';
        }
    }
}
