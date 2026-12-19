package mobi.sr.game.console.commands;

import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.square.console.Command;
import mobi.sr.game.SRGame;

/* JADX INFO: loaded from: classes3.dex */
public class SetFuel extends Command {
    @Override // mobi.square.console.Command
    public void execute(List<String> args) {
        int value = Integer.parseInt(args.get(1));
        try {
            SRGame.getInstance().getController().setFuel(value);
        } catch (GameException e) {
            e.printStackTrace();
        }
    }
}
