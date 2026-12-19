package mobi.sr.logic.tournament;

import com.google.protobuf.InvalidProtocolBufferException;
import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.errors.Error;
import mobi.sr.logic.race.enemies.Enemy;
import mobi.sr.logic.user.User;
import org.joda.time.DateTimeUtils;

/* JADX INFO: loaded from: classes3.dex */
public class UserTournament implements ProtoConvertor<mobi.sr.common.proto.compiled.Tournament.UserTournamentProto> {
    private Enemy enemy;
    private boolean isLost;
    private boolean isRegistered;
    private int points;
    private Tournament tournament;
    private long tournamentId;
    private int tryesLeft;

    public static UserTournament valueOf(byte[] data) throws GameException {
        if (data == null) {
            return null;
        }
        try {
            return newInstance(mobi.sr.common.proto.compiled.Tournament.UserTournamentProto.parseFrom(data));
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static UserTournament newInstance(mobi.sr.common.proto.compiled.Tournament.UserTournamentProto proto) {
        UserTournament instance = new UserTournament();
        instance.fromProto(proto);
        return instance;
    }

    public UserTournament(Tournament tournament) {
        this.tournamentId = 0L;
        this.tryesLeft = 0;
        this.points = 0;
        this.enemy = null;
        this.isLost = false;
        this.tournament = null;
        this.isRegistered = false;
        this.tournamentId = tournament.getId();
        this.tryesLeft = tournament.getBase().getTryesCount();
        this.tournament = tournament;
    }

    private UserTournament() {
        this.tournamentId = 0L;
        this.tryesLeft = 0;
        this.points = 0;
        this.enemy = null;
        this.isLost = false;
        this.tournament = null;
        this.isRegistered = false;
    }

    public boolean isCanRace(User user) {
        if (user.getGarage().getCurrentCar() == null) {
            return false;
        }
        boolean classCheck = getTournament().getBase().checkClasses(user.getGarage().getCurrentCar().getCarClass());
        float hpt = user.getGarage().getCurrentCar().getHp() / (user.getGarage().getCurrentCar().getCarMass() * 0.001f);
        boolean powerCheck = getTournament().getBase().checkHpt(Math.round(hpt));
        return classCheck && powerCheck;
    }

    public boolean isCanRegister(User user) {
        return isCanRace(user);
    }

    public void register(User user) throws GameException {
        if (user.getGarage().getCurrentCar() == null) {
            throw new GameException(Error.USER_HAS_NO_CARS);
        }
        if (isCanRace(user)) {
            this.isRegistered = true;
            setLost(false);
            return;
        }
        throw new GameException(Error.INVALID_CAR_CLASS);
    }

    public long getRemainTime() {
        long remainTime = getTournament().getTaskTime() - DateTimeUtils.currentTimeMillis();
        if (remainTime < 0) {
            return 0L;
        }
        return remainTime;
    }

    public long getTournamentId() {
        return this.tournamentId;
    }

    public int getTryesLeft() {
        return this.tryesLeft;
    }

    public void setTryesLeft(int tryesLeft) {
        this.tryesLeft = tryesLeft;
    }

    public boolean isCanByuTry() {
        return getTryesLeft() > 0;
    }

    public Enemy getEnemy() {
        return this.enemy;
    }

    public void setEnemy(Enemy enemy) {
        this.enemy = enemy;
    }

    public boolean isHasEnemy() {
        return this.enemy != null;
    }

    public int getPoints() {
        return this.points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public boolean isLost() {
        return this.isLost;
    }

    public void setLost(boolean isLost) {
        this.isLost = isLost;
    }

    public Tournament getTournament() {
        return this.tournament;
    }

    public TournamentStatus getStatus() {
        return this.tournament.getStatus();
    }

    public boolean isRegistered() {
        return this.isRegistered;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Tournament.UserTournamentProto proto) {
        reset();
        this.tournamentId = proto.getTournamentId();
        this.tryesLeft = proto.getTryesLeft();
        this.points = proto.getPoints();
        if (proto.hasEnemy()) {
            this.enemy = Enemy.newInstance(proto.getEnemy());
        }
        this.isLost = proto.getIsLost();
        this.tournament = Tournament.newInstance(proto.getTournament());
        this.isRegistered = proto.getIsRegistered();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Tournament.UserTournamentProto toProto() {
        mobi.sr.common.proto.compiled.Tournament.UserTournamentProto.Builder builder = mobi.sr.common.proto.compiled.Tournament.UserTournamentProto.newBuilder();
        builder.setTournamentId(this.tournamentId);
        builder.setTryesLeft(this.tryesLeft);
        builder.setPoints(this.points);
        if (this.enemy != null) {
            builder.setEnemy(this.enemy.toProto());
        }
        builder.setIsLost(this.isLost);
        builder.setTournament(this.tournament.toProto());
        builder.setIsRegistered(this.isRegistered);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.enemy = null;
    }
}
