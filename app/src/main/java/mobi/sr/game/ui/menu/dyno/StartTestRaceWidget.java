package mobi.sr.game.ui.menu.dyno;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRAtlasNames;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.ui.paint.PriceWidget;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class StartTestRaceWidget extends Container {
    private Image bg;
    private SRTextButton button402;
    private SRTextButton button804;
    private SRTextButton buttonShadow;
    private StartTestRaceWidgetListener listener;
    private PriceWidget price;

    interface StartTestRaceWidgetListener {
        void onStart402Clicked();

        void onStart804Clicked();

        void onStartShadowClicked();
    }

    StartTestRaceWidget() {
        TextureAtlas atlas = SRGame.getInstance().getAtlas(SRAtlasNames.DYNO);
        this.bg = new Image(atlas.createPatch("price_bg"));
        addActor(this.bg);
        this.price = PriceWidget.newInstance(atlas);
        this.price.setCheckMoney(true);
        this.price.setPrice(Money.EMPTY);
        addActor(this.price);
        this.button804 = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_TEST_RACE_804", new Object[0]), 26.0f);
        addActor(this.button804);
        this.button402 = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_TEST_RACE_402", new Object[0]), 26.0f);
        addActor(this.button402);
        this.buttonShadow = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_TEST_RACE_SHADOW", new Object[0]), 26.0f);
        addActor(this.buttonShadow);
        this.button804.setDisabled(true);
        this.button804.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.dyno.StartTestRaceWidget.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (StartTestRaceWidget.this.listener != null && event == 1) {
                    StartTestRaceWidget.this.listener.onStart804Clicked();
                }
            }
        });
        this.button402.setDisabled(true);
        this.button402.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.dyno.StartTestRaceWidget.2
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (StartTestRaceWidget.this.listener != null && event == 1) {
                    StartTestRaceWidget.this.listener.onStart402Clicked();
                }
            }
        });
        this.buttonShadow.setDisabled(true);
        this.buttonShadow.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.dyno.StartTestRaceWidget.3
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (StartTestRaceWidget.this.listener != null && event == 1) {
                    StartTestRaceWidget.this.listener.onStartShadowClicked();
                }
            }
        });
    }

    public void setPrice(Money price) {
        this.price.setPrice(price);
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        User user = SRGame.getInstance().getUser();
        if (user != null) {
            boolean check = user.getMoney().checkMoney(this.price.getPrice());
            this.button804.setDisabled(!check);
            this.button402.setDisabled(!check);
            this.buttonShadow.setDisabled(check ? false : true);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        this.button804.setPosition(0.0f, 0.0f);
        this.button402.setPosition(this.button804.getWidth(), 0.0f);
        this.buttonShadow.setPosition(this.button402.getX() + this.button402.getWidth(), 0.0f);
        this.bg.setSize(this.button804.getWidth() * 2.0f, 95.0f);
        this.bg.setPosition(this.button804.getWidth() * 0.5f, (this.button804.getHeight() - this.bg.getHeight()) - 5.0f);
        this.price.setSize(150.0f, 95.0f);
        this.price.setPosition(-130.0f, (this.button402.getHeight() - this.price.getHeight()) - 5.0f);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getWidth() {
        return this.button804.getWidth() + this.button402.getWidth() + this.buttonShadow.getWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getHeight() {
        return this.button804.getHeight();
    }

    public void setListener(StartTestRaceWidgetListener listener) {
        this.listener = listener;
    }
}
