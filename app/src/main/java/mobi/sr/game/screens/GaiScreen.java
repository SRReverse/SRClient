package mobi.sr.game.screens;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import java.util.List;
import mobi.square.res.Resource;
import mobi.sr.game.SRGame;
import mobi.sr.game.audio.sound.SRSound;
import mobi.sr.game.ground.GarageGround;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.stages.GaiStage;
import mobi.sr.game.stages.SRStageBase;
import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes3.dex */
public class GaiScreen extends SRScreenBase {
    private GaiStage stage;
    private TimesOfDay timesOfDay;

    public GaiScreen(SRGame parent) {
        super(parent);
        this.timesOfDay = SRGame.getInstance().getUser().getWorld().getCurrentDayState();
        List<String> list = GarageGround.getTextures(this.timesOfDay);
        for (String texture : list) {
            addRequiredAsset(Resource.newAsset(texture, Texture.class));
        }
        addRequiredAsset(Resource.newAsset("atlas/Gai.pack", TextureAtlas.class));
        addRequiredAsset(Resource.newAsset(SRSounds.BUY, SRSound.class));
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public void init() {
        super.init();
        this.stage = new GaiStage(this, this.timesOfDay);
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public SRStageBase getStage() {
        return this.stage;
    }
}
