package mobi.sr.game.screens;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import java.util.List;
import mobi.square.res.Resource;
import mobi.sr.game.SRGame;
import mobi.sr.game.audio.sound.SRSound;
import mobi.sr.game.ground.GarageGround;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.stages.PaintStage;
import mobi.sr.game.stages.SRStageBase;
import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes3.dex */
public class PaintScreen extends SRScreenBase {
    private int carColorShopIndex;
    private int decalColorShopIndex;
    private int decalShopIndex;
    private int diskColorShopIndex;
    private boolean isFirstStart;
    private PaintStage stage;
    private TimesOfDay timesOfDay;
    private int tintColorShopIndex;

    public PaintScreen(SRGame parent) {
        this(parent, 1, 2, 3, 1, 4);
    }

    public PaintScreen(SRGame parent, int carColorShopIndex, int diskColorShopIndex, int tintColorShopIndex, int decalShopIndex, int decalColorShopIndex) {
        super(parent);
        this.timesOfDay = TimesOfDay.DAY;
        List<String> list = GarageGround.getTextures(this.timesOfDay);
        for (String texture : list) {
            addRequiredAsset(Resource.newAsset(texture, Texture.class));
        }
        addRequiredAsset(Resource.newAsset("atlas/Paint.pack", TextureAtlas.class));
        addRequiredAsset(Resource.newAsset("atlas/DecalIcons.pack", TextureAtlas.class));
        addRequiredAsset(Resource.newAsset(SRSounds.PAINT, SRSound.class));
        addRequiredAsset(Resource.newAsset(SRSounds.BUY, SRSound.class));
        this.carColorShopIndex = carColorShopIndex;
        this.diskColorShopIndex = diskColorShopIndex;
        this.tintColorShopIndex = tintColorShopIndex;
        this.decalShopIndex = decalShopIndex;
        this.decalColorShopIndex = decalColorShopIndex;
        this.isFirstStart = false;
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public void init() {
        super.init();
        this.stage = new PaintStage(this, this.timesOfDay, this.carColorShopIndex, this.diskColorShopIndex, this.tintColorShopIndex, this.decalShopIndex, this.decalColorShopIndex, this.isFirstStart);
    }

    @Override // mobi.sr.game.screens.SRScreenBase, mobi.square.lifecycle.ScreenBase
    public SRStageBase getStage() {
        return this.stage;
    }

    public boolean isFirstStart() {
        return this.isFirstStart;
    }

    public void setFirstStart(boolean isFirstStart) {
        this.isFirstStart = isFirstStart;
    }
}
