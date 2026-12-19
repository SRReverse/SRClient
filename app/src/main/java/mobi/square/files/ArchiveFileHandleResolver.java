package mobi.square.files;

import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.badlogic.gdx.files.FileHandle;
import java.util.zip.ZipFile;

/* JADX INFO: loaded from: classes2.dex */
public class ArchiveFileHandleResolver implements FileHandleResolver {
    private final ZipFile archive;

    public ArchiveFileHandleResolver(ZipFile archive) {
        this.archive = archive;
    }

    @Override // com.badlogic.gdx.assets.loaders.FileHandleResolver
    public FileHandle resolve(String fileName) {
        return new ArchiveFileHandle(this.archive, fileName);
    }
}
