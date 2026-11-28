package com.dai.mcbraziers.client;

import com.dai.mcbraziers.McBraziers;
import com.dai.mcbraziers.block.BrazierBlock;
import com.dai.mcbraziers.block.BrazierFire;
import com.dai.mcbraziers.block.BrazierVariant;
import com.dai.mcbraziers.block.ModBlocks;
import com.dai.mcbraziers.item.ModItems;
import com.dai.mcbraziers.particle.ModParticles;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.particle.FlameParticle;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RegisterSpriteSourceTypesEvent;

/**
 * The mod's entry point on a client, beside {@link McBraziers}: the game builds it only where there is a client,
 * and all of the mod's client registration happens here. Common code never names a class of this source set.
 *
 * <p>Render layers are not set here. On this version a model says how it is drawn ({@code render_type} in its
 * JSON), which slice 7 of the port adds to the models.
 */
@Mod(value = McBraziers.MOD_ID, dist = Dist.CLIENT)
public class McBraziersClient {

    public McBraziersClient(IEventBus modBus) {
        modBus.addListener(McBraziersClient::registerSpriteSourceTypes);
        modBus.addListener(McBraziersClient::registerBlockColors);
        modBus.addListener(McBraziersClient::registerItemColors);
        modBus.addListener(McBraziersClient::registerParticleProviders);
    }

    // Atlas sprites recoloured at load from the player's own vanilla textures (assets/minecraft/atlases)
    private static void registerSpriteSourceTypes(RegisterSpriteSourceTypesEvent event) {
        event.register(ResourceLocation.fromNamespaceAndPath(McBraziers.MOD_ID, "recolor"), RecoloredSprite.TYPE);
    }

    // Copper fire is vanilla's soul campfire flame, tinted (FireTint). Flame faces use tint index 0; the other
    // fires draw untinted.
    private static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tintIndex) -> tintIndex == 0 ? FireTint.of(state.getValue(BrazierBlock.FIRE)) : FireTint.NONE,
                ModBlocks.allBraziers().toArray(Block[]::new));
        event.register((state, level, pos, tintIndex) -> tintIndex == 0 ? FireTint.COPPER : FireTint.NONE,
                ModBlocks.COPPER_CAMPFIRE.get());
    }

    // The same tint on the flame of the 15 items that show copper fire: each brazier's copper-fire item and the
    // Copper Campfire. An item's fire is fixed, so its tint is too.
    private static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        List<ItemLike> copperFire = new ArrayList<>();
        for (BrazierVariant variant : BrazierVariant.ALL) {
            copperFire.add(ModItems.brazierItem(variant, BrazierFire.COPPER));
        }
        copperFire.add(ModItems.COPPER_CAMPFIRE);
        event.register((stack, tintIndex) -> tintIndex == 0 ? FireTint.COPPER : FireTint.NONE, copperFire.toArray(ItemLike[]::new));
    }

    // Amethyst fire's flame particle: vanilla's flame particle, drawn with the soul fire flame sprite recoloured
    // purple at load (particles/amethyst_fire_flame.json, atlases/particles.json)
    private static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.AMETHYST_FIRE_FLAME.get(), FlameParticle.Provider::new);
    }
}
