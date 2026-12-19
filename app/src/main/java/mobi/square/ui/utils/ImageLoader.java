package mobi.square.ui.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.StreamUtils;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
@Deprecated
public class ImageLoader implements Disposable {
    static final /* synthetic */ boolean $assertionsDisabled;
    private HashMap<String, Texture> loadedTextures;
    private TextureAtlas atlas = null;

    static {
        $assertionsDisabled = !ImageLoader.class.desiredAssertionStatus();
    }

    private ImageLoader() {
        this.loadedTextures = null;
        this.loadedTextures = new HashMap<>();
    }

    public static ImageLoader createFromInternal(String internalFileName) {
        ImageLoader newInstance = new ImageLoader();
        TextureAtlas newAtlas = new TextureAtlas(Gdx.files.internal(internalFileName));
        newInstance.setAtlas(newAtlas);
        return newInstance;
    }

    public static ImageLoader createFromExternal(String internalFileName) {
        ImageLoader newInstance = new ImageLoader();
        TextureAtlas newAtlas = new TextureAtlas(Gdx.files.external(internalFileName));
        newInstance.setAtlas(newAtlas);
        return newInstance;
    }

    public static ImageLoader createFromAbsolute(String path) {
        ImageLoader newInstance = new ImageLoader();
        TextureAtlas newAtlas = new TextureAtlas(Gdx.files.absolute(path));
        newInstance.setAtlas(newAtlas);
        return newInstance;
    }

    public Image getInternalImage(String imagePatch) {
        Texture texture = getInternalTexture(imagePatch);
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        return new Image(texture);
    }

    public Image getExternalImage(String imagePatch) {
        Texture texture = getExternalTexture(imagePatch);
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        return new Image(texture);
    }

    public Image getAbsoluteImage(String imagePatch) {
        Texture texture = getAbsoluteTexture(imagePatch);
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        return new Image(texture);
    }

    public NinePatch getInternal9Patch(String imagePath) {
        Texture texture = getInternalTexture(imagePath);
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        return new NinePatch(texture, 1, 1, 1, 1);
    }

    public NinePatch getExternal9Patch(String imagePath) {
        Texture texture = getExternalTexture(imagePath);
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        return new NinePatch(texture);
    }

    public NinePatch getAbsolute9Patch(String imagePath) {
        Texture texture = getAbsoluteTexture(imagePath);
        return new NinePatch(texture);
    }

    public Image getAtlasImage(String imageName) {
        Sprite sprite = getAtlasSprite(imageName);
        if (sprite != null) {
            return new Image(getAtlas().createSprite(imageName));
        }
        return null;
    }

    public Drawable getAtlasImageDrawable(String imageName) {
        Sprite sprite = getAtlasSprite(imageName);
        if (sprite != null) {
            return new Image(getAtlas().createSprite(imageName)).getDrawable();
        }
        return null;
    }

    public Sprite getAtlasSprite(String spriteName) {
        return getAtlas().createSprite(spriteName);
    }

    public NinePatch getAtlas9Patch(String patchName) {
        return getAtlas().createPatch(patchName);
    }

    public NinePatchDrawable getAtlas9PatchDrawable(String patchName) {
        NinePatch patch = getAtlas9Patch(patchName);
        if (patch != null) {
            return new NinePatchDrawable(patch);
        }
        return null;
    }

    public Texture getInternalTexture(String texturePath) {
        if (getLoadedTextures().containsKey(texturePath)) {
            return getLoadedTextures().get(texturePath);
        }
        Texture texture = new Texture(texturePath);
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        getLoadedTextures().put(texturePath, texture);
        return texture;
    }

    public Texture getExternalTexture(String texturePath) {
        if (getLoadedTextures().containsKey(texturePath)) {
            return getLoadedTextures().get(texturePath);
        }
        Texture texture = new Texture(Gdx.files.external(texturePath));
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        getLoadedTextures().put(texturePath, texture);
        return texture;
    }

    public Texture getAbsoluteTexture(String texturePath) {
        if (getLoadedTextures().containsKey(texturePath)) {
            return getLoadedTextures().get(texturePath);
        }
        Texture texture = new Texture(Gdx.files.absolute(texturePath));
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        getLoadedTextures().put(texturePath, texture);
        return texture;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        getAtlas().dispose();
        for (Texture texture : getLoadedTextures().values()) {
            texture.dispose();
        }
        getLoadedTextures().clear();
        this.atlas = null;
        this.loadedTextures = null;
    }

    private void setAtlas(TextureAtlas atlas) {
        if (!$assertionsDisabled && atlas == null) {
            throw new AssertionError("Атлас не может быть null");
        }
        if (this.atlas == null) {
            this.atlas = atlas;
            return;
        }
        throw new IllegalArgumentException("Атлас уже установлен");
    }

    private TextureAtlas getAtlas() {
        return this.atlas;
    }

    private HashMap<String, Texture> getLoadedTextures() {
        return this.loadedTextures;
    }

    public static int download(byte[] out, String url) {
        InputStream in = null;
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setDoInput(true);
            conn.setDoOutput(false);
            conn.setUseCaches(true);
            conn.connect();
            in = conn.getInputStream();
            int readBytes = 0;
            while (true) {
                int length = in.read(out, readBytes, out.length - readBytes);
                if (length == -1) {
                    return readBytes;
                }
                readBytes += length;
            }
        } catch (Exception e) {
            return 0;
        } finally {
            StreamUtils.closeQuietly(in);
        }
    }
}
