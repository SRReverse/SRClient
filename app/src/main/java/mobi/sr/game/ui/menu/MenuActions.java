package mobi.sr.game.ui.menu;

import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.RunnableAction;

/* JADX INFO: loaded from: classes3.dex */
public final class MenuActions {
    private MenuActions() {
    }

    public static MenuShowAction showMenu() {
        MenuShowAction action = (MenuShowAction) Actions.action(MenuShowAction.class);
        return action;
    }

    public static MenuShowAction hideMenu() {
        MenuShowAction action = (MenuShowAction) Actions.action(MenuShowAction.class);
        return action;
    }

    public static SwitchMenuAction switchMenu(IMenuSwitcher switcher, MenuBase menu) {
        SwitchMenuAction action = (SwitchMenuAction) Actions.action(SwitchMenuAction.class);
        action.setSwitcher(switcher);
        action.setMenu(menu);
        return action;
    }

    public static class MenuShowAction extends RunnableAction {
        private final Runnable runnable = new Runnable() { // from class: mobi.sr.game.ui.menu.MenuActions.MenuShowAction.1
            @Override // java.lang.Runnable
            public void run() {
                ((MenuBase) MenuShowAction.this.getActor()).show(null);
            }
        };

        public MenuShowAction() {
            setRunnable(this.runnable);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.actions.RunnableAction, com.badlogic.gdx.scenes.scene2d.Action, com.badlogic.gdx.utils.Pool.Poolable
        public void reset() {
            super.reset();
            setRunnable(this.runnable);
        }
    }

    public static class MenuHideAction extends RunnableAction {
        private final Runnable runnable = new Runnable() { // from class: mobi.sr.game.ui.menu.MenuActions.MenuHideAction.1
            @Override // java.lang.Runnable
            public void run() {
                ((MenuBase) MenuHideAction.this.getActor()).hide(null);
            }
        };

        public MenuHideAction() {
            setRunnable(this.runnable);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.actions.RunnableAction, com.badlogic.gdx.scenes.scene2d.Action, com.badlogic.gdx.utils.Pool.Poolable
        public void reset() {
            super.reset();
            setRunnable(this.runnable);
        }
    }

    public static class SwitchMenuAction extends RunnableAction {
        private MenuBase menu;
        private IMenuSwitcher switcher;
        private final Runnable runnable = new Runnable() { // from class: mobi.sr.game.ui.menu.MenuActions.SwitchMenuAction.1
            @Override // java.lang.Runnable
            public void run() {
                SwitchMenuAction.this.switcher.switchMenu(SwitchMenuAction.this.menu);
            }
        };

        public SwitchMenuAction() {
            setRunnable(this.runnable);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.actions.RunnableAction, com.badlogic.gdx.scenes.scene2d.Action, com.badlogic.gdx.utils.Pool.Poolable
        public void reset() {
            super.reset();
            setRunnable(this.runnable);
            this.switcher = null;
            this.menu = null;
        }

        public void setSwitcher(IMenuSwitcher switcher) {
            this.switcher = switcher;
        }

        public void setMenu(MenuBase menu) {
            this.menu = menu;
        }
    }
}
