package net.mcreator.lemopemod.familier;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.horse.AbstractHorseEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.ui.LemopeMenu;
import net.mcreator.lemopemod.invocation.Invocations;
import net.mcreator.lemopemod.dragon.FamilierGerable;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.UUID;

/**
 * Orbe des liens (retour du 16 decembre 2026) : les familiers et montures ne prennent pas les portails.
 * Clic droit avec l'orbe vide sur un de SES familiers = il entre dans l'orbe (vie, nom, sacoches, equipement gardes).
 * Clic droit avec l'orbe habitee = il ressort, dans n'importe quelle dimension. L'orbe vide revient dans la main.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Familiers extends Lemopemodv2ModElements.ModElement {
	public static Item orbe, orbePleine, sac;
	public static ContainerType<SacDesLiens.Menu> menuSac;

	public Familiers(Lemopemodv2ModElements instance) {
		super(instance, 9440);
		menuSac = LemopeMenu.register("sac_des_liens_menu", SacDesLiens.Menu::new);
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> orbe = new OrbeDesLiens("orbe_des_liens", false));
		elements.items.add(() -> orbePleine = new OrbeDesLiens("orbe_des_liens_pleine", true));
		elements.items.add(() -> sac = new SacDesLiens());
	}

	/** Ce familier (apprivoise, monture, invocation, dragon...) est-il a ce joueur ? */
	public static boolean estAMoi(Entity e, PlayerEntity joueur) {
		UUID moi = joueur.getUniqueID();
		if (e instanceof TameableEntity && ((TameableEntity) e).isTamed() && moi.equals(((TameableEntity) e).getOwnerId()))
			return true;
		if (e instanceof AbstractHorseEntity && ((AbstractHorseEntity) e).isTame() && moi.equals(((AbstractHorseEntity) e).getOwnerUniqueId()))
			return true;
		if (e instanceof FamilierGerable && e instanceof LivingEntity && ((FamilierGerable) e).estMaitre(joueur))
			return true;
		return Invocations.estMaitre(e, joueur);
	}

	// Avant tous les autres clics (s'asseoir, monter, ouvrir un menu) : avec l'orbe vide en main, le clic sert a capturer.
	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public void clicPrecis(PlayerInteractEvent.EntityInteractSpecific event) {
		if (clic(event.getPlayer(), event.getTarget(), event.getItemStack(), event.getHand())) {
			event.setCancellationResult(ActionResultType.SUCCESS);
			event.setCanceled(true);
		}
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public void clic(PlayerInteractEvent.EntityInteract event) {
		if (clic(event.getPlayer(), event.getTarget(), event.getItemStack(), event.getHand())) {
			event.setCancellationResult(ActionResultType.SUCCESS);
			event.setCanceled(true);
		}
	}

	/** @return vrai si le clic est pris par l'orbe. */
	private static boolean clic(PlayerEntity joueur, Entity cible, ItemStack stack, Hand main) {
		if (orbe == null || stack.getItem() != orbe || !(cible instanceof LivingEntity) || cible instanceof PlayerEntity)
			return false;
		if (joueur.world.isRemote())
			return true;
		if (!cible.isAlive())
			return true; // deja capture par l'autre clic du meme geste
		if (!estAMoi(cible, joueur)) {
			dire(joueur, TextFormatting.GRAY + "L'orbe n'accueille que tes propres familiers et montures.");
			return true;
		}
		for (Entity p : cible.getPassengers())
			if (p instanceof PlayerEntity) {
				dire(joueur, TextFormatting.YELLOW + (p == joueur ? "Descends d'abord de ta monture." : "Quelqu'un est assis dessus."));
				return true;
			}
		capturer(joueur, (LivingEntity) cible, stack, main);
		return true;
	}

	private static void capturer(PlayerEntity joueur, LivingEntity cible, ItemStack stack, Hand main) {
		cible.removePassengers();
		cible.stopRiding();
		if (cible instanceof MobEntity && ((MobEntity) cible).getLeashed())
			((MobEntity) cible).clearLeashed(true, true);
		CompoundNBT donnees = new CompoundNBT();
		if (!cible.writeUnlessRemoved(donnees)) {
			dire(joueur, TextFormatting.RED + "Ce familier ne tient pas dans l'orbe.");
			return;
		}
		ItemStack pleine = new ItemStack(orbePleine);
		CompoundNBT f = pleine.getOrCreateChildTag(OrbeDesLiens.TAG);
		f.put("Entite", donnees);
		f.putString("Nom", cible.getDisplayName().getString());
		f.putFloat("Vie", cible.getHealth());
		f.putFloat("VieMax", cible.getMaxHealth());
		ServerWorld sw = (ServerWorld) joueur.world;
		sw.spawnParticle(ParticleTypes.PORTAL, cible.getPosX(), cible.getPosY() + cible.getHeight() / 2, cible.getPosZ(), 60,
				cible.getWidth() / 2, cible.getHeight() / 2, cible.getWidth() / 2, 0.3);
		sw.spawnParticle(ParticleTypes.END_ROD, cible.getPosX(), cible.getPosY() + cible.getHeight() / 2, cible.getPosZ(), 15, 0.3, 0.3, 0.3,
				0.05);
		joueur.world.playSound(null, cible.getPosition(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1F, 1.4F);
		cible.remove();
		stack.shrink(1);
		if (stack.isEmpty())
			joueur.setHeldItem(main, pleine);
		else if (!joueur.inventory.addItemStackToInventory(pleine))
			joueur.dropItem(pleine, false);
		dire(joueur, TextFormatting.AQUA + f.getString("Nom") + " entre dans l'orbe. Clic droit sur un bloc pour le faire sortir.");
	}

	static void dire(PlayerEntity joueur, String texte) {
		joueur.sendStatusMessage(new StringTextComponent(texte), true);
	}
}
