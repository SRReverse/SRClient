package mobi.square.ui.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import java.util.LinkedList;

/* JADX INFO: loaded from: classes.dex */
@Deprecated
public class FileUtils {
    private FileUtils() {
    }

    public static LinkedList<FileHandle> readInternalDir(String path) {
        FileHandle dirHandle = Gdx.files.internal(path);
        LinkedList<FileHandle> result = new LinkedList<>();
        for (FileHandle entry : dirHandle.list()) {
            result.add(entry);
        }
        return result;
    }

    public static LinkedList<FileHandle> readExternalDir(String path) {
        FileHandle dirHandle = Gdx.files.external(path);
        LinkedList<FileHandle> result = new LinkedList<>();
        for (FileHandle entry : dirHandle.list()) {
            result.add(entry);
        }
        return result;
    }

    public static LinkedList<FileHandle> readAbsoluteDir(String path) {
        FileHandle dirHandle = Gdx.files.absolute(path);
        LinkedList<FileHandle> result = new LinkedList<>();
        for (FileHandle entry : dirHandle.list()) {
            result.add(entry);
        }
        return result;
    }
}
