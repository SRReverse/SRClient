package mobi.sr.game.ui;

import com.badlogic.gdx.audio.Sound;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.ui.base.Button;
import mobi.sr.game.utils.observer.IObserver;

/* JADX INFO: loaded from: classes3.dex */
public class SRButton extends Button {
    private Sound soundClick;

    protected SRButton() {
        init();
    }

    protected SRButton(Button.ButtonStyle style) {
        super(style);
        init();
    }

    private void init() {
        this.soundClick = SRGame.getInstance().getSound(SRSounds.BUTTON_CLICK);
        addObserver(new IObserver() { // from class: mobi.sr.game.ui.SRButton.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && SRButton.this.soundClick != null) {
                    SRButton.this.soundClick.play();
                }
            }
        });
    }

    public static SRButton newInstance(Button.ButtonStyle style) {
        SRButton instance = new SRButton(style);
        return instance;
    }

    public Sound getSoundClick() {
        return this.soundClick;
    }

    public void setSoundClick(Sound soundClick) {
        this.soundClick = soundClick;
    }
}
