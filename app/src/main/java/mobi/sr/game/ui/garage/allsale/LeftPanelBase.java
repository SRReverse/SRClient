package mobi.sr.game.ui.garage.allsale;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.ui.base.BackgroundTable;

/* JADX INFO: loaded from: classes3.dex */
public class LeftPanelBase extends BackgroundTable {
    private LeftPanelBaseListener listener;
    private Table table = new Table();

    public interface LeftPanelBaseListener {
        void backClicked();
    }

    protected LeftPanelBase() {
        Table root = getRoot();
        root.add(this.table).grow().padBottom(30.0f).row();
        setPrefWidth(386.0f);
    }

    private void addListeners() {
    }

    public Table getTable() {
        return this.table;
    }

    protected void setListener(LeftPanelBaseListener listener) {
        this.listener = listener;
    }
}
