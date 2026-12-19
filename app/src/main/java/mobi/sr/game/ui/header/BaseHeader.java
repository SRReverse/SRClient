package mobi.sr.game.ui.header;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.utils.Disposable;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.logic.car.UserCar;

/* JADX INFO: loaded from: classes3.dex */
public class BaseHeader extends Container implements Disposable {
    static final float ANIMATION_DURATION = 0.15f;
    private boolean backButton;
    private Image bg;
    private HeaderButtonState buttonState;
    private CurrencyState currencyState;

    public BaseHeader() {
        this.backButton = false;
        TextureAtlas common = SRGame.getInstance().getAtlasCommon();
        this.bg = new Image(common.findRegion("header_bg"));
        addActor(this.bg);
        this.buttonState = new HeaderButtonState();
        this.buttonState.setVisible(false);
        addActor(this.buttonState);
        this.buttonState.setPosition(0.0f, 100.0f);
        this.currencyState = new CurrencyState();
        this.currencyState.setVisible(false);
        addActor(this.currencyState);
        this.currencyState.setPosition(0.0f, 100.0f);
        setListeners();
        this.backButton = false;
    }

    private void setListeners() {
        this.currencyState.setListener(new CurrencyState.Listener() { // from class: mobi.sr.game.ui.header.BaseHeader.1
            @Override // mobi.sr.game.ui.header.CurrencyState.Listener
            public void clicked() {
                BaseHeader.this.showButtons();
            }
        });
        this.buttonState.setListener(new HeaderButtonState.Listener() { // from class: mobi.sr.game.ui.header.BaseHeader.2
            @Override // mobi.sr.game.ui.header.HeaderButtonState.Listener
            public void currencyClicked() {
                BaseHeader.this.showCurrency();
            }
        });
    }

    public void show() {
        Stage stage = getStage();
        if (stage != null) {
            this.buttonState.setWidth(stage.getWidth());
            this.currencyState.setWidth(stage.getWidth());
            setWidth(stage.getWidth());
            setY(stage.getHeight() - getHeight());
            needsUpdate();
            showButtons();
            this.buttonState.setupButtons();
        }
    }

    public void showButtons() {
        hideCurrency();
        this.buttonState.clearActions();
        this.buttonState.setVisible(true);
        this.buttonState.addAction(Actions.moveTo(0.0f, 0.0f, 0.15f));
        this.buttonState.needsUpdate();
    }

    private void hideButtons() {
        this.buttonState.clearActions();
        this.buttonState.addAction(Actions.sequence(Actions.moveTo(0.0f, 100.0f, 0.15f), Actions.hide()));
    }

    public void showButton(HeaderButtonType buttonType) {
        showButton(buttonType, false);
    }

    public void showButton(HeaderButtonType buttonType, boolean isDisabled) {
        this.buttonState.showButton(buttonType, isDisabled);
        this.buttonState.needsUpdate();
        this.currencyState.showButton(buttonType);
        if (buttonType == HeaderButtonType.BACK) {
            this.backButton = true;
        }
    }

    public void hideButton(HeaderButtonType buttonType) {
        this.buttonState.hideButton(buttonType);
        this.buttonState.needsUpdate();
        if (buttonType == HeaderButtonType.BACK) {
            this.backButton = false;
        }
    }

    public void hideAllButtons() {
        this.buttonState.hideAllButtons();
        this.buttonState.needsUpdate();
        this.currencyState.hideAllButtons();
        this.backButton = false;
    }

    public void showCurrency() {
        hideButtons();
        this.currencyState.clearActions();
        this.currencyState.setVisible(true);
        this.currencyState.addAction(Actions.moveTo(0.0f, 0.0f, 0.15f));
    }

    private void hideCurrency() {
        this.currencyState.clearActions();
        this.currencyState.addAction(Actions.sequence(Actions.moveTo(0.0f, 100.0f, 0.15f), Actions.hide()));
    }

    public void updateHeader() {
        this.buttonState.updateState();
        this.currencyState.updateState();
    }

    public void updateUserCar(UserCar car) {
        this.buttonState.updateCar(car);
    }

    @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        super.updateWidget();
        this.bg.setWidth(getWidth());
        this.bg.setHeight(112.0f);
        this.bg.setY(-18.0f);
    }

    public void setChecked(HeaderButtonType type) {
        this.buttonState.setChecked(type);
    }

    public void setCheckedAll() {
        this.buttonState.checkAll();
    }

    public void uncheckAll() {
        this.buttonState.uncheckAll();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getHeight() {
        return 94.0f;
    }

    public boolean isBackButton() {
        return this.backButton;
    }

    public void subscribe() {
        subscribe(this);
        subscribe(this.buttonState);
        subscribe(this.currencyState);
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        unsubscribe(this);
        unsubscribe(this.buttonState);
        unsubscribe(this.currencyState);
    }
}
