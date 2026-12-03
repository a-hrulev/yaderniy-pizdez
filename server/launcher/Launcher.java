package yp;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Yaderniy Pizdez server launcher ("server.jar") for hosting panels (Pterodactyl and similar) where you can only
 * pick a jar file, not the start command. Started as `java -Xmx<plan memory> -jar server.jar`, it:
 *   1. first start only: downloads the server files (Forge 1.7.10 + lwjgl3ify bootstrap) from the GitHub release,
 *   2. every start: syncs mods/configs with the pack (packwiz, server side),
 *   3. new world only: the pack's server.properties settings (server-defaults.properties: RTG, difficulty, ...),
 *   4. pack whitelist (whitelist.txt) with offline-mode uuids, ArchaicFix view-distance cap raised,
 *   5. starts the real server: java @java9args.txt -jar lwjgl3ify-forgePatches.jar nogui (console is passed through).
 * Optional overrides in launcher.properties next to it:  packUrl=  memory=5G  jvmArgs=-Dfml.queryResult=confirm
 * Source of truth: server/launcher/Launcher.java (built by the release workflow, Java 8 bytecode).
 */
public final class Launcher {
    private static final String FORGE_PATCHES = "lwjgl3ify-forgePatches.jar";
    private static final String BOOTSTRAP = "packwiz-installer-bootstrap.jar";

    public static void main(String[] args) throws Exception {
        Properties p = new Properties(load(Launcher.class.getResourceAsStream("/launcher-defaults.properties")));
        File local = new File("launcher.properties");
        if (local.isFile()) p.putAll(load(new FileInputStream(local)));
        String java = System.getProperty("java.home") + File.separator + "bin" + File.separator + "java";

        int feature = javaFeature();
        if (feature < 17) {
            die("This pack needs Java 21 or 25, but the server runs Java " + System.getProperty("java.version")
                    + ". In the panel: Startup -> Docker image -> Java 25 (or 21), then start again.\n"
                    + "Сборке нужна Java 21 или 25, а сервер запущен на Java " + System.getProperty("java.version")
                    + ". В панели: Startup -> Docker image -> Java 25 (или 21), затем запустите снова.");
        }

        if (Arrays.asList(args).contains("--prepare")) {  // used by start.sh / start.bat after their own pack sync
            prepare();
            return;
        }
        if (!forgeInstalled()) {
            String zip = p.getProperty("serverZip");
            say("First start: downloading server files / Первый запуск: скачиваю файлы сервера\n  " + zip);
            extract(zip);
            if (!forgeInstalled()) die("Server files are incomplete / Файлы сервера неполные (forge-*-universal.jar missing)");
        }
        if (Arrays.asList(args).contains("--setup-only")) return;

        String packUrl = System.getenv("PACK_URL") != null ? System.getenv("PACK_URL") : p.getProperty("packUrl");
        say("Syncing the pack / Синхронизация сборки: " + packUrl);
        int rc = run(Arrays.asList(java, "-jar", BOOTSTRAP, "-g", "-s", "server", packUrl), false);
        if (rc != 0) say("WARNING: pack sync failed - starting with the files already present"
                + " / ВНИМАНИЕ: синхронизация не удалась - запуск с имеющимися файлами");
        if (!new File(FORGE_PATCHES).isFile() || !new File("java9args.txt").isFile())
            die(FORGE_PATCHES + " / java9args.txt missing - the first pack sync must succeed (check the internet / pack URL)."
                    + "\nНет " + FORGE_PATCHES + " / java9args.txt - первая синхронизация должна пройти (проверьте интернет / адрес сборки).");

        String mem = p.getProperty("memory", "").trim();
        if (mem.isEmpty()) {  // the panel gave THIS JVM the plan's memory; leave room for the server's non-heap memory
            long mb = Runtime.getRuntime().maxMemory() / (1024 * 1024);
            mem = Math.max(1024, mb * 85 / 100) + "M";
        }
        List<String> cmd = new ArrayList<String>(Arrays.asList(java, "-Xms" + mem, "-Xmx" + mem, "@java9args.txt"));
        for (String a : p.getProperty("jvmArgs", "").trim().split("\\s+")) if (!a.isEmpty()) cmd.add(a);
        cmd.addAll(Arrays.asList("-jar", FORGE_PATCHES, "nogui"));
        prepare();
        if (!new File("eula.txt").isFile())
            say("No eula.txt yet: accept the Minecraft EULA when the panel asks (or create eula.txt with eula=true).");
        say("Starting / Запуск: Java " + System.getProperty("java.version") + ", memory " + mem);
        System.exit(run(cmd, true));
    }

    /**
     * New world: the pack's settings from server-defaults.properties (RTG, difficulty, motd, ...) are written into
     * server.properties while the world folder has no level.dat yet. Existing worlds: server.properties is not touched.
     */
    private static void newWorldDefaults() throws IOException {
        File props = new File("server.properties");
        List<String> lines = readLines(props.isFile() ? new FileInputStream(props) : null);
        String level = "world";
        for (String l : lines) if (l.startsWith("level-name=") && l.trim().length() > 11) level = l.substring(11).trim();
        if (new File(level, "level.dat").isFile()) return;
        for (String d : readLines(Launcher.class.getResourceAsStream("/server-defaults.properties"))) {
            if (d.startsWith("#") || d.indexOf('=') < 1) continue;
            String key = d.substring(0, d.indexOf('=') + 1);
            int at = -1;
            for (int i = 0; i < lines.size(); i++) if (lines.get(i).startsWith(key)) at = i;
            if (at < 0) lines.add(d); else lines.set(at, d);
        }
        writeLines(props, lines);
        say("New world: pack server settings applied (RTG, server-defaults.properties)"
                + " / Новый мир: применены настройки сервера сборки");
    }

    private static void prepare() throws IOException {
        newWorldDefaults();
        raiseViewDistanceCap();
        whitelist();
    }

    /**
     * The pack's whitelist (server/whitelist.txt) goes into whitelist.json with OFFLINE uuids. In offline mode the
     * server identifies players by UUID.nameUUIDFromBytes("OfflinePlayer:" + name), but `whitelist add` looks names up
     * at Mojang and stores the online uuid - then that player is refused. Entries of other names are kept.
     */
    private static void whitelist() throws IOException {
        List<String> props = readLines(new File("server.properties").isFile() ? new FileInputStream("server.properties") : null);
        if (props.contains("online-mode=true")) return;  // online mode: Mojang uuids are right, use `whitelist add`
        List<String> names = new ArrayList<String>();
        for (String l : readLines(Launcher.class.getResourceAsStream("/whitelist.txt"))) {
            l = l.trim();
            if (!l.isEmpty() && !l.startsWith("#")) names.add(l);
        }
        if (names.isEmpty()) return;
        List<String> entries = new ArrayList<String>();
        File f = new File("whitelist.json");
        if (f.isFile()) {
            StringBuilder sb = new StringBuilder();
            for (String l : readLines(new FileInputStream(f))) sb.append(l);
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\{[^{}]*\\}").matcher(sb);
            while (m.find()) {
                java.util.regex.Matcher n = java.util.regex.Pattern.compile("\"name\"\\s*:\\s*\"([^\"]*)\"").matcher(m.group());
                boolean ours = false;
                if (n.find()) for (String name : names) ours |= name.equalsIgnoreCase(n.group(1));
                if (!ours) entries.add(m.group());
            }
        }
        for (String name : names) {
            UUID id = UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8));
            entries.add("{\"uuid\": \"" + id + "\", \"name\": \"" + name + "\"}");
        }
        List<String> out = new ArrayList<String>();
        out.add("[");
        for (int i = 0; i < entries.size(); i++) out.add("  " + entries.get(i) + (i < entries.size() - 1 ? "," : ""));
        out.add("]");
        writeLines(f, out);
    }

    /** view-distance above 20 (vanilla 1.7.10 cap): ArchaicFix raiseMaxRenderDistance, server only (re-applied after each sync). */
    private static void raiseViewDistanceCap() throws IOException {
        File cfg = new File("config/archaicfix.cfg");
        if (!cfg.isFile()) return;
        List<String> out = new ArrayList<String>();
        for (String l : readLines(new FileInputStream(cfg))) {
            if (l.contains("raiseMaxRenderDistance=")) continue;
            out.add(l);
            if (l.trim().equals("general {")) out.add("    B:raiseMaxRenderDistance=true");
        }
        writeLines(cfg, out);
    }

    private static List<String> readLines(InputStream in) throws IOException {
        List<String> lines = new ArrayList<String>();
        if (in == null) return lines;
        BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.ISO_8859_1));
        try { for (String l; (l = r.readLine()) != null; ) lines.add(l); } finally { r.close(); }
        return lines;
    }

    private static void writeLines(File f, List<String> lines) throws IOException {
        Writer w = new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.ISO_8859_1);
        try { for (String l : lines) w.write(l + "\n"); } finally { w.close(); }
    }

    private static int run(List<String> cmd, boolean stopOnShutdown) throws Exception {
        final Process proc = new ProcessBuilder(cmd).inheritIO().start();
        Thread hook = null;
        if (stopOnShutdown) {  // panel "kill"/SIGTERM: stop the server cleanly so the world is saved
            hook = new Thread(new Runnable() {
                public void run() {
                    proc.destroy();
                    try { proc.waitFor(); } catch (InterruptedException ignored) { }
                }
            });
            Runtime.getRuntime().addShutdownHook(hook);
        }
        int rc = proc.waitFor();
        if (hook != null) try { Runtime.getRuntime().removeShutdownHook(hook); } catch (IllegalStateException ignored) { }
        return rc;
    }

    private static boolean forgeInstalled() {
        String[] names = new File(".").list();
        if (names == null || !new File("minecraft_server.1.7.10.jar").isFile() || !new File(BOOTSTRAP).isFile()) return false;
        for (String n : names) if (n.startsWith("forge-") && n.endsWith("-universal.jar")) return true;
        return false;
    }

    /** Extracts the release zip into the current folder, dropping its top folder ("server/"); never overwrites. */
    private static void extract(String url) throws IOException {
        File root = new File(".").getCanonicalFile();
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setRequestProperty("User-Agent", "yaderniy-pizdez-launcher");
        c.setInstanceFollowRedirects(true);
        if (c.getResponseCode() != 200) die("Download failed / Ошибка загрузки: HTTP " + c.getResponseCode() + " " + url);
        ZipInputStream zin = new ZipInputStream(new BufferedInputStream(c.getInputStream()));
        try {
            ZipEntry e;
            byte[] buf = new byte[65536];
            while ((e = zin.getNextEntry()) != null) {
                String name = e.getName();
                int slash = name.indexOf('/');
                if (slash < 0 || slash == name.length() - 1) continue;
                File out = new File(root, name.substring(slash + 1)).getCanonicalFile();
                if (!out.getPath().startsWith(root.getPath() + File.separator)) continue;
                if (e.isDirectory()) { out.mkdirs(); continue; }
                if (out.exists()) continue;
                out.getParentFile().mkdirs();
                OutputStream os = new FileOutputStream(out);
                try { int n; while ((n = zin.read(buf)) > 0) os.write(buf, 0, n); } finally { os.close(); }
                if (out.getName().endsWith(".sh")) out.setExecutable(true);
            }
        } finally {
            zin.close();
        }
    }

    private static int javaFeature() {
        String v = System.getProperty("java.specification.version", "0");
        if (v.startsWith("1.")) v = v.substring(2);
        try { return Integer.parseInt(v.split("\\.")[0]); } catch (NumberFormatException e) { return 0; }
    }

    private static Properties load(InputStream in) throws IOException {
        Properties p = new Properties();
        if (in == null) return p;
        try { p.load(new InputStreamReader(in, StandardCharsets.UTF_8)); } finally { in.close(); }
        return p;
    }

    private static void say(String s) { System.out.println("[launcher] " + s); System.out.flush(); }

    private static void die(String s) { System.err.println("[launcher] ERROR: " + s); System.exit(1); }
}
