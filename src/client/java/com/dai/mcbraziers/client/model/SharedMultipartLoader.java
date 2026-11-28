package com.dai.mcbraziers.client.model;

import com.dai.mcbraziers.McBraziers;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.renderer.block.model.BlockModelDefinition;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.multipart.Selector;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import net.neoforged.neoforge.client.model.geometry.IGeometryLoader;
import net.neoforged.neoforge.client.model.geometry.IUnbakedGeometry;
import org.apache.commons.lang3.tuple.Pair;

/**
 * Model loader {@code mcbraziers:shared_multipart}: a block drawn from parts chosen by its state, exactly as a
 * blockstate file's {@code "multipart"} list draws it, but with one model for the whole block.
 *
 * <p>Why it exists. On this version the game gives every block state its own multipart model, each with its own
 * copy of the test for every part in the blockstate file. A floor-and-wall brazier has 6,144 states and 387 parts.
 * Loaded the game's way, the 14 of them took about 11.5 GiB and 110 seconds at every start (port plan, slice 7).
 * Through this loader a brazier's blockstate file names one model for all its states, and that model holds the
 * 387 tests once.
 *
 * <p>The model file carries the list unchanged, with the block whose properties the list tests:
 *
 * <pre>{@code
 * { "loader": "mcbraziers:shared_multipart", "block": "mcbraziers:iron_brazier", "multipart": [ ... ] }
 * }</pre>
 *
 * <p>The list is read by the game's own blockstate parser and drawn by the game's own multipart model
 * ({@link SharedMultipartModel}), so a part means here what it means in a blockstate file. The files are written
 * by {@code tools/models/models-to-1.21.1.mjs}.
 *
 * <p>One model for all states also means the game can no longer tell from the models which states look alike.
 * {@code McBraziersClient} tells it that none of a brazier's states do, so a change of state always redraws.
 */
public final class SharedMultipartLoader implements IGeometryLoader<SharedMultipartLoader.Geometry> {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(McBraziers.MOD_ID, "shared_multipart");
    public static final SharedMultipartLoader INSTANCE = new SharedMultipartLoader();

    private SharedMultipartLoader() {
    }

    @Override
    public Geometry read(JsonObject json, JsonDeserializationContext context) throws JsonParseException {
        ResourceLocation blockId = ResourceLocation.parse(GsonHelper.getAsString(json, "block"));
        Block block = BuiltInRegistries.BLOCK.getOptional(blockId)
                .orElseThrow(() -> new JsonParseException("Unknown block '" + blockId + "'"));

        // the game's parser reads a whole blockstate definition, so hand it one that holds only the list
        JsonObject definition = new JsonObject();
        definition.add("multipart", GsonHelper.getAsJsonArray(json, "multipart"));
        BlockModelDefinition.Context parser = new BlockModelDefinition.Context();
        parser.setDefinition(block.getStateDefinition());
        List<Selector> parts = BlockModelDefinition.fromJsonElement(parser, definition).getMultiPart().getSelectors();

        return new Geometry(block.getStateDefinition(), parts);
    }

    /** The list as read, before the game has made its part models. */
    public static final class Geometry implements IUnbakedGeometry<Geometry> {

        private final StateDefinition<Block, BlockState> states;
        private final List<Selector> parts;
        // The game asks once for every block state that uses the model; the answer is the same each time. Only
        // the one thread that loads models asks.
        private boolean parentsResolved;

        private Geometry(StateDefinition<Block, BlockState> states, List<Selector> parts) {
            this.states = states;
            this.parts = parts;
        }

        @Override
        public void resolveParents(Function<ResourceLocation, UnbakedModel> modelGetter, IGeometryBakingContext context) {
            if (parentsResolved) {
                return;
            }
            parentsResolved = true;
            for (Selector part : parts) {
                part.getVariant().resolveParents(modelGetter);
            }
        }

        @Override
        public BakedModel bake(IGeometryBakingContext context, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter,
                ModelState modelState, ItemOverrides overrides) {
            List<Pair<Predicate<BlockState>, BakedModel>> baked = new ArrayList<>(parts.size());
            for (Selector part : parts) {
                // a part carries its own rotation, as in a blockstate file; the game bakes each part model once
                BakedModel model = part.getVariant().bake(baker, spriteGetter, modelState);
                if (model != null) {
                    baked.add(Pair.of(part.getPredicate(states), model));
                }
            }
            if (baked.isEmpty()) {
                throw new IllegalStateException("A shared multipart model needs at least one part");
            }
            return new SharedMultipartModel(baked);
        }
    }
}
