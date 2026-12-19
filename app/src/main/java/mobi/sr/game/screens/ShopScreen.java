package mobi.sr.game.screens;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import java.util.List;
import mobi.square.res.Resource;
import mobi.sr.game.SRGame;
import mobi.sr.game.audio.sound.SRSound;
import mobi.sr.game.ground.GarageGround;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.stages.SRStageBase;
import mobi.sr.game.stages.ShopStage;
import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes3.dex */
public class ShopScreen extends SRScreenBase {
    private boolean isFirstStart;
    private int shopIndex;
    private ShopStage stage;
    private TimesOfDay timesOfDay;

    public ShopScreen(SRGame parent) {
        this(parent, 1);
    }

    public ShopScreen(SRGame parent, int shopIndex) {
        super(parent);
        this.timesOfDay = SRGame.getInstance().getUser().getWorld().getCurrentDayState();
        List<String> list = GarageGround.getTextures(this.timesOfDay);
        for (String texture : list) {
            addRequiredAsset(Resource.newAsset(texture, Texture.class));
        }
        addRequiredAsset(Resource.newAsset("atlas/Shop.pack", TextureAtlas.class));
        addRequiredAsset(Resource.newAsset(SRSounds.BUY, SRSound.class));
        this.shopIndex = shopIndex;
        this.isFirstStart = false;
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public void init() {
        super.init();
        this.stage = new ShopStage(this, this.timesOfDay, this.shopIndex, this.isFirstStart);
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public SRStageBase getStage() {
        return this.stage;
    }

    public int getShopIndex() {
        return this.shopIndex;
    }

    public boolean isFirstStart() {
        return this.isFirstStart;
    }

    public void setFirstStart(boolean isFirstStart) {
        this.isFirstStart = isFirstStart;
    }
}
