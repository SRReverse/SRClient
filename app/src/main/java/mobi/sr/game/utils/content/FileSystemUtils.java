package mobi.sr.game.utils.content;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import java.io.File;
import java.io.FilenameFilter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import mobi.square.common.net.patch.PatchContainer;
import mobi.square.common.net.patch.PatchFile;
import mobi.sr.game.SRConfig;
import org.apache.commons.configuration2.tree.DefaultExpressionEngineSymbols;

/* JADX INFO: loaded from: classes3.dex */
public class FileSystemUtils {
    public static void fillPatchContainer(FileHandle root, FileHandle dir, PatchContainer container) {
        if (dir.exists()) {
            for (FileHandle handle : dir.list()) {
                if (handle.isDirectory()) {
                    fillPatchContainer(root, handle, container);
                } else {
                    String path = handle.path();
                    String pathRoot = root.path();
                    if (path.startsWith(pathRoot + "/")) {
                        path = path.substring(pathRoot.length() + 1);
                    }
                    PatchFile patchFile = new PatchFile(path, 0L, handle.length());
                    container.addFile(patchFile);
                }
            }
        }
    }

    public static void clearEmptyDirectories(FileHandle root, boolean removeRoot) {
        if (root.exists() && root.isDirectory()) {
            for (FileHandle dir : root.list()) {
                if (dir.isDirectory()) {
                    clearEmptyDirectories(dir, true);
                }
            }
            if (root.list().length == 0 && removeRoot) {
                root.delete();
            }
        }
    }

    public static void removeFilesFromContainer(FileHandle root, PatchContainer container) {
        for (PatchFile file : container.getFiles()) {
            FileHandle handle = root.child(file.getPath());
            handle.delete();
        }
    }

    public static void checkRootDir() {
        FileHandle old = Gdx.files.local(SRConfig.ASSET_EXT_NAME);
        if (old.exists()) {
            old.delete();
        }
        FileHandle root = Gdx.files.local(SRConfig.ASSET_EXT_DIR);
        if (root.exists() && !root.isDirectory()) {
            root.delete();
            root.mkdirs();
        } else if (!root.exists()) {
            root.mkdirs();
        }
    }

    public static void checkDir(FileHandle dir) {
        if (!dir.exists()) {
            dir.mkdirs();
        } else if (!dir.isDirectory()) {
            dir.delete();
            dir.mkdirs();
        }
    }

    public static void writeUserDecalFile(String imagename, byte[] data) {
        FileHandle target = Gdx.files.local(resolveUserDecal(imagename));
        FileHandle root = Gdx.files.local(SRConfig.USER_DECALS_DIR);
        FileHandle source = root.child(imagename + "-tmp");
        source.writeBytes(data, false);
        source.file().renameTo(target.file());
    }

    public static String resolveUserDecal(String imageName) {
        if (imageName.indexOf(DefaultExpressionEngineSymbols.DEFAULT_PROPERTY_DELIMITER) == -1) {
            imageName = imageName + ".webp";
        }
        return Gdx.files.local(SRConfig.USER_DECALS_DIR).child(imageName).path();
    }

    public static FileHandle getTargetFileForDecal(final String template) {
        if (!template.contains("(\\d+)")) {
            throw new IllegalArgumentException("Template string must contains the marker likes  (\\d+) for detecting an index part");
        }
        FileHandle root = Gdx.files.local(SRConfig.USER_DECALS_DIR);
        if (!root.exists()) {
            root.mkdirs();
        }
        FileHandle[] decals = root.list(new FilenameFilter() { // from class: mobi.sr.game.utils.content.FileSystemUtils.1
            @Override // java.io.FilenameFilter
            public boolean accept(File dir, String name) {
                return name.matches(template);
            }
        });
        int idx = 0;
        Pattern pattern = Pattern.compile(template);
        for (FileHandle handle : decals) {
            Matcher matcher = pattern.matcher(handle.name());
            if (matcher.matches()) {
                idx = Math.max(idx, Integer.valueOf(matcher.group(1)).intValue());
            }
        }
        return root.child(template.replace("(\\d+)", (idx + 1) + ""));
    }
}
