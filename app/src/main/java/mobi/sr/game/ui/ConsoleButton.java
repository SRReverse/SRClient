package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Button;
import mobi.sr.game.utils.observer.IObserver;

/* JADX INFO: loaded from: classes3.dex */
public class ConsoleButton extends Button {
    private Cell<Label> cellLabel;
    private Label label;
    private ConsoleButtonListener listener;

    public interface ConsoleButtonListener {
        void clicked();
    }

    public ConsoleButton() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        BitmapFont fontDejavu = SRGame.getInstance().getFontDejavu();
        Button.ButtonStyle style = new Button.ButtonStyle();
        style.up = new NinePatchDrawable(atlasCommon.createPatch("console_bg"));
        style.pressedScale = 0.9f;
        setStyle(style);
        Label.LabelStyle styleLabel = new Label.LabelStyle();
        styleLabel.font = fontDejavu;
        styleLabel.fontColor = Color.BLACK;
        this.label = new Label("CON", styleLabel);
        this.cellLabel = add(this.label);
        pack();
        setOrigin(1);
        addListeners();
    }

    private void addListeners() {
        addObserver(new IObserver() { // from class: mobi.sr.game.ui.ConsoleButton.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && ConsoleButton.this.listener != null) {
                    ConsoleButton.this.listener.clicked();
                }
            }
        });
    }

    public static ConsoleButton newInstance() {
        ConsoleButton instance = new ConsoleButton();
        return instance;
    }

    public static ConsoleButton newInstance(String text) {
        ConsoleButton instance = new ConsoleButton();
        instance.label.setText(text);
        return instance;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        Stage stage = getStage();
        Group parent = getParent();
        if (stage != null && parent != null) {
            toFront();
            float parentWidth = stage.getRoot() == parent ? stage.getWidth() : parent.getWidth();
            float newX = parentWidth - getWidth();
            if (getX() != newX || getY() != 0.0f) {
                setPosition(newX, 0.0f);
            }
        }
    }

    public void setListener(ConsoleButtonListener listener) {
        this.listener = listener;
    }
}
