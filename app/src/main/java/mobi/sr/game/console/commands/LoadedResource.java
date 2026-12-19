package mobi.sr.game.console.commands;

import com.badlogic.gdx.utils.Array;
import java.util.List;
import mobi.square.console.Command;
import mobi.sr.game.SRGame;

/* JADX INFO: loaded from: classes3.dex */
public class LoadedResource extends Command {
    @Override // mobi.square.console.Command
    public String getName() {
        return "loadedResource";
    }

    @Override // mobi.square.console.Command
    public void execute(List<String> args) {
        Array<String> assetNames = SRGame.getInstance().getResource().getAssetNames();
        for (String assetName : assetNames) {
            System.out.println(assetName);
        }
    }

    @Override // mobi.square.console.Command
    public String getHelp() {
        return null;
    }
}
