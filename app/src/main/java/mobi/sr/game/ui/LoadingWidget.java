package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import mobi.sr.game.SRGame;
import mobi.sr.game.statistics.Statistics;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.BackgroundTable;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class LoadingWidget extends BackgroundTable {
    private int index;
    private AdaptiveLabel label;
    private LoadingTurboShellWidget shell;
    private String title;
    private float u_time;

    private LoadingWidget(boolean shading) {
        TextureAtlas atlasBase = SRGame.getInstance().getAtlasBase();
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontNeuropol();
        AdaptiveLabel.AdaptiveLabelStyle styleLoading = new AdaptiveLabel.AdaptiveLabelStyle();
        styleLoading.font = fontTahoma;
        styleLoading.fontColor = Color.WHITE;
        styleLoading.fontSize = 48.0f;
        if (shading) {
            setRegion(atlasBase.findRegion("shading"));
            getBackground().setCustomShader(SRGame.getInstance().getShaderLoading());
            getBackground().setShaderParams(new Image.ImageCustomShaderParams() { // from class: mobi.sr.game.ui.LoadingWidget.1
                @Override // mobi.sr.game.ui.base.Image.ImageCustomShaderParams
                public void onSetCustomShader(ShaderProgram shader) {
                    shader.setUniformf("u_resolution", LoadingWidget.this.getStage().getViewport().getScreenWidth(), LoadingWidget.this.getStage().getViewport().getScreenHeight());
                    shader.setUniformf("u_time", LoadingWidget.this.u_time);
                }
            });
        }
        this.title = SRGame.getInstance().getBaseString("L_LOADING_WIDGET_TITLE");
        this.label = AdaptiveLabel.newInstance(this.title, styleLoading);
        this.label.setAlignment(8);
        this.shell = new LoadingTurboShellWidget();
        getRoot().center();
        getRoot().add(this.shell).padRight(15.0f);
        getRoot().add(this.label);
        this.index = 0;
        this.label.setText(this.title);
    }

    public static LoadingWidget newInstance() {
        LoadingWidget instance = new LoadingWidget(true);
        return instance;
    }

    public static LoadingWidget newInstance(boolean shading) {
        LoadingWidget instance = new LoadingWidget(shading);
        return instance;
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        if (isVisible()) {
            this.shell.update(delta);
            this.u_time += delta;
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public void setVisible(boolean visible) {
        super.setVisible(visible);
    }

    public void show(String string) {
        if (string == null) {
            this.title = SRGame.getInstance().getBaseString("L_LOADING_WIDGET_TITLE");
        } else {
            this.title = string;
        }
        try {
            this.label.setText(this.title);
        } catch (Exception e) {
            Statistics.onError(e);
        }
        setVisible(true);
    }

    public void hide() {
        setVisible(false);
    }
}
