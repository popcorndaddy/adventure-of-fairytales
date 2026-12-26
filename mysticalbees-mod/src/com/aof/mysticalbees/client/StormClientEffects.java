package com.aof.mysticalbees.client;

import com.aof.mysticalbees.storm.StormArmor;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.joml.Vector3f;
import net.minecraft.client.multiplayer.ClientLevel;

/** Subtle client-side sparks: deep blue lightning motes, the odd faint purple one. */
public class StormClientEffects {
    private static final DustParticleOptions BLUE = new DustParticleOptions(new Vector3f(0.20f, 0.80f, 0.92f), 0.5f);
    private static final DustParticleOptions BRIGHT = new DustParticleOptions(new Vector3f(0.75f, 0.97f, 1.0f), 0.4f);
    private static final DustParticleOptions PURPLE = new DustParticleOptions(new Vector3f(0.80f, 0.84f, 0.90f), 0.35f);

    /** Adds a "Mystical Bees" line to everything this mod adds, so JEI search finds it all. */
    @SubscribeEvent
    public void onTooltip(net.minecraftforge.event.entity.player.ItemTooltipEvent e) {
        net.minecraft.world.item.ItemStack st = e.getItemStack();
        net.minecraft.resources.ResourceLocation id = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(st.getItem());
        if (id == null) return;
        boolean ours = id.getNamespace().equals("mysticalbees");
        if (!ours && id.getNamespace().equals("mysticalagriculture"))
            for (String c : com.aof.mysticalbees.BeeList.CULTIVARS) if (id.getPath().startsWith(c + "_")) ours = true;
        if (!ours && id.getNamespace().equals("productivebees") && st.getTag() != null) {
            String t = st.getTag().getCompound("EntityTag").getString("type");
            ours = t.startsWith("mysticalbees:");
        }
        if (ours) e.getToolTip().add(net.minecraft.network.chat.Component.literal("Mystical Bees")
                .withStyle(net.minecraft.ChatFormatting.BLUE, net.minecraft.ChatFormatting.ITALIC));
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase == TickEvent.Phase.END) BoltFx.tick();
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent e) {
        Player p = e.player;
        if (e.phase != TickEvent.Phase.END || !(p.level() instanceof net.minecraft.client.multiplayer.ClientLevel l) || p.isInvisible()) return;
        RandomSource r = p.getRandom();
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        // never draw your own gear effects in first person: they sit right in front of the camera
        if (p == mc.player && mc.options.getCameraType().isFirstPerson()) return;
        Vec3 look = p.getLookAngle();
        Vec3 right = new Vec3(-look.z, 0, look.x).normalize();
        boolean sword = p.getMainHandItem().getItem() instanceof com.aof.mysticalbees.storm.ThunderHammer;
        boolean bow = p.isUsingItem() && p.getUseItem().getItem() instanceof com.aof.mysticalbees.storm.TempestSpear;
        // only faint, tiny flashes right on the gear: no arcs reaching off it
        if (sword && p.tickCount % 40 == 0) {
            Vec3 hand = p.position().add(0, 1.05, 0).add(right.scale(0.42)).add(look.scale(0.35));
            Fx.flash(l, hand.add(0, 0.3 + r.nextDouble() * 0.5, 0).add(look.scale(0.2)), r);
        }
        if (bow && p.tickCount % 20 == 0) Fx.flash(l, p.position().add(0, 1.4, 0).add(look.scale(0.6)), r);
        // the staffs' floating heads: soul flames circling the skull, sparks around the orb
        var main = p.getMainHandItem().getItem();
        boolean grave = main instanceof com.aof.mysticalbees.soul.GravecallerStaff, storm = main instanceof com.aof.mysticalbees.storm.StormcallerStaff;
        boolean brazier = main instanceof com.aof.mysticalbees.ember.BrazierStaff;
        if (brazier && p.tickCount % 4 == 0) {   // the Brazier's coal: a small flame and a rising wisp of smoke
            Vec3 head = p.position().add(0, 1.95, 0).add(right.scale(0.38)).add(look.multiply(1, 0, 1).scale(0.25));
            l.addParticle(net.minecraft.core.particles.ParticleTypes.SMALL_FLAME, head.x + (r.nextDouble() - 0.5) * 0.12, head.y + 0.05, head.z + (r.nextDouble() - 0.5) * 0.12, 0, 0.01, 0);
            if (r.nextInt(3) == 0) l.addParticle(net.minecraft.core.particles.ParticleTypes.SMOKE, head.x, head.y + 0.2, head.z, 0, 0.02, 0);
        }
        if (main instanceof com.aof.mysticalbees.verdant.RootwoodStaff && p.tickCount % 8 == 0) {   // the blossom: a petal drifting off it
            Vec3 head = p.position().add(0, 2.2, 0).add(right.scale(0.38)).add(look.multiply(1, 0, 1).scale(0.25));
            l.addParticle(net.minecraft.core.particles.ParticleTypes.CHERRY_LEAVES, head.x, head.y, head.z, 0, -0.01, 0);
        }
        if (main instanceof com.aof.mysticalbees.frost.GlacierStaff && p.tickCount % 6 == 0) {   // the Glacier's shard: frost drifting down off it
            Vec3 head = p.position().add(0, 2.35, 0).add(right.scale(0.38)).add(look.multiply(1, 0, 1).scale(0.25));
            l.addParticle(net.minecraft.core.particles.ParticleTypes.SNOWFLAKE, head.x + (r.nextDouble() - 0.5) * 0.2, head.y, head.z + (r.nextDouble() - 0.5) * 0.2, 0, -0.01, 0);
        }
        if ((grave || storm) && p.tickCount % 3 == 0) {
            Vec3 head = p.position().add(0, grave ? 2.15 : 1.95, 0).add(right.scale(0.38)).add(look.multiply(1, 0, 1).scale(0.25));
            double a = p.tickCount * 0.25;
            Vec3 at = head.add(Math.cos(a) * 0.2, 0.05 * Math.sin(a * 2), Math.sin(a) * 0.2);
            l.addParticle(grave ? net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME : net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 0, 0.005, 0);
        }
        if (StormArmor.fullSet(p) && p.tickCount % 80 == 0) {
            double a = r.nextDouble() * Math.PI * 2;
            Fx.flash(l, p.position().add(Math.cos(a) * 0.35, 0.5 + r.nextDouble() * 1.1, Math.sin(a) * 0.35), r);
        }
    }

    /** Storm Bees crackle with little arcs while they fly. */
    @SubscribeEvent
    public void onLevelTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.isPaused()) return;
        long t = mc.level.getGameTime();
        if (t % 3 != 0) return;
        for (net.minecraft.world.entity.Entity ent : mc.level.entitiesForRendering()) {
            if (!(ent instanceof net.minecraft.world.entity.animal.Bee bee) || ent.distanceToSqr(mc.player) > 48 * 48) continue;
            if (!"mysticalbees:stormbloom".equals(StormBeeCheck.type(bee))) continue;
            RandomSource r = bee.getRandom();
            if (r.nextInt(12) == 0) Fx.flash(mc.level, bee.position().add((r.nextDouble() - 0.5) * 0.3, bee.getBbHeight() * 0.5, (r.nextDouble() - 0.5) * 0.3), r);
        }
    }
}
