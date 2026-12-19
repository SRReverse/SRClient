package mobi.sr.game.ui.base;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.game.ui.SRButton;

/* JADX INFO: loaded from: classes3.dex */
public class ScaleButton extends SRButton {
    private ImageContainer container;
    private Image image;
    private ScaleButtonStyle style;

    public ScaleButton(Drawable image, Drawable imageDisabled, float scalePressed, float alphaDisabled) {
        this(new ScaleButtonStyle(image, imageDisabled, scalePressed, alphaDisabled));
    }

    public ScaleButton(ScaleButtonStyle style) {
        super(style);
        this.image = new Image();
        this.image.setScaling(Scaling.fit);
        this.image.setDrawable(style.image);
        this.container = new ImageContainer(this.image);
        add(this.container).grow();
    }

    public static ScaleButton newInstance(ScaleButtonStyle style) {
        ScaleButton instance = new ScaleButton(style);
        return instance;
    }

    @Override // mobi.sr.game.ui.base.Button, com.badlogic.gdx.scenes.scene2d.ui.Button, com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        if (isDisabled()) {
            this.image.setAlpha(this.style.alphaDisabled);
            if (this.style.imageDisabled != null) {
                this.image.setDrawable(this.style.imageDisabled);
            } else {
                this.image.setDrawable(this.style.image);
            }
            this.container.setImageScale(1.0f);
        } else {
            this.image.setDrawable(this.style.image);
            this.image.setAlpha(1.0f);
            if (isPressed()) {
                this.container.setImageScale(this.style.scalePressed);
            } else {
                this.container.setImageScale(1.0f);
            }
        }
        super.draw(batch, parentAlpha);
    }

    @Override // mobi.sr.game.ui.base.Button, com.badlogic.gdx.scenes.scene2d.ui.Button
    public void setStyle(com.badlogic.gdx.scenes.scene2d.ui.Button.ButtonStyle style) {
        if (!(style instanceof ScaleButtonStyle)) {
            throw new IllegalArgumentException("style must be a ImageTextButtonStyle");
        }
        super.setStyle(style);
        this.style = (ScaleButtonStyle) style;
        if (this.image != null) {
            this.image.setDrawable(this.style.image);
        }
    }

    public static class ScaleButtonStyle extends Button.ButtonStyle {
        public float alphaDisabled;
        public Drawable image;
        public Drawable imageDisabled;
        public float scalePressed;

        public ScaleButtonStyle(Drawable image, Drawable imageDisabled, float scalePressed, float alphaDisabled) {
            this.scalePressed = 0.95f;
            this.alphaDisabled = 1.0f;
            this.image = image;
            this.imageDisabled = imageDisabled;
            this.scalePressed = scalePressed;
            this.alphaDisabled = alphaDisabled;
        }
    }

    private static class ImageContainer extends Container {
        private final Image image;
        private float imageScale;

        public ImageContainer(Image image) {
            this.image = image;
            addActor(this.image);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public void layout() {
            super.layout();
            this.image.setSize(this.image.getPrefWidth() * this.imageScale, this.image.getPrefHeight() * this.imageScale);
            this.image.setPosition(getWidth() * 0.5f, getHeight() * 0.5f, 1);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.image.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.image.getPrefHeight();
        }

        public void setImageScale(float imageScale) {
            if (this.imageScale != imageScale) {
                this.imageScale = imageScale;
                invalidate();
            }
        }
    }
}
