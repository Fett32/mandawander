package me.fett.mandawander.mixin;

import com.cobblemon.mod.common.block.entity.PokemonPastureBlockEntity;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import me.fett.mandawander.MandaWander;
import me.fett.mandawander.config.MandaWanderConfig;
import net.minecraft.entity.ai.FuzzyTargeting;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Vanilla FuzzyTargeting.find is the fallback target picker for "ordinary
 * walker" Pokemon (no water navigation, no walk-on-water/lava, no hover).
 * Natu, Pidgey line (pre-canFly), and many basic species route through
 * this path from WanderTaskConfig's fall-through branch.
 *
 * For tethered Pokemon, replace with a pos centered on the pasture.
 * Other vanilla entities (villagers, zombies, etc.) pass through untouched.
 */
@Mixin(FuzzyTargeting.class)
public abstract class FuzzyTargetingMixin {

    @Inject(
        method = "find(Lnet/minecraft/entity/mob/PathAwareEntity;II)Lnet/minecraft/util/math/Vec3d;",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void mandawander$anchorFuzzyToPasture(
        PathAwareEntity mob, int horiz, int vert,
        CallbackInfoReturnable<@Nullable Vec3d> cir
    ) {
        if (!(mob instanceof PokemonEntity pokemon)) return;
        PokemonPastureBlockEntity.Tethering tethering = pokemon.getTethering();
        if (tethering == null) return;

        MandaWanderConfig cfg = MandaWanderConfig.get();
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
                "anchored fuzzy wander for {} to pasture {} -> {}",
                mob.getType().toString(), pasture, result
            );
        }

        cir.setReturnValue(result);
    }
}
