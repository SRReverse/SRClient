package mobi.sr.game.ui;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import java.util.List;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.AdaptiveScaleContainer;
import mobi.sr.game.ui.base.BackgroundTable;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.logic.race.RaceResult;
import mobi.sr.logic.race.RaceType;
import mobi.sr.logic.race.enemies.Enemy;

/* JADX INFO: loaded from: classes3.dex */
public class EnemyInfoWidget extends BackgroundTable implements Disposable {
    private static final float CLICK_SCALE = 0.95f;
    private Avatar avatar;
    private ClickListener clickListener;
    private AdaptiveScaleContainer containerLabelName;
    private boolean dirty;
    private Drawable drawableBgDown;
    private Drawable drawableBgDownDisabled;
    private Drawable drawableBgUp;
    private Drawable drawableBgUpDisabled;
    private Enemy enemy;
    private Image imageArrow1;
    private Image imageArrow2;
    private AdaptiveLabel labelHp;
    private AdaptiveLabel labelName;
    private AdaptiveLabel labelPlace;
    private EnemyInfoWidgetListener listener;
    private Mark[] marks;
    private RaceType raceType;
    private Sound soundClick;
    private Table tableMarks;
    private Table tableProps;
    private Table tableRight;

    public interface EnemyInfoWidgetListener {
        void clicked(EnemyInfoWidget enemyInfoWidget);
    }

    private EnemyInfoWidget(RaceType raceType) {
        TextureAtlas atlasEnemy = SRGame.getInstance().getAtlas("atlas/Enemy.pack");
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        AdaptiveLabel.AdaptiveLabelStyle style = new AdaptiveLabel.AdaptiveLabelStyle();
        style.font = fontTahoma;
        style.fontColor = Color.BLACK;
        style.fontSize = 36.0f;
        this.drawableBgUp = new TextureRegionDrawable(atlasEnemy.findRegion("enemy_info_bg_up"));
        this.drawableBgDown = new TextureRegionDrawable(atlasEnemy.findRegion("enemy_info_bg_down"));
        this.drawableBgUpDisabled = new TextureRegionDrawable(atlasEnemy.findRegion("enemy_info_bg_disabled_up"));
        this.drawableBgDownDisabled = new TextureRegionDrawable(atlasEnemy.findRegion("enemy_info_bg_disabled_down"));
        setDrawable(this.drawableBgUp);
        this.avatar = new Avatar();
        this.avatar.setMask(atlasEnemy.findRegion("enemy_info_avatar_mask"));
        this.tableRight = new Table();
        this.tableProps = new Table();
        this.labelHp = AdaptiveLabel.newInstance(style);
        this.tableMarks = new Table();
        this.tableMarks.defaults().size(40.0f).pad(4.0f);
        this.marks = new Mark[3];
        for (int i = 0; i < 3; i++) {
            Mark mark = Mark.newInstance();
            this.marks[i] = mark;
            this.tableMarks.add(mark);
        }
        this.labelPlace = AdaptiveLabel.newInstance(style);
        this.tableRight.add(this.tableProps).height(50.0f).padBottom(2.0f).growX().row();
        this.labelName = AdaptiveLabel.newInstance(style);
        this.labelName.setAlignment(9);
        this.labelName.setWrap(true);
        this.containerLabelName = new AdaptiveScaleContainer(this.labelName);
        this.containerLabelName.setFillX(true);
        this.containerLabelName.setAlign(9);
        this.tableRight.add(this.containerLabelName).height(90.0f).growX();
        this.soundClick = SRGame.getInstance().getSound(SRSounds.BUTTON_CLICK);
        this.raceType = raceType;
        this.enemy = null;
        Table root = getRoot();
        root.padTop(56.0f).padBottom(25.0f).padLeft(16.0f).padRight(180.0f);
        root.add(this.avatar).padTop(3.0f).padBottom(3.0f).padLeft(3.0f).padRight(3.0f);
        root.add(this.tableRight).padLeft(27.0f).grow();
        pack();
        this.imageArrow2 = new Image();
        this.imageArrow2.setRegion(atlasEnemy.findRegion("enemy_info_arrow"));
        this.imageArrow2.setSize(this.imageArrow2.getPrefWidth() * 0.5f, this.imageArrow2.getPrefHeight() * 0.5f);
        addActor(this.imageArrow2);
        this.imageArrow1 = new Image();
        this.imageArrow1.setRegion(atlasEnemy.findRegion("enemy_info_arrow"));
        this.imageArrow1.pack();
        addActor(this.imageArrow1);
        Image a1 = this.imageArrow1;
        Image a2 = this.imageArrow2;
        a1.setPosition(490.0f, 6.0f);
        a2.setPosition((a1.getX(1) - a2.getWidth()) - 20.0f, (a1.getY(1) - (a2.getHeight() * 0.5f)) + 2.0f);
        addListeners();
    }

    private void addListeners() {
        this.clickListener = new ClickListener() { // from class: mobi.sr.game.ui.EnemyInfoWidget.1
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (EnemyInfoWidget.this.soundClick != null) {
                    EnemyInfoWidget.this.soundClick.play();
                }
                if (EnemyInfoWidget.this.listener != null) {
                    EnemyInfoWidget.this.listener.clicked(EnemyInfoWidget.this);
                }
            }
        };
        addListener(this.clickListener);
    }

    public static EnemyInfoWidget newInstance(RaceType raceType) {
        EnemyInfoWidget instance = new EnemyInfoWidget(raceType);
        return instance;
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        if (this.clickListener.isVisualPressed()) {
            setScale(CLICK_SCALE);
            if (isDisabled()) {
                setDrawable(this.drawableBgDownDisabled);
            } else {
                setDrawable(this.drawableBgDown);
            }
        } else {
            setScale(1.0f);
            if (isDisabled()) {
                setDrawable(this.drawableBgUpDisabled);
            } else {
                setDrawable(this.drawableBgUp);
            }
        }
        if (this.dirty) {
            this.dirty = false;
            updateWidget();
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        setOrigin(1);
    }

    public void playArrowAnimation(CompleteHandler handler) {
        Image a1 = this.imageArrow1;
        Image a2 = this.imageArrow2;
        a1.clearActions();
        a2.clearActions();
        a1.setPosition(490.0f, 6.0f);
        a2.setPosition((a1.getX(1) - a2.getWidth()) - 20.0f, (a1.getY(1) - (a2.getHeight() * 0.5f)) + 2.0f);
        a2.addAction(Actions.sequence(Actions.moveTo(a1.getX(1) - a2.getWidth(), a2.getY(), 0.2f, Interpolation.linear), Actions.moveTo((a1.getX(1) - a2.getWidth()) + 5.0f, a2.getY(), 0.05f, Interpolation.pow2Out), Actions.moveTo(a2.getX(), a2.getY(), 0.25f, Interpolation.pow2In)));
        a1.addAction(Actions.sequence(Actions.delay(0.2f), Actions.moveTo(a1.getX() + 15.0f, a1.getY(), 0.225f, Interpolation.pow2Out), Actions.moveTo(a1.getX(), a1.getY(), 0.225f, Interpolation.pow2In), SRActions.complete(handler)));
    }

    @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        Enemy enemy = this.enemy;
        if (enemy != null) {
            this.avatar.setAvatar(enemy.getInfo());
            this.labelName.setText(enemy.getInfo().getName());
            this.tableProps.clear();
            if (this.raceType == RaceType.RACE) {
                this.labelHp.setFormatText("%.0f %s", Float.valueOf(enemy.getCar().getHp() / (enemy.getCar().getCarMass() * 0.001f)), SRGame.getInstance().getString(PropertyType.HP.unit, new Object[0]));
                List<RaceResult> list = enemy.getRaceLog();
                for (int i = 0; i < this.marks.length; i++) {
                    if (list != null && i < list.size()) {
                        this.marks[i].setState(list.get(i));
                    } else {
                        this.marks[i].setState(Mark.MarkState.NONE);
                    }
                }
                this.tableProps.center();
                this.tableProps.add(this.labelHp);
                this.tableProps.add().expandX();
                this.tableProps.add(this.tableMarks);
            } else if (this.raceType == RaceType.POINTS) {
                this.labelPlace.setFormatText(SRGame.getInstance().getString("L_ENEMY_INFO_WIDGET_PLACE", new Object[0]), Integer.valueOf(enemy.getPlaceInTop()));
                this.tableProps.center();
                this.tableProps.left();
                this.tableProps.add(this.labelPlace);
            }
        } else {
            this.avatar.setEmpty();
            this.labelName.setEmptyText();
            this.tableProps.clear();
        }
        if (isDisabled()) {
            setDrawable(this.drawableBgUpDisabled);
            this.imageArrow1.setVisible(false);
            this.imageArrow2.setVisible(false);
        } else {
            setDrawable(this.drawableBgUp);
            this.imageArrow1.setVisible(true);
            this.imageArrow2.setVisible(true);
        }
    }

    public Enemy getEnemy() {
        return this.enemy;
    }

    public void setEnemy(Enemy enemy) {
        this.enemy = enemy;
        this.dirty = true;
    }

    public void setListener(EnemyInfoWidgetListener listener) {
        this.listener = listener;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        if (this.avatar != null) {
            this.avatar.remove();
            this.avatar.dispose();
            this.avatar = null;
        }
    }

    public boolean isDisabled() {
        return this.enemy == null || !this.enemy.isCanRace();
    }

    public static class Mark extends Container {
        private Image empty;
        private Image loss;
        private MarkState state;
        private Image win;

        public enum MarkState {
            NONE,
            WIN,
            LOSS,
            DRAW
        }

        private Mark() {
            TextureAtlas atlasEnemy = SRGame.getInstance().getAtlas("atlas/Enemy.pack");
            this.empty = new Image();
            this.empty.setFillParent(true);
            this.empty.setRegion(atlasEnemy.findRegion("enemy_info_mark_empty"));
            addActor(this.empty);
            this.win = new Image();
            this.win.setFillParent(true);
            this.win.setRegion(atlasEnemy.findRegion("enemy_info_mark_win"));
            this.win.setVisible(false);
            addActor(this.win);
            this.loss = new Image();
            this.loss.setFillParent(true);
            this.loss.setRegion(atlasEnemy.findRegion("enemy_info_mark_lose"));
            this.loss.setVisible(false);
            addActor(this.loss);
            this.state = MarkState.NONE;
        }

        public static Mark newInstance() {
            Mark instance = new Mark();
            return instance;
        }

        public MarkState getState() {
            return this.state;
        }

        public void setState(RaceResult raceResult) {
            switch (raceResult) {
                case DRAW:
                    setState(MarkState.DRAW);
                    break;
                case LOST:
                    setState(MarkState.LOSS);
                    break;
                case WIN:
                    setState(MarkState.WIN);
                    break;
                default:
                    setState(MarkState.NONE);
                    break;
            }
        }

        public void setState(MarkState state) {
            this.state = state;
            this.win.setVisible(false);
            this.loss.setVisible(false);
            if (this.state == MarkState.WIN) {
                this.win.setVisible(true);
            } else if (this.state == MarkState.LOSS) {
                this.loss.setVisible(true);
            } else if (this.state == MarkState.DRAW) {
                this.loss.setVisible(true);
            }
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.empty.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.empty.getPrefHeight();
        }
    }
}
