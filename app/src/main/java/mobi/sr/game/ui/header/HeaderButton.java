package mobi.sr.game.ui.header;

import com.badlogic.gdx.graphics.g2d.Batch;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.SRButton;
import mobi.sr.game.ui.base.Button;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class HeaderButton extends SRButton {
    protected final float FONT_SIZE;
    protected Image corner;
    private boolean isCorner;
    private boolean isShown;

    protected HeaderButton(Button.ButtonStyle style) {
        super(style);
        this.FONT_SIZE = 54.0f;
        this.isShown = true;
        this.isCorner = true;
        this.corner = new Image(SRGame.getInstance().getAtlasCommon().findRegion("expand_corner_active"));
        addActor(this.corner);
        this.corner.setPosition(8.0f, 4.0f);
    }

    public void showCorner(boolean visible) {
        this.isCorner = visible;
        if (this.isCorner && !isDisabled()) {
            this.corner.setVisible(true);
        } else {
            this.corner.setVisible(false);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getWidth() {
        if (isVisible() && this.isShown) {
            return super.getWidth();
        }
        return 0.0f;
    }

    protected void updateLabel() {
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public void setVisible(boolean visible) {
        super.setVisible(visible);
        updateLabel();
    }

    public void setShown(boolean shown) {
        this.isShown = shown;
    }

    public boolean isShown() {
        return this.isShown;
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

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Button, com.badlogic.gdx.scenes.scene2d.utils.Disableable
    public void setDisabled(boolean isDisabled) {
        super.setDisabled(isDisabled);
        if (!isDisabled) {
            if (isDisabled || !this.isCorner) {
                return;
            }
            this.corner.setVisible(true);
            return;
        }
        this.corner.setVisible(false);
    }
}
