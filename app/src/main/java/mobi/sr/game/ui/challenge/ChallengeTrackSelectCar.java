package mobi.sr.game.ui.challenge;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Disposable;
import mobi.sr.game.SRGame;
import mobi.sr.game.car.render.CarDrawable;
import mobi.sr.game.ui.CarPreviewWidget;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.ui.menu.MenuTitle;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.challenge.ChallengeTrack;

/* JADX INFO: loaded from: classes3.dex */
public class ChallengeTrackSelectCar extends Container implements Disposable {
    private SRTextButton buttonChangeCar;
    private SRTextButton buttonStart;
    private ChallengeTrack challengeTrack;
    private ChallengeTrackSelectCarListener listener;
    private SelectedCarWidget selectedCarWidget;
    private Table table;
    private MenuTitle title;
    private Table root = new Table();

    public interface ChallengeTrackSelectCarListener {
        void changeCarClicked();

        void startClicked();
    }

    private ChallengeTrackSelectCar() {
        this.root.setFillParent(true);
        this.title = MenuTitle.newInstance(MenuTitle.MenuTitleColor.ORANGE, SRGame.getInstance().getString("L_CHALLENGE_TRACK_SELECT_CAR_TITLE", new Object[0]));
        this.selectedCarWidget = SelectedCarWidget.newInstance();
        this.table = new Table();
        this.table.defaults().padLeft(16.0f).padRight(16.0f);
        this.buttonStart = SRTextButton.newButton(SRTextButton.ButtonColor.GREEN, SRGame.getInstance().getString("L_CHALLENGE_TRACK_SELECT_CAR_START", new Object[0]));
        this.buttonChangeCar = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_CHALLENGE_TRACK_SELECT_CAR_CHANGE_CAR", new Object[0]), 24.0f);
        this.table.add(this.buttonChangeCar);
        this.table.add(this.buttonStart);
        this.root.add(this.table).row();
        addActor(this.root);
        addListeners();
    }

    private void addListeners() {
        this.buttonStart.addObserver(new IObserver() { // from class: mobi.sr.game.ui.challenge.ChallengeTrackSelectCar.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && ChallengeTrackSelectCar.this.listener != null) {
                    ChallengeTrackSelectCar.this.listener.startClicked();
                }
            }
        });
        this.buttonChangeCar.addObserver(new IObserver() { // from class: mobi.sr.game.ui.challenge.ChallengeTrackSelectCar.2
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && ChallengeTrackSelectCar.this.listener != null) {
                    ChallengeTrackSelectCar.this.listener.changeCarClicked();
                }
            }
        });
    }

    public static ChallengeTrackSelectCar newInstance() {
        ChallengeTrackSelectCar instance = new ChallengeTrackSelectCar();
        return instance;
    }

    public void setListener(ChallengeTrackSelectCarListener listener) {
        this.listener = listener;
    }

    public ChallengeTrack getChallengeTrack() {
        return this.challengeTrack;
    }

    public void setChallengeTrack(ChallengeTrack challengeTrack) {
        this.challengeTrack = challengeTrack;
        if (challengeTrack != null) {
            this.selectedCarWidget.setUserCar(challengeTrack.getCar());
        }
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        this.selectedCarWidget.dispose();
    }

    public static class SelectedCarWidget extends Container implements Disposable {
        private Image background;
        private CarPreviewWidget carPreviewWidget;

        private SelectedCarWidget() {
            TextureAtlas atlasChallenge = SRGame.getInstance().getAtlas("atlas/Challenge.pack");
            this.background = new Image();
            this.background.setRegion(atlasChallenge.findRegion("selected_car_bg"));
            this.background.setFillParent(true);
            addActor(this.background);
            this.carPreviewWidget = CarPreviewWidget.newInstance(CarDrawable.CarDrawableDefinition.MEDIUM);
            this.carPreviewWidget.setFillParent(true);
            addActor(this.carPreviewWidget);
        }

        public static SelectedCarWidget newInstance() {
            SelectedCarWidget instance = new SelectedCarWidget();
            return instance;
        }

        public void setEmpty() {
            this.carPreviewWidget.setEmpty();
        }

        public void setUserCar(UserCar userCar) {
            this.carPreviewWidget.setUserCar(userCar);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.background.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.background.getPrefHeight();
        }

        @Override // com.badlogic.gdx.utils.Disposable
        public void dispose() {
            this.carPreviewWidget.dispose();
        }
    }
}
