package com.esoislamerpothe.app.core.backup;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

/** Versioned, bounded private-data backup. Integrity check detects damage; not encryption/authentication. */
public final class BackupCodec {
    private BackupCodec() {}
    public static final int MAX_BYTES = 4 * 1024 * 1024;
    private static final int MAGIC = 0x48445948; // HDYH
    private static final int VERSION = 1;
    private static final Map<String, Map<String, Class<?>>> SCHEMA = new LinkedHashMap<>();
    static {
        schema("amol_tracker", "gender:S start:L marks:S periods:S custom_items:S log:S nafl:S kaza_roza:S");
        schema("tasbih", "count:I target:I rounds:I selected:S customs:S log:S");
        schema("tasbih_feedback", "sound:B vibration:B");
        schema("quran_reader", "surah:I ayah:I glow:B glow_color:I glow_strength:I bookmarks:T arabic_size:I mushaf_mode:B mushaf_page:I show_translation:B");
        schema("ramadan_tracker", "");
        schema("hadith_favorites", "ids:T");
        schema("dua_favorites", "ids:T");
    }
    private static void schema(String name, String fields) {
        Map<String, Class<?>> map = new LinkedHashMap<>();
        if (!fields.isEmpty()) for (String f : fields.split(" ")) {
            String[] p = f.split(":");
            Class<?> type;
            switch (p[1]) {
                case "S": type = String.class; break;
                case "L": type = Long.class; break;
                case "I": type = Integer.class; break;
                case "B": type = Boolean.class; break;
                case "T": type = Set.class; break;
                default: throw new AssertionError();
            }
            map.put(p[0], type);
        }
        SCHEMA.put(name, map);
    }
    public static Set<String> groups() { return Collections.unmodifiableSet(SCHEMA.keySet()); }
    private static Class<?> type(String group, String key) throws IOException {
        Map<String, Class<?>> fields = SCHEMA.get(group);
        if (fields == null) throw new IOException("Unknown group");
        if (group.equals("ramadan_tracker") && key.matches("y[0-9]{1,4}")) return String.class;
        Class<?> c = fields.get(key);
        if (c == null) throw new IOException("Unknown field");
        return c;
    }
    private static void require(boolean ok) throws IOException {
        if (!ok) throw new IOException("Invalid or incompatible Hidayah backup");
    }
    private static void validate(String group, String key, Object value) throws IOException {
        require(type(group, key).isInstance(value));
        if (group.equals("amol_tracker") && key.equals("gender")) require(value.equals("MALE") || value.equals("FEMALE"));
        if (group.equals("amol_tracker") && key.equals("start")) require((Long)value > 0L && (Long)value <= System.currentTimeMillis() + 86400000L);
        if (group.equals("ramadan_tracker")) require(((String)value).matches("[01]{0,120}"));
        if (group.equals("quran_reader") && key.equals("surah")) require((Integer)value >= 0 && (Integer)value <= 114);
        if (group.equals("quran_reader") && key.equals("ayah")) require((Integer)value >= 1 && (Integer)value <= 286);
    }
    private static void validateProfile(Map<String, ?> profile) throws IOException {
        require(profile != null && profile.containsKey("gender") && profile.containsKey("start"));
    }
    private static void string(DataOutputStream out, String s) throws IOException {
        byte[] b = s.getBytes(StandardCharsets.UTF_8);
        require(b.length <= MAX_BYTES);
        out.writeInt(b.length); out.write(b);
        require(out.size() <= MAX_BYTES - 32);
    }
    private static String string(DataInputStream in) throws IOException {
        int n = in.readInt();
        require(n >= 0 && n <= in.available());
        byte[] b = new byte[n]; in.readFully(b);
        return new String(b, StandardCharsets.UTF_8);
    }
    private static byte[] hash(byte[] bytes) {
        try { return MessageDigest.getInstance("SHA-256").digest(bytes); }
        catch (NoSuchAlgorithmException e) { throw new AssertionError(e); }
    }
    public static byte[] encode(Map<String, ? extends Map<String, ?>> data) throws IOException {
        require(data.keySet().equals(groups()));
        validateProfile(data.get("amol_tracker"));
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);
        out.writeInt(MAGIC); out.writeInt(VERSION); out.writeInt(data.size());
        for (String group : groups()) {
            string(out, group);
            Map<String, ?> fields = data.get(group);
            require(fields.size() <= 1000);
            out.writeInt(fields.size());
            for (Map.Entry<String, ?> e : fields.entrySet()) {
                String k = e.getKey(); Object v = e.getValue();
                validate(group, k, v); string(out, k);
                if (v instanceof String) string(out, (String)v);
                else if (v instanceof Integer) out.writeInt((Integer)v);
                else if (v instanceof Long) out.writeLong((Long)v);
                else if (v instanceof Boolean) out.writeBoolean((Boolean)v);
                else if (v instanceof Set) {
                    Set<?> set = (Set<?>)v;
                    require(set.size() <= 10000); out.writeInt(set.size());
                    for (Object item : set) { require(item instanceof String); string(out, (String)item); }
                }
                require(out.size() <= MAX_BYTES - 32);
            }
        }
        out.flush();
        byte[] payload = bytes.toByteArray();
        bytes.write(hash(payload));
        return bytes.toByteArray();
    }
    public static Map<String, Map<String, Object>> decode(byte[] bytes) throws IOException {
        require(bytes.length >= 44 && bytes.length <= MAX_BYTES);
        byte[] payload = Arrays.copyOf(bytes, bytes.length - 32);
        require(MessageDigest.isEqual(hash(payload), Arrays.copyOfRange(bytes, payload.length, bytes.length)));
        DataInputStream in = new DataInputStream(new ByteArrayInputStream(payload));
        require(in.readInt() == MAGIC && in.readInt() == VERSION && in.readInt() == groups().size());
        Map<String, Map<String, Object>> result = new LinkedHashMap<>();
        for (int g = 0; g < groups().size(); g++) {
            String group = string(in);
            require(groups().contains(group) && !result.containsKey(group));
            Map<String, Object> fields = new LinkedHashMap<>(); result.put(group, fields);
            int count = in.readInt(); require(count >= 0 && count <= 1000);
            for (int i = 0; i < count; i++) {
                String k = string(in); require(!fields.containsKey(k));
                Class<?> c = type(group, k);
                Object value;
                if (c == String.class) value = string(in);
                else if (c == Long.class) value = in.readLong();
                else if (c == Integer.class) value = in.readInt();
                else if (c == Boolean.class) { int b = in.readUnsignedByte(); require(b <= 1); value = b == 1; }
                else {
                    int n = in.readInt(); require(n >= 0 && n <= 10000);
                    Set<String> set = new LinkedHashSet<>();
                    for (int j = 0; j < n; j++) require(set.add(string(in)));
                    value = set;
                }
                validate(group, k, value); fields.put(k, value);
            }
        }
        require(in.available() == 0);
        validateProfile(result.get("amol_tracker"));
        return result;
    }
    public static byte[] readBounded(InputStream input) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192]; int n;
        while ((n = input.read(buffer)) != -1) { require(out.size() + n <= MAX_BYTES); out.write(buffer, 0, n); }
        return out.toByteArray();
    }
}
