package mobi.sr.game.ui.windows;

import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;

/* JADX INFO: loaded from: classes3.dex */
public class NotEnoughMoneyWindow extends YesNoWindow {
    private NotEnoughMoneyWindowListener listener;
    private GameStage stage;

    public interface NotEnoughMoneyWindowListener extends YesNoWindowBase.YesNoWindowListener {
    }

    public NotEnoughMoneyWindow(GameStage stage) {
        super(SRGame.getInstance().getString("L_NOT_ENOUGH_MONEY_WINDOW_TITLE", new Object[0]), SRGame.getInstance().getString("L_NOT_ENOUGH_MONEY_WINDOW_MSG", new Object[0]));
        this.stage = stage;
    }

    public void setListener(NotEnoughMoneyWindowListener listener) {
        super.setListener((YesNoWindowBase.YesNoWindowListener) listener);
        this.listener = listener;
    }
}
