package mobi.sr.logic.mail;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Mail;

/* JADX INFO: loaded from: classes3.dex */
public class MailBox implements ProtoConvertor<Mail.MailBoxProto> {
    private List<IMailListener> listeners;
    private List<MailMessage> mails;
    private int unreadedCount = 0;
    private boolean isLoaded = false;

    public MailBox() {
        this.mails = null;
        this.listeners = null;
        this.mails = new ArrayList();
        this.listeners = new LinkedList();
    }

    public void loadFromProto(Mail.MailBoxProto proto) throws GameException {
        fromProto(proto);
        this.isLoaded = true;
        updateUnreadedCounter();
    }

    public void loadFromBytes(byte[] data) throws InvalidProtocolBufferException, GameException {
        if (data == null) {
            throw new IllegalArgumentException("Data is null");
        }
        Mail.MailBoxProto mailProto = Mail.MailBoxProto.parseFrom(data);
        loadFromProto(mailProto);
    }

    public void loadFromList(List<MailMessage> messages) {
        reset();
        this.mails.addAll(messages);
        this.isLoaded = true;
        updateUnreadedCounter();
    }

    public void deleteMail(long id) {
        Iterator<MailMessage> iterator = this.mails.iterator();
        while (iterator.hasNext()) {
            MailMessage mailMessage = iterator.next();
            if (mailMessage.getId() == id) {
                notifyListenersOnDelete(mailMessage);
                iterator.remove();
                updateUnreadedCounter();
            }
        }
    }

    public MailMessage readMail(long id) {
        for (MailMessage mailMessage : this.mails) {
            if (mailMessage.getId() == id) {
                mailMessage.setReaded(true);
                updateUnreadedCounter();
                notifyListenersOnRead(mailMessage);
                return mailMessage;
            }
        }
        return null;
    }

    public MailMessage getMail(long id) {
        for (MailMessage mailMessage : this.mails) {
            if (mailMessage.getId() == id) {
                return mailMessage;
            }
        }
        return null;
    }

    public List<MailMessage> readAll() {
        List<MailMessage> result = new LinkedList<>();
        for (MailMessage mailMessage : this.mails) {
            if (!mailMessage.isReaded()) {
                result.add(mailMessage);
            }
            mailMessage.setReaded(true);
            notifyListenersOnRead(mailMessage);
        }
        updateUnreadedCounter();
        return result;
    }

    public List<Long> deleteReaded() {
        List<Long> deletedIds = new LinkedList<>();
        Iterator<MailMessage> iterator = this.mails.iterator();
        while (iterator.hasNext()) {
            MailMessage mailMessage = iterator.next();
            if (mailMessage.isReaded()) {
                notifyListenersOnDelete(mailMessage);
                deletedIds.add(Long.valueOf(mailMessage.getId()));
                iterator.remove();
            }
        }
        return deletedIds;
    }

    void addMail(MailMessage message) {
        this.mails.add(0, message);
        if (!message.isReaded()) {
            notifyListenersOnNewMail(message);
            updateUnreadedCounter();
        }
    }

    public void addListener(IMailListener listener) {
        this.listeners.add(listener);
    }

    public void deleteListener(IMailListener listener) {
        this.listeners.remove(listener);
    }

    public void clearListeners() {
        this.listeners.clear();
    }

    private void notifyListenersOnNewMail(MailMessage message) {
        for (IMailListener iMailListener : this.listeners) {
            iMailListener.onNewMail(message);
        }
    }

    private void notifyListenersOnDelete(MailMessage message) {
        for (IMailListener iMailListener : this.listeners) {
            iMailListener.onDelete(message);
        }
    }

    private void notifyListenersOnRead(MailMessage message) {
        for (IMailListener iMailListener : this.listeners) {
            iMailListener.onRead(message);
        }
    }

    private void notifyListenersUnreadedCountChange(int count) {
        for (IMailListener iMailListener : this.listeners) {
            iMailListener.onUnreadedCountChange(count);
        }
    }

    public void updateUnreadedCounter() {
        int newCount = 0;
        for (MailMessage mailMessage : this.mails) {
            if (!mailMessage.isReaded()) {
                newCount++;
            }
        }
        if (this.unreadedCount != newCount) {
            this.unreadedCount = newCount;
            notifyListenersUnreadedCountChange(this.unreadedCount);
        }
    }

    public boolean isLoaded() {
        return this.isLoaded;
    }

    public List<MailMessage> getMails() {
        return this.mails;
    }

    public int getUnreadedCount() {
        return this.unreadedCount;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Mail.MailBoxProto proto) {
        reset();
        this.isLoaded = proto.getIsLoaded();
        this.unreadedCount = 0;
        List<Mail.MailMessageProto> list = proto.getMailsList();
        for (Mail.MailMessageProto mailMessageProto : list) {
            MailMessage mailMessage = MailMessage.newInastance(mailMessageProto);
            if (!mailMessage.isReaded()) {
                this.unreadedCount++;
            }
            this.mails.add(mailMessage);
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Mail.MailBoxProto toProto() {
        Mail.MailBoxProto.Builder builder = Mail.MailBoxProto.newBuilder();
        builder.setIsLoaded(this.isLoaded);
        for (MailMessage mailMessage : this.mails) {
            builder.addMails(mailMessage.toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.mails.clear();
        this.unreadedCount = 0;
        this.isLoaded = false;
    }
}
