package net.mcreator.lemopemod.procedures;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.IWorld;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.Direction;
import net.minecraft.util.DamageSource;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.Map;
import java.util.List;
import java.util.Comparator;

public class LamedoublefauxnecromancieEvenementAuClicDroitDansLairProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure LamedoublefauxnecromancieEvenementAuClicDroitDansLair!");
			return;
		}
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure LamedoublefauxnecromancieEvenementAuClicDroitDansLair!");
			return;
		}
		if (dependencies.get("itemstack") == null) {
			if (!dependencies.containsKey("itemstack"))
				Lemopemodv2Mod.LOGGER
						.warn("Failed to load dependency itemstack for procedure LamedoublefauxnecromancieEvenementAuClicDroitDansLair!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		Entity entity = (Entity) dependencies.get("entity");
		ItemStack itemstack = (ItemStack) dependencies.get("itemstack");
		boolean found = false;
		double sx = 0;
		double sy = 0;
		double sz = 0;
		entity.setMotion(0, 0.5, 0);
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
				if ((entity.getHorizontalFacing()) == Direction.SOUTH) {
					entity.setMotion((entity.getLookVec().x), 0, (entity.getLookVec().z + 1));
					for (int index0 = 0; index0 < (int) (5); index0++) {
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
									List<Entity> _entfound = world
											.getEntitiesWithinAABB(Entity.class,
													new AxisAlignedBB((entity.getPosX()) - (6 / 2d), (entity.getPosY()) - (6 / 2d),
															(entity.getPosZ()) - (6 / 2d), (entity.getPosX()) + (6 / 2d),
															(entity.getPosY()) + (6 / 2d), (entity.getPosZ()) + (6 / 2d)),
													null)
											.stream().sorted(new Object() {
												Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
													return Comparator
															.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
												}
											}.compareDistOf((entity.getPosX()), (entity.getPosY()), (entity.getPosZ()))).collect(Collectors.toList());
									for (Entity entityiterator : _entfound) {
										if (!(entityiterator == entity)) {
											entityiterator.attackEntityFrom(DamageSource.GENERIC, (float) 15);
										}
									}
								}
								MinecraftForge.EVENT_BUS.unregister(this);
							}
						}.start(world, (int) 3);
					}
				} else if ((entity.getHorizontalFacing()) == Direction.NORTH) {
					entity.setMotion((entity.getLookVec().x), 0, (entity.getLookVec().z - 1));
					for (int index1 = 0; index1 < (int) (5); index1++) {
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
									List<Entity> _entfound = world
											.getEntitiesWithinAABB(Entity.class,
													new AxisAlignedBB((entity.getPosX()) - (6 / 2d), (entity.getPosY()) - (6 / 2d),
															(entity.getPosZ()) - (6 / 2d), (entity.getPosX()) + (6 / 2d),
															(entity.getPosY()) + (6 / 2d), (entity.getPosZ()) + (6 / 2d)),
													null)
											.stream().sorted(new Object() {
												Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
													return Comparator
															.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
												}
											}.compareDistOf((entity.getPosX()), (entity.getPosY()), (entity.getPosZ()))).collect(Collectors.toList());
									for (Entity entityiterator : _entfound) {
										if (!(entityiterator == entity)) {
											entityiterator.attackEntityFrom(DamageSource.GENERIC, (float) 15);
										}
									}
								}
								MinecraftForge.EVENT_BUS.unregister(this);
							}
						}.start(world, (int) 3);
					}
				} else if ((entity.getHorizontalFacing()) == Direction.WEST) {
					entity.setMotion((entity.getLookVec().x - 1), 0, (entity.getLookVec().z));
					for (int index2 = 0; index2 < (int) (5); index2++) {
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
									List<Entity> _entfound = world
											.getEntitiesWithinAABB(Entity.class,
													new AxisAlignedBB((entity.getPosX()) - (6 / 2d), (entity.getPosY()) - (6 / 2d),
															(entity.getPosZ()) - (6 / 2d), (entity.getPosX()) + (6 / 2d),
															(entity.getPosY()) + (6 / 2d), (entity.getPosZ()) + (6 / 2d)),
													null)
											.stream().sorted(new Object() {
												Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
													return Comparator
															.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
												}
											}.compareDistOf((entity.getPosX()), (entity.getPosY()), (entity.getPosZ()))).collect(Collectors.toList());
									for (Entity entityiterator : _entfound) {
										if (!(entityiterator == entity)) {
											entityiterator.attackEntityFrom(DamageSource.GENERIC, (float) 15);
										}
									}
								}
								MinecraftForge.EVENT_BUS.unregister(this);
							}
						}.start(world, (int) 3);
					}
				} else if ((entity.getHorizontalFacing()) == Direction.EAST) {
					entity.setMotion((entity.getLookVec().x + 1), 0, (entity.getLookVec().z));
					for (int index3 = 0; index3 < (int) (5); index3++) {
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
									List<Entity> _entfound = world
											.getEntitiesWithinAABB(Entity.class,
													new AxisAlignedBB((entity.getPosX()) - (6 / 2d), (entity.getPosY()) - (6 / 2d),
															(entity.getPosZ()) - (6 / 2d), (entity.getPosX()) + (6 / 2d),
															(entity.getPosY()) + (6 / 2d), (entity.getPosZ()) + (6 / 2d)),
													null)
											.stream().sorted(new Object() {
												Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
													return Comparator
															.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
												}
											}.compareDistOf((entity.getPosX()), (entity.getPosY()), (entity.getPosZ()))).collect(Collectors.toList());
									for (Entity entityiterator : _entfound) {
										if (!(entityiterator == entity)) {
											entityiterator.attackEntityFrom(DamageSource.GENERIC, (float) 15);
										}
									}
								}
								MinecraftForge.EVENT_BUS.unregister(this);
							}
						}.start(world, (int) 3);
					}
				}
				MinecraftForge.EVENT_BUS.unregister(this);
			}
		}.start(world, (int) 3);
		{
			List<Entity> _entfound = world
					.getEntitiesWithinAABB(Entity.class,
							new AxisAlignedBB((entity.getPosX()) - (4 / 2d), (entity.getPosY()) - (4 / 2d), (entity.getPosZ()) - (4 / 2d),
									(entity.getPosX()) + (4 / 2d), (entity.getPosY()) + (4 / 2d), (entity.getPosZ()) + (4 / 2d)),
							null)
					.stream().sorted(new Object() {
						Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
							return Comparator.comparing((Function<Entity, Double>) (_entcnd -> _entcnd.getDistanceSq(_x, _y, _z)));
						}
					}.compareDistOf((entity.getPosX()), (entity.getPosY()), (entity.getPosZ()))).collect(Collectors.toList());
			for (Entity entityiterator : _entfound) {
				if (!(entityiterator == entity)) {
					entityiterator.attackEntityFrom(DamageSource.GENERIC, (float) 15);
				}
			}
		}
		if (world instanceof ServerWorld) {
			((ServerWorld) world).spawnParticle(ParticleTypes.ASH, (entity.getPosX()), (entity.getPosY()), (entity.getPosZ()), (int) 30, 3, 3, 3, 1);
		}
		if (entity instanceof PlayerEntity)
			((PlayerEntity) entity).getCooldownTracker().setCooldown(itemstack.getItem(), (int) 25);
	}
}
