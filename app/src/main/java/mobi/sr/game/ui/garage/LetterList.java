package mobi.sr.game.ui.garage;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.VerticalGroup;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.PatchFrame;
import mobi.sr.game.ui.base.SRScrollPane;
import mobi.sr.logic.mail.IMailListener;
import mobi.sr.logic.mail.MailBox;
import mobi.sr.logic.mail.MailMessage;

/* JADX INFO: loaded from: classes3.dex */
public class LetterList extends Container implements IMailListener {
    private PatchFrame frame;
    private final Array<LetterItem> items;
    private LetterListListener listener;
    private MailBox mailBox;
    private SRScrollPane pane;
    private VerticalGroup root;
    private Image shadow;
    private final LetterItem.LetterItemListener letterItemListener = new LetterItem.LetterItemListener() { // from class: mobi.sr.game.ui.garage.LetterList.1
        @Override // mobi.sr.game.ui.garage.LetterItem.LetterItemListener
        public void deleteMessageClicked(LetterItem sender) {
            if (LetterList.this.listener != null) {
                LetterList.this.listener.deleteMessageClicked(sender.getMailMessage());
            }
        }

        @Override // mobi.sr.game.ui.garage.LetterItem.LetterItemListener
        public void openClicked(LetterItem sender) {
            if (LetterList.this.listener != null) {
                LetterList.this.listener.openClicked(sender.getMailMessage());
            }
        }
    };

    public interface LetterListListener {
        void deleteMessageClicked(MailMessage mailMessage);

        void openClicked(MailMessage mailMessage);
    }

    public LetterList() {
        TextureAtlas atlas = SRGame.getInstance().getAtlasCommon();
        this.frame = new PatchFrame(atlas.findRegion("mail_frame_left_top"), atlas.findRegion("mail_frame_left_bottom"), atlas.findRegion("mail_frame_right_top"), atlas.findRegion("mail_frame_right_bottom"), atlas.findRegion("mail_frame_left"), atlas.findRegion("mail_frame_right"), atlas.findRegion("mail_frame_top"), atlas.findRegion("mail_frame_bottom"));
        this.frame.setFillParent(true);
        addActor(this.frame);
        this.root = new VerticalGroup();
        this.root.space(8.0f);
        this.root.fill();
        Table t = new Table() { // from class: mobi.sr.game.ui.garage.LetterList.2
            @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.utils.Cullable
            public void setCullingArea(Rectangle cullingArea) {
                super.setCullingArea(cullingArea);
                LetterList.this.root.setCullingArea(cullingArea);
            }
        };
        t.add(this.root).expand().growX().top();
        this.pane = new SRScrollPane(t);
        this.pane.setFillParent(true);
        this.pane.setCancelTouchFocus(false);
        this.frame.getContainer().addActor(this.pane);
        this.shadow = new Image();
        this.shadow.setRegion(atlas.findRegion("mail_list_shadow"));
        this.shadow.setFillParent(true);
        this.shadow.setScaling(Scaling.fillX);
        this.shadow.setAlign(4);
        this.shadow.setTouchable(Touchable.disabled);
        this.frame.getContainer().addActor(this.shadow);
        this.items = new Array<>();
    }

    public static LetterList newInstance() {
        LetterList instance = new LetterList();
        return instance;
    }

    @Override // mobi.sr.logic.mail.IMailListener
    public void onNewMail(MailMessage message) {
        LetterItem item = LetterItem.newInstance(message);
        item.setListener(this.letterItemListener);
        this.items.add(item);
        LetterItem.LetterItemContainer container = LetterItem.LetterItemContainer.newInstance(item);
        this.root.addActorAt(0, container);
        scrollToTop();
    }

    @Override // mobi.sr.logic.mail.IMailListener
    public void onDelete(MailMessage message) {
        deleteById(message.getId());
    }

    @Override // mobi.sr.logic.mail.IMailListener
    public void onRead(MailMessage message) {
        LetterItem item = findLetterById(message.getId());
        if (item != null) {
            item.update();
        }
    }

    public void deleteById(long id) {
        LetterItem item = findLetterById(id);
        if (item != null) {
            this.items.removeValue(item, true);
            item.remove();
        }
    }

    @Override // mobi.sr.logic.mail.IMailListener
    public void onUnreadedCountChange(int count) {
    }

    private LetterItem findLetterById(long messageId) {
        for (LetterItem item : this.items) {
            if (item.getMailMessageId() == messageId) {
                return item;
            }
        }
        return null;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
    }

    public void scrollToTop() {
        this.pane.setScrollPercentY(0.0f);
    }

    public MailBox getMailBox() {
        return this.mailBox;
    }

    public void setMailBox(MailBox mailBox) {
        this.mailBox = mailBox;
        if (this.mailBox != null) {
            for (MailMessage mailMessage : this.mailBox.getMails()) {
                LetterItem letter = LetterItem.newInstance(mailMessage);
                letter.setListener(this.letterItemListener);
                this.items.add(letter);
                LetterItem.LetterItemContainer container = LetterItem.LetterItemContainer.newInstance(letter);
                this.root.addActor(container);
            }
            return;
        }
        this.root.clear();
    }

    public Array<LetterItem> getItems() {
        return this.items;
    }

    public void setListener(LetterListListener listener) {
        this.listener = listener;
    }
}
