package mobi.sr.game.ui.base;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.utils.Scaling;

/* JADX INFO: loaded from: classes3.dex */
public class Dash extends Image {
    public Dash(TextureAtlas atlas) {
        super(atlas.findRegion("dash"));
        setScaling(Scaling.stretchX);
    }

    public static Dash newInstance(TextureAtlas atlas) {
        Dash instance = new Dash(atlas);
        return instance;
    }
}
