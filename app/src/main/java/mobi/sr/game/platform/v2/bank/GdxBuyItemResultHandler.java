package mobi.sr.game.platform.v2.bank;

import mobi.sr.bank.BankPurchaseResult;
import mobi.sr.game.platform.v2.PlatformApiException;
import mobi.sr.game.utils.GdxActionResultHandler;
import mobi.sr.game.utils.IActionResultHandler;

/* JADX INFO: loaded from: classes3.dex */
public class GdxBuyItemResultHandler extends GdxActionResultHandler<BankPurchaseResult, PlatformApiException> {
    public GdxBuyItemResultHandler(IActionResultHandler<BankPurchaseResult, PlatformApiException> handler) {
        super(handler);
    }
}
