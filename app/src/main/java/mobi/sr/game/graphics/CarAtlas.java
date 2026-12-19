package mobi.sr.game.graphics;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectSet;

/* JADX INFO: loaded from: classes3.dex */
public final class CarAtlas extends TextureAtlas {
    private final TextureAtlas atlas;
    private final CarAtlasInfo info;

    public CarAtlas(TextureAtlas atlas, CarAtlasInfo info) {
        if (atlas == null) {
            throw new IllegalArgumentException("atlas cannot be null");
        }
        if (info == null) {
            throw new IllegalArgumentException("info cannot be null");
        }
        this.atlas = atlas;
        this.info = info;
    }

    public TextureAtlas getAtlas() {
        return this.atlas;
    }

    public CarAtlasInfo getInfo() {
        return this.info;
    }

    @Override // com.badlogic.gdx.graphics.g2d.TextureAtlas
    public TextureAtlas.AtlasRegion addRegion(String name, Texture texture, int x, int y, int width, int height) {
        return this.atlas.addRegion(name, texture, x, y, width, height);
    }

    @Override // com.badlogic.gdx.graphics.g2d.TextureAtlas
    public TextureAtlas.AtlasRegion addRegion(String name, TextureRegion textureRegion) {
        return this.atlas.addRegion(name, textureRegion);
    }

    @Override // com.badlogic.gdx.graphics.g2d.TextureAtlas
    public Array<TextureAtlas.AtlasRegion> getRegions() {
        return this.atlas.getRegions();
    }

    @Override // com.badlogic.gdx.graphics.g2d.TextureAtlas
    public TextureAtlas.AtlasRegion findRegion(String name) {
        return this.atlas.findRegion(name);
    }

    @Override // com.badlogic.gdx.graphics.g2d.TextureAtlas
    public TextureAtlas.AtlasRegion findRegion(String name, int index) {
        return this.atlas.findRegion(name, index);
    }

    @Override // com.badlogic.gdx.graphics.g2d.TextureAtlas
    public Array<TextureAtlas.AtlasRegion> findRegions(String name) {
        return this.atlas.findRegions(name);
    }

    @Override // com.badlogic.gdx.graphics.g2d.TextureAtlas
    public Array<Sprite> createSprites() {
        return this.atlas.createSprites();
    }

    @Override // com.badlogic.gdx.graphics.g2d.TextureAtlas
    public Sprite createSprite(String name) {
        return this.atlas.createSprite(name);
    }

    @Override // com.badlogic.gdx.graphics.g2d.TextureAtlas
    public Sprite createSprite(String name, int index) {
        return this.atlas.createSprite(name, index);
    }

    @Override // com.badlogic.gdx.graphics.g2d.TextureAtlas
    public Array<Sprite> createSprites(String name) {
        return this.atlas.createSprites(name);
    }

    @Override // com.badlogic.gdx.graphics.g2d.TextureAtlas
    public NinePatch createPatch(String name) {
        return this.atlas.createPatch(name);
    }

    @Override // com.badlogic.gdx.graphics.g2d.TextureAtlas
    public ObjectSet<Texture> getTextures() {
        return this.atlas.getTextures();
    }

    @Override // com.badlogic.gdx.graphics.g2d.TextureAtlas, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        this.atlas.dispose();
    }

    public static class CarAtlasInfo {
        private float worldWidth = 1.0f;
        private float worldHeight = 1.0f;
        private Vector2 worldOrigin = new Vector2();
        private Vector2 worldMuffler = new Vector2();
        private Vector2 worldRearWheel = new Vector2();
        private Vector2 worldFrontWheel = new Vector2();
        private Vector2 worldHeadlight = new Vector2();
        private Vector2 worldDriver = new Vector2();
        private Vector2 worldHintWeight = new Vector2();
        private Vector2 worldHintHp = new Vector2();
        private Vector2 worldIntercooler = new Vector2();
        private String atlas = null;
        private Array<Vector2> worldBorder = new Array<>();

        public float getWorldWidth() {
            return this.worldWidth;
        }

        public void setWorldWidth(float worldWidth) {
            this.worldWidth = worldWidth;
        }

        public float getWorldHeight() {
            return this.worldHeight;
        }

        public void setWorldHeight(float worldHeight) {
            this.worldHeight = worldHeight;
        }

        public Vector2 getWorldOrigin() {
            return this.worldOrigin;
        }

        public void setWorldOrigin(Vector2 worldOrigin) {
            this.worldOrigin.set(worldOrigin);
        }

        public void setWorldOrigin(float worldOriginX, float worldOriginY) {
            this.worldOrigin.set(worldOriginX, worldOriginY);
        }

        public Vector2 getWorldMuffler() {
            return this.worldMuffler;
        }

        public void setWorldMuffler(Vector2 worldMuffler) {
            this.worldMuffler.set(worldMuffler);
        }

        public void setWorldMuffler(float worldMufflerX, float worldMufflerY) {
            this.worldMuffler.set(worldMufflerX, worldMufflerY);
        }

        public Vector2 getWorldIntercooler() {
            return this.worldIntercooler;
        }

        public void setWorldIntercooler(Vector2 worldIntercooler) {
            this.worldIntercooler.set(worldIntercooler);
        }

        public void setWorldIntercooler(float worldIntercoolerX, float worldIntercoolerY) {
            this.worldIntercooler.set(worldIntercoolerX, worldIntercoolerY);
        }

        public Vector2 getWorldRearWheel() {
            return this.worldRearWheel;
        }

        public void setWorldRearWheel(Vector2 worldRearWheel) {
            this.worldRearWheel.set(worldRearWheel);
        }

        public void setWorldRearWheel(float worldRearWheelX, float worldRearWheelY) {
            this.worldRearWheel.set(worldRearWheelX, worldRearWheelY);
        }

        public Vector2 getWorldFrontWheel() {
            return this.worldFrontWheel;
        }

        public void setWorldFrontWheel(Vector2 worldFrontWheel) {
            this.worldFrontWheel.set(worldFrontWheel);
        }

        public void setWorldFrontWheel(float worldFrontWheelX, float worldFrontWheelY) {
            this.worldFrontWheel.set(worldFrontWheelX, worldFrontWheelY);
        }

        public Vector2 getWorldHeadlight() {
            return this.worldHeadlight;
        }

        public void setWorldHeadlight(Vector2 worldHeadlight) {
            this.worldHeadlight.set(worldHeadlight);
        }

        public void setWorldHeadlight(float worldHeadlightX, float worldHeadlightY) {
            this.worldHeadlight.set(worldHeadlightX, worldHeadlightY);
        }

        public Vector2 getWorldDriver() {
            return this.worldDriver;
        }

        public void setWorldDriver(Vector2 worldDriver) {
            this.worldDriver.set(worldDriver);
        }

        public void setWorldDriver(float worldDriverX, float worldDriverY) {
            this.worldDriver.set(worldDriverX, worldDriverY);
        }

        public Vector2 getWorldHintWeight() {
            return this.worldHintWeight;
        }

        public void setWorldHintWeight(Vector2 worldHintWeight) {
            this.worldHintWeight.set(worldHintWeight);
        }

        public void setWorldHintWeight(float worldHintWeightX, float worldHintWeightY) {
            this.worldHintWeight.set(worldHintWeightX, worldHintWeightY);
        }

        public Vector2 getWorldHintHp() {
            return this.worldHintHp;
        }

        public void setWorldHintHp(Vector2 worldHintHp) {
            this.worldHintHp.set(worldHintHp);
        }

        public void setWorldHintHp(float worldHintHpX, float worldHintHpY) {
            this.worldHintHp.set(worldHintHpX, worldHintHpY);
        }

        public String getAtlas() {
            return this.atlas;
        }

        public void setAtlas(String atlas) {
            this.atlas = atlas;
        }

        public Array<Vector2> getWorldBorder() {
            return this.worldBorder;
        }

        public void setWorldBorder(Array<Vector2> worldBorder) {
            this.worldBorder = worldBorder;
        }
    }
}
