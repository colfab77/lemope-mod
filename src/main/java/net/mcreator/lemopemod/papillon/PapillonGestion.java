package net.mcreator.lemopemod.papillon;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.Util;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.block.IrisverteBlock;
import net.mcreator.lemopemod.block.IrisvioletteBlock;
import net.mcreator.lemopemod.block.IrisroseBlock;
import net.mcreator.lemopemod.block.IrisrougeBlock;
import net.mcreator.lemopemod.block.IrisorangeBlock;
import net.mcreator.lemopemod.block.IrisjauneBlock;
import net.mcreator.lemopemod.block.IrisbleuBlock;
import net.mcreator.lemopemod.block.IrisblancheBlock;
import net.mcreator.lemopemod.item.BatonpapillonnierItem;
import net.mcreator.lemopemod.item.SacochepapillonItem;
import net.mcreator.lemopemod.invocation.CoffreCarrosse;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraft.inventory.EquipmentSlotType;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.EnumSet;

/**
 * Gestion des papillons géants, sur le modèle du dragon (Bâton du Dompteur) :
 * <ul>
 * <li>Apprivoisement : fleur d'iris en main, clic droit sur un papillon sauvage (une chance sur trois par fleur).</li>
 * <li>Monture : selle en main sur un papillon apprivoisé, puis clic droit à main vide sur la version sellée.</li>
 * <li>Gestion un par un : Bâton du Papillonnier (clic droit sur le papillon, ou dans le vide pour le plus proche).</li>
 * <li>Ordres : Me suivre, Rester ici (vol stationnaire), Se promener.</li>
 * </ul>
 */
@Mod.EventBusSubscriber
public class PapillonGestion {
	public static final String MODE = "lemope_pap_mode";
	public static final int SUIVRE = 0, RESTER = 1, PROMENADE = 2;
	public static final int RAPPEL = 20, SACOCHES = 30;
	public static final String[] NOMS = {"Me suivre", "Rester ici (vol stationnaire)", "Se promener librement"};
	private static final String[] PHRASES = {"te suit de près", "reste ici en vol stationnaire", "se promène librement autour de toi"};

	/** Un papillon géant qui peut être apprivoisé (pas le boss). */
	public static boolean estGeant(Entity e) {
		return e instanceof TameableEntity && PapillonPouvoirs.espece(e) != null;
	}

	public static boolean estSelle(Entity e) {
		return e.getType().getRegistryName() != null && e.getType().getRegistryName().getPath().endsWith("selle");
	}

	public static boolean estAMoi(Entity e, PlayerEntity joueur) {
		return estGeant(e) && ((TameableEntity) e).isTamed() && ((TameableEntity) e).isOwner(joueur);
	}

	public static int mode(Entity e) {
		return e.getPersistentData().getInt(MODE);
	}

	/** Les sacoches sont rangées dans l'emplacement « torse » du papillon : l'équipement est synchronisé, donc visible par le client. */
	public static boolean aSacoches(Entity e) {
		return e instanceof LivingEntity && ((LivingEntity) e).getItemStackFromSlot(EquipmentSlotType.CHEST).getItem() == SacochepapillonItem.block;
	}

	@SubscribeEvent
	public static void mort(LivingDeathEvent event) {
		Entity e = event.getEntity();
		if (e.world.isRemote() || !estGeant(e) || !aSacoches(e))
			return;
		CoffreCarrosse.vider(e);
		e.entityDropItem(new ItemStack(SacochepapillonItem.block));
	}

	private static boolean estIris(Item i) {
		return i == IrisverteBlock.block.asItem() || i == IrisvioletteBlock.block.asItem() || i == IrisroseBlock.block.asItem()
				|| i == IrisrougeBlock.block.asItem() || i == IrisorangeBlock.block.asItem() || i == IrisjauneBlock.block.asItem()
				|| i == IrisbleuBlock.block.asItem() || i == IrisblancheBlock.block.asItem();
	}

	static void dire(PlayerEntity joueur, String texte) {
		joueur.sendStatusMessage(new StringTextComponent(texte), true);
	}

	// ---------------------------------------------------------------- comportement (un but de plus, prioritaire)
	@SubscribeEvent
	public static void arrivee(EntityJoinWorldEvent event) {
		if (event.getWorld().isRemote() || !estGeant(event.getEntity()) || !(event.getEntity() instanceof MobEntity))
			return;
		MobEntity mob = (MobEntity) event.getEntity();
		mob.goalSelector.addGoal(0, new GoalPapillon(mob));
	}

	/** Suivre de près, ou rester sur place : prend la main sur les autres buts de déplacement. */
	static class GoalPapillon extends Goal {
		private final MobEntity mob;
		private int recalcul;

		GoalPapillon(MobEntity mob) {
			this.mob = mob;
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		private TameableEntity pap() {
			return (TameableEntity) mob;
		}

		@Override
		public boolean shouldExecute() {
			int m = mode(mob);
			return pap().isTamed() && !mob.isBeingRidden() && !mob.isPassenger() && (m == SUIVRE || m == RESTER) && !mob.isSneaking();
		}

		@Override
		public boolean shouldContinueExecuting() {
			return shouldExecute();
		}

		@Override
		public void tick() {
			if (mode(mob) == RESTER) {
				mob.getNavigator().clearPath();
				mob.setMotion(0, 0, 0);
				return;
			}
			LivingEntity maitre = pap().getOwner();
			if (maitre == null || !maitre.isAlive() || maitre.isSpectator())
				return;
			double d2 = mob.getDistanceSq(maitre);
			if (mob.world != maitre.world || d2 > 48 * 48) {
				mob.setPositionAndUpdate(maitre.getPosX() + (mob.getRNG().nextDouble() - 0.5) * 4, maitre.getPosY() + 1.5,
						maitre.getPosZ() + (mob.getRNG().nextDouble() - 0.5) * 4);
				mob.getNavigator().clearPath();
				return;
			}
			mob.getLookController().setLookPositionWithEntity(maitre, 30, 30);
			if (d2 > 6 * 6) {
				if (--recalcul <= 0) {
					recalcul = 10;
					mob.getNavigator().tryMoveToXYZ(maitre.getPosX(), maitre.getPosY() + 1.5, maitre.getPosZ(), d2 > 20 * 20 ? 1.6 : 1.2);
				}
			} else if (d2 < 3.5 * 3.5) {
				mob.getNavigator().clearPath();
			}
		}
	}

	// ---------------------------------------------------------------- clics du joueur
	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void clicSurPapillon(PlayerInteractEvent.EntityInteract event) {
		Entity cible = event.getTarget();
		PlayerEntity joueur = event.getPlayer();
		if (!estGeant(cible) || event.getHand() != Hand.MAIN_HAND)
			return;
		TameableEntity pap = (TameableEntity) cible;
		boolean serveur = !event.getWorld().isRemote();
		ItemStack main = joueur.getHeldItemMainhand();
		boolean aMoi = estAMoi(cible, joueur);

		// 1. Bâton du Papillonnier : menu de ce papillon
		if (main.getItem() == BatonpapillonnierItem.block) {
			event.setCancellationResult(ActionResultType.SUCCESS);
			event.setCanceled(true);
			if (!aMoi) {
				if (serveur)
					dire(joueur, TextFormatting.GRAY + (pap.isTamed() ? "Ce papillon appartient à quelqu'un d'autre." : "Apprivoise d'abord ce papillon avec une fleur d'iris."));
			} else if (!serveur) {
				DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> PapillonOrdres.demander(cible.getEntityId()));
			}
			return;
		}
		// 2. Papillon sauvage : fleur d'iris = apprivoisement
		if (!pap.isTamed()) {
			event.setCancellationResult(ActionResultType.SUCCESS);
			event.setCanceled(true);
			if (!serveur)
				return;
			if (!estIris(main.getItem())) {
				dire(joueur, TextFormatting.YELLOW + "Pour apprivoiser ce papillon, tiens une fleur d'iris et fais clic droit dessus.");
				return;
			}
			if (!joueur.abilities.isCreativeMode)
				main.shrink(1);
			ServerWorld sw = (ServerWorld) event.getWorld();
			if (cible.world.rand.nextInt(3) == 0) {
				pap.setTamed(true);
				pap.setTamedBy(joueur);
				pap.enablePersistence();
				cible.getPersistentData().putInt(MODE, SUIVRE);
				sw.spawnParticle(ParticleTypes.HEART, cible.getPosX(), cible.getPosY() + 1.2, cible.getPosZ(), 12, 0.8, 0.6, 0.8, 0.02);
				dire(joueur, TextFormatting.GREEN + "Papillon apprivoisé ! " + TextFormatting.WHITE + "Selle en main pour le monter, Bâton du Papillonnier pour le gérer.");
			} else {
				sw.spawnParticle(ParticleTypes.SMOKE, cible.getPosX(), cible.getPosY() + 1.2, cible.getPosZ(), 8, 0.6, 0.4, 0.6, 0.01);
				dire(joueur, TextFormatting.YELLOW + "Il hésite encore… réessaie avec une autre fleur d'iris.");
			}
			return;
		}
		// 3. Papillon d'un autre joueur
		if (!aMoi) {
			event.setCancellationResult(ActionResultType.SUCCESS);
			event.setCanceled(true);
			if (serveur)
				dire(joueur, TextFormatting.GRAY + "Ce papillon appartient à quelqu'un d'autre.");
			return;
		}
		// 3b. Sacoches : poser (objet en main) ou ouvrir (accroupi, main vide)
		if (main.getItem() == SacochepapillonItem.block) {
			event.setCancellationResult(ActionResultType.SUCCESS);
			event.setCanceled(true);
			if (serveur) {
				if (!estSelle(cible))
					dire(joueur, TextFormatting.YELLOW + "Il faut d'abord seller ce papillon.");
				else if (aSacoches(cible))
					dire(joueur, TextFormatting.YELLOW + "Il porte déjà des sacoches.");
				else {
					((LivingEntity) cible).setItemStackToSlot(EquipmentSlotType.CHEST, new ItemStack(SacochepapillonItem.block));
					((MobEntity) cible).setDropChance(EquipmentSlotType.CHEST, 0.0F);
					if (!joueur.abilities.isCreativeMode)
						main.shrink(1);
					dire(joueur, TextFormatting.GREEN + "Sacoches posées. " + TextFormatting.WHITE + "Maj + clic droit à main vide pour les ouvrir.");
				}
			}
			return;
		}
		if (estSelle(cible) && aSacoches(cible) && joueur.isSneaking() && main.isEmpty()) {
			event.setCancellationResult(ActionResultType.SUCCESS);
			event.setCanceled(true);
			if (serveur)
				CoffreCarrosse.ouvrir(joueur, cible, "Sacoches du papillon");
			return;
		}
		// 4. Mon papillon sellé : clic droit à main vide (ou autre objet) = monter
		if (estSelle(cible) && !joueur.isSneaking()) {
			event.setCancellationResult(ActionResultType.SUCCESS);
			event.setCanceled(true);
			if (serveur && !cible.isBeingRidden())
				joueur.startRiding(cible);
			return;
		}
		// 5. Mon papillon pas encore sellé : on explique comment faire
		if (!estSelle(cible) && serveur && main.isEmpty() && !joueur.isSneaking())
			dire(joueur, TextFormatting.AQUA + "Pour le monter : selle en main, clic droit. Pour le gérer : Bâton du Papillonnier.");
		// (selle en main, accroupi + bâton : l'ancien comportement continue)
	}

	@SubscribeEvent
	public static void montee(EntityMountEvent event) {
		if (!event.getWorldObj().isRemote && !event.isMounting() && estGeant(event.getEntityBeingMounted()))
			event.getEntityBeingMounted().getPersistentData().putDouble("VerticalMovement", 0);
		if (event.getWorldObj().isRemote || !event.isMounting() || !(event.getEntityMounting() instanceof ServerPlayerEntity)
				|| !estGeant(event.getEntityBeingMounted()))
			return;
		ServerPlayerEntity joueur = (ServerPlayerEntity) event.getEntityMounting();
		joueur.sendMessage(new StringTextComponent(TextFormatting.GRAY + "Papillon : " + TextFormatting.WHITE + "Espace = monter, regarder vers le bas en avançant = descendre, "
				+ TextFormatting.YELLOW + "R" + TextFormatting.WHITE + " = pouvoir, Maj = mettre pied à terre."), Util.DUMMY_UUID);
	}

	// ---------------------------------------------------------------- ordres (serveur)
	public static void ordre(ServerPlayerEntity joueur, Entity e, int action) {
		if (!estAMoi(e, joueur) || joueur.getDistanceSq(e) > 160 * 160)
			return;
		if (action >= 0 && action < NOMS.length) {
			e.getPersistentData().putInt(MODE, action);
			if (e instanceof MobEntity) {
				((MobEntity) e).getNavigator().clearPath();
				((MobEntity) e).setAttackTarget(null);
			}
			dire(joueur, TextFormatting.AQUA + "Ton papillon " + TextFormatting.WHITE + PHRASES[action] + ".");
		} else if (action == SACOCHES) {
			if (aSacoches(e))
				CoffreCarrosse.ouvrir(joueur, e, "Sacoches du papillon");
			else
				dire(joueur, TextFormatting.YELLOW + "Ce papillon ne porte pas de sacoches (il faut le seller, puis poser des sacoches).");
			return;
		} else if (action == RAPPEL) {
			e.getPersistentData().putInt(MODE, SUIVRE);
			if (!e.isBeingRidden()) {
				e.setPositionAndUpdate(joueur.getPosX() + (joueur.getRNG().nextDouble() - 0.5) * 3, joueur.getPosY() + 1.5,
						joueur.getPosZ() + (joueur.getRNG().nextDouble() - 0.5) * 3);
				if (e instanceof MobEntity)
					((MobEntity) e).getNavigator().clearPath();
			}
			dire(joueur, TextFormatting.AQUA + "Ton papillon vient te rejoindre.");
		}
		envoyerEtat(joueur, e);
	}

	public static void envoyerEtat(ServerPlayerEntity joueur, Entity e) {
		Lemopemodv2Mod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> joueur), new PapillonOrdres.Etat(e.getEntityId(), mode(e)));
	}

	/** Le client demande l'ouverture du menu d'un papillon (id -1 : le plus proche de ceux qui sont à lui). */
	public static void ouvrir(ServerPlayerEntity joueur, int id) {
		Entity e = id >= 0 ? joueur.world.getEntityByID(id) : null;
		if (e == null) {
			double meilleur = 128 * 128;
			for (Entity c : joueur.world.getEntitiesWithinAABB(LivingEntity.class, joueur.getBoundingBox().grow(128), x -> estAMoi(x, joueur))) {
				double d = c.getDistanceSq(joueur);
				if (d < meilleur) {
					meilleur = d;
					e = c;
				}
			}
		}
		if (e == null || !estAMoi(e, joueur)) {
			dire(joueur, TextFormatting.RED + "Aucun de tes papillons n'est assez près.");
			return;
		}
		envoyerEtat(joueur, e);
	}
}
