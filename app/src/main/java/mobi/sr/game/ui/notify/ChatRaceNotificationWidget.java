package mobi.sr.game.ui.notify;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.logic.race.RaceResult;
import mobi.sr.logic.user.UserInfo;
import org.apache.commons.lang3.StringUtils;

/* JADX INFO: loaded from: classes3.dex */
public class ChatRaceNotificationWidget extends InfoNotificationWidget {
    private ChatRaceNotificationWidget() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        setIcon(new TextureRegionDrawable(atlasCommon.findRegion("notify_icon_chat_race")));
    }

    public static ChatRaceNotificationWidget newInstance() {
        ChatRaceNotificationWidget instance = new ChatRaceNotificationWidget();
        return instance;
    }

    public void setInfo(UserInfo info, RaceResult result) {
        setTitle(SRGame.getInstance().getString("L_CHAT_RACE_NOTIFICATION_TITLE", new Object[0]));
        switch (result) {
            case LOST:
                setMessage(SRGame.getInstance().getString("L_CHAT_RACE_NOTIFICATION_LOST", new Object[0]) + StringUtils.SPACE + info.getName());
                break;
            default:
                setMessage(SRGame.getInstance().getString("L_CHAT_RACE_NOTIFICATION_WIN", new Object[0]) + StringUtils.SPACE + info.getName());
                break;
        }
    }
}
