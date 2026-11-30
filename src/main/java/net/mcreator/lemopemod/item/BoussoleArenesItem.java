package net.mcreator.lemopemod.item;

import net.minecraftforge.registries.ObjectHolder;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;

import net.mcreator.lemopemod.outils.ArenesConnues;
import net.mcreator.lemopemod.itemgroup.TributdestortuetabsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Boussole des arenes, vendue par la Reine tortue. Clic droit : direction et distance des arenes de boss
 * les plus proches (Empereur, Reine squelette, Geant, Dragon, Grand Yeti), et une trainee de lumiere
 * vers la plus proche. Maj + clic droit : change l'arene suivie.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class BoussoleArenesItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:boussole_arenes")
	public static final Item block = null;

	public BoussoleArenesItem(Lemopemodv2ModElements instance) {
		super(instance, 9102);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> new ItemCustom());
	}

	private static String direction(BlockPos de, BlockPos vers) {
		double dx = vers.getX() - de.getX(), dz = vers.getZ() - de.getZ();
		double a = Math.toDegrees(Math.atan2(dx, -dz));
		String[] d = {"nord", "nord-est", "est", "sud-est", "sud", "sud-ouest", "ouest", "nord-ouest"};
		return d[Math.floorMod((int) Math.round(a / 45.0), 8)];
	}

	private static String nom(int i) {
		return i < ArenesConnues.NOMS.length ? ArenesConnues.NOMS[i] : "Biome Valse macabre";
	}

	/** Le biome Valse macabre le plus proche : on cherche par anneaux de plus en plus grands (rapide si il est pres). */
	private static BlockPos biomeProche(ServerWorld sw, BlockPos centre) {
		net.minecraft.util.ResourceLocation id = new net.minecraft.util.ResourceLocation("lemopemodv2", "valse_macabre");
		final int pas = 48, max = 4000 / pas;
		for (int r = 0; r <= max; r++) {
			for (int i = -r; i <= r; i++) {
				for (int j = -r; j <= r; j++) {
					if (Math.max(Math.abs(i), Math.abs(j)) != r)
						continue;
					BlockPos q = new BlockPos(centre.getX() + i * pas, 64, centre.getZ() + j * pas);
					net.minecraft.world.biome.Biome b = sw.getBiome(q);
					if (b != null && id.equals(b.getRegistryName()))
						return q;
				}
			}
		}
		return null;
	}

	public static class ItemCustom extends Item {
		public ItemCustom() {
			super(new Item.Properties().group(TributdestortuetabsItemGroup.tab).maxStackSize(1).rarity(Rarity.RARE));
			setRegistryName("boussole_arenes");
		}

		@Override
		public void addInformation(ItemStack stack, World world, java.util.List<net.minecraft.util.text.ITextComponent> list,
				net.minecraft.client.util.ITooltipFlag flag) {
			list.add(new StringTextComponent(TextFormatting.GOLD + "Cadeau des cartographes de la Reine tortue"));
			list.add(new StringTextComponent(TextFormatting.GRAY + "Clic droit : où est la cible suivie (arène de boss ou biome Valse macabre)"));
			list.add(new StringTextComponent(TextFormatting.GRAY + "Maj + clic droit : changer de cible"));
		}

		@Override
		public ActionResult<ItemStack> onItemRightClick(World world, PlayerEntity p, Hand hand) {
			ItemStack stack = p.getHeldItem(hand);
			if (!(world instanceof ServerWorld))
				return ActionResult.resultSuccess(stack);
			ServerWorld sw = (ServerWorld) world;
			int nb = ArenesConnues.TYPES.length + 1; // les arenes + le biome Valse macabre
			int suivie = stack.getOrCreateTag().getInt("suivie") % nb;
			if (p.isSneaking()) {
				suivie = (suivie + 1) % nb;
				stack.getTag().putInt("suivie", suivie);
				p.sendStatusMessage(new StringTextComponent(TextFormatting.LIGHT_PURPLE + "Cible suivie : " + nom(suivie)), true);
				return ActionResult.resultSuccess(stack);
			}
			BlockPos ici = p.getPosition();
			BlockPos cible;
			if (suivie < ArenesConnues.TYPES.length) {
				cible = ArenesConnues.plusProche(sw, ArenesConnues.TYPES[suivie], ici);
				if (cible == null)
					p.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + nom(suivie)
							+ " : inconnue pour l'instant. La boussole retient chaque arène dès qu'elle apparaît dans le monde ; essaie de suivre le biome Valse macabre (maj + clic droit)."),
							false);
			} else {
				cible = biomeProche(sw, ici);
				if (cible == null)
					p.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "Aucun biome Valse macabre trouvé à moins de 4000 blocs."), false);
			}
			if (cible != null) {
				int dist = (int) Math.sqrt(cible.distanceSq(new BlockPos(ici.getX(), cible.getY(), ici.getZ())));
				p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + nom(suivie) + TextFormatting.WHITE + " : " + dist + " blocs au "
						+ direction(ici, cible) + TextFormatting.DARK_GRAY + " (" + cible.getX() + ", " + cible.getZ() + ")"), false);
				double dx = cible.getX() - p.getPosX(), dz = cible.getZ() - p.getPosZ();
				double n = Math.max(1, Math.sqrt(dx * dx + dz * dz));
				for (int k = 1; k <= 12; k++)
					sw.spawnParticle(ParticleTypes.SOUL_FIRE_FLAME, p.getPosX() + dx / n * k * 0.8, p.getPosY() + 1.2, p.getPosZ() + dz / n * k * 0.8, 1, 0,
							0, 0, 0);
			}
			sw.playSound(null, ici, SoundEvents.ITEM_LODESTONE_COMPASS_LOCK, SoundCategory.PLAYERS, 0.6f, 1f);
			p.getCooldownTracker().setCooldown(this, 60);
			return ActionResult.resultSuccess(stack);
		}
	}
}
