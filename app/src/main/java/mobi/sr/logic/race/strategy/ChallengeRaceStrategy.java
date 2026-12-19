package mobi.sr.logic.race.strategy;

import mobi.square.common.exception.GameException;
import mobi.sr.common.errors.Error;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.challenge.ChallengeItem;
import mobi.sr.logic.challenge.ChallengeTrack;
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
public class ChallengeRaceStrategy implements IRaceStrategy {
    private static final int BRAKE_DISTANCE = 800;
    private static final int FUEL_TO_RACE = 0;
    private final ChallengeItem challenge;
    private final ChallengeTrack track;
    private final User user;
    private final UserCar userCar;

    public ChallengeRaceStrategy(User parent, StartParams params) {
        this.user = parent;
        this.challenge = this.user.getChallenges(true).getChallengeById(params.getChallengeId());
        if (this.challenge != null) {
            this.track = this.challenge.getTrackById(params.getTrackId());
        } else {
            this.track = null;
        }
        this.userCar = this.user.getGarage().getCar(params.getCarId());
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public void preRaceCheck(StartParams params) throws GameException {
        if (this.challenge == null) {
            throw new GameException(Error.CHALLEGE_NOT_FOUND);
        }
        if (this.track == null) {
            throw new GameException(Error.CHALLEGE_TRACK_NOT_FOUND);
        }
        if (!this.challenge.isActive()) {
            throw new GameException(Error.CHALLEGE_NOT_ACTIVE);
        }
        if (this.challenge.getTimer() > 0) {
            throw new GameException(Error.CHALLENGE_RACE_NOT_AVAILABLE);
        }
        if (this.challenge.getTryes() <= 0) {
            throw new GameException(Error.CHALLENGE_RACE_NOT_AVAILABLE);
        }
        if (!this.user.getFuel().isFuelEnought(0)) {
            throw new GameException(Error.NOT_ENOUGHT_FUEL);
        }
        if (this.userCar == null) {
            throw new GameException(Error.CAR_NOT_FOUND);
        }
        if (!this.userCar.checkSig(params.getUserSig())) {
            throw new GameException(Error.USER_SIG_FAIL);
        }
        if (!this.challenge.checkCar(this.userCar)) {
            throw new GameException(Error.INVALID_CAR_TO_CHALLENGE);
        }
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public void withdrawFuel() throws GameException {
        this.user.getFuel().withdrawFuel(0);
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public Track generateTrack(StartParams params) {
        BaseTrack base = TrackDatabase.get(this.track.getBase().getTrackId());
        Track track = Track.newInstance(base, this.user.getWorld().getCurrentDayState());
        track.setDistance(this.track.getDistance());
        track.setBrakeDistance(800.0f);
        return track;
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public void postRaceCheck(FinishParams params) throws GameException {
        if (!this.userCar.checkSig(params.getUserSig())) {
            throw new GameException(Error.USER_SIG_FAIL);
        }
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public RaceAward generateAward(FinishParams params) throws GameException {
        RaceResult result;
        if (params.getUserTime() == -1.0f) {
            throw new GameException(Error.WRONG_PARAMS);
        }
        float userTime = params.getUserTime();
        float trackTime = this.track.getTime();
        RaceAward award = new RaceAward(RaceType.CHALLENGE);
        if (userTime < trackTime) {
            result = RaceResult.WIN;
            Money.MoneyBuilder builder = Money.newBuilder();
            builder.setMoney(this.track.getAward().getMoney());
            builder.setGold(this.track.getAward().getGold());
            award.setMoney(builder.build());
            award.setLootId(this.track.getBase().getLootId());
            award.setCanRepeat(false);
        } else {
            result = RaceResult.LOST;
            award.setCanRepeat(false);
        }
        award.setResult(result);
        award.setUserTime(userTime);
        award.setTrackTime(trackTime);
        award.setBestTime(this.track.getBestTime());
        return award;
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public void update(FinishParams params, RaceAward award) throws GameException {
        if (award.getResult() == RaceResult.WIN) {
            this.userCar.addDistance(params.getUserDistance());
            this.challenge.updateCounter();
            this.challenge.updateDelay();
        }
        if (!this.track.isHasResult() || this.track.getBestTime() > params.getUserTime()) {
            this.track.setBestTime(params.getUserTime());
        }
        award.apply(this.user);
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public Enemy getEnemy() {
        return null;
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public void brakeRace() throws GameException {
        this.user.getFuel().withdrawFuel(0);
    }
}
