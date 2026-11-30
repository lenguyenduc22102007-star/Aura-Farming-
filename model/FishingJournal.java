package model;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/** Lưu số lần bắt và kỷ lục chiều dài theo mã loài cá. */
public class FishingJournal {
    private record CatchStats(int count, double maxCm) {}
    private static final CatchStats EMPTY = new CatchStats(0, 0.0);

    private final Map<String, CatchStats> statsBySpecies = new HashMap<>();

    /** Ghi nhận một lần bắt. Trả về true nếu chiều dài vượt kỷ lục của loài. */
    public boolean recordCatch(String speciesId, double sizeCm) {
        if (speciesId == null || speciesId.isEmpty()) {
            throw new IllegalArgumentException("speciesId must not be null or empty");
        }
        CatchStats previous = statsBySpecies.getOrDefault(speciesId, EMPTY);
        boolean isNewRecord = sizeCm > previous.maxCm();
        double maxCm = isNewRecord ? sizeCm : previous.maxCm();
        statsBySpecies.put(speciesId, new CatchStats(previous.count() + 1, maxCm));
        return isNewRecord;
    }

    public int getCount(String speciesId) {
        return statsBySpecies.getOrDefault(speciesId, EMPTY).count();
    }

    public double getMaxCm(String speciesId) {
        return statsBySpecies.getOrDefault(speciesId, EMPTY).maxCm();
    }

    public int totalCaught() {
        int total = 0;
        for (CatchStats stats : statsBySpecies.values()) {
            total += stats.count();
        }
        return total;
    }

    public void writeTo(Properties save) {
        if (save == null) return;

        save.setProperty("journal.count", Integer.toString(statsBySpecies.size()));
        int index = 0;
        for (var entry : statsBySpecies.entrySet()) {
            String prefix = "journal." + index++ + ".";
            CatchStats stats = entry.getValue();
            save.setProperty(prefix + "species", entry.getKey());
            save.setProperty(prefix + "count", Integer.toString(stats.count()));
            save.setProperty(prefix + "maxCm", Double.toString(stats.maxCm()));
        }
    }

    /** Bản lưu cũ thiếu dữ liệu Sổ Cá sẽ mở với sổ trống. */
    public void readFrom(Properties save) {
        statsBySpecies.clear();
        if (save == null) return;

        int entries;
        try {
            entries = Integer.parseInt(save.getProperty("journal.count", "0"));
        } catch (NumberFormatException invalidCount) {
            return;
        }
        for (int index = 0; index < entries; index++) {
            String prefix = "journal." + index + ".";
            String speciesId = save.getProperty(prefix + "species");
            if (speciesId == null || speciesId.isEmpty()) continue;

            try {
                int count = Integer.parseInt(save.getProperty(prefix + "count", "0"));
                double maxCm = Double.parseDouble(save.getProperty(prefix + "maxCm", "0.0"));
                statsBySpecies.put(speciesId, new CatchStats(count, maxCm));
            } catch (NumberFormatException invalidEntry) {
                // Bỏ qua loài có dữ liệu hỏng và tiếp tục đọc các loài còn lại.
            }
        }
    }
}
