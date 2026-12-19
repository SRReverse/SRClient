package mobi.sr.game.utils.content;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.facebook.internal.AnalyticsEvents;
import java.io.File;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.square.common.methos.BaseMethods;
import mobi.square.common.net.Pack;
import mobi.square.common.net.patch.PatchContainer;
import mobi.square.common.net.patch.PatchFile;
import mobi.sr.common.errors.Error;
import mobi.sr.game.SRConfig;
import mobi.sr.game.SRGame;
import mobi.sr.game.platform.v2.cdn.CdnLitener;
import mobi.sr.game.platform.v2.cdn.ICdnPlatformImp;

/* JADX INFO: loaded from: classes3.dex */
public class CdnContentUpdater implements IContentUpdater {
    private static final int NO_RESULT = -1;
    private static final int RESULT_CANCEL = 1;
    private static final int RESULT_ERROR = 2;
    private static final int RESULT_SUCCESS = 0;
    private final ICdnPlatformImp cdn;
    private IContentUpdaterHandler handler;
    private int loadedBytes;
    private int totalBytes;
    private static CdnContentUpdater instance = null;
    private boolean connected = false;
    private boolean isPerforming = false;
    private int status = -1;
    private final ConnectionHandler connectionHandler = new ConnectionHandler();
    private final ContentUpdaterConnection connection = new ContentUpdaterConnection();

    public static synchronized CdnContentUpdater getInstance() {
        if (instance == null) {
            instance = new CdnContentUpdater();
        }
        return instance;
    }

    private CdnContentUpdater() {
        this.connection.setHandler(this.connectionHandler);
        this.cdn = SRGame.getInstance().getPlatformApi().getCdnImplementation();
    }

    @Override // mobi.sr.game.utils.content.IContentUpdater
    public void checkAndUpdate(IContentUpdaterHandler handler) {
        this.handler = handler;
        handler.onConnecting();
        if (!this.connected) {
            this.connection.connect();
        } else {
            getPatchContainer();
        }
    }

    @Override // mobi.sr.game.utils.content.IContentUpdater
    public void cancel() {
        changeStatus(1);
        this.connection.disconnect();
    }

    @Override // mobi.sr.game.utils.content.IContentUpdater
    public boolean isPerforming() {
        return this.isPerforming;
    }

    public int getLoadedBytes() {
        return this.loadedBytes;
    }

    public int getTotalBytes() {
        return this.totalBytes;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startUpdate(PatchContainer container) {
        PatchFile fileToUpdate;
        this.isPerforming = true;
        this.handler.onCheckFiles();
        if (!this.cdn.isConnected()) {
            disconnectWithError();
            return;
        }
        List<PatchFile> cdnFiles = this.cdn.getKeys();
        syncFiles(cdnFiles);
        PatchContainer localFiles = getLocalFiles();
        for (PatchFile cdnFile : cdnFiles) {
            if (!isDirectory(cdnFile.getPath()) && ((fileToUpdate = localFiles.get(cdnFile.getPath())) == null || fileToUpdate.getSize() != cdnFile.getSize())) {
                this.handler.onDownloadFiles();
                this.cdn.dowload(cdnFile.getPath(), new CdnLitener() { // from class: mobi.sr.game.utils.content.CdnContentUpdater.1
                    @Override // mobi.sr.game.platform.v2.cdn.CdnLitener
                    public void onCompleted(File file) {
                        System.out.println("Completed: " + file.getName());
                    }

                    @Override // mobi.sr.game.platform.v2.cdn.CdnLitener
                    public void onCancelled() {
                        System.out.println(AnalyticsEvents.PARAMETER_DIALOG_OUTCOME_VALUE_CANCELLED);
                    }

                    @Override // mobi.sr.game.platform.v2.cdn.CdnLitener
                    public void onProgressChanged(long l, long l1) {
                        System.out.println("Progress " + l + "/" + l1);
                        CdnContentUpdater.this.loadedBytes = (int) (((long) CdnContentUpdater.this.loadedBytes) + l);
                    }

                    @Override // mobi.sr.game.platform.v2.cdn.CdnLitener
                    public void onError(GameException e) {
                        e.printStackTrace();
                    }
                });
            }
        }
        completeUpdate();
        this.isPerforming = false;
    }

    private void completeUpdate() {
        changeStatus(0);
        this.connection.disconnect();
    }

    private void syncFiles(List<PatchFile> cdnFiles) {
        this.loadedBytes = 0;
        this.totalBytes = 0;
        PatchContainer localFiles = getLocalFiles();
        PatchContainer filesToRemove = new PatchContainer();
        List<PatchFile> localList = localFiles.getFiles();
        for (PatchFile localFile : localList) {
            this.loadedBytes = (int) (((long) this.loadedBytes) + localFile.getSize());
            if (!checkFile(localFile, cdnFiles)) {
                filesToRemove.addFile(localFile);
                this.loadedBytes = (int) (((long) this.loadedBytes) - localFile.getSize());
            }
        }
        FileHandle root = Gdx.files.local(SRConfig.ASSET_EXT_DIR);
        FileSystemUtils.removeFilesFromContainer(root, filesToRemove);
        FileSystemUtils.clearEmptyDirectories(root, false);
        for (PatchFile cdnFile : cdnFiles) {
            this.totalBytes = (int) (((long) this.totalBytes) + cdnFile.getSize());
        }
    }

    private PatchContainer getLocalFiles() {
        FileHandle root = Gdx.files.local(SRConfig.ASSET_EXT_DIR);
        PatchContainer localFiles = new PatchContainer();
        FileSystemUtils.fillPatchContainer(root, root, localFiles);
        return localFiles;
    }

    private boolean checkFile(PatchFile local, List<PatchFile> cdnFiles) {
        for (PatchFile cdnFile : cdnFiles) {
            if (cdnFile.getPath().equals(local.getPath())) {
                return cdnFile.getSize() == local.getSize();
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getPatchContainer() {
        Pack pack = Pack.newInstance(BaseMethods.getPatchContainer);
        this.connection.sendPack(pack);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void disconnectWithError() {
        changeStatus(2);
        this.connection.disconnect();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void changeStatus(int newStatus) {
        if (this.status == -1) {
            this.status = newStatus;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isCancelled() {
        return this.status == 1;
    }

    private void clearAllFiles() {
        FileHandle root = Gdx.files.local(SRConfig.ASSET_EXT_DIR);
        PatchContainer container = new PatchContainer();
        FileSystemUtils.fillPatchContainer(root, root, container);
        FileSystemUtils.removeFilesFromContainer(root, container);
    }

    private boolean isDirectory(String key) {
        return key.endsWith("/");
    }

    private class ConnectionHandler implements ContentUpdaterConnection.ContentUpdaterConnectionHandler {
        private ConnectionHandler() {
        }

        private boolean isOutdated() {
            return this != CdnContentUpdater.this.connectionHandler;
        }

        @Override // mobi.sr.game.utils.content.ContentUpdaterConnection.ContentUpdaterConnectionHandler
        public void onConnected() {
            CdnContentUpdater.this.getPatchContainer();
            CdnContentUpdater.this.cdn.connect();
        }

        @Override // mobi.sr.game.utils.content.ContentUpdaterConnection.ContentUpdaterConnectionHandler
        public void onDisconnected() {
            CdnContentUpdater.this.cdn.disconnect();
            CdnContentUpdater.this.connected = false;
            switch (CdnContentUpdater.this.status) {
                case 0:
                    CdnContentUpdater.this.handler.onSuccess(null);
                    break;
                case 1:
                    CdnContentUpdater.this.handler.onCancel();
                    break;
                case 2:
                    CdnContentUpdater.this.handler.onFailure(new GameException(Error.CDN_UPDATE_ERROR));
                    break;
                default:
                    CdnContentUpdater.this.handler.onFailure(new GameException(Error.CDN_STATUS_NOT_SET));
                    break;
            }
        }

        @Override // mobi.sr.game.utils.content.ContentUpdaterConnection.ContentUpdaterConnectionHandler
        public void onError(Exception ex, boolean isConnected) {
            CdnContentUpdater.this.changeStatus(2);
            if (!isConnected) {
                CdnContentUpdater.this.handler.onFailure(ex);
            }
        }

        @Override // mobi.sr.game.utils.content.ContentUpdaterConnection.ContentUpdaterConnectionHandler
        public void checkVersion(Pack pack) {
        }

        @Override // mobi.sr.game.utils.content.ContentUpdaterConnection.ContentUpdaterConnectionHandler
        public void onReceiveContainer(Pack pack) {
            String logicIP;
            if (!isOutdated() && !CdnContentUpdater.this.isCancelled()) {
                if (pack.isError()) {
                    CdnContentUpdater.this.disconnectWithError();
                    return;
                }
                if (!pack.isHasBytes()) {
                    CdnContentUpdater.this.disconnectWithError();
                    return;
                }
                PatchContainer container = PatchContainer.valueOf(pack.readBytes());
                if (pack.isHasBytes() && (logicIP = pack.readString()) != null && !logicIP.isEmpty()) {
                    SRConfig.RECOVERY_SERVER_ADDRESS = logicIP;
                }
                FileSystemUtils.checkRootDir();
                CdnContentUpdater.this.startUpdate(container);
            }
        }

        @Override // mobi.sr.game.utils.content.ContentUpdaterConnection.ContentUpdaterConnectionHandler
        public void onReceiveFile(Pack pack) {
        }
    }
}
