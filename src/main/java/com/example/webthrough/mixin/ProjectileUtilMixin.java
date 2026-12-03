package com.example.webthrough.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Predicate;

/**
 * Client-side only. The crosshair's entity raycast is skipped for the local player
 * while holding a cobweb, so right-click hits the block behind/inside the entity.
 * Cobweb movement physics are NOT touched.
 */
@Mixin(ProjectileUtil.class)
public class ProjectileUtilMixin {

    @Inject(
        method = "getEntityHitResult(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;D)Lnet/minecraft/world/phys/EntityHitResult;",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void webthrough$skipEntities(Entity shooter, Vec3 start, Vec3 end, AABB box,
                                                Predicate<Entity> filter, double dist,
                                                CallbackInfoReturnable<EntityHitResult> cir) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null
                && shooter == mc.player
                && (mc.player.getMainHandItem().is(Items.COBWEB) || mc.player.getOffhandItem().is(Items.COBWEB))
                && !mc.options.keyAttack.isDown()) { // hold left-click to still hit entities
            cir.setReturnValue(null);
        }
    }
}
