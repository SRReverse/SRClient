package mobi.square.console;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import mobi.square.utils.Parser;

/* JADX INFO: loaded from: classes2.dex */
public class Console implements IConsole {
    private final HashMap<String, Command> commands = new HashMap<>();
    private int maxHistory = 32;
    private ArrayList<String> history = new ArrayList<>();

    public Console() {
        addCommand(new Command() { // from class: mobi.square.console.Console.1
            @Override // mobi.square.console.Command
            public String getName() {
                return "list";
            }

            @Override // mobi.square.console.Command
            public void execute(List<String> args) {
                for (String name : Console.this.commands.keySet()) {
                    System.out.println(name);
                }
            }

            @Override // mobi.square.console.Command
            public String getHelp() {
                return null;
            }
        });
        addCommand(new Command() { // from class: mobi.square.console.Console.2
            @Override // mobi.square.console.Command
            public String getName() {
                return "help";
            }

            @Override // mobi.square.console.Command
            public void execute(List<String> args) {
                if (args.size() == 1) {
                    help(getName());
                } else if (args.size() == 2) {
                    help(args.get(2));
                } else {
                    System.out.println("Invalid number of arguments!");
                }
            }

            private void help(String cmd) {
                Command command = (Command) Console.this.commands.get(cmd);
                if (command == null) {
                    System.out.println(String.format("Command \"%s\" not found!", cmd));
                } else if (command.getHelp() == null) {
                    System.out.println(String.format("Command \"%s\" have no help!", cmd));
                } else {
                    System.out.println(command.getHelp());
                }
            }

            @Override // mobi.square.console.Command
            public String getHelp() {
                return null;
            }
        });
    }

    @Override // mobi.square.console.IConsole
    public void addCommand(Command command) {
        String name = command.getName();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("name of the command is missing");
        }
        this.commands.put(name, command);
        command.setConsole(this);
    }

    @Override // mobi.square.console.IConsole
    public void removeCommand(String name) {
        if (name == null) {
            throw new IllegalArgumentException("name cannot be null");
        }
        if (!this.commands.containsKey(name)) {
            throw new IllegalArgumentException("command " + name + " not found");
        }
        Command command = this.commands.remove(name);
        command.setConsole(null);
    }

    @Override // mobi.square.console.IConsole
    public void removeCommand(Command command) {
        removeCommand(command.getName());
    }

    @Override // mobi.square.console.IConsole
    public boolean existCommand(String command) {
        return this.commands.containsKey(command);
    }

    @Override // mobi.square.console.IConsole
    public boolean execute(String str) {
        if (str == null) {
            throw new IllegalArgumentException("str cannot be null");
        }
        String str2 = str.trim();
        List<String> args = Parser.parse(str2, false);
        System.out.println(str2);
        if (!args.isEmpty()) {
            if (this.history.size() == this.maxHistory) {
                this.history.remove(0);
            }
            this.history.add(str2);
            String name = args.get(0);
            Command command = this.commands.get(name);
            if (command != null) {
                try {
                    command.execute(args);
                    return true;
                } catch (Exception ex) {
                    handleException(command, ex);
                    return true;
                }
            }
            System.out.println(String.format("Command %s not found!", name));
        }
        return false;
    }

    @Override // mobi.square.console.IConsole
    public int getHistorySize() {
        return this.history.size();
    }

    @Override // mobi.square.console.IConsole
    public String getHistory(int index) {
        return this.history.get(index);
    }

    protected void handleException(Command command, Exception ex) {
        System.out.println(String.format("Command \"%s\" threw exception \"%s\"", command.getName(), ex.getClass().getSimpleName()));
        ex.printStackTrace();
    }
}
