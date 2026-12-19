package mobi.square.sr.android.platform.v2.bank;

import android.app.Activity;
import android.content.Intent;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.StringBuilder;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import mobi.square.android.IActivityResultHandler;
import mobi.square.common.exception.GameException;
import mobi.square.common.hash.CRC32;
import mobi.square.common.net.Pack;
import mobi.square.common.purchase.InappPurchase;
import mobi.square.net.GdxPackListener;
import mobi.square.sr.android.R;
import mobi.square.sr.android.util.IabHelper;
import mobi.square.sr.android.util.IabResult;
import mobi.square.sr.android.util.Inventory;
import mobi.square.sr.android.util.Purchase;
import mobi.square.sr.android.util.SkuDetails;
import mobi.sr.bank.AndroidBankItem;
import mobi.sr.bank.Bank;
import mobi.sr.bank.BankItem;
import mobi.sr.bank.BankPurchaseResult;
import mobi.sr.game.SRGame;
import mobi.sr.game.platform.v2.PlatformApiConfig;
import mobi.sr.game.platform.v2.PlatformApiErrorCode;
import mobi.sr.game.platform.v2.PlatformApiException;
import mobi.sr.game.platform.v2.bank.GdxBuyItemResultHandler;
import mobi.sr.game.platform.v2.bank.GdxGetBankResultHandler;
import mobi.sr.game.platform.v2.bank.GdxUpdateInventoryResultHandler;
import mobi.sr.game.platform.v2.bank.IabHelperInitializeListener;
import mobi.sr.game.platform.v2.bank.PlatformBankApiBase;

/* JADX INFO: loaded from: classes2.dex */
public class PlatformBankApiImpl extends PlatformBankApiBase implements IActivityResultHandler, Disposable {
    private Activity activity;
    IabHelper.OnIabPurchaseFinishedListener buyItemListener;
    IabHelper.OnConsumeFinishedListener consumeFinishedListener;
    IabHelper.QueryInventoryFinishedListener getBankListener;
    private IabHelper iabHelper;
    private List<String> purchaseIds;
    IabHelper.QueryInventoryFinishedListener updateInventoryListener;
    private static final String TAG = PlatformBankApiImpl.class.getSimpleName();

    public PlatformBankApiImpl(Activity activity, PlatformApiConfig config) {
        super(config);
        this.purchaseIds = null;
        this.updateInventoryListener = new IabHelper.QueryInventoryFinishedListener() { // from class: mobi.square.sr.android.platform.v2.bank.PlatformBankApiImpl.3
            @Override // mobi.square.sr.android.util.IabHelper.QueryInventoryFinishedListener
            public void onQueryInventoryFinished(IabResult result, Inventory inventory) {
                if (PlatformBankApiImpl.this.iabHelper == null) {
                    PlatformBankApiImpl.this.notifyUpdateInventoryFailure(new PlatformApiException(PlatformApiErrorCode.IAB_HELPER_IS_NULL));
                    return;
                }
                if (result.isFailure()) {
                    PlatformBankApiImpl.this.notifyUpdateInventoryFailure(new PlatformApiException(PlatformApiErrorCode.QUERY_INVENTORY_FAILURE));
                    return;
                }
                List<Purchase> purchases = new LinkedList<>();
                for (String sku : PlatformBankApiImpl.this.purchaseIds) {
                    Purchase purchase = inventory.getPurchase(sku);
                    if (purchase != null) {
                        purchases.add(purchase);
                    }
                }
                try {
                    PlatformBankApiImpl.this.iabHelper.consumeAsync(purchases, new IabHelper.OnConsumeMultiFinishedListener() { // from class: mobi.square.sr.android.platform.v2.bank.PlatformBankApiImpl.3.1
                        @Override // mobi.square.sr.android.util.IabHelper.OnConsumeMultiFinishedListener
                        public void onConsumeMultiFinished(List<Purchase> purchases2, List<IabResult> results) {
                            int index = 0;
                            for (Purchase purchase2 : purchases2) {
                                IabResult result2 = results.get(index);
                                if (result2.isSuccess()) {
                                    InappPurchase.Builder builder = new InappPurchase.Builder();
                                    builder.setProductId(purchase2.getSku());
                                    builder.setOrderId(purchase2.getOrderId());
                                    builder.setPackageName(purchase2.getPackageName());
                                    builder.setPurchaseState(purchase2.getPurchaseState());
                                    builder.setPurchaseTime(purchase2.getPurchaseTime());
                                    builder.setPurchaseToken(purchase2.getToken());
                                    SRGame.getInstance().getController().inappPurchase(builder.build(), new GdxPackListener() { // from class: mobi.square.sr.android.platform.v2.bank.PlatformBankApiImpl.3.1.1
                                        @Override // mobi.square.net.IGdxPackListener
                                        public void onReceive(Pack pack) {
                                            if (pack.isOk()) {
                                                try {
                                                    SRGame.getInstance().getController().handleInappPurchase(pack);
                                                } catch (GameException e) {
                                                }
                                            }
                                        }
                                    });
                                }
                                index++;
                            }
                            PlatformBankApiImpl.this.notifyUpdateInventorySuccess();
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                    PlatformBankApiImpl.this.notifyUpdateInventoryFailure(new PlatformApiException(PlatformApiErrorCode.CONSUME_FAILURE));
                }
            }
        };
        this.getBankListener = new IabHelper.QueryInventoryFinishedListener() { // from class: mobi.square.sr.android.platform.v2.bank.PlatformBankApiImpl.5
            @Override // mobi.square.sr.android.util.IabHelper.QueryInventoryFinishedListener
            public void onQueryInventoryFinished(IabResult result, Inventory inventory) {
                if (result.isFailure()) {
                    PlatformBankApiImpl.this.notifyGetBankFailure(new PlatformApiException(PlatformApiErrorCode.QUERY_INVENTORY_FAILURE));
                    return;
                }
                List<AndroidBankItem> androidBankItems = new ArrayList<>();
                for (String sku : PlatformBankApiImpl.this.purchaseIds) {
                    SkuDetails skuDetails = inventory.getSkuDetails(sku);
                    if (skuDetails != null) {
                        AndroidBankItem item = new AndroidBankItem();
                        item.setItemId(skuDetails.getSku());
                        item.setPrice(skuDetails.getPrice());
                        androidBankItems.add(item);
                    }
                }
                SRGame.getInstance().getController().getBank(androidBankItems, new GdxPackListener() { // from class: mobi.square.sr.android.platform.v2.bank.PlatformBankApiImpl.5.1
                    @Override // mobi.square.net.IGdxPackListener
                    public void onReceive(Pack pack) {
                        if (!pack.isOk()) {
                            PlatformBankApiImpl.this.notifyGetBankFailure(new PlatformApiException(PlatformApiErrorCode.GET_BANK_FAILURE));
                            return;
                        }
                        Bank bank = SRGame.getInstance().getController().handleGetBank(pack);
                        if (bank != null) {
                            PlatformBankApiImpl.this.notifyGetBankSuccess(bank);
                        } else {
                            PlatformBankApiImpl.this.notifyGetBankFailure(new PlatformApiException(PlatformApiErrorCode.BANK_IS_NULL));
                        }
                    }
                });
            }
        };
        this.buyItemListener = new IabHelper.OnIabPurchaseFinishedListener() { // from class: mobi.square.sr.android.platform.v2.bank.PlatformBankApiImpl.6
            @Override // mobi.square.sr.android.util.IabHelper.OnIabPurchaseFinishedListener
            public void onIabPurchaseFinished(IabResult result, Purchase purchase) {
                if (PlatformBankApiImpl.this.iabHelper == null) {
                    PlatformBankApiImpl.this.notifyBuyItemFailure(new PlatformApiException(PlatformApiErrorCode.IAB_HELPER_IS_NULL));
                    return;
                }
                if (result.isFailure()) {
                    PlatformBankApiImpl.this.notifyBuyItemFailure(new PlatformApiException(PlatformApiErrorCode.PURCHASE_FLOW_FAILURE));
                } else if (!PlatformBankApiImpl.this.verifyDeveloperPayload(purchase)) {
                    PlatformBankApiImpl.this.notifyBuyItemFailure(new PlatformApiException(PlatformApiErrorCode.INVALID_PAYLOAD));
                } else {
                    PlatformBankApiImpl.this.iabHelper.consumeAsync(purchase, PlatformBankApiImpl.this.consumeFinishedListener);
                }
            }
        };
        this.consumeFinishedListener = new IabHelper.OnConsumeFinishedListener() { // from class: mobi.square.sr.android.platform.v2.bank.PlatformBankApiImpl.7
            @Override // mobi.square.sr.android.util.IabHelper.OnConsumeFinishedListener
            public void onConsumeFinished(Purchase purchase, IabResult result) {
                if (!result.isSuccess()) {
                    PlatformBankApiImpl.this.notifyBuyItemFailure(new PlatformApiException(PlatformApiErrorCode.CONSUME_FAILURE));
                    return;
                }
                InappPurchase.Builder builder = new InappPurchase.Builder();
                builder.setProductId(purchase.getSku());
                builder.setOrderId(purchase.getOrderId());
                builder.setPackageName(purchase.getPackageName());
                builder.setPurchaseState(purchase.getPurchaseState());
                builder.setPurchaseTime(purchase.getPurchaseTime());
                builder.setPurchaseToken(purchase.getToken());
                SRGame.getInstance().getController().inappPurchase(builder.build(), new GdxPackListener() { // from class: mobi.square.sr.android.platform.v2.bank.PlatformBankApiImpl.7.1
                    @Override // mobi.square.net.IGdxPackListener
                    public void onReceive(Pack pack) {
                        if (!pack.isOk()) {
                            PlatformBankApiImpl.this.notifyBuyItemFailure(new PlatformApiException(PlatformApiErrorCode.INAPP_PURCHASE_FAILURE, true));
                            return;
                        }
                        try {
                            BankPurchaseResult result2 = SRGame.getInstance().getController().handleInappPurchase(pack);
                            if (result2 != null) {
                                PlatformBankApiImpl.this.notifyBuyItemSuccess(result2);
                            } else {
                                PlatformBankApiImpl.this.notifyBuyItemFailure(new PlatformApiException(PlatformApiErrorCode.BANK_PURCHASE_RESULT_IS_NULL));
                            }
                        } catch (GameException e) {
                            PlatformBankApiImpl.this.notifyBuyItemFailure(new PlatformApiException(PlatformApiErrorCode.GAME_ERROR, false, (Throwable) e));
                        }
                    }
                });
            }
        };
        this.activity = activity;
        this.iabHelper = null;
    }

    @Override // mobi.sr.game.platform.v2.bank.IPlatformBankApi
    public void initializeIabHelper(final IabHelperInitializeListener listener) {
        if (this.iabHelper != null) {
            this.iabHelper.dispose();
            this.iabHelper = null;
        }
        String key = this.activity.getString(R.string.base64_encoded_public_key);
        this.iabHelper = new IabHelper(this.activity, key);
        this.iabHelper.enableDebugLogging(false, TAG);
        this.iabHelper.startSetup(new IabHelper.OnIabSetupFinishedListener() { // from class: mobi.square.sr.android.platform.v2.bank.PlatformBankApiImpl.1
            @Override // mobi.square.sr.android.util.IabHelper.OnIabSetupFinishedListener
            public void onIabSetupFinished(IabResult result) {
                if (!result.isSuccess()) {
                    listener.onIabSetupFinished(false, result.getResponse(), result.getMessage());
                    if (PlatformBankApiImpl.this.iabHelper != null) {
                        PlatformBankApiImpl.this.iabHelper.dispose();
                        PlatformBankApiImpl.this.iabHelper = null;
                        return;
                    }
                    return;
                }
                listener.onIabSetupFinished(true, result.getResponse(), result.getMessage());
            }
        });
    }

    @Override // mobi.sr.game.platform.v2.bank.IPlatformBankApi
    public void updateInventory(GdxUpdateInventoryResultHandler handler) {
        if (startUpdateInventoryAction(handler)) {
            if (this.iabHelper == null) {
                notifyUpdateInventoryFailure(new PlatformApiException(PlatformApiErrorCode.IAB_HELPER_IS_NULL));
            } else {
                SRGame.getInstance().getController().getPurchaseList(new GdxPackListener() { // from class: mobi.square.sr.android.platform.v2.bank.PlatformBankApiImpl.2
                    @Override // mobi.square.net.IGdxPackListener
                    public void onReceive(Pack pack) {
                        if (pack.isError()) {
                            PlatformBankApiImpl.this.notifyUpdateInventoryFailure(new PlatformApiException(PlatformApiErrorCode.GET_PURCHASE_LIST_FAILURE, true));
                            return;
                        }
                        PlatformBankApiImpl.this.purchaseIds = SRGame.getInstance().getController().handleGetPurchaseList(pack);
                        if (PlatformBankApiImpl.this.purchaseIds == null) {
                            PlatformBankApiImpl.this.notifyUpdateInventoryFailure(new PlatformApiException(PlatformApiErrorCode.GET_PURCHASE_LIST_FAILURE));
                        } else {
                            PlatformBankApiImpl.this.activity.runOnUiThread(new Runnable() { // from class: mobi.square.sr.android.platform.v2.bank.PlatformBankApiImpl.2.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    try {
                                        PlatformBankApiImpl.this.iabHelper.queryInventoryAsync(false, PlatformBankApiImpl.this.purchaseIds, PlatformBankApiImpl.this.updateInventoryListener);
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                            });
                        }
                    }
                });
            }
        }
    }

    @Override // mobi.sr.game.platform.v2.bank.IPlatformBankApi
    public void getBank(GdxGetBankResultHandler handler) {
        if (startGetBankAction(handler)) {
            if (this.iabHelper == null) {
                notifyGetBankFailure(new PlatformApiException(PlatformApiErrorCode.IAB_HELPER_IS_NULL));
            } else {
                SRGame.getInstance().getController().getPurchaseList(new GdxPackListener() { // from class: mobi.square.sr.android.platform.v2.bank.PlatformBankApiImpl.4
                    @Override // mobi.square.net.IGdxPackListener
                    public void onReceive(Pack pack) {
                        if (pack.isError()) {
                            PlatformBankApiImpl.this.notifyGetBankFailure(new PlatformApiException(PlatformApiErrorCode.GET_PURCHASE_LIST_FAILURE, true));
                            return;
                        }
                        PlatformBankApiImpl.this.purchaseIds = SRGame.getInstance().getController().handleGetPurchaseList(pack);
                        if (PlatformBankApiImpl.this.purchaseIds == null) {
                            PlatformBankApiImpl.this.notifyGetBankFailure(new PlatformApiException(PlatformApiErrorCode.GET_PURCHASE_LIST_FAILURE));
                        } else {
                            PlatformBankApiImpl.this.activity.runOnUiThread(new Runnable() { // from class: mobi.square.sr.android.platform.v2.bank.PlatformBankApiImpl.4.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    PlatformBankApiImpl.this.iabHelper.queryInventoryAsync(true, PlatformBankApiImpl.this.purchaseIds, PlatformBankApiImpl.this.getBankListener);
                                }
                            });
                        }
                    }
                });
            }
        }
    }

    @Override // mobi.sr.game.platform.v2.bank.IPlatformBankApi
    public void buyItem(BankItem bankItem, GdxBuyItemResultHandler handler) {
        if (startBuyItemAction(handler)) {
            if (this.iabHelper == null) {
                notifyBuyItemFailure(new PlatformApiException(PlatformApiErrorCode.IAB_HELPER_IS_NULL));
            } else if (this.iabHelper.isConnected()) {
                this.iabHelper.launchPurchaseFlow(this.activity, bankItem.getItemId(), 10001, this.buyItemListener, buildPayload(bankItem.getItemId()));
            } else {
                notifyBuyItemFailure(new PlatformApiException(PlatformApiErrorCode.PURCHASE_FLOW_FAILURE));
            }
        }
    }

    @Override // mobi.square.android.IActivityResultHandler
    public boolean handleActivityResult(int requestCode, int resultCode, Intent data) {
        return this.iabHelper != null && this.iabHelper.handleActivityResult(requestCode, resultCode, data);
    }

    private String buildPayload(String sku) {
        StringBuilder builder = new StringBuilder();
        builder.append(sku);
        String key = builder.toString();
        return CRC32.hashCRC32String(key);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean verifyDeveloperPayload(Purchase p) {
        return p.getDeveloperPayload().equals(buildPayload(p.getSku()));
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        if (this.iabHelper != null) {
            this.iabHelper.dispose();
            this.iabHelper = null;
        }
    }
}
