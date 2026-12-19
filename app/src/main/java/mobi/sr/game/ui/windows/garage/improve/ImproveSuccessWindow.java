package mobi.sr.game.ui.windows.garage.improve;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.UpgradeWidget;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.ui.effects.FlashAnimation;
import mobi.sr.game.ui.windows.TitleWindowBase;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.upgrades.CarUpgrade;

/* JADX INFO: loaded from: classes3.dex */
public class ImproveSuccessWindow extends TitleWindowBase {
    private SRTextButton buttonOk;
    private CarUpgrade carUpgrade;
    private AdaptiveLabel labelMessage;
    private ImproveSuccessWindowListener listener;
    private UpgradeWidget<?> upgradeWidget;

    public interface ImproveSuccessWindowListener extends TitleWindowBase.TitleWindowBaseListener {
    }

    public ImproveSuccessWindow() {
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        setTitle(SRGame.getInstance().getString("L_IMPROVE_SUCCESS_WINDOW_TITLE", new Object[0]));
        AdaptiveLabel.AdaptiveLabelStyle styleMessage = new AdaptiveLabel.AdaptiveLabelStyle();
        styleMessage.font = fontTahoma;
        styleMessage.fontColor = Color.WHITE;
        styleMessage.fontSize = 48.0f;
        this.labelMessage = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_IMPROVE_SUCCESS_WINDOW_MESSAGE", new Object[0]), styleMessage);
        this.upgradeWidget = UpgradeWidget.newInstance();
        this.buttonOk = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_IMPROVE_SUCCESS_WINDOW_OK", new Object[0]));
        Table root = getRoot();
        root.add(this.labelMessage).row();
        root.add(this.upgradeWidget).size(180.0f).pad(32.0f).row();
        root.add(this.buttonOk);
        addListeners();
    }

    private void addListeners() {
        this.buttonOk.addObserver(new IObserver() { // from class: mobi.sr.game.ui.windows.garage.improve.ImproveSuccessWindow.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    ImproveSuccessWindow.this.closeClicked();
                }
            }
        });
    }

    @Override // mobi.sr.game.ui.windows.WindowBase
    protected void onShowFinish() {
        super.onShowFinish();
        FlashAnimation flashAnimation = FlashAnimation.newInstance();
        flashAnimation.setSize(this.upgradeWidget.getWidth(), this.upgradeWidget.getHeight());
        Vector2 vector = new Vector2();
        vector.x = this.upgradeWidget.getWidth() * 0.5f;
        vector.y = this.upgradeWidget.getHeight() * 0.5f;
        Vector2 coord = this.upgradeWidget.localToStageCoordinates(vector);
        flashAnimation.setPosition(coord.x, coord.y, 1);
        flashAnimation.play(null, new Object[0]);
        getStage().addActor(flashAnimation);
    }

    public CarUpgrade getCarUpgrade() {
        return this.carUpgrade;
    }

    public void setCarUpgrade(CarUpgrade carUpgrade) {
        this.carUpgrade = carUpgrade;
        updateWidget();
    }

    @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        super.updateWidget();
        this.upgradeWidget.setCarUpgrade(this.carUpgrade);
    }

    public void setListener(ImproveSuccessWindowListener listener) {
        super.setListener((TitleWindowBase.TitleWindowBaseListener) listener);
        this.listener = listener;
    }
}
