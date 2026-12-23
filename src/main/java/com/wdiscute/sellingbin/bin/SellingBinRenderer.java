package com.wdiscute.sellingbin.bin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.wdiscute.sellingbin.SBConfig;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

public class SellingBinRenderer implements BlockEntityRenderer<SellingBinBlockEntity>
{
    private final ItemRenderer itemRenderer;

    public SellingBinRenderer(BlockEntityRendererProvider.Context context)
    {
        itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(SellingBinBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay)
    {
        if (!SBConfig.RENDER_ITEMS.get() || !be.isCenter()) return;

        List<ItemStack> stacks = new ArrayList<>(be.storage);
        stacks.add(be.getItem(SellingBinMenu.ITEM_SLOT));

        Direction facing = be.getBlockState().getValue(SellingBinBlock.FACING);
        Direction side = facing.getClockWise();
        RandomSource random = RandomSource.create(be.getBlockPos().asLong());
        int rendered = 0;

        for (ItemStack stack : stacks)
        {
            if (stack.isEmpty()) continue;

            //one more copy every 16 items, up to 4
            int copies = Math.min(4, 1 + (stack.getCount() - 1) / 16);
            for (int i = 0; i < copies && rendered < 40; i++)
            {
                //random spot inside the bin, along both blocks
                float along = 0.5f + (random.nextFloat() - 0.5f) * 1.3f;
                float across = (random.nextFloat() - 0.5f) * 0.36f;
                float yaw = random.nextFloat() * 360;

                //blocks sit higher than flat items
                float lift = itemRenderer.getModel(stack, be.getLevel(), null, 0).isGui3d() ? 0.22f : 0.13f;

                poseStack.pushPose();
                poseStack.translate(
                        0.5 + side.getStepX() * along + facing.getStepX() * across,
                        lift + rendered * 0.008,
                        0.5 + side.getStepZ() * along + facing.getStepZ() * across);
                poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
                poseStack.mulPose(Axis.XP.rotationDegrees(90));
                poseStack.scale(0.375f, 0.375f, 0.375f);
                itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight, packedOverlay, poseStack, buffer, be.getLevel(), rendered);
                poseStack.popPose();

                rendered++;
            }
        }

        //currency laying on the lid, on the back half of both blocks
        ItemStack currency = be.getItem(SellingBinMenu.RESULT_SLOT);
        if (currency.isEmpty()) return;

        int lightAbove = LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above());
        boolean block = itemRenderer.getModel(currency, be.getLevel(), null, 0).isGui3d();

        //one copy every 4 items, up to 16
        int copies = Math.min(16, (currency.getCount() + 3) / 4);

        //currency positions and rotations
        RandomSource currencyRandom = RandomSource.create(be.getBlockPos().asLong());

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
            itemRenderer.renderStatic(currency, ItemDisplayContext.FIXED, lightAbove, packedOverlay, poseStack, buffer, be.getLevel(), i);
            poseStack.popPose();
        }
    }

    @Override
    public AABB getRenderBoundingBox(SellingBinBlockEntity be)
    {
        return new AABB(be.getBlockPos()).inflate(1);
    }
}
