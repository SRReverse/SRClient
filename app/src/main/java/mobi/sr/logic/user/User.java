package mobi.sr.logic.user;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import mobi.square.common.proto.ProtoConvertor;
import mobi.square.common.social.SocialType;
import mobi.sr.common.proto.compiled.Social;
import mobi.sr.logic.car.paint.UserPaints;
import mobi.sr.logic.challenge.Challenges;
import mobi.sr.logic.chat.Chat;
import mobi.sr.logic.dyno.Dyno;
import mobi.sr.logic.fuel.Fuel;
import mobi.sr.logic.garage.Garage;
import mobi.sr.logic.inventory.Inventory;
import mobi.sr.logic.mail.MailBox;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.quests.UserQuests;
import mobi.sr.logic.race.RaceResult;
import mobi.sr.logic.race.enemies.PointsEnemies;
import mobi.sr.logic.race.enemies.UserEnemies;
import mobi.sr.logic.top.Top;
import mobi.sr.logic.tournament.UserTournaments;
import mobi.sr.logic.world.World;

/* JADX INFO: loaded from: classes.dex */
public class User implements ProtoConvertor<mobi.sr.common.proto.compiled.User.UserProto> {
    private Challenges challenges;
    private Chat chat;
    private Dyno dyno;
    private UserEnemies enemies;
    private int exp;
    private Fuel fuel;
    private Garage garage;
    private long id;
    private UserInfo info;
    private Inventory inventory;
    private int level;
    private List<ILevelUpListener> levelUpListeners;
    private List<IUserListener> listeners;
    private MailBox mail;
    private Money money;
    private PointsEnemies pointsEnemies;
    private UserQuests quests;
    private TimersAndCounters timersAndCounters;
    private Top top;
    private UserTournaments tournaments;
    private UserPaints userPaints;
    private World world;
    private long dailyBonusTime = 0;
    private boolean challengesUpdated = false;
    private SocialType socialType = SocialType.DEBUG;

    public static User valueOf(byte[] bytes) {
        if (bytes == null) {
            return null;
        }
        User result = getDymmy();
        try {
            result.fromProto(mobi.sr.common.proto.compiled.User.UserProto.parseFrom(bytes));
            if (result.getId() == -1) {
                return null;
            }
            return result;
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        }
    }

    private static User getDymmy() {
        return new User(-1L);
    }

    public User(long id) {
        this.id = 0L;
        this.level = 0;
        this.exp = 0;
        this.money = null;
        this.fuel = null;
        this.garage = null;
        this.inventory = null;
        this.enemies = null;
        this.info = null;
        this.quests = null;
        this.world = null;
        this.mail = null;
        this.chat = null;
        this.tournaments = null;
        this.top = null;
        this.pointsEnemies = null;
        this.timersAndCounters = null;
        this.challenges = null;
        this.listeners = null;
        this.levelUpListeners = null;
        this.dyno = null;
        this.userPaints = null;
        this.id = id;
        this.level = 1;
        this.exp = 0;
        this.money = Money.newInstance();
        this.fuel = new Fuel();
        this.info = new UserInfo(id);
        this.garage = new Garage();
        this.inventory = new Inventory();
        this.listeners = new LinkedList();
        this.levelUpListeners = new LinkedList();
        this.enemies = UserEnemies.newInstance();
        this.quests = new UserQuests();
        this.world = new World();
        this.mail = new MailBox();
        this.chat = new Chat();
        this.tournaments = new UserTournaments();
        this.top = new Top();
        this.pointsEnemies = new PointsEnemies();
        this.timersAndCounters = new TimersAndCounters();
        this.challenges = new Challenges();
        this.dyno = new Dyno();
        this.userPaints = new UserPaints();
    }

    public long getId() {
        return this.id;
    }

    public int getLevel() {
        return this.level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getExp() {
        return this.exp;
    }

    public void setExp(int exp) {
        this.exp = exp;
    }

    public int getExpToLevel() {
        return (getLevel() * 10) + 50;
    }

    public int getExpToCurrentLevel() {
        return ((getLevel() - 1) * 10) + 50;
    }

    public static int getMaxLevel() {
        return 100;
    }

    public int addExp(int exp) {
        if (exp <= 0) {
            return 0;
        }
        int expToLevel = getExpToLevel();
        if (this.exp + exp >= expToLevel) {
            this.level++;
            int i = 0 + 1;
            if (this.level > getMaxLevel()) {
                this.level = getMaxLevel();
                this.exp = getExpToLevel();
                return 0;
            }
            LevelUpAward award = new LevelUpAward(this.level);
            for (ILevelUpListener levelUpListener : this.levelUpListeners) {
                levelUpListener.onLevelUp(this.level, award);
            }
            int deltaExp = expToLevel - this.exp;
            this.exp = 0;
            int levelUp = addExp(exp - deltaExp) + 1;
            return levelUp;
        }
        this.exp += exp;
        return 0;
    }

    public Money getMoney() {
        return this.money;
    }

    public Fuel getFuel() {
        return this.fuel;
    }

    public UserInfo getInfo() {
        return this.info;
    }

    public void setInfo(UserInfo info) {
        this.info = info;
    }

    public Locale getLocale() {
        return this.info.getLocale();
    }

    public Garage getGarage() {
        return this.garage;
    }

    public Inventory getInventory() {
        return this.inventory;
    }

    public UserEnemies getEnemies() {
        return this.enemies;
    }

    public void setEnemies(UserEnemies enemies) {
        this.enemies = enemies;
    }

    public UserQuests getQuests() {
        return this.quests;
    }

    public void setQuests(UserQuests quests) {
        this.quests = quests;
    }

    public World getWorld() {
        return this.world;
    }

    public void setWorld(World world) {
        this.world = world;
    }

    public MailBox getMail() {
        return this.mail;
    }

    public void setMail(MailBox mail) {
        this.mail = mail;
    }

    public Chat getChat() {
        return this.chat;
    }

    public void setChat(Chat chat) {
        this.chat = chat;
    }

    public UserTournaments getTournaments() {
        return this.tournaments;
    }

    public void setTournaments(UserTournaments tournaments) {
        this.tournaments = tournaments;
    }

    public Top getTop() {
        return this.top;
    }

    public void setTop(Top top) {
        this.top = top;
    }

    public int getPlace() {
        return getTop().getPlace();
    }

    public int getRating() {
        return getTop().getRating();
    }

    public long getDailyBonusTime() {
        return this.dailyBonusTime;
    }

    public void setDailyBonusTime(long dailyBonusTime) {
        this.dailyBonusTime = dailyBonusTime;
    }

    public PointsEnemies getPointsEnemies() {
        return this.pointsEnemies;
    }

    public void setPointsEnemies(PointsEnemies pointsEnemies) {
        this.pointsEnemies = pointsEnemies;
    }

    public TimersAndCounters getTimersAndCounters() {
        return this.timersAndCounters;
    }

    public void setTimersAndCounters(TimersAndCounters timersAndCounters) {
        this.timersAndCounters = timersAndCounters;
    }

    public Challenges getChallenges(boolean needUpdate) {
        if ((needUpdate || !this.challengesUpdated) && this.challenges != null) {
            this.challenges.update(this);
            this.challengesUpdated = true;
        }
        return this.challenges;
    }

    public void setChallenges(Challenges challenges) {
        this.challenges = challenges;
    }

    public SocialType getSocialType() {
        return this.socialType;
    }

    public void setSocialType(SocialType socialType) {
        this.socialType = socialType;
    }

    public UserABType getABType() {
        int typeById = ((int) getId()) % 3;
        switch (typeById) {
            case 0:
                return UserABType.CONTROL;
            case 1:
                return UserABType.A;
            case 2:
                return UserABType.B;
            default:
                return UserABType.CONTROL;
        }
    }

    public Dyno getDyno() {
        return this.dyno;
    }

    public void setDyno(Dyno dyno) {
        this.dyno = dyno;
    }

    public UserPaints getUserPaints() {
        return this.userPaints;
    }

    public void setUserPaints(UserPaints userPaints) {
        this.userPaints = userPaints;
    }

    public void addLevelUpListener(ILevelUpListener listener) {
        this.levelUpListeners.add(listener);
    }

    public void removeLevelUpListener(ILevelUpListener listener) {
        this.levelUpListeners.remove(listener);
    }

    public void clearLevelUpListeners() {
        this.levelUpListeners.clear();
    }

    public void addListener(IUserListener listener) {
        this.listeners.add(listener);
    }

    public void removeListener(IUserListener listener) {
        this.listeners.remove(listener);
    }

    public void clearListeners() {
        this.listeners.clear();
    }

    void notifyOnLevelUp(LevelUpAward award) {
        for (IUserListener listener : this.listeners) {
            listener.onLevelUp(award);
        }
    }

    @Deprecated
    public void notifyOnChatRace(UserInfo info, RaceResult result) {
        for (IUserListener listener : this.listeners) {
            listener.onChatRace(info, result);
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.User.UserProto proto) {
        reset();
        this.id = proto.getId();
        this.level = proto.getLevel();
        this.exp = proto.getExp();
        this.money.fromProto(proto.getMoney());
        this.fuel.fromProto(proto.getFuel());
        this.info.fromProto(proto.getInfo());
        this.garage.fromProto(proto.getGarage());
        this.inventory.fromProto(proto.getInventory());
        this.enemies.fromProto(proto.getEnemies());
        this.world.fromProto(proto.getWorld());
        this.quests.fromProto(proto.getQuests());
        this.mail.fromProto(proto.getMail());
        this.chat.fromProto(proto.getChat());
        this.tournaments.fromProto(proto.getTournaments());
        this.top.fromProto(proto.getTop());
        this.dailyBonusTime = proto.getDailyBonusTime();
        this.pointsEnemies.fromProto(proto.getPointsEnemies());
        this.timersAndCounters.fromProto(proto.getTimersAndCounters());
        this.challenges.fromProto(proto.getChallenges());
        this.challenges.update(this);
        this.socialType = SocialType.valueOf(proto.getSocialType().toString());
        this.dyno.fromProto(proto.getDyno());
        this.userPaints.fromProto(proto.getPaints());
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.User.UserProto toProto() {
        mobi.sr.common.proto.compiled.User.UserProto.Builder proto = mobi.sr.common.proto.compiled.User.UserProto.newBuilder();
        proto.setId(this.id);
        proto.setLevel(this.level);
        proto.setExp(this.exp);
        proto.setMoney(this.money.toProto());
        proto.setFuel(this.fuel.toProto());
        proto.setInfo(this.info.toProto());
        proto.setGarage(this.garage.toProto());
        proto.setInventory(this.inventory.toProto());
        proto.setEnemies(this.enemies.toProto());
        proto.setWorld(this.world.toProto());
        proto.setQuests(this.quests.toProto());
        proto.setMail(this.mail.toProto());
        proto.setChat(this.chat.toProto());
        proto.setTournaments(this.tournaments.toProto());
        proto.setTop(this.top.toProto());
        proto.setDailyBonusTime(this.dailyBonusTime);
        proto.setPointsEnemies(this.pointsEnemies.toProto());
        proto.setTimersAndCounters(this.timersAndCounters.toProto());
        proto.setChallenges(this.challenges.toProto());
        proto.setSocialType(Social.SocialType.valueOf(this.socialType.toString()));
        proto.setDyno(this.dyno.toProto());
        proto.setPaints(this.userPaints.toProto());
        return proto.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
    }

    public String toString() {
        return "User{id=" + this.id + '}';
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        User user = (User) o;
        return this.id == user.id;
    }

    public int hashCode() {
        return (int) (this.id ^ (this.id >>> 32));
    }
}
