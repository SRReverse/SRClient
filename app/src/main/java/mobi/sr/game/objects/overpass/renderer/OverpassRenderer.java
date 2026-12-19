package mobi.sr.game.objects.overpass.renderer;

import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import mobi.sr.game.SRGame;
import mobi.sr.game.objects.GroundObjectRendererBase;
import mobi.sr.game.objects.overpass.physics.IOverpass;
import mobi.sr.game.res.SRAtlasNames;

/* JADX INFO: loaded from: classes3.dex */
public class OverpassRenderer extends GroundObjectRendererBase {
    private static final float HEIGHT = 0.78f;
    private static final float ROLLER_HEIGHT = 0.13f;
    private static final float ROLLER_WIDTH = 1.5f;
    private static final float WIDTH = 7.5f;
    private Sprite back;
    private Sprite front;
    private Sprite rollerBack;
    private Sprite rollerFront;

    public OverpassRenderer(IOverpass physics) {
        TextureAtlas atlas = SRGame.getInstance().getAtlas(SRAtlasNames.DYNO);
        this.back = atlas.createSprite("overpass_back");
        this.front = atlas.createSprite("overpass_front");
        this.rollerBack = atlas.createSprite("overpass_roller", 1);
        this.rollerFront = atlas.createSprite("overpass_roller", 1);
        this.back.setSize(WIDTH, HEIGHT);
        this.back.setPosition(physics.getPosition().x - 5.0f, physics.getPosition().y - 0.55f);
        this.front.setSize(WIDTH, HEIGHT);
        this.front.setPosition(physics.getPosition().x - 5.0f, physics.getPosition().y - 0.55f);
        this.rollerBack.setSize(ROLLER_WIDTH, ROLLER_HEIGHT);
        this.rollerBack.setPosition((physics.getPosition().x + physics.getRearX()) - 0.75f, physics.getPosition().y);
        this.rollerFront.setSize(ROLLER_WIDTH, ROLLER_HEIGHT);
        this.rollerFront.setPosition((physics.getPosition().x + physics.getFrontX()) - 0.75f, physics.getPosition().y);
    }

    @Override // mobi.sr.game.objects.GroundObjectRendererBase
    public boolean update(float delta) {
        return false;
    }

    @Override // mobi.sr.game.objects.GroundObjectRendererBase
    public void drawBack(PolygonBatch batch) {
        this.back.draw(batch);
        this.rollerBack.draw(batch);
        this.rollerFront.draw(batch);
    }

    @Override // mobi.sr.game.objects.GroundObjectRendererBase
    public void drawFront(PolygonBatch batch) {
        this.front.draw(batch);
    }
}
