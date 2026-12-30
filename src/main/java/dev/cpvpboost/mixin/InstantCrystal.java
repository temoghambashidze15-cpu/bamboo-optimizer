package dev.cpvpboost.mixin;

import dev.cpvpboost.CpvpBoost;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerInteractionManager.class)
public class InstantCrystal {
    // Hide the crystal right after the hit is sent, without waiting for the server.
    @Inject(method = "attackEntity", at = @At("TAIL"))
    private void cpvp$remove(PlayerEntity player, Entity target, CallbackInfo ci) {
        // With Weakness a hit may not break the crystal, so leave it visible.
        if (CpvpBoost.level > 1 && target instanceof EndCrystalEntity
                && !player.hasStatusEffect(StatusEffects.WEAKNESS)) {
            target.discard();
        }
    }
}
