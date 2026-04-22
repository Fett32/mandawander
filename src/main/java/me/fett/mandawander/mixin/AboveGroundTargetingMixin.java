package me.fett.mandawander.mixin;

import com.cobblemon.mod.common.block.entity.PokemonPastureBlockEntity;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import me.fett.mandawander.MandaWander;
import me.fett.mandawander.config.MandaWanderConfig;
import net.minecraft.entity.ai.AboveGroundTargeting;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Aerial wander target picker for flying Pokemon.
 *
 * Cobblemon's ChooseFlightWanderTargetTask calls AboveGroundTargeting.find
 * to pick a random point in the air. Default behavior anchors to the mob
 * position; for tethered Pokemon we anchor to the pasture so they stay
 * near home. Vertical range is kept generous so flying mons can still
 * reach tall structures (e.g. apricorn trees).
 */
@Mixin(AboveGroundTargeting.class)
public abstract class AboveGroundTargetingMixin {

    @Inject(
        method = "find(Lnet/minecraft/entity/mob/PathAwareEntity;IIDDFII)Lnet/minecraft/util/math/Vec3d;",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void mandawander$anchorFlightToPasture(
        PathAwareEntity mob, int horizRange, int vertRange,
        double yFactor, double xzFactor, float angle, int yMin, int yMax,
        CallbackInfoReturnable<@Nullable Vec3d> cir
    ) {
        if (!(mob instanceof PokemonEntity pokemon)) return;
        PokemonPastureBlockEntity.Tethering tethering = pokemon.getTethering();
        if (tethering == null) return;

        MandaWanderConfig cfg = MandaWanderConfig.get();
        int r = Math.min(horizRange, cfg.maxHorizontal);
        int vr = Math.min(vertRange, cfg.maxVertical);
        if (r <= 0) return;

        BlockPos pasture = tethering.getPasturePos();
        Random random = mob.getRandom();

        double ox = (random.nextDouble() * 2.0 - 1.0) * r;
        double oz = (random.nextDouble() * 2.0 - 1.0) * r;
        double oy = (random.nextDouble() * 2.0 - 1.0) * vr;

        Vec3d result = new Vec3d(
            pasture.getX() + 0.5 + ox,
            pasture.getY() + 0.5 + oy,
            pasture.getZ() + 0.5 + oz
        );

        if (cfg.debugLogging) {
            MandaWander.LOG.info(
                "anchored flight wander for {} to pasture {} -> {}",
                mob.getType().toString(), pasture, result
            );
        }

        cir.setReturnValue(result);
    }
}
