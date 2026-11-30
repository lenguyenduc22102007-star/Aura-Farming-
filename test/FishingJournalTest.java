package test;

import model.FishingJournal;

import java.util.Objects;
import java.util.Properties;

/**
 * Test đơn vị cho {@link FishingJournal} (thuần Java, không cần JavaFX).
 * <p>
 * Tái hiện kịch bản lỗi "Sổ Cá mất thành tích sau khi tải lại" ở cấp model:
 * bắt cùng loài hai lần (32,5 cm rồi 20 cm) + một con loài khác (25 cm);
 * serialize ra Properties (giống snapshot lưu), deserialize vào sổ mới;
 * bản lưu cũ không có dữ liệu Sổ Cá vẫn mở được với sổ trống.
 */
public class FishingJournalTest {
    public static void main(String[] args) {
        FishingJournal journal = new FishingJournal();

        // Cùng loài hai lần: 32,5 cm rồi 20 cm -> số lần = 2, kỷ lục giữ 32,5 cm (không giảm).
        journal.recordCatch("CA_RO", 32.5);
        journal.recordCatch("CA_RO", 20.0);
        check(2, journal.getCount("CA_RO"), "CA_RO: số lần bắt phải là 2");
        check(32.5, journal.getMaxCm("CA_RO"), "CA_RO: kỷ lục phải giữ 32,5 cm");

        // Một loài khác phải có thống kê độc lập, không ảnh hưởng CA_RO.
        journal.recordCatch("CA_CHEP", 25.0);
        check(1, journal.getCount("CA_CHEP"), "CA_CHEP: số lần bắt phải là 1");
        check(25.0, journal.getMaxCm("CA_CHEP"), "CA_CHEP: kỷ lục phải là 25 cm");
        check(2, journal.getCount("CA_RO"), "CA_RO: không bị ảnh hưởng bởi loài khác");
        check(32.5, journal.getMaxCm("CA_RO"), "CA_RO: kỷ lục vẫn là 32,5 cm");

        // Chuẩn bị bản lưu (snapshot) và tải lại vào sổ mới.
        Properties save = new Properties();
        journal.writeTo(save);
        check(Objects.equals("2", save.getProperty("journal.count")), "journal.count phải là 2");
        check(Objects.equals("CA_RO", save.getProperty("journal.0.species")), "journal.0.species");
        check(Objects.equals("2", save.getProperty("journal.0.count")), "journal.0.count");
        check(Objects.equals("32.5", save.getProperty("journal.0.maxCm")), "journal.0.maxCm phải là 32,5");
        check(Objects.equals("CA_CHEP", save.getProperty("journal.1.species")), "journal.1.species");
        check(Objects.equals("1", save.getProperty("journal.1.count")), "journal.1.count");
        check(Objects.equals("25.0", save.getProperty("journal.1.maxCm")), "journal.1.maxCm");

        FishingJournal restored = new FishingJournal();
        restored.readFrom(save);
        check(2, restored.getCount("CA_RO"), "khôi phục: CA_RO số lần");
        check(32.5, restored.getMaxCm("CA_RO"), "khôi phục: CA_RO kỷ lục 32,5 cm");
        check(1, restored.getCount("CA_CHEP"), "khôi phục: CA_CHEP số lần (độc lập)");
        check(25.0, restored.getMaxCm("CA_CHEP"), "khôi phục: CA_CHEP kỷ lục 25 cm");

        // Bản lưu cũ chưa có dữ liệu Sổ Cá vẫn mở được, sổ trống, không ném ngoại lệ.
        FishingJournal legacy = new FishingJournal();
        legacy.recordCatch("CA_RO", 10.0);
        legacy.readFrom(new Properties());
        check(0, legacy.getCount("CA_RO"), "bản lưu cũ phải reset sổ về trống");
        check(0.0, legacy.getMaxCm("CA_RO"), "bản lưu cũ phải xóa kỷ lục");

        System.out.println("PASSED: FishingJournalTest");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void check(int expected, int actual, String message) {
        if (expected != actual) {
            throw new AssertionError(message + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    private static void check(double expected, double actual, String message) {
        if (Double.compare(expected, actual) != 0) {
            throw new AssertionError(message + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    private static void check(String expected, String actual, String message) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(message + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }
}
