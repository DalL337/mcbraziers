package com.dai.mcbraziers.client.model;

import java.util.BitSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.MultiPartBakedModel;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.Nullable;

/**
 * The game's multipart model, used once for all of a block's states instead of once for each state
 * ({@link SharedMultipartLoader}). Everything it draws comes from {@link MultiPartBakedModel}; only the record of
 * which parts a state shows is its own.
 *
 * <p>The game's record is a plain hash map. That is safe there because each model answers for one state. This
 * model answers for thousands, asked from several chunk-building threads at once, so its record is a concurrent
 * map. A state's entry is made the first time the state is drawn and never changes afterwards.
 */
final class SharedMultipartModel extends MultiPartBakedModel {

    private final List<Predicate<BlockState>> conditions;
    private final Map<BlockState, BitSet> shownParts = new ConcurrentHashMap<>();

    SharedMultipartModel(List<Pair<Predicate<BlockState>, BakedModel>> parts) {
        super(parts);
        this.conditions = parts.stream().map(Pair::getLeft).toList();
    }

    @Override
    public BitSet getSelectors(@Nullable BlockState state) {
        if (state == null) {
            return new BitSet();
        }
        return shownParts.computeIfAbsent(state, this::partsShownBy);
    }

    private BitSet partsShownBy(BlockState state) {
        BitSet shown = new BitSet(conditions.size());
        for (int part = 0; part < conditions.size(); part++) {
            if (conditions.get(part).test(state)) {
                shown.set(part);
            }
        }
        return shown;
    }
}
