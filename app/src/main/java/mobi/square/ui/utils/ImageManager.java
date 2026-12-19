package mobi.square.ui.utils;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;

/* JADX INFO: loaded from: classes.dex */
@Deprecated
public abstract class ImageManager implements IImageManager {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static final String IMG_9_EXTENSION = ".9.png";
    private static final String IMG_EXTENSION = ".png";
    private static IImageManager instance;
    private String imagesFolder = null;
    private ImageLoader loader = null;

    @Override // mobi.square.ui.utils.IImageManager
    public abstract NinePatch get9(String str);

    @Override // mobi.square.ui.utils.IImageManager
    public abstract NinePatchDrawable get9Drawable(String str);

    @Override // mobi.square.ui.utils.IImageManager
    public abstract Image getImage(String str);

    static {
        $assertionsDisabled = !ImageManager.class.desiredAssertionStatus();
        instance = null;
    }

    public ImageManager(String imagesFolder, String atlasFile) {
        if (instance != null) {
            throw new IllegalStateException("Менеджер изображения уже создан, необходимо вызвать dispose перед повторной инициализацией");
        }
        setImagesFolder(imagesFolder);
    }

    public static IImageManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("Инстанс не инициализирован, необходимо вызвать initialize(IImageManager) перед использованием");
        }
        return instance;
    }

    public static void initialize(IImageManager manager) {
        if (instance != null) {
            throw new IllegalStateException("Инстанс уже инициализирован, необходимо вызвать dispose() перед повторной инициализацией");
        }
        if (!$assertionsDisabled && manager == null) {
            throw new AssertionError();
        }
        instance = manager;
    }

    @Override // mobi.square.ui.utils.IImageManager
    public Texture getTexture(String textureName) {
        return getLoader().getInternalTexture(getImagePatch(textureName));
    }

    protected final String getImagePatch(String imageName) {
        StringBuilder patch = new StringBuilder(getImagesFolder());
        patch.append(imageName).append(IMG_EXTENSION);
        return patch.toString();
    }

    protected final String get9ImagePatch(String imageName) {
        StringBuilder patch = new StringBuilder(getImagesFolder());
        patch.append(imageName).append(IMG_9_EXTENSION);
        return patch.toString();
    }

    private String getImagesFolder() {
        return this.imagesFolder;
    }

    private void setImagesFolder(String imagesFolder) {
        this.imagesFolder = imagesFolder;
    }

    protected final ImageLoader getLoader() {
        return this.loader;
    }

    protected final void setLoader(ImageLoader loader) {
        this.loader = loader;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        instance = null;
        getLoader().dispose();
    }
}
