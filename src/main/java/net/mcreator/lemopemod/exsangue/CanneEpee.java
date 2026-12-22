package net.mcreator.lemopemod.exsangue;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResult;
import net.minecraft.item.SwordItem;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemTier;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.itemgroup.CreaturesItemGroup;

import javax.annotation.Nullable;

import java.util.List;

/** La canne-epee du Vicomte : une lame rapide ; clic droit au sol, une fente qui transperce ce qui est devant. */
public class CanneEpee extends SwordItem {
	private static final int RECHARGE = 80;
	private static final double ALLONGE = 4.5;
	private static final float FENTE = 9F;

	CanneEpee() {
		super(ItemTier.DIAMOND, 3, -1.8F, new Item.Properties().group(CreaturesItemGroup.tab).rarity(Rarity.RARE));
		setRegistryName("canne_epee");
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World monde, PlayerEntity joueur, Hand main) {
		ItemStack pile = joueur.getHeldItem(main);
		if (!joueur.isOnGround())
			return ActionResult.resultPass(pile);
		Vector3d sens = new Vector3d(-MathHelper.sin(joueur.rotationYaw * ((float) Math.PI / 180F)), 0, MathHelper.cos(joueur.rotationYaw * ((float) Math.PI / 180F)));
		joueur.addVelocity(sens.x * 1.1, 0.15, sens.z * 1.1);
		joueur.getCooldownTracker().setCooldown(this, RECHARGE);
		if (!monde.isRemote) {
			monde.playSound(null, joueur.getPosition(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1F, 1.4F);
			Vector3d de = joueur.getPositionVec();
			for (LivingEntity c : monde.getEntitiesWithinAABB(LivingEntity.class, joueur.getBoundingBox().grow(ALLONGE, 1, ALLONGE),
					x -> x != joueur && x.isAlive() && !x.isOnSameTeam(joueur) && !joueur.isRidingSameEntity(x))) {
				Vector3d v = c.getPositionVec().subtract(de).mul(1, 0, 1);
				if (v.lengthSquared() < ALLONGE * ALLONGE && (v.lengthSquared() < 1 || v.normalize().dotProduct(sens) > 0.8) && joueur.canEntityBeSeen(c))
					c.attackEntityFrom(DamageSource.causePlayerDamage(joueur), FENTE);
			}
			pile.damageItem(1, joueur, p -> p.sendBreakAnimation(main));
		}
		return ActionResult.resultSuccess(pile);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void addInformation(ItemStack stack, @Nullable World world, List<ITextComponent> lignes, ITooltipFlag flag) {
		lignes.add(new StringTextComponent(TextFormatting.DARK_RED + "Une canne de bal. Enfin, presque."));
		lignes.add(new StringTextComponent(TextFormatting.GRAY + "Clic droit au sol : une fente qui transperce"));
		lignes.add(new StringTextComponent(TextFormatting.GRAY + "tout ce qui est devant toi. Recharge : 4 secondes."));
	}
}
