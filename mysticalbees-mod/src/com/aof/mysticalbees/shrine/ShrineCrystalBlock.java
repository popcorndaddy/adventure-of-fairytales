package com.aof.mysticalbees.shrine;

import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A crystal held in brass prongs, on top of the set's block on each pillar. It glows honey gold at rest; in a ritual the
 * core turns it the set's colour, brighter, and it lifts and settles (drawn by ShrineRenderers, timed by ShrineRules).
 */
public class ShrineCrystalBlock extends BaseEntityBlock {
    public enum Glow implements StringRepresentable {
        REST, THUNDER, EMBER, FROST, GROVE, WRAITH,
        FIRE_DRAGON, ICE_DRAGON, LIGHTNING_DRAGON, DUNE_DRAGON, ASTRAL_DRAGON, THORN_DRAGON, UMBRAL_DRAGON;
        @Override public String getSerializedName() { return name().toLowerCase(java.util.Locale.ROOT); }
        public static Glow of(String key) {
            for (Glow g : values()) if (g.getSerializedName().equals(key)) return g;
            return REST;
        }
    }

    public static final EnumProperty<Glow> GLOW = EnumProperty.create("glow", Glow.class);
    static final VoxelShape SHAPE = Block.box(4, 0, 4, 12, 15, 12);

    public ShrineCrystalBlock() {
        super(BlockBehaviour.Properties.copy(Blocks.AMETHYST_BLOCK).noOcclusion()
                .lightLevel(s -> s.getValue(GLOW) == Glow.REST ? 7 : 13));
        registerDefaultState(stateDefinition.any().setValue(GLOW, Glow.REST));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(GLOW); }
    /** The renderer draws it, so it can lift during a ritual. */
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.ENTITYBLOCK_ANIMATED; }
    @Override public VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) { return SHAPE; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new ShrineCrystalBlockEntity(p, s); }
}
