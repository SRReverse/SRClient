package mobi.square.res;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectSet;

/* JADX INFO: loaded from: classes2.dex */
public final class TextureAtlasWrapper extends TextureAtlas {
    private final TextureAtlas atlas;
    private final String name;
    private static final String TAG = TextureAtlasWrapper.class.getSimpleName();

    private TextureAtlasWrapper(String name, TextureAtlas atlas) {
        this.name = name;
        this.atlas = atlas;
    }

    public static TextureAtlasWrapper newInstance(String name, TextureAtlas atlas) {
        return new TextureAtlasWrapper(name, atlas);
    }

    public int hashCode() {
        return this.atlas.hashCode();
    }

    public boolean equals(Object obj) {
        return this.atlas.equals(obj);
    }

    public String toString() {
        return this.atlas.toString();
    }

    @Override // com.badlogic.gdx.graphics.g2d.TextureAtlas
    public TextureAtlas.AtlasRegion addRegion(String name, Texture texture, int x, int y, int width, int height) {
        return this.atlas.addRegion(name, texture, x, y, width, height);
    }

    @Override // com.badlogic.gdx.graphics.g2d.TextureAtlas
    public TextureAtlas.AtlasRegion addRegion(String name, TextureRegion textureRegion) {
        return this.atlas.addRegion(name, textureRegion);
    }

    @Override // com.badlogic.gdx.graphics.g2d.TextureAtlas
    public Array<TextureAtlas.AtlasRegion> getRegions() {
        return this.atlas.getRegions();
    }

    @Override // com.badlogic.gdx.graphics.g2d.TextureAtlas
    public TextureAtlas.AtlasRegion findRegion(String name) {
        TextureAtlas.AtlasRegion region = this.atlas.findRegion(name);
        if (region == null) {
            Gdx.app.debug(TAG, String.format("Region '%s' not found in '%s' atlas!", name, this.name));
        }
        return region;
    }

    @Override // com.badlogic.gdx.graphics.g2d.TextureAtlas
    public TextureAtlas.AtlasRegion findRegion(String name, int index) {
        TextureAtlas.AtlasRegion region = this.atlas.findRegion(name, index);
        if (region == null) {
            Gdx.app.debug(TAG, String.format("Region '%s'[%d] not found in '%s' atlas!", name, Integer.valueOf(index), this.name));
        }
        return region;
    }

    @Override // com.badlogic.gdx.graphics.g2d.TextureAtlas
    public Array<TextureAtlas.AtlasRegion> findRegions(String name) {
        Array<TextureAtlas.AtlasRegion> regions = this.atlas.findRegions(name);
        if (regions.size == 0) {
            Gdx.app.debug(TAG, String.format("Regions '%s' not found in '%s' atlas!", name, this.name));
        }
        return regions;
    }

    @Override // com.badlogic.gdx.graphics.g2d.TextureAtlas
    public Array<Sprite> createSprites() {
        return this.atlas.createSprites();
    }

    @Override // com.badlogic.gdx.graphics.g2d.TextureAtlas
    public Sprite createSprite(String name) {
        return this.atlas.createSprite(name);
    }

    @Override // com.badlogic.gdx.graphics.g2d.TextureAtlas
    public Sprite createSprite(String name, int index) {
        return this.atlas.createSprite(name, index);
    }

    @Override // com.badlogic.gdx.graphics.g2d.TextureAtlas
    public Array<Sprite> createSprites(String name) {
        return this.atlas.createSprites(name);
    }

    @Override // com.badlogic.gdx.graphics.g2d.TextureAtlas
    public NinePatch createPatch(String name) {
        return this.atlas.createPatch(name);
    }

    @Override // com.badlogic.gdx.graphics.g2d.TextureAtlas
    public ObjectSet<Texture> getTextures() {
        return this.atlas.getTextures();
    }

    @Override // com.badlogic.gdx.graphics.g2d.TextureAtlas, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        this.atlas.dispose();
    }
}
