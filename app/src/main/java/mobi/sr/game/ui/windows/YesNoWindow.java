package mobi.sr.game.ui.windows;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;

/* JADX INFO: loaded from: classes3.dex */
public class YesNoWindow extends YesNoWindowBase {
    private AdaptiveLabel message;

    public YesNoWindow(String title, String message) {
        super(title);
        AdaptiveLabel.AdaptiveLabelStyle styleMessage = new AdaptiveLabel.AdaptiveLabelStyle();
        styleMessage.font = SRGame.getInstance().getFontTahoma();
        styleMessage.fontColor = Color.WHITE;
        styleMessage.fontSize = 36.0f;
        this.message = AdaptiveLabel.newInstance(message, styleMessage);
        this.message.setAlignment(1);
        this.message.setWrap(true);
        Table body = getBody();
        body.add(this.message).center().growX().padLeft(24.0f).padRight(24.0f);
    }

    public YesNoWindow(String title, String message, AdaptiveLabel.AdaptiveLabelStyle styleMessage) {
        super(title);
        this.message = AdaptiveLabel.newInstance(message, styleMessage);
        this.message.setAlignment(1);
        this.message.setWrap(true);
        Table body = getBody();
        body.add(this.message).center().growX().padLeft(24.0f).padRight(24.0f);
    }

    public void setMessage(String message) {
        this.message.setText(message);
    }
}
