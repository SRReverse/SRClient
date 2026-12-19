package mobi.sr.game.ui.wallet;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.utils.Disposable;
import mobi.square.common.net.Pack;
import mobi.square.net.GdxPackListener;
import mobi.sr.common.enums.UserType;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.AbstractInputLine;
import mobi.sr.game.ui.UIUtils;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.ui.windows.OkWindow;
import mobi.sr.game.ui.windows.OkWindowBase;

/* JADX INFO: loaded from: classes3.dex */
public class WalletSystemMenu extends MenuBase implements Disposable {
    private StringInputWidget addBanWidget;
    private Image background;
    private WalletSystemMenuListener listener;
    private StringInputWidget removeBanWidget;
    private WalletSystemMail walletSystemMail;

    public interface WalletSystemMenuListener extends MenuBase.MenuBaseListener {
    }

    public WalletSystemMenu(GameStage stage) {
        super(stage, true);
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        this.background = new Image();
        this.background.setFillParent(true);
        this.background.setRegion(atlasCommon.findRegion("menu_bg_green"));
        addActor(this.background);
        this.background.toBack();
        this.removeBanWidget = new StringInputWidget("Remove ban");
        this.addBanWidget = new StringInputWidget("Add ban");
        this.walletSystemMail = new WalletSystemMail();
        if (SRGame.getInstance().getUser().getInfo().getType() == UserType.ADMIN) {
            addActor(this.removeBanWidget);
            addActor(this.addBanWidget);
            addActor(this.walletSystemMail);
        }
        addListeners();
    }

    private void addListeners() {
        this.removeBanWidget.setListener(new AbstractInputLine.InputLineListener() { // from class: mobi.sr.game.ui.wallet.WalletSystemMenu.1
            @Override // mobi.sr.game.ui.AbstractInputLine.InputLineListener
            public void sendClicked(String message) {
                if (WalletSystemMenu.this.listener != null) {
                    try {
                        final long targetUid = Long.valueOf(message).longValue();
                        SRGame.getInstance().getController().removeGameBan(targetUid, new GdxPackListener() { // from class: mobi.sr.game.ui.wallet.WalletSystemMenu.1.1
                            @Override // mobi.square.net.IGdxPackListener
                            public void onReceive(Pack pack) {
                                if (pack.isOk()) {
                                    final OkWindow okWindow = new OkWindow("", "Ban removed: " + targetUid);
                                    WalletSystemMenu.this.getStage().addActor(okWindow);
                                    okWindow.setListener(new OkWindowBase.OkWindowListener() { // from class: mobi.sr.game.ui.wallet.WalletSystemMenu.1.1.1
                                        @Override // mobi.sr.game.ui.windows.OkWindowBase.OkWindowListener
                                        public void okClicked() {
                                            okWindow.hide();
                                        }

                                        @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
                                        public void closeClicked() {
                                            okWindow.hide();
                                        }
                                    });
                                    okWindow.setAutoRemove(true);
                                    okWindow.setVisible(false);
                                    okWindow.show();
                                    return;
                                }
                                WalletSystemMenu.this.getStage().handleError(pack);
                            }
                        });
                    } catch (Exception e) {
                    }
                }
            }
        });
        this.addBanWidget.setListener(new AbstractInputLine.InputLineListener() { // from class: mobi.sr.game.ui.wallet.WalletSystemMenu.2
            @Override // mobi.sr.game.ui.AbstractInputLine.InputLineListener
            public void sendClicked(String message) {
                if (WalletSystemMenu.this.listener != null) {
                    try {
                        final long targetUid = Long.valueOf(message).longValue();
                        SRGame.getInstance().getController().addGameBan(targetUid, new GdxPackListener() { // from class: mobi.sr.game.ui.wallet.WalletSystemMenu.2.1
                            @Override // mobi.square.net.IGdxPackListener
                            public void onReceive(Pack pack) {
                                if (pack.isOk()) {
                                    final OkWindow okWindow = new OkWindow("", "User banned: " + targetUid);
                                    WalletSystemMenu.this.getStage().addActor(okWindow);
                                    okWindow.setListener(new OkWindowBase.OkWindowListener() { // from class: mobi.sr.game.ui.wallet.WalletSystemMenu.2.1.1
                                        @Override // mobi.sr.game.ui.windows.OkWindowBase.OkWindowListener
                                        public void okClicked() {
                                            okWindow.hide();
                                        }

                                        @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
                                        public void closeClicked() {
                                            okWindow.hide();
                                        }
                                    });
                                    okWindow.setAutoRemove(true);
                                    okWindow.setVisible(false);
                                    okWindow.show();
                                    return;
                                }
                                WalletSystemMenu.this.getStage().handleError(pack);
                            }
                        });
                    } catch (Exception e) {
                    }
                }
            }
        });
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        float width = getWidth();
        float height = getHeight();
        this.background.setColor(UIUtils.COLOR_TRANSPARENT_100);
        this.background.addAction(transparent000Action());
        this.removeBanWidget.setPosition((width - this.removeBanWidget.getWidth()) - 15.0f, (height - this.removeBanWidget.getHeight()) - 35.0f);
        this.addBanWidget.setPosition((this.removeBanWidget.getX() - this.addBanWidget.getWidth()) - 15.0f, (height - this.addBanWidget.getHeight()) - 35.0f);
        this.walletSystemMail.setPosition((width * 0.5f) - (this.walletSystemMail.getWidth() * 0.5f), 50.0f);
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float width = getWidth();
        float height = getHeight();
        this.background.addAction(transparent100Action());
        this.removeBanWidget.setPosition(width, height - this.removeBanWidget.getHeight());
        this.addBanWidget.setPosition(width, height - this.addBanWidget.getHeight());
        this.walletSystemMail.setPosition((width * 0.5f) - (this.walletSystemMail.getWidth() * 0.5f), -this.walletSystemMail.getHeight());
    }

    public void setListener(WalletSystemMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
    }
}
