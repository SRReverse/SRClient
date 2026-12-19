package mobi.sr.game.ui.menu.garage;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.garage.LetterWidget;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.logic.mail.MailMessage;

/* JADX INFO: loaded from: classes3.dex */
public class MailMenu extends MenuBase {
    private Image background;
    private LetterWidget letterWidget;
    private MailMenuListener listener;
    private MailMessage mailMessage;

    public static abstract class MailMenuListener extends MenuBase.AbstractMenuBaseListener {
        public abstract void onRead(MailMessage mailMessage);
    }

    public MailMenu(GameStage stage) {
        super(stage, false);
        TextureAtlas atlas = SRGame.getInstance().getAtlasCommon();
        this.background = new Image();
        this.background.setRegion(atlas.findRegion("menu_bg_blue"));
        this.background.setFillParent(true);
        addActor(this.background);
        this.background.toBack();
        this.letterWidget = LetterWidget.newInstance();
        addActor(this.letterWidget);
        addListeners();
    }

    private void addListeners() {
        this.letterWidget.setListener(new LetterWidget.LetterWidgetListener() { // from class: mobi.sr.game.ui.menu.garage.MailMenu.1
            @Override // mobi.sr.game.ui.garage.LetterWidget.LetterWidgetListener
            public void okClicked() {
                if (MailMenu.this.listener != null) {
                    MailMenu.this.listener.backClicked();
                }
            }
        });
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        float width = getWidth();
        float height = getHeight();
        this.background.setAlpha(0.0f);
        this.letterWidget.setSize(width - 32.0f, height - 32.0f);
        this.letterWidget.setPosition(16.0f, -this.letterWidget.getHeight());
        this.background.addAction(transparent000Action());
        this.letterWidget.addAction(moveToAction(16.0f, 16.0f));
        if (this.mailMessage != null && !this.mailMessage.isReaded() && this.listener != null) {
            this.listener.onRead(this.mailMessage);
        }
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        this.background.addAction(transparent100Action());
        this.letterWidget.addAction(moveToAction(16.0f, -this.letterWidget.getHeight()));
    }

    public MailMessage getMailMessage() {
        return this.mailMessage;
    }

    public void setMailMessage(MailMessage mailMessage) {
        this.mailMessage = mailMessage;
        this.letterWidget.setMailMessage(mailMessage);
    }

    public void setListener(MailMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }
}
