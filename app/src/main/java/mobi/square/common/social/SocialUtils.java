package mobi.square.common.social;

import mobi.square.common.util.SquareUtils;
import org.apache.commons.lang3.StringUtils;

/* JADX INFO: loaded from: classes2.dex */
public final class SocialUtils {
    private SocialUtils() {
    }

    public static String toFullName(String firstName, String lastName) {
        if (!SquareUtils.isEmptyOrNull(firstName) && !SquareUtils.isEmptyOrNull(lastName)) {
            return firstName + StringUtils.SPACE + lastName;
        }
        if (SquareUtils.isEmptyOrNull(firstName)) {
            return !SquareUtils.isEmptyOrNull(lastName) ? lastName : "";
        }
        return firstName;
    }
}
