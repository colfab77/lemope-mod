
package net.mcreator.lemopemod.gui;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.Minecraft;

import java.util.HashMap;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;

@OnlyIn(Dist.CLIENT)
public class GuiaffichagerecompencetortueGuiWindow extends ContainerScreen<GuiaffichagerecompencetortueGui.GuiContainerMod> {
	private World world;
	private int x, y, z;
	private PlayerEntity entity;
	private final static HashMap guistate = GuiaffichagerecompencetortueGui.guistate;

	public GuiaffichagerecompencetortueGuiWindow(GuiaffichagerecompencetortueGui.GuiContainerMod container, PlayerInventory inventory,
			ITextComponent text) {
		super(container, inventory, text);
		this.world = container.world;
		this.x = container.x;
		this.y = container.y;
		this.z = container.z;
		this.entity = container.entity;
		this.xSize = 377;
		this.ySize = 236;
	}

	private static final ResourceLocation texture = new ResourceLocation("lemopemodv2:textures/screens/guiaffichagerecompencetortue.png");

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
		this.font.drawString(ms, "1 pts", 20, 186, -12829636);
		this.font.drawString(ms, "3 pts", 20, 150, -12829636);
		this.font.drawString(ms, "7 pts", 20, 114, -12829636);
		this.font.drawString(ms, "8 pts", 20, 78, -12829636);
		this.font.drawString(ms, "15 pts", 14, 42, -12829636);
		this.font.drawString(ms, "500 pts", 9, 6, -12829636);
		this.font.drawString(ms, "Élu de la Reine (20000)", 224, 6, -12829636);
		this.font.drawString(ms, "Héros de la tribu (15000)", 224, 38, -12829636);
		this.font.drawString(ms, "Champion (10000)", 224, 74, -12829636);
		this.font.drawString(ms, "Gardien (5000)", 224, 110, -12829636);
		this.font.drawString(ms, "Allié (2500)", 224, 146, -12829636);
		this.font.drawString(ms, "Ami des tortues (1000)", 224, 182, -12829636);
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
	}
}
