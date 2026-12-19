package mobi.sr.game.ui.windows;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.utils.observer.IObserver;

/* JADX INFO: loaded from: classes3.dex */
public class YesNoWindowBase extends TitleWindowBase {
    private Table body;
    private SRTextButton buttonNo;
    private SRTextButton buttonYes;
    private YesNoWindowListener listener;

    public interface YesNoWindowListener extends WindowBase.WindowBaseListener {
        void noClicked();

        void yesClicked();
    }

    public YesNoWindowBase(String title) {
        super(title);
        AdaptiveLabel.AdaptiveLabelStyle styleMessage = new AdaptiveLabel.AdaptiveLabelStyle();
        styleMessage.font = SRGame.getInstance().getFontTahoma();
        styleMessage.fontColor = Color.WHITE;
        styleMessage.fontSize = 36.0f;
        this.buttonYes = SRTextButton.newButton(SRTextButton.ButtonColor.GREEN, SRGame.getInstance().getString("L_YES_NO_WINDOW_YES", new Object[0]));
        this.buttonNo = SRTextButton.newButton(SRTextButton.ButtonColor.RED, SRGame.getInstance().getString("L_YES_NO_WINDOW_NO", new Object[0]));
        this.body = new Table();
        Table root = getRoot();
        root.add(this.body).colspan(2).grow().row();
        root.add(this.buttonNo);
        root.add(this.buttonYes);
        addListeners();
    }

    private void addListeners() {
        this.buttonYes.addObserver(new IObserver() { // from class: mobi.sr.game.ui.windows.YesNoWindowBase.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && YesNoWindowBase.this.listener != null) {
                    YesNoWindowBase.this.listener.yesClicked();
                }
            }
        });
        this.buttonNo.addObserver(new IObserver() { // from class: mobi.sr.game.ui.windows.YesNoWindowBase.2
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && YesNoWindowBase.this.listener != null) {
                    YesNoWindowBase.this.listener.noClicked();
                }
            }
        });
    }

    public Table getBody() {
        return this.body;
    }

    public SRTextButton getButtonYes() {
        return this.buttonYes;
    }

    public SRTextButton getButtonNo() {
        return this.buttonNo;
    }

    public void setListener(YesNoWindowListener listener) {
        super.setListener((WindowBase.WindowBaseListener) listener);
        this.listener = listener;
    }
}
