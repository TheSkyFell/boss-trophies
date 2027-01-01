package com.mintmachine.bosstrophies;

import java.util.EnumMap;
import java.util.Map;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A boss's head ({@code TrophyRenderer} draws it). It stands on the floor turned to its placer, in sixteen directions
 * like a skull, or hangs on a wall, and it can be worn in the helmet slot.
 */
public class BossTrophyBlock extends HorizontalDirectionalBlock implements EntityBlock, Equipable {
    public static final MapCodec<BossTrophyBlock> CODEC = simpleCodec(BossTrophyBlock::new);

    /** On a wall: {@code facing} points away from it. */
    public static final BooleanProperty WALL = BooleanProperty.create("wall");
    /** On the floor: sixteenths of a turn past {@code facing}. */
    public static final IntegerProperty TURN = IntegerProperty.create("turn", 0, 3);

    private static final int TURNS = 16;
    private static final int TURNS_PER_SIDE = 4;
    private static final VoxelShape FLOOR_SHAPE = Block.box(3, 0, 3, 13, 9, 13);
    private static final Map<Direction, VoxelShape> WALL_SHAPES = new EnumMap<>(Map.of(
            Direction.NORTH, Block.box(3, 3, 6, 13, 13, 16),
            Direction.SOUTH, Block.box(3, 3, 0, 13, 13, 10),
            Direction.WEST, Block.box(6, 3, 3, 16, 13, 13),
            Direction.EAST, Block.box(0, 3, 3, 10, 13, 13)));

    public BossTrophyBlock(Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH).setValue(WALL, false).setValue(TURN, 0));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WALL, TURN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction face = ctx.getClickedFace();
        if (face.getAxis().isHorizontal()) {
            return defaultBlockState().setValue(FACING, face).setValue(WALL, true);
        }
        return turned(defaultBlockState(), Math.round((ctx.getRotation() + 180.0f) * TURNS / 360.0f));
    }

    /** The way the head looks, as an entity's yaw. */
    public static float yaw(BlockState state) {
        return state.getValue(FACING).toYRot() + state.getValue(TURN) * 360.0f / TURNS;
    }

    /** This state on the floor, looking {@code sixteenth} sixteenths of a turn from south. */
    private static BlockState turned(BlockState state, int sixteenth) {
        int turn = Mth.positiveModulo(sixteenth, TURNS);
        return state.setValue(FACING, Direction.from2DDataValue(turn / TURNS_PER_SIDE))
                .setValue(TURN, turn % TURNS_PER_SIDE);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        int sixteenth = state.getValue(FACING).get2DDataValue() * TURNS_PER_SIDE + state.getValue(TURN);
        return turned(state, mirror.mirror(sixteenth, TURNS));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return state.getValue(WALL) ? WALL_SHAPES.get(state.getValue(FACING)) : FLOOR_SHAPE;
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        return EquipmentSlot.HEAD;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BossTrophyBlockEntity(pos, state);
    }
}
