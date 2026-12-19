package mobi.sr.game.ui.base;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.SRButton;

/* JADX INFO: loaded from: classes3.dex */
public class SRTextButton extends SRButton {
    private AdaptiveScaleContainer containerLabel;
    private AdaptiveLabel label;
    private Cell<AdaptiveScaleContainer> labelCell;
    private AdaptiveLabel.AdaptiveLabelStyle labelStyle;
    private AdaptiveLabel.AdaptiveLabelStyle labelStyleDisabled;
    private TextButtonStyle style;

    public SRTextButton(String text, TextButtonStyle style) {
        super(style);
        this.style = style;
        this.labelStyle = new AdaptiveLabel.AdaptiveLabelStyle();
        this.labelStyle.font = style.font;
        this.labelStyle.fontColor = style.fontColor;
        this.labelStyle.fontSize = style.fontSize;
        this.labelStyleDisabled = new AdaptiveLabel.AdaptiveLabelStyle();
        this.labelStyleDisabled.font = style.font;
        this.labelStyleDisabled.fontColor = style.fontColorDisabled != null ? style.fontColorDisabled : style.fontColor;
        this.labelStyleDisabled.fontSize = style.fontSize;
        this.label = new AdaptiveLabel(text, this.labelStyle);
        this.label.setAlignment(1);
        this.containerLabel = new AdaptiveScaleContainer(this.label);
        this.labelCell = add(this.containerLabel);
        this.labelCell.center();
        center();
    }

    public static SRTextButton newInstance(String text, TextButtonStyle style) {
        SRTextButton instance = new SRTextButton(text, style);
        return instance;
    }

    @Override // mobi.sr.game.ui.base.Button, com.badlogic.gdx.scenes.scene2d.ui.Button, com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        float fontScalePressed = this.style.fontScalePressed;
        if (isPressed() && !isDisabled() && fontScalePressed != 1.0f) {
            float oldScaleX = this.containerLabel.getScaleX();
            float oldScaleY = this.containerLabel.getScaleY();
            boolean isTransform = isTransform();
            setTransform(true);
            this.containerLabel.setScale(oldScaleX * fontScalePressed, oldScaleY * fontScalePressed);
            super.draw(batch, parentAlpha);
            this.containerLabel.setScale(oldScaleX, oldScaleY);
            setTransform(isTransform);
            return;
        }
        super.draw(batch, parentAlpha);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        this.containerLabel.setOrigin(1);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
    }

    @Override // mobi.sr.game.ui.base.Button, com.badlogic.gdx.scenes.scene2d.ui.Button
    public void setStyle(com.badlogic.gdx.scenes.scene2d.ui.Button.ButtonStyle style) {
        if (style == null) {
            throw new IllegalArgumentException("style cannot be null");
        }
        if (!(style instanceof TextButtonStyle)) {
            throw new IllegalArgumentException("style must be a TextButtonStyle");
        }
        super.setStyle(style);
        if (this.label != null) {
            TextButtonStyle s = (TextButtonStyle) style;
            this.style = s;
            this.labelStyle = new AdaptiveLabel.AdaptiveLabelStyle();
            this.labelStyle.font = s.font;
            this.labelStyle.fontColor = s.fontColor;
            this.labelStyle.fontSize = s.fontSize;
            this.labelStyleDisabled = new AdaptiveLabel.AdaptiveLabelStyle();
            this.labelStyleDisabled.font = s.font;
            this.labelStyleDisabled.fontColor = s.fontColorDisabled != null ? s.fontColorDisabled : s.fontColor;
            this.labelStyleDisabled.fontSize = s.fontSize;
            if (isDisabled()) {
                this.label.setStyle(this.labelStyleDisabled);
            } else {
                this.label.setStyle(this.labelStyle);
            }
        }
    }

    public AdaptiveLabel getLabel() {
        return this.label;
    }

    public AdaptiveScaleContainer getContainerLabel() {
        return this.containerLabel;
    }

    public Cell<AdaptiveScaleContainer> getLabelCell() {
        return this.labelCell;
    }

    public void setFormatText(String format, Object... args) {
        this.label.setFormatText(format, args);
    }

    public void setText(CharSequence newText) {
        this.label.setText(newText);
    }

    public enum ButtonColor {
        RED("red", Color.WHITE, Color.BLACK),
        GREEN("green", Color.WHITE, Color.BLACK),
        YELLOW("yellow", Color.BLACK, Color.BLACK);

        public final Color fontColor;
        public final Color fontColorDisabled;
        public final String name;

        ButtonColor(String name, Color fontColor, Color fontColorDisabled) {
            this.name = name;
            this.fontColor = fontColor;
            this.fontColorDisabled = fontColorDisabled;
        }
    }

    public static SRTextButton newInstance(TextButtonStyle style, String text) {
        SRTextButton instance = new SRTextButton(text, style);
        return instance;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Button, com.badlogic.gdx.scenes.scene2d.utils.Disableable
    public void setDisabled(boolean isDisabled) {
        super.setDisabled(isDisabled);
        if (isDisabled) {
            this.label.setStyle(this.labelStyleDisabled);
        } else {
            this.label.setStyle(this.labelStyle);
        }
    }

    public static SRTextButton newButton(ButtonColor color, String text, float fontSize) {
        TextureAtlas atlas = SRGame.getInstance().getAtlasBase();
        DistanceFieldFont font = SRGame.getInstance().getFontNeuropol();
        TextButtonStyle style = new TextButtonStyle();
        style.up = new TextureRegionDrawable(atlas.findRegion("text_button_normal_".concat(color.name).concat("_up")));
        style.down = new TextureRegionDrawable(atlas.findRegion("text_button_normal_".concat(color.name).concat("_down")));
        style.disabled = new TextureRegionDrawable(atlas.findRegion("text_button_normal_disabled"));
        style.font = font;
        style.fontColor = color.fontColor;
        style.fontColorDisabled = color.fontColorDisabled;
        style.fontSize = fontSize;
        SRTextButton instance = new SRTextButton(text, style);
        instance.getLabelCell().width(245.0f).height(75.0f).padBottom(16.0f);
        instance.pack();
        return instance;
    }

    public static SRTextButton newButton(ButtonColor color, String text, float fontSize, DistanceFieldFont font) {
        TextureAtlas atlas = SRGame.getInstance().getAtlasBase();
        TextButtonStyle style = new TextButtonStyle();
        style.up = new TextureRegionDrawable(atlas.findRegion("text_button_normal_".concat(color.name).concat("_up")));
        style.down = new TextureRegionDrawable(atlas.findRegion("text_button_normal_".concat(color.name).concat("_down")));
        style.disabled = new TextureRegionDrawable(atlas.findRegion("text_button_normal_disabled"));
        style.font = font;
        style.fontColor = color.fontColor;
        style.fontColorDisabled = color.fontColorDisabled;
        style.fontSize = fontSize;
        SRTextButton instance = new SRTextButton(text, style);
        instance.getLabelCell().width(245.0f).height(75.0f).padBottom(16.0f);
        instance.pack();
        return instance;
    }

    public static SRTextButton newFlatButton(String text, float fontSize) {
        TextureAtlas atlas = SRGame.getInstance().getAtlasBase();
        DistanceFieldFont font = SRGame.getInstance().getFontNeuropol();
        TextButtonStyle style = new TextButtonStyle();
        style.up = new TextureRegionDrawable(atlas.findRegion("flat_button"));
        style.down = new TextureRegionDrawable(atlas.findRegion("flat_button_down"));
        style.disabled = new TextureRegionDrawable(atlas.findRegion("flat_button_disabled"));
        style.font = font;
        style.fontColor = Color.valueOf("dbf1fe");
        style.fontColorDisabled = Color.valueOf("525d63");
        style.fontSize = fontSize;
        SRTextButton instance = new SRTextButton(text, style);
        instance.getLabelCell().width(245.0f).height(100.0f).padBottom(12.0f);
        instance.pack();
        return instance;
    }

    public static SRTextButton newButton(ButtonColor color, String text) {
        return newButton(color, text, 28.0f);
    }

    public static SRTextButton newFlatButton(String text) {
        return newFlatButton(text, 28.0f);
    }

    public static SRTextButton newSmallButton(ButtonColor color, String text) {
        return newSmallButton(color, text, 28.0f);
    }

    public static SRTextButton newCountButton(ButtonColor color, String text) {
        TextureAtlas atlas = SRGame.getInstance().getAtlasBase();
        DistanceFieldFont font = SRGame.getInstance().getFontNeuropol();
        TextButtonStyle style = new TextButtonStyle();
        style.up = new TextureRegionDrawable(atlas.findRegion("button_small_".concat(color.name).concat("_up")));
        style.down = new TextureRegionDrawable(atlas.findRegion("button_small_".concat(color.name).concat("_down")));
        style.disabled = new TextureRegionDrawable(atlas.findRegion("button_small_disabled"));
        style.font = font;
        style.fontColor = color.fontColor;
        style.fontColorDisabled = color.fontColorDisabled;
        style.fontSize = 36.0f;
        SRTextButton instance = new SRTextButton(text, style);
        instance.getLabelCell().padBottom(16.0f);
        return instance;
    }

    public static SRTextButton newSmallButton(ButtonColor color, String text, float fontSize) {
        TextureAtlas atlas = SRGame.getInstance().getAtlasBase();
        DistanceFieldFont font = SRGame.getInstance().getFontNeuropol();
        TextButtonStyle style = new TextButtonStyle();
        style.up = new TextureRegionDrawable(atlas.findRegion("text_button_small_".concat(color.name).concat("_up")));
        style.down = new TextureRegionDrawable(atlas.findRegion("text_button_small_".concat(color.name).concat("_down")));
        style.disabled = new TextureRegionDrawable(atlas.findRegion("text_button_small_disabled"));
        style.font = font;
        style.fontColor = color.fontColor;
        style.fontColorDisabled = color.fontColorDisabled;
        style.fontSize = fontSize;
        SRTextButton instance = new SRTextButton(text, style);
        instance.getLabelCell().padBottom(16.0f);
        return instance;
    }

    public static SRTextButton newAddButton() {
        return newAddButton("");
    }

    public static SRTextButton newAddButton(String text) {
        TextureAtlas atlasGarage = SRGame.getInstance().getAtlas("atlas/Garage.pack");
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        TextButtonStyle style = new TextButtonStyle();
        style.up = new TextureRegionDrawable(atlasGarage.findRegion("add_button_bg"));
        style.pressedScale = 0.95f;
        style.font = fontTahoma;
        style.fontColor = new Color(1271328767);
        style.fontSize = 28.0f;
        style.fontScalePressed = 1.0f;
        SRTextButton button = new SRTextButton(text, style);
        button.pack();
        button.setOrigin(1);
        button.pad(118.0f, 2.0f, 2.0f, 2.0f);
        button.getLabelCell().grow();
        button.invalidate();
        return button;
    }

    public static class TextButtonStyle extends Button.ButtonStyle {
        public BitmapFont font;
        public Color fontColor;
        public Color fontColorDisabled;
        private float fontScalePressed;
        public float fontSize;

        public TextButtonStyle() {
            this.font = null;
            this.fontColor = null;
            this.fontColorDisabled = null;
            this.fontSize = 0.0f;
            this.fontScalePressed = 0.95f;
        }

        public TextButtonStyle(TextButtonStyle style) {
            super(style);
            this.font = style.font;
            this.fontColor = style.fontColor;
            this.fontColorDisabled = style.fontColorDisabled;
            this.fontSize = style.fontSize;
            this.fontScalePressed = style.fontScalePressed;
        }
    }
}
