package mobi.sr.game.ui.menu.dyno;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.square.common.exception.GameException;
import mobi.square.common.net.Pack;
import mobi.square.net.GdxPackListener;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRAtlasNames;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.dyno.DynoTest;

/* JADX INFO: loaded from: classes3.dex */
class DynoInfoResultWidget extends Container {
    private Image background;
    private AdaptiveLabel currentLabel;
    private AdaptiveLabel currentPeakHpLabel;
    private AdaptiveLabel currentPeakHpValue;
    private AdaptiveLabel currentPeakTqLabel;
    private AdaptiveLabel currentPeakTqValue;
    private DynoTest currentTest;
    private AdaptiveLabel peakHpLabel;
    private AdaptiveLabel peakHpValue;
    private AdaptiveLabel peakTqLabel;
    private AdaptiveLabel peakTqValue;
    private Table root;
    private SRTextButton saveButton;
    private AdaptiveLabel savedLabel;

    DynoInfoResultWidget() {
        TextureAtlas atlas = SRGame.getInstance().getAtlas(SRAtlasNames.DYNO);
        DistanceFieldFont font = SRGame.getInstance().getFontTahoma();
        AdaptiveLabel.AdaptiveLabelStyle blueStyle = new AdaptiveLabel.AdaptiveLabelStyle(font, Color.valueOf("65e3fa"), 32.0f);
        AdaptiveLabel.AdaptiveLabelStyle greenStyle = new AdaptiveLabel.AdaptiveLabelStyle(font, Color.valueOf("00fe96"), 32.0f);
        AdaptiveLabel.AdaptiveLabelStyle redStyle = new AdaptiveLabel.AdaptiveLabelStyle(font, Color.valueOf("ee7af9"), 32.0f);
        AdaptiveLabel.AdaptiveLabelStyle whiteStyle = new AdaptiveLabel.AdaptiveLabelStyle(font, Color.valueOf("dbf1fe"), 32.0f);
        this.background = new Image(atlas.findRegion("dyno_info_bg"));
        addActor(this.background);
        this.root = new Table();
        this.root.setFillParent(true);
        addActor(this.root);
        this.savedLabel = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_SAVED_DYNO_TEST", new Object[0]), whiteStyle);
        this.root.add(this.savedLabel).left().pad(10.0f).padTop(50.0f).padLeft(50.0f).colspan(2).row();
        this.peakHpLabel = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_DYNO_PEAK_HP_LABEL", new Object[0]), blueStyle);
        this.peakHpValue = AdaptiveLabel.newInstance("--", greenStyle);
        this.root.add(this.peakHpLabel).pad(10.0f).left().padLeft(50.0f);
        this.root.add(this.peakHpValue).pad(10.0f).left().growX().row();
        this.peakTqLabel = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_DYNO_PEAK_TORQUE_LABEL", new Object[0]), blueStyle);
        this.peakTqValue = AdaptiveLabel.newInstance("--", redStyle);
        this.root.add(this.peakTqLabel).pad(10.0f).left().padLeft(50.0f);
        this.root.add(this.peakTqValue).pad(10.0f).left().growX().row();
        this.currentLabel = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_CURRENT_DYNO_TEST", new Object[0]), whiteStyle);
        this.root.add(this.currentLabel).left().pad(10.0f).padTop(50.0f).padLeft(50.0f).colspan(2).row();
        this.currentPeakHpLabel = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_DYNO_PEAK_HP_LABEL", new Object[0]), blueStyle);
        this.currentPeakHpValue = AdaptiveLabel.newInstance("--", greenStyle);
        this.root.add(this.currentPeakHpLabel).pad(10.0f).left().padLeft(50.0f);
        this.root.add(this.currentPeakHpValue).pad(10.0f).left().growX().row();
        this.currentPeakTqLabel = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_DYNO_PEAK_TORQUE_LABEL", new Object[0]), blueStyle);
        this.currentPeakTqValue = AdaptiveLabel.newInstance("--", redStyle);
        this.root.add(this.currentPeakTqLabel).pad(10.0f).left().padLeft(50.0f);
        this.root.add(this.currentPeakTqValue).pad(10.0f).left().growX().row();
        this.root.add().colspan(2).grow();
        this.saveButton = SRTextButton.newFlatButton(SRGame.getInstance().getString("L_SAVE_DYNO_TEST", new Object[0]));
        addActor(this.saveButton);
        addListeners();
    }

    public void setupSavedTest(DynoTest test) {
        if (test != null) {
            this.savedLabel.setText(SRGame.getInstance().getString("L_SAVED_DYNO_TEST", new Object[0]) + ": " + SRGame.getInstance().getCarName(test.getCarId()));
            this.peakHpValue.setText(SRUtils.formatFloat1(test.getMaxHp()));
            this.peakTqValue.setText(SRUtils.formatFloat1(test.getMaxTorque()));
        } else {
            this.savedLabel.setText(SRGame.getInstance().getString("L_SAVED_DYNO_TEST", new Object[0]));
            this.peakHpValue.setText("--");
            this.peakTqValue.setText("--");
        }
    }

    public void setupCurrentTest(DynoTest test) {
        this.currentTest = test;
        if (test != null) {
            this.currentLabel.setText(SRGame.getInstance().getString("L_CURRENT_DYNO_TEST", new Object[0]) + ": " + SRGame.getInstance().getCarName(test.getCarId()));
            this.currentPeakHpValue.setText(SRUtils.formatFloat1(test.getMaxHp()));
            this.currentPeakTqValue.setText(SRUtils.formatFloat1(test.getMaxTorque()));
            this.saveButton.setDisabled(false);
            this.saveButton.setVisible(true);
            return;
        }
        this.currentLabel.setText(SRGame.getInstance().getString("L_CURRENT_DYNO_TEST", new Object[0]));
        this.currentPeakHpValue.setText("--");
        this.currentPeakTqValue.setText("--");
        this.saveButton.setDisabled(true);
        this.saveButton.setVisible(true);
    }

    private void addListeners() {
        this.saveButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.dyno.DynoInfoResultWidget.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                final Stage stage;
                if (event == 1 && DynoInfoResultWidget.this.currentTest != null && (stage = DynoInfoResultWidget.this.getStage()) != null && (stage instanceof GameStage)) {
                    ((GameStage) stage).showLoading(SRGame.getInstance().getString("L_SAVING", new Object[0]));
                    SRGame.getInstance().getController().saveDynoTest(DynoInfoResultWidget.this.currentTest, new GdxPackListener() { // from class: mobi.sr.game.ui.menu.dyno.DynoInfoResultWidget.1.1
                        @Override // mobi.square.net.IGdxPackListener
                        public void onReceive(Pack pack) {
                            ((GameStage) stage).hideLoading();
                            try {
                                SRGame.getInstance().getController().handleUpdateDyno(pack);
                                DynoInfoResultWidget.this.saveButton.setDisabled(true);
                            } catch (GameException e) {
                                ((GameStage) stage).handleGameException(e);
                            }
                        }
                    });
                }
            }
        });
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        this.background.setSize(getWidth(), getHeight());
        this.saveButton.setPosition((getWidth() - this.saveButton.getWidth()) - 5.0f, 5.0f);
    }
}
