package mobi.sr.game.ui.base;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.game.ui.SRButton;

/* JADX INFO: loaded from: classes3.dex */
public class ImageButton extends SRButton {
    private Image image;
    private Cell<Image> imageCell;
    private ImageButtonStyle style;

    public ImageButton(ImageButtonStyle style) {
        super(style);
        this.image = new Image();
        this.image.setScaling(Scaling.fit);
        this.imageCell = add(this.image).expand().fill();
    }

    public static ImageButton newInstance(TextureRegion up, TextureRegion down) {
        return newInstance(new TextureRegionDrawable(up), new TextureRegionDrawable(down));
    }

    public static ImageButton newInstance(Drawable up, Drawable down) {
        ImageButtonStyle style = new ImageButtonStyle();
        style.up = up;
        style.down = down;
        ImageButton instance = new ImageButton(style);
        return instance;
    }

    @Override // mobi.sr.game.ui.base.Button, com.badlogic.gdx.scenes.scene2d.ui.Button, com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        updateImage();
        super.draw(batch, parentAlpha);
    }

    private void updateImage() {
        Drawable drawable = null;
        if (isDisabled() && this.style.imageDisabled != null) {
            drawable = this.style.imageDisabled;
        } else if (isPressed() && this.style.imageDown != null) {
            drawable = this.style.imageDown;
        } else if (isChecked() && this.style.imageChecked != null) {
            drawable = (this.style.imageCheckedOver == null || !isOver()) ? this.style.imageChecked : this.style.imageCheckedOver;
        } else if (isOver() && this.style.imageOver != null) {
            drawable = this.style.imageOver;
        } else if (this.style.imageUp != null) {
            drawable = this.style.imageUp;
        }
        this.image.setDrawable(drawable);
        if (isPressed()) {
            this.image.setScale(this.style.pressedScale);
        } else {
            this.image.setScale(1.0f);
        }
    }

    @Override // mobi.sr.game.ui.base.Button, com.badlogic.gdx.scenes.scene2d.ui.Button
    public ImageButtonStyle getStyle() {
        return this.style;
    }

    @Override // mobi.sr.game.ui.base.Button, com.badlogic.gdx.scenes.scene2d.ui.Button
    public void setStyle(com.badlogic.gdx.scenes.scene2d.ui.Button.ButtonStyle style) {
        if (!(style instanceof ImageButtonStyle)) {
            throw new IllegalArgumentException("style must be an ImageButtonStyle.");
        }
        super.setStyle(style);
        this.style = (ImageButtonStyle) style;
        if (this.image != null) {
            updateImage();
        }
    }

    public Image getImage() {
        return this.image;
    }

    public Cell<Image> getImageCell() {
        return this.imageCell;
    }

    public static class ImageButtonStyle extends Button.ButtonStyle {
        public Drawable imageChecked;
        public Drawable imageCheckedOver;
        public Drawable imageDisabled;
        public Drawable imageDown;
        public Drawable imageOver;
        public Drawable imageUp;
        public float pressedScale;

        public ImageButtonStyle() {
            this.pressedScale = 1.0f;
        }

        public ImageButtonStyle(Drawable up, Drawable down, Drawable checked, Drawable imageUp, Drawable imageDown, Drawable imageChecked, float scalePressed) {
            super(up, down, checked);
            this.imageUp = imageUp;
            this.imageDown = imageDown;
            this.imageChecked = imageChecked;
            this.pressedScale = scalePressed;
        }

        public ImageButtonStyle(ImageButtonStyle style) {
            super(style);
            this.imageUp = style.imageUp;
            this.imageDown = style.imageDown;
            this.imageOver = style.imageOver;
            this.imageChecked = style.imageChecked;
            this.imageCheckedOver = style.imageCheckedOver;
            this.imageDisabled = style.imageDisabled;
            this.pressedScale = style.pressedScale;
        }

        public ImageButtonStyle(Button.ButtonStyle style) {
            super(style);
        }
    }
}
