package net.mcreator.lemopemod.procedures;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.world.IWorld;
import net.minecraft.world.GameType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.network.play.NetworkPlayerInfo;
import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.block.Blocks;

import net.mcreator.lemopemod.block.ProtectStoneBlockBlock;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class ProtectStoneLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBlocProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER
						.warn("Failed to load dependency world for procedure ProtectStoneLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBloc!");
			return;
		}
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER
						.warn("Failed to load dependency entity for procedure ProtectStoneLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBloc!");
			return;
		}
		if (dependencies.get("itemstack") == null) {
			if (!dependencies.containsKey("itemstack"))
				Lemopemodv2Mod.LOGGER.warn(
						"Failed to load dependency itemstack for procedure ProtectStoneLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBloc!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		Entity entity = (Entity) dependencies.get("entity");
		ItemStack itemstack = (ItemStack) dependencies.get("itemstack");
		world.setBlockState(new BlockPos(entity.getPosX() + 0, entity.getPosY() - 1, entity.getPosZ() + 0),
				ProtectStoneBlockBlock.block.getDefaultState(), 3);
		world.setBlockState(new BlockPos(entity.getPosX() + 0, entity.getPosY() + 2, entity.getPosZ() + 0),
				ProtectStoneBlockBlock.block.getDefaultState(), 3);
		world.setBlockState(new BlockPos(entity.getPosX() + 0, entity.getPosY() + 0, entity.getPosZ() + 1),
				ProtectStoneBlockBlock.block.getDefaultState(), 3);
		world.setBlockState(new BlockPos(entity.getPosX() + 0, entity.getPosY() + 0, entity.getPosZ() - 1),
				ProtectStoneBlockBlock.block.getDefaultState(), 3);
		world.setBlockState(new BlockPos(entity.getPosX() + 0, entity.getPosY() + 1, entity.getPosZ() + 1),
				ProtectStoneBlockBlock.block.getDefaultState(), 3);
		world.setBlockState(new BlockPos(entity.getPosX() + 0, entity.getPosY() + 1, entity.getPosZ() - 1),
				ProtectStoneBlockBlock.block.getDefaultState(), 3);
		world.setBlockState(new BlockPos(entity.getPosX() + 1, entity.getPosY() + 1, entity.getPosZ() + 0),
				ProtectStoneBlockBlock.block.getDefaultState(), 3);
		world.setBlockState(new BlockPos(entity.getPosX() - 1, entity.getPosY() + 1, entity.getPosZ() - 0),
				ProtectStoneBlockBlock.block.getDefaultState(), 3);
		world.setBlockState(new BlockPos(entity.getPosX() + 1, entity.getPosY() + 0, entity.getPosZ() + 0),
				ProtectStoneBlockBlock.block.getDefaultState(), 3);
		world.setBlockState(new BlockPos(entity.getPosX() - 1, entity.getPosY() + 0, entity.getPosZ() - 0),
				ProtectStoneBlockBlock.block.getDefaultState(), 3);
		new Object() {
			private int ticks = 0;
			private float waitTicks;
			private IWorld world;

			public void start(IWorld world, int waitTicks) {
				this.waitTicks = waitTicks;
				MinecraftForge.EVENT_BUS.register(this);
				this.world = world;
			}

			@SubscribeEvent
			public void tick(TickEvent.ServerTickEvent event) {
				if (event.phase == TickEvent.Phase.END) {
					this.ticks += 1;
					if (this.ticks >= this.waitTicks)
						run();
				}
			}

			private void run() {
				world.setBlockState(new BlockPos(entity.getPosX() - 0, entity.getPosY() - 1, entity.getPosZ() - 0), Blocks.STONE.getDefaultState(),
						3);
				world.setBlockState(new BlockPos(entity.getPosX() - 0, entity.getPosY() - 2, entity.getPosZ() - 0), Blocks.STONE.getDefaultState(),
						3);
				MinecraftForge.EVENT_BUS.unregister(this);
			}
		}.start(world, (int) (80 * 3));
		if (!(new Object() {
			public boolean checkGamemode(Entity _ent) {
				if (_ent instanceof ServerPlayerEntity) {
					return ((ServerPlayerEntity) _ent).interactionManager.getGameType() == GameType.CREATIVE;
				} else if (_ent instanceof PlayerEntity && _ent.world.isRemote()) {
					NetworkPlayerInfo _npi = Minecraft.getInstance().getConnection()
							.getPlayerInfo(((AbstractClientPlayerEntity) _ent).getGameProfile().getId());
					return _npi != null && _npi.getGameType() == GameType.CREATIVE;
				}
				return false;
			}
		}.checkGamemode(entity))) {
			if (entity instanceof PlayerEntity)
				((PlayerEntity) entity).getCooldownTracker().setCooldown(itemstack.getItem(), (int) 2400);
		} else {
			if (entity instanceof PlayerEntity)
				((PlayerEntity) entity).getCooldownTracker().setCooldown(itemstack.getItem(), (int) 0);
		}
	}
}
