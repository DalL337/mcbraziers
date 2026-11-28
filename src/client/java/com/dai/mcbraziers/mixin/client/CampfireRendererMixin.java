package com.dai.mcbraziers.mixin.client;

import com.dai.mcbraziers.block.BrazierBlock;
import com.dai.mcbraziers.block.FoodLayout;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.blockentity.CampfireRenderer;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Braziers use vanilla's campfire block entity, so vanilla's campfire renderer draws their food. This lays
 * it out on the brazier's grate ({@link BrazierBlock#foodLayout}); campfires keep vanilla's layout.
 */
@Mixin(CampfireRenderer.class)
abstract class CampfireRendererMixin {

    private static final String RENDER = "render(Lnet/minecraft/world/level/block/entity/CampfireBlockEntity;F"
            + "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V";
    private static final String TRANSLATE = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V";
    private static final String SCALE = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V";

    /** The first translate moves to the middle of the food, at its height. */
    @WrapOperation(method = RENDER, at = @At(value = "INVOKE", target = TRANSLATE, ordinal = 0))
    private void mcbraziers$placeFood(PoseStack poseStack, float x, float y, float z, Operation<Void> original,
            @Local(argsOnly = true) CampfireBlockEntity campfire) {
        FoodLayout food = mcbraziers$foodLayout(campfire);
        original.call(poseStack, food.centerX(), food.height(), food.centerZ());
    }

    /** The second moves each item out from the middle, by the same amount on both axes. */
    @WrapOperation(method = RENDER, at = @At(value = "INVOKE", target = TRANSLATE, ordinal = 1))
    private void mcbraziers$spaceFood(PoseStack poseStack, float x, float y, float z, Operation<Void> original,
            @Local(argsOnly = true) CampfireBlockEntity campfire) {
        float spacing = mcbraziers$foodLayout(campfire).spacing();
        original.call(poseStack, -spacing, -spacing, z);
    }

    @WrapOperation(method = RENDER, at = @At(value = "INVOKE", target = SCALE, ordinal = 0))
    private void mcbraziers$sizeFood(PoseStack poseStack, float x, float y, float z, Operation<Void> original,
            @Local(argsOnly = true) CampfireBlockEntity campfire) {
        float scale = mcbraziers$foodLayout(campfire).scale();
        original.call(poseStack, scale, scale, scale);
    }

    // On this version the renderer is handed the block entity itself, so the layout is read from its block
    @Unique
    private static FoodLayout mcbraziers$foodLayout(CampfireBlockEntity campfire) {
        BlockState block = campfire.getBlockState();
        return block.getBlock() instanceof BrazierBlock ? BrazierBlock.foodLayout(block) : FoodLayout.CAMPFIRE;
    }
}
