package mobi.sr.common.utils;

import java.util.Calendar;
import java.util.Random;

/* JADX INFO: loaded from: classes3.dex */
public class Utils {
    static final /* synthetic */ boolean $assertionsDisabled;
    public static Random random;

    static {
        $assertionsDisabled = !Utils.class.desiredAssertionStatus();
        random = new RandomXS128();
    }

    public static int colorToInt(String color) {
        return (int) Long.parseLong(color, 16);
    }

    public static long colorToLong(String color) {
        return Long.parseLong(color, 16);
    }

    public static long scheduleTask(Calendar currentCalendar, int monthNumber, int dayOfMonth, int dayOfWeek, int hour, int minutes) {
        Calendar taskCalendar = Calendar.getInstance();
        if (monthNumber != -1) {
            if (monthNumber > 11) {
                throw new IllegalArgumentException("Месяц не должен быть больше 11");
            }
            taskCalendar.set(2, monthNumber);
        }
        if (dayOfMonth != -1) {
            taskCalendar.set(5, dayOfMonth);
        }
        if (dayOfWeek != -1 && dayOfMonth == -1) {
            dayOfWeek++;
            taskCalendar.set(7, dayOfWeek);
        }
        if (hour != -1) {
            taskCalendar.set(11, hour);
        }
        if (minutes != -1) {
            taskCalendar.set(12, minutes);
        }
        boolean past = taskCalendar.getTimeInMillis() <= currentCalendar.getTimeInMillis();
        if (past) {
            if (monthNumber != -1 && taskCalendar.get(2) <= currentCalendar.get(2)) {
                taskCalendar.add(2, 12);
            } else if (dayOfMonth != -1 && taskCalendar.get(5) <= currentCalendar.get(5)) {
                taskCalendar.add(2, 1);
            } else if (dayOfWeek != -1 && taskCalendar.get(7) <= currentCalendar.get(7)) {
                if (dayOfMonth == -1) {
                    taskCalendar.add(7, 7);
                }
            } else if (hour != -1 && taskCalendar.get(11) <= currentCalendar.get(11)) {
                taskCalendar.add(7, 1);
            } else if (minutes != -1 && taskCalendar.get(12) <= currentCalendar.get(12)) {
                taskCalendar.add(11, 1);
            }
        }
        if ($assertionsDisabled || taskCalendar.getTimeInMillis() >= currentCalendar.getTimeInMillis()) {
            return taskCalendar.getTimeInMillis();
        }
        throw new AssertionError();
    }

    public static boolean inRange(int value, int min, int max) {
        return value >= min && value <= max;
    }

    public static int getCyclingIndex(int index, int size) {
        int newIndex = index % size;
        if (newIndex < 0) {
            return newIndex + size;
        }
        return newIndex;
    }

    public static int getRandomArrayValue(int arrayLenght) {
        double limit = arrayLenght - 1;
        double index = Math.random() * limit;
        return (int) Math.round(index);
    }

    public static float max(Float... values) {
        float result = 0.0f;
        try {
            result = values[0].floatValue();
            for (int i = 0; i < values.length; i++) {
                if (values[i].floatValue() > result) {
                    result = values[i].floatValue();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    public static float lerp(float a, float b, float f) {
        return ((1.0f - f) * a) + (b * f);
    }

    public static int random(int start, int end) {
        return random.nextInt((end - start) + 1) + start;
    }
}
