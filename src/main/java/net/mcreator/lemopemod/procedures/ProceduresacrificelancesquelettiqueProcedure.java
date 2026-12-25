package net.mcreator.lemopemod.procedures;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.item.LameDesSacrifiesItem;
import net.mcreator.lemopemod.item.EpeesqueletiquelegendaireItem;
import net.mcreator.lemopemod.item.DaguetortueItem;
import net.mcreator.lemopemod.entity.ReinedessquelettesEntity;
import net.mcreator.lemopemod.Lemopemodv2ModVariables;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;
import java.util.HashMap;

public class ProceduresacrificelancesquelettiqueProcedure {
	/** Nombre de creatures a tuer avec la dague des tortues pour qu'elle devienne la Lame des Sacrifies. */
	public static final int SACRIFICES = 100;
	/** Distance a la reine des squelettes, a sa mort, pour que la lame devienne la Reine des Os. */
	private static final double PORTEE_REINE = 64;

	@Mod.EventBusSubscriber
	private static class GlobalTrigger {
		@SubscribeEvent
		public static void onEntityDeath(LivingDeathEvent event) {
			if (event != null && event.getEntity() != null) {
				Entity entity = event.getEntity();
				if (!entity.world.isRemote() && entity instanceof ReinedessquelettesEntity.CustomEntity)
					reineVaincue(entity);
				Entity sourceentity = event.getSource().getTrueSource();
				double i = entity.getPosX();
				double j = entity.getPosY();
				double k = entity.getPosZ();
				World world = entity.world;
				Map<String, Object> dependencies = new HashMap<>();
				dependencies.put("x", i);
				dependencies.put("y", j);
				dependencies.put("z", k);
				dependencies.put("world", world);
				dependencies.put("entity", entity);
				dependencies.put("sourceentity", sourceentity);
				dependencies.put("event", event);
				executeProcedure(dependencies);
			}
		}
	}

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency world for procedure Proceduresacrificelancesquelettique!");
			return;
		}
		if (dependencies.get("sourceentity") == null) {
			if (!dependencies.containsKey("sourceentity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency sourceentity for procedure Proceduresacrificelancesquelettique!");
			return;
		}
		Entity tueur = (Entity) dependencies.get("sourceentity");
		if (!(tueur instanceof ServerPlayerEntity))
			return;
		ServerPlayerEntity joueur = (ServerPlayerEntity) tueur;
		Item arme = joueur.getHeldItemMainhand().getItem();
		if (arme == LameDesSacrifiesItem.block)
			joueur.heal(1f);
		if (arme != DaguetortueItem.block)
			return;
		// le compte est garde avec les variables du joueur, qui survivent a la mort (avant, une 2e copie repartait de 0)
		Lemopemodv2ModVariables.PlayerVariables vars = Lemopemodv2ModVariables.pv(tueur);
		vars.sacrifice_lance++;
		if (vars.sacrifice_lance >= SACRIFICES) {
			vars.sacrifice_lance = 0;
			joueur.setHeldItem(Hand.MAIN_HAND, renaitre(joueur.getHeldItemMainhand(), LameDesSacrifiesItem.block));
			annoncer(joueur, "La dague a bu assez de sang. Elle se réveille...");
		}
		vars.syncPlayerVariables(tueur);
	}

	/** La reine des squelettes est tombee : la lame de chaque joueur qui etait au combat devient la Reine des Os. */
	private static void reineVaincue(Entity reine) {
		for (PlayerEntity p : reine.world.getPlayers()) {
			if (!(p instanceof ServerPlayerEntity) || !p.isAlive() || p.isSpectator() || p.getDistanceSq(reine) > PORTEE_REINE * PORTEE_REINE)
				continue;
			for (int i = 0; i < p.inventory.getSizeInventory(); i++) {
				ItemStack pile = p.inventory.getStackInSlot(i);
				if (pile.getItem() == LameDesSacrifiesItem.block) {
					p.inventory.setInventorySlotContents(i, renaitre(pile, EpeesqueletiquelegendaireItem.block));
					annoncer((ServerPlayerEntity) p, "La reine est morte. Sa lame a choisi une nouvelle main : la Reine des Os !");
					break;
				}
			}
		}
	}

	/** L'arme suivante, neuve, avec les enchantements et le nom de l'ancienne. */
	private static ItemStack renaitre(ItemStack ancienne, Item nouvelle) {
		ItemStack pile = new ItemStack(nouvelle);
		if (ancienne.hasTag())
			pile.setTag(ancienne.getTag().copy());
		pile.setDamage(0);
		return pile;
	}

	private static void annoncer(ServerPlayerEntity joueur, String texte) {
		joueur.inventory.markDirty();
		joueur.sendStatusMessage(new StringTextComponent(texte).mergeStyle(TextFormatting.DARK_RED), false);
		joueur.world.playSound(null, joueur.getPosition(), SoundEvents.ENTITY_WITHER_SPAWN, SoundCategory.PLAYERS, 0.5f, 1.4f);
		if (joueur.world instanceof ServerWorld)
			((ServerWorld) joueur.world).spawnParticle(ParticleTypes.SOUL, joueur.getPosX(), joueur.getPosY() + 1, joueur.getPosZ(), 40, 0.5, 0.8, 0.5, 0.05);
	}
}
