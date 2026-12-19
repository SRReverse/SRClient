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
import mobi.sr.logic.tournament.TournamentStatus;
import mobi.sr.logic.tournament.UserTournament;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class TournamentRaceStrategy implements IRaceStrategy {
    private static final int BRAKE_DISTANCE = 800;
    private static final int POINTS_TO_WIN = 10;
    private final Enemy enemy;
    private UserTournament tournament;
    private final User user;
    private static final int[] TRACKS = {32};

    public TournamentRaceStrategy(User parent, Enemy enemy, StartParams params) {
        this.tournament = null;
        this.user = parent;
        this.enemy = enemy.getCopy();
        this.tournament = this.user.getTournaments().getTournament(params.getTournamentId());
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public void preRaceCheck(StartParams params) throws GameException {
        if (params.getTournamentId() == -1) {
            throw new GameException(Error.TOURNAMENT_ID_NOT_SET);
        }
        this.tournament = this.user.getTournaments().getTournament(params.getTournamentId());
        if (this.tournament == null) {
            throw new GameException(Error.TOURNAMENT_NOT_FOUND);
        }
        if (!this.tournament.isCanRace(this.user)) {
            throw new GameException(Error.INVALID_TOURNAMENT_CAR);
        }
        if (this.tournament.isLost()) {
            throw new GameException(Error.TOURNAMENT_IS_LOST);
        }
        if (this.tournament.getTournament().getStatus() == TournamentStatus.SCHEDULED) {
            throw new GameException(Error.TOURNAMENT_NOT_STARTED);
        }
        if (this.tournament.getTournament().getStatus() == TournamentStatus.FINISHED) {
            throw new GameException(Error.TOURNAMENT_IS_FINISHED);
        }
        if (this.tournament.getTournament().getStatus() != TournamentStatus.IN_PROGRESS) {
            throw new GameException(Error.WRONG_TOURNAMENT_STATUS);
        }
        if (!this.user.getGarage().getCurrentCar().checkSig(params.getUserSig())) {
            throw new GameException(Error.USER_SIG_FAIL);
        }
        if (!this.user.getFuel().isFuelEnought(this.tournament.getTournament().getBase().getFuelToRace())) {
            throw new GameException(Error.NOT_ENOUGHT_FUEL);
        }
        if (this.enemy == null) {
            throw new GameException(Error.ENEMY_NOT_FOUND);
        }
        if (!this.enemy.isCanRace()) {
            throw new GameException(Error.CANT_RACE_WITH_THIS_ENEMY);
        }
        if (this.enemy.getType() != RaceType.TOURNAMENT) {
            throw new GameException(Error.INVALID_ENEMY_TYPE);
        }
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public void withdrawFuel() throws GameException {
        this.user.getFuel().withdrawFuel(this.tournament.getTournament().getBase().getFuelToRace());
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public Track generateTrack(StartParams params) {
        int id = TRACKS[Utils.getRandomArrayValue(TRACKS.length)];
        BaseTrack base = TrackDatabase.get(id);
        Track track = Track.newInstance(base, this.user.getWorld().getCurrentDayState());
        if (this.tournament != null) {
            track.setDistance(this.tournament.getTournament().getBase().getTrackSize());
        } else {
            track.setDistance(804.0f);
        }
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
        if (params.getUserTime() < params.getEnemyTime()) {
            return getWinAward();
        }
        if (params.getUserTime() > params.getEnemyTime()) {
            return getLostAward();
        }
        return getDrawAward();
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public void update(FinishParams params, RaceAward award) throws GameException {
        this.tournament.setEnemy(award.getEnemy());
        this.user.getGarage().getCurrentCar().addDistance(params.getUserDistance());
        int points = this.tournament.getPoints();
        switch (award.getResult()) {
            case WIN:
            case DRAW:
                this.tournament.setPoints(points + 1);
                break;
            case NONE:
                this.tournament.setPoints(points);
                break;
            default:
                this.tournament.setLost(true);
                break;
        }
        award.apply(this.user);
        award.setCanRepeat(false);
        award.setEnemy(null);
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public Enemy getEnemy() {
        return this.enemy;
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public void brakeRace() throws GameException {
        this.user.getFuel().withdrawFuel(this.tournament.getTournament().getBase().getFuelToRace());
        this.tournament.setLost(true);
    }

    public UserTournament getTournament() {
        return this.tournament;
    }

    private RaceAward getWinAward() {
        RaceAward award = new RaceAward(RaceType.TOURNAMENT);
        Money.MoneyBuilder builder = Money.newBuilder();
        builder.setTournamentPoints(10);
        award.setMoney(builder.build());
        award.setResult(RaceResult.WIN);
        return award;
    }

    private RaceAward getLostAward() {
        RaceAward award = new RaceAward(RaceType.TOURNAMENT);
        award.setMoney(Money.newInstance());
        award.setResult(RaceResult.LOST);
        return award;
    }

    private RaceAward getDrawAward() {
        RaceAward award = new RaceAward(RaceType.TOURNAMENT);
        award.setMoney(Money.newInstance());
        award.setResult(RaceResult.DRAW);
        return award;
    }
}
