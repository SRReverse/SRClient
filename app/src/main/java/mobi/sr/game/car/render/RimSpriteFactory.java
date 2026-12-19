package mobi.sr.game.car.render;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;
import mobi.square.graphics.GLUtils;
import mobi.sr.game.SRGame;
import mobi.sr.game.car.physics.CarStaticData;
import mobi.sr.game.res.AssetCache;

/* JADX INFO: loaded from: classes3.dex */
public class RimSpriteFactory implements Disposable {
    private static OrthographicCamera CAMERA;
    private int SIZE;
    AssetCache.Asset<Texture> assetA;
    AssetCache.Asset<Texture> assetALigth;
    AssetCache.Asset<Texture> assetAShadow;
    AssetCache.Asset<Texture> assetB;
    AssetCache.Asset<Texture> assetBLigth;
    AssetCache.Asset<Texture> assetBShadow;
    AssetCache.Asset<Texture> assetC;
    AssetCache.Asset<Texture> assetCLigth;
    AssetCache.Asset<Texture> assetCShadow;
    AssetCache.Asset<Texture> assetDiskShadow;
    AssetCache.Asset<Texture> assetTireLight;
    private Sprite compiledRim;
    private Sprite compiledRimNoTires;
    private FrameBuffer wheelBuffer;
    static final Matrix4 PROJECTION = new Matrix4();
    static final Matrix4 TRANSFORM = new Matrix4();

    public RimSpriteFactory() {
        this.SIZE = 200;
        init();
    }

    public RimSpriteFactory(CarDrawable.CarDrawableDefinition definition) {
        this.SIZE = 200;
        this.SIZE = (int) (definition.width * 0.3f);
        init();
    }

    private void init() {
        int width = this.SIZE * 2;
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

    public void createSprites(PolygonBatch batch, CarStaticData.WheelStaticData wheel, boolean front, boolean painted, Color color) {
        float radius = wheel.diskSize;
        float totalRadius = wheel.totalWheelRadius;
        int diskRadius = wheel.diskRadius;
        float rimSize = wheel.rimSize;
        float rimRazval = wheel.razval;
        boolean isTires = wheel.isTires;
        createSprites(batch, radius, totalRadius, diskRadius, rimSize, rimRazval, isTires, front, painted, color);
    }

    public void createSprites(PolygonBatch batch, float radius, float totalRadius, int diskRadius, float rimSize, float rimRazval, boolean isTires, boolean front, boolean painted, Color color) {
        if (this.wheelBuffer == null) {
            freeAll();
            return;
        }
        loadAssets(diskRadius);
        Sprite diskShadow = this.assetDiskShadow != null ? new Sprite(this.assetDiskShadow.getAsset()) : null;
        Sprite a = this.assetA != null ? new Sprite(this.assetA.getAsset()) : null;
        Sprite aLigth = this.assetALigth != null ? new Sprite(this.assetALigth.getAsset()) : null;
        Sprite aShadow = this.assetAShadow != null ? new Sprite(this.assetAShadow.getAsset()) : null;
        Sprite b = this.assetB != null ? new Sprite(this.assetB.getAsset()) : null;
        Sprite bLigth = this.assetBLigth != null ? new Sprite(this.assetBLigth.getAsset()) : null;
        Sprite bShadow = this.assetBShadow != null ? new Sprite(this.assetBShadow.getAsset()) : null;
        Sprite c = this.assetC != null ? new Sprite(this.assetC.getAsset()) : null;
        Sprite cLigth = this.assetCLigth != null ? new Sprite(this.assetCLigth.getAsset()) : null;
        Sprite cShadow = this.assetCShadow != null ? new Sprite(this.assetCShadow.getAsset()) : null;
        Sprite tireLight = this.assetTireLight != null ? new Sprite(this.assetTireLight.getAsset()) : null;
        batch.end();
        PROJECTION.set(batch.getProjectionMatrix());
        TRANSFORM.set(batch.getTransformMatrix());
        batch.setProjectionMatrix(CAMERA.projection);
        batch.setTransformMatrix(CAMERA.view);
        if (!painted) {
            color = Color.WHITE;
        }
        this.compiledRim = compileSprite(batch, diskShadow, tireLight, a, aLigth, aShadow, b, bLigth, bShadow, c, cLigth, cShadow, radius, totalRadius, rimSize, rimRazval, front, isTires, color, 0.0f);
        this.compiledRimNoTires = compileSprite(batch, diskShadow, tireLight, a, aLigth, aShadow, b, bLigth, bShadow, c, cLigth, cShadow, radius, totalRadius, rimSize, rimRazval, front, false, color, this.SIZE);
        batch.setProjectionMatrix(PROJECTION);
        batch.setTransformMatrix(TRANSFORM);
        batch.begin();
    }

    private Sprite compileSprite(PolygonBatch batch, Sprite diskShadow, Sprite tireLight, Sprite a, Sprite aLigth, Sprite aShadow, Sprite b, Sprite bLigth, Sprite bShadow, Sprite c, Sprite cLigth, Sprite cShadow, float radius, float totalRadius, float totalRimSize, float razval, boolean front, boolean tiresInstalled, Color color, float offset) {
        float aspect = (this.SIZE * 0.5f) / totalRadius;
        float centerPosition = (totalRadius - radius) * aspect;
        float diskSize = radius * aspect * 2.0f;
        float tiresSize = totalRadius * aspect * 2.0f;
        float rimRadius = (radius + totalRimSize) - 0.015f;
        float rimOuterRadius = radius + totalRimSize;
        float rimCenterPosition = (totalRadius - rimOuterRadius) * aspect;
        float rimSize = rimOuterRadius * aspect * 2.0f;
        float razvalX = MathUtils.lerp(0.0f, 0.015f, razval / 0.05f);
        float deltaY = 0.5f - razval;
        float deltaYRim = diskSize * razval;
        float deltaX = 0.5f + (front ? razvalX : -razvalX);
        if (!front) {
            razvalX = -razvalX;
        }
        float deltaXRim = diskSize * razvalX;
        SRGame.getInstance().getFboManager().begin(this.wheelBuffer);
        batch.begin();
        if (offset == 0.0f) {
            GLUtils.glClear();
        }
        batch.pushBlendFunc();
        ShaderProgram lastShader = batch.getShader();
        ShaderProgram shader = SRGame.getInstance().getShaderRims();
        ShaderProgram shadowShader = SRGame.getInstance().getShaderTiresShadow();
        float u_innerRadius = (radius / totalRadius) * 0.5f;
        float u_outerRadius = (rimRadius / totalRadius) * 0.5f;
        Vector2 u_innerPos = new Vector2(0.5f, 0.5f);
        Vector2 u_outerPos = new Vector2(deltaX, deltaY);
        Vector2 u_vecUV = new Vector2();
        Vector2 u_vecUV2 = new Vector2();
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA, 1);
        if (diskShadow != null) {
            batch.setShader(shader);
            u_vecUV.x = diskShadow.getU();
            u_vecUV.y = diskShadow.getV();
            u_vecUV2.x = diskShadow.getU2();
            u_vecUV2.y = diskShadow.getV2();
            shader.setUniformf("u_innerRadius".intern(), 0.0f);
            shader.setUniformf("u_outerRadius".intern(), 0.5f);
            shader.setUniformf("u_innerPos".intern(), u_innerPos);
            shader.setUniformf("u_outerPos".intern(), u_outerPos);
            shader.setUniformf("u_vecUV".intern(), u_vecUV);
            shader.setUniformf("u_vecUV2".intern(), u_vecUV2);
            diskShadow.setPosition(centerPosition + offset, centerPosition + deltaYRim);
            diskShadow.setSize(diskSize, diskSize);
            diskShadow.setOriginCenter();
            diskShadow.draw(batch);
        }
        if (tiresInstalled && tireLight != null) {
            batch.setShader(shader);
            u_vecUV.x = tireLight.getU();
            u_vecUV.y = tireLight.getV();
            u_vecUV2.x = tireLight.getU2();
            u_vecUV2.y = tireLight.getV2();
            shader.setUniformf("u_innerRadius".intern(), u_outerRadius);
            shader.setUniformf("u_outerRadius".intern(), 0.5f);
            shader.setUniformf("u_innerPos".intern(), u_innerPos);
            shader.setUniformf("u_outerPos".intern(), u_outerPos);
            shader.setUniformf("u_vecUV".intern(), u_vecUV);
            shader.setUniformf("u_vecUV2".intern(), u_vecUV2);
            tireLight.setPosition(0.0f + offset, 0.0f);
            tireLight.setSize(tiresSize, tiresSize);
            tireLight.setOriginCenter();
            tireLight.draw(batch);
        }
        if (c != null) {
            batch.setShader(shader);
            u_vecUV.x = c.getU();
            u_vecUV.y = c.getV();
            u_vecUV2.x = c.getU2();
            u_vecUV2.y = c.getV2();
            shader.setUniformf("u_innerRadius".intern(), u_innerRadius);
            shader.setUniformf("u_outerRadius".intern(), u_outerRadius);
            shader.setUniformf("u_innerPos".intern(), u_innerPos);
            shader.setUniformf("u_outerPos".intern(), u_outerPos);
            shader.setUniformf("u_vecUV".intern(), u_vecUV);
            shader.setUniformf("u_vecUV2".intern(), u_vecUV2);
            c.setColor(color);
            c.setPosition(0.0f + offset, 0.0f);
            c.setSize(tiresSize, tiresSize);
            c.setOriginCenter();
            c.draw(batch);
        }
        if (cShadow != null) {
            batch.setShader(shader);
            u_vecUV.x = cShadow.getU();
            u_vecUV.y = cShadow.getV();
            u_vecUV2.x = cShadow.getU2();
            u_vecUV2.y = cShadow.getV2();
            shader.setUniformf("u_innerRadius".intern(), u_innerRadius);
            shader.setUniformf("u_outerRadius".intern(), u_outerRadius);
            shader.setUniformf("u_innerPos".intern(), u_innerPos);
            shader.setUniformf("u_outerPos".intern(), u_outerPos);
            shader.setUniformf("u_vecUV".intern(), u_vecUV);
            shader.setUniformf("u_vecUV2".intern(), u_vecUV2);
            cShadow.setPosition(0.0f + offset, 0.0f);
            cShadow.setSize(tiresSize, tiresSize);
            cShadow.setOriginCenter();
            cShadow.draw(batch);
        }
        if (cLigth != null) {
            batch.setShader(shader);
            u_vecUV.x = cLigth.getU();
            u_vecUV.y = cLigth.getV();
            u_vecUV2.x = cLigth.getU2();
            u_vecUV2.y = cLigth.getV2();
            shader.setUniformf("u_innerRadius".intern(), u_innerRadius);
            shader.setUniformf("u_outerRadius".intern(), u_outerRadius);
            shader.setUniformf("u_innerPos".intern(), u_innerPos);
            shader.setUniformf("u_outerPos".intern(), u_outerPos);
            shader.setUniformf("u_vecUV".intern(), u_vecUV);
            shader.setUniformf("u_vecUV2".intern(), u_vecUV2);
            cLigth.setPosition(0.0f + offset, 0.0f);
            cLigth.setSize(tiresSize, tiresSize);
            cLigth.setOriginCenter();
            cLigth.draw(batch);
        }
        if (b != null) {
            batch.setShader(lastShader);
            b.setColor(color);
            b.setPosition(centerPosition + offset, centerPosition);
            b.setSize(diskSize, diskSize);
            b.setOriginCenter();
            b.draw(batch);
        }
        if (bLigth != null) {
            batch.setShader(lastShader);
            bLigth.setPosition(centerPosition + offset, centerPosition);
            bLigth.setSize(diskSize, diskSize);
            bLigth.setOriginCenter();
            bLigth.draw(batch);
        }
        if (bShadow != null) {
            batch.setShader(lastShader);
            bShadow.setPosition(centerPosition + offset, centerPosition);
            bShadow.setSize(diskSize, diskSize);
            bShadow.setOriginCenter();
            bShadow.draw(batch);
        }
        if (a != null) {
            batch.setShader(lastShader);
            a.setColor(color);
            a.setPosition(rimCenterPosition + deltaXRim + offset, rimCenterPosition + deltaYRim);
            a.setSize(rimSize, rimSize);
            a.setOriginCenter();
            a.draw(batch);
        }
        if (aLigth != null) {
            batch.setShader(lastShader);
            aLigth.setPosition(rimCenterPosition + deltaXRim + offset, rimCenterPosition + deltaYRim);
            aLigth.setSize(rimSize, rimSize);
            aLigth.setOriginCenter();
            aLigth.draw(batch);
        }
        if (aShadow != null) {
            batch.setShader(lastShader);
            aShadow.setPosition(rimCenterPosition + deltaXRim + offset, rimCenterPosition + deltaYRim);
            aShadow.setSize(rimSize, rimSize);
            aShadow.setOriginCenter();
            aShadow.draw(batch);
        }
        if (tiresInstalled && c != null) {
            batch.setShader(shadowShader);
            u_vecUV.x = c.getU();
            u_vecUV.y = c.getV();
            u_vecUV2.x = c.getU2();
            u_vecUV2.y = c.getV2();
            shadowShader.setUniformf("u_innerRadius".intern(), u_outerRadius);
            shadowShader.setUniformf("u_innerPos".intern(), u_outerPos);
            shadowShader.setUniformf("u_vecUV".intern(), u_vecUV);
            shadowShader.setUniformf("u_vecUV2".intern(), u_vecUV2);
            c.setColor(new Color(0.0f, 0.0f, 0.0f, 0.8f + razval));
            c.setPosition(0.0f + offset, 0.0f);
            c.setSize(tiresSize, tiresSize);
            c.setOriginCenter();
            c.draw(batch);
        }
        batch.setShader(lastShader);
        batch.popBlendFunc();
        batch.end();
        SRGame.getInstance().getFboManager().end();
        Sprite compiledRim = new Sprite(this.wheelBuffer.getColorBufferTexture(), (int) offset, 0, this.SIZE, this.SIZE);
        compiledRim.setSize(2.0f * totalRadius, 2.0f * totalRadius);
        compiledRim.setOriginCenter();
        compiledRim.flip(false, true);
        return compiledRim;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        if (this.wheelBuffer != null) {
            SRGame.getInstance().disposeFrameBuffer(this.wheelBuffer);
            this.wheelBuffer = null;
        }
        freeAll();
    }

    private void loadAssets(int diskRadius) {
        AssetCache cache = SRGame.getInstance().getAssetCache();
        String folderName = "images/wheels/rim_" + diskRadius + "/";
        String layerName = "rim_" + diskRadius + "_";
        String assetDiskShadowPath = "images/wheels/rim/disk_shadow.png".intern();
        String assetAPath = folderName + layerName + "a.png".intern();
        String assetALigthPath = folderName + layerName + "a_light.png".intern();
        String assetAShadowPath = folderName + layerName + "a_shadow.png".intern();
        String assetBPath = "images/wheels/rim/rim_b.png".intern();
        String assetBLigthPath = "images/wheels/rim/rim_b_light.png".intern();
        String assetBShadowPath = "images/wheels/rim/rim_b_shadow.png".intern();
        String assetCPath = "images/wheels/rim/rim_c.png".intern();
        String assetCLigthPath = "images/wheels/rim/rim_c_light.png".intern();
        String assetCShadowPath = "images/wheels/rim/rim_c_shadow.png".intern();
        String assetTireLightPath = "images/wheels/rim/tire_light.png".intern();
        if (checkFile(assetDiskShadowPath)) {
            this.assetDiskShadow = AssetCache.reloadSync(cache, this.assetDiskShadow, assetDiskShadowPath, Texture.class);
        }
        if (checkFile(assetAPath)) {
            this.assetA = AssetCache.reloadSync(cache, this.assetA, assetAPath, Texture.class);
        }
        if (checkFile(assetALigthPath)) {
            this.assetALigth = AssetCache.reloadSync(cache, this.assetALigth, assetALigthPath, Texture.class);
        }
        if (checkFile(assetAShadowPath)) {
            this.assetAShadow = AssetCache.reloadSync(cache, this.assetAShadow, assetAShadowPath, Texture.class);
        }
        if (checkFile(assetBPath)) {
            this.assetB = AssetCache.reloadSync(cache, this.assetB, assetBPath, Texture.class);
        }
        if (checkFile(assetBLigthPath)) {
            this.assetBLigth = AssetCache.reloadSync(cache, this.assetBLigth, assetBLigthPath, Texture.class);
        }
        if (checkFile(assetBShadowPath)) {
            this.assetBShadow = AssetCache.reloadSync(cache, this.assetBShadow, assetBShadowPath, Texture.class);
        }
        if (checkFile(assetCPath)) {
            this.assetC = AssetCache.reloadSync(cache, this.assetC, assetCPath, Texture.class);
        }
        if (checkFile(assetCLigthPath)) {
            this.assetCLigth = AssetCache.reloadSync(cache, this.assetCLigth, assetCLigthPath, Texture.class);
        }
        if (checkFile(assetCShadowPath)) {
            this.assetCShadow = AssetCache.reloadSync(cache, this.assetCShadow, assetCShadowPath, Texture.class);
        }
        if (checkFile(assetTireLightPath)) {
            this.assetTireLight = AssetCache.reloadSync(cache, this.assetTireLight, assetTireLightPath, Texture.class);
        }
    }

    private void freeAll() {
        AssetCache cache = SRGame.getInstance().getAssetCache();
        if (this.assetDiskShadow != null) {
            cache.free(this.assetDiskShadow);
            this.assetDiskShadow = null;
        }
        if (this.assetA != null) {
            cache.free(this.assetA);
            this.assetA = null;
        }
        if (this.assetALigth != null) {
            cache.free(this.assetALigth);
            this.assetALigth = null;
        }
        if (this.assetAShadow != null) {
            cache.free(this.assetAShadow);
            this.assetAShadow = null;
        }
        if (this.assetB != null) {
            cache.free(this.assetB);
            this.assetB = null;
        }
        if (this.assetBLigth != null) {
            cache.free(this.assetBLigth);
            this.assetBLigth = null;
        }
        if (this.assetBShadow != null) {
            cache.free(this.assetBShadow);
            this.assetBShadow = null;
        }
        if (this.assetC != null) {
            cache.free(this.assetC);
            this.assetC = null;
        }
        if (this.assetCLigth != null) {
            cache.free(this.assetCLigth);
            this.assetCLigth = null;
        }
        if (this.assetCShadow != null) {
            cache.free(this.assetCShadow);
            this.assetCShadow = null;
        }
        if (this.assetTireLight != null) {
            cache.free(this.assetTireLight);
            this.assetTireLight = null;
        }
    }

    private boolean checkFile(String fileName) {
        return SRGame.getInstance().resolve(fileName).exists();
    }

    public Sprite getCompiledRim() {
        return this.compiledRim;
    }

    public Sprite getCompiledRimNoTires() {
        return this.compiledRimNoTires;
    }
}
