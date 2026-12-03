package com.example.webthrough.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Predicate;

/**
 * Client-side only. While holding a cobweb, the crosshair ignores entities so
 * right-click lands on the block behind/inside them. Cobweb movement physics
 * (Blocks.COBWEB / makeStuckInBlock) are NOT touched.
 */
@Mixin(GameRenderer.class)
public class GameRendererMixin {

    @WrapOperation(
        method = "pick(F)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/projectile/ProjectileUtil;getEntityHitResult(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;D)Lnet/minecraft/world/phys/EntityHitResult;"
        )
    )
    private EntityHitResult webthrough$skipEntities(Entity shooter, Vec3 start, Vec3 end, AABB box,
                                                    Predicate<Entity> filter, double dist,
                                                    Operation<EntityHitResult> original) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null
                && (mc.player.getMainHandItem().is(Items.COBWEB) || mc.player.getOffhandItem().is(Items.COBWEB))
                && !mc.options.keyAttack.isDown()) { // hold left-click to still hit entities
            return null;
        }
        return original.call(shooter, start, end, box, filter, dist);
    }
}
