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
        if (!journal.recordCatch("CA_RO", 32.5)) throw new AssertionError("Lần bắt đầu tiên phải lập kỷ lục");
        if (journal.recordCatch("CA_RO", 20.0)) throw new AssertionError("Cá nhỏ hơn kỷ lục");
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
        check("2", save.getProperty("journal.count"), "journal.count");
        checkSavedSpecies(save, "CA_RO", "2", "32.5");
        checkSavedSpecies(save, "CA_CHEP", "1", "25.0");

        FishingJournal restored = new FishingJournal();
        restored.readFrom(save);
        check(2, restored.getCount("CA_RO"), "khôi phục: CA_RO số lần");
        check(32.5, restored.getMaxCm("CA_RO"), "khôi phục: CA_RO kỷ lục 32,5 cm");
        check(1, restored.getCount("CA_CHEP"), "khôi phục: CA_CHEP số lần (độc lập)");
        check(25.0, restored.getMaxCm("CA_CHEP"), "khôi phục: CA_CHEP kỷ lục 25 cm");

        if (restored.recordCatch("CA_RO", 32.5)) throw new AssertionError("Bằng kỷ lục cũ");
        if (!restored.recordCatch("CA_RO", 36.0)) throw new AssertionError("Phải vượt kỷ lục cũ");
        check(4, restored.getCount("CA_RO"), "số lần bắt sau khi tải lại");
        check(36.0, restored.getMaxCm("CA_RO"), "kỷ lục mới sau khi tải lại");
        check(5, restored.totalCaught(), "tổng số cá của cả hai loài");

        // Bản lưu cũ chưa có dữ liệu Sổ Cá vẫn mở được, sổ trống, không ném ngoại lệ.
        FishingJournal legacy = new FishingJournal();
        legacy.recordCatch("CA_RO", 10.0);
        legacy.readFrom(new Properties());
        check(0, legacy.getCount("CA_RO"), "bản lưu cũ phải reset sổ về trống");
        check(0.0, legacy.getMaxCm("CA_RO"), "bản lưu cũ phải xóa kỷ lục");

        System.out.println("PASSED: FishingJournalTest");
    }

    private static void checkSavedSpecies(Properties save, String species, String count, String maxCm) {
        int entries = Integer.parseInt(save.getProperty("journal.count"));
        for (int i = 0; i < entries; i++) {
            String prefix = "journal." + i + ".";
            if (species.equals(save.getProperty(prefix + "species"))) {
                check(count, save.getProperty(prefix + "count"), species + " count");
                check(maxCm, save.getProperty(prefix + "maxCm"), species + " maxCm");
                return;
            }
        }
        throw new AssertionError("Missing species: " + species);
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
