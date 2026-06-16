package com.pla.dailyboss_lycanitesmobs.mixins;

import com.lycanitesmobs.core.entity.base.BaseCreatureEntity;
import com.lycanitesmobs.core.entity.creature.aberration.EntityAsmodeus;
import com.lycanitesmobs.core.entity.creature.demon.EntityRahovart;
import com.lycanitesmobs.core.entity.creature.undead.EntityAmalgalich;
import com.pla.pladailyboss.entity.KeyEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Makes Lycanites Mobs' group bosses behave well when summoned by DailyBoss's
 * ritual stone (KeyEntity) instead of through their normal altar/arena spawn.
 *
 * Rahovart and Amalgalich snap their X/Z to an "arena center" every tick (they
 * are stationary pillar bosses); Asmodeus roams a 60-block arena-node grid built
 * from that center. We set the arena center explicitly here because the spawn
 * path used by KeyEntity (NBT load) skips the entities' onFirstSpawn self-assign.
 */
@Mixin(value = {KeyEntity.class}, remap = false)
public class KeyEntityMixin {

    @Inject(method = "processMob", at = @At("TAIL"))
    private void dailyboss_lycanitesmobs$addCompat(String spawnedMobId, Mob mob, ServerPlayer player, CallbackInfo ci) {
        KeyEntity self = (KeyEntity) (Object) this;
        if (!(self.level() instanceof ServerLevel)) return;

        // Stationary arena bosses: pin them to the ritual stone so they fight at
        // the altar (DailyBoss's 30-block leash then never has to trigger).
        if (mob instanceof EntityRahovart || mob instanceof EntityAmalgalich) {
            ((BaseCreatureEntity) mob).setArenaCenter(self.blockPosition());
        }
        // Asmodeus normally roams a 60-block arena-node grid, which fights the
        // 30-block leash. Clear its arena center so it free-roams and the leash
        // governs containment instead.
        if (mob instanceof EntityAsmodeus) {
            ((BaseCreatureEntity) mob).setArenaCenter(null);
        }

        if (mob instanceof BaseCreatureEntity boss) {
            boss.setPersistenceRequired();           // belt-and-suspenders no-despawn
            boss.setHealth(boss.getMaxHealth());      // start the fight at full health
        }
    }
}
