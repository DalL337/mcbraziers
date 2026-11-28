package com.dai.mcbraziers.client;

import com.dai.mcbraziers.McBraziers;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSourceType;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceMetadata;
import org.jetbrains.annotations.Nullable;

/**
 * An atlas sprite source that recolours one of the game's own textures while the atlas loads, keeping its
 * animation. The mod ships only the colour ramp, never the image: the texture comes from the player's own
 * game files. Each pixel's brightness, scaled over the texture's darkest to brightest pixel, picks a colour
 * from the ramp, which runs dark to bright ({@link RecolourRamp}).
 *
 * <p>Vanilla's {@code paletted_permutations} source recolours too, but builds a single-frame sprite, which
 * would flatten an animation strip.
 */
public record RecoloredSprite(ResourceLocation source, ResourceLocation sprite, List<String> ramp) implements SpriteSource {

    public static final MapCodec<RecoloredSprite> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("source").forGetter(RecoloredSprite::source),
            ResourceLocation.CODEC.fieldOf("sprite").forGetter(RecoloredSprite::sprite),
            Codec.STRING.listOf(2, Integer.MAX_VALUE).fieldOf("ramp").forGetter(RecoloredSprite::ramp)
    ).apply(instance, RecoloredSprite::new));

    /** The type an atlas file names as {@code mcbraziers:recolor}; McBraziersClient registers it under that id. */
    public static final SpriteSourceType TYPE = new SpriteSourceType(MAP_CODEC);

    @Override
    public void run(ResourceManager resourceManager, SpriteSource.Output output) {
        ResourceLocation file = TEXTURE_ID_CONVERTER.idToFile(this.source);
        Optional<Resource> resource = resourceManager.getResource(file);
        if (resource.isEmpty()) {
            McBraziers.LOGGER.warn("Missing texture to recolour: {}", file);
            return;
        }
        output.add(this.sprite, loader -> this.load(resource.get()));
    }

    private @Nullable SpriteContents load(Resource resource) {
        long start = System.nanoTime();
        try {
            // The source texture's own metadata goes to the new sprite, which is what keeps its animation
            ResourceMetadata metadata = resource.metadata();
            NativeImage recoloured;
            try (InputStream in = resource.open(); NativeImage original = NativeImage.read(in)) {
                recoloured = original.mappedCopy(RecolourRamp.over(original.getPixelsRGBA(), this.ramp));
            }
            FrameSize frameSize = metadata.getSection(AnimationMetadataSection.SERIALIZER).orElse(AnimationMetadataSection.EMPTY)
                    .calculateFrameSize(recoloured.getWidth(), recoloured.getHeight());
            McBraziers.LOGGER.debug("Recoloured {} into {} in {} ms", this.source, this.sprite,
                    String.format("%.2f", (System.nanoTime() - start) / 1e6));
            return new SpriteContents(this.sprite, frameSize, recoloured, metadata);
        } catch (IOException | IllegalArgumentException e) {
            McBraziers.LOGGER.error("Couldn't recolour {}", this.source, e);
            return null;
        }
    }

    @Override
    public SpriteSourceType type() {
        return TYPE;
    }
}
