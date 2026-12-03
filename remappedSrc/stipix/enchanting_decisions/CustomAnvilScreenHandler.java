package stipix.enchanting_decisions;


import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.StringUtil;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;

public class CustomAnvilScreenHandler extends ItemCombinerMenu {

    private int materialLeftover = 0;
    private @Nullable String newItemName;

    public CustomAnvilScreenHandler(int syncId, Inventory inventory) {
        this(syncId, inventory, ContainerLevelAccess.NULL);
    }


    public CustomAnvilScreenHandler(int syncId, Inventory playerInventory, ContainerLevelAccess context) {
        super(ModScreenHandlers.CUSTOM_ANVIL_SCREEN_HANDLER, syncId, playerInventory, context, getForgingSlotsManager());
    }


    private static ItemCombinerMenuSlotDefinition getForgingSlotsManager() {
        return ItemCombinerMenuSlotDefinition.create().withSlot(0, 27, 47, stack -> true).withSlot(1, 76, 47, stack -> true).withResultSlot(2, 134, 47).build();
    }

    @Nullable
    private static String sanitize(String name) {
        String string = StringUtil.filterText(name);
        return string.length() <= 50 ? string : null;
    }

    //TODO - Have renaming work again (gotta prioritize enabling output for single items)
    public boolean setNewItemName(String newItemName) {
        String string = sanitize(newItemName);
        if (string != null && !string.equals(this.newItemName)) {
            this.newItemName = string;
            if (this.getSlot(2).hasItem()) {
                ItemStack itemStack = this.getSlot(2).getItem();
                if (StringUtil.isBlank(string)) {
                    itemStack.remove(DataComponents.CUSTOM_NAME);
                } else {
                    itemStack.set(DataComponents.CUSTOM_NAME, Component.literal(string));
                }
            }

            this.createResult();
            return true;
        } else {
            return false;
        }
    }

    @Override
    protected void onTake(Player player, ItemStack stack) {
   
        this.inputSlots.getItem(1).setCount(materialLeftover);


        if (player instanceof ServerPlayer serverPlayerEntity && //TODO - WHAT
                !StringUtil.isBlank(this.newItemName)
                && !this.inputSlots.getItem(0).getHoverName().getString().equals(this.newItemName)) {
            serverPlayerEntity.getTextFilter().processStreamMessage(this.newItemName);


        }






        this.inputSlots.setItem(0, ItemStack.EMPTY);
        this.access.execute((world, pos) -> {
            BlockState blockState = world.getBlockState(pos);
            if (!player.hasInfiniteMaterials() && blockState.is(BlockTags.ANVIL) && player.getRandom().nextFloat() < 0.10F) { //base 12% chance of damaging
                BlockState blockState2 = AnvilBlock.damage(blockState);
                if (blockState2 == null) {
                    world.removeBlock(pos, false);
                    world.levelEvent(LevelEvent.SOUND_ANVIL_BROKEN, pos, 0);
                } else {
                    world.setBlock(pos, blockState2, Block.UPDATE_CLIENTS);
                    world.levelEvent(LevelEvent.SOUND_ANVIL_USED, pos, 0);         //AUDIO (anvil_used)
                }
            } else {
                world.levelEvent(LevelEvent.SOUND_ANVIL_USED, pos, 0);           //AUDIO
            }
        });
    }

    @Override
    protected boolean isValidBlock(BlockState state) {
        return state.is(BlockTags.ANVIL);
    }

    @Override
    public void createResult() {
        //this.output.setStack(0, ItemStack.EMPTY);
        ItemStack originalInput = this.inputSlots.getItem(0);
        int i = 0;
        if (!originalInput.isEmpty() &&
                originalInput.isDamaged() &&
                !this.inputSlots.getItem(1).isEmpty() &&
                originalInput.isValidRepairItem(this.inputSlots.getItem(1))) {

            ItemStack targetCopy = originalInput.copy();
            ItemStack repairItem = this.inputSlots.getItem(1);
            if (!repairItem.isEmpty()) {
                if (targetCopy.isDamageableItem() && originalInput.isValidRepairItem(repairItem)) {

                    this.materialLeftover=repairItem.getCount();

                    float mendingBonus=0;
                    for(Holder<Enchantment> e : targetCopy.getEnchantments().keySet()){
                        if(e.is(Enchantments.MENDING)){
                            mendingBonus = 0.06f* targetCopy.getEnchantments().getLevel(e);
                        }
                    }
                    float repairTax;
                    if(targetCopy.get(DataComponents.ENCHANTABLE)!= null) {
                        float numerator = (float)EnchantabilityCosts.getEnchantabilityUsed(targetCopy);
                        float denominator;

                        try{
                            denominator = MiscToolEnchantabilities.getEnchantability(targetCopy.getItem()).get();
                        } catch (NullPointerException e) {
                            denominator = (float)Objects.requireNonNull(targetCopy.get(DataComponents.ENCHANTABLE)).value();
                        }

                        repairTax = (numerator/denominator)*0.18f;
                    }else{
                        repairTax = 0.0f;
                    }
                    //k is the lesser durability between 1/4 dur and current amount
                    int k = Math.min(targetCopy.getDamageValue(), (int)(targetCopy.getMaxDamage()*(mendingBonus+0.3f-repairTax)));

                    if (k <= 0) {
                        this.resultSlots.setItem(0, ItemStack.EMPTY);
                        return;
                    }

                    //counts out how much you can repair, based off how many materials you have
                    for (int m = 0; k > 0 &&
                            m < repairItem.getCount(); m++) {
                        this.materialLeftover -= 1;
                        int n = targetCopy.getDamageValue() - k;
                        targetCopy.setDamageValue(n);
                        i++;
                        k = Math.min(targetCopy.getDamageValue(), (int)(targetCopy.getMaxDamage()*(mendingBonus+0.3f-repairTax)));
                    }

                }

            }//end of repair section

            if (i <= 0) {
                targetCopy = ItemStack.EMPTY;
            }

            //Handles book combination
            this.resultSlots.setItem(0, targetCopy);
            this.broadcastChanges();
        } else if (this.inputSlots.getItem(0).is(Items.ENCHANTED_BOOK) && this.inputSlots.getItem(1).is(Items.ENCHANTED_BOOK)) {
            ItemStack out = Items.ENCHANTED_BOOK.getDefaultInstance();
            ItemEnchantments input_1 = Objects.requireNonNull(this.inputSlots.getItem(0).get(DataComponents.STORED_ENCHANTMENTS));
            ItemEnchantments input_2 = Objects.requireNonNull(this.inputSlots.getItem(1).get(DataComponents.STORED_ENCHANTMENTS));

            //Making sure both books have only 1 enchantment, and it's the same kind
            if ((input_1.keySet().size() == 1) && (input_2.keySet().size() == 1)){
                for (Holder<Enchantment> entry : input_1.keySet()){
                    if(input_2.keySet().contains(entry)){
                        //Making sure enchantments can't exceed their max level
                        if(input_1.getLevel(entry) < entry.value().getMaxLevel() && input_2.getLevel(entry) < entry.value().getMaxLevel()){
                            out.enchant(entry, Math.min((input_1.getLevel(entry) + (input_2.getLevel(entry))), entry.value().getMaxLevel()));
                            this.resultSlots.setItem(0, out);
                            break;
                        }
                    }
                    this.resultSlots.setItem(0, ItemStack.EMPTY);
                    break;
                }
            }

        } else {
            ItemStack targetCopy = this.inputSlots.getItem(0).copy();
            if (this.newItemName != null && !StringUtil.isBlank(this.newItemName) && this.inputSlots.getItem(1).isEmpty()) {
                if (!this.newItemName.equals(originalInput.getHoverName().getString())) {
                    targetCopy.set(DataComponents.CUSTOM_NAME, Component.literal(this.newItemName));
                    this.resultSlots.setItem(0,targetCopy);
                }
            } else if (originalInput.has(DataComponents.CUSTOM_NAME)) {
                targetCopy.remove(DataComponents.CUSTOM_NAME);
                this.resultSlots.setItem(0,targetCopy);
            } else {
                this.resultSlots.setItem(0, ItemStack.EMPTY);
            }
        }

    }



}
