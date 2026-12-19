package mobi.sr.game.ground.physics;

import com.badlogic.gdx.utils.FloatArray;

/* JADX INFO: loaded from: classes3.dex */
public class PointFloatArray extends FloatArray {
    public PointFloatArray() {
    }

    public PointFloatArray(int capacity) {
        super(capacity * 2);
    }

    public void add(float x, float y) {
        int sizeNeeded = this.size + 2;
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
    }

    public int findLeftNumber(float x) {
        float[] items = this.items;
        int count = getPointCount();
        if (count == 0) {
            return -1;
        }
        int leftIndex = 0;
        if (x < items[0]) {
            return -1;
        }
        int rightIndex = count - 1;
        if (!(x >= items[rightIndex * 2])) {
            do {
                int currentIndex = (leftIndex + rightIndex) / 2;
                float x1 = items[currentIndex * 2];
                float x2 = items[(currentIndex * 2) + 2];
                if (x >= x1 && x < x2) {
                    return currentIndex;
                }
                if (rightIndex - leftIndex <= 1) {
                    return -1;
                }
                if (x < x1) {
                    rightIndex = currentIndex;
                } else {
                    leftIndex = currentIndex;
                }
            } while (leftIndex < rightIndex);
            return -1;
        }
        return rightIndex;
    }

    public int findLeftNumberLinear(float x) {
        float[] items = this.items;
        int count = getPointCount();
        if (count != 0 && !(x < items[0])) {
            int rightIndex = count - 1;
            if (!(x >= items[rightIndex * 2])) {
                for (int i = 0; i < count - 1; i++) {
                    float x1 = items[i * 2];
                    float x2 = items[(i * 2) + 2];
                    if (x >= x1 && x < x2) {
                        return i;
                    }
                }
                return -1;
            }
            return rightIndex;
        }
        return -1;
    }

    public float getX(int number) {
        return this.items[number * 2];
    }

    public float getY(int number) {
        return this.items[(number * 2) + 1];
    }

    public float getLastX() {
        return getX(getPointCount() - 1);
    }

    public float getLastY() {
        return getY(getPointCount() - 1);
    }

    public int getPointCount() {
        return this.size / 2;
    }
}
