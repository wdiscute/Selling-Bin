package com.wdiscute.sellingbin.bin;

import com.wdiscute.sellingbin.registry.SBBlockEntities;
import com.wdiscute.sellingbin.registry.SBBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
import net.nikdo53.tinymultiblocklib.block.AbstractMultiBlock;
import net.nikdo53.tinymultiblocklib.block.IMultiBlock;
import net.nikdo53.tinymultiblocklib.block.IPreviewableMultiblock;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SellingBinBlock extends AbstractMultiBlock implements IPreviewableMultiblock, WorldlyContainerHolder
{

    public SellingBinBlock(BlockBehaviour.Properties properties)
    {
        super(properties
                .noOcclusion()
                .destroyTime(2)
        );
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType)
    {
        if (!state.getValue(AbstractMultiBlock.CENTER)) return null;
        return level.isClientSide() ? null : (level0, pos0, state0, blockEntity) ->
        {
            if(blockEntity instanceof SellingBinBlockEntity sellingBinBlockEntity)
                sellingBinBlockEntity.tick();
        };
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player)
    {
        dropBin(level, pos);
        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void onBlockExploded(BlockState state, Level level, BlockPos pos, Explosion explosion)
    {
        dropBin(level, pos);
        super.onBlockExploded(state, level, pos, explosion);
    }

    //drops the bin with its stored value, storage and items, once per bin
    private void dropBin(Level level, BlockPos pos)
    {
        if (level.isClientSide) return;

        if (level.getBlockEntity(pos) instanceof SellingBinBlockEntity part && level.getBlockEntity(part.getCenter()) instanceof SellingBinBlockEntity centerBin && centerBin.isCenter())
        {
            ItemStack itemstack = new ItemStack(SBBlocks.SELLING_BIN.asItem());
            CompoundTag tag = new CompoundTag();
            centerBin.saveItemData(tag);
            BlockItem.setBlockEntityData(itemstack, SBBlockEntities.SELLING_BIN.get(), tag);
            if (centerBin.name != null) itemstack.setHoverName(centerBin.name);

            ItemEntity itementity = new ItemEntity(level, (double) pos.getX() + (double) 0.5F, (double) pos.getY() + (double) 0.5F, (double) pos.getZ() + (double) 0.5F, itemstack);
            itementity.setDefaultPickUpDelay();
            level.addFreshEntity(itementity);
        }
    }

    @Override
    public float getShadeBrightness(BlockState p_308911_, BlockGetter p_308952_, BlockPos p_308918_)
    {
        return 1.0F;
    }

    @Override
    public boolean propagatesSkylightDown(BlockState p_309084_, BlockGetter p_309133_, BlockPos p_309097_)
    {
        return true;
    }

    @Override
    public List<BlockPos> makeFullBlockShape(Level level, BlockPos center, BlockState blockState, @Nullable BlockEntity blockEntity, @Nullable Direction direction)
    {
        assert direction != null;
        return List.of(center, center.relative(direction.getClockWise()));
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context)
    {
        return super.getStateForPlacement(context);
    }

    @Override
    public RenderShape getMultiblockRenderShape(BlockState state, boolean c)
    {
        return RenderShape.MODEL;
    }

    @Override
    public @Nullable DirectionProperty getDirectionProperty()
    {
        return FACING;
    }

    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        super.createBlockStateDefinition(builder);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack)
    {
        super.setPlacedBy(level, pos, state, placer, stack);

        if (stack.hasCustomHoverName() && level.getBlockEntity(IMultiBlock.getCenter(level, pos)) instanceof SellingBinBlockEntity sbbe)
            sbbe.name = stack.getHoverName();

        if (placer instanceof Player player && level.getBlockEntity(IMultiBlock.getCenter(level, pos)) instanceof SellingBinBlockEntity sbbe)
        {
            sbbe.owner = player.getUUID();
            sbbe.lastSellDay = sbbe.currentDay();
            sbbe.refreshOwnerProcessors();
            sbbe.updateToClient();
        }
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult)
    {
        BlockPos center = IMultiBlock.getCenter(level, pos);
        if (level.getBlockEntity(center) instanceof SellingBinBlockEntity sbbe && player instanceof ServerPlayer serverPlayer)
        {
            NetworkHooks.openScreen(serverPlayer, sbbe, center);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public @Nullable SellingBinBlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState)
    {
        return SBBlockEntities.SELLING_BIN.get().create(blockPos, blockState);
    }

    @Override
    public boolean hasCustomBE()
    {
        return true;
    }

    @Override
    public WorldlyContainer getContainer(BlockState blockState, LevelAccessor levelAccessor, BlockPos blockPos)
    {
        if (blockState.getValue(AbstractMultiBlock.CENTER))
            if (levelAccessor.getBlockEntity(blockPos) instanceof SellingBinBlockEntity sbbe) return sbbe;

        if (levelAccessor.getBlockEntity(blockPos) instanceof SellingBinBlockEntity notCenter)
        {
            if (levelAccessor.getBlockEntity(blockPos.offset(notCenter.getOffset().multiply(-1))) instanceof SellingBinBlockEntity center)
            {
                return center;
            }
        }
        return null;
    }
}
