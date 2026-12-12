package net.mcreator.lemopemod.item;

import net.minecraftforge.registries.ObjectHolder;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;

import net.mcreator.lemopemod.itemgroup.MajbiomeItemGroup;
import net.mcreator.lemopemod.itemgroup.EquipementItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Coeur du Grand Yeti (butin du boss). Clic droit : la force du yeti pendant 90 s
 * (Force, Resistance, plus de lenteur ni de faim de froid). Il n'est pas consomme ; recharge 3 minutes.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class CoeurYetiItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:coeur_yeti")
	public static final Item block = null;

	public CoeurYetiItem(Lemopemodv2ModElements instance) {
		super(instance, 9204);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> new ItemCustom());
	}

	public static class ItemCustom extends Item {
		public ItemCustom() {
			super(new Item.Properties().group(EquipementItemGroup.tab).maxStackSize(1).rarity(Rarity.EPIC));
			setRegistryName("coeur_yeti");
		}

		@Override
		public boolean hasEffect(ItemStack stack) {
			return true;
		}

		@Override
		public void addInformation(ItemStack stack, World world, java.util.List<net.minecraft.util.text.ITextComponent> list,
				net.minecraft.client.util.ITooltipFlag flag) {
			list.add(new StringTextComponent(TextFormatting.AQUA + "Il bat encore, froid comme la glace"));
			list.add(new StringTextComponent(TextFormatting.GRAY + "Clic droit : force du yéti pendant 90 s"));
			list.add(new StringTextComponent(TextFormatting.GRAY + "(Force, Résistance, ignore la lenteur)"));
			list.add(new StringTextComponent(TextFormatting.DARK_GRAY + "Recharge : 3 minutes"));
		}

		@Override
		public ActionResult<ItemStack> onItemRightClick(World world, PlayerEntity p, Hand hand) {
			ItemStack stack = p.getHeldItem(hand);
			if (world instanceof ServerWorld) {
				p.removePotionEffect(Effects.SLOWNESS);
				p.removePotionEffect(Effects.MINING_FATIGUE);
				p.addPotionEffect(new EffectInstance(Effects.STRENGTH, 1800, 0));
				p.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 1800, 0));
				((ServerWorld) world).spawnParticle(ParticleTypes.ITEM_SNOWBALL, p.getPosX(), p.getPosY() + 1, p.getPosZ(), 30, 0.6, 0.8, 0.6, 0.1);
				world.playSound(null, p.getPosition(), SoundEvents.ENTITY_POLAR_BEAR_WARNING, SoundCategory.PLAYERS, 1f, 0.8f);
				p.getCooldownTracker().setCooldown(this, 3600);
			}
			return ActionResult.resultSuccess(stack);
		}
	}
}
