package mobi.sr.game.ground;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.FloatArray;

/* JADX INFO: loaded from: classes3.dex */
public class VertexFloatArray extends FloatArray {
    private static final float DEFAULT_COLOR = Color.WHITE.toFloatBits();

    public void add(float x, float y, float color, float u, float v) {
        int sizeNeeded = this.size + 5;
        if (sizeNeeded > this.items.length) {
            this.items = resize(Math.max(8, (int) (sizeNeeded * 1.75f)));
        }
        float[] items = this.items;
        int i = this.size;
        this.size = i + 1;
        items[i] = x;
        int i2 = this.size;
        this.size = i2 + 1;
        items[i2] = y;
        int i3 = this.size;
        this.size = i3 + 1;
        items[i3] = color;
        int i4 = this.size;
        this.size = i4 + 1;
        items[i4] = u;
        int i5 = this.size;
        this.size = i5 + 1;
        items[i5] = v;
    }

    public void add(float x, float y, float u, float v) {
        int sizeNeeded = this.size + 5;
        if (sizeNeeded > this.items.length) {
            this.items = resize(Math.max(8, (int) (sizeNeeded * 1.75f)));
        }
        float[] items = this.items;
        int i = this.size;
        this.size = i + 1;
        items[i] = x;
        int i2 = this.size;
        this.size = i2 + 1;
        items[i2] = y;
        int i3 = this.size;
        this.size = i3 + 1;
        items[i3] = DEFAULT_COLOR;
        int i4 = this.size;
        this.size = i4 + 1;
        items[i4] = u;
        int i5 = this.size;
        this.size = i5 + 1;
        items[i5] = v;
    }

    public float getX(int number) {
        return get(number * 5);
    }

    public float getY(int number) {
        return get((number * 5) + 1);
    }

    public float getColor(int number) {
        return get((number * 5) + 2);
    }

    public float getU(int number) {
        return get((number * 5) + 3);
    }

    public float getV(int number) {
        return get((number * 5) + 1);
    }

    public float getLastX() {
        return getX(getPointCount() - 1);
    }

    public float getLastY() {
        return getY(getPointCount() - 1);
    }

    public int getPointCount() {
        return this.size / 5;
    }
}
