package mobi.sr.game.ui.menu.dyno;

import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.utils.observer.IObserver;

/* JADX INFO: loaded from: classes.dex */
@Deprecated
class StopTestWidget extends Container {
    private StopTestWidgetListener listener;
    private SRTextButton button = SRTextButton.newButton(SRTextButton.ButtonColor.RED, SRGame.getInstance().getString("L_STOP_DYNO_TEST", new Object[0]));

    /* JADX INFO: loaded from: classes3.dex */
    interface StopTestWidgetListener {
        void onStopClicked();
    }

    StopTestWidget() {
        addActor(this.button);
        this.button.setDisabled(false);
        this.button.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.dyno.StopTestWidget.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (StopTestWidget.this.listener != null && event == 1) {
                    StopTestWidget.this.listener.onStopClicked();
                }
            }
        });
    }

    public void setListener(StopTestWidgetListener listener) {
        this.listener = listener;
    }
}
