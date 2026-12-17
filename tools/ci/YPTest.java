package yptest;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLServerStartedEvent;

import java.io.*;
import java.lang.reflect.*;
import java.util.*;

@Mod(modid = "yptest", name = "yptest (CI only)", version = "1", acceptableRemoteVersions = "*")
/**
 * CI-only test mod (never shipped): built and dropped into the boot-test server by .github/workflows/modpack.yml.
 * Once the server has started it writes every crafting-table recipe (yp-recipes.tsv) and the ore dictionary
 * (yp-ores.tsv) for tools/recipe_conflicts.py, potion/enchantment/biome ids and smelting (yp-ids.tsv), and spawns skeletons the way natural spawning does (join the world,
 * then get the bow) to check that they end up with exactly one attack AI - the bow (fixes/ in this repo).
 * Reflection with Minecraft's runtime (SRG) names only, so it compiles against the Forge jar alone.
 */
public class YPTest {
    static IdentityHashMap<Object, String> ores = new IdentityHashMap<Object, String>();

    static Object call(Object o, String name) throws Exception {
        Class<?> c = o.getClass();
        while (c != null) {
            for (Method m : c.getDeclaredMethods()) if (m.getName().equals(name) && m.getParameterTypes().length == 0) {
                m.setAccessible(true);
                return m.invoke(o);
            }
            c = c.getSuperclass();
        }
        throw new NoSuchMethodException(name);
    }

    static Object field(Object o, String... names) throws Exception {
        Class<?> c = o.getClass();
        while (c != null) {
            for (String n : names) try {
                Field f = c.getDeclaredField(n);
                f.setAccessible(true);
                return f.get(o);
            } catch (NoSuchFieldException ignored) { }
            c = c.getSuperclass();
        }
        throw new NoSuchFieldException(Arrays.toString(names));
    }

    static boolean is(Object o, String cls) {
        for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) if (c.getName().equals(cls)) return true;
        return false;
    }

    static String stack(Object s) {
        if (s == null) return "";
        try {
            Object item = call(s, "func_77973_b");
            if (item == null) return "NULLITEM";
            Object id = null;
            for (Method m : Class.forName("cpw.mods.fml.common.registry.GameRegistry").getMethods())
                if (m.getName().equals("findUniqueIdentifierFor") && m.getParameterTypes()[0].getName().equals("net.minecraft.item.Item"))
                    id = m.invoke(null, item);
            int meta = (Integer) call(s, "func_77960_j");
            return id + ":" + meta;
        } catch (Throwable t) { return "ERR(" + t + ")"; }
    }

    static String ingredient(Object o) {
        if (o == null) return "";
        if (o instanceof List) {
            String ore = ores.get(o);
            if (ore != null) return "ore:" + ore;
            StringBuilder b = new StringBuilder("[");
            for (Object x : (List<?>) o) b.append(stack(x)).append(',');
            return b.append(']').toString();
        }
        if (o.getClass().getName().equals("net.minecraft.item.ItemStack")) return stack(o);
        return "?" + o.getClass().getName();
    }

    static Object callN(Object o, String name, Object... args) throws Exception {
        for (Class<?> c = o instanceof Class ? (Class<?>) o : o.getClass(); c != null; c = c.getSuperclass())
            for (Method m : c.getDeclaredMethods()) if (m.getName().equals(name) && m.getParameterTypes().length == args.length) {
                m.setAccessible(true);
                return m.invoke(o instanceof Class ? null : o, args);
            }
        throw new NoSuchMethodException(name);
    }

    static String tasks(Object sk) throws Exception {
        Object t = field(sk, "field_70714_bg");
        StringBuilder b = new StringBuilder();
        for (Object en : (List<?>) field(t, "field_75782_a")) {
            Object a = field(en, "field_75733_a");
            b.append(field(en, "field_75731_b")).append(':').append(a.getClass().getSimpleName()).append(' ');
        }
        Object held = call(sk, "func_70694_bm");
        return "held=" + stack(held) + " tasks=" + b;
    }

    static void skeletonTest() throws Exception {
        Object server = Class.forName("net.minecraft.server.MinecraftServer").getMethod("func_71276_C").invoke(null);
        Object world = ((Object[]) field(server, "field_71305_c"))[0];
        Object spawn = call(world, "func_72861_E");
        int x = (Integer) field(spawn, "field_71574_a"), z = (Integer) field(spawn, "field_71573_c");
        Class<?> wc = Class.forName("net.minecraft.world.World");
        Class<?> melee = Class.forName("net.minecraft.entity.ai.EntityAIAttackOnCollide");
        Class<?> bow = Class.forName("net.minecraft.entity.ai.EntityAIArrowAttack");
        for (int n = 0; n < 5; n++) {
            Object sk = Class.forName("net.minecraft.entity.monster.EntitySkeleton").getConstructor(wc).newInstance(world);
            callN(sk, "func_70012_b", x + 0.5 + n * 3, 200.0, z + 0.5, 0f, 0f);
            callN(world, "func_72838_d", sk);                      // natural spawn order: join the world first ...
            callN(sk, "func_110161_a", (Object) null);             // ... then onSpawnWithEgg (gets the bow)
            for (int t = 1; t <= 4; t++) callN(world, "func_72866_a", sk, true);  // 4 ticks (ESM redoes the AI on tick 1)
            int m = 0, r = 0;
            for (Object en : (List<?>) field(field(sk, "field_70714_bg"), "field_75782_a")) {
                Object a = field(en, "field_75733_a");
                if (melee.isInstance(a)) m++;
                if (bow.isInstance(a)) r++;
            }
            System.out.println("YPTEST skeleton " + n + ": melee=" + m + " bow=" + r + " " + tasks(sk));
            call(sk, "func_70106_y");
        }
    }

    /** yp-ids.tsv: potion, enchantment and biome ids (a silent id clash shows up as a missing mod entry) and every
     *  furnace recipe (which mod's ingot an ore smelts into). For the config review in docs/, not checked by CI. */
    static void dumpIds() throws Exception {
        PrintWriter w = new PrintWriter(new OutputStreamWriter(new FileOutputStream("yp-ids.tsv"), "UTF-8"));
        Object[][] tables = {
            {"potion", Class.forName("net.minecraft.potion.Potion"), new String[]{"field_76425_a"}, new String[]{"field_76416_I"}},
            {"enchantment", Class.forName("net.minecraft.enchantment.Enchantment"), new String[]{"field_77331_b"}, new String[]{"field_77350_z"}},
            {"biome", Class.forName("net.minecraft.world.biome.BiomeGenBase"), new String[]{"field_76773_a"}, new String[]{"field_76791_y"}},
        };
        for (Object[] t : tables) {
            Field f = null;
            for (String n : (String[]) t[2]) try { f = ((Class<?>) t[1]).getDeclaredField(n); } catch (NoSuchFieldException ignored) { }
            f.setAccessible(true);
            Object[] arr = (Object[]) f.get(null);
            for (int i = 0; i < arr.length; i++) if (arr[i] != null) {
                String name;
                try { name = String.valueOf(field(arr[i], (String[]) t[3])); } catch (Throwable x) { name = "?"; }
                w.println(t[0] + "\t" + i + "\t" + arr[i].getClass().getName() + "\t" + name);
            }
        }
        Class<?> fr = Class.forName("net.minecraft.item.crafting.FurnaceRecipes");
        Object inst = fr.getMethod("func_77602_a").invoke(null);
        for (Map.Entry<?, ?> en : ((Map<?, ?>) callN(inst, "func_77599_b")).entrySet())
            w.println("smelt\t" + stack(en.getKey()) + "\t" + stack(en.getValue()));
        Class<?> dm = Class.forName("net.minecraftforge.common.DimensionManager");
        for (Integer d : (Integer[]) dm.getMethod("getStaticDimensionIDs").invoke(null))
            w.println("dimension\t" + d + "\t" + dm.getMethod("getProviderType", int.class).invoke(null, d));
        w.close();
        System.out.println("YPTEST ids dumped");
    }

    /** /warmup (yp-fixes) run by a player: goes through ServerUtilities' permission mixin like a real player's command. */
    static void warmupAsPlayer() throws Exception {
        Object server = Class.forName("net.minecraft.server.MinecraftServer").getMethod("func_71276_C").invoke(null);
        Object world = ((Object[]) field(server, "field_71305_c"))[0];
        Object player = null;
        for (Method m : Class.forName("net.minecraftforge.common.util.FakePlayerFactory").getMethods())
            if (m.getName().equals("getMinecraft")) player = m.invoke(null, world);
        Object manager = call(server, "func_71187_D");
        Object cmd = ((Map<?, ?>) call(manager, "func_71555_a")).get("warmup");
        String node;
        try { node = String.valueOf(cmd.getClass().getMethod("serverutilities$getPermissionNode").invoke(cmd)); }
        catch (NoSuchMethodException ex) { node = "n/a"; }
        Object rc = callN(manager, "func_71556_a", player, "warmup");
        System.out.println("YPTEST warmup as player: rc=" + rc + " node=" + node);
    }

    @Mod.EventHandler
    public void started(FMLServerStartedEvent e) {
        try {
            PrintWriter ow = new PrintWriter(new OutputStreamWriter(new FileOutputStream("yp-ores.tsv"), "UTF-8"));
            Class<?> od = Class.forName("net.minecraftforge.oredict.OreDictionary");
            for (String n : (String[]) od.getMethod("getOreNames").invoke(null)) {
                List<?> l = (List<?>) od.getMethod("getOres", String.class).invoke(null, n);
                ores.put(l, n);
                StringBuilder b = new StringBuilder(n).append('\t');
                for (Object x : l) b.append(stack(x)).append(',');
                ow.println(b);
            }
            ow.close();
            Class<?> cm = Class.forName("net.minecraft.item.crafting.CraftingManager");
            Object inst = cm.getMethod("func_77594_a").invoke(null);
            List<?> recipes = (List<?>) cm.getMethod("func_77592_b").invoke(inst);
            PrintWriter w = new PrintWriter(new OutputStreamWriter(new FileOutputStream("yp-recipes.tsv"), "UTF-8"));
            int i = 0;
            for (Object r : recipes) {
                String cls = r.getClass().getName();
                String out;
                try { out = stack(call(r, "func_77571_b")); } catch (Throwable t) { out = "ERR"; }
                String type = "other", w0 = "", h0 = "", mir = "";
                List<String> ing = new ArrayList<String>();
                try {
                    if (is(r, "net.minecraft.item.crafting.ShapedRecipes")) {
                        type = "shaped"; w0 = "" + field(r, "field_77576_b"); h0 = "" + field(r, "field_77577_c"); mir = "1";
                        for (Object x : (Object[]) field(r, "field_77574_d")) ing.add(ingredient(x));
                    } else if (is(r, "net.minecraft.item.crafting.ShapelessRecipes")) {
                        type = "shapeless";
                        for (Object x : (List<?>) field(r, "field_77579_b")) ing.add(ingredient(x));
                    } else if (is(r, "net.minecraftforge.oredict.ShapedOreRecipe")) {
                        type = "shaped"; w0 = "" + field(r, "width"); h0 = "" + field(r, "height");
                        mir = ((Boolean) field(r, "mirrored")) ? "1" : "0";
                        for (Object x : (Object[]) field(r, "input")) ing.add(ingredient(x));
                    } else if (is(r, "net.minecraftforge.oredict.ShapelessOreRecipe")) {
                        type = "shapeless";
                        for (Object x : (List<?>) field(r, "input")) ing.add(ingredient(x));
                    }
                } catch (Throwable t) { type = "ERR " + t; }
                StringBuilder b = new StringBuilder();
                b.append(i++).append('\t').append(cls).append('\t').append(out).append('\t').append(type).append('\t')
                        .append(w0).append('\t').append(h0).append('\t').append(mir);
                for (String s : ing) b.append('\t').append(s);
                w.println(b);
            }
            w.close();
            System.out.println("YPTEST recipes dumped: " + recipes.size());
            try { dumpIds(); } catch (Throwable t) { System.out.println("YPTEST id dump failed: " + t); }
            skeletonTest();
            try { warmupAsPlayer(); } catch (Throwable t) { System.out.println("YPTEST warmup as player failed: " + t); t.printStackTrace(System.out); }
        } catch (Throwable t) {
            System.out.println("YPTEST failed: " + t);
            t.printStackTrace(System.out);
        }
    }
}
