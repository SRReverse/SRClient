package mobi.sr.game.ui.viewer;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BlendFunc;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.EffectImage;
import mobi.sr.game.ui.EffectImageType;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.utils.OneTouchListener;

/* JADX INFO: loaded from: classes.dex */
@Deprecated
public class FlareWidget extends Container {
    private EffectImage[] flares0;
    private EffectImage[] flares1;
    private final Vector2 point0;
    private final Vector2 point1;
    private GarageViewerBase viewer;
    private final Vector2 worldPoint0;
    private final Vector2 worldPoint1;

    @Deprecated
    public FlareWidget(GarageViewerBase viewer) {
        this.viewer = viewer;
        TextureAtlas atlas = SRGame.getInstance().getAtlas("atlas/GarageEffects.pack");
        this.worldPoint0 = new Vector2();
        this.worldPoint0.set(10.9f, 2.1f);
        this.worldPoint1 = new Vector2();
        this.worldPoint1.set(6.75f, 0.1f);
        this.point0 = new Vector2();
        this.point1 = new Vector2();
        this.flares0 = new EffectImage[]{new EffectImage(atlas.findRegion("flare_c0")), new EffectImage(atlas.findRegion("flare_c1")), new EffectImage(atlas.findRegion("flare_c2")), new EffectImage(atlas.findRegion("flare_c3")), new EffectImage(atlas.findRegion("flare_c5"))};
        this.flares1 = new EffectImage[]{new EffectImage(atlas.findRegion("flare_c4")), new EffectImage(atlas.findRegion("flare_c7")), new EffectImage(atlas.findRegion("flare_c8")), new EffectImage(atlas.findRegion("flare_c9")), new EffectImage(atlas.findRegion("flare_c10")), new EffectImage(atlas.findRegion("flare_c11")), new EffectImage(atlas.findRegion("flare_c12")), new EffectImage(atlas.findRegion("flare_c13")), new EffectImage(atlas.findRegion("flare_c14")), new EffectImage(atlas.findRegion("flare_c15"))};
        for (EffectImage image : this.flares0) {
            image.setEffectType(EffectImageType.SCREEN);
            addActor(image);
        }
        for (EffectImage image2 : this.flares1) {
            image2.setEffectType(EffectImageType.SCREEN);
            addActor(image2);
        }
        addListener(new OneTouchListener() { // from class: mobi.sr.game.ui.viewer.FlareWidget.1
            @Override // mobi.sr.game.ui.utils.OneTouchListener
            public boolean touchDown(InputEvent event, float x, float y, int button) {
                return true;
            }

            @Override // mobi.sr.game.ui.utils.OneTouchListener
            public void touchDragged(InputEvent event, float x, float y) {
                if (getButton() == 0) {
                    FlareWidget.this.point0.set(x, y);
                } else if (getButton() == 1) {
                    FlareWidget.this.point1.set(x, y);
                }
            }
        });
    }

    public static FlareWidget newInstance(GarageViewerBase viewer) {
        FlareWidget instance = new FlareWidget(viewer);
        return instance;
    }

    private void updateFlare() {
        this.viewer.worldToActorCoordinates(this.point0, this.worldPoint0);
        this.viewer.worldToActorCoordinates(this.point1, this.worldPoint1);
        float x0 = this.point0.x;
        float y0 = this.point0.y;
        for (int i = 0; i < this.flares0.length; i++) {
            this.flares0[i].setPosition(x0, y0, 1);
        }
        float x1 = this.point1.x;
        float y1 = this.point1.y;
        for (int i2 = 0; i2 < this.flares1.length; i2++) {
            float t = i2 / this.flares1.length;
            float x = x1 + ((x0 - x1) * t);
            float y = y1 + ((y0 - y1) * t);
            this.flares1[i2].setPosition(x, y, 1);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        updateFlare();
        int lastSrcFunc = batch.getBlendSrcFunc();
        int lastDstFunc = batch.getBlendDstFunc();
        batch.setBlendFunction(BlendFunc.SCREEN.srcFunc, BlendFunc.SCREEN.dstFunc);
        super.draw(batch, parentAlpha);
        batch.setBlendFunction(lastSrcFunc, lastDstFunc);
    }
}
