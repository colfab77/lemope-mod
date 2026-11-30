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

	public static class ItemCustom extends Item {
		public ItemCustom() {
			super(new Item.Properties().group(TributdestortuetabsItemGroup.tab).maxStackSize(1).rarity(Rarity.RARE));
			setRegistryName("boussole_arenes");
		}

		@Override
		public void addInformation(ItemStack stack, World world, java.util.List<net.minecraft.util.text.ITextComponent> list,
				net.minecraft.client.util.ITooltipFlag flag) {
			list.add(new StringTextComponent(TextFormatting.GOLD + "Cadeau des cartographes de la Reine tortue"));
			list.add(new StringTextComponent(TextFormatting.GRAY + "Clic droit : où sont les arènes des boss"));
			list.add(new StringTextComponent(TextFormatting.GRAY + "Maj + clic droit : changer l'arène suivie"));
		}

		@Override
		public ActionResult<ItemStack> onItemRightClick(World world, PlayerEntity p, Hand hand) {
			ItemStack stack = p.getHeldItem(hand);
			if (!(world instanceof ServerWorld))
				return ActionResult.resultSuccess(stack);
			ServerWorld sw = (ServerWorld) world;
			int suivie = stack.getOrCreateTag().getInt("suivie");
			if (p.isSneaking()) {
				suivie = (suivie + 1) % ArenesConnues.TYPES.length;
				stack.getTag().putInt("suivie", suivie);
				p.sendStatusMessage(new StringTextComponent(TextFormatting.LIGHT_PURPLE + "Arène suivie : " + ArenesConnues.NOMS[suivie]), true);
				return ActionResult.resultSuccess(stack);
			}
			BlockPos ici = p.getPosition();
			boolean aucune = true;
			for (int i = 0; i < ArenesConnues.TYPES.length; i++) {
				BlockPos a = ArenesConnues.plusProche(sw, ArenesConnues.TYPES[i], ici);
				if (a == null)
					continue;
				aucune = false;
				int dist = (int) Math.sqrt(a.distanceSq(ici));
				p.sendMessage(new StringTextComponent((i == suivie ? TextFormatting.GOLD + "» " : TextFormatting.GRAY + "  ") + ArenesConnues.NOMS[i]
						+ TextFormatting.WHITE + " : " + dist + " blocs au " + direction(ici, a) + TextFormatting.DARK_GRAY + " (" + a.getX() + ", "
						+ a.getZ() + ")"), p.getUniqueID());
			}
			if (aucune) {
				p.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY
						+ "Aucune arène connue dans ce monde pour l'instant. Explore la Valse macabre et le Grand Froid d'Arcanum Mortem : la boussole retient chaque arène dès qu'elle apparaît."),
						false);
			}
			BlockPos cible = ArenesConnues.plusProche(sw, ArenesConnues.TYPES[suivie], ici);
			if (cible != null) {
				double dx = cible.getX() - p.getPosX(), dz = cible.getZ() - p.getPosZ();
				double n = Math.max(1, Math.sqrt(dx * dx + dz * dz));
				for (int k = 1; k <= 12; k++)
					sw.spawnParticle(ParticleTypes.SOUL_FIRE_FLAME, p.getPosX() + dx / n * k * 0.8, p.getPosY() + 1.2, p.getPosZ() + dz / n * k * 0.8, 1, 0,
							0, 0, 0);
			}
			sw.playSound(null, ici, SoundEvents.ITEM_LODESTONE_COMPASS_LOCK, SoundCategory.PLAYERS, 0.6f, 1f);
			p.getCooldownTracker().setCooldown(this, 40);
			return ActionResult.resultSuccess(stack);
		}
	}
}
