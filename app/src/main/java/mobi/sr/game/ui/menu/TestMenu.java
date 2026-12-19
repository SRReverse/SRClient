package mobi.sr.game.ui.menu;

import mobi.sr.game.stages.GameStage;

/* JADX INFO: loaded from: classes3.dex */
public class TestMenu extends MenuBase {
    private TestMenuListener listener;

    public static abstract class TestMenuListener extends MenuBase.AbstractMenuBaseListener {
    }

    public TestMenu(GameStage stage) {
        super(stage);
    }

    public void setListener(TestMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }
}
