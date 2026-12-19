package mobi.sr.game.ui.base;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Scaling;

/* JADX INFO: loaded from: classes3.dex */
public class ImageTextButton extends com.badlogic.gdx.scenes.scene2d.ui.Button {
    private com.badlogic.gdx.scenes.scene2d.ui.Image image;
    private AdaptiveLabel label;

    protected ImageTextButton(ImageTextButtonStyle style, String label) {
        super(style);
        this.image = new com.badlogic.gdx.scenes.scene2d.ui.Image();
        this.image.setScaling(Scaling.fit);
        this.image.setDrawable(style.image);
        AdaptiveLabel.AdaptiveLabelStyle labelStyle = new AdaptiveLabel.AdaptiveLabelStyle();
        labelStyle.font = style.font;
        labelStyle.fontColor = style.fontColor;
        labelStyle.fontSize = style.fontSize;
        this.label = new AdaptiveLabel(label, labelStyle);
        this.label.setAlignment(1);
        add(this.image).expand().fill().pad(4.0f).row();
        add(this.label).expandX().fillX().pad(4.0f);
    }

    public static ImageTextButton newInstance(ImageTextButtonStyle style, String label) {
        ImageTextButton instance = new ImageTextButton(style, label);
        return instance;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Button
    public void setStyle(com.badlogic.gdx.scenes.scene2d.ui.Button.ButtonStyle style) {
        if (!(style instanceof ImageTextButtonStyle)) {
            throw new IllegalArgumentException("style must be a ImageTextButtonStyle");
        }
        super.setStyle(style);
        ImageTextButtonStyle s = (ImageTextButtonStyle) style;
        if (this.image != null) {
            this.image.setDrawable(s.image);
        }
        if (this.label != null) {
            AdaptiveLabel.AdaptiveLabelStyle labelStyle = new AdaptiveLabel.AdaptiveLabelStyle();
            labelStyle.font = s.font;
            labelStyle.fontColor = s.fontColor;
            labelStyle.fontSize = s.fontSize;
            labelStyle.fontSizeScale = s.fontSizeScale;
            this.label.setStyle(labelStyle);
        }
    }

    public static class ImageTextButtonStyle extends com.badlogic.gdx.scenes.scene2d.ui.Button.ButtonStyle {
        public BitmapFont font;
        public Color fontColor;
        public float fontSize;
        public Drawable image;
        public float fontSizeScale = 1.0f;
    }
}
