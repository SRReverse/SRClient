package mobi.sr.game.ui.frame;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class FrameConnectorTopLeft extends Container {
    protected Image background2;
    protected Image background;
    protected Image corner;
    protected TextureRegion lineReg;
    protected TextureRegion lineRegActive;
    protected Image point1;
    protected Image point2;
    protected int regWidth;
    protected int regX = 0;
    protected int regDelta = 0;
    protected boolean active = false;

    public FrameConnectorTopLeft(int width) {
        this.regWidth = 0;
        this.regWidth = width;
        init();
    }

    protected void init() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        this.corner = new Image(atlasCommon.findRegion("slot_connector_corner_tl"));
        this.point1 = new Image(atlasCommon.findRegion("slot_connector"));
        this.point1.setRotation(90.0f);
        this.point2 = new Image(atlasCommon.findRegion("slot_connector"));
        this.lineRegActive = atlasCommon.findRegion("slot_connector_bg_active");
        this.lineRegActive.setRegionWidth(this.regWidth);
        this.regX = this.lineRegActive.getRegionX();
        this.lineReg = atlasCommon.findRegion("slot_connector_bg");
        this.lineReg.setRegionWidth(this.regWidth);
        this.background = new Image(this.lineReg);
        this.background2 = new Image(this.lineReg);
        this.background2.setRotation(90.0f);
        addActor(this.corner);
        addActor(this.background);
        addActor(this.background2);
        addActor(this.point1);
        addActor(this.point2);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        float bh = this.background2.getHeight();
        this.point1.setPosition(-3.0f, 0.0f);
        this.background2.setPosition(0.0f, 0.0f);
        this.corner.setPosition(this.background2.getX() - bh, this.background2.getWidth());
        this.background.setPosition(this.corner.getX() + this.corner.getWidth(), this.background2.getWidth() - 7.0f);
        this.point2.setPosition(this.background.getX() + this.background.getWidth(), this.background2.getWidth() - 5.0f);
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        if (this.active && isVisible()) {
            this.regDelta++;
            if (this.regDelta > 30) {
                this.regDelta = 0;
            }
            this.lineRegActive.setRegionX(this.regX + this.regDelta);
            this.lineRegActive.setRegionWidth(this.regWidth);
        }
    }

    public void setActive(boolean active) {
        this.active = active;
        if (active) {
            this.background.setRegion(this.lineRegActive);
            this.background2.setRegion(this.lineRegActive);
        } else {
            this.background.setRegion(this.lineReg);
            this.background2.setRegion(this.lineReg);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getWidth() {
        return this.regWidth;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return this.regWidth;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getHeight() {
        return this.regWidth;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.regWidth;
    }
}
