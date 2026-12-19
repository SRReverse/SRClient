package mobi.sr.game.ui.windows;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.square.common.exception.GameException;
import mobi.sr.game.SRGame;
import mobi.sr.game.platform.v2.PlatformApiErrorCode;
import mobi.sr.game.platform.v2.PlatformApiException;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.utils.observer.IObserver;

/* JADX INFO: loaded from: classes3.dex */
public class ErrorWindow extends WindowBase {
    private SRTextButton buttonOk;
    private Cell<SRTextButton> cellButtonOk;
    private Image imageIcon;
    private AdaptiveLabel labelMessage;
    private AdaptiveLabel labelTitle;
    private ErrorWindowListener listener;
    private Table tableButtons;

    public interface ErrorWindowListener extends WindowBase.WindowBaseListener {
    }

    public ErrorWindow() {
        TextureAtlas atlasBase = SRGame.getInstance().getAtlasBase();
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        DistanceFieldFont fontNeuropol = SRGame.getInstance().getFontNeuropol();
        setSoundShow(SRGame.getInstance().getSound(SRSounds.SHOW_ERROR_WINDOW));
        NinePatch patch = atlasBase.createPatch("window_error_bg");
        setPatch(patch);
        Table root = getRoot();
        root.setTouchable(Touchable.enabled);
        root.pad(patch.getPadTop(), patch.getPadLeft(), patch.getPadBottom(), patch.getPadRight());
        AdaptiveLabel.AdaptiveLabelStyle styleTitle = new AdaptiveLabel.AdaptiveLabelStyle();
        styleTitle.font = fontNeuropol;
        styleTitle.fontColor = Color.WHITE;
        styleTitle.fontSize = 48.0f;
        styleTitle.background = new TextureRegionDrawable(atlasBase.findRegion("window_error_title_bg"));
        this.labelTitle = AdaptiveLabel.newInstance(SRGame.getInstance().getBaseString("L_ERROR_WINDOW_TITLE"), styleTitle);
        this.labelTitle.setAlignment(1);
        this.imageIcon = new Image();
        this.imageIcon.setRegion(atlasBase.findRegion("window_error_icon"));
        this.imageIcon.setMinPref(true);
        AdaptiveLabel.AdaptiveLabelStyle styleMessage = new AdaptiveLabel.AdaptiveLabelStyle();
        styleMessage.font = fontTahoma;
        styleMessage.fontColor = Color.WHITE;
        styleMessage.fontSize = 42.0f;
        this.labelMessage = AdaptiveLabel.newInstance(styleMessage);
        this.labelMessage.setAlignment(8);
        this.labelMessage.setWrap(true);
        this.tableButtons = new Table();
        this.tableButtons.defaults().pad(16.0f).padTop(32.0f);
        this.buttonOk = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getBaseString("L_ERROR_WINDOW_OK"));
        this.cellButtonOk = this.tableButtons.add(this.buttonOk);
        root.add(this.labelTitle).growX().height(this.labelTitle.getPrefHeight() + 16.0f).row();
        root.add(this.imageIcon).padTop(32.0f).padBottom(32.0f).row();
        root.add(this.labelMessage).grow().padLeft(24.0f).padRight(24.0f).padTop(24.0f).padBottom(24.0f).row();
        root.add(this.tableButtons).row();
        setAutoHide(false);
        pack();
        addListeners();
    }

    private void addListeners() {
        this.buttonOk.addObserver(new IObserver() { // from class: mobi.sr.game.ui.windows.ErrorWindow.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    ErrorWindow.this.closeClicked();
                }
            }
        });
    }

    @Override // mobi.sr.game.ui.windows.WindowBase
    public void show(CompleteHandler handler) {
        super.show(handler);
    }

    @Override // mobi.sr.game.ui.windows.WindowBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
    }

    public void setErrorMessageUnknown() {
        this.labelMessage.setText(SRGame.getInstance().getError("UNKNOWN_ERROR"));
    }

    public void setErrorMessage(String message) {
        this.labelMessage.setText(message);
    }

    public void setErrorMessageCode(String code, String text) {
        this.labelMessage.setText(text);
    }

    public void setErrorMessage(GameException ex) {
        String text;
        if (ex != null && ex.getErrorMessage() != null) {
            String code = ex.getErrorMessage();
            text = SRGame.getInstance().getError(code);
        } else {
            text = "null";
        }
        this.labelMessage.setText(text);
    }

    public void setErrorMessageClient(GameException ex) {
        String text;
        if (ex != null && ex.getErrorMessage() != null) {
            String code = ex.getErrorMessage();
            text = SRGame.getInstance().getError(code);
        } else {
            text = "null";
        }
        this.labelMessage.setText(text);
    }

    public void setErrorMessageServer(GameException ex) {
        String text;
        if (ex != null && ex.getErrorMessage() != null) {
            String code = ex.getErrorMessage();
            text = SRGame.getInstance().getError(code);
        } else {
            text = "null";
        }
        this.labelMessage.setText(text);
    }

    private void setErrorMessage(PlatformApiException ex) {
        if (ex != null) {
            PlatformApiErrorCode code = ex.getErrorCode() != null ? ex.getErrorCode() : PlatformApiErrorCode.UNKNOWN;
            String key = "PAE_" + code.name();
            setErrorMessageCode(key, SRGame.getInstance().getError(key));
            return;
        }
        setErrorMessageUnknown();
    }

    public void setErrorMessage(Throwable ex) {
        if (ex != null) {
            if (ex instanceof GameException) {
                setErrorMessage((GameException) ex);
                return;
            }
            if (ex instanceof PlatformApiException) {
                setErrorMessage((PlatformApiException) ex);
                return;
            }
            String code = ex.getClass().getSimpleName();
            String message = ex.getMessage();
            if (message != null && !message.isEmpty()) {
                this.labelMessage.setText(message);
                return;
            } else {
                this.labelMessage.setFormatText(SRGame.getInstance().getBaseString("L_ERROR_WINDOW_ERROR_CODE"), code);
                return;
            }
        }
        setErrorMessageUnknown();
    }

    public Table getTableButtons() {
        return this.tableButtons;
    }

    public void setListener(ErrorWindowListener listener) {
        super.setListener((WindowBase.WindowBaseListener) listener);
        this.listener = listener;
    }
}
