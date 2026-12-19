package mobi.sr.game.platform.v2.bank;

import java.util.concurrent.atomic.AtomicBoolean;
import mobi.sr.bank.Bank;
import mobi.sr.bank.BankPurchaseResult;
import mobi.sr.game.platform.v2.PlatformApiConfig;
import mobi.sr.game.platform.v2.PlatformApiErrorCode;
import mobi.sr.game.platform.v2.PlatformApiException;

/* JADX INFO: loaded from: classes3.dex */
public abstract class PlatformBankApiBase implements IPlatformBankApi {
    private PlatformApiConfig config;
    private volatile GdxBuyItemResultHandler handlerBuyItem;
    private volatile GdxGetBankResultHandler handlerGetBank;
    private volatile GdxUpdateInventoryResultHandler handlerUpdateInventory;
    private final AtomicBoolean locked = new AtomicBoolean(false);

    public PlatformBankApiBase(PlatformApiConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("config cannot be null");
        }
        this.handlerUpdateInventory = null;
        this.handlerGetBank = null;
        this.handlerBuyItem = null;
        this.config = config;
    }

    protected synchronized boolean startGetBankAction(GdxGetBankResultHandler handler) {
        boolean z = true;
        synchronized (this) {
            try {
                if (handler == null) {
                    throw new IllegalArgumentException("handler cannot be null");
                }
                if (this.locked.get()) {
                    handler.onFailure(new PlatformApiException(PlatformApiErrorCode.ACTION_ALREADY_PERFORMING));
                    z = false;
                } else {
                    this.locked.set(true);
                    this.handlerGetBank = handler;
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return z;
    }

    protected synchronized void notifyGetBankSuccess(Bank bank) {
        if (this.handlerGetBank != null) {
            this.handlerGetBank.onSuccess(bank);
            this.handlerGetBank = null;
        }
        this.locked.set(false);
    }

    protected synchronized void notifyGetBankCancel() {
        if (this.handlerGetBank != null) {
            this.handlerGetBank.onCancel();
            this.handlerGetBank = null;
        }
        this.locked.set(false);
    }

    protected synchronized void notifyGetBankFailure(PlatformApiException ex) {
        if (this.handlerGetBank != null) {
            this.handlerGetBank.onFailure(ex);
            this.handlerGetBank = null;
        }
        this.locked.set(false);
    }

    protected synchronized boolean startBuyItemAction(GdxBuyItemResultHandler handler) {
        boolean z = true;
        synchronized (this) {
            try {
                if (handler == null) {
                    throw new IllegalArgumentException("handler cannot be null");
                }
                if (this.locked.get()) {
                    handler.onFailure(new PlatformApiException(PlatformApiErrorCode.ACTION_ALREADY_PERFORMING));
                    z = false;
                } else {
                    this.locked.set(true);
                    this.handlerBuyItem = handler;
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return z;
    }

    protected synchronized void notifyBuyItemSuccess(BankPurchaseResult result) {
        if (this.handlerBuyItem != null) {
            this.handlerBuyItem.onSuccess(result);
            this.handlerBuyItem = null;
        }
        this.locked.set(false);
    }

    protected synchronized void notifyBuyItemCancel() {
        if (this.handlerBuyItem != null) {
            this.handlerBuyItem.onCancel();
            this.handlerBuyItem = null;
        }
        this.locked.set(false);
    }

    protected synchronized void notifyBuyItemFailure(PlatformApiException ex) {
        if (this.handlerBuyItem != null) {
            this.handlerBuyItem.onFailure(ex);
            this.handlerBuyItem = null;
        }
        this.locked.set(false);
    }

    protected synchronized boolean startUpdateInventoryAction(GdxUpdateInventoryResultHandler handler) {
        boolean z = true;
        synchronized (this) {
            try {
                if (handler == null) {
                    throw new IllegalArgumentException("handler cannot be null");
                }
                if (this.locked.get()) {
                    handler.onFailure(new PlatformApiException(PlatformApiErrorCode.ACTION_ALREADY_PERFORMING));
                    z = false;
                } else {
                    this.locked.set(true);
                    this.handlerUpdateInventory = handler;
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return z;
    }

    protected synchronized void notifyUpdateInventorySuccess() {
        if (this.handlerUpdateInventory != null) {
            this.handlerUpdateInventory.onSuccess(null);
            this.handlerUpdateInventory = null;
        }
        this.locked.set(false);
    }

    protected synchronized void notifyUpdateInventoryFailure(PlatformApiException ex) {
        if (this.handlerUpdateInventory != null) {
            this.handlerUpdateInventory.onFailure(ex);
            this.handlerUpdateInventory = null;
        }
        this.locked.set(false);
    }

    public PlatformApiConfig getConfig() {
        return this.config;
    }
}
