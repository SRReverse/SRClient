package mobi.sr.game.ui.garage;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.carinfo.CarMainInfo;
import mobi.sr.game.ui.carinfo.InfoPanel;
import mobi.sr.logic.car.UserCar;

/* JADX INFO: loaded from: classes3.dex */
public class GarageCarInfo extends Table {
    private Image bg;
    private CarMainInfo carMainInfo;
    private InfoPanel infoPanel;
    private UserCar userCar;
    private boolean isHiding = false;

    public GarageCarInfo() {
        TextureAtlas common = SRGame.getInstance().getAtlasCommon();
        this.bg = new Image(common.findRegion("car_info_bg_small"));
        this.bg.setFillParent(true);
        addActor(this.bg);
        this.carMainInfo = new CarMainInfo();
        this.infoPanel = new InfoPanel();
        add(this.carMainInfo).padLeft(10.0f).maxWidth(500.0f).grow().left();
        add(this.infoPanel).padRight(10.0f);
    }

    public void update(UserCar userCar) {
        if (this.userCar == null || this.userCar.getId() != userCar.getId()) {
            this.userCar = userCar;
        }
        if (isVisible()) {
            updateInfo(this.userCar);
        }
    }

    private void updateInfo(UserCar userCar) {
        this.carMainInfo.update(this.userCar);
        this.infoPanel.update(this.userCar);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public void setVisible(boolean visible) {
        super.setVisible(visible);
        if (visible) {
            updateInfo(this.userCar);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        Group parent = getParent();
        if (parent != null) {
            setWidth(parent.getWidth());
        }
    }

    public void show() {
        if (this.isHiding) {
            showWidget();
        } else {
            hideWidget();
        }
    }

    public void showWidget() {
        Group parent = getParent();
        this.isHiding = false;
        setVisible(true);
        clearActions();
        addAction(Actions.sequence(Actions.moveTo(0.0f, parent.getHeight() - getHeight(), 0.2f), Actions.delay(0.066f), new Action() { // from class: mobi.sr.game.ui.garage.GarageCarInfo.1
            @Override // com.badlogic.gdx.scenes.scene2d.Action
            public boolean act(float delta) {
                GarageCarInfo.this.infoPanel.show();
                return true;
            }
        }));
    }

    public void hideWidget() {
        Group parent = getParent();
        this.isHiding = true;
        clearActions();
        addAction(Actions.sequence(Actions.moveTo(0.0f, parent.getHeight(), 0.2f), new Action() { // from class: mobi.sr.game.ui.garage.GarageCarInfo.2
            @Override // com.badlogic.gdx.scenes.scene2d.Action
            public boolean act(float delta) {
                GarageCarInfo.this.infoPanel.hide();
                return true;
            }
        }, Actions.hide()));
    }

    public void setInfo(UserCar userCar) {
        update(userCar);
    }

    public static GarageCarInfo newInstance() {
        GarageCarInfo instance = new GarageCarInfo();
        return instance;
    }

    public boolean isHiding() {
        return this.isHiding;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getHeight() {
        return 181.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return getHeight();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        if (isVisible()) {
            super.act(delta);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        if (isVisible()) {
            super.draw(batch, parentAlpha);
        }
    }
}
