package stipix.enchanting_decisions;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
//import net.minecraft.screen.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.Blocks;
import java.util.Objects;

public class CustomGrindstoneScreenHandler extends AbstractContainerMenu {
    private final Container result = new ResultContainer();
    final Container input = new SimpleContainer(2) {
        @Override
        public void setChanged() {
            super.setChanged();
            CustomGrindstoneScreenHandler.this.slotsChanged(this);
        }
    };
    private final ContainerLevelAccess context;
    private ItemStack originator;
    private boolean modifyInput = false;
    private SoundEvent sound = SoundEvents.GRINDSTONE_USE;

    public CustomGrindstoneScreenHandler(int syncId, Inventory playerInventory) {
        this(syncId, playerInventory, ContainerLevelAccess.NULL);
    }

    public CustomGrindstoneScreenHandler(int syncId, Inventory playerInventory, ContainerLevelAccess context) {
        super(MenuType.GRINDSTONE, syncId);
        this.context = context;
        this.addSlot(new Slot(this.input, 0, 49, 19) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return EnchantmentHelper.hasAnyEnchantments(stack) || stack.is(Items.BOOK);
            }
        });
        this.addSlot(new Slot(this.input, 1, 49, 40) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return EnchantmentHelper.hasAnyEnchantments(stack) || stack.is(Items.BOOK);
            }
        });
        this.addSlot(new Slot(this.result, 2, 129, 34) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(Player player, ItemStack stack) {
                context.execute((world, pos) -> {
                    //world.syncWorldEvent(WorldEvents.LECTERN_BOOK_PAGE_TURNED, pos, 0);  //AUDIO (grindstone_used)
                    //world.playSoundClient(SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, SoundCategory.BLOCKS, 0.8f, MathHelper.clamp((float)Math.random(),0.7f,1.2f));
                    world.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0f, world.getRandom().nextFloat() * 0.1F + 0.9F);
                });
                if (!input.getItem(0).isEmpty() && !input.getItem(1).isEmpty()){
                    for (int i = 0; i < 2; i++) {
                        if (input.getItem(i).is(Items.BOOK)) {
                            input.getItem(i).shrink(1);
                            if (input.getItem(1 - i).is(Items.ENCHANTED_BOOK)) {
                                //TODO - remove first enchantment from book
                                //CustomGrindstoneScreenHandler.this.input.setStack(0, ItemStack.EMPTY);
                                if (modifyInput) {
                                    input.setItem(1 - i, originator);
                                    slotsChanged(container);
                                }
                            } else if (input.getItem(1 - i).isEnchanted()) {
                                if (modifyInput) {
                                    if(player instanceof ServerPlayer) {
                                        ModCriteria.GRIND_DOWN_CRITERION.trigger((ServerPlayer) player);
                                    }

                                    input.setItem(1 - i, ItemStack.EMPTY);
                                    slotsChanged(container);

                                }
                            }
                        }
                    }
                } else {
                    for (int i = 0; i < 2; i++) {
                        if (input.getItem(i).is(Items.ENCHANTED_BOOK)) {
                            input.getItem(i).shrink(1);
                            slotsChanged(container);
                        } else { //TODO - check if this is good
                            input.setItem(i, ItemStack.EMPTY);
                        }
                    }
                }

            } //end of onTakeItem()


        });
        this.addStandardInventorySlots(playerInventory, 8, 84);
    }

    @Override
    public void slotsChanged(Container inventory) {
        super.slotsChanged(inventory);
        if (inventory == this.input) {
            this.updateResult();
        }
    }

    private void updateResult() {
        this.result.setItem(0, this.getOutputStack(this.input.getItem(0), this.input.getItem(1)));
        this.broadcastChanges();
    }

    private ItemStack getOutputStack(ItemStack firstInput, ItemStack secondInput) {
        if ((firstInput.is(Items.BOOK) && secondInput.isEnchanted() && !Boolean.TRUE.equals(secondInput.get(ModComponents.PLAYER_ENCHANTED))) || (secondInput.is(Items.BOOK) && firstInput.isEnchanted() && !Boolean.TRUE.equals(firstInput.get(ModComponents.PLAYER_ENCHANTED)))) {
            return this.transmute(firstInput, secondInput); //THIS IS WHAT IS INVOKED WHEN TRANSMUTING
        }
        boolean bl = !firstInput.isEmpty() || !secondInput.isEmpty();
        if (!bl) {
            return ItemStack.EMPTY;
        } else if (firstInput.is(Items.ENCHANTED_BOOK) && secondInput.is(Items.BOOK)) {
            if (Objects.requireNonNull(firstInput.get(DataComponents.STORED_ENCHANTMENTS)).size()>1) {
                return this.transferEnchantment(firstInput, secondInput);
            } else {
                return ItemStack.EMPTY;
            }
        } else if (secondInput.is(Items.ENCHANTED_BOOK) && firstInput.is(Items.BOOK)) {
            if (Objects.requireNonNull(secondInput.get(DataComponents.STORED_ENCHANTMENTS)).size()>1) {
                return this.transferEnchantment(secondInput, firstInput);
            } else {
                return ItemStack.EMPTY;
            }
        } else if (firstInput.getCount() <= 1 && secondInput.getCount() <= 1) {
            boolean bl2 = !firstInput.isEmpty() && !secondInput.isEmpty();
            if (!bl2) {
                ItemStack itemStack = !firstInput.isEmpty() ? firstInput : secondInput;
                return !EnchantmentHelper.hasAnyEnchantments(itemStack) ? ItemStack.EMPTY : this.grind(itemStack.copy());
            } else {
                return ItemStack.EMPTY;
            }
        } else {
            return ItemStack.EMPTY;
        }
    }

    private ItemStack transmute(ItemStack firstInput, ItemStack secondInput){
        if (firstInput.is(Items.BOOK) && secondInput.isEnchanted() && !Boolean.TRUE.equals(secondInput.get(ModComponents.PLAYER_ENCHANTED))) {
            ItemStack book = Items.ENCHANTED_BOOK.getDefaultInstance();
            System.out.println(secondInput.getEnchantments());

            for (Holder<Enchantment> e : secondInput.getEnchantments().keySet()){
                book.enchant(e,1);
            }
            modifyInput = true;
            sound = SoundEvents.ENCHANTMENT_TABLE_USE;
            return book;

        } else if (secondInput.is(Items.BOOK) && firstInput.isEnchanted() && !Boolean.TRUE.equals(firstInput.get(ModComponents.PLAYER_ENCHANTED))) {
            ItemStack book = Items.ENCHANTED_BOOK.getDefaultInstance();
            for (Holder<Enchantment> e : firstInput.getEnchantments().keySet()){
                book.enchant(e,1);
            }
            modifyInput = true;
            sound = SoundEvents.ENCHANTMENT_TABLE_USE;
            return book;
        } else {
            return ItemStack.EMPTY;
        }
    }

    private ItemStack transferEnchantment(ItemStack firstInput, ItemStack secondInput) {
        //TODO - UNSHIT THIS FUCK
        ItemStack resultant = Items.ENCHANTED_BOOK.getDefaultInstance();
        //ItemStack originator = Items.ENCHANTED_BOOK.getDefaultStack();
        originator = Items.ENCHANTED_BOOK.getDefaultInstance();
        modifyInput = true;

        EnchantmentHelper.updateEnchantments(resultant, components -> {
            ItemEnchantments itemEnchantmentsComponent = EnchantmentHelper.getEnchantmentsForCrafting(firstInput);

            for (Object2IntMap.Entry<Holder<Enchantment>> entry : itemEnchantmentsComponent.entrySet()) {
                Holder<Enchantment> registryEntry = entry.getKey();
                if (components.getLevel(registryEntry) == 0) {
                    components.upgrade(registryEntry, entry.getIntValue());
                    return;
                    //components.remove();
                }
            }
        });

        EnchantmentHelper.updateEnchantments(originator, components -> {
            ItemEnchantments itemEnchantmentsComponent = EnchantmentHelper.getEnchantmentsForCrafting(firstInput);
            int i = 0;
            for (Object2IntMap.Entry<Holder<Enchantment>> entry : itemEnchantmentsComponent.entrySet()) {
                Holder<Enchantment> registryEntry = entry.getKey();
                if (components.getLevel(registryEntry) == 0) {
                    if(i>0) {
                        components.upgrade(registryEntry, entry.getIntValue());
                    }
                    //components.remove();
                    i++;
                }
            }
        });
        sound = SoundEvents.BOOK_PAGE_TURN;
        return resultant;

    }



    private ItemStack grind(ItemStack item) {
        ItemEnchantments itemEnchantmentsComponent = EnchantmentHelper.updateEnchantments(
                item, components -> components.removeIf(enchantment -> !enchantment.is(EnchantmentTags.CURSE) || enchantment.is(EnchantmentTags.CURSE))
        );
        if (item.is(Items.ENCHANTED_BOOK) && itemEnchantmentsComponent.isEmpty()) {
            item = item.transmuteCopy(Items.BOOK);
        }
        sound = SoundEvents.GRINDSTONE_USE;
        return item;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.context.execute((world, pos) -> this.clearContainer(player, this.input));
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.context, player, Blocks.GRINDSTONE);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slot) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot2 = this.slots.get(slot);
        if (slot2 != null && slot2.hasItem()) {
            ItemStack itemStack2 = slot2.getItem();
            itemStack = itemStack2.copy();
            ItemStack itemStack3 = this.input.getItem(0);
            ItemStack itemStack4 = this.input.getItem(1);
            if (slot == 2) {
                if (!this.moveItemStackTo(itemStack2, 3, 39, true)) {
                    return ItemStack.EMPTY;
                }

                slot2.onQuickCraft(itemStack2, itemStack);
            } else if (slot != 0 && slot != 1) {
                if (!itemStack3.isEmpty() && !itemStack4.isEmpty()) {
                    if (slot >= 3 && slot < 30) {
                        if (!this.moveItemStackTo(itemStack2, 30, 39, false)) {
                            return ItemStack.EMPTY;
                        }
                    } else if (slot >= 30 && slot < 39 && !this.moveItemStackTo(itemStack2, 3, 30, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItemStackTo(itemStack2, 0, 2, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(itemStack2, 3, 39, false)) {
                return ItemStack.EMPTY;
            }

            if (itemStack2.isEmpty()) {
                slot2.setByPlayer(ItemStack.EMPTY);
            } else {
                slot2.setChanged();
            }

            if (itemStack2.getCount() == itemStack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot2.onTake(player, itemStack2);
        }

        return itemStack;
    }

}
