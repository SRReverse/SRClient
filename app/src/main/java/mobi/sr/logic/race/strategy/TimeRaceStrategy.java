package mobi.sr.logic.race.strategy;

import mobi.square.common.exception.GameException;
import mobi.sr.common.errors.Error;
import mobi.sr.common.utils.Utils;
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
public class TimeRaceStrategy implements IRaceStrategy {
    private static final int BRAKE_DISTANCE = 800;
    private static final int DISTANCE = 804;
    private static final int EXP = 0;
    public static final int FUEL_TO_RACE = 0;
    private static final int MONEY = 100;
    private final User user;
    private static final int[] TRACKS = {32};

    public TimeRaceStrategy(User parent) {
        this.user = parent;
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public void preRaceCheck(StartParams params) throws GameException {
        if (!this.user.getTimersAndCounters().isCounterAvailable(TimersAndCounters.TimerType.TIME_RACE)) {
            throw new GameException(Error.TIME_RACE_NOT_AVAILABLE);
        }
        if (!this.user.getGarage().getCurrentCar().checkSig(params.getUserSig())) {
            throw new GameException(Error.USER_SIG_FAIL);
        }
        if (!this.user.getFuel().isFuelEnought(0)) {
            throw new GameException(Error.NOT_ENOUGHT_FUEL);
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
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public RaceAward generateAward(FinishParams params) throws GameException {
        if (params.getUserTime() <= -1.0f) {
            throw new GameException(Error.WRONG_PARAMS);
        }
        RaceAward award = new RaceAward(RaceType.TIME);
        Money.MoneyBuilder builder = Money.newBuilder();
        builder.setMoney(100);
        award.setMoney(builder.build());
        award.setExp(0);
        award.setResult(RaceResult.WIN);
        award.setCanRepeat(true);
        return award;
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public void update(FinishParams params, RaceAward award) throws GameException {
        this.user.getGarage().getCurrentCar().addDistance(params.getUserDistance());
        this.user.getTimersAndCounters().updateCounter(1, TimersAndCounters.TimerType.TIME_RACE);
        this.user.getTimersAndCounters().updateTimer(TimersAndCounters.TimerType.TIME_RACE);
        award.setCanRepeat(this.user.getTimersAndCounters().isCounterAvailable(TimersAndCounters.TimerType.TIME_RACE));
        award.apply(this.user);
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public Enemy getEnemy() {
        return null;
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public void brakeRace() throws GameException {
        this.user.getFuel().withdrawFuel(0);
        this.user.getTimersAndCounters().updateCounter(1, TimersAndCounters.TimerType.TIME_RACE);
        this.user.getTimersAndCounters().updateTimer(TimersAndCounters.TimerType.TIME_RACE);
    }
}
