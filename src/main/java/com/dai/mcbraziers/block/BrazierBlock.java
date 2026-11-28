package com.dai.mcbraziers.block;

import com.dai.mcbraziers.item.ModItems;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.Nullable;

public class BrazierBlock extends CampfireBlock {

    /**
     * Where the brazier is mounted and, on the floor, whether its grate is closed; saved as {@code placement}
     * (ADR-012). Only the floor-and-wall block has it, and the connection flags below; a hanging brazier
     * ({@link #hangs}) has neither. Read it through {@link #placementOf} and {@link #isClosed}, which answer for
     * both blocks.
     */
    public static final EnumProperty<BrazierMount> MOUNT = EnumProperty.create("placement", BrazierMount.class);
    /** Fire type, set when placed from a {@link com.dai.mcbraziers.item.BrazierItem}. */
    public static final EnumProperty<BrazierFire> FIRE = EnumProperty.create("fire", BrazierFire.class);
    /** Action-bar message when the grate can't open because food is cooking on it. */
    public static final String GRATE_HAS_FOOD = "block.mcbraziers.brazier.grate_has_food";
    public static final BooleanProperty NORTH_CONNECTED = BooleanProperty.create("north_connected");
    public static final BooleanProperty SOUTH_CONNECTED = BooleanProperty.create("south_connected");
    public static final BooleanProperty EAST_CONNECTED = BooleanProperty.create("east_connected");
    public static final BooleanProperty WEST_CONNECTED = BooleanProperty.create("west_connected");

    /** Floor cage, up to the top of its rim: the basin, slats and rim of the model. */
    private static final VoxelShape FLOOR_CAGE = Shapes.or(Block.box(2, 0, 2, 14, 13, 14), Block.box(1.5, 11, 1.5, 14.5, 13, 14.5));
    /** Where a connected side bridges to its neighbour, by side. */
    private static final Map<Direction, VoxelShape> FLOOR_BRIDGES = rotateHorizontal(Block.box(1.5, 0, 0, 14.5, 13, 2));
    /** The corner filled when a side and the side clockwise of it both connect, by the first side. */
    private static final Map<Direction, VoxelShape> FLOOR_CORNERS = rotateHorizontal(Block.box(14, 0, 0, 16, 13, 2));
    /** Floor shapes for every combination of connected sides. */
    private static final Map<Integer, VoxelShape> FLOOR_SHAPES = floorShapes();

    /** Hanging cage: the basket and its rim (models/block/brazier/ceiling_cage.json). */
    private static final VoxelShape CEILING_SHAPE = Shapes.or(Block.box(3, 1, 3, 13, 12, 13), Block.box(2.5, 10, 2.5, 13.5, 12, 13.5));
    /**
     * Wall cage by facing, then by which sides join the next wall brazier (west 1, east 2, front 4, as drawn
     * facing north): the basket and rim, and the bracket (plate, arm and brace), stretched to the block edge
     * on a joined side. Joined on the front, it's the inside-corner cage; 8 is the outside-corner cage, which
     * has no bracket.
     */
    private static final Map<Direction, VoxelShape[]> WALL_SHAPES = wallShapes();

    /**
     * Where food is drawn on each brazier's grate (docs/plans/art/copper-brazier-art.md), in blocks. Food
     * floats 3/16 px above the grate, as vanilla's does above a campfire.
     */
    /** Where a brazier is mounted: on the floor, on a wall, or hanging. */
    public static BrazierPlacement placementOf(BlockState state) {
        return hangs(state) ? BrazierPlacement.CEILING : state.getValue(MOUNT).placement();
    }

    /**
     * Whether the grate over the fire is closed. Floor braziers are placed open and toggle with an empty-hand
     * click; wall and hanging braziers are always closed. Only closed braziers cook (PRD: Placement, Cooking).
     */
    public static boolean isClosed(BlockState state) {
        return hangs(state) || state.getValue(MOUNT).closed();
    }

    /**
     * This brazier in another placement, keeping its fire, its lit state and the campfire's other properties.
     * Moved to the floor it is open, as a player places it; on a wall or hanging its grate is closed. A hanging
     * brazier is a block of its own (ADR-012), so the result can be a state of this brazier's other block.
     */
    public static BlockState withPlacement(BlockState state, BrazierPlacement placement) {
        if (placementOf(state) == placement) {
            return state;
        }
        if (placement == BrazierPlacement.CEILING) {
            return ModBlocks.hanging(state.getBlock()).withPropertiesOf(state);
        }
        BlockState standing = hangs(state) ? ModBlocks.standing(state.getBlock()).withPropertiesOf(state) : state;
        return standing.setValue(MOUNT, placement == BrazierPlacement.FLOOR ? BrazierMount.FLOOR : BrazierMount.WALL);
    }

    private static boolean hangs(BlockState state) {
        return state.getBlock() instanceof BrazierBlock brazier && brazier.hangs();
    }

    public static FoodLayout foodLayout(BlockState state) {
        return switch (placementOf(state)) {
            // Four 6 px items fill the quarters of the 12 px grate, whose top is at 13 px
            case FLOOR -> new FoodLayout(0.5f, (13 + 0.1875f) / 16, 0.5f, 3f / 16, 0.375f);
            // 4 px items on the 12 x 8 grate (top at 13 px); the bracket holds the basket in the middle of the block
            case WALL -> new FoodLayout(0.5f, (13 + 0.1875f) / 16, 0.5f, 2f / 16, 0.25f);
            // 4 px items on the 10 px hanging grate, whose top is at 12 px
            case CEILING -> new FoodLayout(0.5f, (12 + 0.1875f) / 16, 0.5f, 2f / 16, 0.25f);
        };
    }

    private final BrazierTier tier;

    public BrazierBlock(BrazierTier tier, Properties properties) {
        super(true, 1, properties);
        this.tier = tier;
        BlockState state = this.defaultBlockState().setValue(FIRE, BrazierFire.NORMAL);
        if (!this.hangs()) {
            state = state
                    .setValue(MOUNT, BrazierMount.FLOOR)
                    .setValue(NORTH_CONNECTED, false)
                    .setValue(SOUTH_CONNECTED, false)
                    .setValue(EAST_CONNECTED, false)
                    .setValue(WEST_CONNECTED, false);
        }
        this.registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        if (this.hangs()) {
            builder.add(FIRE);
        } else {
            builder.add(MOUNT, FIRE, NORTH_CONNECTED, SOUTH_CONNECTED, EAST_CONNECTED, WEST_CONNECTED);
        }
    }

    /**
     * Whether this is its brazier's hanging block, which has only the campfire's properties and the fire type
     * (ADR-012). The game asks while the block is still being constructed, before any field is set, so an
     * override must return a constant.
     */
    public boolean hangs() {
        return false;
    }

    public BrazierTier tier() {
        return this.tier;
    }

    /**
     * Keeps the campfire block entity, and the food cooking on it, when one brazier block turns into another:
     * copper aging, waxing and axe scraping (behaviors plan, decision 5; ADR-005, decision 2). Vanilla's
     * campfire drops its food and removes its block entity here whenever the block changes. When the new block
     * is a brazier too, neither happens: the game then keeps the block entity, gives it the new state, and
     * sends it to players again with the block change. In every other case vanilla's rule runs, so a broken or
     * replaced brazier still drops its food.
     */
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (newState.getBlock() instanceof BrazierBlock) {
            return;
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    /** A hanging brazier takes its floor-and-wall block's name, as vanilla's wall torch takes the torch's. */
    @Override
    public String getDescriptionId() {
        return this.hangs() ? ModBlocks.standing(this).getDescriptionId() : super.getDescriptionId();
    }

    // --- Water (PRD: Water; behaviors plan, slice 3) ---

    /**
     * Whether water around {@code pos} puts out a brazier that isn't water-proof: water directly above
     * (falling or source), water on two or more sides, or deeper-than-thinnest water on any side.
     * The thinnest flowing water (amount 1) on a single side is safe.
     */
    public static boolean drenched(LevelReader level, BlockPos pos) {
        if (level.getFluidState(pos.above()).is(FluidTags.WATER)) {
            return true;
        }
        int wetSides = 0;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            FluidState fluid = level.getFluidState(pos.relative(side));
            if (fluid.is(FluidTags.WATER)) {
                if (fluid.getAmount() > 1) {
                    return true;
                }
                wetSides++;
            }
        }
        return wetSides >= 2;
    }

    /** Every lighting path goes through this: items, burning projectiles, and {@code /brazier extinguish}. */
    public boolean canBeLit(BlockState state, LevelReader level, BlockPos pos) {
        if (this.tier.lightsUnderwater()) {
            return true;
        }
        if (state.getValue(WATERLOGGED)) {
            return false;
        }
        return this.tier.waterProof() || !drenched(level, pos);
    }

    @Override
    public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluid) {
        // Water-proof tiers take on water without going out
        if (this.tier.waterProof()) {
            if (!state.getValue(WATERLOGGED) && fluid.is(Fluids.WATER)) {
                level.setBlock(pos, state.setValue(WATERLOGGED, true), Block.UPDATE_ALL);
                level.scheduleTick(pos, fluid.getType(), fluid.getType().getTickDelay(level));
                return true;
            }
            return false;
        }
        return super.placeLiquid(level, pos, state, fluid);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // Scheduled from updateShape when water arrives; re-checked here because the water may have moved on
        if (state.getValue(LIT) && !this.tier.waterProof() && drenched(level, pos)) {
            level.levelEvent(null, LevelEvent.SOUND_EXTINGUISH_FIRE, pos, 0);
            CampfireBlock.dowse(null, level, pos, state);
            level.setBlock(pos, state.setValue(LIT, false), Block.UPDATE_ALL);
        }
    }

    @Override
    protected void onProjectileHit(Level level, BlockState state, BlockHitResult hitResult, Projectile projectile) {
        // Burning projectiles light braziers under the same rules as flint and steel
        BlockPos pos = hitResult.getBlockPos();
        if (!level.isClientSide() && projectile.isOnFire() && projectile.mayInteract(level, pos)
                && !state.getValue(LIT) && this.canBeLit(state, level, pos)) {
            level.setBlock(pos, state.setValue(LIT, true), Block.UPDATE_ALL_IMMEDIATE);
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hitResult) {
        // Lighting goes through the water rules instead of vanilla's waterlogged-only check
        if (!state.getValue(LIT) && (stack.is(Items.FLINT_AND_STEEL) || stack.is(Items.FIRE_CHARGE))) {
            if (!this.canBeLit(state, level, pos)) {
                return ItemInteractionResult.CONSUME; // refused: also keeps flint and steel from lighting it
            }
            if (!level.isClientSide()) {
                boolean fireCharge = stack.is(Items.FIRE_CHARGE);
                level.playSound(null, pos, fireCharge ? SoundEvents.FIRECHARGE_USE : SoundEvents.FLINTANDSTEEL_USE,
                        SoundSource.BLOCKS, 1.0f, level.getRandom().nextFloat() * 0.4f + 0.8f);
                level.setBlock(pos, state.setValue(LIT, true), Block.UPDATE_ALL_IMMEDIATE);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
                if (fireCharge) {
                    if (!player.hasInfiniteMaterials()) {
                        stack.shrink(1);
                    }
                } else {
                    stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }
        // Netherite ignores shovels, and any other tool that puts campfires out the way a shovel does;
        // consuming the click keeps the tool from acting on it
        if (this.tier.ignoresShovels() && stack.canPerformAction(ItemAbilities.SHOVEL_DOUSE)) {
            return ItemInteractionResult.CONSUME;
        }
        // Food only goes on a closed top; on an open brazier the item is used normally (e.g. eaten)
        if (!isClosed(state) && canCook(level, pos, stack)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        // Closed braziers cook through the vanilla campfire block entity; shovels douse
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
            Player player, BlockHitResult hitResult) {
        // The game also calls this after an item interaction falls through; only a truly empty hand counts
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }

        // Sneak + empty hand turns a lit brazier off, on every tier; it never lights one
        if (player.isShiftKeyDown()) {
            if (!state.getValue(LIT)) {
                return InteractionResult.PASS;
            }
            CampfireBlock.dowse(player, level, pos, state);
            if (!level.isClientSide()) {
                level.playSound(null, pos, SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 1.0f, 1.0f);
                level.setBlock(pos, state.setValue(LIT, false), Block.UPDATE_ALL);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        // Empty-hand click toggles a floor brazier's grate; wall and hanging grates are fixed
        if (placementOf(state) != BrazierPlacement.FLOOR) {
            return InteractionResult.PASS;
        }
        boolean closed = isClosed(state);
        if (closed && hasFoodCooking(level, pos)) {
            // Refused while food is cooking (behaviors plan, decision 1); say why
            if (!level.isClientSide()) {
                player.displayClientMessage(Component.translatable(GRATE_HAS_FOOD), true);
            }
            return InteractionResult.CONSUME;
        }
        if (!level.isClientSide()) {
            level.setBlock(pos, state.setValue(MOUNT, BrazierMount.floor(!closed)), Block.UPDATE_ALL);
            level.playSound(null, pos, closed ? SoundEvents.IRON_TRAPDOOR_OPEN : SoundEvents.IRON_TRAPDOOR_CLOSE,
                    SoundSource.BLOCKS, 1.0f, 1.0f);
            level.gameEvent(player, closed ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    private static boolean hasFoodCooking(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof CampfireBlockEntity campfire
                && campfire.getItems().stream().anyMatch(stack -> !stack.isEmpty());
    }

    /** Whether the campfire at {@code pos} has a cooking recipe for {@code stack}, as vanilla's campfire asks. */
    private static boolean canCook(Level level, BlockPos pos, ItemStack stack) {
        return level.getBlockEntity(pos) instanceof CampfireBlockEntity campfire
                && campfire.getCookableRecipe(stack).isPresent();
    }

    // NeoForge marks vanilla's pick-block method deprecated in favour of a form that also gets the player and
    // the hit. That form calls this one unless a block overrides it, so this override covers every caller.
    @SuppressWarnings("deprecation")
    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        // Pick-block gives the item for this brazier's fire type
        return new ItemStack(ModItems.brazierItem(this, state.getValue(FIRE)));
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState state = super.getStateForPlacement(ctx);
        if (state == null) return null;

        Direction side = ctx.getClickedFace();
        BrazierPlacement placement;
        BlockState against = placedAgainst(ctx);

        if (side == Direction.UP) {
            placement = BrazierPlacement.FLOOR;
        } else if (side == Direction.DOWN) {
            placement = BrazierPlacement.CEILING;
        } else if (growsFrom(ctx, against, BrazierPlacement.FLOOR)) {
            // The side of a floor brazier grows its fire pit, out over air too (owner, 2026-10-25)
            placement = BrazierPlacement.FLOOR;
        } else {
            placement = BrazierPlacement.WALL;
            state = state.setValue(FACING, wallFacing(ctx, against, side));
        }

        // Floor braziers are placed open; wall and hanging braziers always have a closed grate. Hung, it is
        // this brazier's hanging block.
        state = withPlacement(state, placement);

        // Water: water-proof tiers are placed lit even in water; others are placed out when drenched
        if (this.tier.waterProof()) {
            state = state.setValue(LIT, true);
        } else if (drenched(ctx.getLevel(), ctx.getClickedPos())) {
            state = state.setValue(LIT, false);
        }

        // Wall/ceiling don't use signal fire
        if (placement != BrazierPlacement.FLOOR) {
            state = state.setValue(SIGNAL_FIRE, false);
        }

        // Calculate initial connections
        state = calculateConnections(state, ctx.getLevel(), ctx.getClickedPos(), placement);

        return state;
    }

    /** The block a brazier is placed against: the one behind the clicked face, as vanilla's wall torch reads it. */
    private static BlockState placedAgainst(BlockPlaceContext ctx) {
        return ctx.getLevel().getBlockState(ctx.getClickedPos().relative(ctx.getClickedFace().getOpposite()));
    }

    /**
     * Whether this brazier joins the fire pit of the brazier it's placed against, which is placed this way.
     * Sneaking places it by the clicked face instead, as before (owner, 2026-10-25).
     */
    private static boolean growsFrom(BlockPlaceContext ctx, BlockState against, BrazierPlacement placement) {
        return !ctx.isSecondaryUseActive() && against.getBlock() instanceof BrazierBlock && placementOf(against) == placement;
    }

    /**
     * A wall brazier faces the clicked side, except when it grows a run. Clicking either end of a wall brazier
     * continues its run, facing the same way: along its wall, and past the wall's end out over open space,
     * so a run can be strung between two walls (owner, 2026-10-25). It turns an outside corner only where the
     * wall block's next face has a run too (see {@link #canConnect}). Clicking the open back of a brazier
     * beside a wall block's face puts the next brazier on that face.
     */
    private static Direction wallFacing(BlockPlaceContext ctx, BlockState against, Direction side) {
        if (growsFrom(ctx, against, BrazierPlacement.WALL)) {
            Level level = ctx.getLevel();
            Direction run = against.getValue(FACING);
            if (side.getAxis() != run.getAxis()) {
                return run;
            }
            if (side == run.getOpposite()) {
                for (Direction around : new Direction[] {run.getClockWise(), run.getCounterClockWise()}) {
                    BlockPos wallBlock = ctx.getClickedPos().relative(around.getOpposite());
                    if (level.getBlockState(wallBlock).isFaceSturdy(level, wallBlock, around)) {
                        return around;
                    }
                }
            }
        }
        return side;
    }

    /**
     * Where a brazier goes when a wall brazier is clicked (owner, 2026-10-25). Clicking its front grows the run
     * from the end nearer the click, as clicking that end does; if that spot is taken, nothing is placed.
     * Every other click, and any click while sneaking, places where it lands.
     *
     * @return the click to place from, or null to place nothing
     */
    public static @Nullable BlockPlaceContext alongRun(BlockPlaceContext ctx) {
        Direction side = ctx.getClickedFace();
        BlockState against = placedAgainst(ctx);
        if (!growsFrom(ctx, against, BrazierPlacement.WALL) || side != against.getValue(FACING)) {
            return ctx;
        }
        BlockPos brazier = ctx.getClickedPos().relative(side.getOpposite());
        BlockPlaceContext atEnd = BlockPlaceContext.at(ctx, brazier, nearerEnd(ctx.getClickLocation(), brazier, side));
        return atEnd.canPlace() ? atEnd : null;
    }

    /** The end of a wall brazier facing {@code facing} on the side of its middle where it was clicked. */
    private static Direction nearerEnd(Vec3 click, BlockPos brazier, Direction facing) {
        Direction clockwise = facing.getClockWise();
        Vec3 middle = Vec3.atCenterOf(brazier);
        double along = (click.x - middle.x) * clockwise.getStepX() + (click.z - middle.z) * clockwise.getStepZ();
        return along >= 0 ? clockwise : clockwise.getOpposite();
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BrazierPlacement placement = placementOf(state);

        switch (placement) {
            case FLOOR:
                return super.canSurvive(state, level, pos);
            case WALL: {
                Direction wallDir = state.getValue(FACING).getOpposite();
                BlockPos wallPos = pos.relative(wallDir);
                BlockState supportState = level.getBlockState(wallPos);
                return supportState.isFaceSturdy(level, wallPos, state.getValue(FACING))
                        || supportState.getBlock() instanceof BrazierBlock
                        || heldByRun(state);
            }
            case CEILING: {
                BlockPos abovePos = pos.above();
                return canSupportCeiling(level, abovePos);
            }
        }
        return false;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level,
            BlockPos pos, BlockPos neighborPos) {
        // Let CampfireBlock handle waterlogging
        state = super.updateShape(state, direction, neighborState, level, pos, neighborPos);

        // Water arriving next to or above a lit brazier puts it out on the next tick (see tick)
        if (state.getValue(LIT) && !this.tier.waterProof() && drenched(level, pos)) {
            level.scheduleTick(pos, this, 1);
        }

        return updateConnectionsAndSupport(state, direction, level, pos);
    }

    /**
     * Shared logic for connection updates and support checks.
     * Protected so tier-specific subclasses can reuse it.
     */
    protected BlockState updateConnectionsAndSupport(BlockState state, Direction direction,
            LevelReader level, BlockPos pos) {
        BrazierPlacement placement = placementOf(state);

        // Wall braziers rejoin on every side, since an outside corner's back depends on its sides too, then check
        // they're still held: by their wall, a brazier behind them, or, past the wall's end, the run beside them
        if (placement == BrazierPlacement.WALL) {
            if (!direction.getAxis().isHorizontal()) {
                return state;
            }
            state = calculateConnections(state, level, pos, placement);
            return canSurvive(state, level, pos) ? state : Blocks.AIR.defaultBlockState();
        }

        // Check ceiling support (solid block or chain)
        if (placement == BrazierPlacement.CEILING && direction == Direction.UP) {
            BlockPos abovePos = pos.above();
            if (!canSupportCeiling(level, abovePos)) {
                return Blocks.AIR.defaultBlockState();
            }
        }

        // Update connections (horizontal only, floor+wall only)
        if (direction.getAxis().isHorizontal() && placement != BrazierPlacement.CEILING) {
            BooleanProperty connectionProp = getConnectionProperty(direction);
            if (connectionProp != null) {
                state = state.setValue(connectionProp, canConnect(level, pos, state, direction));
            }
        }

        return state;
    }

    // Every placement uses the vanilla campfire block entity, so closed wall and hanging braziers cook too.
    // newBlockEntity is inherited from CampfireBlock.

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        // Client: smoke over cooking food rises from the grate, where the food is drawn. Campfire smoke
        // columns stay on floor braziers only; on wall and hanging braziers they would rise into the wall
        // or ceiling, so those keep their own wisps (animateTick).
        if (level.isClientSide()) {
            if (!state.getValue(LIT)) {
                return null;
            }
            return placementOf(state) == BrazierPlacement.FLOOR
                    ? createTickerHelper(type, BlockEntityType.CAMPFIRE, BrazierBlock::floorParticleTick)
                    : createTickerHelper(type, BlockEntityType.CAMPFIRE, BrazierBlock::cookingSmokeTick);
        }
        // Lit braziers cook faster by tier: vanilla's cook step runs extra times per tick
        if (state.getValue(LIT)) {
            return createTickerHelper(type, BlockEntityType.CAMPFIRE, (innerLevel, pos, innerState, campfire) -> {
                for (int step = this.tier.cookingSteps(innerLevel.getGameTime()); step > 0; step--) {
                    CampfireBlockEntity.cookTick(innerLevel, pos, innerState, campfire);
                }
            });
        }
        return super.getTicker(level, state, type);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        // Only an open floor brazier burns what steps into it; a closed grate protects (PRD: Fire Damage)
        if (placementOf(state) == BrazierPlacement.FLOOR && !isClosed(state)) {
            super.entityInside(state, level, pos, entity);
        }
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        BrazierPlacement placement = placementOf(state);

        if (placement == BrazierPlacement.CEILING) {
            return CEILING_SHAPE;
        } else if (placement == BrazierPlacement.WALL) {
            return wallShape(state);
        }
        return floorShape(state);
    }

    /**
     * Client tick for lit floor braziers: smoke like vanilla's campfire ({@link CampfireBlockEntity#particleTick}),
     * thinned so fire pits stay visible (owner's design, 2026-10-18), plus the smoke over each cooking item.
     * <ul>
     *   <li>A fire pit shares its smoke: each brazier smokes as often as a campfire divided by one plus the
     *       number of braziers joined to it, so a lone brazier smokes exactly like a campfire.</li>
     *   <li>A closed grate damps it: light wisps instead of the tall columns.</li>
     *   <li>A signal fire (hay bale underneath) always sends up vanilla's full signal smoke.</li>
     * </ul>
     */
    private static void floorParticleTick(Level level, BlockPos pos, BlockState state, CampfireBlockEntity campfire) {
        RandomSource random = level.getRandom();
        if (state.getValue(SIGNAL_FIRE)) {
            if (random.nextFloat() < CAMPFIRE_SMOKE_CHANCE) {
                for (int i = 0; i < random.nextInt(2) + 2; i++) {
                    CampfireBlock.makeParticles(level, pos, true, false);
                }
            }
        } else if (random.nextFloat() < CAMPFIRE_SMOKE_CHANCE / (1 + joinedSides(state))) {
            if (isClosed(state)) {
                for (int i = 0; i < 3; i++) {
                    level.addParticle(ParticleTypes.SMOKE,
                            pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.5,
                            pos.getY() + FLOOR_GRATE_TOP_BLOCKS + random.nextDouble() * 0.2,
                            pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.5,
                            0.0, 0.02, 0.0);
                }
            } else {
                for (int i = 0; i < random.nextInt(2) + 2; i++) {
                    CampfireBlock.makeParticles(level, pos, false, false);
                }
            }
        }
        cookingSmokeTick(level, pos, state, campfire);
    }

    /** How often vanilla's campfire sends up a puff of smoke columns, per tick. */
    private static final float CAMPFIRE_SMOKE_CHANCE = 0.11f;
    /** Top of the floor grate, in blocks (models/block/brazier/floor_grate.json). */
    private static final double FLOOR_GRATE_TOP_BLOCKS = 13.0 / 16.0;

    private static int joinedSides(BlockState state) {
        int joined = 0;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (state.getValue(getConnectionProperty(side))) {
                joined++;
            }
        }
        return joined;
    }

    /**
     * Client tick for lit wall and hanging braziers, and part of the floor tick: the smoke vanilla's
     * campfire gives off over each cooking item, from where {@link #foodLayout} draws it.
     */
    private static void cookingSmokeTick(Level level, BlockPos pos, BlockState state, CampfireBlockEntity campfire) {
        RandomSource random = level.getRandom();
        int rotation = state.getValue(FACING).get2DDataValue();
        NonNullList<ItemStack> items = campfire.getItems();
        FoodLayout food = foodLayout(state);

        for (int slot = 0; slot < items.size(); slot++) {
            if (!items.get(slot).isEmpty() && random.nextFloat() < 0.2f) {
                Direction direction = Direction.from2DDataValue(Math.floorMod(slot + rotation, 4));
                double x = pos.getX() + food.centerX() + (direction.getClockWise().getStepX() - direction.getStepX()) * food.spacing();
                double y = pos.getY() + food.height();
                double z = pos.getZ() + food.centerZ() + (direction.getClockWise().getStepZ() - direction.getStepZ()) * food.spacing();

                for (int i = 0; i < 4; i++) {
                    level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0, 5.0E-4, 0.0);
                }
            }
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) return;

        BrazierPlacement placement = placementOf(state);

        // Floor braziers follow their campfire: crackle, plus lava pops only for normal fire
        if (placement == BrazierPlacement.FLOOR && state.getValue(FIRE).popsLava()) {
            super.animateTick(state, level, pos, random);
            return;
        }
        playCrackle(level, pos, random);

        if (placement == BrazierPlacement.WALL) {
            spawnFireParticles(state, level, pos, 0, WALL_FIRE_HEIGHT, 0, random);
        } else if (placement == BrazierPlacement.CEILING) {
            spawnFireParticles(state, level, pos, 0, CEILING_FIRE_HEIGHT, 0, random);
        }
    }

    // Grate tops of the wall and hanging models, where the fire shows; both baskets sit in the middle of
    // their block.
    private static final double WALL_FIRE_HEIGHT = 13.0 / 16.0;
    private static final double CEILING_FIRE_HEIGHT = 12.0 / 16.0;

    /** The campfire's crackle, as {@link CampfireBlock#animateTick} plays it. */
    private static void playCrackle(Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(10) == 0) {
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS,
                    0.5f + random.nextFloat(), random.nextFloat() * 0.7f + 0.6f, false);
        }
    }

    /**
     * Wall and hanging braziers burn like vanilla's torches: one smoke and one flame of the fire type on
     * every animate tick, with no velocity. They rise from above the fire, spread over the brazier's wider
     * fire; the offsets move the fire's middle away from the block's.
     */
    private static void spawnFireParticles(BlockState state, Level level, BlockPos pos, double offsetX, double fireHeight,
            double offsetZ, RandomSource random) {
        double x = pos.getX() + 0.5 + offsetX;
        double y = pos.getY() + fireHeight;
        double z = pos.getZ() + 0.5 + offsetZ;

        level.addParticle(ParticleTypes.SMOKE,
                x + (random.nextDouble() - 0.5) * 0.3,
                y + random.nextDouble() * 0.2,
                z + (random.nextDouble() - 0.5) * 0.3,
                0.0, 0.0, 0.0);
        level.addParticle(state.getValue(FIRE).flameParticle(),
                x + (random.nextDouble() - 0.5) * 0.2,
                y,
                z + (random.nextDouble() - 0.5) * 0.2,
                0.0, 0.0, 0.0);
    }

    // --- Support helpers ---

    // A chain is a block in either chains tag (ADR-008, decision 5). NeoForge's c:chains holds vanilla's chain.
    // minecraft:chains is vanilla's own tag from Minecraft 1.21.9 on; this game has none, but a mod that adds
    // copper chains to 1.21.1 defines it and puts them there.
    private static final TagKey<Block> MINECRAFT_CHAINS = TagKey.create(Registries.BLOCK, ResourceLocation.withDefaultNamespace("chains"));

    protected static boolean canSupportCeiling(LevelReader level, BlockPos abovePos) {
        BlockState aboveState = level.getBlockState(abovePos);
        return aboveState.isFaceSturdy(level, abovePos, Direction.DOWN)
                || aboveState.is(Tags.Blocks.CHAINS)
                || aboveState.is(MINECRAFT_CHAINS)
                || aboveState.getBlock() instanceof BrazierBlock;
    }

    // --- Connection helpers (protected for subclass access) ---

    private static Map<Integer, VoxelShape> floorShapes() {
        Map<Integer, VoxelShape> shapes = new HashMap<>();
        for (int mask = 0; mask < 16; mask++) {
            VoxelShape shape = FLOOR_CAGE;
            for (Direction side : Direction.Plane.HORIZONTAL) {
                if (connected(mask, side)) {
                    shape = Shapes.or(shape, FLOOR_BRIDGES.get(side));
                    if (connected(mask, side.getClockWise())) {
                        shape = Shapes.or(shape, FLOOR_CORNERS.get(side));
                    }
                }
            }
            shapes.put(mask, shape.optimize());
        }
        return shapes;
    }

    private static Map<Direction, VoxelShape[]> wallShapes() {
        VoxelShape bracket = Shapes.or(Block.box(6.5, 0.5, 14.5, 9.5, 14, 16), Block.box(7, 2.2, 6, 9, 4, 15),
                Block.box(7, 0.5, 12.5, 9, 3, 15));
        VoxelShape cage = Shapes.or(Block.box(2, 4, 4, 14, 13, 12), Block.box(1.5, 11, 3.5, 14.5, 13, 12.5), bracket);
        VoxelShape westBridge = Block.box(0, 4, 3.5, 2, 13, 12.5);
        VoxelShape eastBridge = Block.box(14, 4, 3.5, 16, 13, 12.5);
        // Inside corner (models/block/brazier/wall_corner_*.json): the 8 px junction with its back rim, the arm
        // forward, and on each side an arm to the next brazier or the rim of a closed end
        // Corners (models/block/brazier/wall_corner_*.json, wall_outer_*.json): the 8 px junction with its back rim,
        // the arm forward, and on each side an arm to the next brazier or the rim of a closed end. An inside
        // corner (front 4) has the bracket; an outside one (8) is drawn facing its back and has none.
        VoxelShape junction = Shapes.or(Block.box(4, 4, 4, 12, 13, 12), Block.box(4, 11, 12, 12, 13, 12.5),
                Block.box(3.5, 4, 0, 12.5, 13, 4));
        VoxelShape westArm = Block.box(0, 4, 3.5, 4, 13, 12.5);
        VoxelShape westEnd = Block.box(3.5, 11, 4, 4, 13, 12.5);
        VoxelShape eastArm = Block.box(12, 4, 3.5, 16, 13, 12.5);
        VoxelShape eastEnd = Block.box(12, 11, 4, 12.5, 13, 12.5);
        Map<Direction, VoxelShape[]> shapes = new HashMap<>();
        for (int joined = 0; joined < 12; joined++) {
            VoxelShape north;
            if ((joined & 12) == 0) {
                north = Shapes.or(cage, (joined & 1) != 0 ? westBridge : Shapes.empty(), (joined & 2) != 0 ? eastBridge : Shapes.empty());
            } else {
                north = Shapes.or(junction, (joined & 1) != 0 ? westArm : westEnd, (joined & 2) != 0 ? eastArm : eastEnd,
                        (joined & 4) != 0 ? bracket : Shapes.empty());
            }
            Map<Direction, VoxelShape> turned = rotateHorizontal(north.optimize());
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                shapes.computeIfAbsent(facing, f -> new VoxelShape[12])[joined] = turned.get(facing);
            }
        }
        return shapes;
    }

    /**
     * The wall cage for its facing, stretched over the sides that join the next wall brazier; joined on its
     * front, the inside-corner cage instead, and joined only on its back, the outside-corner cage, drawn facing
     * its back as its model is.
     */
    private static VoxelShape wallShape(BlockState state) {
        Direction facing = state.getValue(FACING);
        boolean front = state.getValue(getConnectionProperty(facing));
        boolean outside = !front && state.getValue(getConnectionProperty(facing.getOpposite()));
        Direction drawn = outside ? facing.getOpposite() : facing;
        int joined = front ? 4 : outside ? 8 : 0;
        if (state.getValue(getConnectionProperty(drawnSide(Direction.WEST, drawn)))) {
            joined |= 1;
        }
        if (state.getValue(getConnectionProperty(drawnSide(Direction.EAST, drawn)))) {
            joined |= 2;
        }
        return WALL_SHAPES.get(drawn)[joined];
    }

    /** A side of the wall model as drawn facing north, once the model is turned to face {@code facing}. */
    private static Direction drawnSide(Direction side, Direction facing) {
        Direction result = side;
        for (Direction step = Direction.NORTH; step != facing; step = step.getClockWise()) {
            result = result.getClockWise();
        }
        return result;
    }

    private static boolean connected(int mask, Direction side) {
        return (mask & (1 << side.get2DDataValue())) != 0;
    }

    /**
     * A shape drawn facing north, turned to face each horizontal direction: each step clockwise, seen from
     * above, moves what was on the north side to the east side. Minecraft 1.21.1 has no helper for this.
     */
    private static Map<Direction, VoxelShape> rotateHorizontal(VoxelShape north) {
        Map<Direction, VoxelShape> turned = new EnumMap<>(Direction.class);
        VoxelShape shape = north;
        for (Direction facing : new Direction[] {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST}) {
            turned.put(facing, shape);
            VoxelShape[] next = {Shapes.empty()};
            shape.forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) ->
                    next[0] = Shapes.or(next[0], Shapes.box(1 - maxZ, minY, minX, 1 - minZ, maxY, maxX)));
            shape = next[0].optimize();
        }
        return turned;
    }

    /** The floor cage, stretched over each connected side, as the model's bridges are. */
    private static VoxelShape floorShape(BlockState state) {
        int mask = 0;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (state.getValue(getConnectionProperty(side))) {
                mask |= 1 << side.get2DDataValue();
            }
        }
        return FLOOR_SHAPES.get(mask);
    }

    protected static @Nullable BooleanProperty getConnectionProperty(Direction direction) {
        return switch (direction) {
            case NORTH -> NORTH_CONNECTED;
            case SOUTH -> SOUTH_CONNECTED;
            case EAST -> EAST_CONNECTED;
            case WEST -> WEST_CONNECTED;
            default -> null;
        };
    }

    /**
     * Fire pits join braziers placed the same way: floor beside floor, or wall beside wall on the same
     * wall. Hanging braziers never connect (PRD: Placement).
     *
     * <p>Wall runs also turn corners (owner, 2026-10-25). Inside: a wall brazier joins one in front of it on
     * the other wall, and is then the corner piece. Outside: a brazier in the block beside a wall block's
     * edge, in the run on one face, joins behind it the run on the block's next face (see
     * {@link #outsideCorner}). Along its sides a wall brazier joins the next brazier of its run, or a corner
     * piece whose front or back points at it.
     */
    protected static boolean canConnect(LevelReader level, BlockPos pos, BlockState state, Direction direction) {
        BlockState neighborState = level.getBlockState(pos.relative(direction));
        BrazierPlacement placement = placementOf(state);
        if (!(neighborState.getBlock() instanceof BrazierBlock)) {
            return false;
        }
        if (placement == BrazierPlacement.CEILING || placementOf(neighborState) != placement) {
            return false;
        }
        if (placement == BrazierPlacement.FLOOR) {
            return true;
        }
        Direction facing = state.getValue(FACING);
        Direction neighborFacing = neighborState.getValue(FACING);
        if (direction == facing) {
            return neighborFacing.getAxis() != facing.getAxis();
        }
        if (direction == facing.getOpposite()) {
            return neighborFacing.getAxis() != facing.getAxis() && outsideCorner(level, pos, facing, neighborFacing);
        }
        if (neighborFacing == direction) {
            return outsideCorner(level, pos.relative(direction), neighborFacing, facing);
        }
        return neighborFacing == facing || neighborFacing == direction.getOpposite();
    }

    /**
     * Whether the wall brazier at {@code corner}, facing {@code facing} and backed by a wall brazier facing
     * {@code around}, is an outside corner piece. It turns round the wall block's edge only where both faces
     * have runs (owner, 2026-10-25): beside it toward that block is a brazier of its own run, and on its other
     * side its run doesn't go on, which would make a T. Otherwise it stays straight, and the brazier behind
     * it stays apart.
     */
    private static boolean outsideCorner(LevelReader level, BlockPos corner, Direction facing, Direction around) {
        return inRun(level.getBlockState(corner.relative(around.getOpposite())), facing)
                && !inRun(level.getBlockState(corner.relative(around)), facing);
    }

    /** Whether {@code state} is a wall brazier facing {@code facing}, as each brazier of one straight run is. */
    private static boolean inRun(BlockState state, Direction facing) {
        return state.getBlock() instanceof BrazierBlock && placementOf(state) == BrazierPlacement.WALL
                && state.getValue(FACING) == facing;
    }

    /**
     * Past the end of its wall, a wall brazier hangs from its run, held by its neighbours (owner, 2026-10-25):
     * it stays while it joins a brazier beside it.
     */
    private static boolean heldByRun(BlockState state) {
        Direction facing = state.getValue(FACING);
        return state.getValue(getConnectionProperty(facing.getClockWise()))
                || state.getValue(getConnectionProperty(facing.getCounterClockWise()));
    }

    private BlockState calculateConnections(BlockState state, LevelReader level, BlockPos pos, BrazierPlacement placement) {
        // A hanging brazier never joins, and its block has no connection flags to set
        if (placement == BrazierPlacement.CEILING) {
            return state;
        }

        return state
                .setValue(NORTH_CONNECTED, canConnect(level, pos, state, Direction.NORTH))
                .setValue(SOUTH_CONNECTED, canConnect(level, pos, state, Direction.SOUTH))
                .setValue(EAST_CONNECTED, canConnect(level, pos, state, Direction.EAST))
                .setValue(WEST_CONNECTED, canConnect(level, pos, state, Direction.WEST));
    }
}
