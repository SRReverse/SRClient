package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.game.SRGame;
import mobi.sr.game.car.render.CarDrawable;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.AdaptiveScaleContainer;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.top.TopItem;

/* JADX INFO: loaded from: classes.dex */
public class TopWidget extends Container implements Disposable {
    private AdaptiveLabel labelPlace;
    private Image line;
    private Table root;
    private TopItem topItem;
    private TopItemWidget topItemWidget;

    private TopWidget() {
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        this.root = new Table();
        this.root.setFillParent(true);
        addActor(this.root);
        AdaptiveLabel.AdaptiveLabelStyle stylePlace = new AdaptiveLabel.AdaptiveLabelStyle();
        stylePlace.font = fontTahoma;
        stylePlace.fontSize = 48.0f;
        stylePlace.fontColor = Color.WHITE;
        this.labelPlace = AdaptiveLabel.newInstance(stylePlace);
        this.labelPlace.setAlignment(1);
        this.line = new Image();
        this.line.setScaling(Scaling.stretch);
        this.topItemWidget = TopItemWidget.newInstance();
        this.root.padLeft(12.0f).padRight(12.0f);
        this.root.add(this.labelPlace).width(110.0f);
        this.root.add(this.line).padLeft(4.0f).padRight(4.0f).growY();
        this.root.add(this.topItemWidget).grow();
    }

    public static TopWidget newInstance() {
        TopWidget instance = new TopWidget();
        return instance;
    }

    public TopItem getTopItem() {
        return this.topItem;
    }

    public void setTopItem(TopItem topItem) {
        this.topItem = topItem;
        if (topItem != null) {
            this.labelPlace.setText(SRUtils.reductionNumbers(topItem.getPlace()));
        } else {
            this.labelPlace.setEmptyText();
        }
        this.topItemWidget.setTopItem(topItem);
    }

    @Deprecated
    public boolean isVisibleRating() {
        return this.topItemWidget.isVisibleRating();
    }

    @Deprecated
    public void setVisibleRating(boolean isVisibleRating) {
        this.topItemWidget.setVisibleRating(isVisibleRating);
    }

    public void setVisibleTime(boolean isVisibleTime) {
        this.topItemWidget.setVisibleTime(isVisibleTime);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return this.root.getPrefWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.root.getPrefHeight();
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        this.topItemWidget.dispose();
    }

    private static class TopItemWidget extends Container implements Disposable {
        private Avatar avatar;
        private Image background;
        private Drawable bgUser;
        private Drawable bgWidget;
        private Image carDymmy;
        private AdaptiveLabel carName;
        private CarNumberWidget carNumberWidget;
        private CarPreviewWidget carPreviewWidget;
        private Cell<IconLabel> cellTime;
        private AdaptiveScaleContainer containerUserNameLabel;
        private IconLabel hp;
        private Table root;
        private Table table;
        private IconLabel time;
        private Table userInfoTable;
        private UserNameLabel userNameLabel;
        private UserCar car = null;

        private TopItemWidget() {
            TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
            TextureAtlas atlasGarage = SRGame.getInstance().getAtlasByName("Garage");
            DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
            this.bgUser = new NinePatchDrawable(atlasCommon.createPatch("top_user_widget_bg"));
            this.bgWidget = new NinePatchDrawable(atlasCommon.createPatch("top_widget_bg"));
            this.background = new Image();
            this.background.setFillParent(true);
            this.background.setDrawable(this.bgWidget);
            addActor(this.background);
            this.root = new Table();
            this.root.setFillParent(true);
            addActor(this.root);
            this.avatar = Avatar.newInstance();
            this.avatar.setMask(atlasCommon.findRegion("avatar_mask"));
            UserNameLabel.UserNameLabelStyle styleName = UserNameLabel.UserNameLabelStyle.newDefault();
            styleName.fontSize = 48.0f;
            this.userNameLabel = UserNameLabel.newInstance(styleName);
            this.containerUserNameLabel = new AdaptiveScaleContainer(this.userNameLabel);
            this.containerUserNameLabel.setAlign(8);
            this.userInfoTable = new Table();
            IconLabel.IconLabelStyle styleTime = new IconLabel.IconLabelStyle();
            styleTime.font = fontTahoma;
            styleTime.fontColor = new Color(1541404415);
            styleTime.fontSize = 48.0f;
            styleTime.icon = new TextureRegionDrawable(atlasCommon.findRegion("icon_top_time"));
            styleTime.iconSize = 48.0f;
            AdaptiveLabel.AdaptiveLabelStyle styleCarName = new AdaptiveLabel.AdaptiveLabelStyle();
            styleCarName.font = fontTahoma;
            styleCarName.fontColor = Color.WHITE;
            styleCarName.fontSize = 32.0f;
            this.carName = AdaptiveLabel.newInstance(styleCarName);
            this.time = IconLabel.newInstance(styleTime);
            this.carPreviewWidget = CarPreviewWidget.newInstance(CarDrawable.CarDrawableDefinition.MEDIUM);
            this.carPreviewWidget.setScaling(Scaling.fit);
            this.carPreviewWidget.setAlign(16);
            this.carPreviewWidget.setFillParent(true);
            this.carPreviewWidget.setVisible(false);
            this.carDymmy = new Image(atlasGarage.findRegion("top_car_dymmy"));
            this.carDymmy.setScaling(Scaling.fit);
            this.carDymmy.setAlign(16);
            this.carDymmy.setFillParent(true);
            this.userInfoTable.addActor(this.carPreviewWidget);
            this.userInfoTable.add(this.containerUserNameLabel).prefWidth(0.0f).growX().row();
            this.userInfoTable.add(this.carName).growX().row();
            this.userInfoTable.add().expand().row();
            this.cellTime = this.userInfoTable.add(this.time).bottom().left();
            this.cellTime.row();
            IconLabel.IconLabelStyle style = new IconLabel.IconLabelStyle();
            style.icon = new TextureRegionDrawable(atlasCommon.findRegion("icon_hp"));
            style.font = fontTahoma;
            style.fontColor = new Color(-38530817);
            style.fontSize = 64.0f;
            style.iconSize = 64.0f;
            this.carNumberWidget = CarNumberWidget.newInstance();
            this.hp = IconLabel.newInstance(style);
            this.table = new Table();
            this.table.add(this.carNumberWidget).uniformY().padBottom(12.0f).row();
            this.table.add(this.hp).left().uniform();
            this.root.add(this.avatar).padLeft(10.0f).padTop(8.0f);
            this.root.add(this.userInfoTable).padLeft(12.0f).padTop(12.0f).padBottom(12.0f).padRight(12.0f).grow();
            this.root.add(this.table).padRight(10.0f);
            this.userInfoTable.addActor(this.carDymmy);
            this.carDymmy.addListener(new ClickListener() { // from class: mobi.sr.game.ui.TopWidget.TopItemWidget.1
                @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
                public void clicked(InputEvent event, float x, float y) {
                    if (TopItemWidget.this.car != null) {
                        TopItemWidget.this.carPreviewWidget.setUserCar(TopItemWidget.this.car);
                        TopItemWidget.this.carDymmy.addAction(Actions.sequence(Actions.alpha(0.0f, 0.3f, Interpolation.exp5Out), Actions.visible(false), new Action() { // from class: mobi.sr.game.ui.TopWidget.TopItemWidget.1.1
                            @Override // com.badlogic.gdx.scenes.scene2d.Action
                            public boolean act(float delta) {
                                TopItemWidget.this.carPreviewWidget.setVisible(true);
                                return true;
                            }
                        }));
                    }
                }
            });
        }

        public static TopItemWidget newInstance() {
            TopItemWidget instance = new TopItemWidget();
            return instance;
        }

        public void setTopItem(TopItem topItem) {
            if (topItem != null) {
                long userId = SRGame.getInstance().getUser().getId();
                if (topItem.getId() == userId) {
                    this.background.setDrawable(this.bgUser);
                } else {
                    this.background.setDrawable(this.bgWidget);
                }
                this.avatar.setAvatar(topItem.getInfo());
                this.userNameLabel.setUserInfo(topItem.getInfo());
                SRUtils.FormattedTime formattedTime = SRUtils.formatTime(topItem.getTime804());
                this.time.setFormatText("%02d:%02d:%03d", Long.valueOf(formattedTime.timeMin), Long.valueOf(formattedTime.partSec), Long.valueOf(formattedTime.partMilsec));
                this.car = topItem.getCar();
                this.table.setVisible(true);
                this.carNumberWidget.setCarNumber(topItem.getCar().getNumber());
                this.hp.setFormatText("%.0f %s", Float.valueOf(topItem.getCar().getHp() / (topItem.getCar().getCarMass() * 0.001f)), SRGame.getInstance().getString(PropertyType.HP.unit, new Object[0]));
                this.carName.setText(SRGame.getInstance().getCarName(topItem.getCar().getBaseId()));
                return;
            }
            this.background.setDrawable(this.bgWidget);
            this.avatar.setEmpty();
            this.userNameLabel.setEmpty();
            this.time.setEmptyText();
            this.carPreviewWidget.setEmpty();
            this.table.setVisible(false);
            this.carName.setEmptyText();
        }

        @Deprecated
        public boolean isVisibleRating() {
            return false;
        }

        @Deprecated
        public void setVisibleRating(boolean isVisibleRating) {
        }

        public boolean isVisibleTime() {
            return this.time.isVisible();
        }

        public void setVisibleTime(boolean isVisibleTime) {
            this.time.setVisible(isVisibleTime);
            if (isVisibleTime) {
                this.cellTime.minHeight(this.time.getMinHeight());
                this.cellTime.prefHeight(this.time.getPrefHeight());
                this.cellTime.maxHeight(this.time.getMaxHeight());
                return;
            }
            this.cellTime.height(0.0f);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.root.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return Math.max(this.root.getPrefHeight(), this.background.getPrefHeight());
        }

        @Override // com.badlogic.gdx.utils.Disposable
        public void dispose() {
            this.carDymmy.clearActions();
            this.carDymmy.clearListeners();
            this.carPreviewWidget.clearActions();
            this.avatar.dispose();
            this.carPreviewWidget.dispose();
        }
    }
}
