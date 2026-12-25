package net.mcreator.lemopemod.invocation;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.event.entity.living.PotionEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.potion.Effects;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemModelsProperties;
import net.minecraft.item.Item;
import net.minecraft.item.IItemPropertyGetter;
import net.minecraft.item.BowItem;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.itemgroup.SquelettetabsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import javax.annotation.Nullable;

import java.util.List;

/**
 * De quoi affronter le Dragon squelette : l'arc d'os, laisse par le Geant (le dragon vole souvent), et le talisman qui arrete la
 * fletrissure de son souffle. Icones : outils/offrandes/arc_talisman.py.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class ArmesDesMorts extends Lemopemodv2ModElements.ModElement {
	private static final String FLECHE_OS = "lemope_fleche_os";
	private static final float EN_VOL = 1.3F;
	private static BowItem arc;
	private static Item talisman;

	public ArmesDesMorts(Lemopemodv2ModElements instance) {
		super(instance, 9823);
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> arc = new ArcOs());
		elements.items.add(() -> talisman = new Talisman());
	}

	private static class ArcOs extends BowItem {
		ArcOs() {
			super(new Item.Properties().group(SquelettetabsItemGroup.tab).maxDamage(600).rarity(Rarity.RARE));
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
				&& e.getSource().getImmediateSource().getPersistentData().getBoolean(FLECHE_OS))
			e.setAmount(e.getAmount() * EN_VOL);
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

	/** L'arc se tend comme un arc normal (ItemModelsProperties.registerProperty n'est pas public : reflexion, comme pour l'arc de la Sylve). */
	@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class Client {
		private static void propriete(String nom, IItemPropertyGetter g) {
			try {
				ObfuscationReflectionHelper.findMethod(ItemModelsProperties.class, "func_239418_a_", Item.class, ResourceLocation.class,
						IItemPropertyGetter.class).invoke(null, arc, new ResourceLocation(nom), g);
			} catch (Exception ex) {
				org.apache.logging.log4j.LogManager.getLogger().warn("Arc d'os : propriete " + nom + " non enregistree", ex);
			}
		}

		@SubscribeEvent
		public static void proprietes(FMLClientSetupEvent event) {
			event.enqueueWork(() -> {
				propriete("pull", (s, w, e) -> e == null || e.getActiveItemStack() != s ? 0F : (s.getUseDuration() - e.getItemInUseCount()) / 20F);
				propriete("pulling", (s, w, e) -> e != null && e.isHandActive() && e.getActiveItemStack() == s ? 1F : 0F);
			});
		}
	}
}
