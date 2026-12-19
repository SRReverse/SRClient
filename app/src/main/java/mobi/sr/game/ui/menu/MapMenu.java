package mobi.sr.game.ui.menu;

import mobi.sr.game.stages.GameStage;

/* JADX INFO: loaded from: classes3.dex */
public class MapMenu extends MenuBase {
    private MapMenuListener listener;

    public interface MapMenuListener extends MenuBase.MenuBaseListener {
    }

    public MapMenu(GameStage stage) {
        super(stage, false);
    }

    public void setListener(MapMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }
}
