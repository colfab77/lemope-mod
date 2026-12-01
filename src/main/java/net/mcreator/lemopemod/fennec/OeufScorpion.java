package net.mcreator.lemopemod.fennec;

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
import net.minecraft.entity.SpawnReason;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.itemgroup.ClanFennecsItemGroup;

import javax.annotation.Nullable;

import java.util.List;

/** Oeuf de scorpion (os ou braise) : pose au sol, il eclot et le petit scorpion geant est a toi. */
public class OeufScorpion extends Item {
	private final int souche;

	public OeufScorpion(String nom, int souche) {
		super(new Item.Properties().group(ClanFennecsItemGroup.tab).maxStackSize(16).rarity(Rarity.RARE));
		this.souche = souche;
		setRegistryName(nom);
	}

	@Override
	public void addInformation(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
		tooltip.add(new StringTextComponent(TextFormatting.GRAY + "Pose-le au sol : il éclot et devient ton scorpion. Selle pour le monter, coffre pour les sacoches."));
		tooltip.add(new StringTextComponent(TextFormatting.DARK_AQUA + "Se gère avec le Bâton du Dompteur."));
	}

	@Override
	public ActionResultType onItemUse(ItemUseContext ctx) {
		World w = ctx.getWorld();
		PlayerEntity joueur = ctx.getPlayer();
		if (w.isRemote || joueur == null)
			return ActionResultType.SUCCESS;
		BlockPos p = ctx.getPos().offset(ctx.getFace());
		Scorpion s = FennecsClan.scorpion.create(w);
		if (s == null)
			return ActionResultType.FAIL;
		s.setLocationAndAngles(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, joueur.rotationYaw + 180F, 0F);
		s.onInitialSpawn((ServerWorld) w, w.getDifficultyForLocation(p), SpawnReason.BREEDING, null, null);
		s.setVariante(this.souche);
		s.apprivoiser(joueur);
		w.addEntity(s);
		((ServerWorld) w).spawnParticle(this.souche == Scorpion.BRAISE ? ParticleTypes.FLAME : ParticleTypes.WHITE_ASH, s.getPosX(), s.getPosY() + 0.6,
				s.getPosZ(), 30, 0.8, 0.4, 0.8, 0.02);
		w.playSound(null, p, SoundEvents.ENTITY_TURTLE_EGG_HATCH, SoundCategory.NEUTRAL, 1F, 0.6F);
		joueur.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Ton scorpion est né ! Selle en main pour le seller."), true);
		if (!joueur.abilities.isCreativeMode)
			ctx.getItem().shrink(1);
		return ActionResultType.CONSUME;
	}
}
