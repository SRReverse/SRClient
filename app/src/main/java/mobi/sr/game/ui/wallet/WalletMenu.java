package mobi.sr.game.ui.wallet;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.utils.Disposable;
import mobi.sr.common.enums.UserType;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.AbstractInputLine;
import mobi.sr.game.ui.UIUtils;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.logic.money.Wallet;

/* JADX INFO: loaded from: classes3.dex */
public class WalletMenu extends MenuBase implements Disposable {
    private Image background;
    private long currentUid;
    private WalletMenuListener listener;
    private StringInputWidget loadWalletWidget;
    private WalletList walletList;

    public interface WalletMenuListener extends MenuBase.MenuBaseListener {
        void loadNextTransactions(long j, Long l);
    }

    public WalletMenu(GameStage stage) {
        super(stage, false);
        this.currentUid = 0L;
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        this.background = new Image();
        this.background.setFillParent(true);
        this.background.setRegion(atlasCommon.findRegion("menu_bg_green"));
        addActor(this.background);
        this.background.toBack();
        this.walletList = WalletList.newInstance();
        addActorAfter(this.background, this.walletList);
        this.loadWalletWidget = new StringInputWidget("Load");
        if (SRGame.getInstance().getUser().getInfo().getType() == UserType.ADMIN) {
            addActor(this.loadWalletWidget);
        }
        this.currentUid = SRGame.getInstance().getUser().getId();
        addListeners();
    }

    private void addListeners() {
        this.walletList.setListener(new WalletList.WalletListListener() { // from class: mobi.sr.game.ui.wallet.WalletMenu.1
            @Override // mobi.sr.game.ui.wallet.WalletList.WalletListListener
            public void loadNextTransactions(Long transactionId) {
                if (WalletMenu.this.listener != null) {
                    WalletMenu.this.listener.loadNextTransactions(WalletMenu.this.currentUid, transactionId);
                }
            }
        });
        this.loadWalletWidget.setListener(new AbstractInputLine.InputLineListener() { // from class: mobi.sr.game.ui.wallet.WalletMenu.2
            @Override // mobi.sr.game.ui.AbstractInputLine.InputLineListener
            public void sendClicked(String message) {
                if (WalletMenu.this.listener != null) {
                    try {
                        WalletMenu.this.currentUid = Long.valueOf(message).longValue();
                        WalletMenu.this.listener.loadNextTransactions(WalletMenu.this.currentUid, null);
                    } catch (Exception e) {
                    }
                }
            }
        });
    }

    public void updateWallet(Wallet wallet) {
        this.walletList.updateWallet(wallet);
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        float width = getWidth();
        float height = getHeight();
        this.background.setColor(UIUtils.COLOR_TRANSPARENT_100);
        this.background.addAction(transparent000Action());
        this.walletList.setPosition(width, 0.0f);
        this.walletList.setSize(width, height);
        this.walletList.addAction(moveToAction(0.0f, 0.0f));
        this.loadWalletWidget.setPosition((width - this.loadWalletWidget.getWidth()) - 15.0f, (height - this.loadWalletWidget.getHeight()) - 35.0f);
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float width = getWidth();
        float height = getHeight();
        this.background.addAction(transparent100Action());
        this.walletList.addAction(moveToAction(width, 0.0f));
        this.loadWalletWidget.setPosition(width, height - this.loadWalletWidget.getHeight());
    }

    public void setListener(WalletMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        this.walletList.dispose();
    }
}
