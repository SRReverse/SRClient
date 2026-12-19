package mobi.sr.game.ui.menu;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.ShopStage;
import mobi.sr.game.ui.ShopCarInfo;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.ImageButton;
import mobi.sr.game.ui.viewer.GarageViewerBase;
import mobi.sr.game.ui.viewer.base.CarEntity;
import mobi.sr.game.ui.viewer.base.WorldViewer;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.base.BaseCar;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class ShopMenu extends MenuBase implements IObserver {
    private ImageButton buttonNext;
    private ImageButton buttonPrev;
    private ShopCarInfo carInfo;
    private ShopHint hpShopHint;
    private boolean isFirstStart;
    private ShopViewerListener listener;
    private final ShopStage stage;
    private Vector2 vectmp;
    private ShopHint weightShopHint;
    private LengthShopHint wheelBaseShopHint;
    private static final Vector2 vec = new Vector2();

    public interface ShopViewerListener extends MenuBase.MenuBaseListener {
        void buyClicked();

        void nextClicked();

        void prevClicked();
    }

    public ShopMenu(ShopStage stage, boolean isFirstStart) {
        super(stage, false);
        this.stage = stage;
        this.isFirstStart = isFirstStart;
        TextureAtlas atlas = (TextureAtlas) SRGame.getInstance().getResource().get("atlas/Common.pack");
        DistanceFieldFont font = (DistanceFieldFont) SRGame.getInstance().getResource().get("fonts/tahoma.fnt");
        this.buttonPrev = ImageButton.newInstance(new TextureRegionDrawable(atlas.findRegion("button_shop_prev")), (Drawable) null);
        this.buttonPrev.setSize(this.buttonPrev.getPrefWidth(), this.buttonPrev.getPrefHeight());
        addActor(this.buttonPrev);
        this.buttonNext = ImageButton.newInstance(new TextureRegionDrawable(atlas.findRegion("button_shop_next")), (Drawable) null);
        this.buttonNext.setSize(this.buttonNext.getPrefWidth(), this.buttonNext.getPrefHeight());
        addActor(this.buttonNext);
        this.carInfo = ShopCarInfo.newInstance(atlas, font);
        this.carInfo.setPosition(getWidth() - this.carInfo.getWidth(), getHeight() - this.carInfo.getHeight());
        this.weightShopHint = ShopHint.newInstance();
        this.weightShopHint.setWidth(240.0f);
        addActor(this.weightShopHint);
        this.hpShopHint = ShopHint.newInstance();
        this.hpShopHint.setWidth(240.0f);
        addActor(this.hpShopHint);
        this.wheelBaseShopHint = LengthShopHint.newInstance();
        this.wheelBaseShopHint.setWidth(240.0f);
        addActor(this.carInfo);
        this.vectmp = new Vector2();
        addListeners();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void drawLine(Batch batch, TextureRegion region, float t, float x1, float y1, float x2, float y2) {
        vec.set(x2, y2);
        vec.sub(x1, y1);
        float len = vec.len();
        if (len < t) {
            len = t;
        }
        float rotate = vec.angle();
        batch.draw(region, x1 - (0.5f * t), y1 - (0.5f * t), t * 0.5f, t * 0.5f, len, t, 1.0f, 1.0f, rotate);
    }

    private void addListeners() {
        this.buttonPrev.addListener(new ClickListener() { // from class: mobi.sr.game.ui.menu.ShopMenu.1
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (ShopMenu.this.listener != null) {
                    ShopMenu.this.listener.prevClicked();
                }
            }
        });
        this.buttonNext.addListener(new ClickListener() { // from class: mobi.sr.game.ui.menu.ShopMenu.2
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (ShopMenu.this.listener != null) {
                    ShopMenu.this.listener.nextClicked();
                }
            }
        });
        this.carInfo.setListener(new ShopCarInfo.ShopCarInfoListener() { // from class: mobi.sr.game.ui.menu.ShopMenu.3
            @Override // mobi.sr.game.ui.ShopCarInfo.ShopCarInfoListener
            public void buyClicked() {
                if (ShopMenu.this.listener != null) {
                    ShopMenu.this.listener.buyClicked();
                }
            }
        });
    }

    @Override // mobi.sr.game.ui.menu.MenuBase, mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        boolean isReady = false;
        super.act(delta);
        GarageViewerBase viewer = this.stage.getViewer();
        CarEntity entity = viewer.getCarEntity();
        if (entity != null && entity.isCreated() && !entity.isDisposed()) {
            Vector2 rearWheelPos = entity.getCarData().getRearWheelBodyPosition();
            Vector2 frontWheelPos = entity.getCarData().getFrontWheelBodyPosition();
            if (rearWheelPos.x != 0.0f && rearWheelPos.y != 0.0f && frontWheelPos.x != 0.0f && frontWheelPos.y != 0.0f) {
                isReady = true;
            }
            if (isReady) {
                viewer.worldToActorCoordinates(this.vectmp, rearWheelPos);
                this.wheelBaseShopHint.setPoint1(this.vectmp.x, this.vectmp.y);
                viewer.worldToActorCoordinates(this.vectmp, frontWheelPos);
                this.wheelBaseShopHint.setPoint2(this.vectmp.x, this.vectmp.y);
                this.vectmp.set(entity.getCarRender().getHintWeight());
                this.vectmp.rotate(entity.getCarRender().getRotation());
                this.vectmp.add(entity.getPosition());
                viewer.worldToActorCoordinates(this.vectmp, this.vectmp.x, this.vectmp.y);
                this.weightShopHint.setPoint(this.vectmp.x, this.vectmp.y);
                this.vectmp.set(entity.getCarRender().getHintHp());
                this.vectmp.rotate(entity.getCarRender().getRotation());
                this.vectmp.add(entity.getPosition());
                viewer.worldToActorCoordinates(this.vectmp, this.vectmp.x, this.vectmp.y);
                this.hpShopHint.setPoint(this.vectmp.x, this.vectmp.y);
                this.wheelBaseShopHint.setVisible(true);
                this.weightShopHint.setVisible(true);
                this.hpShopHint.setVisible(true);
                return;
            }
            return;
        }
        this.wheelBaseShopHint.setVisible(false);
        this.weightShopHint.setVisible(false);
        this.hpShopHint.setVisible(false);
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        float width = getWidth();
        float height = getHeight();
        float ph = height - 150.0f;
        WorldViewer viewer = this.stage.getViewer();
        Vector2 vec2 = new Vector2();
        viewer.worldToActorCoordinates(vec2, 0.0f, 0.0f);
        float arrowY = vec2.y;
        this.buttonPrev.setPosition(-this.buttonPrev.getWidth(), arrowY);
        this.buttonNext.setPosition(width, arrowY);
        this.carInfo.setPosition(width, (height - this.carInfo.getHeight()) - 4.0f);
        this.wheelBaseShopHint.setPosition(((getBorderLeft() + getBorderRight()) - this.wheelBaseShopHint.getWidth()) * 0.5f, 128.0f);
        this.wheelBaseShopHint.setAlpha(0.0f);
        this.weightShopHint.setPosition(254.0f - this.weightShopHint.getWidth(), (ph - this.weightShopHint.getHeight()) - 32.0f);
        this.weightShopHint.setAlpha(0.0f);
        this.hpShopHint.setPosition(((width - this.carInfo.getWidth()) - this.hpShopHint.getWidth()) - 64.0f, (ph - (this.wheelBaseShopHint.getHeight() * 2.0f)) - 32.0f);
        this.hpShopHint.setAlpha(0.0f);
        this.carInfo.addAction(Actions.moveTo((width - this.carInfo.getWidth()) - 4.0f, (height - this.carInfo.getHeight()) - 4.0f, 0.2f, VISIBLE_INTERPOLATION));
        this.buttonPrev.addAction(moveToAction(16.0f, arrowY));
        this.buttonNext.addAction(moveToAction(((width - this.carInfo.getWidth()) - this.buttonNext.getWidth()) - 20.0f, arrowY));
        this.weightShopHint.addAction(transparent000Action());
        this.hpShopHint.addAction(transparent000Action());
        this.wheelBaseShopHint.addAction(transparent000Action());
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float width = getWidth();
        float height = getHeight();
        WorldViewer viewer = this.stage.getViewer();
        Vector2 vec2 = new Vector2();
        viewer.worldToActorCoordinates(vec2, 0.0f, 0.0f);
        float arrowY = vec2.y;
        this.carInfo.addAction(Actions.moveTo(width, (height - this.carInfo.getHeight()) - 2.0f, 0.2f, VISIBLE_INTERPOLATION));
        this.buttonPrev.addAction(Actions.moveTo(-this.buttonPrev.getWidth(), arrowY));
        this.buttonNext.addAction(Actions.moveTo(width, arrowY));
        this.weightShopHint.addAction(transparent100Action());
        this.hpShopHint.addAction(transparent100Action());
        this.wheelBaseShopHint.addAction(transparent100Action());
    }

    @Override // mobi.sr.game.utils.observer.IObserver
    public void onEvent(Object sender, int event, Object... objects) {
        if (sender instanceof User) {
            this.carInfo.updateWidget();
        }
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public float getBorderLeft() {
        return this.buttonPrev.getWidth() + 16.0f;
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public float getBorderRight() {
        return ((getWidth() - this.carInfo.getWidth()) - this.buttonNext.getWidth()) - 20.0f;
    }

    public ImageButton getButtonPrev() {
        return this.buttonPrev;
    }

    public ImageButton getButtonNext() {
        return this.buttonNext;
    }

    public void setCarInfo(BaseCar baseCar) {
        this.carInfo.setInfo(baseCar);
        if (baseCar != null) {
            this.weightShopHint.setText(String.format("%s %s", SRUtils.formatFloat2(baseCar.getCarMass()), SRGame.getInstance().getString("L_SHOP_MENU_UNIT_KG", new Object[0])));
            this.hpShopHint.setText(String.format("%s %s", SRUtils.formatFloat2(baseCar.getHp()), SRGame.getInstance().getString("L_SHOP_MENU_UNIT_HP", new Object[0])));
            this.wheelBaseShopHint.setText(String.format("%s %s", SRUtils.formatFloat2(baseCar.getChassisWidth()), SRGame.getInstance().getString("L_SHOP_MENU_UNIT_MM", new Object[0])));
        }
        this.weightShopHint.setVisible(false);
        this.hpShopHint.setVisible(false);
        this.wheelBaseShopHint.setVisible(false);
    }

    public void setListener(ShopViewerListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }

    public static class LengthShopHint extends ShopHintBase {
        private float pointX1;
        private float pointX2;
        private float pointY1;
        private float pointY2;
        private TextureRegion regionLine;
        private TextureRegion regionRound;

        private LengthShopHint() {
            TextureAtlas atlasShop = SRGame.getInstance().getAtlas("atlas/Shop.pack");
            this.regionRound = atlasShop.findRegion("shop_hint_round");
            this.regionLine = atlasShop.findRegion("shop_hint_line");
            this.pointX1 = 0.0f;
            this.pointY1 = 0.0f;
            this.pointX2 = 0.0f;
            this.pointY2 = 0.0f;
        }

        public static LengthShopHint newInstance() {
            LengthShopHint instance = new LengthShopHint();
            return instance;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
        public void draw(Batch batch, float parentAlpha) {
            float cx = getX(1);
            float cy = getY(1);
            float w2 = getWidth() * 0.5f;
            float h2 = getHeight() * 0.5f;
            float roundSize = this.regionRound.getRegionHeight();
            float lineSize = this.regionLine.getRegionHeight();
            batch.setColor(getColor());
            ShopMenu.drawLine(batch, this.regionLine, lineSize, cx - w2, cy, (0.5f * roundSize) + this.pointX1, cy);
            ShopMenu.drawLine(batch, this.regionLine, lineSize, cx + w2, cy, this.pointX2 - (0.5f * roundSize), cy);
            ShopMenu.drawLine(batch, this.regionLine, lineSize, this.pointX1, cy + (0.5f * roundSize), this.pointX1, this.pointY1);
            ShopMenu.drawLine(batch, this.regionLine, lineSize, this.pointX2, cy + (0.5f * roundSize), this.pointX2, this.pointY2);
            ShopMenu.drawLine(batch, this.regionLine, lineSize, this.pointX1 - (0.5f * roundSize), cy, (this.pointX1 - (0.5f * roundSize)) - h2, cy);
            ShopMenu.drawLine(batch, this.regionLine, lineSize, (0.5f * roundSize) + this.pointX2, cy, this.pointX2 + (0.5f * roundSize) + h2, cy);
            ShopMenu.drawLine(batch, this.regionLine, lineSize, this.pointX1, cy - (0.5f * roundSize), this.pointX1, (cy - (0.5f * roundSize)) - h2);
            ShopMenu.drawLine(batch, this.regionLine, lineSize, this.pointX2, cy - (0.5f * roundSize), this.pointX2, (cy - (0.5f * roundSize)) - h2);
            batch.draw(this.regionRound, this.pointX1 - (0.5f * roundSize), cy - (0.5f * roundSize), roundSize, roundSize);
            batch.draw(this.regionRound, this.pointX2 - (0.5f * roundSize), cy - (0.5f * roundSize), roundSize, roundSize);
            super.draw(batch, parentAlpha);
        }

        public void setPoint1(float pointX1, float pointY1) {
            this.pointX1 = pointX1;
            this.pointY1 = pointY1;
        }

        public float getPointX1() {
            return this.pointX1;
        }

        public float getPointY1() {
            return this.pointY1;
        }

        public void setPoint2(float pointX2, float pointY2) {
            this.pointX2 = pointX2;
            this.pointY2 = pointY2;
        }

        public float getPointX2() {
            return this.pointX2;
        }

        public float getPointY2() {
            return this.pointY2;
        }
    }

    public static class ShopHint extends ShopHintBase {
        private float pointX;
        private float pointY;
        private TextureRegion regionLine;
        private TextureRegion regionRound;
        private Vector2 vec;

        private ShopHint() {
            TextureAtlas atlasShop = SRGame.getInstance().getAtlas("atlas/Shop.pack");
            this.regionRound = atlasShop.findRegion("shop_hint_round");
            this.regionLine = atlasShop.findRegion("shop_hint_line");
            this.pointX = 0.0f;
            this.pointY = 0.0f;
            this.vec = new Vector2();
        }

        public static ShopHint newInstance() {
            ShopHint instance = new ShopHint();
            return instance;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
        public void draw(Batch batch, float parentAlpha) {
            float cx = getX(1);
            float cy = getY(1);
            float width = getWidth() * 0.5f;
            float h2 = getHeight() * 0.5f;
            float roundSize = this.regionRound.getRegionHeight();
            float lineSize = this.regionLine.getRegionHeight();
            this.vec.set(cx, cy - h2);
            this.vec.sub(this.pointX, this.pointY);
            float rotate = this.vec.angle();
            this.vec.set(0.5f * roundSize, 0.0f);
            this.vec.rotate(rotate);
            this.vec.add(this.pointX, this.pointY);
            batch.setColor(getColor());
            ShopMenu.drawLine(batch, this.regionLine, lineSize, cx, cy - h2, this.vec.x, this.vec.y);
            batch.draw(this.regionRound, this.pointX - (0.5f * roundSize), this.pointY - (0.5f * roundSize), roundSize, roundSize);
            super.draw(batch, parentAlpha);
        }

        public void setPoint(float pointX, float pointY) {
            this.pointX = pointX;
            this.pointY = pointY;
        }

        public float getPointX() {
            return this.pointX;
        }

        public float getPointY() {
            return this.pointY;
        }
    }

    public static class ShopHintBase extends Container {
        private Image background;
        private AdaptiveLabel label;

        protected ShopHintBase() {
            TextureAtlas atlasShop = SRGame.getInstance().getAtlas("atlas/Shop.pack");
            DistanceFieldFont fontNeuropol = SRGame.getInstance().getFontNeuropol();
            this.background = new Image();
            this.background.setFillParent(true);
            this.background.setPatch(atlasShop.createPatch("shop_hint_bg"));
            addActor(this.background);
            AdaptiveLabel.AdaptiveLabelStyle styleLabel = new AdaptiveLabel.AdaptiveLabelStyle();
            styleLabel.font = fontNeuropol;
            styleLabel.fontColor = Color.WHITE;
            styleLabel.fontSize = 28.0f;
            this.label = AdaptiveLabel.newInstance(styleLabel);
            this.label.setAlignment(1);
            this.label.setFillParent(true);
            addActor(this.label);
            pack();
        }

        public void setText(String text) {
            this.label.setText(text);
        }

        public void setEmpty() {
            this.label.setEmptyText();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return Math.max(this.background.getPrefWidth(), this.label.getPrefWidth());
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return Math.max(this.background.getPrefHeight(), this.label.getPrefHeight());
        }
    }
}
