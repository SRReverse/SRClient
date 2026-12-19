package mobi.sr.game.console.commands;

import java.util.List;
import mobi.square.console.Command;
import mobi.sr.game.SRGame;

/* JADX INFO: loaded from: classes3.dex */
public class GetMemoryInfo extends Command {
    @Override // mobi.square.console.Command
    public String getName() {
        return "mi";
    }

    @Override // mobi.square.console.Command
    public void execute(List<String> args) {
        System.out.println(SRGame.getInstance().getPlatformApi().getPlatformSystemApi().getMemoryInfo());
    }
}
