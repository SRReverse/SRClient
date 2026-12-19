package mobi.sr.game.screens;

import com.badlogic.gdx.assets.loaders.TextureLoader;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import java.util.List;
import mobi.square.res.Resource;
import mobi.sr.game.SRGame;
import mobi.sr.game.ground.GarageGround;
import mobi.sr.game.res.SRAtlasNames;
import mobi.sr.game.stages.DynoStage;
import mobi.sr.game.stages.SRStageBase;
import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes3.dex */
public class DynoScreen extends SRScreenBase {
    private final LoadScreenCommand next;
    private DynoStage stage;

    public DynoScreen(SRGame parent, LoadScreenCommand next) {
        super(parent);
        this.next = next;
        TimesOfDay timesOfDay = SRGame.getInstance().getUser().getWorld().getCurrentDayState();
        TextureLoader.TextureParameter parameter = new TextureLoader.TextureParameter();
        parameter.minFilter = Texture.TextureFilter.Nearest;
        parameter.magFilter = Texture.TextureFilter.Nearest;
        List<String> list = GarageGround.getTextures(timesOfDay);
        for (String texture : list) {
            addRequiredAsset(Resource.newAsset(texture, Texture.class, parameter));
        }
        addRequiredAsset(Resource.newAsset(SRAtlasNames.DYNO, TextureAtlas.class));
        addRequiredAsset(Resource.newAsset(SRAtlasNames.RACE, TextureAtlas.class));
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public void init() {
        super.init();
        this.stage = new DynoStage(this, this.next);
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public SRStageBase getStage() {
        return this.stage;
    }

    public static class LoadDynoScreenCommand extends LoadScreenCommand {
        public LoadDynoScreenCommand(SRGame game) {
            super(game);
        }

        @Override // mobi.sr.game.screens.LoadScreenCommand, mobi.sr.game.screens.ILoadScreenCommand
        public void load() {
            GarageScreen.LoadGarageScreenCommand command = new GarageScreen.LoadGarageScreenCommand(getGame());
            DynoScreen screen = new DynoScreen(getGame(), command);
            SRGame.getInstance().loadScreen(screen);
        }
    }
}
