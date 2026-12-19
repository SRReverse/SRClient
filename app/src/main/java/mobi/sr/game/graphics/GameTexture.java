package mobi.sr.game.graphics;

import com.badlogic.gdx.graphics.Texture;

/* JADX INFO: loaded from: classes3.dex */
public class GameTexture {
    private boolean isAjpg;
    private Texture texture;
    private float worldHeight;
    private float worldWidth;

    public GameTexture() {
        this(null, 1.0f, 1.0f);
    }

    public GameTexture(Texture texture, float worldWidth, float worldHeight) {
        this.texture = texture;
        if (texture != null) {
            this.texture.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);
        }
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
    }

    public Texture getTexture() {
        return this.texture;
    }

    public void setTexture(Texture texture) {
        this.texture = texture;
        if (texture != null) {
            this.texture.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);
        }
    }

    public float getWorldWidth() {
        return this.worldWidth;
    }

    public void setWorldWidth(float worldWidth) {
        this.worldWidth = worldWidth;
    }

    public float getWorldHeight() {
        return this.worldHeight;
    }

    public void setWorldHeight(float worldHeight) {
        this.worldHeight = worldHeight;
    }

    public boolean isAjpg() {
        return this.isAjpg;
    }

    public void setAjpg(boolean isAjpg) {
        this.isAjpg = isAjpg;
    }
}
