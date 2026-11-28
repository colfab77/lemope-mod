package net.mcreator.lemopemod.procedures;

import net.minecraftforge.fml.network.NetworkHooks;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.network.PacketBuffer;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.inventory.container.Container;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.item.TigedorfruitItem;
import net.mcreator.lemopemod.item.SoupeortieItem;
import net.mcreator.lemopemod.item.SaladeseedItem;
import net.mcreator.lemopemod.item.RacinedetigedorItem;
import net.mcreator.lemopemod.item.PiecetortueItem;
import net.mcreator.lemopemod.item.PiecedelareinetortueItem;
import net.mcreator.lemopemod.item.MenthegraineItem;
import net.mcreator.lemopemod.item.MandragoreseedItem;
import net.mcreator.lemopemod.item.LivrenecromancienfermiersquelettiqueItem;
import net.mcreator.lemopemod.item.GingembreItem;
import net.mcreator.lemopemod.item.AmulettemananecromancienItem;
import net.mcreator.lemopemod.gui.GUItribuetortuetablediplomatique3Gui;
import net.mcreator.lemopemod.block.Statuewarriortortue2Block;
import net.mcreator.lemopemod.block.Statuewarriortortue1Block;
import net.mcreator.lemopemod.block.AvalvivantvioletBlock;
import net.mcreator.lemopemod.block.AvalvivantrougeBlock;
import net.mcreator.lemopemod.block.AvalvivantnoirBlock;
import net.mcreator.lemopemod.block.AvalvivantjauneBlock;
import net.mcreator.lemopemod.block.AvalvivantbleuBlock;
import net.mcreator.lemopemod.Lemopemodv2ModVariables;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.stream.Stream;
import java.util.Random;
import java.util.Map;
import java.util.HashMap;
import java.util.AbstractMap;

import io.netty.buffer.Unpooled;

public class ProcedureniveautributtoetueProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure Procedureniveautributtoetue!");
			return;
		}
		if (dependencies.get("x") == null) {
			if (!dependencies.containsKey("x"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency x for procedure Procedureniveautributtoetue!");
			return;
		}
		if (dependencies.get("y") == null) {
			if (!dependencies.containsKey("y"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency y for procedure Procedureniveautributtoetue!");
			return;
		}
		if (dependencies.get("z") == null) {
			if (!dependencies.containsKey("z"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency z for procedure Procedureniveautributtoetue!");
			return;
		}
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure Procedureniveautributtoetue!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		double x = dependencies.get("x") instanceof Integer ? (int) dependencies.get("x") : (double) dependencies.get("x");
		double y = dependencies.get("y") instanceof Integer ? (int) dependencies.get("y") : (double) dependencies.get("y");
		double z = dependencies.get("z") instanceof Integer ? (int) dependencies.get("z") : (double) dependencies.get("z");
		Entity entity = (Entity) dependencies.get("entity");
		if (Lemopemodv2ModVariables.pv(entity).afiliation_tortue == true
				&& Lemopemodv2ModVariables.pv(entity).afiliation_tortue == true) {
			if (Lemopemodv2ModVariables.pv(entity).nv_tortue >= 20000) {
				for (int index0 = 0; index0 < (int) (MathHelper.nextInt(new Random(), 4, 5)); index0++) {
					if (world instanceof World && !world.isRemote()) {
						ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(RacinedetigedorItem.block));
						entityToSpawn.setPickupDelay((int) 10);
						world.addEntity(entityToSpawn);
					}
				}
				for (int index1 = 0; index1 < (int) (MathHelper.nextInt(new Random(), 2, 5)); index1++) {
					if (world instanceof World && !world.isRemote()) {
						ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(TigedorfruitItem.block));
						entityToSpawn.setPickupDelay((int) 10);
						world.addEntity(entityToSpawn);
					}
				}
				if (world instanceof World && !world.isRemote()) {
					ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(PiecedelareinetortueItem.block));
					entityToSpawn.setPickupDelay((int) 10);
					world.addEntity(entityToSpawn);
				}
				Lemopemodv2ModVariables.pv(entity).palier_prestige_tortue = (false);
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				if (entity instanceof PlayerEntity)
					((PlayerEntity) entity).closeScreen();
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
						{
							Entity _ent = entity;
							if (_ent instanceof ServerPlayerEntity) {
								BlockPos _bpos = new BlockPos(x, y, z);
								NetworkHooks.openGui((ServerPlayerEntity) _ent, new INamedContainerProvider() {
									@Override
									public ITextComponent getDisplayName() {
										return new StringTextComponent("GUItribuetortuetablediplomatique3");
									}

									@Override
									public Container createMenu(int id, PlayerInventory inventory, PlayerEntity player) {
										return new GUItribuetortuetablediplomatique3Gui.GuiContainerMod(id, inventory,
												new PacketBuffer(Unpooled.buffer()).writeBlockPos(_bpos));
									}
								}, _bpos);
							}
						}
						MinecraftForge.EVENT_BUS.unregister(this);
					}
				}.start(world, (int) 5);

				ProcedurerecompencetributdestortueProcedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			} else if (Lemopemodv2ModVariables.pv(entity).nv_tortue >= 15000) {
				for (int index2 = 0; index2 < (int) (MathHelper.nextInt(new Random(), 15, 64)); index2++) {
					if (world instanceof World && !world.isRemote()) {
						ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(PiecetortueItem.block));
						entityToSpawn.setPickupDelay((int) 10);
						world.addEntity(entityToSpawn);
					}
				}
				if (world instanceof World && !world.isRemote()) {
					ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(PiecedelareinetortueItem.block));
					entityToSpawn.setPickupDelay((int) 10);
					world.addEntity(entityToSpawn);
				}
				if (world instanceof World && !world.isRemote()) {
					ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(AmulettemananecromancienItem.block));
					entityToSpawn.setPickupDelay((int) 10);
					world.addEntity(entityToSpawn);
				}
				Lemopemodv2ModVariables.pv(entity).palier_prestige_tortue = (false);
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				if (entity instanceof PlayerEntity)
					((PlayerEntity) entity).closeScreen();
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
						{
							Entity _ent = entity;
							if (_ent instanceof ServerPlayerEntity) {
								BlockPos _bpos = new BlockPos(x, y, z);
								NetworkHooks.openGui((ServerPlayerEntity) _ent, new INamedContainerProvider() {
									@Override
									public ITextComponent getDisplayName() {
										return new StringTextComponent("GUItribuetortuetablediplomatique3");
									}

									@Override
									public Container createMenu(int id, PlayerInventory inventory, PlayerEntity player) {
										return new GUItribuetortuetablediplomatique3Gui.GuiContainerMod(id, inventory,
												new PacketBuffer(Unpooled.buffer()).writeBlockPos(_bpos));
									}
								}, _bpos);
							}
						}
						MinecraftForge.EVENT_BUS.unregister(this);
					}
				}.start(world, (int) 5);

				ProcedurerecompencetributdestortueProcedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			} else if (Lemopemodv2ModVariables.pv(entity).nv_tortue >= 10000) {
				if (world instanceof World && !world.isRemote()) {
					ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(Statuewarriortortue1Block.block));
					entityToSpawn.setPickupDelay((int) 10);
					world.addEntity(entityToSpawn);
				}
				if (world instanceof World && !world.isRemote()) {
					ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(Statuewarriortortue2Block.block));
					entityToSpawn.setPickupDelay((int) 10);
					world.addEntity(entityToSpawn);
				}
				if (world instanceof World && !world.isRemote()) {
					ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(PiecedelareinetortueItem.block));
					entityToSpawn.setPickupDelay((int) 10);
					world.addEntity(entityToSpawn);
				}
				if (world instanceof World && !world.isRemote()) {
					ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(LivrenecromancienfermiersquelettiqueItem.block));
					entityToSpawn.setPickupDelay((int) 10);
					world.addEntity(entityToSpawn);
				}
				Lemopemodv2ModVariables.pv(entity).palier_prestige_tortue = (false);
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				if (entity instanceof PlayerEntity)
					((PlayerEntity) entity).closeScreen();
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
						{
							Entity _ent = entity;
							if (_ent instanceof ServerPlayerEntity) {
								BlockPos _bpos = new BlockPos(x, y, z);
								NetworkHooks.openGui((ServerPlayerEntity) _ent, new INamedContainerProvider() {
									@Override
									public ITextComponent getDisplayName() {
										return new StringTextComponent("GUItribuetortuetablediplomatique3");
									}

									@Override
									public Container createMenu(int id, PlayerInventory inventory, PlayerEntity player) {
										return new GUItribuetortuetablediplomatique3Gui.GuiContainerMod(id, inventory,
												new PacketBuffer(Unpooled.buffer()).writeBlockPos(_bpos));
									}
								}, _bpos);
							}
						}
						MinecraftForge.EVENT_BUS.unregister(this);
					}
				}.start(world, (int) 5);

				ProcedurerecompencetributdestortueProcedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			} else if (Lemopemodv2ModVariables.pv(entity).nv_tortue >= 5000) {
				for (int index3 = 0; index3 < (int) (10); index3++) {
					if (world instanceof World && !world.isRemote()) {
						ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(AvalvivantvioletBlock.block));
						entityToSpawn.setPickupDelay((int) 10);
						world.addEntity(entityToSpawn);
					}
				}
				Lemopemodv2ModVariables.pv(entity).palier_prestige_tortue = (false);
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				if (entity instanceof PlayerEntity)
					((PlayerEntity) entity).closeScreen();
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
						{
							Entity _ent = entity;
							if (_ent instanceof ServerPlayerEntity) {
								BlockPos _bpos = new BlockPos(x, y, z);
								NetworkHooks.openGui((ServerPlayerEntity) _ent, new INamedContainerProvider() {
									@Override
									public ITextComponent getDisplayName() {
										return new StringTextComponent("GUItribuetortuetablediplomatique3");
									}

									@Override
									public Container createMenu(int id, PlayerInventory inventory, PlayerEntity player) {
										return new GUItribuetortuetablediplomatique3Gui.GuiContainerMod(id, inventory,
												new PacketBuffer(Unpooled.buffer()).writeBlockPos(_bpos));
									}
								}, _bpos);
							}
						}
						MinecraftForge.EVENT_BUS.unregister(this);
					}
				}.start(world, (int) 5);

				ProcedurerecompencetributdestortueProcedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			} else if (Lemopemodv2ModVariables.pv(entity).nv_tortue >= 2500) {
				if (MathHelper.nextInt(new Random(), 1, 5) == 1) {
					for (int index4 = 0; index4 < (int) (MathHelper.nextInt(new Random(), 4, 7)); index4++) {
						if (world instanceof World && !world.isRemote()) {
							ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(AvalvivantrougeBlock.block));
							entityToSpawn.setPickupDelay((int) 10);
							world.addEntity(entityToSpawn);
						}
					}
				} else if (MathHelper.nextInt(new Random(), 1, 5) == 2) {
					for (int index5 = 0; index5 < (int) (MathHelper.nextInt(new Random(), 4, 7)); index5++) {
						if (world instanceof World && !world.isRemote()) {
							ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(AvalvivantvioletBlock.block));
							entityToSpawn.setPickupDelay((int) 10);
							world.addEntity(entityToSpawn);
						}
					}
				} else if (MathHelper.nextInt(new Random(), 1, 5) == 3) {
					for (int index6 = 0; index6 < (int) (MathHelper.nextInt(new Random(), 4, 7)); index6++) {
						if (world instanceof World && !world.isRemote()) {
							ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(AvalvivantnoirBlock.block));
							entityToSpawn.setPickupDelay((int) 10);
							world.addEntity(entityToSpawn);
						}
					}
				} else if (MathHelper.nextInt(new Random(), 1, 5) == 4) {
					for (int index7 = 0; index7 < (int) (MathHelper.nextInt(new Random(), 4, 7)); index7++) {
						if (world instanceof World && !world.isRemote()) {
							ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(AvalvivantjauneBlock.block));
							entityToSpawn.setPickupDelay((int) 10);
							world.addEntity(entityToSpawn);
						}
					}
				} else if (MathHelper.nextInt(new Random(), 1, 5) == 5) {
					for (int index8 = 0; index8 < (int) (MathHelper.nextInt(new Random(), 4, 7)); index8++) {
						if (world instanceof World && !world.isRemote()) {
							ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(AvalvivantbleuBlock.block));
							entityToSpawn.setPickupDelay((int) 10);
							world.addEntity(entityToSpawn);
						}
					}
				}
				Lemopemodv2ModVariables.pv(entity).palier_prestige_tortue = (false);
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				if (entity instanceof PlayerEntity)
					((PlayerEntity) entity).closeScreen();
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
						{
							Entity _ent = entity;
							if (_ent instanceof ServerPlayerEntity) {
								BlockPos _bpos = new BlockPos(x, y, z);
								NetworkHooks.openGui((ServerPlayerEntity) _ent, new INamedContainerProvider() {
									@Override
									public ITextComponent getDisplayName() {
										return new StringTextComponent("GUItribuetortuetablediplomatique3");
									}

									@Override
									public Container createMenu(int id, PlayerInventory inventory, PlayerEntity player) {
										return new GUItribuetortuetablediplomatique3Gui.GuiContainerMod(id, inventory,
												new PacketBuffer(Unpooled.buffer()).writeBlockPos(_bpos));
									}
								}, _bpos);
							}
						}
						MinecraftForge.EVENT_BUS.unregister(this);
					}
				}.start(world, (int) 5);

				ProcedurerecompencetributdestortueProcedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			} else if (Lemopemodv2ModVariables.pv(entity).nv_tortue >= 1000) {
				if (MathHelper.nextInt(new Random(), 1, 5) == 1) {
					for (int index9 = 0; index9 < (int) (MathHelper.nextInt(new Random(), 4, 7)); index9++) {
						if (world instanceof World && !world.isRemote()) {
							ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(SaladeseedItem.block));
							entityToSpawn.setPickupDelay((int) 10);
							world.addEntity(entityToSpawn);
						}
					}
				} else if (MathHelper.nextInt(new Random(), 1, 5) == 2) {
					for (int index10 = 0; index10 < (int) (MathHelper.nextInt(new Random(), 4, 7)); index10++) {
						if (world instanceof World && !world.isRemote()) {
							ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(GingembreItem.block));
							entityToSpawn.setPickupDelay((int) 10);
							world.addEntity(entityToSpawn);
						}
					}
				} else if (MathHelper.nextInt(new Random(), 1, 5) == 3) {
					for (int index11 = 0; index11 < (int) (MathHelper.nextInt(new Random(), 4, 7)); index11++) {
						if (world instanceof World && !world.isRemote()) {
							ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(MandragoreseedItem.block));
							entityToSpawn.setPickupDelay((int) 10);
							world.addEntity(entityToSpawn);
						}
					}
				} else if (MathHelper.nextInt(new Random(), 1, 5) == 4) {
					for (int index12 = 0; index12 < (int) (MathHelper.nextInt(new Random(), 4, 7)); index12++) {
						if (world instanceof World && !world.isRemote()) {
							ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(MenthegraineItem.block));
							entityToSpawn.setPickupDelay((int) 10);
							world.addEntity(entityToSpawn);
						}
					}
				} else if (MathHelper.nextInt(new Random(), 1, 5) == 5) {
					for (int index13 = 0; index13 < (int) (MathHelper.nextInt(new Random(), 4, 7)); index13++) {
						if (world instanceof World && !world.isRemote()) {
							ItemEntity entityToSpawn = new ItemEntity((World) world, x, y, z, new ItemStack(SoupeortieItem.block));
							entityToSpawn.setPickupDelay((int) 10);
							world.addEntity(entityToSpawn);
						}
					}
				}
				Lemopemodv2ModVariables.pv(entity).palier_prestige_tortue = (false);
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				if (entity instanceof PlayerEntity)
					((PlayerEntity) entity).closeScreen();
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
						{
							Entity _ent = entity;
							if (_ent instanceof ServerPlayerEntity) {
								BlockPos _bpos = new BlockPos(x, y, z);
								NetworkHooks.openGui((ServerPlayerEntity) _ent, new INamedContainerProvider() {
									@Override
									public ITextComponent getDisplayName() {
										return new StringTextComponent("GUItribuetortuetablediplomatique3");
									}

									@Override
									public Container createMenu(int id, PlayerInventory inventory, PlayerEntity player) {
										return new GUItribuetortuetablediplomatique3Gui.GuiContainerMod(id, inventory,
												new PacketBuffer(Unpooled.buffer()).writeBlockPos(_bpos));
									}
								}, _bpos);
							}
						}
						MinecraftForge.EVENT_BUS.unregister(this);
					}
				}.start(world, (int) 5);

				ProcedurerecompencetributdestortueProcedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
		}
	}
}
