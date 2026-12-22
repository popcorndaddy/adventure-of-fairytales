package com.aof.mysticalbees.combos;

import com.aof.mysticalbees.MysticalBees;
import com.blakebr0.mysticalagriculture.api.soul.MobSoulType;
import com.blakebr0.mysticalagriculture.api.util.MobSoulUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Ectoplasm, from Ghost Comb (the moonlit graveyard; start of the necromancy path). Poured on a Mystical Agriculture
 * Soul Jar that already holds souls, it adds one soul of that kind (never past the jar's cap), so bees help fill
 * mob-essence seeds. Right-click it onto the jar in an inventory, like a bundle, or use it with the jar in the other hand.
 */
public class EctoplasmItem extends MysticalBees.TipItem {
    static final ResourceLocation SOUL_JAR = new ResourceLocation("mysticalagriculture", "soul_jar");

    public EctoplasmItem(Properties p) {
        super(p, "tooltip.mysticalbees.ectoplasm");
    }

    /** Pours one Ectoplasm into the jar. False (and nothing changes) for anything but a Soul Jar with room. */
    public static boolean pour(ItemStack jar, ItemStack ecto, Player player) {
        if (ecto.isEmpty() || !addSoul(jar)) return false;
        if (!player.getAbilities().instabuild) ecto.shrink(1);
        player.level().playSound(player, player.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 0.8F, 1.1F);
        return true;
    }

    /** Adds one Ectoplasm's soul to a Soul Jar that already holds souls; false (and no change) for anything else. */
    public static boolean addSoul(ItemStack jar) {
        if (jar.isEmpty() || !SOUL_JAR.equals(ForgeRegistries.ITEMS.getKey(jar.getItem()))) return false;
        MobSoulType type = MobSoulUtils.getType(jar);
        double add = ComboRules.ectoplasmAdds(type != null, MobSoulUtils.getSouls(jar), type == null ? 0 : type.getSoulRequirement());
        if (add <= 0) return false;
        MobSoulUtils.addSoulsToJar(jar, type, add);
        return true;
    }

    /** Ectoplasm carried on the cursor, right-clicked onto a jar. */
    @Override
    public boolean overrideStackedOnOther(ItemStack ecto, Slot slot, ClickAction action, Player player) {
        return action == ClickAction.SECONDARY && slot.allowModification(player) && pour(slot.getItem(), ecto, player);
    }

    /** A jar on the cursor, right-clicked onto Ectoplasm in a slot. */
    @Override
    public boolean overrideOtherStackedOnMe(ItemStack ecto, ItemStack jar, Slot slot, ClickAction action, Player player, SlotAccess cursor) {
        return action == ClickAction.SECONDARY && slot.allowModification(player) && pour(jar, ecto, player);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack ecto = player.getItemInHand(hand);
        ItemStack jar = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        return pour(jar, ecto, player) ? InteractionResultHolder.sidedSuccess(ecto, level.isClientSide) : InteractionResultHolder.pass(ecto);
    }
}
