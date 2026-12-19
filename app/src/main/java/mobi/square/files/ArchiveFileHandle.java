package mobi.square.files;

import com.badlogic.gdx.Files;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.GdxRuntimeException;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/* JADX INFO: loaded from: classes2.dex */
public class ArchiveFileHandle extends FileHandle {
    private final ZipFile archive;
    private final ZipEntry archiveEntry;

    public ArchiveFileHandle(ZipFile archive, File file) {
        this(archive, file.getPath());
    }

    public ArchiveFileHandle(ZipFile archive, String fileName) {
        super(fileName.replace('\\', '/'), Files.FileType.Classpath);
        this.archive = archive;
        this.archiveEntry = archive.getEntry(fileName.replace('\\', '/'));
    }

    @Override // com.badlogic.gdx.files.FileHandle
    public FileHandle child(String name) {
        String name2 = name.replace('\\', '/');
        return this.file.getPath().length() == 0 ? new ArchiveFileHandle(this.archive, new File(name2)) : new ArchiveFileHandle(this.archive, new File(this.file, name2));
    }

    @Override // com.badlogic.gdx.files.FileHandle
    public FileHandle sibling(String name) {
        String name2 = name.replace('\\', '/');
        if (this.file.getPath().length() == 0) {
            throw new GdxRuntimeException("Cannot get the sibling of the root.");
        }
        return new ArchiveFileHandle(this.archive, new File(this.file.getParent(), name2));
    }

    @Override // com.badlogic.gdx.files.FileHandle
    public FileHandle parent() {
        File parent = this.file.getParentFile();
        if (parent == null) {
            if (this.type == Files.FileType.Absolute) {
                parent = new File("/");
            } else {
                parent = new File("");
            }
        }
        return new ArchiveFileHandle(this.archive, parent);
    }

    @Override // com.badlogic.gdx.files.FileHandle
    public InputStream read() {
        try {
            return this.archive.getInputStream(this.archiveEntry);
        } catch (IOException e) {
            throw new GdxRuntimeException("File not found: " + this.file + " (Archive)");
        }
    }

    @Override // com.badlogic.gdx.files.FileHandle
    public boolean exists() {
        return this.archiveEntry != null;
    }

    @Override // com.badlogic.gdx.files.FileHandle
    public long length() {
        return this.archiveEntry.getSize();
    }

    @Override // com.badlogic.gdx.files.FileHandle
    public long lastModified() {
        return this.archiveEntry.getTime();
    }

    public ZipFile getArchive() {
        return this.archive;
    }

    public ZipEntry getArchiveEntry() {
        return this.archiveEntry;
    }
}
