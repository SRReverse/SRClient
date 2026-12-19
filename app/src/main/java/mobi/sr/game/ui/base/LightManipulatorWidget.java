package mobi.sr.game.ui.base;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import mobi.sr.game.car.light.Light;
import mobi.sr.game.ui.viewer.base.WorldViewer;

/* JADX INFO: loaded from: classes3.dex */
public class LightManipulatorWidget extends Container {
    private Light light;
    private WorldViewer viewer;
    private Vector2 tmp = new Vector2();

    protected LightManipulatorWidget(WorldViewer viewer, Light light) {
        this.viewer = viewer;
        this.light = light;
        setTouchable(Touchable.enabled);
        setSize(200.0f, 200.0f);
        addListeners();
    }

    public static LightManipulatorWidget newInstance(WorldViewer viewer, Light light) {
        LightManipulatorWidget instance = new LightManipulatorWidget(viewer, light);
        return instance;
    }

    private void addListeners() {
        addListener(new InputListener() { // from class: mobi.sr.game.ui.base.LightManipulatorWidget.1
            private float offsetX;
            private float offsetY;
            private int pointer = -1;
            private Vector2 tmp = new Vector2();

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (this.pointer != -1 || button != 0) {
                    return false;
                }
                this.pointer = pointer;
                this.offsetX = x;
                this.offsetY = y;
                return true;
            }

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public void touchDragged(InputEvent event, float x, float y, int pointer) {
                if (this.pointer == pointer) {
                    this.tmp.x = x;
                    this.tmp.y = y;
                    LightManipulatorWidget.this.localToParentCoordinates(this.tmp);
                    LightManipulatorWidget.this.setX(this.tmp.x - this.offsetX);
                    LightManipulatorWidget.this.setY(this.tmp.y - this.offsetY);
                    LightManipulatorWidget.this.updateLightPosition();
                }
            }

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                if (this.pointer == pointer) {
                    this.pointer = -1;
                    this.tmp.x = x;
                    this.tmp.y = y;
                    LightManipulatorWidget.this.localToParentCoordinates(this.tmp);
                    LightManipulatorWidget.this.setX(this.tmp.x - this.offsetX);
                    LightManipulatorWidget.this.setY(this.tmp.y - this.offsetY);
                    LightManipulatorWidget.this.updateLightPosition();
                }
            }
        });
        addListener(new InputListener() { // from class: mobi.sr.game.ui.base.LightManipulatorWidget.2
            private float rotation;
            private int pointer = -1;
            private Vector2 tmp = new Vector2();

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (this.pointer != -1 || button != 1) {
                    return false;
                }
                this.pointer = pointer;
                this.tmp.x = x - (LightManipulatorWidget.this.getWidth() * 0.5f);
                this.tmp.y = y - (LightManipulatorWidget.this.getHeight() * 0.5f);
                if (!this.tmp.isZero()) {
                    this.rotation = this.tmp.angle();
                } else {
                    this.rotation = 0.0f;
                }
                return true;
            }

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public void touchDragged(InputEvent event, float x, float y, int pointer) {
                if (this.pointer == pointer) {
                    this.tmp.x = x - (LightManipulatorWidget.this.getWidth() * 0.5f);
                    this.tmp.y = y - (LightManipulatorWidget.this.getHeight() * 0.5f);
                    float angle = 0.0f;
                    if (!this.tmp.isZero()) {
                        angle = this.tmp.angle();
                    }
                    LightManipulatorWidget.this.rotateBy(angle - this.rotation);
                    LightManipulatorWidget.this.updateLightRotation();
                }
            }

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                if (this.pointer == pointer) {
                    this.pointer = -1;
                    this.tmp.x = x - (LightManipulatorWidget.this.getWidth() * 0.5f);
                    this.tmp.y = y - (LightManipulatorWidget.this.getHeight() * 0.5f);
                    float angle = 0.0f;
                    if (!this.tmp.isZero()) {
                        angle = this.tmp.angle();
                    }
                    LightManipulatorWidget.this.rotateBy(angle - this.rotation);
                    LightManipulatorWidget.this.updateLightRotation();
                }
            }
        });
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        updateWidgetPosition();
        updateWidgetRotation();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        setOrigin(1);
    }

    private void updateWidgetPosition() {
        Vector2 position = this.light.getPosition();
        this.viewer.worldToActorCoordinates(this.tmp, position);
        setPosition(this.tmp.x, this.tmp.y, 1);
    }

    private void updateWidgetRotation() {
        setRotation(this.light.getRotation());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateLightPosition() {
        float x = getX(1);
        float y = getY(1);
        this.viewer.actorToWorldCoordinates(this.tmp, x, y);
        this.light.setPosition(this.tmp.x, this.tmp.y);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateLightRotation() {
        this.light.setRotation(getRotation());
    }
}
