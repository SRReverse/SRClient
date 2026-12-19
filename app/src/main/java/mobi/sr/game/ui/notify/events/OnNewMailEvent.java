package mobi.sr.game.ui.notify.events;

import mobi.sr.logic.mail.MailMessage;

/* JADX INFO: loaded from: classes3.dex */
public class OnNewMailEvent {
    private MailMessage message;

    public OnNewMailEvent(MailMessage message) {
        this.message = message;
    }

    public MailMessage getMessage() {
        return this.message;
    }
}
