package com.minecrafttas.uuiddragonskip.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@Mixin(EndDragonFight.class)
public class MixinEndDragonFight {
    @Shadow private UUID dragonUUID;
    @Final @Shadow private ServerLevel level;

	@Inject(at = @At("TAIL"), method = "createNewDragon", cancellable = true)
	private void init(CallbackInfoReturnable<EnderDragon> cir) {
        level.getChunkAt(new BlockPos(0, 128, 0));
        EnderDragon enderDragon = EntityType.ENDER_DRAGON.create(level);

        UUID newUUID = Minecraft.getInstance().player.getUUID();
        dragonUUID = newUUID;
        enderDragon.setUUID(newUUID);

        enderDragon.getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
        enderDragon.moveTo(0.0, 128.0, 0.0, level.random.nextFloat() * 360.0f, 0.0f);
        level.addFreshEntity(enderDragon);
        dragonUUID = enderDragon.getUUID();

        cir.setReturnValue(enderDragon);
        cir.cancel();
	}
}