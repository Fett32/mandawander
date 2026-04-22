package me.fett.mandawander.mixin;

import com.cobblemon.mod.common.block.entity.PokemonPastureBlockEntity;
import com.cobblemon.mod.common.entity.ai.CobblemonRandomSurfacePos;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import me.fett.mandawander.MandaWander;
import me.fett.mandawander.config.MandaWanderConfig;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Ground/surface wander target picker.
 *
 * For tethered Pokemon, replaces the vanilla behavior (random pos around
 * the mob) with a random pos around the PASTURE. This anchors the mob's
 * wander to home so it oscillates around the pasture instead of drifting
 * farther with each step.
 *
 * For non-tethered Pokemon (and non-matching scope), we do nothing and
 * vanilla behavior stands.
 */
@Mixin(CobblemonRandomSurfacePos.Companion.class)
public abstract class CobblemonRandomSurfacePosMixin {

    @Inject(
        method = "getPos(Lnet/minecraft/entity/mob/PathAwareEntity;II)Lnet/minecraft/util/math/Vec3d;",
        at = @At("HEAD"),
        cancellable = true
    )
    private void mandawander$anchorToPasture(
        PathAwareEntity mob, int horiz, int vert,
        CallbackInfoReturnable<Vec3d> cir
    ) {
        if (!(mob instanceof PokemonEntity pokemon)) return;
        PokemonPastureBlockEntity.Tethering tethering = pokemon.getTethering();
        if (tethering == null) return;

        MandaWanderConfig cfg = MandaWanderConfig.get();
        if (!"tethered".equalsIgnoreCase(cfg.scope)
            && !"owned".equalsIgnoreCase(cfg.scope)
            && !"all".equalsIgnoreCase(cfg.scope)) {
            return;
        }
        // scope=owned is a superset of tethered here; both apply since tethering != null

        int r = Math.min(horiz, cfg.maxHorizontal);
        if (r <= 0) return;

        BlockPos pasture = tethering.getPasturePos();
        Random random = mob.getRandom();

        int ox = random.nextInt(r * 2 + 1) - r;
        int oz = random.nextInt(r * 2 + 1) - r;
        int x = pasture.getX() + ox;
        int z = pasture.getZ() + oz;
        int y = mob.getWorld().getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);

        Vec3d result = new Vec3d(x + 0.5, y, z + 0.5);

        if (cfg.debugLogging) {
            MandaWander.LOG.info(
                "anchored ground wander for {} to pasture {} -> {}",
                mob.getType().toString(), pasture, result
            );
        }

        cir.setReturnValue(result);
    }
}
