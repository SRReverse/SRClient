package mobi.sr.common.net;

import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class SessionContext {
    static ThreadLocal<SessionContext> contextContainer = new ThreadLocal<>();
    private Locale locale = new Locale("en");

    public static boolean hasContext() {
        return contextContainer.get() != null;
    }

    public static SessionContext get() {
        return contextContainer.get();
    }

    public Locale getLocale() {
        return this.locale;
    }

    public SessionContext setLocale(Locale locale) {
        this.locale = locale;
        return this;
    }
}
