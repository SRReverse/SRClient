package mobi.sr.game.ui.notify;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.Avatar;
import mobi.sr.game.ui.UserNameLabel;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.logic.chat.ChatMessage;

/* JADX INFO: loaded from: classes3.dex */
public class ChatNotificationWidget extends NotificationWidget {
    private Avatar avatar;
    private ChatMessage chatMessage;
    private AdaptiveLabel labelMessage;
    private Table tableText;
    private UserNameLabel userNameLabel;

    protected ChatNotificationWidget() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        this.avatar = new Avatar();
        this.avatar.setMask(atlasCommon.findRegion("notify_avatar_mask"));
        UserNameLabel.UserNameLabelStyle styleName = UserNameLabel.UserNameLabelStyle.newDefault();
        styleName.font = fontTahoma;
        styleName.colorName = Color.BLACK;
        styleName.fontSize = 36.0f;
        this.userNameLabel = UserNameLabel.newInstance(styleName);
        AdaptiveLabel.AdaptiveLabelStyle styleMessage = new AdaptiveLabel.AdaptiveLabelStyle();
        styleMessage.font = fontTahoma;
        styleMessage.fontColor = Color.BLACK;
        styleMessage.fontSize = 32.0f;
        this.labelMessage = AdaptiveLabel.newInstance(styleMessage);
        this.labelMessage.setAlignment(10);
        this.labelMessage.setWrap(true);
        this.tableText = new Table();
        this.tableText.add(this.userNameLabel).left().row();
        this.tableText.add(this.labelMessage).padTop(8.0f).grow();
        Table root = getContainer();
        root.add(this.avatar).top().pad(16.0f);
        root.add(this.tableText).top().pad(16.0f).padLeft(0.0f).grow();
    }

    public static ChatNotificationWidget newInstance() {
        ChatNotificationWidget instance = new ChatNotificationWidget();
        return instance;
    }

    public ChatMessage getChatMessage() {
        return this.chatMessage;
    }

    public void setChatMessage(ChatMessage chatMessage) {
        this.chatMessage = chatMessage;
        if (this.chatMessage != null) {
            this.avatar.setAvatar(chatMessage.getFromUserInfo());
            this.userNameLabel.setUserInfo(chatMessage.getFromUserInfo());
            this.labelMessage.setText(chatMessage.getMessage());
        }
    }

    @Override // mobi.sr.game.ui.notify.NotificationWidget, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        super.dispose();
        this.avatar.dispose();
    }
}
