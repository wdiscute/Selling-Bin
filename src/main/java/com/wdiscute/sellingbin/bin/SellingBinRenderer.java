package com.wdiscute.sellingbin.bin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.wdiscute.sellingbin.SBConfig;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class SellingBinRenderer implements BlockEntityRenderer<SellingBinBlockEntity, SellingBinRenderer.State>
{
    private final ItemModelResolver itemModelResolver;

    public SellingBinRenderer(BlockEntityRendererProvider.Context context)
    {
        itemModelResolver = context.itemModelResolver();
    }

    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(SellingBinBlockEntity be, State state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress)
    {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
        state.items = new ArrayList<>();
        state.currency = new ItemStackRenderState();
        state.currencyCount = 0;

        if (!SBConfig.RENDER_ITEMS.get() || !be.isCenter()) return;

        state.facing = be.getBlockState().getValue(SellingBinBlock.FACING);
        state.lightAbove = LevelRenderer.getLightCoords(be.getLevel(), be.getBlockPos().above());

        List<ItemStack> stacks = new ArrayList<>(be.storage);
        stacks.add(be.getItem(SellingBinMenu.ITEM_SLOT));

        for (ItemStack stack : stacks)
        {
            if (stack.isEmpty()) continue;

            ItemStackRenderState item = new ItemStackRenderState();
            itemModelResolver.updateForTopItem(item, stack, ItemDisplayContext.FIXED, be.getLevel(), null, 0);

            //one more copy every 16 items, up to 4, 40 in total
            int copies = Math.min(4, 1 + (stack.getCount() - 1) / 16);
            for (int i = 0; i < copies && state.items.size() < 40; i++)
                state.items.add(item);
        }

        //currency
        ItemStack currency = be.getItem(SellingBinMenu.RESULT_SLOT);
        itemModelResolver.updateForTopItem(state.currency, currency, ItemDisplayContext.FIXED, be.getLevel(), null, 0);
        state.currencyCount = currency.getCount();
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera)
    {
        Direction facing = state.facing;
        Direction side = facing.getClockWise();
        RandomSource random = RandomSource.create(state.blockPos.asLong());

        for (int i = 0; i < state.items.size(); i++)
        {
            ItemStackRenderState item = state.items.get(i);

            //random spot inside the bin, along both blocks
            float along = 0.5f + (random.nextFloat() - 0.5f) * 1.3f;
            float across = (random.nextFloat() - 0.5f) * 0.36f;
            float yaw = random.nextFloat() * 360;

            //blocks sit higher than flat items
            float lift = item.usesBlockLight() ? 0.22f : 0.13f;

            poseStack.pushPose();
            poseStack.translate(
                    0.5 + side.getStepX() * along + facing.getStepX() * across,
                    lift + i * 0.008,
                    0.5 + side.getStepZ() * along + facing.getStepZ() * across);
            poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
            poseStack.mulPose(Axis.XP.rotationDegrees(90));
            poseStack.scale(0.375f, 0.375f, 0.375f);
            item.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }

        //currency laying on the lid, on the back half of both blocks
        if (state.currency.isEmpty()) return;

        boolean block = state.currency.usesBlockLight();

        //one copy every 4 items, up to 16
        int copies = Math.min(16, (state.currencyCount + 3) / 4);

        //currency positions and rotations
        RandomSource currencyRandom = RandomSource.create(state.blockPos.asLong());

        for (int i = 0; i < copies; i++)
        {
            //random spot on the lid, along both blocks
            float along = 0.5f + (currencyRandom.nextFloat() - 0.5f) * 1.6f;
            float across = 0.15f + currencyRandom.nextFloat() * 0.17f;
            float yaw = currencyRandom.nextFloat() * 360;

            poseStack.pushPose();
            poseStack.translate(
                    0.5 + side.getStepX() * along + facing.getStepX() * across,
                    (block ? 1.09 : 1.042) + i * 0.003,
                    0.5 + side.getStepZ() * along + facing.getStepZ() * across);
            poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
            poseStack.mulPose(Axis.XP.rotationDegrees(90));
            poseStack.scale(0.3f, 0.3f, 0.3f);
            state.currency.submit(poseStack, submitNodeCollector, state.lightAbove, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }
    }

    @Override
    public AABB getRenderBoundingBox(SellingBinBlockEntity be)
    {
        return new AABB(be.getBlockPos()).inflate(1);
    }

    public static class State extends BlockEntityRenderState
    {
        public List<ItemStackRenderState> items = new ArrayList<>();
        public ItemStackRenderState currency = new ItemStackRenderState();
        public int currencyCount;
        public Direction facing = Direction.NORTH;
        public int lightAbove;
    }
}
