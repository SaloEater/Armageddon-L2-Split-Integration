package com.author.blank_mixin_mod.mixin;

import dev.xkmc.l2hostility.content.traits.highlevel.SplitTrait;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SplitTrait.class)
public class MixinSplitTrait {

    @Unique
    private static final ThreadLocal<Boolean> splitMainNext = ThreadLocal.withInitial(() -> false);

    // Reset before onDeath so the first add() call is always "main".
    @Inject(method = "onDeath", at = @At("HEAD"), remap = false)
    private void initSplitMain(int lv, LivingEntity entity, LivingDeathEvent event, CallbackInfo ci) {
        splitMainNext.set(true);
    }

    // Redirect addFreshEntity (m_7967_) inside add(): first call → split_main, second → split_done.
    @Redirect(
        method = "add",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;m_7967_(Lnet/minecraft/world/entity/Entity;)Z"),
        remap = false
    )
    private boolean tagAndAdd(Level level, Entity entity) {
        boolean result = level.addFreshEntity(entity);
        if (splitMainNext.get()) {
            entity.addTag("l2hostility:split_main");
            splitMainNext.set(false);
        } else {
            entity.addTag("l2hostility:split_done");
        }
        return result;
    }
}
