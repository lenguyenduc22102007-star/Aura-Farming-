/**
 * Entry point wrapper (không kế thừa javafx.application.Application)
 * để tránh lỗi "JavaFX runtime components are missing" khi chạy từ .jar / .exe đóng gói bằng jpackage.
 */
public final class Launcher {
    private Launcher() {}

    public static void main(String[] args) {
        Main.main(args);
    }
}
