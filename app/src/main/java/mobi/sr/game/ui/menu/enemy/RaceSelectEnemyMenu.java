package mobi.sr.game.ui.menu.enemy;

import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.utils.observer.IObserver;

/* JADX INFO: loaded from: classes3.dex */
public class RaceSelectEnemyMenu extends MenuBase {
    private SRTextButton buttonUpdate;
    private RaceSelectEnemyMenuListener listener;

    public static abstract class RaceSelectEnemyMenuListener extends MenuBase.AbstractMenuBaseListener {
        public abstract void updateClicked();
    }

    public RaceSelectEnemyMenu(GameStage stage) {
        super(stage, false);
        this.buttonUpdate = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_SELECT_ENEMY_MENU_UPDATE", new Object[0]), 20.0f);
        addActor(this.buttonUpdate);
        addListeners();
    }

    private void addListeners() {
        this.buttonUpdate.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.enemy.RaceSelectEnemyMenu.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object object, int event, Object... params) {
                if (event == 1 && RaceSelectEnemyMenu.this.listener != null) {
                    RaceSelectEnemyMenu.this.listener.updateClicked();
                }
            }
        });
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        float width = getWidth();
        float posY = getHeight() - 150.0f;
        this.buttonUpdate.setPosition(width, posY);
        this.buttonUpdate.addAction(moveToAction((width - this.buttonUpdate.getWidth()) - 4.0f, posY));
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float width = getWidth();
        float posY = getHeight() - 150.0f;
        this.buttonUpdate.addAction(moveToAction(width, posY));
    }

    public void setListener(RaceSelectEnemyMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }
}
