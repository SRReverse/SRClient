package mobi.sr.game.ui.garage;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.SRButton;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.AdaptiveScaleContainer;
import mobi.sr.game.ui.base.Button;

/* JADX INFO: loaded from: classes3.dex */
public class HighlightButton extends SRButton implements Disposable {
    public static final float DEFAULT_FONT_SIZE = 16.0f;
    private AdaptiveScaleContainer containerLabel;
    private Drawable drawableIcon;
    private Drawable drawableIconDisabled;
    private boolean highlighted;
    private Image icon;
    private AdaptiveLabel label;
    private Image light;
    private float prefHeight;
    private float prefWidth;
    private AdaptiveLabel.AdaptiveLabelStyle styleLabel;
    private AdaptiveLabel.AdaptiveLabelStyle styleLabelDisabled;

    public enum HighlightButtonColor {
        YELLOW("image_button_yellow_up", "image_button_yellow_down", "image_button_yellow_disabled"),
        GREEN("image_button_green_up", "image_button_green_down", "image_button_green_disabled");

        public final String imageDisabled;
        public final String imageDown;
        public final String imageUp;

        HighlightButtonColor(String imageUp, String imageDown, String imageDisabled) {
            this.imageUp = imageUp;
            this.imageDown = imageDown;
            this.imageDisabled = imageDisabled;
        }
    }

    protected HighlightButton(HighlightButtonColor color, String icon, String label) {
        this(color, icon, label, 16.0f);
    }

    protected HighlightButton(HighlightButtonColor color, String icon, String label, float fontSize) {
        TextureAtlas atlasGarage = SRGame.getInstance().getAtlas("atlas/Garage.pack");
        DistanceFieldFont fontNeuropol = SRGame.getInstance().getFontNeuropol();
        Button.ButtonStyle style = new Button.ButtonStyle();
        style.up = new TextureRegionDrawable(atlasGarage.findRegion(color.imageUp));
        style.down = new TextureRegionDrawable(atlasGarage.findRegion(color.imageDown));
        style.disabled = new TextureRegionDrawable(atlasGarage.findRegion(color.imageDisabled));
        setStyle(style);
        TextureRegion regionIcon = icon != null ? atlasGarage.findRegion(icon) : null;
        TextureRegion regionIconDisabled = icon != null ? atlasGarage.findRegion(icon + "_disabled") : null;
        this.drawableIcon = regionIcon != null ? new TextureRegionDrawable(regionIcon) : null;
        this.drawableIconDisabled = regionIconDisabled != null ? new TextureRegionDrawable(regionIconDisabled) : null;
        this.icon = new Image();
        this.icon.setScaling(Scaling.fit);
        this.icon.setAlign(1);
        this.icon.setDrawable(this.drawableIcon);
        addActor(this.icon);
        this.light = new Image(atlasGarage.findRegion("image_button_light"));
        this.light.setVisible(false);
        addActor(this.light);
        AdaptiveLabel.AdaptiveLabelStyle styleLabelBase = new AdaptiveLabel.AdaptiveLabelStyle();
        styleLabelBase.font = fontNeuropol;
        styleLabelBase.fontSize = fontSize;
        this.styleLabel = new AdaptiveLabel.AdaptiveLabelStyle(styleLabelBase);
        this.styleLabel.fontColor = new Color(-135562241);
        this.styleLabelDisabled = new AdaptiveLabel.AdaptiveLabelStyle(styleLabelBase);
        this.styleLabelDisabled.fontColor = Color.GRAY;
        this.label = AdaptiveLabel.newInstance(label, this.styleLabel);
        this.label.setAlignment(1);
        this.containerLabel = new AdaptiveScaleContainer(this.label);
        addActor(this.containerLabel);
        this.highlighted = false;
        this.prefWidth = 163.0f;
        this.prefHeight = 187.0f;
        pack();
    }

    public static HighlightButton newInstance(String icon, String label) {
        return newInstance(HighlightButtonColor.YELLOW, icon, label);
    }

    public static HighlightButton newInstance(String icon, String label, float fontSize) {
        return newInstance(HighlightButtonColor.YELLOW, icon, label, fontSize);
    }

    public static HighlightButton newInstance(HighlightButtonColor color, String icon, String label) {
        HighlightButton instance = new HighlightButton(color, icon, label);
        return instance;
    }

    public static HighlightButton newInstance(HighlightButtonColor color, String icon, String label, float fontSize) {
        HighlightButton instance = new HighlightButton(color, icon, label, fontSize);
        return instance;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        if (isVisible() || getActions().size > 0) {
            super.act(delta);
        }
        if (isPressed() && !isDisabled()) {
            this.icon.setScale(0.96f);
        } else {
            this.icon.setScale(1.0f);
        }
    }

    @Override // mobi.sr.game.ui.base.Button, com.badlogic.gdx.scenes.scene2d.ui.Button, com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        if (isVisible()) {
            super.draw(batch, parentAlpha);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        float width = getWidth();
        float height = getHeight();
        this.light.setBounds(0.27705628f * width, 0.8125f * height, 0.47186148f * width, 0.22794117f * height);
        this.icon.setBounds(0.067f * width, 0.144f * height, 0.859f * width, 0.749f * height);
        this.icon.setOrigin(1);
        this.containerLabel.setSize(0.95f * width, 0.15f * height);
        this.containerLabel.setPosition(0.025f * width, 0.015f * height);
    }

    public boolean isHighlighted() {
        return this.highlighted;
    }

    public void setHighlighted(boolean highlighted) {
        this.highlighted = highlighted;
        this.light.setVisible(!isDisabled() && highlighted);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Button, com.badlogic.gdx.scenes.scene2d.utils.Disableable
    public void setDisabled(boolean isDisabled) {
        boolean lastDisabled = isDisabled();
        super.setDisabled(isDisabled);
        if (lastDisabled != isDisabled) {
            this.light.setVisible(!isDisabled && this.highlighted);
            this.label.setStyle(isDisabled ? this.styleLabelDisabled : this.styleLabel);
            if (isDisabled) {
                this.icon.setDrawable(this.drawableIconDisabled != null ? this.drawableIconDisabled : this.drawableIcon);
            } else {
                this.icon.setDrawable(this.drawableIcon);
            }
        }
    }

    public void setPrefWidth(float prefWidth) {
        this.prefWidth = prefWidth;
    }

    public void setPrefHeight(float prefHeight) {
        this.prefHeight = prefHeight;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Button, com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return this.prefWidth;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Button, com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.prefHeight;
    }

    public CharSequence getText() {
        return this.label.getText();
    }

    public void setText(CharSequence text) {
        this.label.setText(text);
    }
}
