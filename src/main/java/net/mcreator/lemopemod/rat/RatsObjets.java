package net.mcreator.lemopemod.rat;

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
import net.minecraft.entity.EntityType;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.itemgroup.TribuRatsItemGroup;

import javax.annotation.Nullable;

import java.util.function.Supplier;
import java.util.List;

/** Objets de la tribu : le raton de monte (rat geant) et l'oeuf de vautour de guerre, qui donnent une monture apprivoisee. */
public class RatsObjets {
	public static class Eclosion extends Item {
		private final Supplier<EntityType<? extends RatTribuEntity>> type;
		private final String aide;

		public Eclosion(String nom, Supplier<EntityType<? extends RatTribuEntity>> type, String aide) {
			super(new Item.Properties().group(TribuRatsItemGroup.tab).maxStackSize(16).rarity(Rarity.RARE));
			this.type = type;
			this.aide = aide;
			setRegistryName(nom);
		}

		@Override
		public void addInformation(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
			tooltip.add(new StringTextComponent(TextFormatting.GRAY + this.aide));
			tooltip.add(new StringTextComponent(TextFormatting.DARK_AQUA + "Se gère avec le Bâton du Dompteur (comme le dragon)."));
		}

		@Override
		public ActionResultType onItemUse(ItemUseContext ctx) {
			World w = ctx.getWorld();
			PlayerEntity joueur = ctx.getPlayer();
			if (w.isRemote || joueur == null)
				return ActionResultType.SUCCESS;
			BlockPos p = ctx.getPos().offset(ctx.getFace());
			RatTribuEntity e = this.type.get().create(w);
			if (e == null)
				return ActionResultType.FAIL;
			e.setLocationAndAngles(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, joueur.rotationYaw + 180F, 0F);
			e.onInitialSpawn((ServerWorld) w, w.getDifficultyForLocation(p), SpawnReason.BREEDING, null, null);
			e.apprivoiser(joueur);
			w.addEntity(e);
			((ServerWorld) w).spawnParticle(ParticleTypes.HAPPY_VILLAGER, e.getPosX(), e.getPosY() + 1, e.getPosZ(), 20, 0.6, 0.6, 0.6, 0);
			w.playSound(null, p, SoundEvents.ENTITY_TURTLE_EGG_HATCH, SoundCategory.NEUTRAL, 1F, 0.8F);
			joueur.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Ta nouvelle monture ! Clic droit pour la chevaucher, Bâton du Dompteur pour lui donner des ordres."), true);
			if (!joueur.abilities.isCreativeMode)
				ctx.getItem().shrink(1);
			return ActionResultType.CONSUME;
		}
	}
}
