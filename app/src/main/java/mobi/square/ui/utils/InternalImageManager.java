package mobi.square.ui.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;

/* JADX INFO: loaded from: classes.dex */
@Deprecated
public class InternalImageManager extends ImageManager {
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !InternalImageManager.class.desiredAssertionStatus();
    }

    public InternalImageManager(String imagesFolder, String atlasFile) {
        super(imagesFolder, atlasFile);
        setLoader(ImageLoader.createFromInternal(atlasFile));
    }

    @Override // mobi.square.ui.utils.ImageManager, mobi.square.ui.utils.IImageManager
    public Image getImage(String imageName) {
        Image image = getLoader().getAtlasImage(imageName);
        if (image != null) {
            return image;
        }
        Image image2 = getLoader().getInternalImage(getImagePatch(imageName));
        if ($assertionsDisabled || image2 != null) {
            return image2;
        }
        throw new AssertionError("Image not found: " + imageName);
    }

    @Override // mobi.square.ui.utils.IImageManager
    public Drawable getImageDrawable(String imageName) {
        return getImage(imageName).getDrawable();
    }

    @Override // mobi.square.ui.utils.ImageManager, mobi.square.ui.utils.IImageManager
    public NinePatch get9(String imageName) {
        NinePatch image = getLoader().getAtlas9Patch(imageName);
        if (image != null) {
            return image;
        }
        NinePatch image2 = getLoader().getInternal9Patch(get9ImagePatch(imageName));
        if ($assertionsDisabled || image2 != null) {
            return image2;
        }
        throw new AssertionError("Image not found: " + imageName);
    }

    @Override // mobi.square.ui.utils.ImageManager, mobi.square.ui.utils.IImageManager
    public NinePatchDrawable get9Drawable(String imageName) {
        NinePatchDrawable image = getLoader().getAtlas9PatchDrawable(imageName);
        if (image != null) {
            return image;
        }
        NinePatchDrawable image2 = new NinePatchDrawable(getLoader().getInternal9Patch(get9ImagePatch(imageName)));
        if ($assertionsDisabled || image2 != null) {
            return image2;
        }
        throw new AssertionError("Image not found: " + imageName);
    }

    @Override // mobi.square.ui.utils.IImageManager
    public Image getUrlImage(final String url) {
        final Image image = getImage("hint_bg");
        if (url != null) {
            new Thread(new Runnable() { // from class: mobi.square.ui.utils.InternalImageManager.1
                @Override // java.lang.Runnable
                public void run() {
                    byte[] bytes = new byte[204800];
                    int numBytes = ImageLoader.download(bytes, url);
                    if (numBytes != 0) {
                        Pixmap pixmap = new Pixmap(bytes, 0, numBytes);
                        final int originalWidth = pixmap.getWidth();
                        final int originalHeight = pixmap.getHeight();
                        int width = pixmap.getWidth();
                        int height = pixmap.getHeight();
                        final Pixmap potPixmap = new Pixmap(width, height, pixmap.getFormat());
                        potPixmap.drawPixmap(pixmap, 0, 0, 0, 0, pixmap.getWidth(), pixmap.getHeight());
                        pixmap.dispose();
                        Gdx.app.postRunnable(new Runnable() { // from class: mobi.square.ui.utils.InternalImageManager.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                Image imageFromPixmap = new Image(new TextureRegion(new Texture(potPixmap), 0, 0, originalWidth, originalHeight));
                                image.setDrawable(imageFromPixmap.getDrawable());
                                potPixmap.dispose();
                            }
                        });
                    }
                }
            }).start();
        }
        return image;
    }
}
