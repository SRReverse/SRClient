package mobi.sr.game.ui.frame;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class FrameConnector extends Table {
    protected Image background;
    protected TextureRegion lineReg;
    protected TextureRegion lineRegActive;
    protected Image point1;
    protected Image point2;
    protected int regWidth;
    protected int regX = 0;
    protected int regDelta = 0;
    protected boolean active = false;

    public FrameConnector(int width) {
        this.regWidth = 0;
        this.regWidth = width;
        init();
    }

    protected void init() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        this.point1 = new Image(atlasCommon.findRegion("slot_connector"));
        this.point2 = new Image(atlasCommon.findRegion("slot_connector"));
        this.lineRegActive = atlasCommon.findRegion("slot_connector_bg_active");
        this.lineRegActive.setRegionWidth(this.regWidth);
        this.regX = this.lineRegActive.getRegionX();
        this.lineReg = atlasCommon.findRegion("slot_connector_bg");
        this.lineReg.setRegionWidth(this.regWidth);
        this.background = new Image(this.lineReg);
        add(this.point1);
        add(this.background).padBottom(-3.0f).bottom().growX();
        add(this.point2);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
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
        } else {
            this.background.setRegion(this.lineReg);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getHeight() {
        return this.point1.getHeight();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.point1.getHeight();
    }
}
