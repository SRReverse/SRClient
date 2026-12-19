package mobi.sr.game.ui.race.animation;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;

/* JADX INFO: loaded from: classes.dex */
@Deprecated
public class WinAnimationContainer extends EngineAnimationContainer {
    public WinAnimationContainer(TextureAtlas atlas) {
        super(new WinAnimation(atlas));
    }
}
