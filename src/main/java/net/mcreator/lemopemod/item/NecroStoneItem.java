
package net.mcreator.lemopemod.item;

import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.client.util.ITooltipFlag;
import javax.annotation.Nullable;
import java.util.List;

import net.minecraftforge.registries.ObjectHolder;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.procedures.MananecromancienProcedure;
import net.mcreator.lemopemod.magie.Ctx;
import net.mcreator.lemopemod.itemgroup.PierresMagiquesItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;


@Lemopemodv2ModElements.ModElement.Tag
public class NecroStoneItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:necro_stone")
	public static final Item block = null;

	public NecroStoneItem(Lemopemodv2ModElements instance) {
		super(instance, 1090);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> new ItemCustom());
	}

	public static class ItemCustom extends Item {
		private static final int RAYON = 7;

		public ItemCustom() {
			super(new Item.Properties().group(PierresMagiquesItemGroup.tab).maxStackSize(1).isImmuneToFire().rarity(Rarity.EPIC));
			setRegistryName("necro_stone");
		}

		@Override
		public int getItemEnchantability() {
			return 0;
		}

		@Override
		public float getDestroySpeed(ItemStack par1ItemStack, BlockState par2Block) {
			return 1F;
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public boolean hasEffect(ItemStack itemstack) {
			return true;
		}

		/** Pourrit tous les ennemis autour, et prend un peu de leur vie pour le mana. */
		@Override
		public ActionResult<ItemStack> onItemRightClick(World world, PlayerEntity entity, Hand hand) {
			ItemStack itemstack = entity.getHeldItem(hand);
			if (!(entity instanceof ServerPlayerEntity))
				return ActionResult.resultSuccess(itemstack);
			ServerWorld w = (ServerWorld) world;
			int n = 0;
			for (LivingEntity x : w.getEntitiesWithinAABB(LivingEntity.class, entity.getBoundingBox().grow(RAYON), x -> Ctx.ennemi(entity, x))) {
				if (x.getDistanceSq(entity) > (RAYON + 1) * (RAYON + 1))
					continue;
				x.addPotionEffect(new EffectInstance(Effects.WITHER, 100, 3));
				w.spawnParticle(ParticleTypes.SOUL, x.getPosX(), x.getPosY() + x.getHeight() / 2, x.getPosZ(), 8, 0.3, 0.4, 0.3, 0.03);
				n++;
			}
			if (n == 0) {
				entity.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "Aucun ennemi à " + RAYON + " blocs."), true);
				return ActionResult.resultFail(itemstack);
			}
			for (int i = 0; i < 40; i++) {
				double a = i * Math.PI / 20;
				w.spawnParticle(ParticleTypes.SOUL_FIRE_FLAME, entity.getPosX() + Math.cos(a) * 2, entity.getPosY() + 0.2, entity.getPosZ() + Math.sin(a) * 2, 0,
						Math.cos(a), 0, Math.sin(a), 0.25);
			}
			world.playSound(null, entity.getPosition(), SoundEvents.ENTITY_WITHER_AMBIENT, SoundCategory.PLAYERS, 0.7F, 0.6F);
			MananecromancienProcedure.ajouter(entity, 50 * Math.min(n, 6));
			entity.getCooldownTracker().setCooldown(this, entity.isCreative() ? 10 : 600);
			return ActionResult.resultSuccess(itemstack);
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public void addInformation(ItemStack pile, @Nullable World monde, List<ITextComponent> lignes, ITooltipFlag f) {
			super.addInformation(pile, monde, lignes, f);
			lignes.add(new StringTextComponent(TextFormatting.GRAY + "Clic droit : tous les ennemis à 7 blocs pourrissent (Wither)."));
			lignes.add(new StringTextComponent(TextFormatting.GRAY + "Chacun te rend 50 de mana. Tes alliés ne craignent rien."));
		}
	}
}
