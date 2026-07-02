package io.github.wypsteur.arcane_pages.client.screen;

import io.github.wypsteur.arcane_pages.ArcanePagesMod;
import io.github.wypsteur.arcane_pages.screen.LecternBindingScreenHandler;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class LecternBindingScreen extends HandledScreen<LecternBindingScreenHandler> {
	private static final Identifier TEXTURE = ArcanePagesMod.id("textures/gui/container/lectern.png");
	private static final Identifier NO_BOOK_TEXTURE = ArcanePagesMod.id("textures/gui/container/lectern_no_book.png");
	private static final Identifier BOOK_AND_QUILL_SLOT = ArcanePagesMod.id("textures/gui/sprites/slot/book_and_quill.png");
	private static final Identifier ESSENCE_PAGE_SLOT = ArcanePagesMod.id("textures/gui/sprites/slot/essence_page.png");
	private static final Identifier FORM_PAGE_SLOT = ArcanePagesMod.id("textures/gui/sprites/slot/form_page.png");

	public LecternBindingScreen(LecternBindingScreenHandler handler, PlayerInventory inventory, Text title) {
		super(handler, inventory, title);
		this.backgroundWidth = 256;
		this.backgroundHeight = 256;
		this.titleX = 0;
		this.titleY = -999;
		this.playerInventoryTitleX = 0;
		this.playerInventoryTitleY = -999;
	}

	@Override
	protected void drawBackground(DrawContext context, float deltaTicks, int mouseX, int mouseY) {
		int left = (this.width - this.backgroundWidth) / 2;
		int top = (this.height - this.backgroundHeight) / 2;
		Identifier texture = this.handler.hasBookAndQuill() ? TEXTURE : NO_BOOK_TEXTURE;
		context.drawTexture(RenderPipelines.GUI_TEXTURED, texture, left, top, 0.0F, 0.0F, this.backgroundWidth, this.backgroundHeight, 256, 256);
		drawSlotSprites(context, left, top);
	}

	@Override
	protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
	}

	private void drawSlotSprites(DrawContext context, int left, int top) {
		drawPlaceholder(context, BOOK_AND_QUILL_SLOT, 0, left-1, top-1, 16, 14);
		if (!this.handler.hasBookAndQuill()) {
			return;
		}

		drawPlaceholder(context, ESSENCE_PAGE_SLOT, 1, left-1, top-1, 16, 16);
		drawPlaceholder(context, FORM_PAGE_SLOT, 2, left-1, top-1, 16, 16);
	}

	private void drawPlaceholder(DrawContext context, Identifier texture, int slotIndex, int left, int top, int textureWidth, int textureHeight) {
		if (!this.handler.getSlot(slotIndex).getStack().isEmpty()) {
			return;
		}

		int x = left + this.handler.getSlot(slotIndex).x + 1;
		int y = top + this.handler.getSlot(slotIndex).y + (18 - textureHeight) / 2;
		context.drawTexture(RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0F, 0.0F, textureWidth, textureHeight, textureWidth, textureHeight);
	}
}
