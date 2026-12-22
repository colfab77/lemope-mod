package net.mcreator.lemopemod.exsangue;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.DamageSource;
import net.minecraft.item.SwordItem;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemTier;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.vampire.VampireNoble;
import net.mcreator.lemopemod.itemgroup.CreaturesItemGroup;

import javax.annotation.Nullable;

import java.util.List;

/** Le pieu arrache au coeur du Premier-Ne : il rend un peu de vie a chaque coup et transperce les morts-vivants et les vampires. */
public class PieuPremierNe extends SwordItem {
	private static final float CONTRE_LES_MORTS = 7F;

	PieuPremierNe() {
		super(ItemTier.NETHERITE, 4, -2.2F, new Item.Properties().group(CreaturesItemGroup.tab).rarity(Rarity.EPIC).isImmuneToFire());
		setRegistryName("pieu_premier_ne");
	}

	@Override
	public boolean hitEntity(ItemStack pile, LivingEntity cible, LivingEntity porteur) {
		if (!porteur.world.isRemote) {
			porteur.heal(1F);
			if (cible.isAlive() && (cible.isEntityUndead() || cible instanceof VampireNoble)) {
				cible.hurtResistantTime = 0;
				cible.attackEntityFrom(DamageSource.causeIndirectMagicDamage(porteur, porteur), CONTRE_LES_MORTS);
				((ServerWorld) porteur.world).spawnParticle(ExsangueEntity.SANG, cible.getPosX(), cible.getPosYHeight(0.6), cible.getPosZ(), 18, 0.3, 0.4, 0.3, 0);
			}
		}
		return super.hitEntity(pile, cible, porteur);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void addInformation(ItemStack stack, @Nullable World world, List<ITextComponent> lignes, ITooltipFlag flag) {
		lignes.add(new StringTextComponent(TextFormatting.DARK_RED + "Il bat encore, comme un cœur."));
		lignes.add(new StringTextComponent(TextFormatting.GRAY + "Chaque coup te rend un demi-cœur."));
		lignes.add(new StringTextComponent(TextFormatting.GRAY + "Transperce les morts-vivants et les vampires."));
	}
}
