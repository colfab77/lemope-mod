package net.mcreator.lemopemod.legendes;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ActionResultType;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.serpent.GrandsSerpents;
import net.mcreator.lemopemod.itemgroup.DragonsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import javax.annotation.Nullable;

import java.util.function.Supplier;
import java.util.List;

/**
 * Les vrais oeufs des dragons legendaires (pas les oeufs d'apparition du creatif), comme les oeufs de papillon :
 * on pose l'oeuf, il se balance, tremble de plus en plus fort et eclot tout seul au bout de {@link OeufDragonEntite#ECLOSION} ticks.
 * Le bebe appartient au joueur qui a pose l'oeuf, meme s'il est loin.
 * Puis bebe -> jeune (40 %, selle et monture) -> adulte, comme le dragon squelette royal.
 * Pour l'instant, un dragon sauvage adulte vaincu laisse son oeuf ; les nids viendront avec les biomes.
 * Modele, animations et textures : outils/oeufs_dragons/fabriquer.py.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class OeufsDragons extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<OeufDragonEntite> oeuf_dragon = EntityType.Builder
			.<OeufDragonEntite>create(OeufDragonEntite::new, EntityClassification.MISC).setTrackingRange(64).setUpdateInterval(10).immuneToFire()
			.size(0.6F, 0.8F).build("oeuf_dragon");
	static {
		oeuf_dragon.setRegistryName("oeuf_dragon");
	}

	public enum Espece {
		FEU("feu", () -> DragonsLegendaires.dragon_feu),
		GLACE("glace", () -> DragonsLegendaires.dragon_glace),
		ACIER("acier", () -> DragonsLegendaires.dragon_acier),
		JUNGLE("jungle", () -> DragonsLegendaires.dragon_jungle),
		SABLE("sable", () -> DragonsLegendaires.dragon_sable),
		EAU("eau", () -> DragonsLegendaires.dragon_eau),
		VOUIVRE("vouivre", () -> DragonsLegendaires.dragon_vouivre),
		WYVERNE("wyverne", () -> DragonsLegendaires.dragon_wyverne),
		DORE("dore", () -> DragonsLegendaires.dragon_dore),
		SIMOUN("simoun", () -> DragonsLegendaires.dragon_simoun),
		TERRE("terre", () -> DragonsLegendaires.dragon_terre),
		LUMIERE("lumiere", () -> DragonsLegendaires.dragon_lumiere),
		FLEUR("fleur", () -> DragonsLegendaires.dragon_fleur),
		TARASQUE("tarasque", () -> DragonsLegendaires.tarasque),
		NUIT("nuit", () -> DragonsLegendaires.dragon_nuit),
		LONG("long", () -> DragonsLegendaires.dragon_long),
		LENT("lent", () -> DragonsLegendaires.dragon_lent),
		PHENIX("phenix", () -> DragonsLegendaires.phenix),
		DRAGONNET("dragonnet", () -> DragonsLegendaires.dragonnet),
		COCATRIX("cocatrix", () -> DragonsLegendaires.cocatrix),
		// les grands serpents (serpent/) : meme oeuf, le petit suit et defend son maitre
		SERPENT_SONNETTE("serpent_sonnette", () -> GrandsSerpents.sonnette),
		SERPENT_PLUMES("serpent_plumes", () -> GrandsSerpents.plumes),
		BASILIC("basilic", () -> GrandsSerpents.basilic),
		SERPENT_GLACE("serpent_glace", () -> GrandsSerpents.glace),
		SERPENT_COLLERETTE("serpent_collerette", () -> GrandsSerpents.collerette);

		public final String nom;
		final Supplier<EntityType<? extends TameableEntity>> type;
		Item objet;

		Espece(String nom, Supplier<EntityType<? extends TameableEntity>> type) {
			this.nom = nom;
			this.type = type;
		}

		static Espece de(int i) {
			Espece[] v = values();
			return v[Math.floorMod(i, v.length)];
		}
	}

	public OeufsDragons(Lemopemodv2ModElements instance) {
		super(instance, 9501);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
	}

	@Override
	public void initElements() {
		elements.entities.add(() -> oeuf_dragon);
		for (Espece e : Espece.values())
			elements.items.add(() -> e.objet = new OeufItem(e));
	}

	private static class Attributs {
		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			event.put(oeuf_dragon, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MAX_HEALTH, 10)
					.createMutableAttribute(Attributes.MOVEMENT_SPEED, 0).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1.0).create());
		}
	}

	/** L'oeuf que laisse ce dragon, ou null. */
	@Nullable
	public static Item oeufDe(EntityType<?> type) {
		for (Espece e : Espece.values())
			if (e.type.get() == type)
				return e.objet;
		return null;
	}

	// ------------------------------------------------------------ l'objet (dans l'inventaire)
	public static class OeufItem extends Item {
		final Espece espece;

		OeufItem(Espece e) {
			super(new Item.Properties().group(DragonsItemGroup.tab).maxStackSize(1).rarity(Rarity.EPIC));
			this.espece = e;
			setRegistryName("oeuf_dragon_" + e.nom);
		}

		@Override
		public ActionResultType onItemUse(ItemUseContext ctx) {
			World w = ctx.getWorld();
			PlayerEntity joueur = ctx.getPlayer();
			if (w.isRemote)
				return ActionResultType.SUCCESS;
			BlockPos pos = ctx.getPos().offset(ctx.getFace());
			OeufDragonEntite oeuf = oeuf_dragon.create(w);
			if (oeuf == null)
				return ActionResultType.FAIL;
			oeuf.setLocationAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, w.rand.nextFloat() * 360F, 0);
			oeuf.preparer(espece.ordinal(), joueur);
			w.addEntity(oeuf);
			w.playSound(null, pos, SoundEvents.ENTITY_TURTLE_LAY_EGG, SoundCategory.BLOCKS, 1.0F, 0.8F);
			if (joueur != null) {
				DragonLegendaire.dire(joueur, TextFormatting.GOLD + "L'œuf éclora dans " + OeufDragonEntite.ECLOSION / 1200 + " minutes environ.");
				if (!joueur.abilities.isCreativeMode)
					ctx.getItem().shrink(1);
			}
			return ActionResultType.CONSUME;
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public void addInformation(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
			tooltip.add(new StringTextComponent(TextFormatting.GOLD + "Pose-le : il éclot tout seul en " + OeufDragonEntite.ECLOSION / 1200 + " minutes."));
			tooltip.add(new StringTextComponent(TextFormatting.GRAY + "Le bébé sera à toi, même si tu t'éloignes."));
		}
	}
}
