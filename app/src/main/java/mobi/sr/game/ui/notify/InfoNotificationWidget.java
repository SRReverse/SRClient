package mobi.sr.game.ui.notify;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class InfoNotificationWidget extends NotificationWidget {
    private Image icon;
    private AdaptiveLabel labelMessage;
    private AdaptiveLabel labelTitle;
    private Table tableText;

    protected InfoNotificationWidget() {
        this(null, null, null);
    }

    protected InfoNotificationWidget(Drawable icon, String title, String message) {
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        this.icon = new Image();
        this.icon.setDrawable(icon);
        this.tableText = new Table();
        AdaptiveLabel.AdaptiveLabelStyle styleTitle = new AdaptiveLabel.AdaptiveLabelStyle();
        styleTitle.font = fontTahoma;
        styleTitle.fontColor = Color.BLACK;
        styleTitle.fontSize = 36.0f;
        this.labelTitle = AdaptiveLabel.newInstance(title, styleTitle);
        this.labelTitle.setAlignment(8);
        AdaptiveLabel.AdaptiveLabelStyle styleMessage = new AdaptiveLabel.AdaptiveLabelStyle();
        styleMessage.font = fontTahoma;
        styleMessage.fontColor = Color.BLACK;
        styleMessage.fontSize = 32.0f;
        this.labelMessage = AdaptiveLabel.newInstance(message, styleMessage);
        this.labelMessage.setAlignment(8);
        this.labelMessage.setWrap(true);
        this.tableText.add(this.labelTitle).growX().row();
        this.tableText.add(this.labelMessage).grow();
        Table root = getContainer();
        root.add(this.icon).size(100.0f).pad(16.0f).top();
        root.add(this.tableText).grow().pad(16.0f).padLeft(0.0f).top();
    }

    public static InfoNotificationWidget newInstance() {
        InfoNotificationWidget instance = new InfoNotificationWidget();
        return instance;
    }

    public void setIcon(Drawable icon) {
        this.icon.setDrawable(icon);
    }

    public void setTitle(String title) {
        this.labelTitle.setText(title);
    }

    public void setMessage(String message) {
        this.labelMessage.setText(message);
    }
}
