package yp.fixes;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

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
