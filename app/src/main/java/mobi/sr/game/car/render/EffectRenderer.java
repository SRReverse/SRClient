package mobi.sr.game.car.render;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import java.util.List;
import java.util.Random;
import mobi.square.graphics.GLUtils;
import mobi.sr.game.SRGame;
import mobi.sr.game.car.effects.CarEffectData;

/* JADX INFO: loaded from: classes3.dex */
public class EffectRenderer implements Disposable {
    private Color color;
    private Sprite engineSmoke;
    private Sprite pointSmoke;
    private Random random;
    private Array<Sprite> sparks;
    private Sprite wheelDirt;
    private Sprite wheelDust;
    private Sprite wheelSmoke;
    private Sprite wheelSnow;

    public EffectRenderer() {
        this.wheelSmoke = null;
        this.wheelDirt = null;
        this.wheelSnow = null;
        this.sparks = null;
        this.pointSmoke = null;
        this.wheelDust = null;
        this.engineSmoke = null;
        TextureAtlas atlas = SRGame.getInstance().getAtlasEffects();
        this.wheelSmoke = atlas.createSprite("wheel_smoke2");
        this.wheelDirt = atlas.createSprite("dirt");
        this.wheelSnow = atlas.createSprite("snow");
        this.sparks = atlas.createSprites("sparks");
        this.pointSmoke = atlas.createSprite("wheel_smoke_gray1");
        this.wheelDust = atlas.createSprite("wheel_smoke_brown1");
        this.engineSmoke = atlas.createSprite("wheel_smoke_gray1");
        for (Sprite sprite : this.sparks) {
            sprite.setSize(1.068f, 0.3f);
        }
        this.random = new Random();
        this.color = new Color(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public void drawBottom(Batch batch, List<CarEffectData> effects) {
        for (CarEffectData effect : effects) {
            if (!effect.isTop()) {
                drawEffect(batch, effect);
            }
        }
    }

    public void drawTop(Batch batch, List<CarEffectData> effects) {
        for (CarEffectData effect : effects) {
            if (effect.isTop()) {
                drawEffect(batch, effect);
            }
        }
    }

    private void drawEffect(Batch batch, CarEffectData effect) {
        if (effect != null && effect.getType() != null && SRGame.getInstance().isEffects()) {
            switch (effect.getType()) {
                case WHEEL_SMOKE:
                    this.color.set(effect.getSmokeColor());
                    this.color.a = effect.getDensity();
                    this.wheelSmoke.setColor(this.color);
                    this.wheelSmoke.setOrigin(effect.getSize() * 0.5f, effect.getSize() * 0.5f);
                    this.wheelSmoke.setSize(effect.getSize(), effect.getSize());
                    this.wheelSmoke.setPosition(effect.getPosition().x - (effect.getSize() * 0.5f), effect.getPosition().y - (effect.getSize() * 0.5f));
                    this.wheelSmoke.setRotation(effect.getRotation() * 57.295776f);
                    this.wheelSmoke.draw(batch);
                    break;
                case WHEEL_DIRT:
                    this.wheelDirt.setOrigin(effect.getSize() * 0.5f, effect.getSize() * 0.5f);
                    this.wheelDirt.setSize(effect.getSize() * 1.8f, effect.getSize() * 1.8f);
                    this.wheelDirt.setPosition(effect.getPosition().x - (effect.getSize() * 0.5f), effect.getPosition().y - (effect.getSize() * 0.5f));
                    this.wheelDirt.rotate(this.wheelDirt.getRotation());
                    this.wheelDirt.draw(batch);
                    break;
                case WHEEL_SNOW:
                    this.wheelSnow.setOrigin(effect.getSize() * 0.5f, effect.getSize() * 0.5f);
                    this.wheelSnow.setSize(effect.getSize() * 1.8f, effect.getSize() * 1.8f);
                    this.wheelSnow.setPosition(effect.getPosition().x - (effect.getSize() * 0.5f), effect.getPosition().y - (effect.getSize() * 0.5f));
                    this.wheelSnow.rotate(this.wheelSnow.getRotation());
                    this.wheelSnow.draw(batch);
                    break;
                case WHEEL_DUST:
                    this.wheelDust.setOrigin(effect.getSize() * 0.5f, effect.getSize() * 0.5f);
                    this.wheelDust.setSize(effect.getSize(), effect.getSize());
                    this.wheelDust.setPosition(effect.getPosition().x - (effect.getSize() * 0.5f), effect.getPosition().y - (effect.getSize() * 0.5f));
                    this.wheelDust.setRotation(effect.getRotation() * 57.295776f);
                    this.wheelDust.setColor(GLUtils.getAlphaColor(effect.getDensity()));
                    this.wheelDust.draw(batch);
                    break;
                case ENGINE_SMOKE:
                    this.engineSmoke.setOrigin(effect.getSize() * 0.5f, effect.getSize() * 0.5f);
                    this.engineSmoke.setSize(effect.getSize(), effect.getSize());
                    this.engineSmoke.setPosition(effect.getPosition().x - (effect.getSize() * 0.5f), effect.getPosition().y - (effect.getSize() * 0.5f));
                    this.engineSmoke.setRotation(effect.getRotation() * 57.295776f);
                    this.engineSmoke.setColor(GLUtils.getAlphaColor(effect.getDensity()));
                    this.engineSmoke.draw(batch);
                    break;
                case SPARK:
                    Sprite sprite = this.sparks.get(this.random.nextInt(this.sparks.size));
                    sprite.setRotation(effect.getRotation());
                    sprite.setAlpha(this.random.nextFloat());
                    sprite.setPosition(effect.getPosition().x - sprite.getWidth(), effect.getPosition().y);
                    sprite.draw(batch);
                    break;
            }
        }
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
    }
}
