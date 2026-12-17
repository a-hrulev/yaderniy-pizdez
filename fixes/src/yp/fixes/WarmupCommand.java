package yp.fixes;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;
import java.util.Properties;

/**
 * /warmup — dedicated server only. Shows the world's day and when the hardcore mob phase starts, and lets ops lengthen
 * or shorten this world's warm-up:  /warmup  |  /warmup add <days>  |  /warmup remove <days>  |  /warmup set <days>
 *
 * The mob phase itself is switched by the pack's server launcher (server/launcher/Launcher.java) on a server start:
 * hardcore once the world day counter (level.dat DayTime / 24000) >= hardcoreDay (launcher.properties, default 31)
 * + extraDays from <world>/yp-warmup.properties. This command only reads/writes that file, so changes apply on the
 * next start. ICommand is implemented with a java.lang.reflect.Proxy (the mod compiles against the Forge jar alone;
 * Minecraft members are called by their runtime SRG names).
 */
final class WarmupCommand implements InvocationHandler {
    static final String NAME = "warmup", FILE = "yp-warmup.properties";
    private final Class<?> iCommand;

    private WarmupCommand(Class<?> iCommand) { this.iCommand = iCommand; }

    /** Registers the command; event = FMLServerStartingEvent. */
    static void register(Object event) throws Exception {
        Class<?> ic = Class.forName("net.minecraft.command.ICommand");
        Object cmd = Proxy.newProxyInstance(WarmupCommand.class.getClassLoader(), new Class<?>[]{ic}, new WarmupCommand(ic));
        event.getClass().getMethod("registerServerCommand", ic).invoke(event, cmd);
    }

    @Override
    public Object invoke(Object self, Method m, Object[] a) throws Throwable {
        String n = m.getName();
        if (n.equals("func_71517_b")) return NAME;                                       // getCommandName
        if (n.equals("func_71518_a")) return "/warmup [add|remove|set <days>]";           // getCommandUsage
        if (n.equals("func_71514_a")) return null;                                        // getCommandAliases
        if (n.equals("func_71519_b")) return true;                                        // canCommandSenderUseCommand
        if (n.equals("func_71516_a")) return a[1] != null && ((String[]) a[1]).length == 1  // addTabCompletionOptions
                ? new ArrayList<String>(Arrays.asList("add", "remove", "set")) : null;
        if (n.equals("func_82358_a")) return false;                                       // isUsernameIndex
        if (n.equals("func_71515_b")) { run(a[0], (String[]) a[1]); return null; }       // processCommand
        if (n.equals("compareTo")) return NAME.compareTo((String) iCommand.getMethod("func_71517_b").invoke(a[0]));
        if (n.equals("equals")) return self == a[0];
        if (n.equals("hashCode")) return System.identityHashCode(self);
        if (n.equals("toString")) return "YP /warmup";
        // ServerUtilities' permission check (mixin default method on ICommand): anyone may run /warmup; changing it is
        // checked in run() (op level 2)
        if (n.equals("serverutilities$hasPermission")) return true;
        // other default methods other mods add to ICommand via mixins (ServerUtilities: permission node, mod name, ...):
        // run their real implementation (InvocationHandler.invokeDefault, Java 16+; this pack runs Java 21/25)
        if (m.isDefault()) {
            try {
                return InvocationHandler.class.getMethod("invokeDefault", Object.class, Method.class, Object[].class)
                        .invoke(null, self, m, a);
            } catch (java.lang.reflect.InvocationTargetException e) {
                Throwable c = e.getCause();
                if (!(c instanceof IllegalAccessException) && !(c instanceof IllegalArgumentException)) throw c;
            } catch (ReflectiveOperationException e) {
                // older Java (no invokeDefault): fall through to a neutral answer
            }
        }
        return neutral(m.getReturnType());
    }

    /** "Nothing" of the given return type (a Proxy method returning null for a primitive throws an NPE). */
    private static Object neutral(Class<?> t) {
        if (t == boolean.class) return false;
        if (t == int.class) return 0;
        if (t == long.class) return 0L;
        if (t == short.class) return (short) 0;
        if (t == byte.class) return (byte) 0;
        if (t == char.class) return (char) 0;
        if (t == float.class) return 0f;
        if (t == double.class) return 0d;
        return null;
    }

    private void run(Object sender, String[] args) throws Exception {
        File world = (File) Class.forName("net.minecraftforge.common.DimensionManager")
                .getMethod("getCurrentSaveRootDirectory").invoke(null);
        Properties launcher = load(new File("launcher.properties"));
        int base = parse(launcher.getProperty("hardcoreDay", "31"), 31);
        int extra = parse(load(new File(world, FILE)).getProperty("extraDays", "0"), 0);

        if (args.length > 0) {
            String op = args[0].toLowerCase(Locale.ROOT);
            if (args.length != 2 || !Arrays.asList("add", "remove", "set").contains(op)) {
                tell(sender, "Usage: /warmup  |  /warmup add <days>  |  /warmup remove <days>  |  /warmup set <days>");
                return;
            }
            if (!(Boolean) sender.getClass().getMethod("func_70003_b", int.class, String.class).invoke(sender, 2, NAME)) {
                tell(sender, "Only ops can change the warm-up.");
                return;
            }
            int v;
            try { v = Integer.parseInt(args[1]); } catch (NumberFormatException e) { tell(sender, "Not a number: " + args[1]); return; }
            int next = op.equals("add") ? extra + v : op.equals("remove") ? extra - v : v;
            next = Math.max(-base, next);  // the warm-up can't get shorter than 0 days
            save(new File(world, FILE), next);
            System.out.println("[ypfixes] warmup: extraDays " + extra + " -> " + next);
            extra = next;
        }

        System.out.println("[ypfixes] /warmup by " + sender.getClass().getMethod("func_70005_c_").invoke(sender));
        long day = dayIndex();
        int hardDay = Math.max(0, base + extra);  // hardcore once day index >= hardDay, i.e. from day hardDay + 1
        boolean hardNow = "hard".equals(firstLine(new File("yp-mobmode.txt")));
        boolean hardNext = day >= hardDay;
        String forced = launcher.getProperty("mobMode", "auto").trim().toLowerCase(Locale.ROOT);
        String extraTxt = extra == 0 ? "" : " (" + base + (extra > 0 ? " + " : " - ") + Math.abs(extra) + ")";

        tell(sender, "World day " + (day + 1) + ". Warm-up: " + hardDay + " days" + extraTxt + ", hardcore mobs from day "
                + (hardDay + 1) + (hardNext ? "" : " (in " + (hardDay - day) + " days)") + ". Mobs now: "
                + (hardNow ? "HARDCORE" : "warm-up") + ".");
        if (!forced.equals("auto") && !forced.isEmpty()) {
            tell(sender, "launcher.properties has mobMode=" + forced + " - that wins over the day count.");
        } else if (hardNow != hardNext) {
            tell(sender, "Switches to " + (hardNext ? "HARDCORE" : "warm-up") + " on the next server restart.");
        }
    }

    /** Overworld day counter, same as the launcher: DayTime / 24000 (0 = first day). */
    private static long dayIndex() throws Exception {
        Object overworld = Class.forName("net.minecraftforge.common.DimensionManager").getMethod("getWorld", int.class).invoke(null, 0);
        Object info = overworld.getClass().getMethod("func_72912_H").invoke(overworld);   // World.getWorldInfo
        long time = (Long) info.getClass().getMethod("func_76073_f").invoke(info);        // WorldInfo.getWorldTime (DayTime)
        return Math.max(0, time / 24000L);
    }

    private static void tell(Object sender, String text) throws Exception {
        Class<?> chat = Class.forName("net.minecraft.util.IChatComponent");
        Object msg = Class.forName("net.minecraft.util.ChatComponentText").getConstructor(String.class).newInstance(text);
        Method add = null;
        for (Class<?> c = sender.getClass(); c != null && add == null; c = c.getSuperclass())
            try { add = c.getMethod("func_145747_a", chat); } catch (NoSuchMethodException ignored) { }
        add.invoke(sender, msg);                                                          // addChatMessage
    }

    private static void save(File f, int extraDays) throws Exception {
        Writer w = new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8);
        try {
            w.write("# Yaderniy Pizdez: extra warm-up days for THIS world (negative = shorter). Hardcore mobs start once the\n"
                    + "# world day passes hardcoreDay (launcher.properties, default 31) + extraDays. Applied on a server start.\n"
                    + "# Change in game with /warmup add|remove|set <days>, or edit this line while the server is stopped.\n"
                    + "extraDays=" + extraDays + "\n");
        } finally { w.close(); }
    }

    private static Properties load(File f) {
        Properties p = new Properties();
        if (!f.isFile()) return p;
        try {
            InputStream in = new FileInputStream(f);
            try { p.load(in); } finally { in.close(); }
        } catch (Exception e) {
            System.out.println("[ypfixes] warmup: can't read " + f + ": " + e);
        }
        return p;
    }

    private static String firstLine(File f) {
        if (!f.isFile()) return "";
        try {
            InputStream in = new FileInputStream(f);
            try {
                byte[] b = new byte[64];
                int n = in.read(b);
                return n <= 0 ? "" : new String(b, 0, n, StandardCharsets.UTF_8).trim().split("\\s+")[0];
            } finally { in.close(); }
        } catch (Exception e) {
            return "";
        }
    }

    private static int parse(String s, int def) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return def; }
    }
}
