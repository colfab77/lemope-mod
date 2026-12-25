package net.mcreator.lemopemod.invocation;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.World;
import net.minecraft.world.Difficulty;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.ActionResultType;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.outils.Differe;
import net.mcreator.lemopemod.itemgroup.SquelettetabsItemGroup;
import net.mcreator.lemopemod.block.CranedecrystalnecromancienBlock;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import javax.annotation.Nullable;

import java.util.List;

/**
 * Les offrandes : elles rappellent un seigneur des morts deja vaincu, n'importe ou a ciel ouvert (choix du proprietaire).
 * Clic droit sur le sol, cinq secondes de rituel, et il arrive a une dizaine de blocs.
 * L'autel du Geant (neuf cranes de cristal, dans son arene) marche toujours.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Offrandes extends Lemopemodv2ModElements.ModElement {
	private static final int RITUEL = 100, RAYON = 128, CRANES = 9;

	public Offrandes(Lemopemodv2ModElements instance) {
		super(instance, 9822);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> new Offrande("offrande_geant", "geantsquelette", "le Géant squelette", 10));
		elements.items.add(() -> new Offrande("offrande_reine", "reinedessquelettes", "la Reine des squelettes", 10));
		elements.items.add(() -> new Offrande("offrande_dragon", "dragonsquelette", "le Dragon squelette", 18));
	}

	/** Clic sur un crane de cristal qui n'a rien declenche : dire ce qui manque a l'autel du Geant. */
	public static void aideAutel(World w, BlockPos pos, PlayerEntity joueur) {
		Block crane = CranedecrystalnecromancienBlock.block;
		if (w.isRemote || w.getBlockState(pos).getBlock() != crane)
			return;
		int n = 0;
		for (BlockPos p : BlockPos.getAllInBoxMutable(pos.add(-2, -1, -2), pos.add(2, 1, 2)))
			if (w.getBlockState(p).getBlock() == crane)
				n++;
		joueur.sendStatusMessage(new StringTextComponent(TextFormatting.LIGHT_PURPLE + "Autel du Géant : " + Math.min(n, CRANES) + "/" + CRANES
				+ " crânes de cristal. " + TextFormatting.GRAY + "Huit autour, le dernier sur le pilier : clique-le."), true);
	}

	private static class Offrande extends Item {
		private final String boss, nom;
		private final int distance;

		Offrande(String id, String boss, String nom, int distance) {
			super(new Item.Properties().group(SquelettetabsItemGroup.tab).maxStackSize(16).rarity(Rarity.RARE));
			this.boss = boss;
			this.nom = nom;
			this.distance = distance;
			setRegistryName(id);
		}

		@Override
		public ActionResultType onItemUse(ItemUseContext c) {
			World w = c.getWorld();
			PlayerEntity joueur = c.getPlayer();
			if (joueur == null)
				return ActionResultType.PASS;
			if (w.isRemote)
				return ActionResultType.SUCCESS;
			ServerWorld sw = (ServerWorld) w;
			EntityType<?> type = ForgeRegistries.ENTITIES.getValue(new ResourceLocation("lemopemodv2", this.boss));
			BlockPos sol = c.getPos().offset(c.getFace());
			String refus = null;
			if (type == null || w.getDifficulty() == Difficulty.PEACEFUL)
				refus = "En mode paisible, les morts ne répondent pas.";
			else if (!w.canSeeSky(sol))
				refus = "Il faut être à ciel ouvert.";
			else if (!sw.getEntitiesWithinAABB(type, new AxisAlignedBB(sol).grow(RAYON), Entity::isAlive).isEmpty())
				refus = "Il y en a déjà un dans les environs.";
			else if (joueur.getCooldownTracker().hasCooldown(this))
				refus = "Le rituel est déjà en cours.";
			if (refus != null) {
				joueur.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + refus), true);
				return ActionResultType.FAIL;
			}
			joueur.getCooldownTracker().setCooldown(this, RITUEL + 20);
			if (!joueur.abilities.isCreativeMode)
				c.getItem().shrink(1);
			rituel(sw, type, sol, joueur);
			return ActionResultType.SUCCESS;
		}

		private void rituel(ServerWorld w, EntityType<?> type, BlockPos sol, PlayerEntity joueur) {
			double x = sol.getX() + 0.5, y = sol.getY(), z = sol.getZ() + 0.5;
			double a = Math.toRadians(joueur.rotationYaw + 90);
			int bx = (int) Math.floor(x + Math.cos(a) * this.distance), bz = (int) Math.floor(z + Math.sin(a) * this.distance);
			joueur.sendStatusMessage(new StringTextComponent(TextFormatting.DARK_PURPLE + "L'offrande est acceptée : " + this.nom + " arrive. Recule !"), true);
			w.playSound(null, sol, SoundEvents.BLOCK_END_PORTAL_SPAWN, SoundCategory.HOSTILE, 1.5F, 0.6F);
			for (int t = 1; t < RITUEL; t += 10)
				Differe.plusTard(w, t, () -> {
					w.spawnParticle(ParticleTypes.SOUL, x, y + 0.3, z, 8, 0.4, 0.3, 0.4, 0.04);
					w.spawnParticle(ParticleTypes.SOUL_FIRE_FLAME, bx + 0.5, w.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, bx, bz) + 0.3, bz + 0.5, 30, 1.8, 0.2, 1.8, 0.02);
				});
			Differe.plusTard(w, RITUEL, () -> {
				Entity e = type.create(w);
				if (e == null)
					return;
				BlockPos ou = new BlockPos(bx, w.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, bx, bz), bz);
				e.setLocationAndAngles(bx + 0.5, ou.getY() + 0.2, bz + 0.5, joueur.rotationYaw + 180, 0);
				if (e instanceof MobEntity)
					((MobEntity) e).onInitialSpawn(w, w.getDifficultyForLocation(ou), SpawnReason.MOB_SUMMONED, null, null);
				w.addEntity(e);
				w.spawnParticle(ParticleTypes.EXPLOSION, e.getPosX(), e.getPosY() + 1, e.getPosZ(), 4, 1.5, 1, 1.5, 0);
			});
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public void addInformation(ItemStack pile, @Nullable World world, List<ITextComponent> lignes, ITooltipFlag drapeau) {
			lignes.add(new StringTextComponent(TextFormatting.LIGHT_PURPLE + "Clic droit au sol : appelle " + this.nom + "."));
			lignes.add(new StringTextComponent(TextFormatting.GRAY + "Partout à ciel ouvert. Éloigne-toi de ta maison !"));
		}
	}
}
