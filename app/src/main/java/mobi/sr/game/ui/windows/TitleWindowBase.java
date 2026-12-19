package mobi.sr.game.ui.windows;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.SRButton;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Button;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.utils.observer.IObserver;

/* JADX INFO: loaded from: classes3.dex */
public class TitleWindowBase extends WindowBase {
    private TitleWindowBaseListener listener;
    private Title title;

    public interface TitleWindowBaseListener extends WindowBase.WindowBaseListener {
    }

    public TitleWindowBase() {
        this("");
    }

    public TitleWindowBase(String title) {
        this.title = Title.newInstance(title);
        addActor(this.title);
        getRoot().padTop(this.title.getPrefHeight());
        pack();
        addListeners();
    }

    private void addListeners() {
        this.title.setListener(new Title.TitleListener() { // from class: mobi.sr.game.ui.windows.TitleWindowBase.1
            @Override // mobi.sr.game.ui.windows.TitleWindowBase.Title.TitleListener
            public void closeClicked() {
                TitleWindowBase.this.closeClicked();
            }
        });
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        float width = getWidth();
        float height = getHeight();
        this.title.setSize(width - 44.0f, this.title.getPrefHeight());
        this.title.setPosition((width - this.title.getWidth()) * 0.5f, height - this.title.getHeight());
    }

    public void setTitle(String title) {
        this.title.setText(title);
    }

    protected void setListener(TitleWindowBaseListener listener) {
        super.setListener((WindowBase.WindowBaseListener) listener);
        this.listener = listener;
    }

    public static class Title extends Container {
        private Image background;
        private SRButton buttonClose;
        private AdaptiveLabel label;
        private TitleListener listener;

        public interface TitleListener {
            void closeClicked();
        }

        protected Title(String title) {
            TextureAtlas atlasBase = SRGame.getInstance().getAtlasBase();
            DistanceFieldFont fontNeuropol = SRGame.getInstance().getFontNeuropol();
            Button.ButtonStyle styleClose = new Button.ButtonStyle();
            styleClose.up = new TextureRegionDrawable(atlasBase.findRegion("window_close_button_up"));
            styleClose.down = new TextureRegionDrawable(atlasBase.findRegion("window_close_button_down"));
            styleClose.disabled = new TextureRegionDrawable(atlasBase.findRegion("window_close_button_disabled"));
            this.buttonClose = SRButton.newInstance(styleClose);
            this.buttonClose.pack();
            addActor(this.buttonClose);
            this.background = new Image();
            this.background.setFillParent(true);
            this.background.setPatch(atlasBase.createPatch("window_title_bg"));
            addActor(this.background);
            AdaptiveLabel.AdaptiveLabelStyle styleLabel = new AdaptiveLabel.AdaptiveLabelStyle();
            styleLabel.font = fontNeuropol;
            styleLabel.fontColor = Color.BLACK;
            styleLabel.fontSize = 32.0f;
            this.label = AdaptiveLabel.newInstance(title, styleLabel);
            this.label.setAlignment(1);
            this.label.setFillParent(true);
            addActor(this.label);
            addListeners();
        }

        private void addListeners() {
            this.buttonClose.addObserver(new IObserver() { // from class: mobi.sr.game.ui.windows.TitleWindowBase.Title.1
                @Override // mobi.sr.game.utils.observer.IObserver
                public void onEvent(Object object, int event, Object... objects) {
                    if (event == 1 && Title.this.listener != null) {
                        Title.this.listener.closeClicked();
                    }
                }
            });
        }

        public static Title newInstance(String title) {
            return new Title(title);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public void layout() {
            super.layout();
            float width = getWidth();
            float height = getHeight();
            this.buttonClose.pack();
            this.buttonClose.setPosition(width - 5.0f, height - this.buttonClose.getHeight());
        }

        public boolean isButtonCloseDisabled() {
            return this.buttonClose.isDisabled();
        }

        public void setButtonCloseDisabled(boolean isDisabled) {
            this.buttonClose.setVisible(!isDisabled);
            this.buttonClose.setDisabled(isDisabled);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.background.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.background.getPrefHeight();
        }

        public void setText(String text) {
            this.label.setText(text);
        }

        public void setListener(TitleListener listener) {
            this.listener = listener;
        }
    }
}
