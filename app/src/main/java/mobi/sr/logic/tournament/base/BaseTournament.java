package mobi.sr.logic.tournament.base;

import com.google.protobuf.ProtocolStringList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.RaceEnums;
import mobi.sr.logic.database.LootDatabase;
import mobi.sr.logic.loot.LootList;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.race.RaceType;

/* JADX INFO: loaded from: classes3.dex */
public class BaseTournament implements ProtoConvertor<Base.BaseTournamentProto> {
    private List<String> carClasses;
    private int id;
    private RaceType type = RaceType.TOURNAMENT;
    private int monthNumber = -1;
    private int dayOfMonth = -1;
    private int dayOfWeek = -1;
    private int hourOfDay = -1;
    private int minutes = -1;
    private int trackSize = -1;
    private int duration = -1;
    private int tryesCount = -1;
    private Money tryeCost = Money.newInstance();
    private int hpt = 0;
    private Money firstPlaceAward = Money.newInstance();
    private Money secondPlaceAward = Money.newInstance();
    private Money thirdPlaceAward = Money.newInstance();
    private Money topPlaceAward = Money.newInstance();
    private int firstPlaceItems = -1;
    private int secondPlaceItems = -1;
    private int thirdPlaceItems = -1;
    private int fuelToRace = 3;

    public BaseTournament(int id) {
        this.id = -1;
        this.carClasses = null;
        this.id = id;
        this.carClasses = new LinkedList();
    }

    public boolean checkClasses(String carClass) {
        if (this.carClasses.isEmpty()) {
            return true;
        }
        for (String string : this.carClasses) {
            if (string.equals(carClass)) {
                return true;
            }
        }
        return false;
    }

    public boolean checkHpt(int hpt) {
        return this.hpt <= 0 || this.hpt >= hpt;
    }

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public RaceType getType() {
        return this.type;
    }

    public void setType(RaceType type) {
        this.type = type;
    }

    public int getMonthNumber() {
        return this.monthNumber;
    }

    public void setMonthNumber(int monthNumber) {
        this.monthNumber = monthNumber;
    }

    public int getDayOfMonth() {
        return this.dayOfMonth;
    }

    public void setDayOfMonth(int dayOfMonth) {
        this.dayOfMonth = dayOfMonth;
    }

    public int getDayOfWeek() {
        return this.dayOfWeek;
    }

    public void setDayOfWeek(int dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public int getHourOfDay() {
        return this.hourOfDay;
    }

    public void setHourOfDay(int hourOfDay) {
        this.hourOfDay = hourOfDay;
    }

    public int getMinutes() {
        return this.minutes;
    }

    public void setMinutes(int minutes) {
        this.minutes = minutes;
    }

    public int getTrackSize() {
        return this.trackSize;
    }

    public void setTrackSize(int trackSize) {
        this.trackSize = trackSize;
    }

    public int getDuration() {
        return this.duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public int getTryesCount() {
        return this.tryesCount;
    }

    public void setTryesCount(int tryesCount) {
        this.tryesCount = tryesCount;
    }

    public Money getTryCost() {
        return this.tryeCost;
    }

    public void setTryeCost(Money tryeCost) {
        this.tryeCost = tryeCost;
    }

    public List<String> getCarClass() {
        return this.carClasses;
    }

    public void setCarClasses(String... classes) {
        this.carClasses.addAll(Arrays.asList(classes));
    }

    public Money getFirstPlaceAward() {
        return this.firstPlaceAward;
    }

    public void setFirstPlaceAward(Money firstPlaceAward) {
        this.firstPlaceAward = firstPlaceAward;
    }

    public LootList getFirstPlaceItems() {
        return LootDatabase.get(this.firstPlaceItems);
    }

    public void setFirstPlaceItems(int firstPlaceItems) {
        this.firstPlaceItems = firstPlaceItems;
    }

    public Money getSecondPlaceAward() {
        return this.secondPlaceAward;
    }

    public void setSecondPlaceAward(Money secondPlaceAward) {
        this.secondPlaceAward = secondPlaceAward;
    }

    public LootList getSecondPlaceItems() {
        return LootDatabase.get(this.secondPlaceItems);
    }

    public void setSecondPlaceItems(int secondPlaceItems) {
        this.secondPlaceItems = secondPlaceItems;
    }

    public Money getThirdPlaceAward() {
        return this.thirdPlaceAward;
    }

    public void setThirdPlaceAward(Money thirdPlaceAward) {
        this.thirdPlaceAward = thirdPlaceAward;
    }

    public LootList getThirdPlaceItems() {
        return LootDatabase.get(this.thirdPlaceItems);
    }

    public void setThirdPlaceItems(int thirdPlaceItems) {
        this.thirdPlaceItems = thirdPlaceItems;
    }

    public Money getTopPlaceAward() {
        return this.topPlaceAward;
    }

    public void setTopPlaceAward(Money topPlaceAward) {
        this.topPlaceAward = topPlaceAward;
    }

    public int getFuelToRace() {
        return this.fuelToRace;
    }

    public void setFuelToRace(int fuelToRace) {
        this.fuelToRace = fuelToRace;
    }

    public void setHpt(int hpt) {
        this.hpt = hpt;
    }

    public int getHpt() {
        return this.hpt;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Base.BaseTournamentProto proto) {
        reset();
        this.id = proto.getId();
        this.type = RaceType.valueOf(proto.getType().toString());
        this.monthNumber = proto.getMonthNumber();
        this.dayOfMonth = proto.getDayOfMonth();
        this.dayOfWeek = proto.getDayOfWeek();
        this.hourOfDay = proto.getHourOfDay();
        this.minutes = proto.getMinutes();
        this.trackSize = proto.getTrackSize();
        this.duration = proto.getDuration();
        this.tryesCount = proto.getTryesCount();
        this.tryeCost = Money.newBuilder().setGold(proto.getTryeCost()).build();
        this.hpt = proto.getHpt();
        ProtocolStringList classesList = proto.getCarClassList();
        for (String carClass : classesList) {
            this.carClasses.add(carClass);
        }
        this.firstPlaceAward.fromProto(proto.getFirstPlaceAward());
        this.secondPlaceAward.fromProto(proto.getSecondPlaceAward());
        this.thirdPlaceAward.fromProto(proto.getThirdPlaceAward());
        this.topPlaceAward.fromProto(proto.getTopPlaceAward());
        this.firstPlaceItems = proto.getFirstPlaceItems();
        this.secondPlaceItems = proto.getSecondPlaceItems();
        this.thirdPlaceItems = proto.getThirdPlaceItems();
        this.fuelToRace = proto.getFuelToRace();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Base.BaseTournamentProto toProto() {
        Base.BaseTournamentProto.Builder builder = Base.BaseTournamentProto.newBuilder();
        builder.setId(this.id);
        builder.setType(RaceEnums.RaceType.valueOf(this.type.toString()));
        builder.setMonthNumber(this.monthNumber);
        builder.setDayOfMonth(this.dayOfMonth);
        builder.setDayOfWeek(this.dayOfWeek);
        builder.setHourOfDay(this.hourOfDay);
        builder.setMinutes(this.minutes);
        builder.setTrackSize(this.trackSize);
        builder.setDuration(this.duration);
        builder.setTryesCount(this.tryesCount);
        builder.setTryeCost(this.tryeCost.getGold());
        builder.setHpt(this.hpt);
        for (String carClass : this.carClasses) {
            builder.addCarClass(carClass);
        }
        builder.setFirstPlaceAward(this.firstPlaceAward.toProto());
        builder.setSecondPlaceAward(this.secondPlaceAward.toProto());
        builder.setThirdPlaceAward(this.thirdPlaceAward.toProto());
        builder.setTopPlaceAward(this.topPlaceAward.toProto());
        builder.setFirstPlaceItems(this.firstPlaceItems);
        builder.setSecondPlaceItems(this.secondPlaceItems);
        builder.setThirdPlaceItems(this.thirdPlaceItems);
        builder.setFuelToRace(this.fuelToRace);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.hpt = 0;
        this.carClasses.clear();
    }
}
