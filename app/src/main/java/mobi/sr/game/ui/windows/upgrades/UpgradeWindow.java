package mobi.sr.game.ui.windows.upgrades;

import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.windows.TitleWindowBase;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class UpgradeWindow extends TitleWindowBase implements IObserver {
    private boolean lastVisibleState;
    private UpgradeListWidget list;
    private UpgradeWindowListener listener;

    public interface UpgradeWindowListener extends UpgradeListWidget.Listener {
    }

    @Override // mobi.sr.game.utils.observer.IObserver
    public void onEvent(Object sender, int event, Object... objects) {
        if (sender != null && (sender instanceof User)) {
            updateUpgrades((User) User.class.cast(sender));
        }
    }

    public UpgradeWindow() {
        super(SRGame.getInstance().getString("L_UPGRADES_WINDOW_TITLE", new Object[0]));
        this.lastVisibleState = false;
        this.list = new UpgradeListWidget();
        getRoot().add(this.list);
        pack();
    }

    public void updateUpgrades(User user) {
        this.list.updateCar(user);
    }

    public void setListener(UpgradeWindowListener listener) {
        this.list.setListener(listener);
        this.listener = listener;
    }

    @Override // mobi.sr.game.ui.windows.WindowBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        setLastVisibleState(false);
    }

    public boolean isLastVisibleState() {
        return this.lastVisibleState;
    }

    public void setLastVisibleState(boolean lastVisibleState) {
        this.lastVisibleState = lastVisibleState;
    }
}
