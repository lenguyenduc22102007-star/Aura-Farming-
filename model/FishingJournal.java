package model;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Sổ Cá: tổng hợp số lần bắt và kỷ lục kích thước lớn nhất của từng loài cá
 * trong phiên chơi.
 * <p>
 * Lớp thuần thuỷ thuộc {@code model}: không phụ thuộc JavaFX, dùng {@link String}
 * làm định danh especie (tên hằng số {@linkplain model.game_item.FishSpecies#name()
 * enum} → ổn định giữa các phiên, không bị ảnh hưởng nếu tên hiển thị của cá
 * sau này được thay đổi/localization). Nhiệm vụ ghi nhận thuộc
 * {@link #recordCatch(String, double)}; giao diện chỉ đọc và hiển thị kết quả
 * qua {@link #getCount}, {@link #getMaxCm}, {@link #totalCaught}.
 */
public class FishingJournal {

    private final Map<String, Integer> caughtCounts = new HashMap<>();
    private final Map<String, Double> maxCm = new HashMap<>();

    /** Ghi nhận vừa bắt một con cá của especie (sizeCm tính bằng cm). */
    public void recordCatch(String speciesId, double sizeCm) {
        if (speciesId == null || speciesId.isEmpty()) {
            throw new IllegalArgumentException("speciesId must not be null or empty");
        }
        caughtCounts.merge(speciesId, 1, Integer::sum);
        double previous = maxCm.getOrDefault(speciesId, 0.0);
        if (sizeCm > previous) {
            maxCm.put(speciesId, sizeCm);
        }
    }

    /** Số lần đã bắt của especie. */
    public int getCount(String speciesId) {
        return caughtCounts.getOrDefault(key(speciesId), 0);
    }

    /** Kỷ lục kích thước lớn nhất (cm) đã câu được của especie (0 nếu chưa câu). */
    public double getMaxCm(String speciesId) {
        return maxCm.getOrDefault(key(speciesId), 0.0);
    }

    /** Tổng số cá đã câu của mọi especie. */
    public int totalCaught() {
        int total = 0;
        for (int count : caughtCounts.values()) {
            total += count;
        }
        return total;
    }

    /** Bản sao không thể thay đổi của bảng số lần bắt theo especie. */
    public Map<String, Integer> getCaughtCounts() {
        return Collections.unmodifiableMap(new HashMap<>(caughtCounts));
    }

    /** Bản sao không thể thay đổi của bảng kỷ lục kích thước theo especie. */
    public Map<String, Double> getMaxCm() {
        return Collections.unmodifiableMap(new HashMap<>(maxCm));
    }

    /**
     * Ghi toàn bộ sổ cá vào {@code p} theo định dạng
     * {@code journal.count, journal.i.species/count/maxCm} — dùng chung cho
     * snapshot lưu/tải ({@link controller.lifecyclemanager.SaveManager}).
     */
    public void writeTo(Properties p) {
        if (p == null) {
            return;
        }
        p.setProperty("journal.count", Integer.toString(caughtCounts.size()));
        int i = 0;
        for (Map.Entry<String, Integer> e : caughtCounts.entrySet()) {
            String id = e.getKey();
            p.setProperty("journal." + i + ".species", id);
            p.setProperty("journal." + i + ".count", Integer.toString(e.getValue()));
            p.setProperty("journal." + i + ".maxCm", Double.toString(maxCm.getOrDefault(id, 0.0)));
            i++;
        }
    }

    /**
     * Đọc sổ cá từ {@code p}. Thiếu khóa {@code journal.count} (bản lưu cũ chưa
     * có dữ liệu Sổ Cá) → sổ trống, không ném ngoại lệ; bỏ qua mục especie bị hỏng.
     */
    public void readFrom(Properties p) {
        caughtCounts.clear();
        maxCm.clear();
        if (p == null) {
            return;
        }
        String raw = p.getProperty("journal.count");
        if (raw == null || raw.isEmpty()) {
            return;
        }
        int n;
        try {
            n = Integer.parseInt(raw);
        } catch (NumberFormatException ignored) {
            return;
        }
        for (int i = 0; i < n; i++) {
            String id = p.getProperty("journal." + i + ".species");
            if (id == null || id.isEmpty()) {
                continue;
            }
            int count = 0;
            double record = 0.0;
            try {
                count = Integer.parseInt(p.getProperty("journal." + i + ".count", "0"));
                record = Double.parseDouble(p.getProperty("journal." + i + ".maxCm", "0.0"));
            } catch (NumberFormatException ignored) {
                continue;
            }
            caughtCounts.put(id, count);
            maxCm.put(id, record);
        }
    }

    private static String key(String speciesId) {
        return speciesId == null ? "" : speciesId;
    }
}
