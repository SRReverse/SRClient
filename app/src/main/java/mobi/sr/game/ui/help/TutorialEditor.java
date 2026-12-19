package mobi.sr.game.ui.help;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.utils.Array;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import mobi.sr.game.SRGame;
import mobi.sr.game.SRKeymap;
import mobi.sr.game.stages.SRStageBase;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Popup;
import mobi.sr.game.utils.SRUtils;

/* JADX INFO: loaded from: classes3.dex */
public class TutorialEditor extends InputListener implements TutorialEditorControlListener {
    public static final String TITLE = "Name: %s";
    private static final int UNSELECTED = -1;
    private TutorialConfig config;
    private SRKeymap keymap;
    private AdaptiveLabel marker;
    private TutorialEditorOverlayView overlay;
    private boolean preview;
    private TutorialConfig source;
    private SRStageBase stage;
    private boolean started;
    private TopicEditor topicEditor;
    private TutorialEditorView view;
    private HashMap<String, Actor> targets = new HashMap<>();
    private int selectedScreen = -1;
    private int selectedSticker = -1;

    public TutorialEditor(SRStageBase stage, TutorialConfig source) {
        this.config = source.copy();
        this.source = source;
        this.stage = stage;
        validateConfig();
    }

    public TutorialConfig getConfig() {
        return this.config;
    }

    public void start() {
        this.started = true;
        this.view = buildView(this.config);
        this.view.pack();
        this.view.setPosition(30.0f, (this.stage.getHeight() - this.view.getHeight()) / 2.0f);
        this.view.setControlListener(this);
        this.overlay = buildOverlayView(this.config);
        this.overlay.setPosition(0.0f, 0.0f);
        this.overlay.setSize(this.stage.getWidth(), this.stage.getHeight());
        this.marker = buildMarker();
        this.marker.toFront();
        this.stage.addActor(this.overlay);
        this.stage.addActor(this.view);
        this.stage.addActor(this.marker);
        this.stage.addCaptureListener(this);
        this.keymap = SRKeymap.getInstance();
        findActorTargets();
        this.overlay.loadTargets(this.targets.values());
        this.view.setConfig(this.config);
        selectScreen(0);
        selectSticker(0);
    }

    public void end() {
        this.selectedScreen = -1;
        this.selectedSticker = -1;
        Group root = this.stage.getRoot();
        root.removeActor(this.overlay);
        root.removeActor(this.view);
        root.removeActor(this.marker);
        this.view.setControlListener(null);
        this.stage.removeCaptureListener(this);
        this.keymap = null;
        this.started = false;
    }

    public boolean isStarted() {
        return this.started;
    }

    public void switchMode() {
        this.preview = !this.preview;
        TutorialManager manager = TutorialManager.getInstance();
        if (this.preview) {
            this.overlay.setVisible(false);
            this.view.setVisible(false);
            manager.start(this.config, this.stage, this.selectedScreen, true);
        } else {
            if (manager.isTutorialActive()) {
                manager.endTutorial();
            }
            this.overlay.setVisible(true);
            this.view.setVisible(true);
        }
    }

    public boolean isPreview() {
        return this.preview;
    }

    public void showSavePopup() {
        showMessagePopup("Saving...");
    }

    public void showLoadPopup() {
        showMessagePopup("Loading...");
    }

    private void showMessagePopup(String message) {
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        AdaptiveLabel.AdaptiveLabelStyle style = new AdaptiveLabel.AdaptiveLabelStyle();
        style.font = fontTahoma;
        style.fontColor = Color.WHITE;
        style.fontSize = 26.0f;
        HelpWidget widget = new HelpWidget();
        widget.setDesc(message);
        widget.setPrefWidth(200.0f);
        widget.getCellTitle().height(0.0f);
        widget.getCellDesc().center();
        widget.pack();
        Popup.from(widget).autoClose().duration(0.5f).showExactly((this.stage.getWidth() - widget.getWidth()) / 2.0f, (this.stage.getHeight() - widget.getHeight()) / 2.0f);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.InputListener
    public boolean keyDown(InputEvent event, int keycode) {
        if (this.keymap != null) {
            if (this.keymap.isPressed(SRKeymap.ACTION_SHOW_TUTORIAL_EDITOR)) {
                event.stop();
                end();
            } else if (this.keymap.isPressed(SRKeymap.ACTION_SWITCH_TUTORIAL_EDITOR_MODE)) {
                event.stop();
                switchMode();
                this.marker.toFront();
            } else if (this.keymap.isPressed(SRKeymap.ACTION_SAVE_TUTORIAL)) {
                showSavePopup();
                event.stop();
                TutorialManager.getInstance().saveTutorialConfiguration(this.config.copy());
            } else if (this.keymap.isPressed(SRKeymap.ACTION_LOAD_TUTORIAL)) {
                event.stop();
                TutorialManager.getInstance().edit(this.config.getName(), this.stage);
                showLoadPopup();
            } else if (this.keymap.isPressed(SRKeymap.ACTION_REFRESH_TUTORIAL)) {
                event.stop();
                findActorTargets();
                this.overlay.loadTargets(this.targets.values());
                updateScreen();
            }
        }
        return super.keyDown(event, keycode);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.InputListener
    public boolean mouseMoved(InputEvent event, float x, float y) {
        Actor target = findClosestTarget(event.getTarget());
        this.overlay.setHighlighted(target != null ? target.getName() : null);
        return false;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.InputListener
    public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
        boolean sameTarget;
        Actor target;
        if (Gdx.input.isKeyPressed(129) || Gdx.input.isKeyPressed(130)) {
            Actor target2 = findClosestTarget(event.getTarget());
            if (target2 != null) {
                event.stop();
                TutorialConfig.TutorialStickerConfig sticker = this.config.getScreens().get(this.selectedScreen).getStickers().get(this.selectedSticker);
                sameTarget = !SRUtils.isEmpty(target2.getName()) && target2.getName().equals(sticker.getTarget());
                onStickerChanges(TutorialEditorControlListener.StickerUpdateAction.TARGET_ATTACH, sameTarget ? null : target2.getName());
                updateScreen();
                updateSticker();
            }
        } else if ((Gdx.input.isKeyPressed(59) || Gdx.input.isKeyPressed(60)) && (target = findClosestTarget(event.getTarget())) != null) {
            event.stop();
            TutorialConfig.TutorialScreenConfig screen = this.config.getScreens().get(this.selectedScreen);
            sameTarget = !SRUtils.isEmpty(target.getName()) && target.getName().equals(screen.getActionTarget());
            if (sameTarget) {
                onScreenChanged(TutorialEditorControlListener.ScreenUpdateAction.NEXT_POSITION, null);
            } else {
                onScreenChanged(TutorialEditorControlListener.ScreenUpdateAction.NEXT_ACTION, null);
                onScreenChanged(TutorialEditorControlListener.ScreenUpdateAction.ACTION_TARGET, target.getName());
            }
            updateScreen();
        }
        return false;
    }

    @Override // mobi.sr.game.ui.help.TutorialEditorControlListener
    public void onConfigChanged(TutorialEditorControlListener.ConfigUpdateAction action, Object value) {
        Vector2 pos = this.config.getSkipPosition();
        if (pos == null) {
            pos = Vector2.Zero.cpy();
        }
        switch (action) {
            case NAME:
                this.config.setName((String) value);
                break;
            case POSITION_X:
                pos.x = ((Float) value).floatValue();
                this.config.setSkipPosition(pos);
                break;
            case POSITION_Y:
                pos.y = ((Float) value).floatValue();
                this.config.setSkipPosition(pos);
                break;
            case SKIP_TITLE:
                this.config.setSkipTitle((String) value);
                break;
            case SKIP_ATTACH:
                this.config.setSkipPosition(null);
                updateConfig();
                break;
        }
    }

    @Override // mobi.sr.game.ui.help.TutorialEditorControlListener
    public void onScreenChanged(TutorialEditorControlListener.ScreenUpdateAction action, Object value) {
        TutorialConfig.TutorialScreenConfig screen = this.config.getScreens().get(this.selectedScreen);
        Vector2 pos = screen.getNextPosition();
        if (pos == null) {
            pos = Vector2.Zero.cpy();
        }
        switch (action) {
            case ADD_SCREEN:
                int idx = createScreen();
                selectScreen(idx);
                break;
            case REMOVE_SCREEN:
                int idx2 = removeScreen();
                selectScreen(idx2);
                break;
            case PREVIOUS_SCREEN:
                int idx3 = this.selectedScreen - 1;
                selectScreen(idx3);
                break;
            case NEXT_SCREEN:
                int idx4 = this.selectedScreen + 1;
                selectScreen(idx4);
                break;
            case NEXT_TITLE:
                screen.setNextTitle(value.toString());
                break;
            case NEXT_ATTACH:
                screen.setNextStickerIndex(this.selectedSticker);
                screen.setNextPosition(null);
                screen.setActionTarget(null);
                updateScreen();
                break;
            case NEXT_ACTION:
                screen.setNextStickerIndex(-1);
                screen.setNextPosition(null);
                updateScreen();
                break;
            case NEXT_POSITION:
                screen.setNextStickerIndex(-1);
                screen.setActionTarget(null);
                screen.setNextPosition(Vector2.Zero.cpy());
                updateScreen();
                break;
            case POSITION_X:
                pos.x = ((Float) value).floatValue();
                screen.setNextPosition(pos);
                break;
            case POSITION_Y:
                pos.y = ((Float) value).floatValue();
                screen.setNextPosition(pos);
                break;
            case ACTION_TYPE:
                screen.setActionType((TutorialConfig.ActionType) value);
                break;
            case ACTION_TARGET:
                screen.setActionTarget((String) value);
                break;
            case SKIP_VISIBILITY:
                screen.setSkip(((Boolean) value).booleanValue());
                break;
        }
    }

    @Override // mobi.sr.game.ui.help.TutorialEditorControlListener
    public void onStickerChanges(TutorialEditorControlListener.StickerUpdateAction action, Object value) {
        int idx;
        TutorialConfig.TutorialStickerConfig sticker = this.config.getScreens().get(this.selectedScreen).getStickers().get(this.selectedSticker);
        Vector2 pos = sticker.getPosition();
        if (pos == null) {
            pos = Vector2.Zero.cpy();
        }
        switch (action) {
            case NEXT_STICKER:
                int idx2 = this.selectedSticker + 1;
                selectSticker(idx2);
                break;
            case PREVIOUS_STICKER:
                int idx3 = this.selectedSticker - 1;
                selectSticker(idx3);
                break;
            case ADD_STICKER:
                int idx4 = createSticker();
                selectSticker(idx4);
                break;
            case REMOVE_STICKER:
                int idx5 = removeSticker();
                selectSticker(idx5);
                break;
            case SELECT_STICKER:
                if (value == null || (value instanceof String)) {
                    idx = findStickerByTarget((String) value);
                } else {
                    idx = ((Integer) value).intValue();
                }
                selectSticker(idx);
                break;
            case TOPIC:
                sticker.setTopic((String) value);
                break;
            case TOPIC_EDITOR:
                startTopicEditor();
                break;
            case WIDTH:
                sticker.setWidth(((Float) value).floatValue());
                break;
            case POSITION_X:
                pos.x = ((Float) value).floatValue();
                sticker.setPosition(pos);
                break;
            case POSITION_Y:
                pos.y = ((Float) value).floatValue();
                sticker.setPosition(pos);
                break;
            case TARGET_SHAPE:
                sticker.setTargetShape((TutorialConfig.TargetShape) value);
                break;
            case TARGET_ATTACH:
                sticker.setTarget((String) value);
                break;
            case TARGET_GRAVITY:
                sticker.setGravity((TutorialConfig.Gravity) value);
                break;
        }
    }

    protected TutorialEditorView buildView(TutorialConfig config) {
        TutorialEditorView view = TutorialEditorView.newInstance(String.format(TITLE, config.getName()));
        return view;
    }

    protected TutorialEditorOverlayView buildOverlayView(TutorialConfig config) {
        TutorialEditorOverlayView view = new TutorialEditorOverlayView();
        return view;
    }

    protected AdaptiveLabel buildMarker() {
        AdaptiveLabel.AdaptiveLabelStyle style = new AdaptiveLabel.AdaptiveLabelStyle();
        style.font = SRGame.getInstance().getFontTahoma();
        style.fontColor = Color.WHITE;
        style.fontSize = 22.0f;
        AdaptiveLabel label = AdaptiveLabel.newInstance("EDIT", style);
        label.setPosition(this.stage.getWidth() - label.getPrefWidth(), this.stage.getHeight() - label.getPrefHeight());
        return label;
    }

    private int createScreen() {
        TutorialConfig.TutorialScreenConfig screen = new TutorialConfig.TutorialScreenConfig();
        screen.getStickers().add(new TutorialConfig.TutorialStickerConfig());
        this.config.getScreens().add(screen);
        return this.config.getScreens().size - 1;
    }

    private int removeScreen() {
        if (this.selectedScreen >= 0 && this.config.getScreens().size > 1) {
            this.config.getScreens().removeIndex(this.selectedScreen);
            return this.selectedScreen >= this.config.getScreens().size ? this.selectedScreen - 1 : this.selectedScreen;
        }
        return this.selectedScreen;
    }

    private void selectScreen(int idx) {
        if (this.config.getScreens().size > idx && idx != this.selectedScreen && idx >= 0) {
            this.selectedScreen = idx;
            updateScreen();
            this.selectedSticker = -1;
            selectSticker(0);
        }
    }

    private void updateScreen() {
        TutorialConfig.TutorialScreenConfig screen = this.config.getScreens().get(this.selectedScreen);
        this.view.setScreen(screen, this.selectedScreen, this.config.getScreens().size);
        Set<String> targets = new HashSet<>(screen.getStickers().size);
        for (TutorialConfig.TutorialStickerConfig sticker : screen.getStickers()) {
            if (!SRUtils.isEmpty(sticker.getTarget())) {
                targets.add(sticker.getTarget());
            }
        }
        this.overlay.setScreenTargets((String[]) targets.toArray(new String[0]));
        this.overlay.setActionTarget(screen.getActionTarget());
    }

    private int createSticker() {
        TutorialConfig.TutorialStickerConfig sticker = new TutorialConfig.TutorialStickerConfig();
        Array<TutorialConfig.TutorialStickerConfig> stickers = this.config.getScreens().get(this.selectedScreen).getStickers();
        stickers.add(sticker);
        return stickers.size - 1;
    }

    private int removeSticker() {
        Array<TutorialConfig.TutorialStickerConfig> stickers = this.config.getScreens().get(this.selectedScreen).getStickers();
        if (this.selectedSticker >= 0 && stickers.size > 1) {
            stickers.removeIndex(this.selectedSticker);
            return this.selectedSticker >= stickers.size ? this.selectedSticker - 1 : this.selectedSticker;
        }
        return this.selectedSticker;
    }

    private void selectSticker(int idx) {
        if (idx != this.selectedSticker && idx >= 0) {
            TutorialConfig.TutorialScreenConfig screen = this.config.getScreens().get(this.selectedScreen);
            if (screen.getStickers().size > idx) {
                this.selectedSticker = idx;
                stopTopicEditor();
                updateSticker();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateSticker() {
        TutorialConfig.TutorialScreenConfig screen = this.config.getScreens().get(this.selectedScreen);
        TutorialConfig.TutorialStickerConfig sticker = screen.getStickers().get(this.selectedSticker);
        this.view.setSticker(sticker, this.selectedSticker, screen.getStickers().size);
        this.overlay.setCurrentTarget(sticker.getTarget());
    }

    private int findStickerByTarget(String name) {
        Array<TutorialConfig.TutorialStickerConfig> stickers = this.config.getScreens().get(this.selectedScreen).getStickers();
        for (int i = 0; i < stickers.size; i++) {
            TutorialConfig.TutorialStickerConfig sticker = stickers.get(i);
            if (!SRUtils.isEmpty(sticker.getTarget()) || name != null) {
                if (name != null && name.equals(sticker.getTarget())) {
                    return i;
                }
            } else {
                return i;
            }
        }
        return -1;
    }

    private void updateConfig() {
        this.view.setConfig(this.config);
    }

    private void validateConfig() {
        Array<TutorialConfig.TutorialScreenConfig> screens = this.config.getScreens();
        if (screens == null) {
            this.config.setScreens(new Array<>());
        }
        if (screens.size == 0) {
            this.config.getScreens().add(new TutorialConfig.TutorialScreenConfig());
        }
        for (TutorialConfig.TutorialScreenConfig screen : this.config.getScreens()) {
            if (SRUtils.isEmpty(screen.getNextTitle())) {
                screen.setNextTitle(TutorialConfig.DEFAULT_NEXT_TITLE_KEY);
            }
            if (screen.getActionType() == null) {
                screen.setActionType(TutorialConfig.ActionType.CLICK);
            }
            if (screen.getStickers() == null) {
                screen.setStickers(new Array<>());
            }
            if (screen.getStickers().size == 0) {
                screen.getStickers().add(new TutorialConfig.TutorialStickerConfig());
            }
            for (TutorialConfig.TutorialStickerConfig sticker : screen.getStickers()) {
                if (sticker.getGravity() == null) {
                    sticker.setGravity(TutorialConfig.Gravity.LEFT);
                }
                if (sticker.getTargetShape() == null) {
                    sticker.setTargetShape(TutorialConfig.TargetShape.SQUARE);
                }
                if (sticker.getWidth() <= 0.0f) {
                    sticker.setWidth(450.0f);
                }
                if (sticker.getPosition() == null || sticker.getPosition().equals(Vector2.Zero)) {
                    if (SRUtils.isEmpty(sticker.getTarget())) {
                        sticker.setPosition(new Vector2(735.0f, 540.0f));
                    }
                }
            }
        }
    }

    private void findActorTargets() {
        this.targets.clear();
        this.targets.putAll(findActorTargets(this.stage.getRoot()));
    }

    private Map<String, Actor> findActorTargets(Group root) {
        Map<String, Actor> targets = new HashMap<>();
        if (!SRUtils.isEmpty(root.getName()) && root.isVisible()) {
            targets.put(root.getName(), root);
        }
        Array<Actor> children = root.getChildren();
        for (int i = 0; i < children.size; i++) {
            Actor actor = children.get(i);
            if (!SRUtils.isEmpty(actor.getName()) && actor.isVisible()) {
                targets.put(actor.getName(), actor);
            }
            if (actor instanceof Group) {
                targets.putAll(findActorTargets((Group) actor));
            }
        }
        return targets;
    }

    private Actor findClosestTarget(Actor actor) {
        Actor target = actor;
        while (SRUtils.isEmpty(target.getName())) {
            target = target.getParent();
            if (target == null) {
                return target;
            }
        }
        return target;
    }

    private void startTopicEditor() {
        if (this.stage instanceof SRStageBase) {
            stopTopicEditor();
            this.topicEditor = new TopicEditor();
            TutorialConfig.TutorialStickerConfig sticker = this.config.getScreens().get(this.selectedScreen).getStickers().get(this.selectedSticker);
            this.topicEditor.start(this.stage, sticker.getTopic(), new TopicEditor.ResultCallback() { // from class: mobi.sr.game.ui.help.TutorialEditor.1
                @Override // mobi.sr.game.ui.help.TopicEditor.ResultCallback
                public void onResult(String topic) {
                    TutorialEditor.this.onStickerChanges(TutorialEditorControlListener.StickerUpdateAction.TOPIC, topic);
                    TutorialEditor.this.updateSticker();
                }
            });
        }
    }

    private void stopTopicEditor() {
        if (this.topicEditor != null) {
            this.topicEditor.end();
            this.topicEditor = null;
        }
    }
}
