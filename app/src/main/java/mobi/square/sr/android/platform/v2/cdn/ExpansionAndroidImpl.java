package mobi.square.sr.android.platform.v2.cdn;

import android.content.Context;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.android.AndroidFiles;
import com.badlogic.gdx.backends.android.DefaultAndroidFiles;
import com.badlogic.gdx.backends.android.ZipResourceFile;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Timer;
import java.io.InputStream;
import mobi.square.common.hash.CRC32;
import mobi.square.common.net.patch.PatchContainer;
import mobi.square.common.net.patch.PatchFile;
import mobi.sr.game.SRConfig;
import mobi.sr.game.platform.v2.cdn.ExpansionListener;
import mobi.sr.game.platform.v2.cdn.IExpansionPlatformImpl;

/* JADX INFO: loaded from: classes2.dex */
public class ExpansionAndroidImpl implements IExpansionPlatformImpl {
    private PatchContainer container;
    private final Context context;
    private ZipResourceFile.ZipEntryRO[] fileList;
    private ExpansionListener listener = null;
    private AndroidFiles androidFiles = null;
    private int fileIndex = 0;
    private int totalCount = 0;
    private int copyCount = 0;
    private boolean fileExist = false;

    static /* synthetic */ int access$008(ExpansionAndroidImpl x0) {
        int i = x0.fileIndex;
        x0.fileIndex = i + 1;
        return i;
    }

    static /* synthetic */ int access$408(ExpansionAndroidImpl x0) {
        int i = x0.copyCount;
        x0.copyCount = i + 1;
        return i;
    }

    public ExpansionAndroidImpl(Context context) {
        this.context = context;
    }

    @Override // mobi.sr.game.platform.v2.cdn.IExpansionPlatformImpl
    public void check(ExpansionListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("handler cannot be null");
        }
        this.listener = listener;
        this.fileIndex = 0;
        this.totalCount = 0;
        this.copyCount = 0;
        this.container = null;
        try {
            this.androidFiles = new DefaultAndroidFiles(this.context.getAssets(),this.context,true);
            this.fileExist = this.androidFiles.setAPKExpansion(78, 0);
            if (!this.fileExist) {
                complete();
                return;
            }
            this.fileList = this.androidFiles.getExpansionFile().getAllEntries();
            if (this.fileList == null || this.fileList.length == 0) {
                complete();
                return;
            }
            for (ZipResourceFile.ZipEntryRO zipEntry : this.fileList) {
                if (!zipEntry.mFileName.endsWith("/") && !zipEntry.mFileName.isEmpty()) {
                    this.totalCount++;
                }
            }
            this.container = new PatchContainer();
            copyNextFile();
        } catch (Exception e) {
            e.printStackTrace();
            complete();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void copyNextFile() {
        Timer.Task task = new Timer.Task() { // from class: mobi.square.sr.android.platform.v2.cdn.ExpansionAndroidImpl.1
            @Override // com.badlogic.gdx.utils.Timer.Task, java.lang.Runnable
            public void run() {
                try {
                    if (ExpansionAndroidImpl.this.fileIndex >= ExpansionAndroidImpl.this.fileList.length) {
                        ExpansionAndroidImpl.this.complete();
                        return;
                    }
                    ZipResourceFile.ZipEntryRO zipEntry = ExpansionAndroidImpl.this.fileList[ExpansionAndroidImpl.this.fileIndex];
                    ExpansionAndroidImpl.access$008(ExpansionAndroidImpl.this);
                    FileHandle root = Gdx.files.local(SRConfig.ASSET_EXT_DIR);
                    String path = zipEntry.mFileName.replace("assets-ext/", "");
                    if (!path.isEmpty() && !path.endsWith("/")) {
                        FileHandle handle = root.child(path);
                        handle.write((InputStream) zipEntry.getAssetFileDescriptor().createInputStream(), false);
                        long hash = CRC32.hashCRC32(zipEntry.getAssetFileDescriptor().createInputStream());
                        PatchFile patchFile = new PatchFile(path, hash, handle.length());
                        ExpansionAndroidImpl.this.container.addFile(patchFile);
                        ExpansionAndroidImpl.access$408(ExpansionAndroidImpl.this);
                        ExpansionAndroidImpl.this.listener.onProgressChanged(ExpansionAndroidImpl.this.copyCount, ExpansionAndroidImpl.this.totalCount);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    ExpansionAndroidImpl.this.copyNextFile();
                }
            }
        };
        Timer.schedule(task, 0.0f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void complete() {
        if (this.fileExist) {
            System.out.println("Clear expansion file...");
            if (this.fileList.length != 0) {
                String path = this.fileList[0].getZipFile().getPath();
                FileHandle expansionFile = Gdx.files.absolute(path);
                byte[] empty = new byte[0];
                expansionFile.writeBytes(empty, false);
            }
            System.out.println("Clear expansion file... done");
        }
        this.listener.onComplete(this.container);
    }
}
