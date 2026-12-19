package mobi.sr.game.console.commands;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import java.util.List;
import mobi.square.console.Command;
import mobi.sr.game.SRConfig;

/* JADX INFO: loaded from: classes3.dex */
public class DeleteAssetExt extends Command {
    @Override // mobi.square.console.Command
    public String getName() {
        return "dae";
    }

    @Override // mobi.square.console.Command
    public void execute(List<String> args) {
        FileHandle handle = Gdx.files.local(SRConfig.ASSET_EXT_DIR);
        if (handle.exists()) {
            if (handle.isDirectory()) {
                handle.deleteDirectory();
            } else {
                handle.delete();
            }
        }
    }
}
