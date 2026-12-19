package mobi.sr.game.ui.menu.dyno;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import java.util.HashMap;
import mobi.square.common.exception.GameException;
import mobi.square.common.net.Pack;
import mobi.square.net.GdxPackListener;
import mobi.sr.game.SRGame;
import mobi.sr.game.car.physics.part.engine.OBD2;
import mobi.sr.game.res.SRAtlasNames;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.dyno.DynoSpeed;

/* JADX INFO: loaded from: classes3.dex */
class SpeedInfoWidget extends Container {
    private Image background;
    private DynoSpeed currentTest;
    private float fontSize;
    private OBD2 obd2;
    private Table root;
    private SRTextButton saveButton;
    private float timer = 0.0f;
    private boolean started = false;
    private HashMap<Integer, AdaptiveLabel> values = new HashMap<>();

    SpeedInfoWidget(float fontSize) {
        this.fontSize = fontSize;
        TextureAtlas atlas = SRGame.getInstance().getAtlas(SRAtlasNames.DYNO);
        this.background = new Image(atlas.findRegion("dyno_info_bg"));
        addActor(this.background);
        this.root = new Table();
        this.root.setFillParent(true);
        addActor(this.root);
        this.saveButton = SRTextButton.newFlatButton(SRGame.getInstance().getString("L_SAVE_DYNO_TEST", new Object[0]));
        addActor(this.saveButton);
        addListeners();
    }

    private void addListeners() {
        this.saveButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.dyno.SpeedInfoWidget.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                final Stage stage;
                if (event == 1 && SpeedInfoWidget.this.currentTest != null && (stage = SpeedInfoWidget.this.getStage()) != null && (stage instanceof GameStage)) {
                    ((GameStage) stage).showLoading(SRGame.getInstance().getString("L_SAVING", new Object[0]));
                    SRGame.getInstance().getController().saveSpeedTest(SpeedInfoWidget.this.currentTest, new GdxPackListener() { // from class: mobi.sr.game.ui.menu.dyno.SpeedInfoWidget.1.1
                        @Override // mobi.square.net.IGdxPackListener
                        public void onReceive(Pack pack) {
                            ((GameStage) stage).hideLoading();
                            try {
                                SRGame.getInstance().getController().handleUpdateDyno(pack);
                                SpeedInfoWidget.this.saveButton.setDisabled(true);
                            } catch (GameException e) {
                                ((GameStage) stage).handleGameException(e);
                            }
                        }
                    });
                }
            }
        });
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
    }

    public void updateData(int gear, float speed) {
        if (this.values.containsKey(Integer.valueOf(gear))) {
            this.values.get(Integer.valueOf(gear)).setText(String.valueOf(SRUtils.formatFloat0(speed)));
        }
    }

    private void setupContent() {
        this.root.clear();
        this.values.clear();
        DistanceFieldFont font = SRGame.getInstance().getFontTahoma();
        AdaptiveLabel.AdaptiveLabelStyle blueStyle = new AdaptiveLabel.AdaptiveLabelStyle(font, Color.valueOf("65e3fa"), this.fontSize);
        int gearsCount = this.obd2.getMaxGear();
        int i = 1;
        while (i <= gearsCount) {
            AdaptiveLabel label = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_SPEED_TEST_GEAR_" + i, new Object[0]), blueStyle);
            AdaptiveLabel value = AdaptiveLabel.newInstance("--", blueStyle);
            this.root.add(label).pad(5.0f).left().padLeft(25.0f).padTop(i == 1 ? 25.0f : 5.0f);
            this.root.add(value).pad(5.0f).padLeft(25.0f).left().growX().padTop(i == 1 ? 25.0f : 5.0f).row();
            this.values.put(Integer.valueOf(i), value);
            i++;
        }
        this.root.add().colspan(2).expand();
    }

    public void setupCurrentTest(DynoSpeed test) {
        this.currentTest = test;
        if (test != null) {
            this.saveButton.setDisabled(false);
            this.saveButton.setVisible(true);
        } else {
            this.saveButton.setDisabled(true);
            this.saveButton.setVisible(true);
        }
    }

    public void setStarted(boolean started) {
        this.started = started;
        if (started) {
            setupContent();
            this.saveButton.setDisabled(true);
            this.saveButton.setVisible(false);
        } else if (this.currentTest != null) {
            this.saveButton.setDisabled(false);
            this.saveButton.setVisible(true);
        }
    }

    public boolean isStarted() {
        return this.started;
    }

    public void connectOBD2(OBD2 obd2) {
        this.obd2 = obd2;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        this.background.setSize(getWidth(), getHeight());
        this.saveButton.setPosition((getWidth() - this.saveButton.getWidth()) - 5.0f, 5.0f);
    }
}
