
package net.mcreator.lemopemod.gui;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.Lemopemodv2ModVariables;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.HashMap;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;

@OnlyIn(Dist.CLIENT)
public class GuitributdetortuetablediplomatiquetrueGuiWindow extends ContainerScreen<GuitributdetortuetablediplomatiquetrueGui.GuiContainerMod> {
	private World world;
	private int x, y, z;
	private PlayerEntity entity;
	private final static HashMap guistate = GuitributdetortuetablediplomatiquetrueGui.guistate;

	public GuitributdetortuetablediplomatiquetrueGuiWindow(GuitributdetortuetablediplomatiquetrueGui.GuiContainerMod container,
			PlayerInventory inventory, ITextComponent text) {
		super(container, inventory, text);
		this.world = container.world;
		this.x = container.x;
		this.y = container.y;
		this.z = container.z;
		this.entity = container.entity;
		this.xSize = 250;
		this.ySize = 220;
	}

	private static final ResourceLocation texture = new ResourceLocation("lemopemodv2:textures/screens/guitributdetortuetablediplomatiquetrue.png");

	@Override
	public void render(MatrixStack ms, int mouseX, int mouseY, float partialTicks) {
		this.renderBackground(ms);
		super.render(ms, mouseX, mouseY, partialTicks);
		this.renderHoveredTooltip(ms, mouseX, mouseY);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(MatrixStack ms, float partialTicks, int gx, int gy) {
		RenderSystem.color4f(1, 1, 1, 1);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		Minecraft.getInstance().getTextureManager().bindTexture(texture);
		int k = (this.width - this.xSize) / 2;
		int l = (this.height - this.ySize) / 2;
		this.blit(ms, k, l, 0, 0, this.xSize, this.ySize, this.xSize, this.ySize);
		RenderSystem.disableBlend();
	}

	@Override
	public boolean keyPressed(int key, int b, int c) {
		if (key == 256) {
			this.minecraft.player.closeScreen();
			return true;
		}
		return super.keyPressed(key, b, c);
	}

	@Override
	public void tick() {
		super.tick();
	}

	@Override
	protected void drawGuiContainerForegroundLayer(MatrixStack ms, int mouseX, int mouseY) {
		double _pts = Lemopemodv2ModVariables.pv(entity).nv_tortue;
		this.font.drawString(ms, net.mcreator.lemopemod.tortue.ReputationTortue.texteRang(_pts), 45, 34, -12829636);
		// barre de progression vers le rang suivant
		int _bx = 45, _by = 45, _bw = 120;
		fill(ms, _bx - 1, _by - 1, _bx + _bw + 1, _by + 6, 0xFF3C3C3C);
		fill(ms, _bx, _by, _bx + (int) (_bw * net.mcreator.lemopemod.tortue.ReputationTortue.progression(_pts)), _by + 5, 0xFF4CAF50);
	}

	@Override
	public void onClose() {
		super.onClose();
		Minecraft.getInstance().keyboardListener.enableRepeatEvents(false);
	}

	@Override
	public void init(Minecraft minecraft, int width, int height) {
		super.init(minecraft, width, height);
		minecraft.keyboardListener.enableRepeatEvents(true);
		this.addButton(new Button(this.guiLeft + 39, this.guiTop + 81, 56, 20, new StringTextComponent("offrir"), e -> {
			if (true) {
				Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new GuitributdetortuetablediplomatiquetrueGui.ButtonPressedMessage(0, x, y, z));
				GuitributdetortuetablediplomatiquetrueGui.handleButtonAction(entity, 0, x, y, z);
			}
		}));
		this.addButton(new Button(this.guiLeft + 124, this.guiTop + 82, 98, 20, new StringTextComponent("quitter tribut"), e -> {
			if (true) {
				Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new GuitributdetortuetablediplomatiquetrueGui.ButtonPressedMessage(1, x, y, z));
				GuitributdetortuetablediplomatiquetrueGui.handleButtonAction(entity, 1, x, y, z);
			}
		}));
		this.addButton(new Button(this.guiLeft + 161, this.guiTop + 8, 77, 20, new StringTextComponent("mon rang"), e -> {
			if (true) {
				Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new GuitributdetortuetablediplomatiquetrueGui.ButtonPressedMessage(2, x, y, z));
				GuitributdetortuetablediplomatiquetrueGui.handleButtonAction(entity, 2, x, y, z);
			}
		}));
		this.addButton(new Button(this.guiLeft + 7, this.guiTop + 7, 30, 20, new StringTextComponent("?"), e -> {
			if (true) {
				Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new GuitributdetortuetablediplomatiquetrueGui.ButtonPressedMessage(3, x, y, z));
				GuitributdetortuetablediplomatiquetrueGui.handleButtonAction(entity, 3, x, y, z);
			}
		}));
	}
}
