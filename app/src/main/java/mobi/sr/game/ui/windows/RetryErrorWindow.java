package mobi.sr.game.ui.windows;

import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.utils.observer.IObserver;

/* JADX INFO: loaded from: classes3.dex */
public class RetryErrorWindow extends ErrorWindow {
    private RetryErrorWindowListener listener;
    private SRTextButton buttonCancel = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getBaseString("L_RETRY_ERROR_WINDOW_CANCEL"), 26.0f);
    private SRTextButton buttonRetry = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getBaseString("L_RETRY_ERROR_WINDOW_RETRY"), 26.0f);

    public interface RetryErrorWindowListener extends ErrorWindow.ErrorWindowListener {
        void retryClicked();
    }

    public RetryErrorWindow() {
        getTableButtons().clear();
        getTableButtons().add(this.buttonCancel);
        getTableButtons().add(this.buttonRetry);
        addListeners();
    }

    private void addListeners() {
        this.buttonCancel.addObserver(new IObserver() { // from class: mobi.sr.game.ui.windows.RetryErrorWindow.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    RetryErrorWindow.this.closeClicked();
                }
            }
        });
        this.buttonRetry.addObserver(new IObserver() { // from class: mobi.sr.game.ui.windows.RetryErrorWindow.2
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && RetryErrorWindow.this.listener != null) {
                    RetryErrorWindow.this.listener.retryClicked();
                }
            }
        });
    }

    public void setListener(RetryErrorWindowListener listener) {
        super.setListener((ErrorWindow.ErrorWindowListener) listener);
        this.listener = listener;
    }
}
