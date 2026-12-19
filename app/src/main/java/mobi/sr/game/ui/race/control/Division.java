package mobi.sr.game.ui.race.control;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRAtlasNames;
import mobi.sr.game.ui.EffectImage;
import mobi.sr.game.ui.EffectImageType;

/* JADX INFO: loaded from: classes3.dex */
public class Division extends EffectImage {
    private Division(DivisionSize size, DivisionColor color) {
        if (size == null) {
            throw new IllegalArgumentException("size cannot be null");
        }
        if (color == null) {
            throw new IllegalArgumentException("color cannot be null");
        }
        TextureAtlas atlasRace = SRGame.getInstance().getAtlas(SRAtlasNames.RACE);
        if (size == DivisionSize.NORMAL) {
            if (color == DivisionColor.WHITE) {
                setDrawable(new TextureRegionDrawable(atlasRace.findRegion("control_panel_division_white")));
            } else if (color == DivisionColor.RED) {
                setDrawable(new TextureRegionDrawable(atlasRace.findRegion("control_panel_division_red")));
            }
        } else if (size == DivisionSize.SMALL) {
            if (color == DivisionColor.WHITE) {
                setDrawable(new TextureRegionDrawable(atlasRace.findRegion("control_panel_division_small_white")));
            } else if (color == DivisionColor.RED) {
                setDrawable(new TextureRegionDrawable(atlasRace.findRegion("control_panel_division_small_red")));
            }
        }
        setEffectType(EffectImageType.SCREEN);
        pack();
    }

    public static Division newInstance(DivisionSize size, DivisionColor color) {
        Division instance = new Division(size, color);
        return instance;
    }
}
