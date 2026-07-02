package io.github.wypsteur.arcane_pages.screen;

import io.github.wypsteur.arcane_pages.data.SpellDefinition;
import io.github.wypsteur.arcane_pages.data.SpellPageData;
import io.github.wypsteur.arcane_pages.knowledge.SpellKnowledgeService;
import io.github.wypsteur.arcane_pages.registry.ModComponents;
import io.github.wypsteur.arcane_pages.registry.ModItems;
import io.github.wypsteur.arcane_pages.registry.ModScreenHandlers;
import io.github.wypsteur.arcane_pages.spell.SpellRegistry;
import net.minecraft.block.Blocks;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.slot.Slot;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Optional;
import java.util.function.BooleanSupplier;

public class LecternBindingScreenHandler extends ScreenHandler {
	private static final int BINDING_SLOT_COUNT = 5;
	private static final int BOOK_SLOT = 0;
	private static final int ESSENCE_SLOT = 1;
	private static final int FORM_SLOT = 2;
	private static final int MODIFIED_INK_SLOT = 3;
	private static final int OUTPUT_SLOT = 4;
	private static final int PLAYER_INVENTORY_START = BINDING_SLOT_COUNT;

	private final Inventory bindingInventory = new SimpleInventory(BINDING_SLOT_COUNT) {
		@Override
		public void markDirty() {
			super.markDirty();
			updateOutput();
		}
	};
	private final ScreenHandlerContext context;
	private final PlayerInventory playerInventory;
	private boolean updatingOutput;
	private boolean consumingInputs;
	private boolean hadBookAndQuill;

	public LecternBindingScreenHandler(int syncId, PlayerInventory playerInventory) {
		this(syncId, playerInventory, ScreenHandlerContext.EMPTY);
	}

	public LecternBindingScreenHandler(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
		this(syncId, playerInventory, ScreenHandlerContext.EMPTY);
	}

	public LecternBindingScreenHandler(int syncId, PlayerInventory playerInventory, PlayerEntity player, World world, BlockPos pos) {
		this(syncId, playerInventory, ScreenHandlerContext.create(world, pos));
	}

	private LecternBindingScreenHandler(int syncId, PlayerInventory playerInventory, ScreenHandlerContext context) {
		super(ModScreenHandlers.LECTERN_BINDING, syncId);
		this.context = context;
		this.playerInventory = playerInventory;
		addBindingSlots();
		addPlayerInventorySlots(playerInventory);
	}

	@Override
	public ItemStack quickMove(PlayerEntity player, int slot) {
		Slot sourceSlot = this.slots.get(slot);
		if (!sourceSlot.hasStack()) {
			return ItemStack.EMPTY;
		}

		ItemStack sourceStack = sourceSlot.getStack();
		ItemStack originalStack = sourceStack.copy();

		if (slot == OUTPUT_SLOT) {
			if (!this.insertItem(sourceStack, PLAYER_INVENTORY_START, this.slots.size(), true)) {
				return ItemStack.EMPTY;
			}

			sourceSlot.onTakeItem(player, sourceStack);
			return originalStack;
		}

		if (slot < PLAYER_INVENTORY_START) {
			if (!this.insertItem(sourceStack, PLAYER_INVENTORY_START, this.slots.size(), true)) {
				return ItemStack.EMPTY;
			}
		} else if (isBookAndQuill(sourceStack)) {
			if (!this.insertItem(sourceStack, BOOK_SLOT, BOOK_SLOT + 1, false)) {
				return ItemStack.EMPTY;
			}
		} else if (hasBookAndQuill() && isEssencePage(sourceStack)) {
			if (!this.insertItem(sourceStack, ESSENCE_SLOT, ESSENCE_SLOT + 1, false)) {
				return ItemStack.EMPTY;
			}
		} else if (hasBookAndQuill() && isFormPage(sourceStack)) {
			if (!this.insertItem(sourceStack, FORM_SLOT, FORM_SLOT + 1, false)) {
				return ItemStack.EMPTY;
			}
		} else {
			return ItemStack.EMPTY;
		}

		if (sourceStack.isEmpty()) {
			sourceSlot.setStack(ItemStack.EMPTY);
		} else {
			sourceSlot.markDirty();
		}

		if (slot == BOOK_SLOT && !hasBookAndQuill()) {
			ejectDependentInputs();
		}

		return originalStack;
	}

	@Override
	public boolean canUse(PlayerEntity player) {
		return canUse(this.context, player, Blocks.LECTERN);
	}

	@Override
	public void onClosed(PlayerEntity player) {
		super.onClosed(player);
		this.bindingInventory.setStack(OUTPUT_SLOT, ItemStack.EMPTY);
		dropInventory(player, this.bindingInventory);
	}

	public boolean hasBookAndQuill() {
		return getSlot(BOOK_SLOT).getStack().isOf(Items.WRITABLE_BOOK);
	}

	private void addBindingSlots() {
		this.addSlot(new Slot(this.bindingInventory, BOOK_SLOT, 66, 42) {
			@Override
			public boolean canInsert(ItemStack stack) {
				return isBookAndQuill(stack);
			}

			@Override
			public int getMaxItemCount() {
				return 1;
			}

			@Override
			public int getMaxItemCount(ItemStack stack) {
				return 1;
			}

			@Override
			public void onTakeItem(PlayerEntity player, ItemStack stack) {
				super.onTakeItem(player, stack);
				if (!hasBookAndQuill()) {
					ejectDependentInputs();
				}
			}
		});
		this.addSlot(new ConditionalSlot(this.bindingInventory, ESSENCE_SLOT, 46, 104, this::hasBookAndQuill) {
			@Override
			public boolean canInsert(ItemStack stack) {
				return isEssencePage(stack);
			}
		});
		this.addSlot(new ConditionalSlot(this.bindingInventory, FORM_SLOT, 85, 104, this::hasBookAndQuill) {
			@Override
			public boolean canInsert(ItemStack stack) {
				return isFormPage(stack);
			}
		});
		this.addSlot(new ConditionalSlot(this.bindingInventory, MODIFIED_INK_SLOT, 184, 31, this::hasBookAndQuill) {
			@Override
			public boolean canInsert(ItemStack stack) {
				return false;
			}

			@Override
			public boolean canTakeItems(PlayerEntity playerEntity) {
				return true;
			}
		});
		this.addSlot(new ConditionalSlot(this.bindingInventory, OUTPUT_SLOT, 184, 78, this::hasBookAndQuill) {
			@Override
			public boolean canInsert(ItemStack stack) {
				return false;
			}

			@Override
			public boolean canTakeItems(PlayerEntity playerEntity) {
				return this.hasStack();
			}

			@Override
			public void onTakeItem(PlayerEntity player, ItemStack stack) {
				consumeInputs();
				playEnchantSound();
				super.onTakeItem(player, stack);
			}
		});
	}

	private void updateOutput() {
		if (this.updatingOutput) {
			return;
		}

		this.updatingOutput = true;
		boolean hasBook = hasBookAndQuill();
		if (hasBook && !this.hadBookAndQuill) {
			playPageTurnSound();
		}

		this.bindingInventory.setStack(OUTPUT_SLOT, hasBook ? createOutput() : ItemStack.EMPTY);
		if (!hasBook && this.hadBookAndQuill && !this.consumingInputs) {
			ejectDependentInputs();
		}

		this.hadBookAndQuill = hasBook;
		this.updatingOutput = false;
	}

	private ItemStack createOutput() {
		if (!hasBookAndQuill()) {
			return ItemStack.EMPTY;
		}

		SpellPageData essencePage = this.bindingInventory.getStack(ESSENCE_SLOT).get(ModComponents.SPELL_PAGE_DATA);
		SpellPageData formPage = this.bindingInventory.getStack(FORM_SLOT).get(ModComponents.SPELL_PAGE_DATA);
		if (essencePage == null || formPage == null) {
			return ItemStack.EMPTY;
		}

		if (!this.playerInventory.player.getEntityWorld().isClient() && (!knowsPageRecipe(essencePage) || !knowsPageRecipe(formPage))) {
			return ItemStack.EMPTY;
		}

		String essence = path(essencePage.essenceId());
		String form = path(formPage.formId());
		Optional<SpellDefinition> spell = SpellRegistry.find(essence, form);
		return spell.map(ModItems::createSpellbookStack).orElse(ItemStack.EMPTY);
	}

	private boolean knowsPageRecipe(SpellPageData page) {
		return SpellKnowledgeService.hasUnlocked(this.playerInventory.player, page.pageId());
	}

	private void consumeInputs() {
		this.consumingInputs = true;
		this.bindingInventory.getStack(BOOK_SLOT).decrement(1);
		this.bindingInventory.getStack(ESSENCE_SLOT).decrement(1);
		this.bindingInventory.getStack(FORM_SLOT).decrement(1);
		this.consumingInputs = false;
		ejectDependentInputs();
		updateOutput();
	}

	private void ejectDependentInputs() {
		for (int slot = ESSENCE_SLOT; slot <= MODIFIED_INK_SLOT; slot++) {
			ItemStack stack = this.bindingInventory.removeStack(slot);
			if (!stack.isEmpty()) {
				this.playerInventory.offerOrDrop(stack);
			}
		}

		this.bindingInventory.setStack(OUTPUT_SLOT, ItemStack.EMPTY);
	}

	private void playPageTurnSound() {
		playSound(SoundEvents.ITEM_BOOK_PAGE_TURN, 0.9F, 0.9F, 0.2F);
	}

	private void playEnchantSound() {
		playSound(SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, 1.0F, 0.85F, 0.3F);
	}

	private void playSound(net.minecraft.sound.SoundEvent sound, float volume, float basePitch, float pitchVariance) {
		this.context.run((world, pos) -> {
			float pitch = basePitch + (world.getRandom().nextFloat() * pitchVariance);
			world.playSound(null, pos, sound, SoundCategory.PLAYERS, volume, pitch);
		});
	}

	private static boolean isBookAndQuill(ItemStack stack) {
		return stack.isOf(Items.WRITABLE_BOOK);
	}

	private static boolean isEssencePage(ItemStack stack) {
		SpellPageData data = stack.get(ModComponents.SPELL_PAGE_DATA);
		return data != null && "essence".equals(data.pageType()) && data.essenceId().isPresent();
	}

	private static boolean isFormPage(ItemStack stack) {
		SpellPageData data = stack.get(ModComponents.SPELL_PAGE_DATA);
		return data != null && "form".equals(data.pageType()) && data.formId().isPresent();
	}

	private static String path(Optional<Identifier> id) {
		return id.map(Identifier::getPath).orElse("");
	}

	private void addPlayerInventorySlots(PlayerInventory playerInventory) {
		for (int row = 0; row < 3; row++) {
			for (int column = 0; column < 9; column++) {
				this.addSlot(new Slot(playerInventory, column + row * 9 + 9, 49 + column * 18, 171 + row * 18));
			}
		}

		for (int column = 0; column < 9; column++) {
			this.addSlot(new Slot(playerInventory, column, 49 + column * 18, 229));
		}
	}

	private static class ConditionalSlot extends Slot {
		private final BooleanSupplier enabled;

		private ConditionalSlot(Inventory inventory, int index, int x, int y, BooleanSupplier enabled) {
			super(inventory, index, x, y);
			this.enabled = enabled;
		}

		@Override
		public boolean isEnabled() {
			return this.enabled.getAsBoolean();
		}

		@Override
		public int getMaxItemCount() {
			return 1;
		}

		@Override
		public int getMaxItemCount(ItemStack stack) {
			return 1;
		}
	}
}
