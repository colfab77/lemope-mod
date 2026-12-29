package net.mcreator.lemopemod.invocation;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.event.entity.living.PotionEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.potion.Effects;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.BowItem;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.itemgroup.SquelettetabsItemGroup;
import net.mcreator.lemopemod.equilibre.Puissance;
import net.mcreator.lemopemod.chevalier.ObjetsChevaliers;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import javax.annotation.Nullable;

import java.util.List;

/**
 * De quoi affronter le Dragon squelette : l'arc d'os, laisse par le Geant (le dragon vole souvent), et le talisman qui arrete la
 * fletrissure de son souffle. Arc en volume : outils/butins_sanctuaire/armes.py, dessine par RenduPiece. Talisman : outils/offrandes/talisman.py.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class ArmesDesMorts extends Lemopemodv2ModElements.ModElement {
	private static final String FLECHE_OS = "lemope_fleche_os";
	private static final float EN_VOL = 1.3F;
	/** Creature en vol : fleches deja recues, de qui, jusqu'a quand ; et le repit avant de pouvoir etre enchainee de nouveau. */
	private static final String FLECHES = "lemope_os_fleches", FLECHES_DE = "lemope_os_de", FLECHES_FIN = "lemope_os_fin", REPIT = "lemope_os_repit";
	private static final int FLECHES_MAX = 3, MEMOIRE = 200;
	/** Au sol : 5 secondes, 2 pour un boss. Puis un repit de 10 secondes, 25 pour un boss. */
	private static final int CLOUE = 100, CLOUE_BOSS = 40, REPOS = 200, REPOS_BOSS = 500;
	public static final EntityType<ChainesOs> CHAINES = EntityType.Builder.<ChainesOs>create(ChainesOs::new, EntityClassification.MISC).size(1F, 1F)
			.setTrackingRange(96).setUpdateInterval(20).disableSerialization().immuneToFire()
			.setCustomClientFactory((spawn, w) -> new ChainesOs(ArmesDesMorts.CHAINES, w)).build("chaines_os");
	static {
		CHAINES.setRegistryName("chaines_os");
	}
	private static Item talisman;

	public ArmesDesMorts(Lemopemodv2ModElements instance) {
		super(instance, 9823);
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		elements.items.add(ArcOs::new);
		elements.items.add(() -> talisman = new Talisman());
		elements.entities.add(() -> CHAINES);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void clientLoad(FMLClientSetupEvent event) {
		net.mcreator.lemopemod.invocation.client.ChainesOsRendu.enregistrer();
	}

	private static class ArcOs extends BowItem {
		ArcOs() {
			super(ObjetsChevaliers.enPieces(new Item.Properties().group(SquelettetabsItemGroup.tab).maxDamage(1000).rarity(Rarity.RARE)));
			setRegistryName("arc_os");
		}

		@Override
		public AbstractArrowEntity customArrow(AbstractArrowEntity fleche) {
			fleche.setDamage(fleche.getDamage() + 1);
			fleche.getPersistentData().putBoolean(FLECHE_OS, true);
			return fleche;
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public void addInformation(ItemStack pile, @Nullable World world, List<ITextComponent> lignes, ITooltipFlag drapeau) {
			lignes.add(new StringTextComponent(TextFormatting.LIGHT_PURPLE + "Plus fort qu'un arc ordinaire."));
			lignes.add(new StringTextComponent(TextFormatting.GRAY + "+30 % sur une créature en l'air."));
			lignes.add(new StringTextComponent(TextFormatting.GOLD + "3 flèches sur une créature en vol :"));
			lignes.add(new StringTextComponent(TextFormatting.GOLD + "des chaînes d'os la clouent au sol."));
		}
	}

	private static class Talisman extends Item {
		Talisman() {
			super(new Item.Properties().group(SquelettetabsItemGroup.tab).maxDamage(80).rarity(Rarity.RARE));
			setRegistryName("talisman_fletrissure");
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public void addInformation(ItemStack pile, @Nullable World world, List<ITextComponent> lignes, ITooltipFlag drapeau) {
			lignes.add(new StringTextComponent(TextFormatting.LIGHT_PURPLE + "Dans ton sac, il arrête la flétrissure."));
			lignes.add(new StringTextComponent(TextFormatting.GRAY + "Il s'use à chaque fois : 80 attaques."));
		}
	}

	@SubscribeEvent
	public void enVol(LivingHurtEvent e) {
		LivingEntity v = e.getEntityLiving();
		if (!v.world.isRemote && !v.isOnGround() && !v.isInWater() && e.getSource().getImmediateSource() instanceof AbstractArrowEntity
				&& e.getSource().getImmediateSource().getPersistentData().getBoolean(FLECHE_OS)) {
			e.setAmount(e.getAmount() * EN_VOL);
			if (e.getSource().getTrueSource() instanceof PlayerEntity && v instanceof MobEntity)
				compter((PlayerEntity) e.getSource().getTrueSource(), (MobEntity) v);
		}
	}

	/** A la troisieme fleche du meme archer, les chaines sortent de terre. */
	private static void compter(PlayerEntity j, MobEntity v) {
		CompoundNBT d = v.getPersistentData();
		long t = v.world.getGameTime();
		if (v instanceof EnderDragonEntity || t < d.getLong(REPIT) || v instanceof TameableEntity && ((TameableEntity) v).isTamed())
			return;
		Vector3d sol = ChainesOs.sol(v);
		if (sol == null || v.getPosY() - sol.y < 1.5)
			return;
		int n = (t < d.getLong(FLECHES_FIN) && d.hasUniqueId(FLECHES_DE) && d.getUniqueId(FLECHES_DE).equals(j.getUniqueID()) ? d.getInt(FLECHES) : 0) + 1;
		if (n < FLECHES_MAX) {
			d.putInt(FLECHES, n);
			d.putUniqueId(FLECHES_DE, j.getUniqueID());
			d.putLong(FLECHES_FIN, t + MEMOIRE);
			j.sendStatusMessage(new StringTextComponent(TextFormatting.LIGHT_PURPLE + "Chaînes d'os : " + n + "/" + FLECHES_MAX), true);
			v.world.playSound(null, v.getPosX(), v.getPosY(), v.getPosZ(), SoundEvents.BLOCK_CHAIN_HIT, SoundCategory.PLAYERS, 1.5F, 0.7F + 0.2F * n);
			return;
		}
		boolean boss = !v.isNonBoss() || Puissance.vie(v) >= 400;
		d.remove(FLECHES);
		d.remove(FLECHES_FIN);
		d.putLong(REPIT, t + (boss ? REPOS_BOSS : REPOS));
		ChainesOs.enchainer(j, v, sol, boss ? CLOUE_BOSS : CLOUE);
		j.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Cloué au sol !"), true);
	}

	@SubscribeEvent
	public void fletrissure(PotionEvent.PotionApplicableEvent e) {
		if (e.getPotionEffect().getPotion() != Effects.WITHER || !(e.getEntityLiving() instanceof PlayerEntity) || e.getEntityLiving().world.isRemote)
			return;
		PlayerEntity j = (PlayerEntity) e.getEntityLiving();
		if (j.abilities.isCreativeMode)
			return;
		for (int i = 0; i < j.inventory.getSizeInventory(); i++) {
			ItemStack s = j.inventory.getStackInSlot(i);
			if (s.getItem() != talisman)
				continue;
			e.setResult(Event.Result.DENY);
			s.damageItem(1, j, x -> x.world.playSound(null, x.getPosition(), SoundEvents.ENTITY_ITEM_BREAK, SoundCategory.PLAYERS, 1F, 0.8F));
			return;
		}
	}
}
