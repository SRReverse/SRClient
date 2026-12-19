package mobi.sr.game.utils.content;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.google.protobuf.InvalidProtocolBufferException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import mobi.square.common.exception.GameException;
import mobi.square.common.hash.CRC32;
import mobi.square.common.methos.BaseMethods;
import mobi.square.common.net.Pack;
import mobi.square.common.net.patch.PatchContainer;
import mobi.square.common.net.patch.PatchFile;
import mobi.sr.common.proto.compiled.GException;
import mobi.sr.common.errors.Error;
import mobi.sr.game.SRConfig;
import mobi.sr.game.SRGame;
import mobi.sr.game.platform.v2.cdn.ExpansionListener;
import mobi.sr.game.utils.IActionResultHandler;

/* JADX INFO: loaded from: classes3.dex */
public class ContentUpdater implements IContentUpdater {
    private static final int BUFFER_SIZE = 524288;
    private static final int DOWNLOAD_BLOCK_SIZE = 32768;
    private static final int NO_RESULT = -1;
    private static final int RESULT_CANCEL = 1;
    private static final int RESULT_ERROR = 2;
    private static final int RESULT_SUCCESS = 0;
    private PatchContainer clPatchContainer;
    private ContentUpdaterConnection connection;
    private ConnectionHandler connectionHandler;
    private Exception exception;
    private int fileBytesToLoad;
    private FileHandle fileHandle;
    private int fileIndex;
    private int filePosition;
    private boolean fileReload;
    private OutputStream fileStream;
    private PatchContainer fsPatchContainer;
    private IContentUpdaterHandler handler;
    private boolean isConnected;
    private int loadedBytes;
    private boolean notifyDownload;
    private boolean notifyUnpack;
    private PatchFile patchFile;
    private int result;
    private PatchContainer svPatchContainer;
    private int totalBytes;
    private int totalFiles;
    private int unpackedFiles;
    private static final String TAG = ContentUpdater.class.getSimpleName();
    private final Object lock = new Object();

    private static void fillFsPatchContainer(FileHandle root, FileHandle dir, PatchContainer container) {
        if (dir.exists()) {
            for (FileHandle handle : dir.list()) {
                if (handle.isDirectory()) {
                    fillFsPatchContainer(root, handle, container);
                } else {
                    String path = handle.path();
                    String pathRoot = root.path();
                    if (path.startsWith(pathRoot + "/")) {
                        path = path.substring(pathRoot.length() + 1);
                    }
                    PatchFile patchFile = new PatchFile(path, 0L, (int) handle.length());
                    container.addFile(patchFile);
                }
            }
        }
    }

    private static void clearEmptyDirectories(FileHandle root, boolean removeRoot) {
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

    private static void removeFiles(FileHandle root, PatchContainer container) {
        for (PatchFile file : container.getFiles()) {
            FileHandle handle = root.child(file.getPath());
            if (allowToDelete(handle)) {
                handle.delete();
            }
        }
    }

    private static boolean allowToDelete(FileHandle handle) {
        FileHandle decalsDir = Gdx.files.local(SRConfig.USER_DECALS_DIR);
        if (!handle.parent().equals(decalsDir)) {
            return true;
        }
        long delta = System.currentTimeMillis() - handle.lastModified();
        return 604800000 < delta;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void fixRootDir() {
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

    /* JADX INFO: Access modifiers changed from: private */
    public void loadLocalPatchContainer() {
        FileHandle handle = Gdx.files.local(SRConfig.ASSET_EXT_PATCH_CONTAINER_FILE);
        if (handle.exists()) {
            try {
                PatchContainer container = PatchContainer.valueOf(handle.readBytes());
                if (container != null) {
                    this.clPatchContainer = container;
                } else {
                    handle.delete();
                }
            } catch (Exception e) {
                handle.delete();
            }
        }
        if (this.clPatchContainer == null) {
            this.clPatchContainer = new PatchContainer();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadFSPatchContainer() {
        FileHandle root = Gdx.files.local(SRConfig.ASSET_EXT_DIR);
        this.fsPatchContainer = new PatchContainer();
        fillFsPatchContainer(root, root, this.fsPatchContainer);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void castToLocal() {
        PatchContainer container = this.fsPatchContainer.select(new PatchContainer.Predicate() { // from class: mobi.sr.game.utils.content.ContentUpdater.1
            @Override // mobi.square.common.net.patch.PatchContainer.Predicate
            public boolean test(PatchFile file) {
                PatchFile f = ContentUpdater.this.clPatchContainer.get(file.getPath());
                return f == null || file.getSize() != f.getSize();
            }
        });
        FileHandle root = Gdx.files.local(SRConfig.ASSET_EXT_DIR);
        removeFiles(root, container);
        loadFSPatchContainer();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void castToServer() {
        PatchContainer container = this.clPatchContainer.select(new PatchContainer.Predicate() { // from class: mobi.sr.game.utils.content.ContentUpdater.2
            @Override // mobi.square.common.net.patch.PatchContainer.Predicate
            public boolean test(PatchFile file) {
                PatchFile f = ContentUpdater.this.svPatchContainer.get(file.getPath());
                return (f != null && f.getSize() == file.getSize() && f.getHash() == file.getHash()) ? false : true;
            }
        });
        FileHandle root = Gdx.files.local(SRConfig.ASSET_EXT_DIR);
        removeFiles(root, container);
        FileHandle filePatchContainer = Gdx.files.local(SRConfig.ASSET_EXT_PATCH_CONTAINER_FILE);
        filePatchContainer.writeBytes(this.svPatchContainer.toProto().toByteArray(), false);
        this.clPatchContainer = this.svPatchContainer;
        loadFSPatchContainer();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void computeBytes() {
        int totalBytes = 0;
        for (PatchFile file : this.svPatchContainer.getFiles()) {
            PatchFile f = this.fsPatchContainer.get(file.getPath());
            if (f != null) {
                totalBytes = (int) (((long) totalBytes) + (file.getSize() - f.getSize()));
            } else {
                totalBytes = (int) (((long) totalBytes) + file.getSize());
            }
        }
        this.loadedBytes = 0;
        this.totalBytes = totalBytes;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean checkFile(FileHandle handle, long crc32) throws IOException {
        try {
            InputStream stream = handle.read(524288);
            boolean result = CRC32.hashCRC32(stream) == crc32;
            stream.close();
            return result;
        } catch (Exception e) {
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadNextFile() {
        FileHandle root = Gdx.files.local(SRConfig.ASSET_EXT_DIR);
        this.fileIndex++;
        while (this.fileIndex < this.svPatchContainer.size()) {
            PatchFile patchFile = this.svPatchContainer.get(this.fileIndex);
            FileHandle handle = root.child(patchFile.getPath());
            int size = handle.exists() ? (int) handle.length() : 0;
            if (size < patchFile.getSize()) {
                loadFile(patchFile, false);
                return;
            }
            this.fileIndex++;
        }
        clearEmptyDirectories(root, false);
        disconnectWithSuccess();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadFile(PatchFile file, boolean fileReload) {
        Gdx.app.debug(TAG, "load: " + file.getPath());
        if (!this.notifyDownload) {
            this.notifyDownload = true;
            this.handler.onDownloadFiles();
        }
        FileHandle root = Gdx.files.local(SRConfig.ASSET_EXT_DIR);
        FileHandle handle = root.child(file.getPath());
        int size = handle.exists() ? (int) handle.length() : 0;
        this.fileHandle = handle;
        this.filePosition = size;
        this.fileStream = handle.write(true, 524288);
        this.patchFile = file;
        this.fileReload = fileReload;
        this.fileBytesToLoad = ((int) file.getSize()) - size;
        Pack pack = Pack.newInstance(BaseMethods.getPatchFile);
        pack.writeString(this.patchFile.getPath());
        pack.writeInt(this.filePosition);
        pack.writeInt(Math.min(this.filePosition + 32768, (int) this.patchFile.getSize()));
        this.connection.sendPack(pack);
    }

    private void disconnectWithSuccess() {
        if (this.result == -1) {
            this.result = 0;
            this.connection.disconnect();
        }
    }

    private void disconnectWithCancel() {
        synchronized (this.lock) {
            if (this.handler != null) {
                if (this.result == -1) {
                    this.result = 1;
                    this.connection.disconnect();
                    if (!this.isConnected) {
                        this.connection = null;
                        this.connectionHandler = null;
                        IActionResultHandler<Void, Exception> h = this.handler;
                        this.handler = null;
                        h.onCancel();
                    }
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void disconnectWithError(Exception ex) {
        if (this.result == -1) {
            this.result = 2;
            this.exception = ex;
            this.connection.disconnect();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void disconnectWithError(Pack pack) {
        if (!pack.isError()) {
            throw new IllegalArgumentException("error flag is false");
        }
        if (this.result != -1) {
            this.result = 2;
            try {
                GameException exception = new GameException();
                GException.GameExceptionProto exceptionProto = GException.GameExceptionProto.parseFrom(pack.readBytes());
                exception.fromProto(exceptionProto);
                this.exception = exception;
            } catch (InvalidProtocolBufferException ex) {
                this.exception = ex;
            }
            this.connection.disconnect();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isCancelled() {
        return this.result == 1;
    }

    public int getLoadedBytes() {
        return this.loadedBytes;
    }

    public int getTotalBytes() {
        return this.totalBytes;
    }

    public int getUnpackedFiles() {
        return this.unpackedFiles;
    }

    public int getTotalFiles() {
        return this.totalFiles;
    }

    @Override // mobi.sr.game.utils.content.IContentUpdater
    public void cancel() {
        disconnectWithCancel();
    }

    @Override // mobi.sr.game.utils.content.IContentUpdater
    public boolean isPerforming() {
        boolean z;
        synchronized (this.lock) {
            z = this.handler != null;
        }
        return z;
    }

    @Override // mobi.sr.game.utils.content.IContentUpdater
    public void checkAndUpdate(final IContentUpdaterHandler handler) {
        if (handler == null) {
            throw new IllegalArgumentException("handler cannot be null");
        }
        this.handler = handler;
        SRGame.getInstance().getPlatformApi().getExpansionImplementation().check(new ExpansionListener() { // from class: mobi.sr.game.utils.content.ContentUpdater.3
            @Override // mobi.sr.game.platform.v2.cdn.ExpansionListener
            public void onProgressChanged(int current, int total) {
                ContentUpdater.this.unpackedFiles = current;
                ContentUpdater.this.totalFiles = total;
                if (!ContentUpdater.this.notifyUnpack) {
                    handler.onUnpackFiles();
                    ContentUpdater.this.notifyUnpack = true;
                }
            }

            @Override // mobi.sr.game.platform.v2.cdn.ExpansionListener
            public void onComplete(PatchContainer container) {
                if (container != null) {
                    FileHandle filePatchContainer = Gdx.files.local(SRConfig.ASSET_EXT_PATCH_CONTAINER_FILE);
                    filePatchContainer.writeBytes(container.toProto().toByteArray(), false);
                }
                ContentUpdater.this.startUpdate();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startUpdate() {
        this.handler.onCheckFiles();
        this.svPatchContainer = null;
        this.clPatchContainer = null;
        this.fsPatchContainer = null;
        this.fileIndex = -1;
        this.filePosition = 0;
        this.fileHandle = null;
        this.patchFile = null;
        this.fileStream = null;
        this.fileReload = false;
        this.fileBytesToLoad = 0;
        this.isConnected = false;
        this.result = -1;
        this.exception = null;
        this.totalBytes = 0;
        this.loadedBytes = 0;
        this.notifyDownload = false;
        this.connection = new ContentUpdaterConnection();
        this.connectionHandler = new ConnectionHandler();
        this.connection.setHandler(this.connectionHandler);
        this.handler.onConnecting();
        this.connection.connect();
    }

    private class ConnectionHandler implements ContentUpdaterConnection.ContentUpdaterConnectionHandler {
        private ConnectionHandler() {
        }

        private boolean isOutdated() {
            return this != ContentUpdater.this.connectionHandler;
        }

        @Override // mobi.sr.game.utils.content.ContentUpdaterConnection.ContentUpdaterConnectionHandler
        public void onConnected() {
            synchronized (ContentUpdater.this.lock) {
                if (!isOutdated()) {
                    ContentUpdater.this.isConnected = true;
                    Pack pack = Pack.newInstance(BaseMethods.checkVersion);
                    pack.writeInt(35);
                    ContentUpdater.this.connection.sendPack(pack);
                }
            }
        }

        @Override // mobi.sr.game.utils.content.ContentUpdaterConnection.ContentUpdaterConnectionHandler
        public void onDisconnected() {
            synchronized (ContentUpdater.this.lock) {
                if (!isOutdated()) {
                    if (ContentUpdater.this.result == -1) {
                        ContentUpdater.this.result = 2;
                        ContentUpdater.this.exception = new GameException(Error.DISCONNECTED);
                    }
                    IActionResultHandler<Void, Exception> h = ContentUpdater.this.handler;
                    ContentUpdater.this.handler = null;
                    ContentUpdater.this.isConnected = false;
                    try {
                        if (ContentUpdater.this.fileStream != null) {
                            ContentUpdater.this.fileStream.close();
                            ContentUpdater.this.fileStream = null;
                        }
                    } catch (Exception e) {
                    }
                    if (ContentUpdater.this.result != 0) {
                        if (ContentUpdater.this.result != 1) {
                            if (ContentUpdater.this.result == 2) {
                                h.onFailure(ContentUpdater.this.exception);
                            }
                        } else {
                            h.onCancel();
                        }
                    } else {
                        h.onSuccess(null);
                    }
                }
            }
        }

        @Override // mobi.sr.game.utils.content.ContentUpdaterConnection.ContentUpdaterConnectionHandler
        public void onError(Exception ex, boolean isConnected) {
            synchronized (ContentUpdater.this.lock) {
                if (!isOutdated()) {
                    if (ContentUpdater.this.result == -1) {
                        ContentUpdater.this.result = 2;
                        ContentUpdater.this.exception = ex;
                    }
                    if (!isConnected) {
                        try {
                            if (ContentUpdater.this.fileStream != null) {
                                ContentUpdater.this.fileStream.close();
                                ContentUpdater.this.fileStream = null;
                            }
                        } catch (Exception e) {
                        }
                        IActionResultHandler<Void, Exception> h = ContentUpdater.this.handler;
                        ContentUpdater.this.handler = null;
                        h.onFailure(ex);
                    }
                }
            }
        }

        @Override // mobi.sr.game.utils.content.ContentUpdaterConnection.ContentUpdaterConnectionHandler
        public void checkVersion(Pack pack) {
            if (pack.isError()) {
                ContentUpdater.this.disconnectWithError(pack);
            }
            int versionFlag = pack.readInt();
            switch (versionFlag) {
                case -1:
                    ContentUpdater.this.disconnectWithError(new GameException(Error.INVALID_CLIENT_VERSION));
                    break;
                case 0:
                    Pack packPatch = Pack.newInstance(BaseMethods.getPatchContainer);
                    ContentUpdater.this.connection.sendPack(packPatch);
                    break;
                case 1:
                    ContentUpdater.this.disconnectWithError(new GameException(Error.INVALID_SERVER_VERSION));
                    break;
                default:
                    ContentUpdater.this.disconnectWithError(new GameException(Error.INVALID_CLIENT_VERSION));
                    break;
            }
        }

        @Override // mobi.sr.game.utils.content.ContentUpdaterConnection.ContentUpdaterConnectionHandler
        public void onReceiveContainer(Pack pack) {
            String logicIP;
            synchronized (ContentUpdater.this.lock) {
                if (!isOutdated()) {
                    if (!ContentUpdater.this.isCancelled()) {
                        try {
                            if (pack.isError()) {
                                ContentUpdater.this.disconnectWithError(pack);
                            } else if (!pack.isHasBytes()) {
                                ContentUpdater.this.disconnectWithError(new GameException(Error.INVALID_PACK));
                            } else {
                                PatchContainer container = PatchContainer.valueOf(pack.readBytes());
                                if (pack.isHasBytes() && (logicIP = pack.readString()) != null && !logicIP.isEmpty()) {
                                    SRConfig.RECOVERY_SERVER_ADDRESS = logicIP;
                                }
                                if (container != null) {
                                    ContentUpdater.this.svPatchContainer = container;
                                    ContentUpdater.this.handler.onCheckFiles();
                                    ContentUpdater.this.fixRootDir();
                                    ContentUpdater.this.loadLocalPatchContainer();
                                    ContentUpdater.this.loadFSPatchContainer();
                                    ContentUpdater.this.castToLocal();
                                    ContentUpdater.this.castToServer();
                                    ContentUpdater.this.computeBytes();
                                    ContentUpdater.this.loadNextFile();
                                } else {
                                    ContentUpdater.this.disconnectWithError(new GameException(Error.INVALID_PACK));
                                }
                            }
                        } catch (Exception ex) {
                            ContentUpdater.this.disconnectWithError(ex);
                        }
                    }
                }
            }
        }

        @Override // mobi.sr.game.utils.content.ContentUpdaterConnection.ContentUpdaterConnectionHandler
        public void onReceiveFile(Pack pack) {
            synchronized (ContentUpdater.this.lock) {
                if (!isOutdated()) {
                    if (!ContentUpdater.this.isCancelled()) {
                        try {
                            if (pack.isError()) {
                                ContentUpdater.this.disconnectWithError(pack);
                            } else {
                                byte[] bytes = pack.readBytes();
                                ContentUpdater.this.fileStream.write(bytes);
                                ContentUpdater.this.fileStream.flush();
                                ContentUpdater.this.filePosition += bytes.length;
                                ContentUpdater.this.loadedBytes += bytes.length;
                                if (ContentUpdater.this.filePosition >= ContentUpdater.this.patchFile.getSize()) {
                                    ContentUpdater.this.filePosition = 0;
                                    OutputStream stream = ContentUpdater.this.fileStream;
                                    ContentUpdater.this.fileStream = null;
                                    stream.close();
                                    if (!ContentUpdater.checkFile(ContentUpdater.this.fileHandle, ContentUpdater.this.patchFile.getHash())) {
                                        ContentUpdater.this.fileHandle.delete();
                                        ContentUpdater.this.loadedBytes -= ContentUpdater.this.fileBytesToLoad;
                                        if (!ContentUpdater.this.fileReload) {
                                            ContentUpdater.this.loadFile(ContentUpdater.this.patchFile, true);
                                        } else {
                                            ContentUpdater.this.disconnectWithError(new GameException(Error.FILE_CHECKSUM_IS_NOT_MATCH));
                                        }
                                    } else {
                                        ContentUpdater.this.loadNextFile();
                                    }
                                } else {
                                    Pack request = Pack.newInstance(BaseMethods.getPatchFile);
                                    request.writeString(ContentUpdater.this.patchFile.getPath());
                                    request.writeInt(ContentUpdater.this.filePosition);
                                    request.writeInt(Math.min(ContentUpdater.this.filePosition + 32768, (int) ContentUpdater.this.patchFile.getSize()));
                                    ContentUpdater.this.connection.sendPack(request);
                                }
                            }
                        } catch (Exception ex) {
                            ContentUpdater.this.disconnectWithError(ex);
                        }
                    }
                }
            }
        }
    }
}
