package mobi.sr.game.ui.menu;

import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import java.util.Stack;
import mobi.sr.game.ui.base.CompleteHandler;

/* JADX INFO: loaded from: classes3.dex */
public class MenuSwitcher implements IMenuSwitcher {
    private final Stack<MenuBase> menuStack = new Stack<>();

    public MenuBase getCurrentMenu() {
        if (this.menuStack.isEmpty()) {
            return null;
        }
        return this.menuStack.peek();
    }

    public int getStackedMenuCount() {
        return this.menuStack.size();
    }

    public MenuBase getMenu(int index) {
        return this.menuStack.get(index);
    }

    @Override // mobi.sr.game.ui.menu.IMenuSwitcher
    public void switchLastMenu() {
        switchLastMenu(1);
    }

    public void switchLastMenu(CompleteHandler handler) {
        switchLastMenu(1, handler);
    }

    public void switchLastMenu(int count) {
        switchLastMenu(count, null);
    }

    public void switchLastMenu(int count, CompleteHandler handler) {
        if (count < 0) {
            throw new IllegalArgumentException("count must be >= 0");
        }
        if (count != 0 && !this.menuStack.isEmpty()) {
            MenuBase menu = this.menuStack.pop();
            menu.hide(handler);
            for (int i = 1; i < count; i++) {
                this.menuStack.pop();
            }
            if (!this.menuStack.isEmpty()) {
                MenuBase menu2 = this.menuStack.peek();
                MenuBase menu3 = menu2;
                menu3.setSwitcher(this);
                menu3.preShow();
                menu3.toFront();
                menu3.addAction(Actions.sequence(Actions.delay(0.2f), MenuActions.showMenu()));
            }
        }
    }

    @Override // mobi.sr.game.ui.menu.IMenuSwitcher
    public void switchMenu(MenuBase menu) {
        if (!this.menuStack.isEmpty()) {
            this.menuStack.peek().hide();
        }
        this.menuStack.push(menu);
        menu.setSwitcher(this);
        menu.preShow();
        menu.toFront();
        menu.addAction(Actions.sequence(Actions.delay(0.2f), MenuActions.showMenu()));
    }

    public void replaceMenu(MenuBase menu) {
        if (this.menuStack.isEmpty()) {
            switchMenu(menu);
            return;
        }
        this.menuStack.pop().hide();
        this.menuStack.push(menu);
        menu.setSwitcher(this);
        menu.preShow();
        menu.toFront();
        menu.addAction(Actions.sequence(Actions.delay(0.2f), MenuActions.showMenu()));
    }
}
