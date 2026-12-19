package mobi.sr.game.console.commands;

import java.util.List;
import mobi.square.console.Command;
import mobi.sr.game.SRGame;
import mobi.sr.game.screens.GarageScreen;

/* JADX INFO: loaded from: classes3.dex */
public class Garage extends Command {
    @Override // mobi.square.console.Command
    public String getName() {
        return "garage";
    }

    @Override // mobi.square.console.Command
    public void execute(List<String> args) {
        SRGame.getInstance().loadScreen(new GarageScreen(SRGame.getInstance()));
    }

    @Override // mobi.square.console.Command
    public String getHelp() {
        return null;
    }
}
