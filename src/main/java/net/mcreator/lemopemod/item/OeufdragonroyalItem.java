package net.mcreator.lemopemod.item;

import net.minecraftforge.registries.ObjectHolder;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ActionResultType;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.itemgroup.SquelettetabsItemGroup;
import net.mcreator.lemopemod.entity.DragonroyalmontureEntity;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import javax.annotation.Nullable;

import java.util.List;

/** Oeuf du Dragon Squelette Royal : tombe du boss. Pose-le au sol, il eclot et le dragon est a toi. */
@Lemopemodv2ModElements.ModElement.Tag
public class OeufdragonroyalItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:oeufdragonroyal")
	public static final Item block = null;

	public OeufdragonroyalItem(Lemopemodv2ModElements instance) {
		super(instance, 1143);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> new ItemCustom());
	}

	public static class ItemCustom extends Item {
		public ItemCustom() {
			super(new Item.Properties().group(SquelettetabsItemGroup.tab).maxStackSize(1).rarity(Rarity.EPIC).isImmuneToFire());
			setRegistryName("oeufdragonroyal");
		}

		@Override
		public void addInformation(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
			if (stack.hasTag() && stack.getTag().contains("Ame")) {
				int c = (int) (stack.getTag().getCompound("Ame").getInt("Age") * 100L / DragonroyalmontureEntity.ADULTE);
				tooltip.add(new StringTextComponent(TextFormatting.DARK_AQUA + "L'âme de ton dragon (croissance " + c + " %)."));
				tooltip.add(new StringTextComponent(TextFormatting.GRAY + "Pose-le au sol pour le faire renaître."));
			} else {
				tooltip.add(new StringTextComponent(TextFormatting.DARK_AQUA + "Pose-le au sol : ton propre dragon en sortira."));
			}
		}

		@Override
		public ActionResultType onItemUse(ItemUseContext ctx) {
			World world = ctx.getWorld();
			PlayerEntity joueur = ctx.getPlayer();
			if (joueur == null)
				return ActionResultType.PASS;
			if (world.isRemote)
				return ActionResultType.SUCCESS;
			BlockPos pos = ctx.getPos().offset(ctx.getFace());
			DragonroyalmontureEntity.Monture dragon = new DragonroyalmontureEntity.Monture(DragonroyalmontureEntity.entity, world);
			dragon.setLocationAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, joueur.rotationYaw + 180, 0);
			ItemStack oeuf = ctx.getItem();
			boolean ame = oeuf.hasTag() && oeuf.getTag().contains("Ame");
			if (ame) {
				net.minecraft.nbt.CompoundNBT t = oeuf.getTag().getCompound("Ame");
				if (t.hasUniqueId("Maitre") && !t.getUniqueId("Maitre").equals(joueur.getUniqueID())) {
					joueur.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Cette âme ne répond qu'à son maître."), true);
					return ActionResultType.FAIL;
				}
				dragon.restaurer(t);
			}
			dragon.setTamedBy(joueur);
			dragon.setHealth(dragon.getMaxHealth());
			world.addEntity(dragon);
			((ServerWorld) world).spawnParticle(ParticleTypes.SOUL, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 40, 0.5, 0.5, 0.5, 0.05);
			world.playSound(null, pos, SoundEvents.ENTITY_TURTLE_EGG_HATCH, SoundCategory.NEUTRAL, 1.0F, 0.6F);
			world.playSound(null, pos, SoundEvents.ENTITY_ENDER_DRAGON_GROWL, SoundCategory.NEUTRAL, 0.4F, 1.8F);
			joueur.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD
					+ (ame ? "Ton dragon renaît de ses cendres d'âmes !" : "Un Dragon Squelette Royal est né. Nourris-le d'os pour qu'il grandisse !")), true);
			if (!joueur.abilities.isCreativeMode)
				ctx.getItem().shrink(1);
			return ActionResultType.CONSUME;
		}
	}
}
