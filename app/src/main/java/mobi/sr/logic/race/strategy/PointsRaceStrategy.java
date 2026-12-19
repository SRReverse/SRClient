package mobi.sr.logic.race.strategy;

import java.util.LinkedList;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.sr.common.errors.Error;
import mobi.sr.common.utils.Utils;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.database.TrackDatabase;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.race.FinishParams;
import mobi.sr.logic.race.RaceResult;
import mobi.sr.logic.race.RaceType;
import mobi.sr.logic.race.StartParams;
import mobi.sr.logic.race.award.RaceAward;
import mobi.sr.logic.race.enemies.Enemy;
import mobi.sr.logic.race.track.BaseTrack;
import mobi.sr.logic.race.track.Track;
import mobi.sr.logic.user.TimersAndCounters;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class PointsRaceStrategy implements IRaceStrategy {
    private static final int BRAKE_DISTANCE = 800;
    private static final int BRAKE_MONEY = 100;
    private static final int DISTANCE = 804;
    private static final int FUEL_TO_RACE = 0;
    private static final int LOST_EXP = 0;
    private static final int LOST_MONEY = 100;
    private static final int WIN_EXP = 0;
    private static final int WIN_MONEY = 200;
    private final Enemy enemy;
    private final User user;
    private static final int[] TRACKS = {32};

    public PointsRaceStrategy(User parent, Enemy enemy) {
        this.user = parent;
        this.enemy = enemy.getCopy();
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public void preRaceCheck(StartParams params) throws GameException {
        if (!this.user.getTimersAndCounters().isCounterAvailable(TimersAndCounters.TimerType.RATING_RACE)) {
            throw new GameException(Error.RATING_RACE_NOT_AVAILABLE);
        }
        if (!this.user.getGarage().getCurrentCar().checkSig(params.getUserSig())) {
            throw new GameException(Error.USER_SIG_FAIL);
        }
        if (!this.user.getFuel().isFuelEnought(0)) {
            throw new GameException(Error.NOT_ENOUGHT_FUEL);
        }
        if (this.enemy == null) {
            throw new GameException(Error.ENEMY_NOT_FOUND);
        }
        if (!this.enemy.isCanRace()) {
            throw new GameException(Error.CANT_RACE_WITH_THIS_ENEMY);
        }
        if (this.enemy.getType() != RaceType.POINTS) {
            throw new GameException(Error.INVALID_ENEMY_TYPE);
        }
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public void withdrawFuel() throws GameException {
        this.user.getFuel().withdrawFuel(0);
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public Track generateTrack(StartParams params) {
        int id = TRACKS[Utils.getRandomArrayValue(TRACKS.length)];
        BaseTrack base = TrackDatabase.get(id);
        Track track = Track.newInstance(base, this.user.getWorld().getCurrentDayState());
        track.setDistance(804.0f);
        track.setBrakeDistance(800.0f);
        return track;
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public void postRaceCheck(FinishParams params) throws GameException {
        if (!this.user.getGarage().getCurrentCar().checkSig(params.getUserSig())) {
            throw new GameException(Error.USER_SIG_FAIL);
        }
        if (!this.enemy.getCar().checkSig(params.getEnemySig())) {
            throw new GameException(Error.ENEMY_SIG_FAIL);
        }
        if (this.enemy.getId() != params.getEnemyId()) {
            throw new GameException(Error.WRONG_ENEMY_ID);
        }
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public RaceAward generateAward(FinishParams params) throws GameException {
        if (params.getEnemyTime() == -1.0f) {
            throw new GameException(Error.WRONG_PARAMS);
        }
        if (params.getUserTime() == -1.0f) {
            throw new GameException(Error.WRONG_PARAMS);
        }
        return params.getUserTime() < params.getEnemyTime() ? getWinAward(params) : getLostAward(params);
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public void update(FinishParams params, RaceAward award) throws GameException {
        this.user.getGarage().getCurrentCar().addDistance(params.getUserDistance());
        if (award.getResult() == RaceResult.WIN) {
            this.user.getPointsEnemies().removeEnemy(params.getEnemyId());
            this.user.getPointsEnemies().setNeedUpdate(true);
        }
        this.user.getTimersAndCounters().updateCounter(1, TimersAndCounters.TimerType.RATING_RACE);
        this.user.getTimersAndCounters().updateTimer(TimersAndCounters.TimerType.RATING_RACE);
        award.apply(this.user);
        award.setCanRepeat(false);
        award.setEnemy(this.enemy);
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public Enemy getEnemy() {
        return this.enemy;
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public void brakeRace() throws GameException {
        this.user.getFuel().withdrawFuel(0);
        this.user.getTimersAndCounters().updateCounter(1, TimersAndCounters.TimerType.RATING_RACE);
        this.user.getTimersAndCounters().updateTimer(TimersAndCounters.TimerType.RATING_RACE);
    }

    private RaceAward getWinAward(FinishParams params) {
        RaceAward award = new RaceAward(RaceType.POINTS);
        Money.MoneyBuilder builder = Money.newBuilder();
        builder.setMoney(200);
        award.setMoney(builder.build());
        award.setExp(0);
        award.setResult(RaceResult.WIN);
        award.getUpgrades().addAll(getLoot());
        if (params.getUserBreak() < params.getEnemyBreak()) {
            award.setBrakeBonus(Money.newBuilder().setMoney(100).build());
        }
        return award;
    }

    private RaceAward getLostAward(FinishParams params) {
        RaceAward award = new RaceAward(RaceType.POINTS);
        Money.MoneyBuilder builder = Money.newBuilder();
        builder.setMoney(100);
        award.setMoney(builder.build());
        award.setExp(0);
        award.setResult(RaceResult.LOST);
        if (params.getUserBreak() < params.getEnemyBreak()) {
            award.setBrakeBonus(Money.newBuilder().setMoney(100).build());
        }
        return award;
    }

    private List<CarUpgrade> getLoot() {
        return new LinkedList();
    }
}
