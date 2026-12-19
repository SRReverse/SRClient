package mobi.sr.game.ui.notify;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.logic.mail.MailMessage;

/* JADX INFO: loaded from: classes3.dex */
public class MailNotificationWidget extends InfoNotificationWidget {
    private MailMessage mailMessage;

    private MailNotificationWidget() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        setIcon(new TextureRegionDrawable(atlasCommon.findRegion("notify_icon_new_mail")));
        setTitle(SRGame.getInstance().getString("L_MAIL_NOTIFICATION_WIDGET_TITLE", new Object[0]));
        this.mailMessage = null;
    }

    public static MailNotificationWidget newInstance() {
        MailNotificationWidget instance = new MailNotificationWidget();
        return instance;
    }

    public MailMessage getMailMessage() {
        return this.mailMessage;
    }

    public void setMailMessage(MailMessage mailMessage) {
        this.mailMessage = mailMessage;
    }
}
