
package net.mcreator.lemopemod.item;

import net.minecraftforge.registries.ObjectHolder;

import net.minecraft.world.World;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.IItemTier;
import net.minecraft.entity.player.PlayerEntity;

import net.mcreator.lemopemod.procedures.BatonnecromancienLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBlocProcedure;
import net.mcreator.lemopemod.itemgroup.SquelettetabsItemGroup;
import net.mcreator.lemopemod.chevalier.ObjetsChevaliers;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.stream.Stream;
import java.util.Map;
import java.util.HashMap;
import java.util.AbstractMap;

@Lemopemodv2ModElements.ModElement.Tag
public class Batonnecromancien1Item extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:batonnecromancien_1")
	public static final Item block = null;

	public Batonnecromancien1Item(Lemopemodv2ModElements instance) {
		super(instance, 288);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> new SwordItem(new IItemTier() {
			public int getMaxUses() {
				return 3000;
			}

			public float getEfficiency() {
				return 4f;
			}

			public float getAttackDamage() {
				return 2f;
			}

			public int getHarvestLevel() {
				return 1;
			}

			public int getEnchantability() {
				return 2;
			}

			public Ingredient getRepairMaterial() {
				return Ingredient.EMPTY;
			}
		}, 3, -3f, ObjetsChevaliers.enPieces(new Item.Properties().group(SquelettetabsItemGroup.tab))) {
			@Override
			public ActionResult<ItemStack> onItemRightClick(World world, PlayerEntity entity, Hand hand) {
				ActionResult<ItemStack> retval = super.onItemRightClick(world, entity, hand);
				ItemStack itemstack = retval.getResult();
				// sorts forgés et livres de combat : le moteur de la forge
				if (net.mcreator.lemopemod.sort.forge.SortsNecro.depuisBaton(world, entity))
					return ActionResult.resultSuccess(itemstack);
				double x = entity.getPosX();
				double y = entity.getPosY();
				double z = entity.getPosZ();

				BatonnecromancienLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBlocProcedure.executeProcedure(Stream
						.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("x", x),
								new AbstractMap.SimpleEntry<>("y", y), new AbstractMap.SimpleEntry<>("z", z),
								new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
				return retval;
			}
		}.setRegistryName("batonnecromancien_1"));
	}
}
