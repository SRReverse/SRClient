package mobi.square.utils;

import io.netty.util.internal.StringUtil;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public final class Parser {
    private Parser() {
    }

    public static List<String> parse(String args, boolean strict) {
        List<String> out = new ArrayList<>();
        StringBuilder builder = new StringBuilder();
        int length = args.length();
        boolean inQuotes = false;
        int i = 0;
        while (i < length) {
            char ch = args.charAt(i);
            if (inQuotes) {
                if (ch == '\"') {
                    if (builder.length() > 0) {
                        out.add(builder.toString());
                        builder.setLength(0);
                    }
                    inQuotes = false;
                } else if (ch == '\\') {
                    if (i + 1 < length) {
                        i++;
                        switch (args.charAt(i)) {
                            case '\"':
                                builder.append(StringUtil.DOUBLE_QUOTE);
                                break;
                            case '\'':
                                builder.append('\'');
                                break;
                            case '\\':
                                builder.append('\\');
                                break;
                            case 'b':
                                builder.append('\b');
                                break;
                            case 'f':
                                builder.append('\f');
                                break;
                            case 'n':
                                builder.append('\n');
                                break;
                            case 'r':
                                builder.append('\r');
                                break;
                            case 't':
                                builder.append('\t');
                                break;
                            case 'u':
                                if (i + 4 < length) {
                                    String u = args.substring(i + 1, i + 5);
                                    System.out.println(u);
                                    try {
                                        int code = Integer.parseInt(u, 16);
                                        builder.append((char) code);
                                    } catch (Exception ex) {
                                        if (strict) {
                                            throw new IllegalArgumentException("Illegal char sequence!", ex);
                                        }
                                    }
                                    i += 4;
                                } else {
                                    if (strict) {
                                        int i2 = length - 1;
                                        throw new IllegalArgumentException("Illegal char sequence!");
                                    }
                                }
                                break;
                            default:
                                if (strict) {
                                    throw new IllegalArgumentException("Illegal char sequence!");
                                }
                                break;
                        }
                    } else if (strict) {
                        throw new IllegalArgumentException("Illegal char sequence!");
                    }
                } else {
                    builder.append(ch);
                }
            } else if (ch == '\"') {
                if (builder.length() > 0) {
                    out.add(builder.toString());
                    builder.setLength(0);
                }
                inQuotes = true;
            } else if (Character.isWhitespace(ch)) {
                if (builder.length() > 0) {
                    out.add(builder.toString());
                    builder.setLength(0);
                }
            } else {
                builder.append(ch);
            }
            i++;
        }
        if (inQuotes && strict) {
            throw new IllegalArgumentException("Illegal char sequence!");
        }
        if (builder.length() > 0) {
            out.add(builder.toString());
            builder.setLength(0);
        }
        return out;
    }
}
