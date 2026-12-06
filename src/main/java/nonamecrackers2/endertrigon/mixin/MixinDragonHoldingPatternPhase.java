/*
 * Copyright 2022 nonamecrackers2
 * Modified 2026 by lingmu for the Minecraft 26.1.2 Fabric unofficial port.

   Licensed under the Apache License, Version 2.0 (the "License");
   you may not use this file except in compliance with the License.
   You may obtain a copy of the License at

       http://www.apache.org/licenses/LICENSE-2.0

   Unless required by applicable law or agreed to in writing, software
   distributed under the License is distributed on an "AS IS" BASIS,
   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
   See the License for the specific language governing permissions and
   limitations under the License.
*/

package nonamecrackers2.endertrigon.mixin;

import net.fabricmc.loader.api.FabricLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonHoldingPatternPhase;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.DragonFireball;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.EndPodiumFeature;
import net.minecraft.world.phys.Vec3;
import nonamecrackers2.endertrigon.common.config.EnderTrigonConfig;
import nonamecrackers2.endertrigon.common.util.DragonStrafeExtension;

@Mixin(DragonHoldingPatternPhase.class)
public abstract class MixinDragonHoldingPatternPhase extends AbstractDragonPhaseInstance
{
	private MixinDragonHoldingPatternPhase(EnderDragon dragon)
	{
		super(dragon);
	}
	
	@Inject(
		method = "doServerTick",
		at = @At("TAIL")
	)
	public void doServerTickTail(net.minecraft.server.level.ServerLevel level, CallbackInfo ci)
	{
		if (this.dragon.getPhaseManager().getCurrentPhase() != this)
			return;

		int crystals = this.dragon.getDragonFight() == null ? 0 : this.dragon.getDragonFight().aliveCrystals();
		if (this.dragon.tickCount % 20 == 0 && this.dragon.getRandom().nextInt(crystals + 3) == 0)
		{
			BlockPos pos = this.dragon.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EndPodiumFeature.getLocation(this.dragon.getFightOrigin()));
			Player player = level.getNearestPlayer(getTargeting(), this.dragon, (double)pos.getX(), (double)pos.getY(), (double)pos.getZ());
			if (player != null && this.dragon.hasLineOfSight(player))
			{
				if (crystals == 0)
				{
					var phases = this.dragon.getPhaseManager();
					phases.setPhase(EnderDragonPhase.STRAFE_PLAYER);
					phases.getPhase(EnderDragonPhase.STRAFE_PLAYER).setTarget(player);
					return;
				}

				Vec3 view = this.dragon.getViewVector(1.0F);
				double x = this.dragon.head.getX() - view.x;
				double y = this.dragon.head.getY(0.5D) + 0.5D;
				double z = this.dragon.head.getZ() - view.z;
				double xDelta = player.getX() - x;
				double yDelta = player.getY(0.5D) - y;
				double zDelta = player.getZ() - z;
				if (!this.dragon.isSilent())
					this.dragon.level().levelEvent((Player)null, 1017, this.dragon.blockPosition(), 0);
				DragonFireball fireball = new DragonFireball(this.dragon.level(), this.dragon, new Vec3(xDelta, yDelta, zDelta));
				fireball.snapTo(x, y, z, 0.0F, 0.0F);
				this.dragon.level().addFreshEntity(fireball);
			}
		}
	}
	
	@Redirect(
		method = "findNewTarget",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I", ordinal = 0)
	)
	private int endertrigon$usePerchCounter(RandomSource random, int bound)
	{
		// The attack counter handles perching. Keep vanilla strafe selection and navigation running.
		return 1;
	}

	@Inject(
		method = "findNewTarget",
		at = @At("HEAD"),
		cancellable = true
	)
	public void findNewTargetHead(net.minecraft.server.level.ServerLevel level, CallbackInfo ci)
	{
		DragonStrafeExtension strafeExtension = (DragonStrafeExtension)this.dragon.getPhaseManager().getPhase(EnderDragonPhase.STRAFE_PLAYER);
		int times = strafeExtension.getTimesStrafing();
		int crystals = this.dragon.getDragonFight() == null ? 0 : this.dragon.getDragonFight().aliveCrystals();
		if (times >= EnderTrigonConfig.COMMON.attacksUntilPerch.get() + crystals)
		{
			// Savage stops its add spawns when the dragon enters the landing approach.
			boolean skipApproach = EnderTrigonConfig.COMMON.skipLandingPhase.get() && !FabricLoader.getInstance().isModLoaded("dragonfight");
			strafeExtension.setTimesStrafing(0);
			this.dragon.getPhaseManager().setPhase(skipApproach ? EnderDragonPhase.LANDING : EnderDragonPhase.LANDING_APPROACH);
			ci.cancel();
		}
	}
	
	@Accessor("NEW_TARGET_TARGETING")
	public static TargetingConditions getTargeting()
	{
		throw new AssertionError();
	}
}
