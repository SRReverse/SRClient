package mobi.sr.game.car.render;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.ExtendedBatch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.Disposable;
import mobi.square.graphics.GLUtils;
import mobi.sr.game.SRGame;
import mobi.sr.game.car.physics.CarStaticData;
import mobi.sr.game.res.AssetCache;

/* JADX INFO: loaded from: classes3.dex */
public class WheelSpriteFactory implements Disposable {
    private static OrthographicCamera CAMERA;
    private int SIZE;
    AssetCache.Asset<Texture> assetSpriteDisk;
    AssetCache.Asset<Texture> assetSpriteDiskBlur;
    AssetCache.Asset<Texture> assetSpriteDiskLight;
    AssetCache.Asset<Texture> assetSpriteDiskLightBlur;
    AssetCache.Asset<Texture> assetSpriteDiskShadow;
    AssetCache.Asset<Texture> assetSpriteDiskShadowBlur;
    AssetCache.Asset<Texture> assetSpriteOuterShadow;
    AssetCache.Asset<Texture> assetSpriteTires;
    AssetCache.Asset<Texture> assetSpriteTiresBlur;
    AssetCache.Asset<Texture> assetSpriteTiresSmoke;
    private final Color circle;
    private Sprite compiledBlurWheel;
    private Sprite compiledNoTiresWheel;
    private Sprite compiledWheel;
    private Sprite spriteTiresSmoke;
    private FrameBuffer wheelBuffer;
    static final Matrix4 PROJECTION = new Matrix4();
    static final Matrix4 TRANSFORM = new Matrix4();

    public WheelSpriteFactory() {
        this.circle = new Color();
        this.SIZE = 200;
        init();
    }

    public WheelSpriteFactory(CarDrawable.CarDrawableDefinition definition) {
        this.circle = new Color();
        this.SIZE = 200;
        this.SIZE = (int) (definition.width * 0.3f);
        init();
    }

    private void init() {
        int width = this.SIZE * 3;
        int height = this.SIZE;
        CAMERA = new OrthographicCamera(width, height);
        CAMERA.position.set(width * 0.5f, height * 0.5f, 0.0f);
        CAMERA.update();
        try {
            this.wheelBuffer = SRGame.getInstance().newFrameBuffer(Pixmap.Format.RGBA8888, width, height);
        } catch (Exception e) {
            e.printStackTrace();
            this.wheelBuffer = null;
        }
    }

    public void createSprites(ExtendedBatch batch, CarStaticData.WheelStaticData wheel, String diskImage, String tiresImage, boolean painted, Color color) {
        float radius = wheel.diskSize;
        float totalRadius = wheel.totalWheelRadius;
        boolean isTires = wheel.isTires;
        createSprites(batch, radius, totalRadius, isTires, diskImage, tiresImage, painted, color);
    }

    public void createSprites(ExtendedBatch batch, float radius, float totalRadius, boolean isTires, String diskImage, String tiresImage, boolean painted, Color color) {
        if (this.wheelBuffer != null) {
            loadAssets(diskImage, tiresImage);
            if (this.assetSpriteTiresSmoke != null) {
                this.spriteTiresSmoke = new Sprite(this.assetSpriteTiresSmoke.getAsset());
                this.spriteTiresSmoke.setSize(2.0f * totalRadius, 2.0f * totalRadius);
                this.spriteTiresSmoke.setOriginCenter();
            }
            Sprite spriteTires = this.assetSpriteTires != null ? new Sprite(this.assetSpriteTires.getAsset()) : null;
            Sprite spriteTiresBlur = this.assetSpriteTiresBlur != null ? new Sprite(this.assetSpriteTiresBlur.getAsset()) : null;
            Sprite spriteDisk = this.assetSpriteDisk != null ? new Sprite(this.assetSpriteDisk.getAsset()) : null;
            Sprite spriteDiskLight = this.assetSpriteDiskLight != null ? new Sprite(this.assetSpriteDiskLight.getAsset()) : null;
            Sprite spriteDiskShadow = this.assetSpriteDiskShadow != null ? new Sprite(this.assetSpriteDiskShadow.getAsset()) : null;
            Sprite spriteDiskBlur = this.assetSpriteDiskBlur != null ? new Sprite(this.assetSpriteDiskBlur.getAsset()) : null;
            Sprite spriteDiskLightBlur = this.assetSpriteDiskLightBlur != null ? new Sprite(this.assetSpriteDiskLightBlur.getAsset()) : null;
            Sprite spriteDiskShadowBlur = this.assetSpriteDiskShadowBlur != null ? new Sprite(this.assetSpriteDiskShadowBlur.getAsset()) : null;
            Sprite spriteOuterShadow = this.assetSpriteOuterShadow != null ? new Sprite(this.assetSpriteOuterShadow.getAsset()) : null;
            if (batch.isDrawing()) {
                batch.end();
            }
            PROJECTION.set(batch.getProjectionMatrix());
            TRANSFORM.set(batch.getTransformMatrix());
            batch.setProjectionMatrix(CAMERA.projection);
            batch.setTransformMatrix(CAMERA.view);
            this.compiledWheel = compileSprite(batch, isTires ? spriteTires : null, spriteOuterShadow, spriteDisk, spriteDiskLight, spriteDiskShadow, totalRadius, radius, painted, color, 1.0f, 0.0f);
            this.compiledBlurWheel = compileSprite(batch, isTires ? spriteTiresBlur : null, spriteOuterShadow, spriteDiskBlur, spriteDiskLightBlur, spriteDiskShadowBlur, totalRadius, radius, painted, color, 1.0f, this.SIZE);
            this.compiledNoTiresWheel = compileSprite(batch, null, null, spriteDisk, spriteDiskLight, spriteDiskShadow, radius, radius, painted, color, 1.0f, this.SIZE * 2);
            batch.setProjectionMatrix(PROJECTION);
            batch.setTransformMatrix(TRANSFORM);
            batch.begin();
        }
    }

    private Sprite compileSprite(ExtendedBatch batch, Sprite spriteTires, Sprite spriteOuterShadow, Sprite spriteDisk, Sprite spriteDiskLight, Sprite spriteDiskShadow, float totalRadius, float radius, boolean painted, Color color, float scale, float offset) {
        float aspect = (this.SIZE * 0.5f) / totalRadius;
        float centerPosition = (totalRadius - radius) * aspect;
        float diskSize = radius * aspect * 2.0f;
        float tiresSize = totalRadius * aspect * 2.0f;
        float shadowCenterPosition = (totalRadius - (0.005f + radius)) * aspect;
        float shadowSize = (0.005f + radius) * aspect * 2.0f;
        SRGame.getInstance().getFboManager().begin(this.wheelBuffer);
        batch.begin();
        if (offset == 0.0f) {
            GLUtils.glClear();
        }
        batch.pushBlendFunc();
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA, 1);
        if (spriteTires != null) {
            ShaderProgram lastShader = batch.getShader();
            ShaderProgram shader = SRGame.getInstance().getShaderTires();
            float df = radius / totalRadius;
            this.circle.r = (spriteTires.getU() + spriteTires.getU2()) * 0.5f;
            this.circle.g = (spriteTires.getV() + spriteTires.getV2()) * 0.5f;
            this.circle.b = Math.abs(spriteTires.getU() - spriteTires.getU2()) * 0.5f * df;
            this.circle.a = Math.abs(spriteTires.getV() - spriteTires.getV2()) * 0.5f * df;
            batch.setShader(shader);
            shader.setUniformf("u_circle".intern(), this.circle);
            spriteTires.setPosition(offset, 0.0f);
            spriteTires.setSize(tiresSize, tiresSize);
            spriteTires.setOriginCenter();
            spriteTires.draw(batch);
            batch.setShader(lastShader);
        }
        if (spriteDisk != null) {
            spriteDisk.setPosition(centerPosition + offset, centerPosition);
            spriteDisk.setSize(diskSize, diskSize);
            spriteDisk.setOriginCenter();
            if (painted) {
                spriteDisk.setColor(color);
                spriteDisk.draw(batch);
            } else {
                spriteDisk.setColor(Color.LIGHT_GRAY);
                spriteDisk.draw(batch);
            }
        }
        if (spriteDiskShadow != null) {
            spriteDiskShadow.setPosition(centerPosition + offset, centerPosition);
            spriteDiskShadow.setSize(diskSize, diskSize);
            spriteDiskShadow.setOriginCenter();
            spriteDiskShadow.draw(batch);
        }
        if (spriteDiskLight != null) {
            spriteDiskLight.setPosition(centerPosition + offset, centerPosition);
            spriteDiskLight.setSize(diskSize, diskSize);
            spriteDiskLight.setOriginCenter();
            spriteDiskLight.draw(batch);
        }
        if (spriteOuterShadow != null) {
            spriteOuterShadow.setPosition(shadowCenterPosition + offset, shadowCenterPosition);
            spriteOuterShadow.setSize(shadowSize, shadowSize);
            spriteOuterShadow.setOriginCenter();
            spriteOuterShadow.draw(batch);
        }
        batch.popBlendFunc();
        batch.end();
        SRGame.getInstance().getFboManager().end();
        Sprite compiledWheel = new Sprite(this.wheelBuffer.getColorBufferTexture(), (int) offset, 0, this.SIZE, this.SIZE);
        compiledWheel.setSize(2.0f * totalRadius * scale, 2.0f * totalRadius * scale);
        compiledWheel.setOriginCenter();
        return compiledWheel;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        if (this.wheelBuffer != null) {
            SRGame.getInstance().disposeFrameBuffer(this.wheelBuffer);
            this.wheelBuffer = null;
        }
        freeAll();
    }

    private void loadAssets(String diskImage, String tiresImage) {
        AssetCache cache = SRGame.getInstance().getAssetCache();
        String layerName = "images/wheels/" + diskImage;
        String assetSpriteTiresPath = "images/wheels/".intern() + tiresImage + ".png".intern();
        String assetSpriteTiresBlurPath = "images/wheels/".intern() + tiresImage + "_blur.png".intern();
        String assetSpriteOuterShadowPath = "images/wheels/outer_disk_shadow.png".intern();
        String assetSpriteDiskPath = layerName + ".png";
        String assetSpriteDiskLightPath = layerName + "_light.png".intern();
        String assetSpriteDiskShadowPath = layerName + "_shadow.png".intern();
        String assetSpriteDiskBlurPath = layerName + "_blur.png".intern();
        String assetSpriteDiskLightBlurPath = layerName + "_light_blur.png".intern();
        String assetSpriteDiskShadowBlurPath = layerName + "_shadow_blur.png".intern();
        if (checkFile(assetSpriteTiresPath)) {
            this.assetSpriteTires = AssetCache.reloadSync(cache, this.assetSpriteTires, assetSpriteTiresPath, Texture.class);
        }
        if (checkFile(assetSpriteTiresBlurPath)) {
            this.assetSpriteTiresBlur = AssetCache.reloadSync(cache, this.assetSpriteTiresBlur, assetSpriteTiresBlurPath, Texture.class);
        }
        if (checkFile("images/wheels/tires_smoke.png")) {
            this.assetSpriteTiresSmoke = AssetCache.reloadSync(cache, this.assetSpriteTiresSmoke, "images/wheels/tires_smoke.png", Texture.class);
        }
        if (checkFile(assetSpriteOuterShadowPath)) {
            this.assetSpriteOuterShadow = AssetCache.reloadSync(cache, this.assetSpriteOuterShadow, assetSpriteOuterShadowPath, Texture.class);
        }
        if (checkFile(assetSpriteDiskPath)) {
            this.assetSpriteDisk = AssetCache.reloadSync(cache, this.assetSpriteDisk, assetSpriteDiskPath, Texture.class);
        }
        if (checkFile(assetSpriteDiskLightPath)) {
            this.assetSpriteDiskLight = AssetCache.reloadSync(cache, this.assetSpriteDiskLight, assetSpriteDiskLightPath, Texture.class);
        }
        if (checkFile(assetSpriteDiskShadowPath)) {
            this.assetSpriteDiskShadow = AssetCache.reloadSync(cache, this.assetSpriteDiskShadow, assetSpriteDiskShadowPath, Texture.class);
        }
        if (checkFile(assetSpriteDiskBlurPath)) {
            this.assetSpriteDiskBlur = AssetCache.reloadSync(cache, this.assetSpriteDiskBlur, assetSpriteDiskBlurPath, Texture.class);
        }
        if (checkFile(assetSpriteDiskLightBlurPath)) {
            this.assetSpriteDiskLightBlur = AssetCache.reloadSync(cache, this.assetSpriteDiskLightBlur, assetSpriteDiskLightBlurPath, Texture.class);
        }
        if (checkFile(assetSpriteDiskShadowBlurPath)) {
            this.assetSpriteDiskShadowBlur = AssetCache.reloadSync(cache, this.assetSpriteDiskShadowBlur, assetSpriteDiskShadowBlurPath, Texture.class);
        }
    }

    private void freeAll() {
        AssetCache cache = SRGame.getInstance().getAssetCache();
        if (this.assetSpriteTires != null) {
            cache.free(this.assetSpriteTires);
            this.assetSpriteTires = null;
        }
        if (this.assetSpriteTiresBlur != null) {
            cache.free(this.assetSpriteTiresBlur);
            this.assetSpriteTiresBlur = null;
        }
        if (this.assetSpriteTiresSmoke != null) {
            cache.free(this.assetSpriteTiresSmoke);
            this.assetSpriteTiresSmoke = null;
        }
        if (this.assetSpriteOuterShadow != null) {
            cache.free(this.assetSpriteOuterShadow);
            this.assetSpriteOuterShadow = null;
        }
        if (this.assetSpriteDisk != null) {
            cache.free(this.assetSpriteDisk);
            this.assetSpriteDisk = null;
        }
        if (this.assetSpriteDiskLight != null) {
            cache.free(this.assetSpriteDiskLight);
            this.assetSpriteDiskLight = null;
        }
        if (this.assetSpriteDiskShadow != null) {
            cache.free(this.assetSpriteDiskShadow);
            this.assetSpriteDiskShadow = null;
        }
        if (this.assetSpriteDiskBlur != null) {
            cache.free(this.assetSpriteDiskBlur);
            this.assetSpriteDiskBlur = null;
        }
        if (this.assetSpriteDiskLightBlur != null) {
            cache.free(this.assetSpriteDiskLightBlur);
            this.assetSpriteDiskLightBlur = null;
        }
        if (this.assetSpriteDiskShadowBlur != null) {
            cache.free(this.assetSpriteDiskShadowBlur);
            this.assetSpriteDiskShadowBlur = null;
        }
    }

    private boolean checkFile(String fileName) {
        return SRGame.getInstance().resolve(fileName).exists();
    }

    public Sprite getCompiledWheel() {
        return this.compiledWheel;
    }

    public Sprite getCompiledBlurWheel() {
        return this.compiledBlurWheel;
    }

    public Sprite getCompiledNoTiresWheel() {
        return this.compiledNoTiresWheel;
    }

    public Sprite getSpriteTiresSmoke() {
        return this.spriteTiresSmoke;
    }
}
