package mobi.sr.game.ui.header;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.ColorSchema;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Button;
import mobi.sr.game.ui.garage.chat.ChatUnreadWidget;
import mobi.sr.logic.chat.ChatRoomType;

/* JADX INFO: loaded from: classes3.dex */
public class ChatHeaderButton extends HeaderButton {
    private AdaptiveLabel label;
    private ChatRoomType roomType;
    private String text;
    private ChatUnreadWidget unreadWidget;

    protected ChatHeaderButton(Button.ButtonStyle style, ChatRoomType roomType) {
        super(style);
        this.text = "";
        this.label = AdaptiveLabel.newInstance("", SRGame.getInstance().getFontCenturyGothicRegular(), ColorSchema.HEADER_WHITE_COLOR, 32.0f);
        this.unreadWidget = new ChatUnreadWidget();
        add().width(this.unreadWidget.getPrefWidth());
        add(this.label);
        add(this.unreadWidget).padLeft(10.0f);
        showCorner(false);
        this.roomType = roomType;
    }

    public static ChatHeaderButton newInstance(TextureAtlas common, ChatRoomType roomType) {
        Button.ButtonStyle style = new Button.ButtonStyle();
        style.up = new TextureRegionDrawable(common.findRegion("header_chat_button_active"));
        style.down = new TextureRegionDrawable(common.findRegion("header_chat_button_down"));
        style.disabled = new TextureRegionDrawable(common.findRegion("header_chat_button_disabled"));
        style.checked = new TextureRegionDrawable(common.findRegion("header_chat_button_checked"));
        ChatHeaderButton instance = new ChatHeaderButton(style, roomType);
        return instance;
    }

    public void setText(String text) {
        this.text = text;
        updateLabel();
    }

    @Override // mobi.sr.game.ui.header.HeaderButton
    protected void updateLabel() {
        if (isVisible()) {
            this.label.setText(this.text);
        }
    }

    public void setUnreadCount(int count) {
        if (!isChecked()) {
            this.unreadWidget.setUnreadCount(count);
            updateLabel();
        }
    }

    public int getUnreadCount() {
        return this.unreadWidget.getUnread();
    }

    public void resetCounter(ChatRoomType roomType) {
        if (this.roomType == roomType) {
            this.unreadWidget.setUnreadCount(0);
            updateLabel();
        }
    }
}
