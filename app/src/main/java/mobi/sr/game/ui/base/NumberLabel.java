package mobi.sr.game.ui.base;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Widget;
import com.badlogic.gdx.utils.Array;

/* JADX INFO: loaded from: classes3.dex */
public class NumberLabel extends Widget {
    private int align;
    private float digitOffset;
    private float digitSize;
    private boolean dirty;
    private Array<TextureRegion> numbers;
    private float prefHeight;
    private float prefWidth;
    private float sourceDigitHeight;
    private float sourceDigitWidth;
    private CharSequence string;
    private NumberLabelStyle style;
    private float targetDigitHeight;
    private float targetDigitWidth;
    private int value;

    protected NumberLabel(TextureAtlas atlas, String name) {
        NumberLabelStyle style = new NumberLabelStyle();
        style.setRegions(atlas, name);
        setStyle(style);
        this.numbers = new Array<>();
        this.targetDigitWidth = this.sourceDigitWidth;
        this.targetDigitHeight = this.sourceDigitHeight;
        this.digitSize = this.targetDigitHeight;
        this.digitOffset = 0.0f;
        this.align = 8;
    }

    public static NumberLabel newInstance(TextureAtlas atlas, String name) {
        NumberLabel instance = new NumberLabel(atlas, name);
        return instance;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        float drawX;
        float drawY;
        super.draw(batch, parentAlpha);
        if (this.dirty) {
            update();
        }
        float actorX = getX();
        float actorY = getY();
        float actorWidth = getWidth();
        float actorHeight = getHeight();
        if ((this.align & 8) != 0) {
            drawX = 0.0f;
        } else if ((this.align & 16) != 0) {
            drawX = actorWidth - this.prefWidth;
        } else {
            drawX = (actorWidth - this.prefWidth) * 0.5f;
        }
        if ((this.align & 4) != 0) {
            drawY = 0.0f;
        } else if ((this.align & 2) != 0) {
            drawY = actorHeight - this.prefHeight;
        } else {
            drawY = (actorHeight - this.prefHeight) * 0.5f;
        }
        float drawX2 = drawX + actorX;
        float drawY2 = drawY + actorY;
        int size = this.numbers.size;
        for (int i = 0; i < size; i++) {
            float x = (i * this.targetDigitWidth) + drawX2 + (this.digitOffset * i);
            batch.draw(this.numbers.get(i), x, drawY2, this.targetDigitWidth, this.targetDigitHeight);
        }
    }

    private void update() {
        if (this.dirty) {
            this.dirty = false;
            this.targetDigitWidth = (this.digitSize / this.sourceDigitHeight) * this.sourceDigitWidth;
            this.targetDigitHeight = this.digitSize;
            this.numbers.size = 0;
            if (this.string != null) {
                int len = this.string.length();
                for (int i = 0; i < len; i++) {
                    char ch = this.string.charAt(i);
                    if (ch >= '0' && ch <= '9') {
                        this.numbers.add(this.style.numbers[ch - '0']);
                    }
                }
            }
            this.prefWidth = this.targetDigitWidth * this.numbers.size;
            if (this.numbers.size > 1) {
                this.prefWidth += (this.numbers.size - 1) * this.digitOffset;
            }
            this.prefHeight = this.targetDigitHeight;
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        this.dirty = true;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        if (this.dirty) {
            update();
        }
        return this.prefWidth;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        if (this.dirty) {
            update();
        }
        return this.prefHeight;
    }

    public float getDigitWidth() {
        if (this.dirty) {
            update();
        }
        return this.targetDigitWidth;
    }

    public float getDigitHeight() {
        if (this.dirty) {
            update();
        }
        return this.targetDigitHeight;
    }

    public float getDigitOffset() {
        return this.digitOffset;
    }

    public void setDigitOffset(float digitOffset) {
        this.digitOffset = digitOffset;
        this.dirty = true;
    }

    public float getDigitSize() {
        return this.digitSize;
    }

    public void setDigitSize(float digitSize) {
        this.digitSize = digitSize;
        this.dirty = true;
    }

    public void setValue(CharSequence str) {
        this.string = str;
        this.dirty = true;
    }

    public void setValue(int value) {
        this.string = String.valueOf(value);
        this.dirty = true;
    }

    public void setValue(char digit) {
        String str = String.valueOf(digit);
        this.string = str;
        this.dirty = true;
    }

    public void setStyle(NumberLabelStyle style) {
        this.style = style;
        this.sourceDigitWidth = this.style.numbers[0].getRegionWidth();
        this.sourceDigitHeight = this.style.numbers[0].getRegionHeight();
        this.dirty = true;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public String toString() {
        return super.toString() + ": " + String.valueOf(this.string);
    }

    public static class NumberLabelStyle {
        public TextureRegion[] numbers;

        public NumberLabelStyle() {
            this.numbers = null;
        }

        public NumberLabelStyle(TextureAtlas atlas, String name) {
            setRegions(atlas, name);
        }

        public void setRegions(TextureAtlas atlas, String name) {
            this.numbers = new TextureRegion[10];
            for (int i = 0; i < this.numbers.length; i++) {
                this.numbers[i] = atlas.findRegion(name, i);
            }
        }
    }
}
