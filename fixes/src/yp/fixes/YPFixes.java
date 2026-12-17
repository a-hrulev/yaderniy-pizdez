package yp.fixes;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Small fixes for the Yaderniy Pizdez pack (source: fixes/ in the pack repo, built by its CI). Reflection only, so it
 * compiles against the Forge jar alone; Minecraft members are looked up by their runtime (SRG) names.
 *
 * Skeletons that melee instead of shooting: Epic Siege Mod 10.0.148 swaps a new skeleton's melee AI for its own copy
 * when the skeleton joins the world, but leaves EntitySkeleton.aiAttackOnCollide pointing at the old one. Natural spawns
 * join the world BEFORE they get their bow (onSpawnWithEgg), so the bow's setCombatTask() can't remove the ESM melee
 * task: the skeleton ends up with melee AND bow AI at the same priority, and the melee task (earlier in the list)
 * wins most of the time. Two ticks after a skeleton appears (ESM redoes its AI on tick 1) every melee/bow attack task
 * is removed and setCombatTask() adds back the one that matches what it holds.
 *
 * Crafting recipes that collided with HBM (Minecraft uses the first matching recipe, so of two identical recipes only
 * one can ever be made; checked by CI with tools/recipe_conflicts.py). Railcraft's steel tools and armor, which hid
 * HBM's, are switched off in config/railcraft/items.cfg. Done here rather than in a CraftTweaker script: CraftTweaker
 * 3.5.0's <item>/<ore:> brackets don't resolve on this pack's server.
 *   - Railcraft turbine blade: 3 steel ingots in a column = HBM's steel beam (the beam won). Now 3 steel plates.
 *   - Railcraft golden ticket: paper + gold nugget = HBM's Tem flakes (the flakes won). Now paper + 2 gold nuggets.
 *   - Railcraft copper/lead/steel stairs and slabs needed Railcraft's own metal blocks, which can't be crafted (HBM's
 *     block of copper/lead/steel wins "9 ingots"). They now take any blockCopper/blockLead/blockSteel (HBM's too).
 *
 * /warmup (dedicated server): shows the world day and when hardcore mobs start; ops add/remove warm-up days.
 */
@Mod(modid = "ypfixes", name = "Yaderniy Pizdez fixes", version = "1.0", acceptableRemoteVersions = "*")
public class YPFixes {
    private Class<?> skeleton, aiMelee, aiBow;
    private Field ticksExisted, tasks, taskEntries, entryAction;
    private Method setCombatTask, removeTask;
    private boolean broken;

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        try {
            skeleton = Class.forName("net.minecraft.entity.monster.EntitySkeleton");
            aiMelee = Class.forName("net.minecraft.entity.ai.EntityAIAttackOnCollide");
            aiBow = Class.forName("net.minecraft.entity.ai.EntityAIArrowAttack");
            Class<?> entity = Class.forName("net.minecraft.entity.Entity");
            Class<?> living = Class.forName("net.minecraft.entity.EntityLiving");
            Class<?> taskList = Class.forName("net.minecraft.entity.ai.EntityAITasks");
            Class<?> entry = Class.forName("net.minecraft.entity.ai.EntityAITasks$EntityAITaskEntry");
            Class<?> aiBase = Class.forName("net.minecraft.entity.ai.EntityAIBase");
            ticksExisted = entity.getField("field_70173_aa");
            tasks = living.getField("field_70714_bg");
            taskEntries = taskList.getField("field_75782_a");
            entryAction = entry.getField("field_75733_a");
            removeTask = taskList.getMethod("func_85156_a", aiBase);
            setCombatTask = skeleton.getMethod("func_85036_m");
            MinecraftForge.EVENT_BUS.register(this);
        } catch (Exception ex) {
            System.out.println("[ypfixes] skeleton fix disabled: " + ex);
        }
    }

    /** /warmup (see WarmupCommand): dedicated server only, the warm-up/hardcore switch is the server launcher's. */
    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent e) {
        if (FMLCommonHandler.instance().getSide() != Side.SERVER) return;
        try {
            WarmupCommand.register(e);
        } catch (Exception ex) {
            System.out.println("[ypfixes] /warmup not registered: " + ex);
        }
    }

    @Mod.EventHandler
    public void loadComplete(FMLLoadCompleteEvent e) {
        try {
            metalStairsAndSlabs();
        } catch (Exception ex) {
            System.out.println("[ypfixes] Railcraft metal stairs/slabs left alone: " + (ex.getCause() != null ? ex.getCause() : ex));
        }
        try {
            Class<?> gr = Class.forName("cpw.mods.fml.common.registry.GameRegistry");
            Class<?> itemCls = Class.forName("net.minecraft.item.Item");
            Class<?> stackCls = Class.forName("net.minecraft.item.ItemStack");
            Class<?> recipeCls = Class.forName("net.minecraft.item.crafting.IRecipe");
            Method findItem = gr.getMethod("findItem", String.class, String.class);
            Object blade = findItem.invoke(null, "Railcraft", "part.turbine.blade");
            Object ticket = findItem.invoke(null, "Railcraft", "routing.ticket.gold");
            Object paper = findItem.invoke(null, "minecraft", "paper");
            if (blade == null || ticket == null || paper == null) {
                System.out.println("[ypfixes] Railcraft recipes left alone: blade=" + blade + " ticket=" + ticket);
                return;
            }
            Class<?> cm = Class.forName("net.minecraft.item.crafting.CraftingManager");
            List<?> recipes = (List<?>) cm.getMethod("func_77592_b").invoke(cm.getMethod("func_77594_a").invoke(null));
            Method output = recipeCls.getMethod("func_77571_b"), getItem = stackCls.getMethod("func_77973_b");
            int removed = 0;
            for (Iterator<?> it = recipes.iterator(); it.hasNext(); ) {
                Object out = output.invoke(it.next());
                if (out == null) continue;
                Object item = getItem.invoke(out);
                if (item == blade || item == ticket) { it.remove(); removed++; }
            }
            java.lang.reflect.Constructor<?> stack = stackCls.getConstructor(itemCls, int.class, int.class);
            Object[] shaped = {"P", "P", "P", 'P', "plateSteel"};
            Object[] shapeless = {stack.newInstance(paper, 1, 0), "nuggetGold", "nuggetGold"};
            Object r1 = Class.forName("net.minecraftforge.oredict.ShapedOreRecipe")
                    .getConstructor(stackCls, Object[].class).newInstance(stack.newInstance(blade, 1, 0), shaped);
            Object r2 = Class.forName("net.minecraftforge.oredict.ShapelessOreRecipe")
                    .getConstructor(stackCls, Object[].class).newInstance(stack.newInstance(ticket, 1, 0), shapeless);
            Method add = gr.getMethod("addRecipe", recipeCls);
            add.invoke(null, r1);
            add.invoke(null, r2);
            System.out.println("[ypfixes] Railcraft blade/ticket recipes replaced (" + removed + " removed)");
        } catch (Exception ex) {
            System.out.println("[ypfixes] Railcraft recipes left alone: " + ex);
        }
    }

    /** Railcraft stair/slab meta -> the ore name of the metal block it is made of (Railcraft cube:9/11/2). */
    private static final Map<Integer, String> METAL_BLOCKS = new HashMap<Integer, String>();
    static {
        METAL_BLOCKS.put(40, "blockCopper");
        METAL_BLOCKS.put(42, "blockLead");
        METAL_BLOCKS.put(43, "blockSteel");
    }

    private void metalStairsAndSlabs() throws Exception {
        Class<?> gr = Class.forName("cpw.mods.fml.common.registry.GameRegistry");
        Class<?> stackCls = Class.forName("net.minecraft.item.ItemStack");
        Class<?> recipeCls = Class.forName("net.minecraft.item.crafting.IRecipe");
        Class<?> vanillaShaped = Class.forName("net.minecraft.item.crafting.ShapedRecipes");
        Method findItem = gr.getMethod("findItem", String.class, String.class);
        Object stair = findItem.invoke(null, "Railcraft", "stair"), slab = findItem.invoke(null, "Railcraft", "slab");
        if (stair == null || slab == null) { System.out.println("[ypfixes] Railcraft metal stairs/slabs not found"); return; }
        Class<?> cm = Class.forName("net.minecraft.item.crafting.CraftingManager");
        List<?> recipes = (List<?>) cm.getMethod("func_77592_b").invoke(cm.getMethod("func_77594_a").invoke(null));
        Method output = recipeCls.getMethod("func_77571_b"), getItem = stackCls.getMethod("func_77973_b");
        Method meta = stackCls.getMethod("func_77960_j"), copy = stackCls.getMethod("func_77946_l");
        List<Object[]> add = new ArrayList<Object[]>();
        for (Iterator<?> it = recipes.iterator(); it.hasNext(); ) {
            Object r = it.next();
            if (!vanillaShaped.isInstance(r)) continue;          // only Railcraft's own (vanilla-type) recipes
            Object out = output.invoke(r);
            if (out == null) continue;
            Object item = getItem.invoke(out);
            if (item != stair && item != slab) continue;     // first: getItemDamage() throws on null-item outputs
            String ore = METAL_BLOCKS.get(meta.invoke(out));
            if (ore == null) continue;
            it.remove();
            add.add(item == stair ? new Object[]{copy.invoke(out), "X  ", "XX ", "XXX", 'X', ore}
                                  : new Object[]{copy.invoke(out), "XXX", 'X', ore});
        }
        java.lang.reflect.Constructor<?> ctor = Class.forName("net.minecraftforge.oredict.ShapedOreRecipe")
                .getConstructor(stackCls, Object[].class);
        Method addRecipe = gr.getMethod("addRecipe", recipeCls);
        for (Object[] a : add) addRecipe.invoke(null, ctor.newInstance(a[0], Arrays.copyOfRange(a, 1, a.length)));
        System.out.println("[ypfixes] Railcraft metal stairs/slabs now take ore blocks (" + add.size() + " recipes)");
    }

    @SubscribeEvent
    public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        if (broken) return;
        try {
            Object mob = LivingEvent.class.getField("entityLiving").get(event);
            if (!skeleton.isInstance(mob) || ticksExisted.getInt(mob) != 2) return;
            Object taskList = tasks.get(mob);
            List<Object> attacks = new ArrayList<Object>();
            for (Object en : (List<?>) taskEntries.get(taskList)) {
                Object action = entryAction.get(en);
                if (aiMelee.isInstance(action) || aiBow.isInstance(action)) attacks.add(action);
            }
            for (Object action : attacks) removeTask.invoke(taskList, action);
            setCombatTask.invoke(mob);
        } catch (Exception ex) {
            broken = true;
            System.out.println("[ypfixes] skeleton fix disabled: " + ex);
        }
    }
}
