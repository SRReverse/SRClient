package mobi.sr.game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.ui.Widget;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.Scaling;
import com.google.common.base.Objects;
import mobi.square.common.net.Pack;
import mobi.square.net.GdxPackListener;
import mobi.sr.game.SRGame;
import mobi.sr.game.graphics.MultiTextureBatch;
import mobi.sr.game.res.TextureFileCache;
import mobi.sr.logic.user.UserInfo;

/* JADX INFO: loaded from: classes3.dex */
public class Avatar extends Widget implements Disposable {
    private String key;
    private TextureRegion mask = null;
    private float prefWidth = 0.0f;
    private float prefHeight = 0.0f;
    private TextureRegion region = new TextureRegion();
    private TextureFileCache.CachedTexture texture = null;
    private Net.HttpRequest httpRequest = null;

    public static Avatar newInstance() {
        Avatar instance = new Avatar();
        return instance;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
        Color color = getColor();
        batch.setColor(color.r, color.g, color.b, color.a * parentAlpha);
        float x = getX();
        float y = getY();
        float width = getWidth();
        float height = getHeight();
        boolean hasTexture = (this.texture == null || this.texture.isDisposed() || this.texture.getTexture() == null) ? false : true;
        if (hasTexture) {
            Texture texture = this.texture.getTexture();
            Vector2 vec = Scaling.fill.apply(texture.getWidth(), texture.getHeight(), width, height);
            this.region.setTexture(texture);
            if (vec.x > width) {
                float scaleX = width / vec.x;
                this.region.setU((1.0f - scaleX) * 0.5f);
                this.region.setU2((1.0f + scaleX) * 0.5f);
            } else {
                this.region.setRegionX(0);
                this.region.setRegionWidth(texture.getWidth());
            }
            if (vec.y > height) {
                float scaleY = height / vec.y;
                this.region.setV((1.0f - scaleY) * 0.5f);
                this.region.setV2((1.0f + scaleY) * 0.5f);
            } else {
                this.region.setRegionY(0);
                this.region.setRegionHeight(texture.getHeight());
            }
        }
        if (this.mask != null) {
            if (!hasTexture) {
                batch.draw(this.mask, x, y, width, height);
                return;
            }
            batch.end();
            MultiTextureBatch multiTextureBatch = SRGame.getInstance().getMultiTextureBatch();
            multiTextureBatch.setProjectionMatrix(batch.getProjectionMatrix());
            multiTextureBatch.setTransformMatrix(batch.getTransformMatrix());
            multiTextureBatch.setShader(SRGame.getInstance().getShaderMask());
            multiTextureBatch.setColor(batch.getColor());
            multiTextureBatch.begin();
            multiTextureBatch.draw(this.mask, this.region, x, y, width, height);
            multiTextureBatch.end();
            batch.begin();
            return;
        }
        if (hasTexture) {
            batch.draw(this.region, x, y, width, height);
        }
    }

    private void freeTexture() {
        this.key = null;
        if (this.texture != null) {
            this.texture.free();
            this.texture = null;
            this.region.setTexture(null);
        }
    }

    private void cancelRequest() {
        if (this.httpRequest != null) {
            Gdx.f0net.cancelHttpRequest(this.httpRequest);
            this.httpRequest = null;
        }
    }

    public void setAvatar(UserInfo userInfo) {
        if (userInfo != null && userInfo.getAvatar() != null && userInfo.getId() != -1) {
            setAvatar(userInfo.getId());
        } else {
            setEmpty();
        }
    }

    private void setAvatar(long userId) {
        final String key = String.valueOf(userId);
        if (!Objects.equal(this.key, key)) {
            freeTexture();
            cancelRequest();
            this.key = key;
            final SRGame game = SRGame.getInstance();
            TextureFileCache.CachedTexture cached = game.getCachedTexture(key);
            if (cached != null) {
                this.texture = cached;
            } else {
                SRGame.getInstance().getController().getAvatar(userId, new GdxPackListener() { // from class: mobi.sr.game.ui.Avatar.1
                    @Override // mobi.square.net.IGdxPackListener
                    public void onReceive(Pack pack) {
                        byte[] data;
                        if (pack.isOk() && (data = SRGame.getInstance().getController().handleGetAvatar(pack)) != null) {
                            if (Objects.equal(Avatar.this.key, key)) {
                                Avatar.this.texture = game.newCachedTexture(key, data);
                            } else {
                                game.putCachedTextureData(key, data);
                            }
                        }
                    }
                });
            }
        }
    }

    public void setAvatar(final String url) {
        if (url == null) {
            throw new IllegalArgumentException("url cannot be null");
        }
        if (!Objects.equal(this.key, url)) {
            freeTexture();
            cancelRequest();
            this.key = url;
            final SRGame game = SRGame.getInstance();
            TextureFileCache.CachedTexture cached = game.getCachedTexture(url);
            if (cached != null) {
                this.texture = cached;
                return;
            }
            this.httpRequest = new Net.HttpRequest();
            this.httpRequest.setMethod(Net.HttpMethods.GET);
            this.httpRequest.setUrl(url);
            Gdx.f0net.sendHttpRequest(this.httpRequest, new Net.HttpResponseListener() { // from class: mobi.sr.game.ui.Avatar.2
                @Override // com.badlogic.gdx.Net.HttpResponseListener
                public void handleHttpResponse(Net.HttpResponse httpResponse) {
                    if (httpResponse.getStatus().getStatusCode() == 200) {
                        final byte[] result = httpResponse.getResult();
                        Gdx.app.postRunnable(new Runnable() { // from class: mobi.sr.game.ui.Avatar.2.1
                            @Override // java.lang.Runnable
                            public void run() {
                                try {
                                    Pixmap pixmap = new Pixmap(result, 0, result.length);
                                    pixmap.dispose();
                                    if (!Objects.equal(Avatar.this.key, url)) {
                                        game.putCachedTextureData(Avatar.this.key, result);
                                    } else {
                                        Avatar.this.texture = game.newCachedTexture(Avatar.this.key, result);
                                    }
                                } catch (Exception e) {
                                }
                            }
                        });
                    }
                }

                @Override // com.badlogic.gdx.Net.HttpResponseListener
                public void failed(Throwable t) {
                    if (Objects.equal(Avatar.this.key, url)) {
                        Avatar.this.key = null;
                    }
                }

                @Override // com.badlogic.gdx.Net.HttpResponseListener
                public void cancelled() {
                    if (Objects.equal(Avatar.this.key, url)) {
                        Avatar.this.key = null;
                    }
                }
            });
        }
    }

    public void setEmpty() {
        cancelRequest();
        freeTexture();
    }

    public void setMask(TextureRegion region) {
        if (region != null) {
            this.mask = region;
            this.prefWidth = region.getRegionWidth();
            this.prefHeight = region.getRegionHeight();
        } else {
            this.mask = null;
            this.prefWidth = 0.0f;
            this.prefHeight = 0.0f;
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return this.prefWidth;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.prefHeight;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        setEmpty();
    }
}
