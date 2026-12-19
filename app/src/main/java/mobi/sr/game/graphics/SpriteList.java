package mobi.sr.game.graphics;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.utils.Array;

/* JADX INFO: loaded from: classes3.dex */
public class SpriteList {
    private final Array<Sprite> list = new Array<>();

    public void add(Sprite sprite) {
        this.list.add(sprite);
    }

    public void add(Sprite[] sprites) {
        this.list.addAll(sprites);
    }

    public void setPosition(float x, float y) {
        for (Sprite sprite : this.list) {
            sprite.setPosition(x, y);
        }
    }

    public void setOrigin(float originX, float originY) {
        for (Sprite sprite : this.list) {
            sprite.setOrigin(originX, originY);
        }
    }

    public void setSize(float width, float height) {
        for (Sprite sprite : this.list) {
            sprite.setSize(width, height);
        }
    }
}
