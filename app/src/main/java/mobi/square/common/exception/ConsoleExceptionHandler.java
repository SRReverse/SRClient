package mobi.square.common.exception;

/* JADX INFO: loaded from: classes2.dex */
public class ConsoleExceptionHandler {
    public static void handled(GameException exception) {
        System.out.println("---");
        System.out.println(exception.getErrorMessage());
        exception.printStackTrace();
        System.out.println("--- handled ---");
    }
}
