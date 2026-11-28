package net.mcreator.lemopemod.procedures;

import net.minecraft.world.IWorld;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.container.Slot;
import net.minecraft.inventory.container.Container;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.block.Blocks;

import net.mcreator.lemopemod.item.LivresortnecromancienarmuresquelettiqueItem;
import net.mcreator.lemopemod.item.LivresortmaledictionnecromancienItem;
import net.mcreator.lemopemod.item.LivresortgenerateurdesqueletteultraagressifItem;
import net.mcreator.lemopemod.item.LivresortemprisonementnecromancieItem;
import net.mcreator.lemopemod.item.LivresortdrenagedevienecromancienItem;
import net.mcreator.lemopemod.item.LivresortdezonededegatnecromancienItem;
import net.mcreator.lemopemod.item.LivresortdetransmutationnecromancienItem;
import net.mcreator.lemopemod.item.LivrenecromancienloupssquelettiqueItem;
import net.mcreator.lemopemod.item.LivrenecromancienfermiersquelettiqueItem;
import net.mcreator.lemopemod.item.LivrenecromancienepeesquelettiqueItem;
import net.mcreator.lemopemod.item.LivrenecromanciemonturesquelettiqueItem;
import net.mcreator.lemopemod.item.LivrenecromancieinvocationchestsqueletiqueItem;
import net.mcreator.lemopemod.item.LivrenecromanciedragonsquelettiqueItem;
import net.mcreator.lemopemod.item.LivrenecromanciecharsquelettiqueItem;
import net.mcreator.lemopemod.item.LivreminionsqueletteT3Item;
import net.mcreator.lemopemod.item.LivreminionsqueletteT2Item;
import net.mcreator.lemopemod.item.LivreminionsqueletteT1Item;
import net.mcreator.lemopemod.item.Batonnecromancien1Item;
import net.mcreator.lemopemod.Lemopemodv2ModVariables;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.function.Supplier;
import java.util.Map;

public class BoutonguibatonnecromencienvalideProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure Boutonguibatonnecromencienvalide!");
			return;
		}
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure Boutonguibatonnecromencienvalide!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		Entity entity = (Entity) dependencies.get("entity");
		if ((new Object() {
			public ItemStack getItemStack(int sltid) {
				Entity _ent = entity;
				if (_ent instanceof ServerPlayerEntity) {
					Container _current = ((ServerPlayerEntity) _ent).openContainer;
					if (_current instanceof Supplier) {
						Object invobj = ((Supplier) _current).get();
						if (invobj instanceof Map) {
							return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
						}
					}
				}
				return ItemStack.EMPTY;
			}
		}.getItemStack((int) (2))).getItem() == Batonnecromancien1Item.block) {
			if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (0))).getItem() == LivreminionsqueletteT3Item.block) {
				entity.getPersistentData().putDouble("spawn_necomancien", 3);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = (entity.getPersistentData().getDouble("spawn_necomancien"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = 3;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			} else if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (0))).getItem() == LivreminionsqueletteT2Item.block) {
				entity.getPersistentData().putDouble("spawn_necomancien", 2);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = (entity.getPersistentData().getDouble("spawn_necomancien"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = 2;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			} else if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (0))).getItem() == LivreminionsqueletteT1Item.block) {
				entity.getPersistentData().putDouble("spawn_necomancien", 1);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = (entity.getPersistentData().getDouble("spawn_necomancien"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = 1;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			} else if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (0))).getItem() == Blocks.AIR.asItem()) {
				entity.getPersistentData().putDouble("spawn_necomancien", 0);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = (entity.getPersistentData().getDouble("spawn_necomancien"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = 0;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			} else if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (0))).getItem() == LivrenecromanciedragonsquelettiqueItem.block) {
				entity.getPersistentData().putDouble("spawn_necomancien", 4);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = (entity.getPersistentData().getDouble("spawn_necomancien"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = 4;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			} else if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (0))).getItem() == LivrenecromanciemonturesquelettiqueItem.block) {
				entity.getPersistentData().putDouble("spawn_necomancien", 5);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = (entity.getPersistentData().getDouble("spawn_necomancien"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = 5;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			} else if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (0))).getItem() == LivrenecromanciecharsquelettiqueItem.block) {
				entity.getPersistentData().putDouble("spawn_necomancien", 6);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = (entity.getPersistentData().getDouble("spawn_necomancien"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = 6;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			} else if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (0))).getItem() == LivrenecromancienloupssquelettiqueItem.block) {
				entity.getPersistentData().putDouble("spawn_necomancien", 7);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = (entity.getPersistentData().getDouble("spawn_necomancien"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = 7;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			} else if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (0))).getItem() == LivrenecromancienfermiersquelettiqueItem.block) {
				entity.getPersistentData().putDouble("spawn_necomancien", 8);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = (entity.getPersistentData().getDouble("spawn_necomancien"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = 8;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			}
			if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (0))).getItem() == LivrenecromancieinvocationchestsqueletiqueItem.block) {
				entity.getPersistentData().putDouble("spawn_necomancien", 9);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = (entity.getPersistentData().getDouble("spawn_necomancien"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = 9;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			}
			if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (0))).getItem() == LivresortmaledictionnecromancienItem.block) {
				entity.getPersistentData().putDouble("spawn_necomancien", 10);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = (entity.getPersistentData().getDouble("spawn_necomancien"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = 10;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			}
			if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (0))).getItem() == LivresortemprisonementnecromancieItem.block) {
				entity.getPersistentData().putDouble("spawn_necomancien", 11);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = (entity.getPersistentData().getDouble("spawn_necomancien"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = 11;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			}
			if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (0))).getItem() == LivresortgenerateurdesqueletteultraagressifItem.block) {
				entity.getPersistentData().putDouble("spawn_necomancien", 12);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = (entity.getPersistentData().getDouble("spawn_necomancien"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = 12;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			}
			if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (0))).getItem() == LivresortdrenagedevienecromancienItem.block) {
				entity.getPersistentData().putDouble("spawn_necomancien", 13);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = (entity.getPersistentData().getDouble("spawn_necomancien"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = 13;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			}
			if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (0))).getItem() == LivresortdezonededegatnecromancienItem.block) {
				entity.getPersistentData().putDouble("spawn_necomancien", 14);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = (entity.getPersistentData().getDouble("spawn_necomancien"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = 14;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			}
			if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (0))).getItem() == LivrenecromancienepeesquelettiqueItem.block) {
				entity.getPersistentData().putDouble("spawn_necomancien", 15);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = (entity.getPersistentData().getDouble("spawn_necomancien"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = 15;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			}
			if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (0))).getItem() == LivresortnecromancienarmuresquelettiqueItem.block) {
				entity.getPersistentData().putDouble("spawn_necomancien", 16);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = (entity.getPersistentData().getDouble("spawn_necomancien"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = 16;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			}
			if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (0))).getItem() == LivresortdetransmutationnecromancienItem.block) {
				entity.getPersistentData().putDouble("spawn_necomancien", 17);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = (entity.getPersistentData().getDouble("spawn_necomancien"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien = 17;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			}
			if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (1))).getItem() == LivreminionsqueletteT3Item.block) {
				entity.getPersistentData().putDouble("spawn_necomancien2", 3);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = (entity.getPersistentData().getDouble("spawn_necomancien2"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = 3;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			} else if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (1))).getItem() == LivreminionsqueletteT2Item.block) {
				entity.getPersistentData().putDouble("spawn_necomancien2", 2);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = (entity.getPersistentData().getDouble("spawn_necomancien2"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = 2;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			} else if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (1))).getItem() == LivreminionsqueletteT1Item.block) {
				entity.getPersistentData().putDouble("spawn_necomancien2", 1);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = (entity.getPersistentData().getDouble("spawn_necomancien2"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = 1;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			} else if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (1))).getItem() == Blocks.AIR.asItem()) {
				entity.getPersistentData().putDouble("spawn_necomancien2", 0);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = (entity.getPersistentData().getDouble("spawn_necomancien2"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = 0;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			} else if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (1))).getItem() == LivrenecromanciedragonsquelettiqueItem.block) {
				entity.getPersistentData().putDouble("spawn_necomancien2", 4);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = (entity.getPersistentData().getDouble("spawn_necomancien2"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = 4;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			} else if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (1))).getItem() == LivrenecromanciemonturesquelettiqueItem.block) {
				entity.getPersistentData().putDouble("spawn_necomancien2", 5);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = (entity.getPersistentData().getDouble("spawn_necomancien2"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = 5;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			} else if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (1))).getItem() == LivrenecromanciecharsquelettiqueItem.block) {
				entity.getPersistentData().putDouble("spawn_necomancien2", 6);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = (entity.getPersistentData().getDouble("spawn_necomancien2"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = 6;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			} else if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (1))).getItem() == LivrenecromancienloupssquelettiqueItem.block) {
				entity.getPersistentData().putDouble("spawn_necomancien2", 7);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = (entity.getPersistentData().getDouble("spawn_necomancien2"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = 7;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			} else if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (1))).getItem() == LivrenecromancienfermiersquelettiqueItem.block) {
				entity.getPersistentData().putDouble("spawn_necomancien2", 8);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = (entity.getPersistentData().getDouble("spawn_necomancien2"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = 8;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			}
			if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (1))).getItem() == LivrenecromancieinvocationchestsqueletiqueItem.block) {
				entity.getPersistentData().putDouble("spawn_necomancien2", 9);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = (entity.getPersistentData().getDouble("spawn_necomancien2"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = 9;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			}
			if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (1))).getItem() == LivresortmaledictionnecromancienItem.block) {
				entity.getPersistentData().putDouble("spawn_necomancien2", 10);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = (entity.getPersistentData().getDouble("spawn_necomancien2"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = 10;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			}
			if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (1))).getItem() == LivresortemprisonementnecromancieItem.block) {
				entity.getPersistentData().putDouble("spawn_necomancien2", 11);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = (entity.getPersistentData().getDouble("spawn_necomancien2"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = 11;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			}
			if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (1))).getItem() == LivresortgenerateurdesqueletteultraagressifItem.block) {
				entity.getPersistentData().putDouble("spawn_necomancien2", 12);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = (entity.getPersistentData().getDouble("spawn_necomancien2"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = 12;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			}
			if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (1))).getItem() == LivresortdrenagedevienecromancienItem.block) {
				entity.getPersistentData().putDouble("spawn_necomancien2", 13);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = (entity.getPersistentData().getDouble("spawn_necomancien2"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = 13;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			}
			if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (1))).getItem() == LivresortdezonededegatnecromancienItem.block) {
				entity.getPersistentData().putDouble("spawn_necomancien2", 14);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = (entity.getPersistentData().getDouble("spawn_necomancien2"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = 14;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			}
			if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (1))).getItem() == LivrenecromancienepeesquelettiqueItem.block) {
				entity.getPersistentData().putDouble("spawn_necomancien2", 15);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = (entity.getPersistentData().getDouble("spawn_necomancien2"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = 15;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			}
			if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (1))).getItem() == LivresortnecromancienarmuresquelettiqueItem.block) {
				entity.getPersistentData().putDouble("spawn_necomancien2", 16);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = (entity.getPersistentData().getDouble("spawn_necomancien2"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = 16;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			}
			if ((new Object() {
				public ItemStack getItemStack(int sltid) {
					Entity _ent = entity;
					if (_ent instanceof ServerPlayerEntity) {
						Container _current = ((ServerPlayerEntity) _ent).openContainer;
						if (_current instanceof Supplier) {
							Object invobj = ((Supplier) _current).get();
							if (invobj instanceof Map) {
								return net.mcreator.lemopemod.SlotSur.get((Map) invobj, sltid).getStack();
							}
						}
					}
					return ItemStack.EMPTY;
				}
			}.getItemStack((int) (1))).getItem() == LivresortdetransmutationnecromancienItem.block) {
				entity.getPersistentData().putDouble("spawn_necomancien2", 17);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = (entity.getPersistentData().getDouble("spawn_necomancien2"));
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
				Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 = 17;
				Lemopemodv2ModVariables.pv(entity).syncPlayerVariables(entity);
			}
			if (entity instanceof PlayerEntity)
				((PlayerEntity) entity).closeScreen();
		}
	}
}
