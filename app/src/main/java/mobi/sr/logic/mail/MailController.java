package mobi.sr.logic.mail;

import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.sr.common.errors.Error;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class MailController implements IMailController {
    private final User parent;

    public MailController(User parent) {
        this.parent = parent;
    }

    @Override // mobi.sr.logic.mail.IMailController
    public void loadMail() throws GameException {
    }

    @Override // mobi.sr.logic.mail.IMailController
    public void sendMail(MailMessage message) throws GameException {
    }

    @Override // mobi.sr.logic.mail.IMailController
    public MailMessage readMail(long id) throws GameException {
        if (!this.parent.getMail().isLoaded()) {
            throw new GameException(Error.MAILBOX_NOT_LOADED);
        }
        MailMessage mail = this.parent.getMail().getMail(id);
        if (mail == null) {
            throw new GameException(Error.MAIL_NOT_FOUND);
        }
        if (!mail.isReaded()) {
            MailMessage mail2 = this.parent.getMail().readMail(id);
            mail2.obtainAttachements(this.parent);
            return mail2;
        }
        return mail;
    }

    @Override // mobi.sr.logic.mail.IMailController
    public List<MailMessage> readAllMails() throws GameException {
        if (!this.parent.getMail().isLoaded()) {
            throw new GameException(Error.MAILBOX_NOT_LOADED);
        }
        List<MailMessage> result = this.parent.getMail().readAll();
        for (MailMessage mailMessage : result) {
            mailMessage.obtainAttachements(this.parent);
        }
        return result;
    }

    @Override // mobi.sr.logic.mail.IMailController
    public void deleteMail(long id) throws GameException {
        if (!this.parent.getMail().isLoaded()) {
            throw new GameException(Error.MAILBOX_NOT_LOADED);
        }
        readMail(id);
        this.parent.getMail().deleteMail(id);
    }

    @Override // mobi.sr.logic.mail.IMailController
    public List<Long> deleteReadedMails() throws GameException {
        if (!this.parent.getMail().isLoaded()) {
            throw new GameException(Error.MAILBOX_NOT_LOADED);
        }
        List<Long> result = this.parent.getMail().deleteReaded();
        return result;
    }

    @Override // mobi.sr.logic.mail.IMailController
    public void onNewMail(MailMessage message) throws GameException {
        if (!this.parent.getMail().isLoaded()) {
            throw new GameException(Error.MAILBOX_NOT_LOADED);
        }
        this.parent.getMail().addMail(message);
    }
}
