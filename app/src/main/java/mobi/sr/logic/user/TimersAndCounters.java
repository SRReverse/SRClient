package mobi.sr.logic.user;

import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.logic.config.Config;
import mobi.sr.logic.money.Money;
import org.joda.time.DateTimeUtils;

/* JADX INFO: loaded from: classes3.dex */
public class TimersAndCounters implements ProtoConvertor<mobi.sr.common.proto.compiled.TimersAndCounters.TimersAndCountersProto> {
    private long resetTime = 0;
    private int timeCount = 0;
    private long timeTimer = 0;
    private int ratingCount = 0;
    private long ratingTimer = 0;
    private int challengeCount = 0;
    private long challengeTimer = 0;
    private int refuelCount = 0;
    private int exchangeCount = 0;
    private long exchangeTimer = 0;

    public enum TimerType {
        TIME_RACE,
        RATING_RACE,
        CHALLENGE_RACE,
        EXCHANGE
    }

    public void update(long nextResetTime) {
        long time = DateTimeUtils.currentTimeMillis();
        if (this.resetTime < time) {
            reset(TimerType.TIME_RACE);
            reset(TimerType.RATING_RACE);
            reset(TimerType.CHALLENGE_RACE);
            reset(TimerType.EXCHANGE);
            this.refuelCount = 0;
            this.resetTime = nextResetTime;
        }
    }

    public boolean isCounterAvailable(TimerType type) {
        TimerData data = getData(type);
        long time = DateTimeUtils.currentTimeMillis();
        return data.counter < data.counterLimit && data.timer < time;
    }

    public void updateTimer(TimerType type) {
        TimerData data = getData(type);
        long time = DateTimeUtils.currentTimeMillis();
        long value = time + (((long) data.timerDelay) * 1000);
        updateDataTimer(value, type);
    }

    public void resetTimer(TimerType type) {
        resetDataTimer(type);
    }

    public void updateCounter(int value, TimerType type) {
        TimerData data = getData(type);
        int newValue = data.counter + value;
        updateDataCounter(newValue, type);
    }

    public void resetCounter(TimerType type) {
        resetDataCounter(type);
    }

    public long getNextTime(TimerType type) {
        TimerData data = getData(type);
        long time = data.timer - DateTimeUtils.currentTimeMillis();
        if (time > 0) {
            return time;
        }
        return 0L;
    }

    public int getCountRemain(TimerType type) {
        TimerData data = getData(type);
        int result = data.counterLimit - data.counter;
        if (result > 0) {
            return result;
        }
        return 0;
    }

    public int getRefuelCount() {
        return this.refuelCount;
    }

    public void updateRefuelCount(int value) {
        this.refuelCount += value;
    }

    public boolean isCanRefuel() {
        return this.refuelCount < Config.REFUEL_COST.length;
    }

    public Money getRefuelCost() {
        if (isCanRefuel()) {
            return Config.REFUEL_COST[getRefuelCount()];
        }
        return null;
    }

    private TimerData getData(TimerType type) {
        TimerData data = new TimerData();
        switch (type) {
            case RATING_RACE:
                data.counterLimit = 5;
                data.timerDelay = 300;
                data.counter = this.ratingCount;
                data.timer = this.ratingTimer;
                return data;
            case TIME_RACE:
                data.counterLimit = 5;
                data.timerDelay = 300;
                data.counter = this.timeCount;
                data.timer = this.timeTimer;
                return data;
            case CHALLENGE_RACE:
                data.counterLimit = 5;
                data.timerDelay = 300;
                data.counter = this.challengeCount;
                data.timer = this.challengeTimer;
                return data;
            case EXCHANGE:
                data.counterLimit = 3;
                data.timerDelay = 0;
                data.counter = this.exchangeCount;
                data.timer = this.exchangeTimer;
                return data;
            default:
                throw new IllegalArgumentException("Timer type not defined");
        }
    }

    private void updateDataCounter(int value, TimerType type) {
        switch (type) {
            case RATING_RACE:
                this.ratingCount = value;
                return;
            case TIME_RACE:
                this.timeCount = value;
                return;
            case CHALLENGE_RACE:
                this.challengeCount = value;
                return;
            case EXCHANGE:
                this.exchangeCount = value;
                return;
            default:
                throw new IllegalArgumentException("Timer type not defined");
        }
    }

    private void updateDataTimer(long value, TimerType type) {
        switch (type) {
            case RATING_RACE:
                this.ratingTimer = value;
                return;
            case TIME_RACE:
                this.timeTimer = value;
                return;
            case CHALLENGE_RACE:
                this.challengeTimer = value;
                return;
            case EXCHANGE:
                this.exchangeTimer = value;
                return;
            default:
                throw new IllegalArgumentException("Timer type not defined");
        }
    }

    private void resetDataCounter(TimerType type) {
        updateDataCounter(0, type);
    }

    private void resetDataTimer(TimerType type) {
        updateDataTimer(0L, type);
    }

    private void reset(TimerType type) {
        resetCounter(type);
        resetTimer(type);
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.TimersAndCounters.TimersAndCountersProto proto) {
        this.resetTime = proto.getResetTime();
        this.timeCount = proto.getTimeCount();
        this.timeTimer = proto.getTimeTimer();
        this.ratingCount = proto.getRatingCount();
        this.ratingTimer = proto.getRatingTimer();
        this.challengeCount = proto.getChallengeCount();
        this.challengeTimer = proto.getChallengeTimer();
        this.refuelCount = proto.getRefuelCount();
        this.exchangeCount = proto.getExchangeCount();
        this.exchangeTimer = proto.getExchangeTimer();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.TimersAndCounters.TimersAndCountersProto toProto() {
        mobi.sr.common.proto.compiled.TimersAndCounters.TimersAndCountersProto.Builder builder = mobi.sr.common.proto.compiled.TimersAndCounters.TimersAndCountersProto.newBuilder();
        builder.setResetTime(this.resetTime);
        builder.setTimeCount(this.timeCount);
        builder.setTimeTimer(this.timeTimer);
        builder.setRatingCount(this.ratingCount);
        builder.setRatingTimer(this.ratingTimer);
        builder.setChallengeCount(this.challengeCount);
        builder.setChallengeTimer(this.challengeTimer);
        builder.setRefuelCount(this.refuelCount);
        builder.setExchangeCount(this.exchangeCount);
        builder.setExchangeTimer(this.exchangeTimer);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.resetTime = 0L;
        this.timeCount = 0;
        this.timeTimer = 0L;
        this.ratingCount = 0;
        this.ratingTimer = 0L;
        this.challengeCount = 0;
        this.challengeTimer = 0L;
        this.refuelCount = 0;
        this.exchangeCount = 0;
        this.exchangeTimer = 0L;
    }

    private class TimerData {
        public int counter;
        public int counterLimit;
        public long timer;
        public int timerDelay;

        private TimerData() {
            this.counter = 0;
            this.counterLimit = 0;
            this.timer = 0L;
            this.timerDelay = 0;
        }
    }
}
