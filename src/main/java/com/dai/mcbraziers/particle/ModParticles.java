package com.dai.mcbraziers.particle;

import com.dai.mcbraziers.McBraziers;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModParticles {

    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, McBraziers.MOD_ID);

    /**
     * Amethyst fire's flame on wall and hanging braziers. Vanilla has no purple flame, so the client draws
     * vanilla's soul fire flame sprite recoloured purple while it loads (PRD License addendum).
     */
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> AMETHYST_FIRE_FLAME =
            PARTICLES.register("amethyst_fire_flame", () -> new SimpleParticleType(false));
}
