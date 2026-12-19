package mobi.sr.game.ui.race.animation;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;

/* JADX INFO: loaded from: classes.dex */
@Deprecated
public class LoseAnimationContainer extends EngineAnimationContainer {
    public LoseAnimationContainer(TextureAtlas atlas) {
        super(new LoseAnimation(atlas));
    }
}
