package net.mcreator.lemopemod.sort.forge;

import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.network.PacketBuffer;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;
import net.minecraft.command.Commands;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.sort.RoueSorts;
import net.mcreator.lemopemod.itemgroup.SquelettetabsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import javax.annotation.Nullable;

import java.util.function.Supplier;
import java.util.List;

/** Les objets de la forge de nécromancie : les 16 glyphes, le Grimoire forgé, l'entité des sorts, le message « forger », la commande /necro. */
@Lemopemodv2ModElements.ModElement.Tag
public class ForgeObjets extends Lemopemodv2ModElements.ModElement {
	public static Item grimoire;
	public static final Item[] GLYPHES = new Item[GlypheNecro.TOUS.length];

	public static final EntityType<SortNecroEntity> sortType = EntityType.Builder
			.<SortNecroEntity>create(SortNecroEntity::new, EntityClassification.MISC).size(0.5F, 0.5F).setTrackingRange(96).setUpdateInterval(1)
			.setShouldReceiveVelocityUpdates(true).disableSerialization().immuneToFire()
			.setCustomClientFactory((spawn, w) -> new SortNecroEntity(ForgeObjets.sortType, w)).build("sort_necromancie");
	static {
		sortType.setRegistryName("sort_necromancie");
	}

	public ForgeObjets(Lemopemodv2ModElements instance) {
		super(instance, 9760);
		elements.addNetworkMessage(Forger.class, Forger::encode, Forger::new, Forger::handle);
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> grimoire = new GrimoireForgeItem().setRegistryName("grimoire_forge"));
		for (GlypheNecro g : GlypheNecro.TOUS)
			if (g.type != GlypheNecro.Type.SECRET)
				elements.items.add(() -> GLYPHES[g.ordinal()] = new GlypheItem(g).setRegistryName(g.objet()));
		elements.entities.add(() -> sortType);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void clientLoad(FMLClientSetupEvent event) {
		net.minecraftforge.fml.client.registry.RenderingRegistry.registerEntityRenderingHandler(sortType,
				net.mcreator.lemopemod.sort.forge.client.SortNecroRendu::new);
	}

	// ================================================================ objets

	/** La formule d'un Grimoire forgé, ou null. */
	@Nullable
	public static Recette recette(ItemStack s) {
		return s.getItem() == grimoire && grimoire != null ? Recette.lire(s.getTag()) : null;
	}

	public static ItemStack livre(Recette r) {
		ItemStack s = new ItemStack(grimoire);
		s.setTag(r.ecrire());
		return s;
	}

	public static class GrimoireForgeItem extends Item {
		public GrimoireForgeItem() {
			super(new Item.Properties().maxStackSize(1).rarity(Rarity.EPIC));
		}

		@Override
		public boolean hasEffect(ItemStack s) {
			return true;
		}

		@Override
		public ITextComponent getDisplayName(ItemStack s) {
			Recette r = recette(s);
			return r == null ? super.getDisplayName(s) : new StringTextComponent("Grimoire : " + r.nom);
		}

		@Override
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
			Recette r = recette(s);
			if (r == null)
				return;
			StringBuilder b = new StringBuilder();
			for (GlypheNecro g : Recette.liste(r.glyphes))
				b.append(b.length() == 0 ? "" : " + ").append(g.nom);
			t.add(new StringTextComponent(TextFormatting.GOLD + b.toString()));
			for (int i = 0; i < 2; i++)
				if (r.effet(i) != null)
					t.add(new StringTextComponent(TextFormatting.GRAY + Recette.phrase(r.forme(), r.effet(i))));
			t.add(new StringTextComponent(TextFormatting.DARK_RED + "" + Recette.mana(r.glyphes) + " mana"));
			t.add(new StringTextComponent(TextFormatting.DARK_GRAY + "Lie-le à la roue sur l'autel nécromancien."));
		}
	}

	public static class GlypheItem extends Item {
		final GlypheNecro g;

		public GlypheItem(GlypheNecro g) {
			super(new Item.Properties().group(SquelettetabsItemGroup.tab).maxStackSize(16)
					.rarity(g.source.startsWith("Sur") ? Rarity.EPIC : Rarity.UNCOMMON));
			this.g = g;
		}

		@Override
		public ActionResult<ItemStack> onItemRightClick(World w, PlayerEntity p, Hand h) {
			ItemStack st = p.getHeldItem(h);
			if (!(p instanceof ServerPlayerEntity))
				return ActionResult.resultSuccess(st);
			ServerPlayerEntity sp = (ServerPlayerEntity) p;
			if ((RoueSorts.glyphes(p) & g.bit()) != 0) {
				p.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "Tu connais déjà ce glyphe."), true);
				return ActionResult.resultFail(st);
			}
			RoueSorts.apprendre(sp, g.bit());
			if (!p.abilities.isCreativeMode)
				st.shrink(1);
			p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "✦ Glyphe appris : " + TextFormatting.BOLD + g.nom + TextFormatting.RESET
					+ TextFormatting.GRAY + ". Va le graver à l'autel nécromancien (bouton Forger)."), false);
			w.playSound(null, p.getPosition(), SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, SoundCategory.PLAYERS, 1F, 0.6F);
			GlypheNecro effet = g.type == GlypheNecro.Type.EFFET ? g : GlypheNecro.OS;
			SortNecroEntity.poser(sp, new Recette(Recette.masque(GlypheNecro.CERCLE, effet), "-"), SortNecroEntity.ECLAT,
					p.getPositionVec().add(0, 0.08, 0), 2F, 20, null, Vector3d.ZERO);
			return ActionResult.resultConsume(st);
		}

		@Override
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
			String type = g.type == GlypheNecro.Type.FORME ? "Forme" : g.type == GlypheNecro.Type.EFFET ? "Effet" : "Rite";
			t.add(new StringTextComponent(TextFormatting.GOLD + type + TextFormatting.GRAY + " : " + g.description));
			t.add(new StringTextComponent(TextFormatting.DARK_GRAY + "Clic droit : l'apprendre pour la forge de l'autel."));
		}
	}

	/** Quatre glyphes ne se fabriquent pas : ils tombent des grands boss des squelettes. */
	@SubscribeEvent
	public void butin(LivingDropsEvent event) {
		LivingEntity e = event.getEntityLiving();
		ResourceLocation id = e.getType().getRegistryName();
		if (e.world.isRemote || id == null || !"lemopemodv2".equals(id.getNamespace()) || !(event.getSource().getTrueSource() instanceof PlayerEntity))
			return;
		GlypheNecro g = GlypheNecro.duBoss(id.getPath());
		if (g != null)
			event.getDrops().add(new ItemEntity(e.world, e.getPosX(), e.getPosY() + 0.5, e.getPosZ(), new ItemStack(GLYPHES[g.ordinal()])));
	}

	// ================================================================ forger

	/** Joueur -> serveur : la formule et le nom choisis à l'autel. */
	public static class Forger {
		final int fenetre, glyphes;
		final String nom;

		public Forger(int fenetre, int glyphes, String nom) {
			this.fenetre = fenetre;
			this.glyphes = glyphes;
			this.nom = nom;
		}

		public Forger(PacketBuffer b) {
			this.fenetre = b.readVarInt();
			this.glyphes = b.readVarInt();
			this.nom = b.readString(64);
		}

		public static void encode(Forger m, PacketBuffer b) {
			b.writeVarInt(m.fenetre);
			b.writeVarInt(m.glyphes);
			b.writeString(m.nom, 64);
		}

		public static void handle(Forger m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> {
				ServerPlayerEntity p = c.getSender();
				if (p != null && p.openContainer instanceof ForgeGui.Menu && p.openContainer.windowId == m.fenetre
						&& p.openContainer.canInteractWith(p))
					((ForgeGui.Menu) p.openContainer).forger(p, m.glyphes, m.nom);
			});
			c.setPacketHandled(true);
		}
	}

	public static void envoyer(int fenetre, int glyphes, String nom) {
		Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new Forger(fenetre, glyphes, Recette.nettoyer(nom)));
	}

	/** /necro glyphes : apprendre tous les glyphes ; /necro oublier : revenir au départ (opérateurs, pour tester). */
	@SubscribeEvent
	public void commandes(RegisterCommandsEvent e) {
		e.getDispatcher().register(Commands.literal("necro").requires(s -> s.hasPermissionLevel(2)).then(Commands.literal("glyphes").executes(ctx -> {
			int tous = 0;
			for (GlypheNecro g : GlypheNecro.TOUS)
				if (g.type != GlypheNecro.Type.SECRET)
					tous |= g.bit();
			RoueSorts.apprendre(ctx.getSource().asPlayer(), tous);
			ctx.getSource().sendFeedback(new StringTextComponent(TextFormatting.GOLD + "Tu connais les 16 glyphes de nécromancie."), false);
			return 1;
		})).then(Commands.literal("oublier").executes(ctx -> {
			RoueSorts.oublier(ctx.getSource().asPlayer());
			ctx.getSource().sendFeedback(new StringTextComponent(TextFormatting.GRAY + "Il te reste les glyphes de départ : Orbe et Os."), false);
			return 1;
		})));
	}
}
