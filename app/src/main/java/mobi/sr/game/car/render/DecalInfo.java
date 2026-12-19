package mobi.sr.game.car.render;

import com.badlogic.gdx.graphics.Texture;
import mobi.sr.game.res.AssetCache;
import mobi.sr.logic.car.paint.Decal;
import mobi.sr.logic.car.paint.Paint;

/* JADX INFO: loaded from: classes3.dex */
public class DecalInfo {
    private final AssetCache.Asset<Texture> asset;
    private final int decalId;
    private final Paint paint;

    public DecalInfo(Paint paint, int decalId, AssetCache.Asset<Texture> asset) {
        this.asset = asset;
        this.paint = paint;
        this.decalId = decalId;
    }

    public int getDecalId() {
        return this.decalId;
    }

    public Decal getDecal() {
        return this.paint.getDecalById(this.decalId);
    }

    public AssetCache.Asset<Texture> getAsset() {
        return this.asset;
    }

    public int getWidthPixels() {
        Texture texture = this.asset.getAsset();
        return texture.getWidth();
    }

    public int getHeighPixels() {
        Texture texture = this.asset.getAsset();
        return texture.getHeight();
    }

    public float getWidthMeters() {
        return getWidthPixels() / 300.0f;
    }

    public boolean isAssetDisposed() {
        return this.asset.isDisposed();
    }

    public float getHeightMeters() {
        return getHeighPixels() / 300.0f;
    }

    public float getX() {
        return getDecal().getX();
    }

    public float getY() {
        return getDecal().getY();
    }

    public float getScale() {
        return getDecal().getScale();
    }

    public float getRotation() {
        return getDecal().getRotation();
    }
}
