package org.example;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class WiseSayingRepository {

    private final Path DB_DIR = Paths.get("db", "wiseSaying");
    private final Path LAST_ID_FILE = DB_DIR.resolve("lastId.txt");
    private final Pattern ID_P = Pattern.compile("\"id\"\\s*:\\s*(\\d+)");
    private final Pattern CONTENT_P = Pattern.compile("\"content\"\\s*:\\s*\"(.*?)\"", Pattern.DOTALL);
    private final Pattern AUTHOR_P = Pattern.compile("\"author\"\\s*:\\s*\"(.*?)\"", Pattern.DOTALL);

    public WiseSayingRepository() {
        ensureDir(DB_DIR);
        int last = readLastId();
        int maxId = last;
        for (WiseSaying ws : findAll()) {
            if (ws.getId() > maxId) maxId = ws.getId();
        }
        if (maxId != last) writeLastId(maxId);
    }

    /* ====== ID 관리 ====== */
    public int nextId() {
        int last = readLastId();
        int next = last + 1;
        writeLastId(next);
        return next;
    }

    private int readLastId() {
        if (!Files.exists(LAST_ID_FILE)) return 0;
        try {
            String s = Files.readString(LAST_ID_FILE, StandardCharsets.UTF_8).trim();
            if (s.isEmpty()) return 0;
            return Integer.parseInt(s);
        } catch (Exception e) {
            return 0;
        }
    }

    private void writeLastId(int last) {
        writeString(LAST_ID_FILE, String.valueOf(last));
    }

    /* ====== CRUD ====== */
    public void save(WiseSaying ws) {
        Path file = DB_DIR.resolve(ws.getId() + ".json");
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"id\": ").append(ws.getId()).append(",\n");
        sb.append("  \"content\": \"").append(escape(ws.getContent())).append("\",\n");
        sb.append("  \"author\": \"").append(escape(ws.getAuthor())).append("\"\n");
        sb.append("}\n");
        writeString(file, sb.toString());
    }

    public WiseSaying findById(int id) {
        Path file = DB_DIR.resolve(id + ".json");
        if (!Files.exists(file)) return null;
        try {
            String s = Files.readString(file, StandardCharsets.UTF_8);
            return parseJson(s);
        } catch (IOException e) {
            return null;
        }
    }

    public List<WiseSaying> findAll() {
        List<WiseSaying> list = new ArrayList<>();
        if (!Files.exists(DB_DIR)) return list;
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(DB_DIR, "*.json")) {
            for (Path p : ds) {
                try {
                    String s = Files.readString(p, StandardCharsets.UTF_8);
                    WiseSaying ws = parseJson(s);
                    if (ws != null) list.add(ws);
                } catch (IOException ignored) {}
            }
        } catch (IOException ignored) {}
        return list;
    }

    public boolean deleteById(int id) {
        Path file = DB_DIR.resolve(id + ".json");
        try {
            return Files.deleteIfExists(file);
        } catch (IOException e) {
            return false;
        }
    }

    /* ====== data.json 빌드 ====== */
    public void writeDataJson(List<WiseSaying> items) {
        Path out = Paths.get("data.json");
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        boolean first = true;
        for (WiseSaying ws : items) {
            if (!first) sb.append(",\n");
            first = false;
            sb.append("  {\n");
            sb.append("    \"id\": ").append(ws.getId()).append(",\n");
            sb.append("    \"content\": \"").append(escape(ws.getContent())).append("\",\n");
            sb.append("    \"author\": \"").append(escape(ws.getAuthor())).append("\"\n");
            sb.append("  }");
        }
        sb.append("\n]\n");
        writeString(out, sb.toString());
    }

    /* ====== helpers ====== */
    private static void ensureDir(Path dir) {
        try {
            if (!Files.exists(dir)) Files.createDirectories(dir);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static void writeString(Path file, String s) {
        try {
            if (file.getParent() != null) Files.createDirectories(file.getParent());
            Files.writeString(file, s, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private WiseSaying parseJson(String s) {
        int id = extractInt(ID_P, s, -1);
        String content = unescape(extractStr(CONTENT_P, s, ""));
        String author = unescape(extractStr(AUTHOR_P, s, ""));
        if (id < 0) return null;
        return new WiseSaying(id, content, author);
    }

    private static int extractInt(Pattern p, String s, int def) {
        Matcher m = p.matcher(s);
        return m.find() ? Integer.parseInt(m.group(1)) : def;
    }

    private static String extractStr(Pattern p, String s, String def) {
        Matcher m = p.matcher(s);
        return m.find() ? m.group(1) : def;
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n");
    }

    private static String unescape(String s) {
        if (s == null) return "";
        return s.replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\\"", "\"")
                .replace("\\\\", "\\");
    }
}