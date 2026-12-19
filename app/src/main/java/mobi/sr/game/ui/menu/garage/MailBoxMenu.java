package mobi.sr.game.ui.menu.garage;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.ui.garage.LetterItem;
import mobi.sr.game.ui.garage.LetterList;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.mail.IMailListener;
import mobi.sr.logic.mail.MailBox;
import mobi.sr.logic.mail.MailMessage;

/* JADX INFO: loaded from: classes3.dex */
public class MailBoxMenu extends MenuBase implements IMailListener {
    private Image background;
    private ControlPanel controlPanel;
    private LetterList letterList;
    private MailBoxMenuListener listener;
    private Title title;
    private static final String TAG = MailBoxMenu.class.getSimpleName();

    public static abstract class MailBoxMenuListener extends MenuBase.AbstractMenuBaseListener {
        public abstract void deleteMessageClicked(MailMessage mailMessage);

        public abstract void deleteReadedClicked();

        public abstract void openClicked(MailMessage mailMessage);

        public abstract void readAllClicked();
    }

    public MailBoxMenu(GameStage stage) {
        super(stage, false);
        TextureAtlas atlas = SRGame.getInstance().getAtlasCommon();
        this.background = new Image();
        this.background.setRegion(atlas.findRegion("menu_bg_blue"));
        this.background.setFillParent(true);
        addActor(this.background);
        this.background.toBack();
        this.title = Title.newInstance();
        addActor(this.title);
        this.letterList = LetterList.newInstance();
        addActor(this.letterList);
        this.controlPanel = ControlPanel.newInstance();
        addActor(this.controlPanel);
        addListeners();
    }

    private void addListeners() {
        this.letterList.setListener(new LetterList.LetterListListener() { // from class: mobi.sr.game.ui.menu.garage.MailBoxMenu.1
            @Override // mobi.sr.game.ui.garage.LetterList.LetterListListener
            public void deleteMessageClicked(MailMessage mailMessage) {
                if (MailBoxMenu.this.listener != null) {
                    MailBoxMenu.this.listener.deleteMessageClicked(mailMessage);
                }
            }

            @Override // mobi.sr.game.ui.garage.LetterList.LetterListListener
            public void openClicked(MailMessage mailMessage) {
                if (MailBoxMenu.this.listener != null) {
                    MailBoxMenu.this.listener.openClicked(mailMessage);
                }
            }
        });
        this.controlPanel.setListener(new ControlPanel.ControlPanelListener() { // from class: mobi.sr.game.ui.menu.garage.MailBoxMenu.2
            @Override // mobi.sr.game.ui.menu.garage.MailBoxMenu.ControlPanel.ControlPanelListener
            public void readAllClicked() {
                if (MailBoxMenu.this.listener != null) {
                    MailBoxMenu.this.listener.readAllClicked();
                }
            }

            @Override // mobi.sr.game.ui.menu.garage.MailBoxMenu.ControlPanel.ControlPanelListener
            public void deleteReadedClicked() {
                if (MailBoxMenu.this.listener != null) {
                    MailBoxMenu.this.listener.deleteReadedClicked();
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
        this.title.setSize(width, this.title.getPrefHeight());
        this.title.setPosition(0.0f, height);
        this.controlPanel.setSize(width - 32.0f, this.controlPanel.getPrefHeight());
        this.controlPanel.setPosition(16.0f, -this.controlPanel.getHeight());
        this.letterList.setSize(width - 32.0f, ((getHeight() - this.title.getPrefHeight()) - this.controlPanel.getHeight()) - 20.0f);
        this.letterList.setPosition(16.0f, -this.letterList.getHeight());
        this.background.addAction(transparent000Action());
        this.title.addAction(moveToAction(0.0f, getHeight() - this.title.getPrefHeight()));
        this.controlPanel.addAction(moveToAction(16.0f, 16.0f));
        this.letterList.addAction(moveToAction(16.0f, this.controlPanel.getHeight() + 32.0f));
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float height = getHeight();
        this.background.addAction(transparent100Action());
        this.title.addAction(moveToAction(0.0f, height));
        this.letterList.addAction(moveToAction(16.0f, -this.letterList.getHeight()));
        this.controlPanel.addAction(moveToAction(16.0f, -this.controlPanel.getHeight()));
    }

    public void setListener(MailBoxMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }

    @Override // mobi.sr.logic.mail.IMailListener
    public void onNewMail(MailMessage message) {
        Gdx.app.debug(TAG, "onNewMail");
        this.letterList.onNewMail(message);
        checkCanReadAllAndDeleteAll();
    }

    @Override // mobi.sr.logic.mail.IMailListener
    public void onDelete(MailMessage message) {
        Gdx.app.debug(TAG, "onDelete");
        this.letterList.onDelete(message);
        checkCanReadAllAndDeleteAll();
    }

    @Override // mobi.sr.logic.mail.IMailListener
    public void onRead(MailMessage message) {
        Gdx.app.debug(TAG, "onRead");
        this.letterList.onRead(message);
        checkCanReadAllAndDeleteAll();
    }

    @Override // mobi.sr.logic.mail.IMailListener
    public void onUnreadedCountChange(int count) {
        System.out.println("count = " + count);
        this.title.setUnreadCount(count);
        this.letterList.onUnreadedCountChange(count);
        checkCanReadAllAndDeleteAll();
    }

    public void deleteById(long id) {
        this.letterList.deleteById(id);
        checkCanReadAllAndDeleteAll();
    }

    public MailBox getMailBox() {
        return this.letterList.getMailBox();
    }

    public void setMailBox(MailBox mailBox) {
        if (this.letterList.getMailBox() != mailBox) {
            this.title.setUnreadCount(mailBox.getUnreadedCount());
            this.letterList.setMailBox(mailBox);
            checkCanReadAllAndDeleteAll();
        }
    }

    private void checkCanReadAllAndDeleteAll() {
        boolean canReadAll = false;
        boolean canDeleteReaded = false;
        for (LetterItem item : this.letterList.getItems()) {
            if (item.getMailMessage() != null) {
                if (!item.getMailMessage().isReaded()) {
                    canReadAll = true;
                } else {
                    canDeleteReaded = true;
                }
            }
            if (canReadAll && canDeleteReaded) {
                break;
            }
        }
        this.controlPanel.setReadAllDisabled(!canReadAll);
        this.controlPanel.setDeleteReadedDisabled(canDeleteReaded ? false : true);
    }

    public static class ControlPanel extends Container {
        private SRTextButton buttonDeleteReaded;
        private SRTextButton buttonReadAll;
        private AdaptiveLabel hint;
        private ControlPanelListener listener;
        private Table root;

        public interface ControlPanelListener {
            void deleteReadedClicked();

            void readAllClicked();
        }

        private ControlPanel() {
            DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
            this.buttonReadAll = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_MAIL_MENU_READ_ALL", new Object[0]), 16.0f);
            this.buttonReadAll.setSoundClick(SRGame.getInstance().getSound(SRSounds.READ_MAIL));
            AdaptiveLabel.AdaptiveLabelStyle styleHint = new AdaptiveLabel.AdaptiveLabelStyle();
            styleHint.font = fontTahoma;
            styleHint.fontColor = new Color(-1678967297);
            styleHint.fontSize = 36.0f;
            this.hint = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_MAIL_MENU_HINT", new Object[0]), styleHint);
            this.buttonDeleteReaded = SRTextButton.newButton(SRTextButton.ButtonColor.RED, SRGame.getInstance().getString("L_MAIL_MENU_DELETE_READED", new Object[0]), 16.0f);
            this.root = new Table();
            this.root.add(this.buttonReadAll);
            this.root.add(this.hint).expand();
            this.root.add(this.buttonDeleteReaded);
            this.root.setFillParent(true);
            addActor(this.root);
            addListeners();
        }

        private void addListeners() {
            this.buttonReadAll.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.garage.MailBoxMenu.ControlPanel.1
                @Override // mobi.sr.game.utils.observer.IObserver
                public void onEvent(Object sender, int event, Object... objects) {
                    if (event == 1 && ControlPanel.this.listener != null) {
                        ControlPanel.this.listener.readAllClicked();
                    }
                }
            });
            this.buttonDeleteReaded.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.garage.MailBoxMenu.ControlPanel.2
                @Override // mobi.sr.game.utils.observer.IObserver
                public void onEvent(Object sender, int event, Object... objects) {
                    if (event == 1 && ControlPanel.this.listener != null) {
                        ControlPanel.this.listener.deleteReadedClicked();
                    }
                }
            });
        }

        public static ControlPanel newInstance() {
            ControlPanel instance = new ControlPanel();
            return instance;
        }

        public void setListener(ControlPanelListener listener) {
            this.listener = listener;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.root.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.root.getPrefHeight();
        }

        public boolean isReadAllDisabled() {
            return this.buttonReadAll.isDisabled();
        }

        public void setReadAllDisabled(boolean isDisabled) {
            this.buttonReadAll.setDisabled(isDisabled);
        }

        public boolean isDeleteReadedDisabled() {
            return this.buttonDeleteReaded.isDisabled();
        }

        public void setDeleteReadedDisabled(boolean isDisabled) {
            this.buttonDeleteReaded.setDisabled(isDisabled);
        }
    }

    public static class Title extends Container {
        private Image background;
        private AdaptiveLabel title;
        private AdaptiveLabel unreadCount;
        private int unreadCountValue;

        public Title() {
            TextureAtlas atlas = SRGame.getInstance().getAtlasCommon();
            DistanceFieldFont fontNeuropol = SRGame.getInstance().getFontNeuropol();
            DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
            this.background = new Image();
            this.background.setFillParent(true);
            this.background.setPatch(atlas.createPatch("menu_title_bg"));
            addActor(this.background);
            AdaptiveLabel.AdaptiveLabelStyle styleTitle = new AdaptiveLabel.AdaptiveLabelStyle();
            styleTitle.font = fontNeuropol;
            styleTitle.fontColor = Color.WHITE;
            styleTitle.fontSize = 36.0f;
            this.title = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_MAIL_MENU_TITLE", new Object[0]), styleTitle);
            this.title.setAlignment(1);
            this.title.pack();
            addActor(this.title);
            AdaptiveLabel.AdaptiveLabelStyle styleUnreadCount = new AdaptiveLabel.AdaptiveLabelStyle();
            styleUnreadCount.font = fontTahoma;
            styleUnreadCount.fontColor = Color.BLACK;
            styleUnreadCount.fontSize = 36.0f;
            styleUnreadCount.background = new NinePatchDrawable(atlas.createPatch("mail_unread_count_bg"));
            this.unreadCount = AdaptiveLabel.newInstance(styleUnreadCount);
            this.unreadCount.setAlignment(1);
            this.unreadCount.setVisible(false);
            addActor(this.unreadCount);
        }

        public static Title newInstance() {
            Title instance = new Title();
            return instance;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public void layout() {
            super.layout();
            float width = getWidth();
            float height = getHeight();
            this.title.setPosition(width * 0.5f, 0.5f * height, 1);
            this.unreadCount.setPosition(this.title.getRight(), this.title.getY(1));
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.background.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.background.getPrefHeight();
        }

        public int getUnreadCount() {
            return this.unreadCountValue;
        }

        public void setUnreadCount(int unreadCount) {
            this.unreadCountValue = unreadCount;
            this.unreadCount.setValue(unreadCount);
            float width = this.unreadCount.getStyle().background.getMinWidth();
            this.unreadCount.setSize(Math.max(width, this.unreadCount.getPrefWidth()), this.unreadCount.getPrefHeight());
            this.unreadCount.setVisible(unreadCount > 0);
        }
    }
}
