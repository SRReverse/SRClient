package mobi.sr.game.console.commands;

import java.util.List;
import mobi.square.console.Command;
import mobi.sr.game.SRGame;

/* JADX INFO: loaded from: classes3.dex */
public class StopMusicRace extends Command {
    @Override // mobi.square.console.Command
    public String getName() {
        return "smr";
    }

    @Override // mobi.square.console.Command
    public void execute(List<String> args) {
        SRGame.getInstance().stopMusicRace();
    }

    @Override // mobi.square.console.Command
    public String getHelp() {
        return null;
    }
}
