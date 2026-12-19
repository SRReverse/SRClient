package mobi.sr.game.ui.notify;

/* JADX INFO: loaded from: classes3.dex */
public class NotificationEvent {
    private NotificationEventType event;
    private Object[] params;

    public NotificationEvent(NotificationEventType type, Object... params) {
        this.event = NotificationEventType.NONE;
        this.event = type;
        this.params = params;
    }

    public NotificationEventType getEvent() {
        return this.event;
    }

    public Object[] getParams() {
        return this.params;
    }
}
