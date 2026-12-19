package mobi.sr.logic.mail;

/* JADX INFO: loaded from: classes3.dex */
public interface IMailListener {
    void onDelete(MailMessage mailMessage);

    void onNewMail(MailMessage mailMessage);

    void onRead(MailMessage mailMessage);

    void onUnreadedCountChange(int i);
}
