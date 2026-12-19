package mobi.sr.game.ui.notify;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.Queue;
import java.util.List;
import mobi.sr.game.SRGame;
import mobi.sr.game.logic.events.CompleteQuestEvent;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.garage.chat.events.ChatEvents;
import mobi.sr.game.ui.notify.events.OnChatRaceEvent;
import mobi.sr.game.ui.notify.events.OnNewMailEvent;
import mobi.sr.game.ui.notify.events.OnServerShotdownEvent;
import mobi.sr.game.ui.notify.events.OnTournamentEvent;
import mobi.sr.logic.car.base.BaseCar;
import mobi.sr.logic.chat.ChatMessage;
import mobi.sr.logic.chat.ChatRoom;
import mobi.sr.logic.chat.ChatRoomType;
import mobi.sr.logic.mail.MailMessage;
import mobi.sr.logic.quests.IQuestListener;
import mobi.sr.logic.quests.Quest;
import mobi.sr.logic.race.RaceResult;
import mobi.sr.logic.shop.Shop;
import mobi.sr.logic.tournament.Tournament;
import mobi.sr.logic.user.User;
import mobi.sr.logic.user.UserInfo;
import net.engio.mbassy.listener.Handler;
import org.apache.commons.lang3.StringUtils;

/* JADX INFO: loaded from: classes.dex */
public class NotificationCenter implements IQuestListener, Disposable {
    private final GameStage stage;
    private final NotificationWidget.NotificationWidgetListener listener = new NotificationWidget.NotificationWidgetListener() { // from class: mobi.sr.game.ui.notify.NotificationCenter.1
        @Override // mobi.sr.game.ui.notify.NotificationWidget.NotificationWidgetListener
        public void onShow(NotificationWidget sender) {
        }

        @Override // mobi.sr.game.ui.notify.NotificationWidget.NotificationWidgetListener
        public void onHide(NotificationWidget sender) {
            if (sender == NotificationCenter.this.current) {
                NotificationCenter.this.current = null;
            } else {
                NotificationCenter.this.queue.removeValue(sender, true);
            }
            sender.remove();
            sender.dispose();
            if (NotificationCenter.this.queue.size > 0) {
                NotificationCenter.this.current = (NotificationWidget) NotificationCenter.this.queue.removeFirst();
                NotificationCenter.this.current.toFront();
                NotificationCenter.this.current.show();
            }
        }
    };
    private boolean isEnabledChatNotify = true;
    private boolean isEnabledMailNotify = true;
    private boolean isEnabledQuestNotify = true;
    private boolean isEnabledTournamentNotify = true;
    private User user = null;
    private final Queue<NotificationWidget> queue = new Queue<>();
    private NotificationWidget current = null;

    public NotificationCenter(GameStage stage) {
        this.stage = stage;
        SRGame.getInstance().getGlobalBus().subscribe(this);
    }

    public void addListeners(User user) {
        if (user == null) {
            throw new IllegalArgumentException("user cannot be null");
        }
        if (this.user != user) {
            if (this.user != null) {
                removeListeners();
            }
            this.user = user;
            this.user.getQuests().addListener(this);
        }
    }

    public void removeListeners() {
        if (this.user != null) {
            this.user.getQuests().removeListener(this);
            this.user = null;
        }
    }

    public boolean isEnabledChatNotify() {
        return this.isEnabledChatNotify;
    }

    public void setEnabledChatNotify(boolean isEnabledChatNotify) {
        this.isEnabledChatNotify = isEnabledChatNotify;
    }

    public boolean isEnabledMailNotify() {
        return this.isEnabledMailNotify;
    }

    public void setEnabledMailNotify(boolean isEnabledMailNotify) {
        this.isEnabledMailNotify = isEnabledMailNotify;
    }

    public boolean isEnabledQuestNotify() {
        return this.isEnabledQuestNotify;
    }

    public void setEnabledQuestNotify(boolean isEnabledQuestNotify) {
        this.isEnabledQuestNotify = isEnabledQuestNotify;
    }

    public boolean isEnabledTournamentNotify() {
        return this.isEnabledTournamentNotify;
    }

    public void setEnabledTournamentNotify(boolean isEnabledTournamentNotify) {
        this.isEnabledTournamentNotify = isEnabledTournamentNotify;
    }

    @Override // mobi.sr.logic.quests.IQuestListener
    public void onComplete(Quest quest) {
        if (this.isEnabledQuestNotify) {
            QuestNotificationWidget widget = QuestNotificationWidget.newInstance();
            widget.setQuest(quest);
            widget.pack();
            addNotification(widget);
        }
        SRGame.getInstance().getGlobalBus().post(new CompleteQuestEvent(quest)).now();
    }

    public void onNewLevel(int oldLevel, int newLevel) {
        List<BaseCar> oldCarList = Shop.getInstance().getCars(1, oldLevel);
        List<BaseCar> newCarList = Shop.getInstance().getCars(1, newLevel);
        if (newCarList.size() > oldCarList.size()) {
            TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
            InfoNotificationWidget widget = InfoNotificationWidget.newInstance();
            widget.setIcon(new TextureRegionDrawable(atlasCommon.findRegion("notify_icon_available_new_car")));
            widget.setTitle(SRGame.getInstance().getString("L_NOTIFICATION_CENTER_AVAILABLE_NEW_CAR_TITLE", new Object[0]));
            widget.pack();
            addNotification(widget);
        }
    }

    public void onChatRace(UserInfo info, RaceResult result) {
        ChatRaceNotificationWidget widget = ChatRaceNotificationWidget.newInstance();
        widget.setInfo(info, result);
        widget.pack();
        addNotification(widget);
    }

    public void onServerShutdown(int seconds) {
        ChatRaceNotificationWidget widget = ChatRaceNotificationWidget.newInstance();
        widget.setTitle(SRGame.getInstance().getString("L_NOTIFICATION_CENTER_SERVER_REBOOT_IN", new Object[0]) + StringUtils.SPACE + seconds + StringUtils.SPACE + SRGame.getInstance().getString("L_NOTIFICATION_CENTER_SERVER_REBOOT_IN_SEC", new Object[0]));
        widget.pack();
        addNotification(widget);
    }

    public void addNotification(NotificationWidget widget) {
        if (widget == null) {
            throw new IllegalArgumentException("widget cannot be null");
        }
        widget.addListener(this.listener);
        this.stage.addActor(widget);
        this.stage.handle(null);
        if (this.current != null) {
            this.queue.addLast(widget);
        } else {
            this.current = widget;
            this.current.show();
        }
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        if (this.current != null) {
            this.current.clearActions();
            this.current.remove();
            this.current.dispose();
            this.current = null;
        }
        for (NotificationWidget widget : this.queue) {
            widget.clearActions();
            widget.remove();
            widget.dispose();
        }
        this.queue.clear();
        SRGame.getInstance().getGlobalBus().unsubscribe(this);
    }

    @Handler
    public void onNotificationEvent(NotificationEvent event) {
        switch (event.getEvent()) {
            case ON_SHUTDOWN_EVENT:
                try {
                    onServerShutdown(((Integer) Integer.class.cast(event.getParams()[0])).intValue());
                } catch (Exception e) {
                    e.printStackTrace();
                    return;
                }
                break;
        }
    }

    @Handler
    public void onChatMessageEvent(ChatEvents.OnNewMessageEvent event) {
        ChatRoom room = event.getRoom();
        ChatMessage message = event.getMessage();
        if (this.isEnabledChatNotify && room.getType() == ChatRoomType.PRIVATE && message.getFromUid() != SRGame.getInstance().getUser().getId()) {
            ChatNotificationWidget widget = ChatNotificationWidget.newInstance();
            widget.setChatMessage(message);
            widget.pack();
            addNotification(widget);
        }
    }

    @Handler
    public void onChatRaceEvent(OnChatRaceEvent event) {
        UserInfo info = event.getInfo();
        RaceResult result = event.getResult();
        ChatRaceNotificationWidget widget = ChatRaceNotificationWidget.newInstance();
        widget.setInfo(info, result);
        widget.pack();
        addNotification(widget);
    }

    @Handler
    public void onNewMailEvent(OnNewMailEvent event) {
        MailMessage message = event.getMessage();
        if (this.isEnabledMailNotify) {
            MailNotificationWidget widget = MailNotificationWidget.newInstance();
            widget.setMailMessage(message);
            widget.pack();
            addNotification(widget);
        }
    }

    @Handler
    public void onServerShutdownEvent(OnServerShotdownEvent event) {
        event.getSeconds();
    }

    @Handler
    public void onTournamentStartEvent(OnTournamentEvent.OnTournamentStartEvent event) {
        Tournament tournament = event.getTournament();
        if (this.isEnabledTournamentNotify) {
            TournamentNotificationWidget widget = TournamentNotificationWidget.newInstance();
            widget.setTournament(tournament);
            widget.pack();
            addNotification(widget);
        }
    }

    @Handler
    public void onTournamentFinishEvent(OnTournamentEvent.OnTournamentFinishEvent event) {
        Tournament tournament = event.getTournament();
        if (this.isEnabledTournamentNotify) {
            TournamentNotificationWidget widget = TournamentNotificationWidget.newInstance();
            widget.setTournament(tournament);
            widget.pack();
            addNotification(widget);
        }
    }

    @Handler
    public void onTournamentScheduleEvent(OnTournamentEvent.OnTournamentScheduleEvent event) {
    }
}
