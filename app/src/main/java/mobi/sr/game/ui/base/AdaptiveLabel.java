package mobi.sr.game.ui.base;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.StageBatch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import io.netty.util.internal.StringUtil;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import mobi.sr.game.SRGame;
import mobi.sr.game.statistics.Statistics;

/* JADX INFO: loaded from: classes3.dex */
public class AdaptiveLabel extends Label {
    private static NumberFormat format;
    private boolean adaptive;
    private float fontScale;
    private float fontSize;
    private float fontSizeScale;
    private boolean isMinPrefBg;
    private boolean isWrap;
    private AdaptiveLabelStyle style;

    public AdaptiveLabel(CharSequence text, AdaptiveLabelStyle style) {
        super(text, style);
        this.isMinPrefBg = false;
        setFontSize(style.fontSize);
        pack();
    }

    public static AdaptiveLabel newInstance(AdaptiveLabelStyle style) {
        return new AdaptiveLabel("", style);
    }

    public static AdaptiveLabel newInstance(CharSequence text, AdaptiveLabelStyle style) {
        return new AdaptiveLabel(text, style);
    }

    public static AdaptiveLabel newInstance(BitmapFont font, Color color, float size) {
        return newInstance("", font, color, size);
    }

    public static AdaptiveLabel newInstance(CharSequence text, BitmapFont font, Color color, float size) {
        return newInstance(null, text, font, color, size);
    }

    public static AdaptiveLabel newInstance(Drawable background, CharSequence text, BitmapFont font, Color color, float size) {
        AdaptiveLabelStyle style = new AdaptiveLabelStyle();
        style.background = background;
        style.font = font;
        style.fontColor = color;
        style.fontSize = size;
        return new AdaptiveLabel(text, style);
    }

    public static AdaptiveLabel newDebugInstance(String text) {
        return newInstance(text, SRGame.getInstance().getFontTahoma(), Color.WHITE, 24.0f);
    }

    public static NumberFormat getFormat() {
        if (format == null) {
            format = DecimalFormat.getInstance();
            format.setGroupingUsed(true);
            if (format instanceof DecimalFormat) {
                DecimalFormatSymbols symblos = new DecimalFormatSymbols();
                symblos.setGroupingSeparator(StringUtil.SPACE);
                ((DecimalFormat) format).setDecimalFormatSymbols(symblos);
            }
        }
        return format;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Label, com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        if (Gdx.graphics != null && getStage() != null && isVisible()) {
            try {
                if ((batch instanceof StageBatch) && (getStyle().font instanceof DistanceFieldFont)) {
                    StageBatch stageBatch = (StageBatch) batch;
                    DistanceFieldFont font = (DistanceFieldFont) getStyle().font;
                    float oldDistanceFieldSmoothing = font.getDistanceFieldSmoothing();
                    stageBatch.setDistanceFieldShader();
                    float ss = Gdx.graphics.getWidth() / getStage().getWidth();
                    font.setDistanceFieldSmoothing(getFontScaleX() * oldDistanceFieldSmoothing * ss);
                    super.draw(batch, parentAlpha);
                    stageBatch.setDefaultShader();
                    font.setDistanceFieldSmoothing(oldDistanceFieldSmoothing);
                } else {
                    super.draw(batch, parentAlpha);
                }
            } catch (Exception e) {
                Statistics.onError(e);
            }
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Label
    public AdaptiveLabelStyle getStyle() {
        return this.style;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Label
    public void setStyle(Label.LabelStyle style) {
        if (style == null) {
            throw new IllegalArgumentException("style cannot be null");
        }
        if (!(style instanceof AdaptiveLabelStyle)) {
            throw new IllegalArgumentException("style must be a AdaptiveLabelStyle");
        }
        super.setStyle(style);
        AdaptiveLabelStyle labelStyle = (AdaptiveLabelStyle) style;
        this.style = labelStyle;
        this.fontSize = labelStyle.fontSize;
        this.fontSizeScale = labelStyle.fontSizeScale;
        computeFontScale();
        setFontScale(this.fontScale);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    protected void setStage(Stage stage) {
        super.setStage(stage);
    }

    public void setFontSize(float fontSize) {
        this.fontSize = fontSize;
        computeFontScale();
        setFontScale(this.fontScale);
    }

    public float getFontSizeScale() {
        return this.fontSizeScale;
    }

    public void setFontSizeScale(float fontSizeScale) {
        if (this.fontSizeScale != fontSizeScale) {
            this.fontSizeScale = fontSizeScale;
            computeFontScale();
            setFontScale(this.fontScale);
        }
    }

    private void computeFontScale() {
        BitmapFont.BitmapFontData data = getStyle().font.getData();
        float lineHeight = (data.lineHeight - data.padBottom) - data.padTop;
        this.fontScale = (this.fontSize * this.fontSizeScale) / lineHeight;
    }

    public boolean isAdaptive() {
        return this.adaptive;
    }

    public void setAdaptive(boolean adaptive) {
        this.adaptive = adaptive;
    }

    public void setEmptyText() {
        setText("");
    }

    public void setValue(int value) {
        setText(String.valueOf(value));
    }

    public void setValue(long value) {
        setText(String.valueOf(value));
    }

    public void setValueFormat(int value) {
        setText(getFormat().format(value));
    }

    public void setValue(char value) {
        setText(String.valueOf(value));
    }

    public void setFormatText(String format2, Object... args) {
        setText(String.format(format2, args));
    }

    public boolean isMinPrefBg() {
        return this.isMinPrefBg;
    }

    public void setMinPrefBg(boolean isMinPrefBg) {
        this.isMinPrefBg = isMinPrefBg;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Label, com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        try {
            float prefWidth = super.getPrefWidth();
            if (this.isMinPrefBg && this.style.background != null) {
                return Math.max(prefWidth, this.style.background.getMinWidth());
            }
            return prefWidth;
        } catch (Exception e) {
            Exception ex = new Exception(getText().toString(), e);
            Statistics.onError(ex);
            return 0.0f;
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Label, com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        float prefHeight = super.getPrefHeight();
        if (this.isMinPrefBg && this.style.background != null) {
            return Math.max(prefHeight, this.style.background.getMinHeight());
        }
        return prefHeight;
    }

    public boolean isWrap() {
        return this.isWrap;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Label
    public void setWrap(boolean isWrap) {
        super.setWrap(isWrap);
        this.isWrap = isWrap;
    }

    public static class AdaptiveLabelStyle extends Label.LabelStyle {
        public float fontSize;
        public float fontSizeScale;

        public AdaptiveLabelStyle() {
            this.fontSizeScale = 1.0f;
        }

        public AdaptiveLabelStyle(BitmapFont font, Color fontColor, float size) {
            super(font, fontColor);
            this.fontSizeScale = 1.0f;
            this.fontSize = size;
        }

        public AdaptiveLabelStyle(AdaptiveLabelStyle style) {
            super(style);
            this.fontSizeScale = 1.0f;
            this.fontSize = style.fontSize;
        }
    }
}
