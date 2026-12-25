package net.mcreator.lemopemod.plante;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResultType;
import net.minecraft.item.ItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.itemgroup.CreaturesItemGroup;

import java.util.List;

/** La bouture de Piquant, un enfant du Vieux Geant (Enfant) : plantee sur un sol, elle devient un cactus gardien. */
public class BoutureObjet extends Item {
	public BoutureObjet() {
		super(new Item.Properties().group(CreaturesItemGroup.tab).maxStackSize(16));
		setRegistryName("bouture_de_piquant");
	}

	@Override
	public String getTranslationKey(ItemStack s) {
		return super.getTranslationKey(s) + "." + Enfant.de(s).id;
	}

	@Override
	public ActionResultType onItemUse(ItemUseContext c) {
		World monde = c.getWorld();
		BlockPos p = c.getPos().up();
		PlayerEntity joueur = c.getPlayer();
		if (joueur == null || c.getFace() != Direction.UP || !monde.isAirBlock(p) || !monde.isAirBlock(p.up())
				|| !monde.getBlockState(c.getPos()).isSolidSide(monde, c.getPos(), Direction.UP))
			return ActionResultType.FAIL;
		if (monde.isRemote)
			return ActionResultType.SUCCESS;
		ItemStack s = c.getItem();
		GardienPiquant g = PlantesVivantes.gardien.create(monde);
		g.setLocationAndAngles(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, joueur.rotationYaw + 180, 0);
		g.planter(joueur, s.hasTag() ? s.getTag().getInt("Croissance") : 0, Enfant.de(s));
		monde.addEntity(g);
		monde.playSound(null, p, SoundEvents.BLOCK_GRASS_PLACE, SoundCategory.NEUTRAL, 1F, 0.8F);
		((ServerWorld) monde).spawnParticle(net.minecraft.particles.ParticleTypes.HAPPY_VILLAGER, p.getX() + 0.5, p.getY() + 0.4, p.getZ() + 0.5, 12, 0.3, 0.3, 0.3, 0);
		joueur.sendStatusMessage(new StringTextComponent(TextFormatting.GREEN + Enfant.de(s).il + " prend racine. Donne-lui de l'eau pour grandir."), true);
		if (!joueur.abilities.isCreativeMode)
			s.shrink(1);
		return ActionResultType.CONSUME;
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void addInformation(ItemStack s, World monde, List<ITextComponent> lignes, ITooltipFlag drapeau) {
		int c = s.hasTag() ? s.getTag().getInt("Croissance") : 0;
		lignes.add(new StringTextComponent(TextFormatting.GRAY + "Un enfant du Vieux Géant. Plante-le chez toi, arrose-le :"));
		lignes.add(new StringTextComponent(TextFormatting.GRAY + "il gardera ta maison comme tu as gardé les siens."));
		for (String l : Enfant.de(s).pouvoir.split("(?<=\\.) "))
			lignes.add(new StringTextComponent(TextFormatting.GOLD + l));
		if (c > 0)
			lignes.add(new StringTextComponent(TextFormatting.GREEN + "A déjà grandi à " + c * 100 / GardienPiquant.ADULTE + " %"));
	}
}
