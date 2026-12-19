package mobi.square.console;

/* JADX INFO: loaded from: classes2.dex */
public interface IConsole {
    void addCommand(Command command);

    boolean execute(String str);

    boolean existCommand(String str);

    String getHistory(int i);

    int getHistorySize();

    void removeCommand(String str);

    void removeCommand(Command command);
}
