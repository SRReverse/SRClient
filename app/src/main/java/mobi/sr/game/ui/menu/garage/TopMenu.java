package mobi.sr.game.ui.menu.garage;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.Scaling;
import java.util.List;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.AbstractButton;
import mobi.sr.game.ui.AbstractGroupButton;
import mobi.sr.game.ui.IAbstractButton;
import mobi.sr.game.ui.IAbstractGroupButton;
import mobi.sr.game.ui.TopList;
import mobi.sr.game.ui.UIUtils;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.HExpandableContainer;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.SRScrollPane;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.logic.top.ITopListener;
import mobi.sr.logic.top.Top;
import mobi.sr.logic.top.TopItem;

/* JADX INFO: loaded from: classes3.dex */
public class TopMenu extends MenuBase implements Disposable, ITopListener {
    private Image background;
    private TopMenuListener listener;
    private RatingTopList ratingTopList;
    private TopScrollMenu title;

    public static abstract class TopMenuListener extends MenuBase.AbstractMenuBaseListener {
    }

    public TopMenu(GameStage stage) {
        super(stage, false);
        TextureAtlas atlas = SRGame.getInstance().getAtlasCommon();
        this.background = new Image();
        this.background.setRegion(atlas.findRegion("menu_bg_blue"));
        this.background.setFillParent(true);
        addActor(this.background);
        this.background.toBack();
        this.title = TopScrollMenu.newInstance();
        addActor(this.title);
        this.ratingTopList = RatingTopList.newInstance();
        addActor(this.ratingTopList);
        addListeners();
    }

    private void addListeners() {
        this.title.setListener(new TopScrollMenu.TopScrollMenuListener() { // from class: mobi.sr.game.ui.menu.garage.TopMenu.1
            @Override // mobi.sr.game.ui.menu.garage.TopMenu.TopScrollMenu.TopScrollMenuListener
            public void buttonSelected(TopScrollButton button) {
                TopScrollButton.TopScrollButtonType type = button.getType();
                TopMenu.this.switchTop(type, true);
            }
        });
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        float width = getWidth();
        float height = getHeight();
        this.background.setAlpha(0.0f);
        this.title.setSize(width, this.title.getPrefHeight());
        this.title.setPosition(0.0f, height);
        this.ratingTopList.setSize(width - 32.0f, height - this.title.getPrefHeight());
        this.ratingTopList.setPosition(16.0f, -this.ratingTopList.getHeight());
        this.background.addAction(transparent000Action());
        this.title.addAction(moveToAction(0.0f, height - this.title.getPrefHeight()));
        this.ratingTopList.addAction(moveToAction(16.0f, 16.0f));
        TopScrollButton.TopScrollButtonType type = this.title.getChecked().getType();
        switchTop(type, false);
        Top top = SRGame.getInstance().getUser().getTop();
        this.ratingTopList.setRating(top.getRating(), top.getMinRating(), top.getMaxRating());
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float height = getHeight();
        this.background.addAction(transparent100Action());
        this.title.addAction(moveToAction(0.0f, height));
        this.ratingTopList.addAction(Actions.sequence(moveToAction(16.0f, -this.ratingTopList.getHeight()), Actions.run(new Runnable() { // from class: mobi.sr.game.ui.menu.garage.TopMenu.2
            @Override // java.lang.Runnable
            public void run() {
                TopMenu.this.ratingTopList.clearList();
            }
        })));
    }

    @Override // mobi.sr.logic.top.ITopListener
    public void onPlaceChanged(int place) {
    }

    @Override // mobi.sr.logic.top.ITopListener
    public void onRatingChanged(int rating) {
        Top top = SRGame.getInstance().getUser().getTop();
        this.ratingTopList.setRating(rating, top.getMinRating(), top.getMaxRating());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void switchTop(TopScrollButton.TopScrollButtonType type, boolean animate) {
        Top top = SRGame.getInstance().getUser().getTop();
        switch (type) {
            case TOP_PLAYERS:
                this.ratingTopList.setTop(top.getPointsTop(), false, false);
                break;
            case TOP_RATING:
                this.ratingTopList.setTop(top.getRatingTop(), true, false);
                break;
            case TOP_TIME_A:
                this.ratingTopList.setTop(top.getTimeTopA(), false, true);
                break;
            case TOP_TIME_B:
                this.ratingTopList.setTop(top.getTimeTopB(), false, true);
                break;
            case TOP_TIME_C:
                this.ratingTopList.setTop(top.getTimeTopC(), false, true);
                break;
            case TOP_TIME_D:
                this.ratingTopList.setTop(top.getTimeTopD(), false, true);
                break;
            case TOP_TIME_E:
                this.ratingTopList.setTop(top.getTimeTopE(), false, true);
                break;
            case TOP_TIME_F:
                this.ratingTopList.setTop(top.getTimeTopF(), false, true);
                break;
            case TOP_TIME_G:
                this.ratingTopList.setTop(top.getTimeTopG(), false, true);
                break;
            case TOP_TIME_H:
                this.ratingTopList.setTop(top.getTimeTopH(), false, true);
                break;
            case TOP_TIME_I:
                this.ratingTopList.setTop(top.getTimeTopI(), false, true);
                break;
            case TOP_TIME_J:
                this.ratingTopList.setTop(top.getTimeTopJ(), false, true);
                break;
            case TOP_TIME_K:
                this.ratingTopList.setTop(top.getTimeTopK(), false, true);
                break;
            case TOP_TIME_L:
                this.ratingTopList.setTop(top.getTimeTopL(), false, true);
                break;
        }
        if (animate) {
            this.ratingTopList.foldAnimate();
        } else {
            this.ratingTopList.fold();
        }
    }

    public void setListener(TopMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        this.ratingTopList.dispose();
    }

    public static class RatingTopList extends Container implements Disposable {
        private RatingLine ratingLine;
        private HExpandableContainer<RatingLine> ratingLineContainer;
        private TopList topList;
        private Table root = new Table();

        public RatingTopList() {
            this.root.setFillParent(true);
            addActor(this.root);
            this.ratingLine = RatingLine.newInstance();
            this.ratingLineContainer = new HExpandableContainer<>(this.ratingLine);
            this.topList = TopList.newInstance();
            this.root.add(this.ratingLineContainer).growX().padBottom(8.0f).row();
            this.root.add(this.topList).grow();
        }

        public static RatingTopList newInstance() {
            RatingTopList instance = new RatingTopList();
            return instance;
        }

        public void fold() {
            this.ratingLineContainer.fold();
        }

        public void foldAnimate() {
            this.ratingLineContainer.foldAnimate();
        }

        public void expand() {
            this.ratingLineContainer.expand();
        }

        public void expandAnimate() {
            this.ratingLineContainer.expandAnimate();
        }

        public void setTop(List<TopItem> list, boolean isVisibleRating, boolean isVisisbleTime) {
            this.topList.setTop(list, isVisibleRating, isVisisbleTime);
        }

        public void clearList() {
            this.topList.clearList();
        }

        public void setRating(int rating, int minRating, int maxRating) {
            this.ratingLine.setRating(rating, minRating, maxRating);
        }

        @Override // com.badlogic.gdx.utils.Disposable
        public void dispose() {
            this.topList.dispose();
        }
    }

    public static class RatingLine extends Container {
        private Image current;
        private AdaptiveLabel labelYourPlace;
        private Image left;
        private Image middle;
        private float percent;
        private Image right;
        private Table root;

        private RatingLine() {
            TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
            DistanceFieldFont fontNeuropol = SRGame.getInstance().getFontNeuropol();
            this.root = new Table();
            this.root.setFillParent(true);
            addActor(this.root);
            this.left = new Image();
            this.left.setRegion(atlasCommon.findRegion("top_rating_line_left"));
            this.middle = new Image();
            this.middle.setRegion(atlasCommon.findRegion("top_rating_line_middle"));
            this.middle.setScaling(Scaling.stretch);
            this.right = new Image();
            this.right.setRegion(atlasCommon.findRegion("top_rating_line_right"));
            this.current = new Image();
            this.current.setRegion(atlasCommon.findRegion("top_rating_line_current"));
            this.current.pack();
            addActor(this.current);
            AdaptiveLabel.AdaptiveLabelStyle styleYourPlace = new AdaptiveLabel.AdaptiveLabelStyle();
            styleYourPlace.font = fontNeuropol;
            styleYourPlace.fontColor = new Color(15072767);
            styleYourPlace.fontSize = 24.0f;
            styleYourPlace.background = new TextureRegionDrawable(atlasCommon.findRegion("top_your_place_bg"));
            this.labelYourPlace = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_TOP_MENU_YOUR_PLACE", new Object[0]), styleYourPlace);
            this.labelYourPlace.setAlignment(1);
            this.root.add(this.left);
            this.root.add(this.middle).grow();
            this.root.add(this.right).row();
            this.root.add(this.labelYourPlace).colspan(3).height(this.labelYourPlace.getPrefHeight() + 12.0f).growX();
            this.percent = 0.0f;
        }

        public static RatingLine newInstance() {
            RatingLine instance = new RatingLine();
            return instance;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public void layout() {
            super.layout();
            updatePosition();
        }

        private void updatePosition() {
            float width = getWidth();
            float height = getHeight();
            this.current.setPosition((width - this.current.getWidth()) * this.percent, 4.0f + height, 10);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.root.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.root.getPrefHeight();
        }

        public void setRating(int rating, int minRating, int maxRating) {
            float percent = (rating - minRating) / (maxRating - minRating);
            setPercent(percent);
        }

        private void setPercent(float percent) {
            this.percent = percent;
            updatePosition();
        }
    }

    public static class TopScrollMenu extends Container implements IAbstractGroupButton<TopScrollButton> {
        private AbstractGroupButton<TopScrollButton> abstractGroupButton;
        private Image background;
        private TopScrollButton buttonTopPlayers;
        private TopScrollButton buttonTopTimeA;
        private TopScrollButton buttonTopTimeB;
        private TopScrollButton buttonTopTimeC;
        private TopScrollButton buttonTopTimeD;
        private TopScrollButton buttonTopTimeE;
        private TopScrollButton buttonTopTimeF;
        private TopScrollButton buttonTopTimeG;
        private TopScrollButton buttonTopTimeH;
        private TopScrollButton buttonTopTimeI;
        private TopScrollButton buttonTopTimeJ;
        private TopScrollButton buttonTopTimeK;
        private TopScrollButton buttonTopTimeL;
        private TopScrollMenuListener listener;
        private SRScrollPane pane;
        private Table root;

        public interface TopScrollMenuListener {
            void buttonSelected(TopScrollButton topScrollButton);
        }

        private TopScrollMenu() {
            TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
            this.background = new Image();
            this.background.setFillParent(true);
            this.background.setPatch(atlasCommon.createPatch("menu_title_bg_blue"));
            this.buttonTopPlayers = TopScrollButton.newInstance(TopScrollButton.TopScrollButtonType.TOP_PLAYERS);
            this.buttonTopTimeA = TopScrollButton.newInstance(TopScrollButton.TopScrollButtonType.TOP_TIME_A);
            this.buttonTopTimeB = TopScrollButton.newInstance(TopScrollButton.TopScrollButtonType.TOP_TIME_B);
            this.buttonTopTimeC = TopScrollButton.newInstance(TopScrollButton.TopScrollButtonType.TOP_TIME_C);
            this.buttonTopTimeD = TopScrollButton.newInstance(TopScrollButton.TopScrollButtonType.TOP_TIME_D);
            this.buttonTopTimeE = TopScrollButton.newInstance(TopScrollButton.TopScrollButtonType.TOP_TIME_E);
            this.buttonTopTimeF = TopScrollButton.newInstance(TopScrollButton.TopScrollButtonType.TOP_TIME_F);
            this.buttonTopTimeG = TopScrollButton.newInstance(TopScrollButton.TopScrollButtonType.TOP_TIME_G);
            this.buttonTopTimeH = TopScrollButton.newInstance(TopScrollButton.TopScrollButtonType.TOP_TIME_H);
            this.buttonTopTimeI = TopScrollButton.newInstance(TopScrollButton.TopScrollButtonType.TOP_TIME_I);
            this.buttonTopTimeJ = TopScrollButton.newInstance(TopScrollButton.TopScrollButtonType.TOP_TIME_J);
            this.buttonTopTimeK = TopScrollButton.newInstance(TopScrollButton.TopScrollButtonType.TOP_TIME_K);
            this.buttonTopTimeL = TopScrollButton.newInstance(TopScrollButton.TopScrollButtonType.TOP_TIME_L);
            addActor(this.background);
            this.root = new Table();
            this.root.defaults().grow().uniformX();
            this.root.add(this.buttonTopPlayers).padLeft(25.0f).padRight(25.0f);
            this.root.add(this.buttonTopTimeA).padLeft(25.0f).padRight(25.0f);
            this.root.add(this.buttonTopTimeB).padLeft(25.0f).padRight(25.0f);
            this.root.add(this.buttonTopTimeC).padLeft(25.0f).padRight(25.0f);
            this.root.add(this.buttonTopTimeD).padLeft(25.0f).padRight(25.0f);
            this.root.add(this.buttonTopTimeE).padLeft(25.0f).padRight(25.0f);
            this.root.add(this.buttonTopTimeG).padLeft(25.0f).padRight(25.0f);
            this.root.add(this.buttonTopTimeH).padLeft(25.0f).padRight(25.0f);
            this.root.add(this.buttonTopTimeI).padLeft(25.0f).padRight(25.0f);
            this.root.add(this.buttonTopTimeJ).padLeft(25.0f).padRight(25.0f);
            this.root.add(this.buttonTopTimeK).padLeft(25.0f).padRight(25.0f);
            this.root.add(this.buttonTopTimeL).padLeft(25.0f).padRight(25.0f);
            this.root.add(this.buttonTopTimeF).padLeft(25.0f).padRight(25.0f);
            this.root.padLeft(20.0f).padRight(20.0f);
            this.pane = new SRScrollPane(this.root);
            this.pane.setFillParent(true);
            addActor(this.pane);
            this.abstractGroupButton = new AbstractGroupButton<>(false);
            this.abstractGroupButton.addButton(this.buttonTopPlayers);
            this.abstractGroupButton.addButton(this.buttonTopTimeA);
            this.abstractGroupButton.addButton(this.buttonTopTimeB);
            this.abstractGroupButton.addButton(this.buttonTopTimeC);
            this.abstractGroupButton.addButton(this.buttonTopTimeD);
            this.abstractGroupButton.addButton(this.buttonTopTimeE);
            this.abstractGroupButton.addButton(this.buttonTopTimeF);
            this.abstractGroupButton.addButton(this.buttonTopTimeG);
            this.abstractGroupButton.addButton(this.buttonTopTimeH);
            this.abstractGroupButton.addButton(this.buttonTopTimeI);
            this.abstractGroupButton.addButton(this.buttonTopTimeJ);
            this.abstractGroupButton.addButton(this.buttonTopTimeK);
            this.abstractGroupButton.addButton(this.buttonTopTimeL);
            addListeners();
        }

        private void addListeners() {
            this.abstractGroupButton.setListener(new UIUtils.ChangeListener<TopScrollButton>() { // from class: mobi.sr.game.ui.menu.garage.TopMenu.TopScrollMenu.1
                @Override // mobi.sr.game.ui.UIUtils.ChangeListener
                public void onChanged(TopScrollButton sender) {
                    if (TopScrollMenu.this.listener != null) {
                        TopScrollMenu.this.listener.buttonSelected(sender);
                    }
                }
            });
        }

        public static TopScrollMenu newInstance() {
            TopScrollMenu instance = new TopScrollMenu();
            return instance;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.background.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return Math.max(super.getPrefHeight(), 120.0f);
        }

        public void setListener(TopScrollMenuListener listener) {
            this.listener = listener;
        }

        @Override // mobi.sr.game.ui.IAbstractGroupButton
        public void addButton(TopScrollButton button) {
            this.abstractGroupButton.addButton(button);
        }

        @Override // mobi.sr.game.ui.IAbstractGroupButton
        public void removeButton(TopScrollButton button) {
            this.abstractGroupButton.removeButton(button);
        }

        @Override // mobi.sr.game.ui.IAbstractGroupButton
        public TopScrollButton getChecked() {
            return (TopScrollButton) this.abstractGroupButton.getChecked();
        }

        @Override // mobi.sr.game.ui.IAbstractGroupButton
        public void setChecked(TopScrollButton button) {
            this.abstractGroupButton.setChecked(button);
        }

        @Override // mobi.sr.game.ui.IAbstractGroupButton
        public void setChecked(TopScrollButton button, boolean notify) {
            this.abstractGroupButton.setChecked(button, notify);
        }

        @Override // mobi.sr.game.ui.IAbstractGroupButton
        public void setListener(UIUtils.ChangeListener<TopScrollButton> listener) {
            this.abstractGroupButton.setListener(listener);
        }

        @Override // mobi.sr.game.ui.IAbstractGroupButton
        public UIUtils.ChangeListener<?> getListener() {
            return this.abstractGroupButton.getListener();
        }
    }

    public static class TopScrollButton extends Container implements IAbstractButton {
        private final AbstractButton abstractButton;
        private AdaptiveLabel label;
        private Sound soundClick;
        private AdaptiveLabel.AdaptiveLabelStyle styleDown;
        private AdaptiveLabel.AdaptiveLabelStyle styleUp;
        private TopScrollButtonType type;

        public enum TopScrollButtonType {
            TOP_PLAYERS("L_TOP_MENU_TOP_PLAYER"),
            TOP_RATING("L_TOP_MENU_TOP_RATING"),
            TOP_TIME("L_TOP_MENU_TOP_TIME"),
            TOP_TIME_A("L_TOP_MENU_TOP_TIME_A"),
            TOP_TIME_B("L_TOP_MENU_TOP_TIME_B"),
            TOP_TIME_C("L_TOP_MENU_TOP_TIME_C"),
            TOP_TIME_D("L_TOP_MENU_TOP_TIME_D"),
            TOP_TIME_E("L_TOP_MENU_TOP_TIME_E"),
            TOP_TIME_F("L_TOP_MENU_TOP_TIME_F"),
            TOP_TIME_G("L_TOP_MENU_TOP_TIME_G"),
            TOP_TIME_H("L_TOP_MENU_TOP_TIME_H"),
            TOP_TIME_I("L_TOP_MENU_TOP_TIME_I"),
            TOP_TIME_J("L_TOP_MENU_TOP_TIME_J"),
            TOP_TIME_K("L_TOP_MENU_TOP_TIME_K"),
            TOP_TIME_L("L_TOP_MENU_TOP_TIME_L");

            public String key;

            TopScrollButtonType(String key) {
                this.key = key;
            }
        }

        private TopScrollButton(TopScrollButtonType type) {
            this.type = type;
            DistanceFieldFont fontNeuropol = SRGame.getInstance().getFontNeuropol();
            this.soundClick = SRGame.getInstance().getSound(SRSounds.BUTTON_CLICK);
            this.abstractButton = new AbstractButton();
            AdaptiveLabel.AdaptiveLabelStyle styleBase = new AdaptiveLabel.AdaptiveLabelStyle();
            styleBase.font = fontNeuropol;
            styleBase.fontSize = 32.0f;
            this.styleUp = new AdaptiveLabel.AdaptiveLabelStyle(styleBase);
            this.styleUp.fontColor = new Color(2105646847);
            this.styleDown = new AdaptiveLabel.AdaptiveLabelStyle(styleBase);
            this.styleDown.fontColor = Color.WHITE;
            this.label = AdaptiveLabel.newInstance(SRGame.getInstance().getString(type.key, new Object[0]), this.styleUp);
            this.label.setFillParent(true);
            this.label.setAlignment(1);
            addActor(this.label);
            addListeners();
        }

        private void addListeners() {
            addListener(new ClickListener() { // from class: mobi.sr.game.ui.menu.garage.TopMenu.TopScrollButton.1
                @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
                public void clicked(InputEvent event, float x, float y) {
                    if (!TopScrollButton.this.isChecked()) {
                        TopScrollButton.this.setChecked(true);
                        if (TopScrollButton.this.soundClick != null) {
                            TopScrollButton.this.soundClick.play();
                        }
                    }
                }
            });
            this.abstractButton.setListener(new UIUtils.ChangeListener<IAbstractButton>() { // from class: mobi.sr.game.ui.menu.garage.TopMenu.TopScrollButton.2
                @Override // mobi.sr.game.ui.UIUtils.ChangeListener
                public void onChanged(IAbstractButton sender) {
                    if (TopScrollButton.this.isChecked()) {
                        TopScrollButton.this.label.setStyle(TopScrollButton.this.styleDown);
                    } else {
                        TopScrollButton.this.label.setStyle(TopScrollButton.this.styleUp);
                    }
                }
            });
        }

        public static TopScrollButton newInstance(TopScrollButtonType type) {
            TopScrollButton instance = new TopScrollButton(type);
            return instance;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.label.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.label.getPrefHeight();
        }

        @Override // mobi.sr.game.ui.IAbstractButton
        public void setChecked(boolean checked) {
            this.abstractButton.setChecked(checked);
        }

        @Override // mobi.sr.game.ui.IAbstractButton
        public void setChecked(boolean checked, boolean notify) {
            this.abstractButton.setChecked(checked, notify);
        }

        @Override // mobi.sr.game.ui.IAbstractButton
        public boolean isChecked() {
            return this.abstractButton.isChecked();
        }

        @Override // mobi.sr.game.ui.IAbstractButton
        public void setGroup(IAbstractGroupButton<?> group) {
            this.abstractButton.setGroup(group);
        }

        @Override // mobi.sr.game.ui.IAbstractButton
        public IAbstractGroupButton<?> getGroup() {
            return this.abstractButton.getGroup();
        }

        @Override // mobi.sr.game.ui.IAbstractButton
        public void setListener(UIUtils.ChangeListener<IAbstractButton> listener) {
            this.abstractButton.setListener(listener);
        }

        @Override // mobi.sr.game.ui.IAbstractButton
        public UIUtils.ChangeListener<IAbstractButton> getListener() {
            return this.abstractButton.getListener();
        }

        @Override // mobi.sr.game.ui.IAbstractButton
        public int getBId() {
            return this.abstractButton.getBId();
        }

        @Override // mobi.sr.game.ui.IAbstractButton
        public void setBId(int bId) {
            this.abstractButton.setBId(bId);
        }

        @Override // mobi.sr.game.ui.IAbstractButton
        public boolean buttonEquals(IAbstractButton obj) {
            return this.abstractButton.buttonEquals(obj);
        }

        public TopScrollButtonType getType() {
            return this.type;
        }
    }
}
