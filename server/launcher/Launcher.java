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
 *   3. new world only: the pack's server.properties settings (server-defaults.properties: RTG, difficulty, seed...;
 *      a level-seed already set in server.properties is kept),
 *   4. pack whitelist (whitelist.txt) with offline-mode uuids, ArchaicFix view-distance cap raised,
 *   5. mobs: easy warm-up configs until the world is 31 in-game days old, then the pack's hardcore/ configs,
 *   6. starts the real server: java @java9args.txt -jar lwjgl3ify-forgePatches.jar nogui (console is passed through),
 *   7. new world only: once the server is up, types the pregen commands (autoPregen) into its console; until
 *      Chunk Pregenerator reports "All Tasks Completed", later starts type "pregen continue".
 * Optional overrides in launcher.properties next to it:  packUrl=  memory=5G  jvmArgs=-Dfml.queryResult=confirm
 *   mobMode=auto|easy|hard  hardcoreDay=31  autoPregen=<commands separated by ;>  (autoPregen= empty: off)
 *   (per world: <world>/yp-warmup.properties extraDays=N adds N warm-up days; in game: /warmup [add|remove|set N])
 *   hostAdFilter=<words separated by ,>  (chat commands from the panel console mentioning them are dropped; empty: off)
 * Source of truth: server/launcher/Launcher.java (built by the release workflow, Java 8 bytecode).
 */
public final class Launcher {
    private static final String FORGE_PATCHES = "lwjgl3ify-forgePatches.jar";
    private static final String BOOTSTRAP = "packwiz-installer-bootstrap.jar";
    /** Exists while the automatic pregeneration of a new world is unfinished (holds the commands for a fresh start). */
    private static final File PREGEN_TODO = new File("yp-pregen.todo");
    private static Properties props = new Properties();
    /** Free hosting plans (MineStrator MyBoxFree) type promo messages into the server console (tellraw @a ...). */
    private static final String HOST_AD_WORDS = "minestrator,mybox,flexcore,smartbackup";
    private static final List<String> adWords = new ArrayList<String>();
    private static final Set<String> CHAT_COMMANDS = new HashSet<String>(Arrays.asList(
            "tellraw", "say", "title", "tell", "msg", "w", "me", "broadcast", "bc"));
    /** New world: overworld 125 chunks (2000 blocks) around 0,0, then the nether 32 chunks (512 blocks). */
    private static final String AUTO_PREGEN =
            "pregen start gen radius world SQUARE 0 0 125; pregen start gen radius nether SQUARE 0 0 32 -1";

    public static void main(String[] args) throws Exception {
        Properties p = new Properties(load(Launcher.class.getResourceAsStream("/launcher-defaults.properties")));
        File local = new File("launcher.properties");
        if (local.isFile()) p.putAll(load(new FileInputStream(local)));
        props = p;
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
        List<String> extra = new ArrayList<String>();
        for (String a : p.getProperty("jvmArgs", "").trim().split("\\s+")) if (!a.isEmpty()) extra.add(a);
        // -Dfml.queryResult=... typed into the panel's own startup/JVM flags lands on THIS jvm: pass it on to Forge
        for (String a : args) if (a.startsWith("-D") && !extra.contains(a)) extra.add(a);  // panels that append flags after the jar
        String query = System.getProperty("fml.queryResult");
        if (query != null && !extra.toString().contains("-Dfml.queryResult=")) extra.add("-Dfml.queryResult=" + query);
        if (!extra.isEmpty()) say("Extra JVM arguments / Доп. аргументы JVM: " + extra);
        cmd.addAll(extra);
        cmd.addAll(Arrays.asList("-jar", FORGE_PATCHES, "nogui"));
        boolean newWorld = !new File(levelName(), "level.dat").isFile();
        prepare();
        List<String> console = new ArrayList<String>();
        String auto = p.getProperty("autoPregen", AUTO_PREGEN).trim();
        if (newWorld && !auto.isEmpty()) writeLines(PREGEN_TODO, Arrays.asList(auto.split("\\s*;\\s*")));
        if (PREGEN_TODO.isFile()) {
            if (newWorld) for (String c : readLines(new FileInputStream(PREGEN_TODO))) if (!c.trim().isEmpty()) console.add(c.trim());
            else console.add("pregen continue");
            say("Auto-pregen: once the server is up, sends / Автопредгенерация: после запуска отправлю: " + console
                    + "\n  It pauses while anyone is online. Stop for good: pregen clear (and delete " + PREGEN_TODO
                    + ") / Пауза, пока кто-то в игре. Отменить: pregen clear (и удалить " + PREGEN_TODO + ")");
        }
        if (!eulaAccepted())
            say("EULA not accepted yet: Minecraft will stop right after loading. Accept it in the panel if it asks; otherwise"
                    + " Files -> eula.txt -> eula=true (https://aka.ms/MinecraftEULA), save, start again."
                    + "\n  EULA не принята: Minecraft остановится сразу после загрузки. Примите её в панели, если она спросит;"
                    + " иначе Files -> eula.txt -> eula=true, сохраните и запустите снова.");
        say("Starting / Запуск: Java " + System.getProperty("java.version") + ", memory " + mem);
        String ads = p.getProperty("hostAdFilter", HOST_AD_WORDS).trim().toLowerCase(Locale.ROOT);
        for (String w : ads.split("\\s*,\\s*")) if (!w.isEmpty()) adWords.add(w);
        if (!adWords.isEmpty())
            say("Host ad filter: chat messages sent from the panel console that mention " + adWords + " are dropped"
                    + " (hostAdFilter= in launcher.properties: off) / Фильтр рекламы хостинга включён");
        System.exit(runWithConsole(cmd, console));
    }

    private static boolean eulaAccepted() throws IOException {
        File f = new File("eula.txt");
        if (f.isFile()) for (String l : readLines(new FileInputStream(f))) if (l.trim().equalsIgnoreCase("eula=true")) return true;
        return false;
    }

    private static String levelName() throws IOException {
        File props = new File("server.properties");
        String level = "world";
        for (String l : readLines(props.isFile() ? new FileInputStream(props) : null))
            if (l.startsWith("level-name=") && l.trim().length() > 11) level = l.substring(11).trim();
        return level;
    }

    /**
     * Mobs: in-game days 1-31 of a world use the easy warm-up configs the pack ships in config/ (also what singleplayer
     * uses); from day 32 (world day counter >= hardcoreDay) the pack's hardcore/config/ files are copied over them.
     * Runs after every pack sync (the sync puts the easy files back), so the mode follows the world's age; it only
     * changes on a server start. mobMode=easy|hard in launcher.properties forces one.
     */
    private static void mobMode() throws IOException {
        String mode = props.getProperty("mobMode", "auto").trim().toLowerCase(Locale.ROOT);
        int baseDay = Integer.parseInt(props.getProperty("hardcoreDay", "31").trim());
        int extra = warmupExtraDays(new File(levelName()));
        int hardDay = Math.max(0, baseDay + extra);
        String extraNote = extra == 0 ? "" : " (" + baseDay + (extra > 0 ? " + " : " - ") + Math.abs(extra) + " days, /warmup)";
        long day = worldDay(new File(levelName(), "level.dat"));
        boolean hard = mode.equals("hard") || (!mode.equals("easy") && day >= hardDay);
        File src = new File("hardcore");
        File marker = new File("yp-mobmode.txt");  // "hard" = config/ holds the hardcore copies
        if (hard && src.isDirectory()) {
            int n = copyTree(src, new File("."));
            writeLines(marker, Collections.singletonList("hard"));
            say("Mobs: HARDCORE (world day " + (day + 1) + ", " + n + " config files from hardcore/)"
                    + " / Мобы: ХАРДКОР (день мира " + (day + 1) + ")");
        } else if (hard) {
            say("WARNING: hardcore/ folder missing - mobs stay in warm-up mode / нет папки hardcore/");
        } else {
            if (marker.isFile() && src.isDirectory()) {
                // back to the warm-up (e.g. a new world after a hardcore one): the pack sync only replaces files whose
                // pack version changed, so fetch the warm-up versions of the swapped files from the pack itself
                String packUrl = System.getenv("PACK_URL") != null ? System.getenv("PACK_URL") : props.getProperty("packUrl", "");
                String base = packUrl.substring(0, packUrl.lastIndexOf('/') + 1);
                try {
                    List<String> rel = new ArrayList<String>();
                    listTree(src, "", rel);
                    for (String r : rel) download(base + r, new File(r));
                    marker.delete();
                    say("Mobs: warm-up configs restored from the pack (" + rel.size() + " files)");
                } catch (IOException e) {
                    say("WARNING: could not restore the warm-up mob configs (" + e + "), mobs stay hardcore this time"
                            + " / не удалось вернуть конфиги разминки, пока хардкор");
                }
            }
            say("Mobs: easy warm-up, world day " + (day < 0 ? 1 : day + 1) + " of " + hardDay + extraNote + "; hardcore from day "
                    + (hardDay + 1) + " (applied on a server start)"
                    + " / Мобы: лёгкая разминка, день " + (day < 0 ? 1 : day + 1) + " из " + hardDay
                    + "; хардкор с " + (hardDay + 1) + "-го дня (включается при запуске сервера)");
        }
    }

    /**
     * Extra warm-up days of one world: extraDays= in <world>/yp-warmup.properties (written by the pack's /warmup command,
     * can be edited by hand; negative = shorter). Lives in the world folder, so a new world starts at hardcoreDay again.
     */
    public static int warmupExtraDays(File worldDir) {
        File f = new File(worldDir, WARMUP_FILE);
        if (!f.isFile()) return 0;
        try {
            String v = load(new FileInputStream(f)).getProperty("extraDays", "0").trim();
            return v.isEmpty() ? 0 : Integer.parseInt(v);
        } catch (Exception e) {
            say("WARNING: " + f + " unreadable (" + e + "), no extra warm-up days / файл не читается");
            return 0;
        }
    }

    static final String WARMUP_FILE = "yp-warmup.properties";

    /** Day counter of a world (level.dat "DayTime" / 24000, sleeping included), -1 without a world. */
    static long worldDay(File levelDat) {
        if (!levelDat.isFile()) return -1;
        try {
            DataInputStream in = new DataInputStream(new BufferedInputStream(
                    new java.util.zip.GZIPInputStream(new FileInputStream(levelDat))));
            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            try { byte[] b = new byte[8192]; for (int n; (n = in.read(b)) > 0; ) buf.write(b, 0, n); } finally { in.close(); }
            byte[] d = buf.toByteArray();
            byte[] tag = {4, 0, 7, 'D', 'a', 'y', 'T', 'i', 'm', 'e'};  // TAG_Long named "DayTime"
            outer:
            for (int i = 0; i + tag.length + 8 <= d.length; i++) {
                for (int j = 0; j < tag.length; j++) if (d[i + j] != tag[j]) continue outer;
                long v = 0;
                for (int j = 0; j < 8; j++) v = (v << 8) | (d[i + tag.length + j] & 0xff);
                return Math.max(0, v / 24000L);
            }
        } catch (IOException e) {
            say("WARNING: could not read " + levelDat + ": " + e);
        }
        return 0;
    }

    private static void listTree(File dir, String prefix, List<String> out) {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.isDirectory()) listTree(f, prefix + f.getName() + "/", out);
            else out.add(prefix + f.getName());
        }
    }

    private static void download(String url, File to) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setRequestProperty("User-Agent", "yaderniy-pizdez-launcher");
        c.setConnectTimeout(15000);
        c.setReadTimeout(30000);
        if (c.getResponseCode() != 200) throw new IOException("HTTP " + c.getResponseCode() + " " + url);
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        InputStream in = c.getInputStream();
        try { byte[] b = new byte[8192]; for (int n; (n = in.read(b)) > 0; ) buf.write(b, 0, n); } finally { in.close(); }
        if (to.getParentFile() != null) to.getParentFile().mkdirs();
        OutputStream out = new FileOutputStream(to);
        try { buf.writeTo(out); } finally { out.close(); }
    }

    private static int copyTree(File from, File to) throws IOException {
        int n = 0;
        File[] files = from.listFiles();
        if (files == null) return 0;
        for (File f : files) {
            File t = new File(to, f.getName());
            if (f.isDirectory()) { t.mkdirs(); n += copyTree(f, t); continue; }
            InputStream in = new FileInputStream(f);
            OutputStream out = new FileOutputStream(t);
            try { byte[] b = new byte[8192]; for (int k; (k = in.read(b)) > 0; ) out.write(b, 0, k); } finally { in.close(); out.close(); }
            n++;
        }
        return n;
    }

    /**
     * New world: the pack's settings from server-defaults.properties (RTG, difficulty, motd, ...) are written into
     * server.properties while the world folder has no level.dat yet. Existing worlds: server.properties is not touched.
     */
    private static void newWorldDefaults() throws IOException {
        File props = new File("server.properties");
        List<String> lines = readLines(props.isFile() ? new FileInputStream(props) : null);
        if (new File(levelName(), "level.dat").isFile()) return;
        for (String d : readLines(Launcher.class.getResourceAsStream("/server-defaults.properties"))) {
            if (d.startsWith("#") || d.indexOf('=') < 1) continue;
            String key = d.substring(0, d.indexOf('=') + 1);
            int at = -1;
            for (int i = 0; i < lines.size(); i++) if (lines.get(i).startsWith(key)) at = i;
            // the seed is only a default: a level-seed you already put into server.properties wins
            if (key.equals("level-seed=") && at >= 0 && lines.get(at).trim().length() > key.length()) {
                say("New world: using your seed / Новый мир: ваш сид: " + lines.get(at).trim().substring(key.length()));
                continue;
            }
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
        mobMode();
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

    /**
     * Like run(), but the server's console is piped through this launcher: the panel's input is passed on, the output
     * is copied to ours and watched. After "Done (" the given commands are typed in; "All Tasks Completed" (Chunk
     * Pregenerator) removes yp-pregen.todo.
     */
    private static int runWithConsole(List<String> cmd, final List<String> commands) throws Exception {
        final Process proc = new ProcessBuilder(cmd).redirectError(ProcessBuilder.Redirect.INHERIT).start();
        final OutputStream toServer = proc.getOutputStream();
        Thread input = new Thread(new Runnable() {
            public void run() {
                try {  // line by line, so the host's promo messages can be dropped before they reach the server
                    ByteArrayOutputStream line = new ByteArrayOutputStream();
                    byte[] b = new byte[4096];
                    for (int n; (n = System.in.read(b)) > 0; ) {
                        for (int i = 0; i < n; i++) {
                            line.write(b[i]);
                            if (b[i] != '\n') continue;
                            String l = new String(line.toByteArray(), StandardCharsets.UTF_8);
                            String fml = fmlAnswer(l);
                            if (fml != null) {  // FML's missing-blocks prompt only accepts "/fml confirm", panels drop the "/"
                                line.reset();
                                line.write(fml.getBytes(StandardCharsets.UTF_8));
                            }
                            if (isHostAd(l)) {
                                say("Hidden host ad / Скрыта реклама хостинга: " + (l.trim().length() > 120 ? l.trim().substring(0, 120) + "..." : l.trim()));
                            } else synchronized (toServer) { line.writeTo(toServer); toServer.flush(); }
                            line.reset();
                        }
                    }
                    if (line.size() > 0 && !isHostAd(new String(line.toByteArray(), StandardCharsets.UTF_8)))
                        synchronized (toServer) { line.writeTo(toServer); toServer.flush(); }
                } catch (IOException ignored) { }
            }
        }, "launcher-console-in");
        input.setDaemon(true);
        input.start();
        Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
            public void run() {
                proc.destroy();
                try { proc.waitFor(); } catch (InterruptedException ignored) { }
            }
        }));
        InputStream fromServer = proc.getInputStream();
        StringBuilder line = new StringBuilder();
        boolean sent = false;
        byte[] b = new byte[8192];
        for (int n; (n = fromServer.read(b)) > 0; ) {
            System.out.write(b, 0, n);
            System.out.flush();
            for (int i = 0; i < n; i++) {
                if (b[i] != '\n') { if (line.length() < 4096) line.append((char) (b[i] & 0xff)); continue; }
                String l = line.toString();
                line.setLength(0);
                if (!sent && l.contains("Done (") && l.contains("For help")) {
                    sent = true;
                    for (String c : commands) {
                        say("> " + c);
                        synchronized (toServer) { toServer.write((c + "\n").getBytes(StandardCharsets.UTF_8)); toServer.flush(); }
                    }
                } else if (sent && l.contains("All Tasks Completed") && PREGEN_TODO.delete()) {
                    say("Auto-pregen finished / Автопредгенерация завершена");
                }
            }
        }
        return proc.waitFor();
    }

    /** "fml confirm" / "fml cancel" typed without the slash (or with extra slashes/spaces) -> "/fml confirm\n", else null. */
    public static String fmlAnswer(String line) {
        String l = line.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
        while (l.startsWith("/")) l = l.substring(1);
        return l.equals("fml confirm") || l.equals("fml cancel") ? "/" + l + "\n" : null;
    }

    /** A chat command (tellraw @a ..., say ...) that mentions the hosting company: the free plan's chat ads. */
    static boolean isHostAd(String line) {
        String l = line.trim().toLowerCase(Locale.ROOT);
        if (l.startsWith("/")) l = l.substring(1);
        int sp = l.indexOf(' ');
        if (sp < 0 || !CHAT_COMMANDS.contains(l.substring(0, sp))) return false;
        for (String w : adWords) if (l.contains(w)) return true;
        return false;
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
