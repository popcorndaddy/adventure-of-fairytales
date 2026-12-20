package com.aof.industry.client;

import com.aof.industry.conveyor.BeltMesh;
import com.aof.industry.conveyor.BeltPath;
import com.aof.industry.conveyor.ConveyorBlock;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.ChunkRenderTypeSet;
import net.minecraftforge.client.model.IDynamicBakedModel;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.pipeline.QuadBakingVertexConsumer;

/** The belt itself, its rails and feet, from conveyor/BeltMesh. It's part of the world's own mesh and its leather moves by an animated
 *  texture, so a long line costs nothing to draw; only the slats and items on it are drawn by ConveyorRenderer. */
public final class ConveyorModel implements IDynamicBakedModel {
    static final ResourceLocation BELT = new ResourceLocation("aof_industry", "block/conveyor_belt"), FRAME = new ResourceLocation("aof_industry", "block/conveyor_frame");
    private final BakedModel item;                                         // the item's model: its place in the hand and the slot
    private final Map<BlockState, List<BakedQuad>> made = new ConcurrentHashMap<>();
    public ConveyorModel(BakedModel item) { this.item = item; }

    static TextureAtlasSprite sprite(ResourceLocation r) { return Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(r); }
    /** A point or direction (about the middle) of a belt running south, for one facing {@code f}. */
    static double[] turn(Direction f, double x, double z) { return switch (f) { case WEST -> new double[]{-z, x}; case NORTH -> new double[]{-x, -z}; case EAST -> new double[]{z, -x}; default -> new double[]{x, z}; }; }

    private static List<BakedQuad> bake(BlockState s, boolean slats) {
        List<BeltMesh.Quad> in = new ArrayList<>(BeltMesh.still(s.getValue(ConveyorBlock.SHAPE)));
        if (s.getValue(ConveyorBlock.FEET)) in.addAll(BeltMesh.feet());
        if (slats) in.addAll(BeltMesh.slats(s.getValue(ConveyorBlock.SHAPE), 3));
        Direction f = s.getValue(ConveyorBlock.FACING); List<BakedQuad> out = new ArrayList<>(in.size()); TextureAtlasSprite belt = sprite(BELT), frame = sprite(FRAME);
        for (BeltMesh.Quad q : in) {
            TextureAtlasSprite t = q.belt() ? belt : frame; double[] n = turn(f, q.n()[0], q.n()[2]);
            var vc = new QuadBakingVertexConsumer(out::add);
            vc.setSprite(t); vc.setTintIndex(-1); vc.setShade(true); vc.setHasAmbientOcclusion(false); vc.setDirection(Direction.getNearest(n[0], q.n()[1], n[1]));
            for (int i = 0; i < 4; i++) {
                double[] p = turn(f, q.p()[i][0] - 8, q.p()[i][2] - 8);
                vc.vertex((p[0] + 8) / 16, q.p()[i][1] / 16, (p[1] + 8) / 16).color(255, 255, 255, 255).uv(t.getU(q.uv()[i][0]), t.getV(q.uv()[i][1])).uv2(0, 0).normal((float) n[0], (float) q.n()[1], (float) n[1]).endVertex();
            }
        }
        return out;
    }
    @Override public List<BakedQuad> getQuads(BlockState s, Direction side, RandomSource r, ModelData d, RenderType t) {
        if (side != null) return List.of();
        if (s != null) return made.computeIfAbsent(s, k -> bake(k, false));
        return made.computeIfAbsent(net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), k -> bake(com.aof.industry.Registry.CONVEYOR.get().defaultBlockState().setValue(ConveyorBlock.SHAPE, BeltPath.flatShape(1, 1)).setValue(ConveyorBlock.FEET, true), true));      // in the hand
    }
    @Override public ChunkRenderTypeSet getRenderTypes(BlockState s, RandomSource r, ModelData d) { return ChunkRenderTypeSet.of(RenderType.solid()); }
    @Override public boolean useAmbientOcclusion() { return false; }
    @Override public boolean isGui3d() { return true; }
    @Override public boolean usesBlockLight() { return true; }
    @Override public boolean isCustomRenderer() { return false; }
    @Override public TextureAtlasSprite getParticleIcon() { return sprite(FRAME); }
    @Override public ItemOverrides getOverrides() { return ItemOverrides.EMPTY; }
    @SuppressWarnings("deprecation") @Override public ItemTransforms getTransforms() { return item.getTransforms(); }
}
