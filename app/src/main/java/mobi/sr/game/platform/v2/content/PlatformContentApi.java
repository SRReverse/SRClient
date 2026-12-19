package mobi.sr.game.platform.v2.content;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;

/* JADX INFO: loaded from: classes3.dex */
public interface PlatformContentApi {
    public static final int DECAL_COMPRESS_QUALITY = 20;
    public static final String DECAL_FILENAME_PATTERN = "decal(\\d+).webp";
    public static final int DECAL_IMAGE_MAX_SIZE = 400;

    Texture getTextureFromWebP(FileHandle fileHandle);

    void requestImageForDecal(long j, RequestImageCallback requestImageCallback);

    void sendImage(FileHandle fileHandle);
}
