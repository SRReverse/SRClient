package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Value;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;
import mobi.sr.logic.user.UserInfo;

/* JADX INFO: loaded from: classes3.dex */
public class UserNameLabel extends Container {
    private Cell<AdaptiveLabel> cellClan;
    private Cell<AdaptiveLabel> cellName;
    private boolean isVisibleClan;
    private AdaptiveLabel labelClan;
    private AdaptiveLabel labelName;
    private UserNameLabelStyle style;
    private UserInfo userInfo;
    private Table root = new Table();

    protected UserNameLabel(UserNameLabelStyle style) {
        this.root.setFillParent(true);
        addActor(this.root);
        AdaptiveLabel.AdaptiveLabelStyle styleBase = new AdaptiveLabel.AdaptiveLabelStyle();
        styleBase.font = style.font;
        styleBase.fontSize = style.fontSize;
        AdaptiveLabel.AdaptiveLabelStyle styleClan = new AdaptiveLabel.AdaptiveLabelStyle(styleBase);
        styleClan.fontColor = style.colorClan;
        this.labelClan = AdaptiveLabel.newInstance(styleClan);
        AdaptiveLabel.AdaptiveLabelStyle styleName = new AdaptiveLabel.AdaptiveLabelStyle(styleBase);
        styleName.fontColor = style.colorName;
        this.labelName = AdaptiveLabel.newInstance(styleName);
        this.cellClan = this.root.add(this.labelClan);
        this.cellName = this.root.add(this.labelName).padLeft(new Value() { // from class: mobi.sr.game.ui.UserNameLabel.1
            @Override // com.badlogic.gdx.scenes.scene2d.ui.Value
            public float get(Actor context) {
                return UserNameLabel.this.labelClan.getText().length() > 0 ? 8.0f : 0.0f;
            }
        });
        this.isVisibleClan = true;
    }

    public static UserNameLabel newInstance(UserNameLabelStyle style) {
        UserNameLabel instance = new UserNameLabel(style);
        return instance;
    }

    public static UserNameLabel newInstance() {
        return newInstance(UserNameLabelStyle.newDefault());
    }

    @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        UserInfo info = this.userInfo;
        if (info != null) {
            if (!this.isVisibleClan) {
                setUserClan(null);
            }
            if (info.getName() == null || info.getName().isEmpty()) {
                setUserName(String.valueOf(info.getId()));
                return;
            } else {
                setUserName(info.getName());
                return;
            }
        }
        setEmpty();
    }

    private void setUserName(String name) {
        this.labelName.setText(name);
    }

    private void setUserClan(String clan) {
        if (clan == null || clan.isEmpty()) {
            this.labelClan.setEmptyText();
        } else {
            this.labelClan.setFormatText("[%s]", clan);
        }
    }

    public void setUserInfo(UserInfo userInfo) {
        this.userInfo = userInfo;
        updateWidget();
    }

    public void setEmpty() {
        setUserClan(null);
        setUserName(null);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return this.root.getPrefWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.root.getPrefHeight();
    }

    public UserNameLabelStyle getStyle() {
        return this.style;
    }

    public void setStyle(UserNameLabelStyle style) {
        this.style = style;
        AdaptiveLabel.AdaptiveLabelStyle styleBase = new AdaptiveLabel.AdaptiveLabelStyle();
        styleBase.font = style.font;
        styleBase.fontSize = style.fontSize;
        AdaptiveLabel.AdaptiveLabelStyle styleClan = new AdaptiveLabel.AdaptiveLabelStyle(styleBase);
        styleClan.fontColor = style.colorClan;
        this.labelClan.setStyle(styleClan);
        AdaptiveLabel.AdaptiveLabelStyle styleName = new AdaptiveLabel.AdaptiveLabelStyle(styleBase);
        styleName.fontColor = style.colorName;
        this.labelName.setStyle(styleName);
    }

    public boolean isVisibleClan() {
        return this.isVisibleClan;
    }

    public void setVisibleClan(boolean isVisibleClan) {
        this.isVisibleClan = isVisibleClan;
    }

    public static class UserNameLabelStyle {
        public Color colorClan;
        public Color colorName;
        public DistanceFieldFont font;
        public float fontSize;

        public static UserNameLabelStyle newDefault() {
            UserNameLabelStyle style = new UserNameLabelStyle();
            style.font = SRGame.getInstance().getFontTahoma();
            style.colorClan = new Color(770703615);
            style.colorName = Color.WHITE;
            style.fontSize = 36.0f;
            return style;
        }
    }
}
