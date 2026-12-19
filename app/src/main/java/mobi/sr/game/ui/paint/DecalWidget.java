package mobi.sr.game.ui.paint;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.Scaling;
import io.netty.util.internal.StringUtil;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.AssetCache;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.content.FileSystemUtils;
import mobi.sr.logic.car.base.BaseDecal;
import mobi.sr.logic.car.paint.Decal;

/* JADX INFO: loaded from: classes3.dex */
public class DecalWidget extends Container implements Disposable {
    private AssetCache.Asset<Texture> asset;
    private BaseDecal baseDecal;
    private Decal decal;
    private Image image = new Image();

    public DecalWidget() {
        this.image.setScaling(Scaling.fit);
        this.image.setFillParent(true);
        addActor(this.image);
        this.decal = null;
        this.baseDecal = null;
        this.asset = null;
    }

    private void updateImage() {
        String path;
        BaseDecal baseDecal = getBaseDecal();
        AssetCache cache = SRGame.getInstance().getAssetCache();
        if (baseDecal != null) {
            if (this.decal != null && this.decal.isUserDecal() && !StringUtil.isNullOrEmpty(this.decal.getFileName())) {
                path = FileSystemUtils.resolveUserDecal(this.decal.getFileName());
            } else {
                path = SRUtils.fixImageName(baseDecal.getImage());
            }
            if (this.asset != null) {
                if (!this.asset.fileName.equals(path)) {
                    cache.free(this.asset);
                    this.asset = null;
                    this.image.setEmpty();
                } else {
                    return;
                }
            }
            this.asset = cache.getSync(path, Texture.class);
            this.image.setTexture(this.asset.getAsset());
            return;
        }
        if (this.asset != null) {
            cache.free(this.asset);
            this.asset = null;
            this.image.setEmpty();
        }
    }

    public boolean isBase() {
        return this.decal == null && this.baseDecal != null;
    }

    public Decal getDecal() {
        return this.decal;
    }

    public void setDecal(Decal decal) {
        this.baseDecal = null;
        this.decal = decal;
        if (this.decal != null && this.decal.getBase().isPainted()) {
            this.image.setColor(new Color(this.decal.getColor().getColors().get(0).getColor()));
        } else {
            this.image.setColor(Color.WHITE);
        }
        updateImage();
    }

    public BaseDecal getBaseDecal() {
        return this.decal != null ? this.decal.getBase() : this.baseDecal;
    }

    public void setBaseDecal(BaseDecal baseDecal) {
        this.baseDecal = baseDecal;
        if (this.baseDecal == null || this.baseDecal.isPainted()) {
            this.image.setColor(Color.WHITE);
        } else {
            this.image.setColor(Color.WHITE);
        }
        this.decal = null;
        updateImage();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return 0.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return 0.0f;
    }

    public void setWorldSize(float ppmx, float ppmy) {
        if (this.asset == null || this.baseDecal == null) {
            setSize(0.0f, 0.0f);
            return;
        }
        float scale = this.decal != null ? this.decal.getScale() : 1.0f;
        float worldWidth = (getImageWidth() / 300.0f) * scale;
        float worldHeight = (getImageHeight() / 300.0f) * scale;
        setWidth(worldWidth * ppmx);
        setHeight(worldHeight * ppmy);
    }

    public float getImageWidth() {
        if (this.asset == null) {
            return 0.0f;
        }
        Texture texture = this.asset.getAsset();
        return texture.getWidth();
    }

    public float getImageHeight() {
        if (this.asset == null) {
            return 0.0f;
        }
        Texture texture = this.asset.getAsset();
        return texture.getHeight();
    }

    public float getDecalWidth() {
        return getImageWidth() / 300.0f;
    }

    public float getDecalHeight() {
        return getImageHeight() / 300.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        if (this.asset != null) {
            SRGame.getInstance().getAssetCache().free(this.asset);
            this.asset = null;
        }
        this.baseDecal = null;
        this.decal = null;
    }
}
