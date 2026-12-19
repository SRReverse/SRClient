package mobi.sr.game.ui.menu.dyno;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRAtlasNames;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
class GraphLine extends Container {
    private Image position_down;
    private Image position_line;
    private Image position_up;
    private Image position_y;

    GraphLine() {
        TextureAtlas atlas = SRGame.getInstance().getAtlas(SRAtlasNames.DYNO);
        this.position_up = new Image(atlas.findRegion("position_knob_up"));
        this.position_down = new Image(atlas.findRegion("position_knob_down"));
        this.position_line = new Image(atlas.findRegion("position_line"));
        this.position_y = new Image(atlas.findRegion("position_line"));
        addActor(this.position_line);
        addActor(this.position_y);
        addActor(this.position_up);
        addActor(this.position_down);
        hideMark();
    }

    public void setMarkY(float y) {
        this.position_y.setY(y);
    }

    public void hideMark() {
        this.position_y.setVisible(false);
    }

    public void showMark() {
        this.position_y.setVisible(true);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        batch.setShader(SRGame.getInstance().getShaderScreen());
        super.draw(batch, parentAlpha);
        batch.setShader(null);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public void setSize(float width, float height) {
        super.setSize(width, height);
        float knobWidth = this.position_up.getWidth();
        float knobHeight = this.position_up.getHeight();
        this.position_up.setPosition((-knobWidth) * 0.5f, height - knobHeight);
        this.position_down.setPosition((-knobWidth) * 0.5f, 0.0f);
        this.position_line.setSize(2.0f, height - (knobHeight * 3.0f));
        this.position_line.setPosition(0.0f, 1.5f * knobHeight);
        this.position_y.setSize(11.0f, 3.0f);
        this.position_y.setPosition(-5.0f, 0.0f);
    }
}
