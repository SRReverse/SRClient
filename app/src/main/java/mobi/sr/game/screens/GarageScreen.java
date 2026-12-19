package mobi.sr.game.screens;

import com.badlogic.gdx.assets.loaders.TextureLoader;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import java.util.List;
import mobi.square.res.Resource;
import mobi.sr.game.SRGame;
import mobi.sr.game.audio.sound.SRSound;
import mobi.sr.game.ground.GarageGround;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.stages.GarageStage;
import mobi.sr.game.stages.SRStageBase;
import mobi.sr.game.statistics.Statistics;
import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes3.dex */
public class GarageScreen extends SRScreenBase {
    private GarageStage stage;
    private TimesOfDay timesOfDay;

    public GarageScreen(SRGame parent) {
        super(parent);
        this.timesOfDay = SRGame.getInstance().getUser().getWorld().getCurrentDayState();
        TextureLoader.TextureParameter parameter = new TextureLoader.TextureParameter();
        parameter.minFilter = Texture.TextureFilter.Nearest;
        parameter.magFilter = Texture.TextureFilter.Nearest;
        List<String> list = GarageGround.getTextures(this.timesOfDay);
        for (String texture : list) {
            addRequiredAsset(Resource.newAsset(texture, Texture.class, parameter));
        }
        addRequiredAsset(Resource.newAsset("atlas/GarageEffects.pack", TextureAtlas.class));
        addRequiredAsset(Resource.newAsset("atlas/Garage.pack", TextureAtlas.class));
        addRequiredAsset(Resource.newAsset("atlas/Quest.pack", TextureAtlas.class));
        addRequiredAsset(Resource.newAsset("images/engine_bg.jpg", Texture.class));
        addRequiredAsset(Resource.newAsset(SRSounds.BUY, SRSound.class));
        addRequiredAsset(Resource.newAsset(SRSounds.UPGRADE_ENGINE, SRSound.class));
        addRequiredAsset(Resource.newAsset(SRSounds.SELECT_TUNE, SRSound.class));
        addRequiredAsset(Resource.newAsset(SRSounds.READ_MAIL, SRSound.class));
        addRequiredAsset(Resource.newAsset(SRSounds.QUEST_FINISH, SRSound.class));
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public void init() {
        super.init();
        this.stage = new GarageStage(this, this.timesOfDay);
        Statistics.garageScreen();
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public SRStageBase getStage() {
        return this.stage;
    }

    public static class LoadGarageScreenCommand extends LoadScreenCommand {
        public LoadGarageScreenCommand(SRGame game) {
            super(game);
        }

        @Override // mobi.sr.game.screens.LoadScreenCommand, mobi.sr.game.screens.ILoadScreenCommand
        public void load() {
            SRGame.getInstance().loadScreen(new GarageScreen(getGame()));
        }
    }
}
