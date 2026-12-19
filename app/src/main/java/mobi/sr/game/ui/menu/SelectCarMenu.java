package mobi.sr.game.ui.menu;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.SelectCarStage;
import mobi.sr.game.ui.SelectCarInfo;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.ImageButton;
import mobi.sr.game.ui.viewer.base.WorldViewer;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.base.BaseCar;

/* JADX INFO: loaded from: classes3.dex */
public class SelectCarMenu extends MenuBase {
    private ImageButton buttonNext;
    private ImageButton buttonPrev;
    private SelectCarInfo carInfo;
    private SelectCarMenuListener listener;
    private final SelectCarStage stage;

    public static abstract class SelectCarMenuListener extends MenuBase.AbstractMenuBaseListener {
        public abstract void nextClicked();

        public abstract void prevClicked();

        public abstract void selectClicked();
    }

    public SelectCarMenu(SelectCarStage stage) {
        super(stage, false);
        this.stage = stage;
        TextureAtlas atlas = (TextureAtlas) SRGame.getInstance().getResource().get("atlas/Common.pack");
        this.buttonPrev = ImageButton.newInstance(new TextureRegionDrawable(atlas.findRegion("button_shop_prev")), (Drawable) null);
        this.buttonPrev.setSize(this.buttonPrev.getPrefWidth(), this.buttonPrev.getPrefHeight());
        addActor(this.buttonPrev);
        this.buttonNext = ImageButton.newInstance(new TextureRegionDrawable(atlas.findRegion("button_shop_next")), (Drawable) null);
        this.buttonNext.setSize(this.buttonNext.getPrefWidth(), this.buttonNext.getPrefHeight());
        addActor(this.buttonNext);
        this.carInfo = SelectCarInfo.newInstance();
        this.carInfo.setPosition(getWidth() - this.carInfo.getWidth(), getHeight() - this.carInfo.getHeight());
        addActor(this.carInfo);
        addListeners();
    }

    private void addListeners() {
        this.buttonPrev.addListener(new ClickListener() { // from class: mobi.sr.game.ui.menu.SelectCarMenu.1
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (SelectCarMenu.this.listener != null) {
                    SelectCarMenu.this.listener.prevClicked();
                }
            }
        });
        this.buttonNext.addListener(new ClickListener() { // from class: mobi.sr.game.ui.menu.SelectCarMenu.2
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (SelectCarMenu.this.listener != null) {
                    SelectCarMenu.this.listener.nextClicked();
                }
            }
        });
        this.carInfo.setListener(new SelectCarInfo.SelectCarInfoListener() { // from class: mobi.sr.game.ui.menu.SelectCarMenu.3
            @Override // mobi.sr.game.ui.SelectCarInfo.SelectCarInfoListener
            public void selectClicked() {
                if (SelectCarMenu.this.listener != null) {
                    SelectCarMenu.this.listener.selectClicked();
                }
            }
        });
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        float width = getWidth();
        float height = getHeight();
        WorldViewer viewer = this.stage.getViewer();
        Vector2 vec = new Vector2();
        viewer.worldToActorCoordinates(vec, 0.0f, 0.0f);
        float arrowY = vec.y;
        this.buttonPrev.setPosition(-this.buttonPrev.getWidth(), arrowY);
        this.buttonNext.setPosition(width, arrowY);
        this.carInfo.setPosition(width, (height - this.carInfo.getHeight()) - 4.0f);
        this.carInfo.addAction(Actions.moveTo((width - this.carInfo.getWidth()) - 4.0f, (height - this.carInfo.getHeight()) - 4.0f, 0.2f, VISIBLE_INTERPOLATION));
        this.buttonPrev.addAction(moveToAction(16.0f, arrowY));
        this.buttonNext.addAction(moveToAction(((width - this.carInfo.getWidth()) - this.buttonNext.getWidth()) - 20.0f, arrowY));
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float width = getWidth();
        float height = getHeight();
        WorldViewer viewer = this.stage.getViewer();
        Vector2 vec = new Vector2();
        viewer.worldToActorCoordinates(vec, 0.0f, 0.0f);
        float arrowY = vec.y;
        this.carInfo.addAction(Actions.moveTo(width, (height - this.carInfo.getHeight()) - 2.0f, 0.2f, VISIBLE_INTERPOLATION));
        this.buttonPrev.addAction(Actions.moveTo(-this.buttonPrev.getWidth(), arrowY));
        this.buttonNext.addAction(Actions.moveTo(width, arrowY));
    }

    public ImageButton getButtonPrev() {
        return this.buttonPrev;
    }

    public ImageButton getButtonNext() {
        return this.buttonNext;
    }

    public float getLeftBorder() {
        return this.buttonPrev.getWidth() + 16.0f;
    }

    public float getRightBorder() {
        return ((getWidth() - this.carInfo.getWidth()) - this.buttonNext.getWidth()) - 20.0f;
    }

    public void setUserCar(UserCar userCar) {
        this.carInfo.setInfo(userCar);
    }

    public void setBaseCar(BaseCar baseCar) {
        this.carInfo.setInfo(baseCar);
    }

    public void setVisibleControls(boolean visible) {
        this.buttonPrev.setVisible(visible);
        this.buttonNext.setVisible(visible);
        this.carInfo.setVisible(visible);
    }

    public void setListener(SelectCarMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }
}
