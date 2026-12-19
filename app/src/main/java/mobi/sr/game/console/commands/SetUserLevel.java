package mobi.sr.game.console.commands;

import java.util.List;
import mobi.square.console.Command;
import mobi.sr.game.SRGame;

/* JADX INFO: loaded from: classes3.dex */
public class SetUserLevel extends Command {
    @Override // mobi.square.console.Command
    public String getName() {
        return "setUserLevel";
    }

    @Override // mobi.square.console.Command
    public void execute(List<String> args) {
        if (args.size() < 1) {
            System.out.println("Missing args! Usage: setUserLevel 1");
            return;
        }
        int new_level = Integer.parseInt(args.get(1));
        if (new_level >= 1) {
            SRGame.getInstance().getUser().setLevel(new_level);
            SRGame.getInstance().getUser().setExp(0);
        }
    }
}
