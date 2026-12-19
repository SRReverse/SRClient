package mobi.sr.game.ui.header;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.ColorSchema;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Button;

/* JADX INFO: loaded from: classes3.dex */
public class LevelButton extends HeaderButton {
    private LevelButtonIcon icon;
    private AdaptiveLabel label;
    private int level;

    private LevelButton(Button.ButtonStyle style) {
        super(style);
        this.level = 0;
        showCorner(false);
        this.icon = new LevelButtonIcon();
        add(this.icon);
        this.label = AdaptiveLabel.newInstance("--", SRGame.getInstance().getFontSairaExtraCondencedSemiBold(), ColorSchema.HEADER_WHITE_COLOR, 54.0f);
        this.label.setAlignment(1);
        add(this.label).growX();
    }

    public static LevelButton newInstance(TextureAtlas atlas) {
        Button.ButtonStyle style = new Button.ButtonStyle(new TextureRegionDrawable(atlas.findRegion("level_button_bg")), new TextureRegionDrawable(atlas.findRegion("level_button_bg")), new TextureRegionDrawable(atlas.findRegion("level_button_bg")));
        LevelButton instance = new LevelButton(style);
        return instance;
    }

    public void setLevel(int level) {
        if (this.level != level) {
            this.level = level;
            updateLabel();
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Table
    public void reset() {
        this.level = 0;
        this.label.setText("--");
        this.icon.setValues(0.0f, 1.0f);
    }

    @Override // mobi.sr.game.ui.header.HeaderButton
    protected void updateLabel() {
        if (isVisible()) {
            this.label.setText(String.valueOf(this.level));
        }
    }

    public void setExpValues(float xp, float maxXp) {
        this.icon.setValues(xp, maxXp);
    }

    public void setXpAction(float xp, float maxXp) {
        this.icon.updateXp(xp, maxXp);
    }

    public void setOnFilledListener(LevelButtonIcon.OnFilledListener listener) {
        this.icon.setOnFilledListener(listener);
    }
}
