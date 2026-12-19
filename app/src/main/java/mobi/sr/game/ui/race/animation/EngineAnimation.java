package mobi.sr.game.ui.race.animation;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import mobi.sr.game.graphics.SpriteAnimation;
import mobi.sr.game.ui.UIUtils;
import mobi.sr.game.ui.base.AnimationWidget;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public abstract class EngineAnimation extends Container implements UIUtils.Playable {
    public abstract float getAnimationDuration();

    public abstract boolean isFinished();

    public Image addImage(TextureAtlas atlas, String name) {
        Image image = newImage(atlas, name);
        addActor(image);
        return image;
    }

    public AnimationWidget addAnimation(TextureAtlas atlas, float duration, String name) {
        AnimationWidget animationWidget = newAnimation(atlas, duration, name);
        addActor(animationWidget);
        return animationWidget;
    }

    public static Image newImage(TextureAtlas atlas, String name) {
        Image image = new Image();
        image.setSprite(atlas.createSprite(name));
        image.setFillParent(true);
        return image;
    }

    public static AnimationWidget newAnimation(TextureAtlas atlas, float duration, String name) {
        AnimationWidget animationWidget = new AnimationWidget(new SpriteAnimation(duration, atlas.createSprites(name)));
        animationWidget.setFillParent(true);
        return animationWidget;
    }
}
