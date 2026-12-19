package mobi.sr.logic.money;

import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.errors.Error;

/* JADX INFO: loaded from: classes3.dex */
public class Money implements ProtoConvertor<mobi.sr.common.proto.compiled.Money.MoneyProto> {
    protected int gold;
    private MoneyListener listener;
    protected int money;
    protected int topPoints;
    protected int tournamentPoints;
    protected int upgradePoints;
    public static final Money EMPTY = new Money();

    public interface MoneyListener {
        void onDeposit(Money money);

        void onWithdraw(Money money);
    }

    public static Money getCopy(Money money) {
        Money copy = new Money();
        copy.fromProto(money.toProto());
        return copy;
    }

    public static MoneyBuilder newBuilder() {
        return new MoneyBuilder();
    }

    public static Money newInstance() {
        return new Money();
    }

    public void setMoney(int money, int gold) {
        this.gold = gold;
        this.money = money;
    }

    private Money() {
        this.money = 0;
        this.gold = 0;
        this.tournamentPoints = 0;
        this.topPoints = 0;
        this.upgradePoints = 0;
        this.listener = null;
    }

    public Money(int money, int gold) {
        this.money = 0;
        this.gold = 0;
        this.tournamentPoints = 0;
        this.topPoints = 0;
        this.upgradePoints = 0;
        this.listener = null;
        if (money < 0 || gold < 0) {
            throw new IllegalArgumentException("Параметры должны быть положительные");
        }
        this.money = money;
        this.gold = gold;
    }

    public Money getCopy() {
        return getCopy(this);
    }

    public Money multiple(int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("Count <= 0");
        }
        MoneyBuilder builder = newBuilder();
        builder.setMoney(getMoney() * count);
        builder.setGold(getGold() * count);
        builder.setTopPoints(getTopPoints() * count);
        builder.setTournamentPoints(getTournamentPoints() * count);
        builder.setUpgradePoints(getUpgradePoints() * count);
        return builder.build();
    }

    public Money multiple(float count) {
        if (count <= 0.0f) {
            throw new IllegalArgumentException("Count <= 0");
        }
        MoneyBuilder builder = newBuilder();
        builder.setMoney((int) (getMoney() * count));
        builder.setGold((int) (getGold() * count));
        builder.setTopPoints((int) (getTopPoints() * count));
        builder.setTournamentPoints((int) (getTournamentPoints() * count));
        builder.setUpgradePoints((int) (getUpgradePoints() * count));
        return builder.build();
    }

    public boolean checkMoney(Money price) {
        return price.getMoney() <= getMoney() && price.getGold() <= getGold() && price.getTournamentPoints() <= getTournamentPoints() && price.getTopPoints() <= getTopPoints() && price.getUpgradePoints() <= getUpgradePoints();
    }

    public void withdraw(Money money) throws GameException {
        if (!checkMoney(money)) {
            throw new GameException(Error.NOT_ENOUGHT_MONEY);
        }
        changeMoneyBy(-money.getMoney());
        changeGoldBy(-money.getGold());
        changeTournamentPointsBy(-money.getTournamentPoints());
        changeTopPointsBy(-money.getTopPoints());
        changeUpgradePointsBy(-money.getUpgradePoints());
        if (this.listener != null) {
            this.listener.onWithdraw(money);
        }
    }

    public void deposit(Money money) {
        changeMoneyBy(money.getMoney());
        changeGoldBy(money.getGold());
        changeTournamentPointsBy(money.getTournamentPoints());
        changeTopPointsBy(money.getTopPoints());
        changeUpgradePointsBy(money.getUpgradePoints());
        if (this.listener != null) {
            this.listener.onDeposit(money);
        }
    }

    private void changeMoneyBy(int value) {
        this.money += value;
        if (this.money < 0) {
            this.money = 0;
        }
    }

    private void changeGoldBy(int value) {
        this.gold += value;
        if (this.gold < 0) {
            this.gold = 0;
        }
    }

    private void changeTournamentPointsBy(int value) {
        this.tournamentPoints += value;
        if (this.tournamentPoints < 0) {
            this.tournamentPoints = 0;
        }
    }

    private void changeTopPointsBy(int value) {
        this.topPoints += value;
        if (this.topPoints < 0) {
            this.topPoints = 0;
        }
    }

    private void changeUpgradePointsBy(int value) {
        this.upgradePoints += value;
        if (this.upgradePoints < 0) {
            this.upgradePoints = 0;
        }
    }

    public int getMoney() {
        if (this.money >= 0) {
            return this.money;
        }
        return 0;
    }

    public int getGold() {
        if (this.gold >= 0) {
            return this.gold;
        }
        return 0;
    }

    public int getTournamentPoints() {
        if (this.tournamentPoints >= 0) {
            return this.tournamentPoints;
        }
        return 0;
    }

    public int getTopPoints() {
        if (this.topPoints >= 0) {
            return this.topPoints;
        }
        return 0;
    }

    public int getUpgradePoints() {
        return this.upgradePoints;
    }

    public boolean isFree() {
        return isZero();
    }

    public boolean isZero() {
        boolean result = this.money == 0;
        boolean result2 = result && this.gold == 0;
        boolean result3 = result2 && this.tournamentPoints == 0;
        boolean result4 = result3 && this.topPoints == 0;
        return result4 && this.upgradePoints == 0;
    }

    public void setListener(MoneyListener listener) {
        this.listener = listener;
    }

    public String toString() {
        return String.format("[money=%d, gold=%d, tournamentPoints=%d, topPoints=%d, upgradePoints=%d]", Integer.valueOf(this.money), Integer.valueOf(this.gold), Integer.valueOf(this.tournamentPoints), Integer.valueOf(this.topPoints), Integer.valueOf(this.upgradePoints));
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Money.MoneyProto proto) {
        reset();
        this.money = proto.getMoney();
        this.gold = proto.getGold();
        this.tournamentPoints = proto.getTournamentPoints();
        this.topPoints = proto.getTopPoints();
        this.upgradePoints = proto.getUpgradePoints();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Money.MoneyProto toProto() {
        mobi.sr.common.proto.compiled.Money.MoneyProto.Builder proto = mobi.sr.common.proto.compiled.Money.MoneyProto.newBuilder();
        proto.setMoney(this.money);
        proto.setGold(this.gold);
        proto.setTournamentPoints(this.tournamentPoints);
        proto.setTopPoints(this.topPoints);
        proto.setUpgradePoints(this.upgradePoints);
        return proto.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.money = 0;
        this.gold = 0;
        this.tournamentPoints = 0;
        this.topPoints = 0;
        this.upgradePoints = 0;
    }

    public static class MoneyBuilder {
        private Money instance;

        private MoneyBuilder() {
            this.instance = null;
            this.instance = new Money();
        }

        public MoneyBuilder setMoney(int value) {
            if (value < 0) {
                throw new IllegalArgumentException("Значение не может быть < 0");
            }
            this.instance.money = value;
            return this;
        }

        public MoneyBuilder setGold(int value) {
            if (value < 0) {
                throw new IllegalArgumentException("Значение не может быть < 0");
            }
            this.instance.gold = value;
            return this;
        }

        public MoneyBuilder setTournamentPoints(int value) {
            if (value < 0) {
                throw new IllegalArgumentException("Значение не может быть < 0");
            }
            this.instance.tournamentPoints = value;
            return this;
        }

        public MoneyBuilder setTopPoints(int value) {
            if (value < 0) {
                throw new IllegalArgumentException("Значение не может быть < 0");
            }
            this.instance.topPoints = value;
            return this;
        }

        public MoneyBuilder setUpgradePoints(int value) {
            if (value < 0) {
                throw new IllegalArgumentException("Значение не может быть < 0");
            }
            this.instance.upgradePoints = value;
            return this;
        }

        public MoneyBuilder setMoney(Money money) {
            if (money == null) {
                throw new IllegalArgumentException("money cannot be null");
            }
            this.instance.money = money.money;
            this.instance.gold = money.gold;
            this.instance.tournamentPoints = money.tournamentPoints;
            this.instance.topPoints = money.topPoints;
            this.instance.upgradePoints = money.upgradePoints;
            return this;
        }

        public Money build() {
            return this.instance;
        }
    }
}
