package mobi.sr.game.console.commands;

import java.util.List;
import mobi.square.console.Command;
import mobi.sr.game.SRGame;

/* JADX INFO: loaded from: classes3.dex */
public class AddExp extends Command {
    @Override // mobi.square.console.Command
    public String getName() {
        return "addExp";
    }

    @Override // mobi.square.console.Command
    public void execute(List<String> args) {
        int value = Integer.parseInt(args.get(1));
        SRGame.getInstance().getUser().addExp(value);
        SRGame.getInstance().getController().notifyEvent(null);
    }
}
