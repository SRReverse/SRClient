package mobi.sr.game.ui.windows;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.utils.observer.IObserver;

/* JADX INFO: loaded from: classes3.dex */
public class OkWindowBase extends TitleWindowBase {
    private Table body;
    private SRTextButton buttonOk;
    private OkWindowListener listener;

    public interface OkWindowListener extends WindowBase.WindowBaseListener {
        void okClicked();
    }

    public OkWindowBase(String title) {
        super(title);
        AdaptiveLabel.AdaptiveLabelStyle styleMessage = new AdaptiveLabel.AdaptiveLabelStyle();
        styleMessage.font = SRGame.getInstance().getFontTahoma();
        styleMessage.fontColor = Color.WHITE;
        styleMessage.fontSize = 36.0f;
        this.buttonOk = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_OK_WINDOW_BASE_OK", new Object[0]));
        this.body = new Table();
        Table root = getRoot();
        root.add(this.body).grow().row();
        root.add(this.buttonOk);
        addListeners();
    }

    private void addListeners() {
        this.buttonOk.addObserver(new IObserver() { // from class: mobi.sr.game.ui.windows.OkWindowBase.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && OkWindowBase.this.listener != null) {
                    OkWindowBase.this.listener.okClicked();
                }
            }
        });
    }

    public Table getBody() {
        return this.body;
    }

    public void setListener(OkWindowListener listener) {
        super.setListener((WindowBase.WindowBaseListener) listener);
        this.listener = listener;
    }
}
