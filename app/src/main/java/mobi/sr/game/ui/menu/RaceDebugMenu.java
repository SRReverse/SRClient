package mobi.sr.game.ui.menu;

import mobi.sr.game.stages.GameStage;

/* JADX INFO: loaded from: classes3.dex */
public class RaceDebugMenu extends MenuBase {
    private RaceDebugMenuListener listener;

    public interface RaceDebugMenuListener extends MenuBase.MenuBaseListener {
    }

    public RaceDebugMenu(GameStage stage) {
        super(stage, true);
    }

    public void setListener(RaceDebugMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }
}
