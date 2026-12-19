import com.esoislamerpothe.app.core.backup.BackupCodec;
import com.esoislamerpothe.app.core.calendar.MonthGrid;
import java.util.*;
import java.io.*;

public class CoreSmoke {
    private static void check(boolean condition) {
        if (!condition) throw new AssertionError("Check failed");
    }
    interface Attempt { void run() throws Exception; }
    private static void rejects(Attempt attempt) throws Exception {
        try { attempt.run(); throw new AssertionError("Invalid input accepted"); }
        catch (IOException expected) {}
    }
    public static void main(String[] args) throws Exception {
        Map<String, Map<String, Object>> data = new LinkedHashMap<>();
        for (String group : BackupCodec.groups()) data.put(group, new LinkedHashMap<>());
        data.get("amol_tracker").put("gender", "FEMALE");
        data.get("amol_tracker").put("start", 1767225600000L);
        data.get("amol_tracker").put("custom_items", "পরীক্ষা");
        data.get("quran_reader").put("bookmarks", new LinkedHashSet<>(Arrays.asList("1:1", "2:255")));
        data.get("quran_reader").put("glow", true);
        data.get("quran_reader").put("surah", 2);
        data.get("ramadan_tracker").put("y1448", "1010");
        byte[] encoded = BackupCodec.encode(data);
        check(BackupCodec.decode(encoded).equals(data));
        byte[] bad = encoded.clone();
        bad[20] ^= 1;
        rejects(() -> BackupCodec.decode(bad));
        rejects(() -> BackupCodec.decode(Arrays.copyOf(encoded, encoded.length - 1)));
        rejects(() -> BackupCodec.readBounded(new ByteArrayInputStream(new byte[BackupCodec.MAX_BYTES + 1])));
        data.get("quran_reader").put("surah", "2");
        rejects(() -> BackupCodec.encode(data));
        data.get("quran_reader").put("surah", 115);
        rejects(() -> BackupCodec.encode(data));
        data.get("quran_reader").put("surah", 2);
        data.get("amol_tracker").put("unexpected", "bad");
        rejects(() -> BackupCodec.encode(data));
        data.get("amol_tracker").remove("unexpected");
        data.get("amol_tracker").remove("start");
        rejects(() -> BackupCodec.encode(data));
        TimeZone tz = TimeZone.getTimeZone("Asia/Dhaka");
        long[] feb = MonthGrid.cells(tz, 2024, Calendar.FEBRUARY);
        check(feb.length == 42);
        check(feb[5] == MonthGrid.day(tz, 2024, Calendar.FEBRUARY, 1).getTimeInMillis());
        check(Arrays.stream(feb).filter(v -> v != 0L).count() == 29);
        long[] feb2 = MonthGrid.cells(tz, 2025, Calendar.FEBRUARY);
        check(feb2[0] != 0L && Arrays.stream(feb2).filter(v -> v != 0L).count() == 28);
        for (String zone : Arrays.asList("Asia/Dhaka", "America/New_York", "Pacific/Auckland")) {
            tz = TimeZone.getTimeZone(zone);
            for (int month = 0; month < 12; month++) {
                long[] grid = MonthGrid.cells(tz, 2026, month);
                Calendar date = MonthGrid.day(tz, 2026, month, 1);
                int expected = date.getActualMaximum(Calendar.DAY_OF_MONTH);
                int day = 0;
                for (long v : grid) if (v != 0L) {
                    date.setTimeInMillis(v);
                    check(date.get(Calendar.MONTH) == month);
                    check(date.get(Calendar.DAY_OF_MONTH) == ++day);
                    check(date.get(Calendar.HOUR_OF_DAY) == 12);
                }
                check(day == expected);
            }
        }
        System.out.println("PASS: backup round-trip, invalid type/field/range/profile rejection, corruption and size limit; calendar leap years, alignment, 36 months across three time zones");
    }
}
