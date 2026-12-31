package net.mcreator.lemopemod.oricron;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.UseAction;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.IItemTier;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.nain.MineraisNains;
import net.mcreator.lemopemod.itemgroup.EquipementItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import javax.annotation.Nullable;

import java.util.List;

/**
 * Les pouvoirs des deux armes d'oricron. Lame : chaque coup bien arme allume un eclat (cinq au plus), le clic droit les lache d'un
 * bloc en un croissant de lumiere qui traverse tout ({@link Croissant}). Lance : on la jette, elle transperce puis revient toute
 * seule dans la main ({@link LanceJetee}). L'objet ne quitte jamais l'inventaire : il ne peut pas se perdre.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class PouvoirsOricron extends Lemopemodv2ModElements.ModElement {
	private static final String ECLATS = "lemope_oricron_eclats", ECLATS_FIN = "lemope_oricron_fin";
	static final int ECLATS_MAX = 5, MEMOIRE = 400;
	/** Temps pour armer le jet de la lance, et repos le plus long (elle le raccourcit en revenant). */
	private static final int ARMER = 10, REPOS_LANCE = 120;

	public static final EntityType<Croissant> CROISSANT = EntityType.Builder.<Croissant>create(Croissant::new, EntityClassification.MISC).size(1.2F, 0.8F)
			.setTrackingRange(64).setUpdateInterval(20).setShouldReceiveVelocityUpdates(false).disableSerialization().immuneToFire()
			.setCustomClientFactory((spawn, w) -> new Croissant(PouvoirsOricron.CROISSANT, w)).build("croissant_oricron");
	public static final EntityType<LanceJetee> LANCE = EntityType.Builder.<LanceJetee>create(LanceJetee::new, EntityClassification.MISC).size(0.5F, 0.5F)
			.setTrackingRange(96).setUpdateInterval(2).setShouldReceiveVelocityUpdates(true).disableSerialization().immuneToFire()
			.setCustomClientFactory((spawn, w) -> new LanceJetee(PouvoirsOricron.LANCE, w)).build("lance_oricron_jetee");
	static {
		CROISSANT.setRegistryName("croissant_oricron");
		LANCE.setRegistryName("lance_oricron_jetee");
	}

	public PouvoirsOricron(Lemopemodv2ModElements instance) {
		super(instance, 9851);
	}

	@Override
	public void initElements() {
		elements.entities.add(() -> CROISSANT);
		elements.entities.add(() -> LANCE);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void clientLoad(FMLClientSetupEvent event) {
		net.mcreator.lemopemod.oricron.client.OricronRendus.enregistrer(event);
	}

	private static final IItemTier ORICRON = new IItemTier() {
		@Override
		public int getMaxUses() {
			return 5000;
		}

		@Override
		public float getEfficiency() {
			return 4f;
		}

		@Override
		public float getAttackDamage() {
			return 18f;
		}

		@Override
		public int getHarvestLevel() {
			return 1;
		}

		@Override
		public int getEnchantability() {
			return 2;
		}

		@Override
		public Ingredient getRepairMaterial() {
			return Ingredient.fromItems(MineraisNains.Minerai.ORICRON.lingot);
		}
	};

	// ------------------------------------------------------------------ la lame
	private static int eclats(PlayerEntity j) {
		CompoundNBT d = j.getPersistentData();
		return j.world.getGameTime() < d.getLong(ECLATS_FIN) ? d.getInt(ECLATS) : 0;
	}

	private static void eclats(PlayerEntity j, int n) {
		j.getPersistentData().putInt(ECLATS, n);
		j.getPersistentData().putLong(ECLATS_FIN, j.world.getGameTime() + MEMOIRE);
		StringBuilder t = new StringBuilder(TextFormatting.GOLD + "Oricron : " + TextFormatting.RED);
		for (int i = 0; i < ECLATS_MAX; i++)
			t.append(i == n ? TextFormatting.DARK_GRAY + "◆" : "◆");
		if (n == ECLATS_MAX)
			t.append(TextFormatting.YELLOW).append(" clic droit !");
		j.sendStatusMessage(new StringTextComponent(t.toString()), true);
	}

	public static class Lame extends SwordItem {
		public Lame() {
			super(ORICRON, 3, -2.2f, new Item.Properties().group(EquipementItemGroup.tab));
			setRegistryName("lame_oricron");
		}

		/** Avant le coup (la jauge d'attaque n'est pas encore repartie de zero) : seul un coup bien arme allume un eclat. */
		@Override
		public boolean onLeftClickEntity(ItemStack s, PlayerEntity j, net.minecraft.entity.Entity cible) {
			if (!j.world.isRemote && cible instanceof LivingEntity && cible.isAlive() && j.getCooledAttackStrength(0.5F) > 0.9F) {
				int n = Math.min(ECLATS_MAX, eclats(j) + 1);
				eclats(j, n);
				j.world.playSound(null, j.getPosX(), j.getPosY(), j.getPosZ(), SoundEvents.BLOCK_NOTE_BLOCK_CHIME, SoundCategory.PLAYERS, 0.5F, 0.7F + 0.2F * n);
			}
			return false;
		}

		@Override
		public ActionResult<ItemStack> onItemRightClick(World w, PlayerEntity j, Hand main) {
			ItemStack s = j.getHeldItem(main);
			if (w.isRemote)
				return ActionResult.resultConsume(s);
			int n = eclats(j);
			if (n == 0) {
				j.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "La lame est froide : chaque coup bien armé allume un éclat."), true);
				return ActionResult.resultFail(s);
			}
			eclats(j, 0);
			Croissant c = new Croissant(CROISSANT, w);
			c.lancer(j, n, s);
			w.addEntity(c);
			j.getCooldownTracker().setCooldown(this, 15);
			s.damageItem(2, j, x -> x.sendBreakAnimation(main));
			j.swing(main, true);
			w.playSound(null, j.getPosX(), j.getPosY(), j.getPosZ(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1.5F, 0.6F);
			w.playSound(null, j.getPosX(), j.getPosY(), j.getPosZ(), SoundEvents.ITEM_TRIDENT_RIPTIDE_1, SoundCategory.PLAYERS, 0.6F + 0.1F * n, 1.5F - 0.1F * n);
			return ActionResult.resultConsume(s);
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> l, ITooltipFlag f) {
			l.add(new StringTextComponent(TextFormatting.RED + "Chaque coup bien armé allume un éclat (5 au plus)."));
			l.add(new StringTextComponent(TextFormatting.GOLD + "Clic droit : lâche-les en un croissant de lumière"));
			l.add(new StringTextComponent(TextFormatting.GOLD + "qui traverse tous les ennemis. Plus d'éclats, plus fort."));
		}
	}

	// ------------------------------------------------------------------ la lance
	public static class Lance extends SwordItem {
		public Lance() {
			super(ORICRON, 3, -2.4f, new Item.Properties().group(EquipementItemGroup.tab));
			setRegistryName("lanceoricron");
		}

		@Override
		public UseAction getUseAction(ItemStack s) {
			return UseAction.SPEAR;
		}

		@Override
		public int getUseDuration(ItemStack s) {
			return 72000;
		}

		@Override
		public ActionResult<ItemStack> onItemRightClick(World w, PlayerEntity j, Hand main) {
			j.setActiveHand(main);
			return ActionResult.resultConsume(j.getHeldItem(main));
		}

		@Override
		public void onPlayerStoppedUsing(ItemStack s, World w, LivingEntity e, int reste) {
			if (!(e instanceof PlayerEntity) || getUseDuration(s) - reste < ARMER)
				return;
			PlayerEntity j = (PlayerEntity) e;
			j.getCooldownTracker().setCooldown(this, REPOS_LANCE);
			if (w.isRemote)
				return;
			Hand main = j.getActiveHand();
			LanceJetee l = new LanceJetee(LANCE, w);
			l.lancer(j, s);
			w.addEntity(l);
			s.damageItem(1, j, x -> x.sendBreakAnimation(main));
			j.swing(main, true);
			w.playSound(null, j.getPosX(), j.getPosY(), j.getPosZ(), SoundEvents.ITEM_TRIDENT_THROW, SoundCategory.PLAYERS, 1.2F, 0.8F);
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> l, ITooltipFlag f) {
			l.add(new StringTextComponent(TextFormatting.GOLD + "Garde le clic droit, puis lâche : la lance part,"));
			l.add(new StringTextComponent(TextFormatting.GOLD + "transperce les ennemis et revient dans ta main."));
			l.add(new StringTextComponent(TextFormatting.GRAY + "Elle blesse aussi au retour. Allonge : 5 blocs."));
		}
	}

	/** Le sens du regard, en angles de fleche : le modele pointe vers +z quand les deux sont nuls. */
	static void orienter(net.minecraft.entity.Entity e, Vector3d v) {
		e.rotationYaw = (float) Math.toDegrees(Math.atan2(v.x, v.z));
		e.rotationPitch = (float) Math.toDegrees(Math.atan2(v.y, Math.sqrt(v.x * v.x + v.z * v.z)));
	}
}
