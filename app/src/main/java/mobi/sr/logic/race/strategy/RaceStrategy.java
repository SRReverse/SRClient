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
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class RaceStrategy implements IRaceStrategy {
    private static final int BRAKE_DISTANCE = 800;
    private static final int DISTANCE = 402;
    public static final int FUEL_TO_RACE = 5;
    private static final int LOST_EXP = 1;
    private static final int LOST_MONEY = 100;
    private static final int WIN_EXP = 3;
    private static final int WIN_MONEY = 600;
    private static final int WIN_MONEY_2 = 800;
    private static final int WIN_MONEY_3 = 1000;
    private final Enemy enemy;
    private final User user;
    private static final int[] TRACKS = {29, 30, 31, 32, 33};
    private static final int[] LOOT_IDS = {4, 1000};

    public RaceStrategy(User parent, Enemy enemy) {
        this.user = parent;
        this.enemy = enemy.getCopy();
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public void preRaceCheck(StartParams params) throws GameException {
        if (!this.user.getGarage().getCurrentCar().checkSig(params.getUserSig())) {
            throw new GameException(Error.USER_SIG_FAIL);
        }
        if (this.user.getEnemies().isNeedUpdate(this.user.getGarage().getCurrentCarId())) {
            throw new GameException(Error.NEED_UPDATE_ENEMY_LIST);
        }
        if (!this.user.getFuel().isFuelEnought(5)) {
            throw new GameException(Error.NOT_ENOUGHT_FUEL);
        }
        if (this.enemy == null) {
            throw new GameException(Error.ENEMY_NOT_FOUND);
        }
        if (!this.enemy.isCanRace()) {
            throw new GameException(Error.CANT_RACE_WITH_THIS_ENEMY);
        }
        if (this.enemy.getType() != RaceType.RACE) {
            throw new GameException(Error.INVALID_ENEMY_TYPE);
        }
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public void withdrawFuel() throws GameException {
        this.user.getFuel().withdrawFuel(5);
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public Track generateTrack(StartParams params) {
        int id = params.getTrackId() == -1 ? TRACKS[Utils.getRandomArrayValue(TRACKS.length)] : params.getTrackId();
        BaseTrack base = TrackDatabase.get(id);
        Track track = Track.newInstance(base, this.user.getWorld().getCurrentDayState());
        track.setDistance(402.0f);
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
        return params.getUserTime() <= params.getEnemyTime() ? getWinAward(params) : getLostAward(params);
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public void update(FinishParams params, RaceAward award) throws GameException {
        this.enemy.addRaceResult(award.getResult());
        this.user.getEnemies().updateEnemy(this.enemy);
        this.user.getGarage().getCurrentCar().addDistance(params.getUserDistance());
        boolean isCanRepeat = this.enemy.isCanRace() && this.user.getFuel().isFuelEnought(5);
        award.apply(this.user);
        award.setCanRepeat(isCanRepeat);
        award.setEnemy(this.enemy);
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public Enemy getEnemy() {
        return this.enemy;
    }

    @Override // mobi.sr.logic.race.strategy.IRaceStrategy
    public void brakeRace() throws GameException {
        this.enemy.addRaceResult(RaceResult.LOST);
        this.user.getEnemies().updateEnemy(this.enemy);
        this.user.getFuel().withdrawFuel(5);
    }

    private RaceAward getWinAward(FinishParams params) {
        RaceAward award = new RaceAward(RaceType.RACE);
        Money.MoneyBuilder builder = Money.newBuilder();
        if (this.enemy != null) {
            int raceCount = this.enemy.getRaceCount();
            switch (raceCount) {
                case 1:
                    builder.setMoney(800);
                    break;
                case 2:
                    builder.setMoney(1000);
                    break;
                default:
                    builder.setMoney(600);
                    break;
            }
        } else {
            builder.setMoney(600);
        }
        award.setMoney(builder.build());
        award.setExp(3);
        award.setResult(RaceResult.WIN);
        award.getUpgrades().addAll(getLoot());
        award.setLootIds(LOOT_IDS);
        return award;
    }

    private RaceAward getLostAward(FinishParams params) {
        RaceAward award = new RaceAward(RaceType.RACE);
        Money.MoneyBuilder builder = Money.newBuilder();
        builder.setMoney(100);
        award.setMoney(builder.build());
        award.setExp(1);
        award.setResult(RaceResult.LOST);
        return award;
    }

    private List<CarUpgrade> getLoot() {
        return new LinkedList();
    }
}
