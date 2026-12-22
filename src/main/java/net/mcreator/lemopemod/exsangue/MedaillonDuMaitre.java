package net.mcreator.lemopemod.exsangue;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.MathHelper;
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
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.itemgroup.CreaturesItemGroup;

import javax.annotation.Nullable;

import java.util.List;

/** Le medaillon du Maitre : clic droit, on se defait en chauves-souris et on reapparait plus loin, invisible quelques secondes. */
public class MedaillonDuMaitre extends Item {
	private static final double PORTEE = 12;
	private static final int RECHARGE = 300, INVISIBLE = 80;

	MedaillonDuMaitre() {
		super(new Item.Properties().group(CreaturesItemGroup.tab).maxStackSize(1).rarity(Rarity.EPIC).isImmuneToFire());
		setRegistryName("medaillon_du_maitre");
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World monde, PlayerEntity joueur, Hand main) {
		ItemStack pile = joueur.getHeldItem(main);
		if (monde.isRemote)
			return ActionResult.resultSuccess(pile);
		Vector3d oeil = joueur.getEyePosition(1F), sens = joueur.getLookVec();
		RayTraceResult vue = monde.rayTraceBlocks(new RayTraceContext(oeil, oeil.add(sens.scale(PORTEE)), RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, joueur));
		double max = vue.getHitVec().distanceTo(oeil) - 0.6;
		Vector3d depart = joueur.getPositionVec();
		for (double d = max; d >= 2; d -= 1) {
			Vector3d p = oeil.add(sens.scale(d));
			// attemptTeleport descend jusqu'au sol : on refuse de tomber de plus de 5 blocs
			if (!joueur.attemptTeleport(p.x, MathHelper.floor(p.y), p.z, false))
				continue;
			if (joueur.getPosY() < p.y - 5) {
				joueur.setPositionAndUpdate(depart.x, depart.y, depart.z);
				continue;
			}
			nuee((ServerWorld) monde, depart);
			nuee((ServerWorld) monde, joueur.getPositionVec());
			joueur.fallDistance = 0;
			joueur.addPotionEffect(new EffectInstance(Effects.INVISIBILITY, INVISIBLE, 0, false, false, true));
			monde.playSound(null, joueur.getPosition(), SoundEvents.ENTITY_BAT_TAKEOFF, SoundCategory.PLAYERS, 1F, 0.7F);
			joueur.getCooldownTracker().setCooldown(this, RECHARGE);
			return ActionResult.resultSuccess(pile);
		}
		joueur.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "Pas de place pour réapparaître par là."), true);
		return ActionResult.resultFail(pile);
	}

	private static void nuee(ServerWorld sw, Vector3d p) {
		sw.spawnParticle(ParticleTypes.LARGE_SMOKE, p.x, p.y + 1, p.z, 24, 0.4, 0.7, 0.4, 0.02);
		sw.spawnParticle(ExsangueEntity.SANG, p.x, p.y + 1, p.z, 12, 0.4, 0.7, 0.4, 0);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void addInformation(ItemStack stack, @Nullable World world, List<ITextComponent> lignes, ITooltipFlag flag) {
		lignes.add(new StringTextComponent(TextFormatting.DARK_RED + "Il est froid, même en plein soleil."));
		lignes.add(new StringTextComponent(TextFormatting.GRAY + "Clic droit : tu files là où tu regardes (12 blocs),"));
		lignes.add(new StringTextComponent(TextFormatting.GRAY + "invisible pendant 4 secondes. Recharge : 15 secondes."));
	}
}
