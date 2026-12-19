package mobi.sr.logic.world;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import mobi.square.common.proto.ProtoConvertor;
import org.joda.time.DateTimeUtils;

/* JADX INFO: loaded from: classes3.dex */
public class World implements ProtoConvertor<mobi.sr.common.proto.compiled.World.WorldProto> {
    private Calendar calendar;
    private String zoneId;

    public World() {
        this.zoneId = null;
        this.calendar = null;
        this.zoneId = TimeZone.getDefault().getID();
        this.calendar = Calendar.getInstance();
    }

    public void syncTime(String timeZoneId) {
        this.zoneId = timeZoneId;
        this.calendar = new GregorianCalendar(TimeZone.getTimeZone(timeZoneId));
        this.calendar.setTimeInMillis(getTime());
    }

    public TimesOfDay getCurrentDayState() {
        this.calendar.setTimeInMillis(getTime());
        int hour = this.calendar.get(11);
        if (hour >= 6 && hour < 12) {
            return TimesOfDay.MORNING;
        }
        if (hour < 12 || hour >= 18) {
            return (hour < 18 || hour >= 21) ? TimesOfDay.NIGHT : TimesOfDay.EVENING;
        }
        return TimesOfDay.DAY;
    }

    public String getZoneId() {
        return this.zoneId;
    }

    public long getTime() {
        return DateTimeUtils.currentTimeMillis();
    }

    public int getHour() {
        this.calendar.setTimeInMillis(getTime());
        int hour = this.calendar.get(11);
        return hour;
    }

    public int getCurrentDay() {
        this.calendar.setTimeInMillis(getTime());
        return this.calendar.get(7);
    }

    public int getTTLToNextDay() {
        long userTime = getTime();
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone(this.zoneId));
        cal.setTimeInMillis(userTime);
        cal.add(5, 1);
        cal.set(11, 5);
        cal.set(12, 0);
        cal.set(13, 0);
        cal.set(14, 0);
        long midnightTime = cal.getTimeInMillis();
        long remainTime = midnightTime - userTime;
        int ttl = (int) (remainTime / 1000);
        return ttl;
    }

    public long getNextDayTime() {
        long userTime = getTime();
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone(this.zoneId));
        cal.setTimeInMillis(userTime);
        cal.add(5, 1);
        cal.set(11, 5);
        cal.set(12, 0);
        cal.set(13, 0);
        cal.set(14, 0);
        long nextDayTime = cal.getTimeInMillis();
        return nextDayTime;
    }

    public long getNextWeekTime() {
        long userTime = getTime();
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone(this.zoneId));
        cal.setTimeInMillis(userTime);
        cal.add(5, 7);
        cal.set(11, 5);
        cal.set(12, 0);
        cal.set(13, 0);
        cal.set(14, 0);
        long nextDayTime = cal.getTimeInMillis();
        return nextDayTime;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.World.WorldProto proto) {
        reset();
        this.zoneId = proto.getZoneId();
        syncTime(this.zoneId);
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.World.WorldProto toProto() {
        mobi.sr.common.proto.compiled.World.WorldProto.Builder builder = mobi.sr.common.proto.compiled.World.WorldProto.newBuilder();
        builder.setZoneId(this.zoneId);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
    }
}
