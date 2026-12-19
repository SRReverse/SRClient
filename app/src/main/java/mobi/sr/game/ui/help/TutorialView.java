package mobi.sr.game.ui.help;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Event;
import com.badlogic.gdx.scenes.scene2d.EventListener;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Timer;
import mobi.sr.game.SRGame;
import mobi.sr.game.event.TutorialEvent;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.SRTextButton;

/* JADX INFO: loaded from: classes3.dex */
public class TutorialView extends Container {
    private static final float ADDITIONAL_ARROW_SPACE = 22.0f;
    private static final float ARROW_MOVE_DURATION = 0.75f;
    private Rectangle actionHitbox;
    private Actor actionTarget;
    private TutorialConfig.ActionType actionType;
    private Sprite arrowSprite;
    private TextureRegion maskBg;
    private TextureRegion maskCircle;
    private TextureRegion maskSquare;
    private SRTextButton skipButton;
    private TutorialConfig.TargetShape targetShape;
    private Tutorial tutorial;
    private int screenIndex = -1;
    private boolean showed = false;
    private Array<Rectangle> highlights = new Array<>();
    private Array<TutorialConfig.TargetShape> highlightsShapes = new Array<>();
    private Array<Image> highlightsArrows = new Array<>();
    private Array<TutorialStickerWidget> widgets = new Array<>();
    private boolean ddStarted = false;
    private ShapeRenderer shapes = new ShapeRenderer();
    private SRTextButton nextButton = SRTextButton.newButton(SRTextButton.ButtonColor.GREEN, SRGame.getInstance().getHelpString(TutorialConfig.DEFAULT_NEXT_TITLE_KEY, new Object[0]));

    TutorialView(Tutorial tutorial) {
        this.tutorial = tutorial;
        this.nextButton.setVisible(false);
        this.skipButton = SRTextButton.newButton(SRTextButton.ButtonColor.RED, SRGame.getInstance().getHelpString(TutorialConfig.DEFAULT_SKIP_TITLE_KEY, new Object[0]));
        this.skipButton.setVisible(false);
        setColor(0.0f, 0.0f, 0.0f, 0.0f);
        TextureAtlas common = SRGame.getInstance().getAtlasCommon();
        this.maskSquare = common.findRegion("square_mask");
        this.maskCircle = common.findRegion("circle_mask");
        this.maskBg = common.findRegion("white_bg");
        this.arrowSprite = common.createSprite("tutorial_arrow");
        addListeners();
    }

    private void addListeners() {
        this.nextButton.addListener(new ClickListener() { // from class: mobi.sr.game.ui.help.TutorialView.1
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                TutorialView.this.post(new TutorialEvent(TutorialView.this.tutorial, TutorialEvent.Type.NEXT));
            }
        });
        this.skipButton.addListener(new ClickListener() { // from class: mobi.sr.game.ui.help.TutorialView.2
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                TutorialView.this.post(new TutorialEvent(TutorialView.this.tutorial, TutorialEvent.Type.SKIP));
            }
        });
        addListener(new EventListener() { // from class: mobi.sr.game.ui.help.TutorialView.3
            @Override // com.badlogic.gdx.scenes.scene2d.EventListener
            public boolean handle(Event event) {
                if (event instanceof InputEvent) {
                    float x = ((InputEvent) event).getStageX();
                    float y = ((InputEvent) event).getStageY();
                    if (TutorialView.this.actionHitbox != null && TutorialView.this.actionHitbox.contains(x, y)) {
                        switch (AnonymousClass5.$SwitchMap$mobi$sr$game$ui$help$TutorialConfig$ActionType[TutorialView.this.actionType.ordinal()]) {
                            case 1:
                                if (((InputEvent) event).getType().equals(InputEvent.Type.touchDown)) {
                                    Timer.post(new Timer.Task() { // from class: mobi.sr.game.ui.help.TutorialView.3.1
                                        @Override // com.badlogic.gdx.utils.Timer.Task, java.lang.Runnable
                                        public void run() {
                                            TutorialView.this.post(new TutorialEvent(TutorialView.this.tutorial, TutorialEvent.Type.NEXT));
                                        }
                                    });
                                    return TutorialView.this.actionTarget.fire(event);
                                }
                                break;
                        }
                        return TutorialView.this.actionTarget != null && TutorialView.this.actionTarget.fire(event);
                    }
                }
                return false;
            }
        });
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public Actor hit(float x, float y, boolean touchable) {
        if (this.highlights != null && this.actionType != null && this.actionType.equals(TutorialConfig.ActionType.DD)) {
            for (int i = 0; i < this.highlights.size; i++) {
                if (this.highlights.get(i).contains(x, y)) {
                    return null;
                }
            }
        }
        return super.hit(x, y, touchable);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        if (batch.isDrawing()) {
            batch.end();
        }
        drawMasks(batch);
        Gdx.gl.glColorMask(true, true, true, true);
        Gdx.gl.glBlendFunc(GL20.GL_ONE_MINUS_DST_ALPHA, GL20.GL_DST_ALPHA);
        this.shapes.begin(ShapeRenderer.ShapeType.Filled);
        this.shapes.setProjectionMatrix(getStage().getCamera().combined);
        this.shapes.setColor(0.0f, 0.0f, 0.0f, 0.1f);
        this.shapes.rect(0.0f, 0.0f, getWidth(), getHeight());
        this.shapes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
        batch.end();
        batch.begin();
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        super.draw(batch, parentAlpha);
    }

    boolean hideScreen(final int idx) {
        if (this.screenIndex < 0 || !this.showed) {
            return false;
        }
        this.showed = false;
        addAction(Actions.sequence(Actions.fadeOut(1.0f), Actions.run(new Runnable() { // from class: mobi.sr.game.ui.help.TutorialView.4
            @Override // java.lang.Runnable
            public void run() {
                for (int i = 0; i < TutorialView.this.widgets.size; i++) {
                    TutorialView.this.removeActor((Actor) TutorialView.this.widgets.get(i));
                }
                for (int i2 = 0; i2 < TutorialView.this.highlightsArrows.size; i2++) {
                    TutorialView.this.removeActor((Actor) TutorialView.this.highlightsArrows.get(i2));
                }
                TutorialView.this.widgets.clear();
                TutorialView.this.highlights.clear();
                TutorialView.this.highlightsShapes.clear();
                TutorialView.this.highlightsArrows.clear();
                TutorialView.this.actionTarget = null;
                TutorialView.this.actionHitbox = null;
                TutorialView.this.showScreen(idx);
            }
        })));
        return true;
    }

    void showScreen(int screenIndex) {
        if (!hideScreen(screenIndex)) {
            this.showed = true;
            this.screenIndex = screenIndex;
            Tutorial.TutorialScreen screen = this.tutorial.getScreens().get(screenIndex);
            int stickerIndex = screen.getStickerIndex();
            Vector2 nextPos = screen.getNextButtonPosition();
            Vector2 skipPos = screen.getSkipButtonPosition();
            if (stickerIndex < 0) {
                if (nextPos != null) {
                    this.nextButton.setPosition(nextPos.x, nextPos.y);
                } else {
                    this.nextButton.setPosition((getWidth() - this.nextButton.getWidth()) - 20.0f, 20.0f);
                }
                addActor(this.nextButton);
            }
            if (skipPos != null) {
                this.skipButton.setPosition(skipPos.x, skipPos.y);
                addActor(this.skipButton);
            } else if (stickerIndex < 0) {
                this.skipButton.setPosition(20.0f, 20.0f);
                addActor(this.skipButton);
            }
            this.nextButton.setVisible(true);
            this.nextButton.setText(screen.getNextButtonTitle());
            this.skipButton.setVisible(true);
            this.skipButton.setText(screen.getSkipButtonTitle());
            Array<Tutorial.TutorialSticker> stickers = screen.getStickers();
            for (int i = 0; i < stickers.size; i++) {
                Tutorial.TutorialSticker sticker = stickers.get(i);
                TutorialStickerWidget widget = buildStickerWidget(sticker, screen, i);
                Vector2 pos = calculateStickerPosition(widget, sticker);
                widget.setPosition(pos.x, pos.y);
                addActor(widget);
                this.widgets.add(widget);
                Actor actor = sticker.getTarget();
                if (actor != null) {
                    Vector2 targetPos = new Vector2(actor.getX(), actor.getY());
                    actor.getParent().localToStageCoordinates(targetPos);
                    stageToLocalCoordinates(targetPos);
                    Rectangle highlightArea = new Rectangle(targetPos.x, targetPos.y, actor.getWidth(), actor.getHeight());
                    this.highlights.add(highlightArea);
                    this.highlightsShapes.add(sticker.getTargetShape());
                    TutorialConfig.Gravity gravity = validateGravity(getStage(), widget, actor, sticker.getGravity(), ADDITIONAL_ARROW_SPACE + this.arrowSprite.getWidth(), true);
                    Image image = buildArrow(gravity, highlightArea);
                    this.highlightsArrows.add(image);
                    addActor(image);
                }
            }
            this.actionTarget = screen.getActionTarget();
            if (this.actionTarget != null) {
                Vector2 targetPos2 = new Vector2(this.actionTarget.getX(), this.actionTarget.getY());
                this.actionTarget.getParent().localToStageCoordinates(targetPos2);
                stageToLocalCoordinates(targetPos2);
                this.actionHitbox = new Rectangle(targetPos2.x, targetPos2.y, this.actionTarget.getWidth(), this.actionTarget.getHeight());
                this.actionType = screen.getActionType() != null ? screen.getActionType() : TutorialConfig.ActionType.CLICK;
                this.nextButton.setVisible(false);
            }
            clearActions();
            addAction(Actions.sequence(Actions.fadeIn(1.0f)));
        }
    }

    private TutorialStickerWidget buildStickerWidget(Tutorial.TutorialSticker sticker, Tutorial.TutorialScreen screen, int stickerIndex) {
        TutorialStickerWidget widget = new TutorialStickerWidget();
        if (sticker.getWidth() > 0.0f) {
            widget.setPrefWidth(sticker.getWidth());
        }
        if (stickerIndex == screen.getStickerIndex()) {
            widget.addNextButton(this.nextButton);
            Vector2 skipPos = screen.getSkipButtonPosition();
            if (skipPos == null) {
                widget.addSkipButton(this.skipButton);
            }
        }
        widget.setTitle(sticker.getTitle());
        widget.setDesc(sticker.getText());
        widget.pack();
        return widget;
    }

    private Image buildArrow(TutorialConfig.Gravity gravity, Rectangle area) {
        Action forward;
        Action backward;
        Image image = new Image(this.arrowSprite);
        float rotate = gravity.ordinal() * 90.0f;
        image.setOrigin(1);
        image.setRotation(-rotate);
        float delta = Math.abs(image.getWidth() - image.getHeight()) / 2.0f;
        float x = 0.0f;
        float y = 0.0f;
        switch (gravity) {
            case LEFT:
                x = (area.x - image.getWidth()) - 11.0f;
                y = area.y + ((area.height - image.getHeight()) / 2.0f);
                break;
            case TOP:
                x = area.x + ((area.width - image.getWidth()) / 2.0f);
                y = area.y + area.height + delta + 11.0f;
                break;
            case RIGHT:
                x = area.x + area.width + 11.0f;
                y = area.y + ((area.height - image.getHeight()) / 2.0f);
                break;
            case BOTTOM:
                x = area.x + ((area.width - image.getWidth()) / 2.0f);
                y = ((area.y - image.getHeight()) - delta) - 11.0f;
                break;
        }
        image.setPosition(x, y);
        if (gravity.equals(TutorialConfig.Gravity.LEFT) || gravity.equals(TutorialConfig.Gravity.RIGHT)) {
            forward = Actions.moveBy(11.0f, 0.0f, 0.75f);
            backward = Actions.moveBy(-11.0f, 0.0f, 0.75f);
        } else {
            forward = Actions.moveBy(0.0f, -11.0f, 0.75f);
            backward = Actions.moveBy(0.0f, 11.0f, 0.75f);
        }
        image.addAction(Actions.forever(Actions.sequence(forward, backward)));
        return image;
    }

    /* JADX INFO: renamed from: mobi.sr.game.ui.help.TutorialView$5, reason: invalid class name */
    static /* synthetic */ class AnonymousClass5 {
        static final /* synthetic */ int[] $SwitchMap$mobi$sr$game$ui$help$TutorialConfig$ActionType;

        static {
            try {
                $SwitchMap$mobi$sr$game$ui$help$TutorialConfig$Gravity[TutorialConfig.Gravity.LEFT.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                $SwitchMap$mobi$sr$game$ui$help$TutorialConfig$Gravity[TutorialConfig.Gravity.TOP.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                $SwitchMap$mobi$sr$game$ui$help$TutorialConfig$Gravity[TutorialConfig.Gravity.RIGHT.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            try {
                $SwitchMap$mobi$sr$game$ui$help$TutorialConfig$Gravity[TutorialConfig.Gravity.BOTTOM.ordinal()] = 4;
            } catch (NoSuchFieldError e4) {
            }
            $SwitchMap$mobi$sr$game$ui$help$TutorialConfig$ActionType = new int[TutorialConfig.ActionType.values().length];
            try {
                $SwitchMap$mobi$sr$game$ui$help$TutorialConfig$ActionType[TutorialConfig.ActionType.CLICK.ordinal()] = 1;
            } catch (NoSuchFieldError e5) {
            }
        }
    }

    private Vector2 calculateStickerPosition(TutorialStickerWidget widget, Tutorial.TutorialSticker sticker) {
        Vector2 pos = sticker.getPosition();
        if (pos == null && sticker.getTarget() != null) {
            TutorialConfig.Gravity gravity = sticker.getGravity();
            Actor target = sticker.getTarget();
            return calculatePosition(getStage(), widget, target, gravity, this.arrowSprite.getWidth() + ADDITIONAL_ARROW_SPACE);
        }
        if (pos != null) {
            return pos.cpy().sub(0.0f, widget.getHeight());
        }
        return pos;
    }

    private TutorialConfig.Gravity validateGravity(Stage stage, Actor source, Actor target, TutorialConfig.Gravity gravity, float minDistance, boolean deep) {
        Vector2 targetPos = new Vector2(target.getX(), target.getY());
        target.getParent().localToStageCoordinates(targetPos);
        float width = source.getWidth();
        float height = source.getHeight();
        float targetWidth = target.getWidth();
        float targetHeight = target.getHeight();
        float bottomY = targetPos.y;
        float leftX = targetPos.x;
        float topY = bottomY + targetHeight;
        float rightX = leftX + targetWidth;
        switch (gravity) {
            case LEFT:
                if (width + minDistance < leftX) {
                    TutorialConfig.Gravity result = TutorialConfig.Gravity.LEFT;
                    return result;
                }
                break;
            case TOP:
                if (height + minDistance + topY < stage.getHeight()) {
                    TutorialConfig.Gravity result2 = TutorialConfig.Gravity.TOP;
                    return result2;
                }
                break;
            case RIGHT:
                if (width + minDistance + rightX < stage.getWidth()) {
                    TutorialConfig.Gravity result3 = TutorialConfig.Gravity.RIGHT;
                    return result3;
                }
                break;
            case BOTTOM:
                if (height + minDistance < bottomY) {
                    TutorialConfig.Gravity result4 = TutorialConfig.Gravity.BOTTOM;
                    return result4;
                }
                break;
        }
        if (deep) {
            TutorialConfig.Gravity next = gravity;
            for (int i = 0; i < TutorialConfig.Gravity.values().length; i++) {
                next = TutorialConfig.Gravity.values()[next.ordinal() + 1 < TutorialConfig.Gravity.values().length ? next.ordinal() + 1 : 0];
                TutorialConfig.Gravity result5 = validateGravity(stage, source, target, next, minDistance, false);
                if (result5 != null) {
                    return result5;
                }
            }
        }
        return null;
    }

    private Vector2 calculatePosition(Stage stage, Actor source, Actor target, TutorialConfig.Gravity gravity, float minDistance) {
        Vector2 targetPos = new Vector2(target.getX(), target.getY());
        target.getParent().localToStageCoordinates(targetPos);
        float width = source.getWidth();
        float height = source.getHeight();
        float targetWidth = target.getWidth();
        float targetHeight = target.getHeight();
        float bottomY = targetPos.y;
        float leftX = targetPos.x;
        float topY = bottomY + targetHeight;
        float rightX = leftX + targetWidth;
        Vector2 position = new Vector2();
        TutorialConfig.Gravity gravity2 = validateGravity(stage, source, target, gravity, minDistance, true);
        if (gravity2 != null) {
            float x = 0.0f;
            float y = 0.0f;
            switch (gravity2) {
                case LEFT:
                    x = (leftX - width) - minDistance;
                    y = !(topY >= height) ? bottomY : topY - height;
                    break;
                case TOP:
                    x = width + leftX <= stage.getWidth() ? leftX : rightX - width;
                    y = topY + minDistance;
                    break;
                case RIGHT:
                    x = rightX + minDistance;
                    y = !(topY >= height) ? bottomY : topY - height;
                    break;
                case BOTTOM:
                    x = width + leftX <= stage.getWidth() ? leftX : rightX - width;
                    y = (bottomY - minDistance) - height;
                    break;
            }
            position.set(x, y);
        }
        return position;
    }

    private void drawMasks(Batch batch) {
        Gdx.gl.glColorMask(false, false, false, true);
        batch.setBlendFunction(1, 0);
        batch.begin();
        Color color = batch.getColor();
        batch.setColor(color.r, color.g, color.b, 1.0f - (0.6f * getAlpha()));
        batch.draw(this.maskBg, 0.0f, 0.0f, getWidth(), getHeight());
        batch.setColor(color.r, color.g, color.b, 1.0f);
        for (int i = 0; i < this.highlights.size; i++) {
            Rectangle rect = this.highlights.get(i);
            TutorialConfig.TargetShape shape = this.highlightsShapes.get(i);
            TextureRegion shapeTexture = shape.equals(TutorialConfig.TargetShape.SQUARE) ? this.maskSquare : this.maskCircle;
            float padding = shape.equals(TutorialConfig.TargetShape.SQUARE) ? 0.0f : 5.0f;
            if (shape.equals(TutorialConfig.TargetShape.SQUARE) || getAlpha() == 1.0f) {
                batch.draw(shapeTexture, rect.x - padding, rect.y - padding, (2.0f * padding) + rect.width, (2.0f * padding) + rect.height);
            }
        }
        batch.flush();
    }
}
