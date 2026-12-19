package mobi.sr.game.ui.garage.chat;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import mobi.sr.game.ColorSchema;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class ChatUnreadWidget extends Container {
    private Image bg;
    private int value;
    private AdaptiveLabel valueLabel;

    public ChatUnreadWidget() {
        this.value = 0;
        TextureAtlas common = SRGame.getInstance().getAtlasCommon();
        this.bg = new Image(common.findRegion("chat_unread_bg"));
        this.bg.setFillParent(true);
        addActor(this.bg);
        this.value = 0;
        this.valueLabel = AdaptiveLabel.newInstance(String.valueOf(this.value), SRGame.getInstance().getFontSairaExtraCondencedSemiBold(), ColorSchema.CHAT_UNREAD_COLOR, 52.0f);
        this.valueLabel.setAlignment(1);
        this.valueLabel.setFillParent(true);
        addActor(this.valueLabel);
        setVisible(false);
    }

    public void setUnreadCount(int unreadCount) {
        this.value = unreadCount;
        if (this.value > 47) {
            this.value = 47;
        }
        this.valueLabel.setText(String.valueOf(this.value));
        if (this.value > 0) {
            setVisible(true);
        } else {
            setVisible(false);
        }
    }

    public int getUnread() {
        return this.value;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getWidth() {
        return this.bg.getWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return getWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getHeight() {
        return this.bg.getHeight();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return getHeight();
    }
}
