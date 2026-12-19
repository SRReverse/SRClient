package mobi.sr.game.ui.challenge;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Disableable;
import mobi.sr.common.enums.Day;
import mobi.sr.common.enums.DriveType;
import mobi.sr.game.SRGame;
import mobi.sr.game.logic.CarClasses;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.ui.WheelDrive;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.logic.challenge.BaseChallenge;
import mobi.sr.logic.challenge.ChallengeItem;

/* JADX INFO: loaded from: classes3.dex */
public class ChallengeWidget extends Container implements Disableable {
    private Image background;
    private ChallengeItem challengeItem;
    private ClickListener clickListener;
    private Image imageClass;
    private WheelDrive imageDriveType;
    private boolean isDisabled;
    private AdaptiveLabel labelName;
    private AdaptiveLabel labelTime;
    private ChallengeWidgetListener listener;
    private Sound soundClick;
    private Table table;

    public interface ChallengeWidgetListener {
        void clicked(ChallengeWidget challengeWidget);
    }

    private ChallengeWidget() {
        DistanceFieldFont fontNeuropol = SRGame.getInstance().getFontNeuropol();
        this.soundClick = SRGame.getInstance().getSound(SRSounds.BUTTON_CLICK);
        this.background = new Image();
        this.background.setFillParent(true);
        this.background.setMinPref(true);
        addActor(this.background);
        AdaptiveLabel.AdaptiveLabelStyle styleName = new AdaptiveLabel.AdaptiveLabelStyle();
        styleName.font = fontNeuropol;
        styleName.fontColor = Color.WHITE;
        styleName.fontSize = 28.0f;
        this.labelName = AdaptiveLabel.newInstance(styleName);
        this.labelName.setAlignment(1);
        addActor(this.labelName);
        this.imageDriveType = WheelDrive.newInstance();
        this.imageDriveType.setMinPref(true);
        AdaptiveLabel.AdaptiveLabelStyle styleTime = new AdaptiveLabel.AdaptiveLabelStyle();
        styleTime.font = fontNeuropol;
        styleTime.fontColor = Color.WHITE;
        styleTime.fontSize = 24.0f;
        this.labelTime = AdaptiveLabel.newInstance(styleTime);
        this.labelTime.setAlignment(1);
        this.imageClass = new Image();
        this.imageClass.setMinPref(true);
        this.table = new Table();
        this.table.add(this.imageDriveType).size(100.0f).padLeft(8.0f);
        this.table.add(this.labelTime).padLeft(8.0f).padRight(8.0f).expand();
        this.table.add(this.imageClass).size(100.0f).padRight(8.0f);
        addActor(this.table);
        this.isDisabled = false;
        this.challengeItem = null;
        addListeners();
    }

    private void addListeners() {
        ClickListener clickListener = new ClickListener() { // from class: mobi.sr.game.ui.challenge.ChallengeWidget.1
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (!ChallengeWidget.this.isDisabled) {
                    if (ChallengeWidget.this.soundClick != null) {
                        ChallengeWidget.this.soundClick.play();
                    }
                    if (ChallengeWidget.this.listener != null) {
                        ChallengeWidget.this.listener.clicked(ChallengeWidget.this);
                    }
                }
            }
        };
        this.clickListener = clickListener;
        addListener(clickListener);
    }

    public static ChallengeWidget newInstance(ChallengeItem challengeItem) {
        ChallengeWidget instance = new ChallengeWidget();
        instance.setChallengeItem(challengeItem);
        return instance;
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        updateWidget();
    }

    @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        if (this.challengeItem != null) {
            if (this.challengeItem.isActive()) {
                setDisabled(false);
                if (this.challengeItem.getTryes() <= 0) {
                    this.labelTime.setText(SRGame.getInstance().getString("L_CHALLENGE_WIDGET_NO_ATTEMPTS", new Object[0]));
                    return;
                } else if (this.challengeItem.getTimer() > 0) {
                    this.labelTime.setText(SRUtils.formatRemainTime(this.challengeItem.getTimer()));
                    return;
                } else {
                    this.labelTime.setText(SRGame.getInstance().getString("L_CHALLENGE_WIDGET_START", new Object[0]));
                    return;
                }
            }
            setDisabled(true);
            Day day = this.challengeItem.getDay();
            if (day != null) {
                this.labelTime.setFormatText(SRGame.getInstance().getString("L_DAY_" + day.getId() + "_SN", new Object[0]), new Object[0]);
                return;
            } else {
                this.labelTime.setEmptyText();
                return;
            }
        }
        setDisabled(true);
        this.labelTime.setEmptyText();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        setOrigin(getWidth() * 0.5f, 0.0f);
        this.labelName.setBounds(18.0f, 663.0f, 416.0f, 73.0f);
        this.table.setBounds(20.0f, 40.0f, 412.0f, 125.0f);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        if (this.isDisabled) {
            ShaderProgram lastShader = batch.getShader();
            batch.setShader(SRGame.getInstance().getShaderGray());
            super.draw(batch, parentAlpha);
            batch.setShader(lastShader);
            return;
        }
        if (this.clickListener.isVisualPressed()) {
            setScale(0.95f);
            moveBy(0.0f, -8.0f);
            super.draw(batch, parentAlpha);
            setScale(1.0f);
            moveBy(-0.0f, 8.0f);
            return;
        }
        super.draw(batch, parentAlpha);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return 453.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return 773.0f;
    }

    public void setListener(ChallengeWidgetListener listener) {
        this.listener = listener;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.Disableable
    public void setDisabled(boolean isDisabled) {
        this.isDisabled = isDisabled;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.Disableable
    public boolean isDisabled() {
        return this.isDisabled;
    }

    public void setChallengeItem(ChallengeItem challengeItem) {
        this.challengeItem = challengeItem;
        if (challengeItem != null) {
            BaseChallenge base = challengeItem.getBase();
            TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
            TextureAtlas atlasChallenge = SRGame.getInstance().getAtlas("atlas/Challenge.pack");
            this.background.setRegion(atlasChallenge.findRegion(base.getImage()));
            this.labelName.setText(SRGame.getInstance().getChallengeName(base.getBaseId()));
            if (challengeItem.isDriveLimited()) {
                this.imageDriveType.setDriveType(challengeItem.getDrive());
            } else {
                this.imageDriveType.setDriveType(DriveType.ALL);
            }
            if (challengeItem.isClassLimited()) {
                this.imageClass.setRegion(atlasCommon.findRegion(CarClasses.getClassLargeIcon(challengeItem.getCarClass())));
            } else {
                this.imageClass.setEmpty();
            }
        } else {
            this.background.setEmpty();
            this.labelName.setEmptyText();
            this.imageDriveType.setType(null);
            this.labelTime.setEmptyText();
            this.imageClass.setEmpty();
        }
        updateWidget();
    }

    public ChallengeItem getChallengeItem() {
        return this.challengeItem;
    }
}
