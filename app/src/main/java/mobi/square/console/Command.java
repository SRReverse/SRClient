package mobi.square.console;

import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public abstract class Command implements ICommand {
    private Console console;

    public abstract void execute(List<String> list);

    final void setConsole(Console console) {
    }

    public final Console getConsole() {
        return this.console;
    }

    public String getName() {
        String name = getClass().getSimpleName();
        return name.length() <= 1 ? name.toLowerCase() : name.substring(0, 1).toLowerCase() + name.substring(1, name.length());
    }

    public String getHelp() {
        return null;
    }
}
