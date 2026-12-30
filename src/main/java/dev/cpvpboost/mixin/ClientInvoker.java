package dev.cpvpboost.mixin;

import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(MinecraftClient.class)
public interface ClientInvoker {
    @Invoker("doItemUse") void cpvp$use();
    @Invoker("doAttack") boolean cpvp$attack();
    @Accessor("itemUseCooldown") void cpvp$setUseCooldown(int ticks);
}
