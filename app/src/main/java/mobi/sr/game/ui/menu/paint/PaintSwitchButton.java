package mobi.sr.game.ui.menu.paint;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.buttons.RoundButtonStyle;
import mobi.sr.game.ui.base.buttons.SRRoundButton;

/* JADX INFO: loaded from: classes3.dex */
public class PaintSwitchButton extends SRRoundButton {
    private boolean isChecked;

    protected PaintSwitchButton(String text, RoundButtonStyle style) {
        super(text, style);
        this.isChecked = false;
        setState(SRRoundButton.RoundButtonState.NORMAL);
        setChecked(false);
    }

    public static PaintSwitchButton newInstance() {
        TextureAtlas atlas = SRGame.getInstance().getAtlas("atlas/Paint.pack");
        RoundButtonStyle style = new RoundButtonStyle();
        style.icon = new TextureRegionDrawable(atlas.findRegion("icon_move"));
        style.iconActive = new TextureRegionDrawable(atlas.findRegion("icon_paint"));
        style.isLine = false;
        style.shaderEffect = false;
        PaintSwitchButton instance = new PaintSwitchButton("", style);
        return instance;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Button
    public void toggle() {
        setChecked(!this.isChecked);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Button
    public void setChecked(boolean checked) {
        this.isChecked = checked;
        if (this.isChecked) {
            setState(SRRoundButton.RoundButtonState.ACTIVE);
        } else {
            setState(SRRoundButton.RoundButtonState.NORMAL);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Button
    public boolean isChecked() {
        return this.isChecked;
    }
}
