package mobi.sr.game.ui.paint;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import mobi.sr.game.car.render.CarRender;
import mobi.sr.game.car.render.DecalInfo;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.utils.OneTouchListener;
import mobi.sr.game.utils.SquareMathUtils;

/* JADX INFO: loaded from: classes3.dex */
public class DecalLinkWidget extends Container {
    private ControlRotate controlRotate;
    private int decalId;
    private DecalInfo info;
    private boolean isSelected;
    private DecalLinkListener listener;
    private CarLinkWidget parent;
    private boolean isNeedUpdate = false;
    private Image selected = new Image();

    public interface DecalLinkListener {
        void decalClicked(DecalLinkWidget decalLinkWidget);

        void updateCameraPosition(DecalLinkWidget decalLinkWidget, float f, float f2);

        void updatePosition(DecalLinkWidget decalLinkWidget, float f, float f2);

        void updateRotation(DecalLinkWidget decalLinkWidget, float f);

        void updateScale(DecalLinkWidget decalLinkWidget, float f);
    }

    public DecalLinkWidget(TextureAtlas atlas, CarLinkWidget parentArg, int decalId) {
        this.parent = parentArg;
        this.decalId = decalId;
        this.selected.setFillParent(true);
        this.selected.setVisible(false);
        this.selected.setPatch(atlas.createPatch("decal_link_selected"));
        this.controlRotate = ControlRotate.newInstance(atlas);
        this.controlRotate.setVisible(false);
        addActor(this.controlRotate);
        addListeners();
    }

    private void addListeners() {
        addListener(new ActorGestureListener() { // from class: mobi.sr.game.ui.paint.DecalLinkWidget.1
            private int pointer = -1;
            private float oldX = 0.0f;
            private float oldY = 0.0f;
            private final Vector2 vec = new Vector2();
            private boolean zooming = false;
            private float newX = 0.0f;
            private float newY = 0.0f;

            @Override // com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener
            public void touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (this.pointer != -1) {
                    this.zooming = true;
                    return;
                }
                this.pointer = pointer;
                this.vec.set(x, y);
                Vector2 coord = DecalLinkWidget.this.localToParentCoordinates(this.vec);
                this.oldX = coord.x;
                this.oldY = coord.y;
                DecalLinkWidget.this.updateBounds();
            }

            @Override // com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener
            public void pan(InputEvent event, float x, float y, float deltaX, float deltaY) {
                if (DecalLinkWidget.this.info != null && !this.zooming && DecalLinkWidget.this.isSelected()) {
                    this.vec.set(x, y);
                    Vector2 coord = DecalLinkWidget.this.localToParentCoordinates(this.vec);
                    float px = coord.x;
                    float py = coord.y;
                    float dx = px - this.oldX;
                    float dy = py - this.oldY;
                    this.oldX = px;
                    this.oldY = py;
                    float wdx = dx / DecalLinkWidget.this.parent.getPointsPerMeterX();
                    float wdy = dy / DecalLinkWidget.this.parent.getPointsPerMeterY();
                    float newX = DecalLinkWidget.this.info.getX() + wdx;
                    float newY = DecalLinkWidget.this.info.getY() + wdy;
                    if (DecalLinkWidget.this.listener != null) {
                        DecalLinkWidget.this.listener.updatePosition(DecalLinkWidget.this, newX, newY);
                        this.newX = newX;
                        this.newY = newY;
                        DecalLinkWidget.this.updateBounds();
                    }
                }
            }

            @Override // com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                if (this.pointer == pointer) {
                    this.pointer = -1;
                    this.zooming = false;
                    if (DecalLinkWidget.this.listener != null) {
                        DecalLinkWidget.this.listener.updateCameraPosition(DecalLinkWidget.this, this.newX, this.newY);
                    }
                    DecalLinkWidget.this.updateBounds();
                }
            }
        });
        this.controlRotate.setListener(new ControlRotate.ControlRotateListener() { // from class: mobi.sr.game.ui.paint.DecalLinkWidget.2
            @Override // mobi.sr.game.ui.paint.DecalLinkWidget.ControlRotate.ControlRotateListener
            public void changeValue(float da) {
                if (DecalLinkWidget.this.info != null && DecalLinkWidget.this.isSelected()) {
                    float newRotation = SquareMathUtils.normalAbsoluteAngleDegrees(DecalLinkWidget.this.info.getRotation() + da);
                    if (DecalLinkWidget.this.listener != null) {
                        DecalLinkWidget.this.listener.updateRotation(DecalLinkWidget.this, newRotation);
                        DecalLinkWidget.this.updateBounds();
                    }
                }
            }
        });
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        if (this.isNeedUpdate) {
            updateBounds();
        }
        super.act(delta);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        updateBounds();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateBounds() {
        if (this.info == null) {
            DecalInfo info = this.parent.getCarEntity().getCarRender().getDecalInfo(this.decalId);
            if (info == null) {
                this.isNeedUpdate = true;
                return;
            } else {
                this.info = info;
                this.isNeedUpdate = false;
            }
        }
        if (this.info.getDecal() != null && !this.info.isAssetDisposed()) {
            float worldX = this.info.getX();
            float worldY = this.info.getY();
            float worldWidth = this.info.getWidthMeters();
            float worldHeight = this.info.getHeightMeters();
            float worldScale = this.info.getScale();
            float ppmx = this.parent.getPointsPerMeterX();
            float ppmy = this.parent.getPointsPerMeterY();
            float actorWidth = worldWidth * worldScale * ppmx;
            float actorHeight = worldHeight * worldScale * ppmy;
            CarRender carRender = this.parent.getCarEntity().getCarRender();
            float originX = this.parent.getWidth() * (carRender.getOriginX() / carRender.getWidth());
            float originY = this.parent.getHeight() * (carRender.getOriginY() / carRender.getHeight());
            float actorX = ((worldX * ppmx) + originX) - (0.5f * actorWidth);
            float actorY = ((worldY * ppmy) + originY) - (0.5f * actorHeight);
            float size = 2.0f * ppmx;
            this.controlRotate.setSize(size, size);
            this.controlRotate.setPosition(0.5f * actorWidth, 0.5f * actorHeight, 1);
            setPosition(actorX, actorY);
            setSize(actorWidth, actorHeight);
            setOrigin(1);
            setRotation(this.info.getRotation());
        }
    }

    public boolean isSelected() {
        return this.isSelected;
    }

    public void setSelected(boolean selected) {
        this.isSelected = selected;
        this.controlRotate.setVisible(selected);
        this.selected.setVisible(selected);
        setTouchable(selected);
        updateBounds();
    }

    public int getDecalId() {
        return this.decalId;
    }

    public void setListener(DecalLinkListener listener) {
        this.listener = listener;
    }

    public static class ControlRotate extends Container {
        private Image down;
        private ControlRotateListener listener;
        private Image up = new Image();

        public interface ControlRotateListener {
            void changeValue(float f);
        }

        public ControlRotate(TextureAtlas atlas) {
            this.up.setFillParent(true);
            this.up.setRegion(atlas.findRegion("control_rotate_up"));
            addActor(this.up);
            this.down = new Image();
            this.down.setFillParent(true);
            this.down.setRegion(atlas.findRegion("control_rotate_down"));
            this.down.setVisible(false);
            addActor(this.down);
            setTouchable(true);
            this.down.setTouchable(Touchable.disabled);
            this.up.setTouchable(Touchable.disabled);
            addListeners();
        }

        private void addListeners() {
            addCaptureListener(new OneTouchListener() { // from class: mobi.sr.game.ui.paint.DecalLinkWidget.ControlRotate.1
                private float oldX = 0.0f;
                private float oldY = 0.0f;
                private final Vector2 vec = new Vector2();

                @Override // mobi.sr.game.ui.utils.OneTouchListener
                public boolean touchDown(InputEvent event, float x, float y, int button) {
                    float size = (ControlRotate.this.getWidth() + ControlRotate.this.getHeight()) * 0.25f;
                    float cx = ControlRotate.this.getWidth() * 0.5f;
                    float cy = ControlRotate.this.getHeight() * 0.5f;
                    if (cx == x && cy == y) {
                        return false;
                    }
                    float px = x - cx;
                    float py = y - cy;
                    float tr = (float) Math.sqrt((px * px) + (py * py));
                    float r1 = size * 0.7f;
                    float r2 = size * 0.9f;
                    if (!SquareMathUtils.between(tr, r1, r2)) {
                        return false;
                    }
                    event.setBubbles(false);
                    this.oldX = x;
                    this.oldY = y;
                    ControlRotate.this.down.setVisible(true);
                    return true;
                }

                @Override // mobi.sr.game.ui.utils.OneTouchListener
                public void touchDragged(InputEvent event, float x, float y) {
                    computeRotate(x, y);
                }

                @Override // mobi.sr.game.ui.utils.OneTouchListener
                public void touchUp(InputEvent event, float x, float y, int button) {
                    computeRotate(x, y);
                    ControlRotate.this.down.setVisible(false);
                }

                private void computeRotate(float x, float y) {
                    float cx = ControlRotate.this.getWidth() * 0.5f;
                    float cy = ControlRotate.this.getHeight() * 0.5f;
                    if (cx != x || cy != y) {
                        this.vec.x = this.oldX - cx;
                        this.vec.y = this.oldY - cy;
                        float a1 = this.vec.angle();
                        this.vec.x = x - cx;
                        this.vec.y = y - cy;
                        float a2 = this.vec.angle();
                        float da = a2 - a1;
                        if (ControlRotate.this.listener != null && Math.abs(da) > 3.0f) {
                            ControlRotate.this.listener.changeValue(da);
                        }
                    }
                }
            });
        }

        public static ControlRotate newInstance(TextureAtlas atlas) {
            ControlRotate instance = new ControlRotate(atlas);
            return instance;
        }

        @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
        public void act(float delta) {
            super.act(delta);
            this.up.setOrigin(1);
            this.up.setRotation(-getParent().getRotation());
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.up.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.up.getPrefHeight();
        }

        public void setListener(ControlRotateListener listener) {
            this.listener = listener;
        }
    }
}
