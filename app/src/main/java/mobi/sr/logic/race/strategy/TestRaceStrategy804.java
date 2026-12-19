package mobi.sr.logic.race.strategy;

import mobi.square.common.exception.GameException;
import mobi.sr.common.errors.Error;
import mobi.sr.common.utils.Utils;
import mobi.sr.logic.config.Config;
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
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class TestRaceStrategy804 implements IRaceStrategy {
    private static final int BRAKE_DISTANCE = 800;
    private static final int DISTANCE = 804;
    private final User user;
    private static final int[] TRACKS = {32};

    public TestRaceStrategy804(User parent) {
        this.user = parent;
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public void preRaceCheck(StartParams params) throws GameException {
        if (!this.user.getMoney().checkMoney(Config.MONEY_FOR_TEST_RACE)) {
            throw new GameException(Error.NOT_ENOUGHT_MONEY);
        }
        if (!this.user.getGarage().getCurrentCar().checkSig(params.getUserSig())) {
            throw new GameException(Error.USER_SIG_FAIL);
        }
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public void withdrawFuel() throws GameException {
        this.user.getMoney().withdraw(Config.MONEY_FOR_TEST_RACE);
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
        RaceAward award = new RaceAward(RaceType.TEST804);
        Money.MoneyBuilder builder = Money.newBuilder();
        award.setMoney(builder.build());
        award.setResult(RaceResult.WIN);
        award.setCanRepeat(true);
        return award;
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public void update(FinishParams params, RaceAward award) throws GameException {
        this.user.getGarage().getCurrentCar().addDistance(params.getUserDistance());
        award.setCanRepeat(false);
        award.apply(this.user);
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public Enemy getEnemy() {
        return null;
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public void brakeRace() throws GameException {
    }
}
