/*
 * Parts of this file (the dragon armour layering) are adapted from Ice and Fire's LayerDragonArmor (https://github.com/AlexModGuy/Ice_and_Fire),
 * licensed under the GNU Lesser General Public License v3.0. This file is therefore also available under the LGPL v3.0.
 * See CREDITS-ART.md.
 */
package com.aof.buddies.mixin;

import com.aof.buddies.compat.iaf.dragon.DragonKind;
import com.aof.buddies.compat.iaf.dragon.NewDragon;
import com.aof.buddies.compat.iaf.dragon.NewDragons;
import com.github.alexthe666.citadel.client.model.AdvancedEntityModel;
import com.github.alexthe666.iceandfire.client.render.entity.layer.LayerDragonArmor;
import com.github.alexthe666.iceandfire.client.texture.ArrayLayeredTexture;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.enums.EnumDragonTextures;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Dragon armour as Ice and Fire layers it (one texture made from the four pieces), with two additions: our dragons use
 * the armour textures of the body they borrow (Ice and Fire would give them lightning dragon armour), and our
 * dragonsteel dragon armour uses our colours. Dragons and armour that are all Ice and Fire's are left to Ice and Fire.
 */
@Mixin(value = LayerDragonArmor.class, remap = false)
public abstract class IafNewDragonArmorLayerMixin {
    private static final EquipmentSlot[] AOF_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final String[] AOF_PARTS = {"head", "neck", "body", "tail"};
    private static final Map<String, ResourceLocation> AOF_CACHE = new HashMap<>();

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILcom/github/alexthe666/iceandfire/entity/EntityDragonBase;FFFFFF)V",
            at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void aof$render(PoseStack ps, MultiBufferSource buf, int light, EntityDragonBase dragon, float a, float b, float c, float d, float e, float f, CallbackInfo ci) {
        boolean ourDragon = dragon instanceof NewDragon, ourArmour = false;
        for (EquipmentSlot s : AOF_SLOTS) ourArmour |= dragon.getItemBySlot(s).getItem() instanceof NewDragons.DragonArmour;
        if (!ourDragon && !ourArmour) return;
        ci.cancel();
        int body = ourDragon ? ((NewDragon) dragon).body() : dragon.dragonType.getIntFromType();
        String folder = body == 1 ? "icedragon" : body == 2 ? "lightningdragon" : "firedragon";
        List<String> tex = new ArrayList<>(); StringBuilder key = new StringBuilder(folder); boolean any = false;
        for (int i = 0; i < 4; i++) {
            ItemStack st = dragon.getItemBySlot(AOF_SLOTS[i]);
            String t;
            if (st.getItem() instanceof NewDragons.DragonArmour our) t = "iceandfire:textures/models/" + folder + "/armor_" + AOF_PARTS[i] + "_" + our.kind.id + ".png";
            else {
                EnumDragonTextures.Armor arm = EnumDragonTextures.Armor.getArmorForDragon(dragon, AOF_SLOTS[i]);
                t = (body == 1 ? arm.ICETEXTURE : body == 2 ? arm.LIGHTNINGTEXTURE : arm.FIRETEXTURE).toString();
            }
            any |= !st.isEmpty();
            tex.add(t); key.append('|').append(t);
        }
        if (!any) return;
        ResourceLocation rl = AOF_CACHE.computeIfAbsent(key.toString(), k -> {
            ResourceLocation r = new ResourceLocation("aof_buddies", "dragon_armor_" + Integer.toHexString(k.hashCode()));
            Minecraft.getInstance().getTextureManager().register(r, new ArrayLayeredTexture(tex));
            return r;
        });
        LayerDragonArmor self = (LayerDragonArmor) (Object) this;
        ((AdvancedEntityModel) self.getParentModel()).renderToBuffer(ps, buf.getBuffer(RenderType.entityCutoutNoCull(rl)), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
    }
}
