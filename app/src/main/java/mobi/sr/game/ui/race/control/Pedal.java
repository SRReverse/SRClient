package mobi.sr.game.ui.race.control;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import mobi.sr.game.SRKeymap;
import mobi.sr.game.ui.base.Button;

/* JADX INFO: loaded from: classes3.dex */
public class Pedal extends Button {
    private String action;
    private boolean activated;
    private PedalListener listener;

    public interface PedalListener {
        void pedalDown();

        void pedalUp();
    }

    public Pedal(Button.ButtonStyle style) {
        this(style, "");
    }

    public Pedal(Button.ButtonStyle style, String action) {
        super(style);
        this.action = "";
        this.action = action;
        addListeners();
    }

    public static Pedal newInstance(Button.ButtonStyle style) {
        return newInstance(style, "");
    }

    public static Pedal newInstance(Button.ButtonStyle style, String action) {
        Pedal instance = new Pedal(style, action);
        return instance;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        if (isVisible()) {
            super.act(delta);
        }
    }

    @Override // mobi.sr.game.ui.base.Button, com.badlogic.gdx.scenes.scene2d.ui.Button, com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        if (isVisible()) {
            super.draw(batch, parentAlpha);
        }
    }

    private boolean isActionPressed() {
        return (this.action == null || this.action.isEmpty() || this.listener == null || !SRKeymap.getInstance().isPressed(this.action)) ? false : true;
    }

    private void addListeners() {
        addListener(new InputListener() { // from class: mobi.sr.game.ui.race.control.Pedal.1
            private int pointer = -1;

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (this.pointer != -1) {
                    return false;
                }
                this.pointer = pointer;
                if (Pedal.this.listener != null) {
                    Pedal.this.listener.pedalDown();
                }
                return true;
            }

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                Pedal.this.setChecked(false);
                if (this.pointer == pointer) {
                    this.pointer = -1;
                    if (Pedal.this.listener != null) {
                        Pedal.this.listener.pedalUp();
                    }
                }
            }

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                if (this.pointer == -1 && pointer != -1) {
                    this.pointer = pointer;
                    if (Pedal.this.listener != null) {
                        Pedal.this.setChecked(true);
                        Pedal.this.listener.pedalDown();
                    }
                }
            }

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                Pedal.this.setChecked(false);
                if (pointer != -1 && this.pointer == pointer) {
                    this.pointer = -1;
                    if (Pedal.this.listener != null) {
                        Pedal.this.listener.pedalUp();
                    }
                }
            }
        });
    }

    public boolean handleKeyDown(InputEvent event, int keycode) {
        if (!isActionPressed()) {
            return false;
        }
        this.activated = true;
        this.listener.pedalDown();
        return true;
    }

    public boolean handleKeyUp(InputEvent event, int keycode) {
        if (!this.activated || isActionPressed()) {
            return false;
        }
        this.listener.pedalUp();
        this.activated = false;
        return true;
    }

    public String getAction() {
        return this.action;
    }

    public void setListener(PedalListener listener) {
        this.listener = listener;
    }
}
