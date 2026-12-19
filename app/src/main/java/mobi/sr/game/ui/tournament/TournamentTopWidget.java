package mobi.sr.game.ui.tournament;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.game.SRGame;
import mobi.sr.game.car.render.CarDrawable;
import mobi.sr.game.ui.Avatar;
import mobi.sr.game.ui.CarNumberWidget;
import mobi.sr.game.ui.CarPreviewWidget;
import mobi.sr.game.ui.IconLabel;
import mobi.sr.game.ui.PropertyType;
import mobi.sr.game.ui.UserNameLabel;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.AdaptiveScaleContainer;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.logic.tournament.TournamentTopItem;

/* JADX INFO: loaded from: classes3.dex */
public class TournamentTopWidget extends Container implements Disposable {
    private AdaptiveLabel labelPlace;
    private Image line;
    private Table root;
    private TopItemWidget topItemWidget;
    private TournamentTopItem tournamentTopItem;

    private TournamentTopWidget(TextureAtlas atlas) {
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        this.root = new Table();
        this.root.setFillParent(true);
        addActor(this.root);
        AdaptiveLabel.AdaptiveLabelStyle stylePlace = new AdaptiveLabel.AdaptiveLabelStyle();
        stylePlace.font = fontTahoma;
        stylePlace.fontSize = 48.0f;
        stylePlace.fontColor = new Color(-55245313);
        this.labelPlace = AdaptiveLabel.newInstance(stylePlace);
        this.labelPlace.setAlignment(1);
        this.line = new Image();
        this.line.setScaling(Scaling.stretch);
        this.topItemWidget = TopItemWidget.newInstance(atlas);
        this.root.add(this.labelPlace).width(110.0f);
        this.root.add(this.line).padLeft(4.0f).padRight(4.0f).growY();
        this.root.add(this.topItemWidget).grow();
    }

    public static TournamentTopWidget newInstance(TextureAtlas atlas) {
        TournamentTopWidget instance = new TournamentTopWidget(atlas);
        return instance;
    }

    public TournamentTopItem getTournamentTopItem() {
        return this.tournamentTopItem;
    }

    public void setTournamentTopItem(TournamentTopItem tournamentTopItem) {
        this.tournamentTopItem = tournamentTopItem;
        if (tournamentTopItem != null) {
            this.labelPlace.setText(SRUtils.reductionNumbers(tournamentTopItem.getPlace()));
        } else {
            this.labelPlace.setEmptyText();
        }
        this.topItemWidget.setTournamentTopItem(tournamentTopItem);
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

    public static class TopItemWidget extends Container implements Disposable {
        private Avatar avatar;
        private Image background;
        private Drawable bgUser;
        private Drawable bgWidget;
        private CarNumberWidget carNumberWidget;
        private CarPreviewWidget carPreviewWidget;
        private AdaptiveScaleContainer containerUserNameLabel;
        private IconLabel iconLabel;
        private Table root;
        private Table table;
        private Table userInfoTable;
        private UserNameLabel userNameLabel;

        private TopItemWidget(TextureAtlas atlas) {
            TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
            DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
            this.bgUser = new NinePatchDrawable(atlas.createPatch("top_user_widget_bg"));
            this.bgWidget = new NinePatchDrawable(atlas.createPatch("top_widget_bg"));
            this.background = new Image();
            this.background.setFillParent(true);
            this.background.setDrawable(this.bgWidget);
            addActor(this.background);
            this.root = new Table();
            this.root.setFillParent(true);
            addActor(this.root);
            this.avatar = Avatar.newInstance();
            this.avatar.setMask(atlas.findRegion("avatar_mask"));
            UserNameLabel.UserNameLabelStyle styleName = UserNameLabel.UserNameLabelStyle.newDefault();
            styleName.fontSize = 48.0f;
            this.userNameLabel = UserNameLabel.newInstance(styleName);
            this.containerUserNameLabel = new AdaptiveScaleContainer(this.userNameLabel);
            this.containerUserNameLabel.setAlign(8);
            this.carPreviewWidget = CarPreviewWidget.newInstance(CarDrawable.CarDrawableDefinition.MEDIUM);
            this.carPreviewWidget.setScaling(Scaling.fit);
            this.carPreviewWidget.setAlign(16);
            this.carPreviewWidget.setFillParent(true);
            this.userInfoTable = new Table();
            this.userInfoTable.addActor(this.carPreviewWidget);
            this.userInfoTable.add(this.containerUserNameLabel).prefWidth(0.0f).growX().row();
            this.userInfoTable.add().expand().row();
            IconLabel.IconLabelStyle style = new IconLabel.IconLabelStyle();
            style.icon = new TextureRegionDrawable(atlasCommon.findRegion("icon_hp"));
            style.font = fontTahoma;
            style.fontColor = new Color(-38530817);
            style.fontSize = 64.0f;
            style.iconSize = 64.0f;
            this.carNumberWidget = CarNumberWidget.newInstance();
            this.iconLabel = IconLabel.newInstance(style);
            this.table = new Table();
            this.table.add(this.carNumberWidget).uniformY().padBottom(12.0f).row();
            this.table.add(this.iconLabel).left().uniform();
            this.root.add(this.avatar).padLeft(10.0f).padTop(8.0f);
            this.root.add(this.userInfoTable).padLeft(12.0f).padTop(12.0f).padBottom(12.0f).padRight(12.0f).grow();
            this.root.add(this.table).padRight(10.0f);
        }

        public static TopItemWidget newInstance(TextureAtlas atlas) {
            TopItemWidget instance = new TopItemWidget(atlas);
            return instance;
        }

        public void setTournamentTopItem(TournamentTopItem tournamentTopItem) {
            if (tournamentTopItem != null) {
                long userId = SRGame.getInstance().getUser().getId();
                if (tournamentTopItem.getId() == userId) {
                    this.background.setDrawable(this.bgUser);
                } else {
                    this.background.setDrawable(this.bgWidget);
                }
                this.avatar.setAvatar(tournamentTopItem.getInfo());
                this.userNameLabel.setUserInfo(tournamentTopItem.getInfo());
                this.carPreviewWidget.setUserCar(tournamentTopItem.getCar());
                this.table.setVisible(true);
                this.carNumberWidget.setCarNumber(tournamentTopItem.getCar().getNumber());
                this.iconLabel.setFormatText("%.0f %s", Float.valueOf(tournamentTopItem.getCar().getHp() / (tournamentTopItem.getCar().getCarMass() * 0.001f)), SRGame.getInstance().getString(PropertyType.HP.unit, new Object[0]));
                return;
            }
            this.background.setDrawable(this.bgWidget);
            this.avatar.setEmpty();
            this.userNameLabel.setEmpty();
            this.carPreviewWidget.setEmpty();
            this.table.setVisible(false);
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
            this.avatar.dispose();
            this.carPreviewWidget.dispose();
        }
    }
}
