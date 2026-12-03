
package stipix.enchanting_decisions;


import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import net.fabricmc.fabric.api.item.v1.EnchantingContext;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
//import net.minecraft.screen.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.Prediction;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.enchantment.Enchantable;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;

public class CustomEnchantmentScreenHandler extends AbstractContainerMenu{
    static final Identifier EMPTY_LAPIS_LAZULI_SLOT_TEXTURE = Identifier.withDefaultNamespace("container/slot/lapis_lazuli");
    private final Container inventory;

    private final ContainerLevelAccess context;

    public final int[] enchantmentPower = new int[3];
    public final int[] enchantmentId = new int[]{-1, -1, -1};
    public final int[] enchantmentLevel = new int[]{-1, -1, -1};


    //both properties hold 16 enchantments, far above the max number of enchants one type of armor can hold, should be swapped to be adaptive later
    private int[] enchantment;//carries the ID's fo each enchantment that can be used
    private int[] enchantmentTier;//carries the tier of the enchantment (like the II in Unbreaking II)
    private int[] selectedTier;//carries the tier of the enchantment (like the II in Unbreaking II)
    public DataSlot usedEnchantable = DataSlot.standalone();
    public DataSlot fuel = DataSlot.standalone();


    public CustomEnchantmentScreenHandler(int syncId, Inventory playerInventory) {
        this(syncId, playerInventory, ContainerLevelAccess.NULL);
    }

    public CustomEnchantmentScreenHandler(int syncId, Inventory playerInventory, ContainerLevelAccess context) {
        super(ModScreenHandlers.CUSTOM_ENCHANTMENT_SCREEN_HANDLER, syncId);
        this.context = context;

        CustomEnchantmentScreenHandler handler = this;

        enchantment = new int[16];
        enchantmentTier = new int[16];
        selectedTier = new int[16];
        inventory = new SimpleContainer(3){
            @Override
            public void setChanged() {
                super.setChanged();
                handler.slotsChanged(this);
            }
        };
        for(int i = 0; i < 16; i++) {
            enchantment[i] = -1;
            enchantmentTier[i] = 0;
            selectedTier[i] = 0;
        }
        BlockEntity entity =  this.context.evaluate((Level::getBlockEntity), null);
        if(entity != null) {
            if(entity instanceof EtableFuelLevelInterface fuelLevelInterface){
                fuel.set(fuelLevelInterface.enchantingDecisions$getFuelLevel());
            }
        }
        //Input stack
        this.addSlot(new Slot(this.inventory, 0, 15, 46) {
            @Override
            public int getMaxStackSize() {
                return 1;
            }

            @Override
            public void setByPlayer(@NonNull ItemStack stack, @NonNull ItemStack previousStack) {
                onSetInput(stack);
                super.setByPlayer(stack, previousStack);
            }

            @Override
            public void onTake(@NonNull Player player, @NonNull ItemStack stack) {
                onTakeInput();
                super.onTake(player, stack);
            }
        });
        //lapis fuel stack
        this.addSlot(new Slot(this.inventory, 1, 158, 5) {
            @Override
            public boolean mayPlace(@NonNull ItemStack stack) {
                return stack.is(Items.LAPIS_LAZULI);
            }


            @Override
            public Identifier getNoItemIcon() {
                return CustomEnchantmentScreenHandler.EMPTY_LAPIS_LAZULI_SLOT_TEXTURE;
            }

            @Override
            public void setByPlayer(@NonNull ItemStack stack, @NonNull ItemStack previousStack) {
                onRefuel(stack);
                super.setByPlayer(stack, previousStack);
            }
        });
        //output stack
        this.addSlot(new Slot(this.inventory, 2, 158, 46) {
            @Override
            public boolean mayPlace(@NonNull ItemStack stack) {
                return false;
            }

            @Override
            public boolean mayPickup(@NonNull Player player) {
                if(fuel.get() >= usedEnchantable.get()){
                    return super.isActive();
                }else {
                    return false;
                }
            }

            @Override
            public void onTake(@NonNull Player player, @NonNull ItemStack stack) {
                onTakeOutput(player, stack);
                super.onTake(player, stack);
            }
        });
        this.addStandardInventorySlots(playerInventory, 10, 80);
        for(int i = 0; i < 16; i++) {
            this.addDataSlot(DataSlot.shared(enchantment, i));
        }
        for(int i = 0; i < 16; i++) {
            this.addDataSlot(DataSlot.shared(enchantmentTier, i));
        }
        for(int i = 0; i < 16; i++) {
            this.addDataSlot(DataSlot.shared(selectedTier, i));
        }
        this.addDataSlot(usedEnchantable);
        this.addDataSlot(fuel);
        this.addDataSlot(DataSlot.shared(this.enchantmentPower, 0));
        this.addDataSlot(DataSlot.shared(this.enchantmentPower, 1));
        this.addDataSlot(DataSlot.shared(this.enchantmentPower, 2));
        this.addDataSlot(DataSlot.shared(this.enchantmentId, 0));
        this.addDataSlot(DataSlot.shared(this.enchantmentId, 1));
        this.addDataSlot(DataSlot.shared(this.enchantmentId, 2));
        this.addDataSlot(DataSlot.shared(this.enchantmentLevel, 0));
        this.addDataSlot(DataSlot.shared(this.enchantmentLevel, 1));
        this.addDataSlot(DataSlot.shared(this.enchantmentLevel, 2));
    }

    private void onRefuel(ItemStack fuelStack) {

        if(fuelStack.isEmpty()) {
            return;
        }
        this.context.execute((world, pos) -> {
            BlockEntity entity = world.getBlockEntity(pos);
            if(entity instanceof EtableFuelLevelInterface fuelInterface){
                int fuelAdded = Math.min(fuelStack.getCount(), (64-fuel.get())/2);
                fuelInterface.enchantingDecisions$setFuelLevel(fuel.get() + 2*fuelAdded);
                fuel.set(fuelInterface.enchantingDecisions$getFuelLevel());
                fuelStack.shrink(fuelAdded);
                if(fuelStack.isEmpty()){
                    inventory.removeItemNoUpdate(1);
                }
            }
        });

    }


    /*
            Function: onSetInput
            Brief: used to read the type of item and enchantments when a new input is selected, and find compatible and available enchantments
            return: none
            parameters:
                ItemStack, input item slot to be scanned
     */
    protected void onSetInput(ItemStack inputStack) {

        if (!inputStack.isEmpty() && getItemEnchantability(inputStack) != 0 && !inputStack.is(Items.BOOK)) {
            this.context.execute((world, pos) -> {
                ItemEnchantments enchants = inputStack.getEnchantments();
                this.enchantmentPower[0] = 1;
                Registry<Enchantment> EnchantRegistry =  world.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);

                Stream<Enchantment> availableEnchantments = Stream.empty();
                for (BlockPos blockPos : EnchantingTableBlock.BOOKSHELF_OFFSETS) {
                    availableEnchantments = Stream.concat(availableEnchantments, checkAvailableEnchants(world, pos, blockPos));
                }

                List<Enchantment> availableList = new java.util.ArrayList<>(availableEnchantments.toList());


                int latest = 0;


                for (int i = 0; i < enchantment.length; i++) {
                    enchantment[i] = -1;
                    enchantmentTier[i] = 0;
                    selectedTier[i] = 0;
                }

                //iterate over the available list to
                availableList.sort(Comparator.comparing(enchant -> enchant.description().getString()));
                for (Enchantment available : availableList) {
                    if(inputStack.canBeEnchantedWith(EnchantRegistry.wrapAsHolder(available), EnchantingContext.ACCEPTABLE)){
                        boolean repeatflag = false;
                        //checks for and handles repeated enchantments
                        for (int i = 0; i < enchantment.length; i++) {
                            if(enchantment[i] ==  EnchantRegistry.getId(available)) {
                                enchantmentTier[i] += 1;
                                if(enchantmentTier[i] > available.getMaxLevel()){
                                    enchantmentTier[i] = available.getMaxLevel();
                                }
                                repeatflag = true;
                            }
                        }
                        //if it is not a repeat, add it to the entry
                        if(!repeatflag) {
                            if(latest < 16) {
                                enchantment[latest] = EnchantRegistry.getId(available);
                                enchantmentTier[latest] = 1;
                                latest++;
                            }
                        }
                    }
                }
                for (Holder<Enchantment> enchantmentRegistryEntry : inputStack.getEnchantments().keySet()){
                    int level = enchants.getLevel(EnchantRegistry.wrapAsHolder(enchantmentRegistryEntry.value()));
                    boolean intableflag = false;
                    for( int i = 0; i < enchantment.length; i++){
                        if(EnchantRegistry.byId(enchantment[i]) == enchantmentRegistryEntry.value()){
                            selectedTier[i] = level;
                            intableflag = true;
                        }
                    }
                    if(!intableflag){
                        enchantment[latest] = EnchantRegistry.getId(enchantmentRegistryEntry.value());
                        selectedTier[latest] = level;
                        latest++;
                    }
                }

                //create the proposed item
                ItemStack proposed = inputStack.copy();
                for(int i = 0; i < enchantment.length; i++) {
                    if(selectedTier[i] > 0) {
                        proposed.enchant(EnchantRegistry.wrapAsHolder(EnchantRegistry.byId(enchantment[i])), selectedTier[i]);
                    }
                }
                inventory.setItem(2, proposed);


                this.broadcastChanges();
            });
        }

    }



    /*
            Function: onTakeInput
            Brief: used to reset the enchanting table when the input is removed
            return: none
            parameters:
                none
     */
    protected void onTakeInput(){

        this.context.execute((world, pos) -> {

            for (int i = 0; i < enchantment.length; i++) {
                enchantment[i] = -1;
                enchantmentTier[i] = 0;
                selectedTier[i] = 0;
            }
            inventory.removeItemNoUpdate(2);
            this.broadcastChanges();
        });
    }



    /*
            Function: onTakeOutput
            Brief: resets the enchanting table, updates player stats, consumes fuel, and plays sound after taking output
            return: none
            parameters:
                PlayerEntity, the player that interacted with the output slot
                ItemStack, the item stack stored in the output slot
     */
    protected void onTakeOutput(Player player, ItemStack output){

        this.context.execute((world, pos) -> {
            ItemStack inputStack = inventory.getItem(0);
            this.enchantmentPower[0] = 0;
            for (int i = 0; i < enchantment.length; i++) {
                enchantment[i] = -1;
                enchantmentTier[i] = 0;
                selectedTier[i] = 0;
            }
            //Consume fuel
            int fuelConsumed = Math.max(usedEnchantable.get() - EnchantabilityCosts.getEnchantabilityUsed(inputStack),0);
            BlockEntity entity = world.getBlockEntity(pos);
            if(entity instanceof EtableFuelLevelInterface fuelInterface){
                fuelInterface.enchantingDecisions$setFuelLevel(fuelInterface.enchantingDecisions$getFuelLevel() - fuelConsumed);
                fuel.set(fuelInterface.enchantingDecisions$getFuelLevel());
            }

            //only count an enchantment when the player increases the enchantments on the item
            if(fuelConsumed > 0) {
                //unable to implement achievements and sfx(?) without player entity
                player.awardStat(Stats.ENCHANT_ITEM);
                if (player instanceof ServerPlayer) {
                    CriteriaTriggers.ENCHANTED_ITEM.trigger((ServerPlayer) player, output, 1);
                }

                world.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0F, world.getRandom().nextFloat() * 0.1F + 0.9F);
            }

            inventory.removeItemNoUpdate(0);//delete input as the user has the output now
            this.broadcastChanges();
        });
    }


/*
    Function: checkAvailableEnchants
    Parameters: World, the world data
                BlockPos, the position of the enchanting table
                BlockPos, the offset from the table to the block to be checked
    return: Stream, all enchantments contained in the block
    Description: takes a block to be check and checks if the block has access to the table and if it contains any enchantments the table can use

 */

    private Stream<Enchantment> checkAvailableEnchants(Level world, BlockPos tablePos, BlockPos providerOffset){
        //create container stream
        Stream<Enchantment> containedEnchantments = Stream.empty();

        //acquire the block state of the block being checked
        BlockState PowerSource = world.getBlockState(tablePos.offset(providerOffset));

        //check if the block is a chiseled Bookshelf and has an air (ish) block between them and the enchanting table
        if(PowerSource.getBlock() == Blocks.CHISELED_BOOKSHELF &&
                world.getBlockState(tablePos.offset(providerOffset.getX() / 2, providerOffset.getY(), providerOffset.getZ() / 2)).is(BlockTags.ENCHANTMENT_POWER_TRANSMITTER)){
            NonNullList<ItemStack> books;
            //get the bookshelf inventory
            BlockEntity inventory = world.getBlockEntity(tablePos.offset(providerOffset));
            if(inventory instanceof ChiseledBookShelfBlockEntity) {
                books = ((ChiseledBookShelfBlockEntity) inventory).getItems();


                //check every enchantment in every book on the shelf
                for (ItemStack itemStack : books) {
                    if (itemStack.getComponents().keySet().contains(DataComponents.STORED_ENCHANTMENTS)) {
                        Object enchant = itemStack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, 0);
                        if(enchant instanceof ItemEnchantments enchantmentsComponent) {
                            for (Holder<Enchantment> enchantmentRegistry : enchantmentsComponent.keySet()) {
                                Enchantment enchantment = enchantmentRegistry.value();
                                //append the contained enchantment to the output steam
                                for(int i = 0; i < enchantmentsComponent.getLevel(enchantmentRegistry); i++){
                                    containedEnchantments = Stream.concat(containedEnchantments, Stream.of(enchantment));
                                }

                            }
                        }
                    }

                }
            }
        }
        return containedEnchantments;
    }


//    public boolean updateSelectedTier(Player player, int enchant, int tier){
//
//        if(enchantment[enchant] == -1) return false;
//
//        Registry<Enchantment> EnchantRegistry = player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
//        Enchantment affected = EnchantRegistry.byId(enchantment[enchant]);
//        Holder<Enchantment> toBeAdded = EnchantRegistry.wrapAsHolder(affected);
//
//        if(!(EnchantmentHelper.isEnchantmentCompatible(inventory.getItem(2).getEnchantments().keySet(), toBeAdded)
//                || inventory.getItem(2).getEnchantments().getLevel(toBeAdded) > 0))
//            return false;//allow you to add allowed enchants or enchants that are already there
//
//        if(tier > enchantmentTier[enchant] || tier < 0){
//            return false;
//        }
//
//
//
//        this.context.execute((world, pos) -> {
//            int enchantability = getItemEnchantability(getInput());
//            //create a copy with the changed enchantment removed, then re-enchant with the new selected tier
//            ItemStack proposed = inventory.getItem(0).copy();
//            EnchantmentHelper.updateEnchantments(
//                    proposed, components -> components.removeIf(enchantment -> enchantment.is(EnchantRegistry.getKey(affected))));
//            proposed.enchant(EnchantRegistry.wrapAsHolder(affected), tier);
//
//            int enchantabilityUsed = EnchantabilityCosts.getEnchantabilityUsed(proposed);
//            proposed.set(ModComponents.PLAYER_ENCHANTED, Boolean.TRUE);//Mark the item as player enchanted to prevent player from grinding it into books on the grindstone
//
//            //Remove the wild enchantment text as the item can no longer be harvested
//            List<Component> lines = new java.util.ArrayList<>(Objects.requireNonNull(proposed.getComponents().get(DataComponents.LORE)).lines());
//            lines.removeIf((text) ->
//                    text.equals(Component.translatable("enchanting-decisions.natural_enchantment1"))
//                            || text.equals(Component.translatable("enchanting-decisions.natural_enchantment2"))
//            );
//
//            ItemLore newLore = new ItemLore(lines);
//            proposed.set(DataComponents.LORE, newLore);
//
//
//            if( enchantability >= enchantabilityUsed //does not exceed items enchantability
//            ) {
//                inventory.setItem(2, proposed);
//                usedEnchantable.set(enchantabilityUsed);
//                //click works
//                world.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.UI, 1.0F,  0.9F);
//
//            } else {
//                world.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.UI, 1.0F,  1.2F);
//            }
//        });
//        return true;
//    }


    /*
        Function: onButtonCLick
        Brief: handled Enchantment screen button presses to increment or decrement enchantment values
        return: bool, returns true if the button click is valid
        parameters:
            PlayerEntity, the player that clicked on the buttons
            int, a bit compressed int to carry the button ID (bits 0-16) and if the enchantment at that ID should be decremented or incremented (bits 17, 18)
    */
    @Override
    public boolean clickMenuButton(Player player, int id) {
        int buttonID = id & 0xFFFF;
        int selection = id>>16 & 0x3;
        if(enchantment[buttonID] == -1) return false;

        this.context.execute((world, pos) -> {
            Registry<Enchantment> EnchantRegistry = player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            Holder<Enchantment> toBeAdded = EnchantRegistry.wrapAsHolder(EnchantRegistry.byId(enchantment[buttonID]));

            int enchantability = getItemEnchantability(getInput());
            int prevTier = selectedTier[buttonID];

            if (selection == 2) {//increase enchantment level

                if (EnchantmentHelper.isEnchantmentCompatible(inventory.getItem(2).getEnchantments().keySet(), toBeAdded)
                    || inventory.getItem(2).getEnchantments().getLevel(toBeAdded) > 0) {
                    selectedTier[buttonID]++;
                    if (selectedTier[buttonID] > enchantmentTier[buttonID]) {
                        selectedTier[buttonID] = prevTier;
                    }
                }


            } else if (selection == 1) {//decrement tier
                selectedTier[buttonID]--;
                if (selectedTier[buttonID] < 0) {
                    selectedTier[buttonID] = prevTier;
                }

            }
            //create a copy of the input stack and remove all enchantments that are not curses, the reapply all enchants that are selected by the player
            ItemStack proposed = inventory.getItem(0).copy();
            EnchantmentHelper.updateEnchantments(
                    proposed, components -> components.removeIf(enchantment -> !enchantment.is(EnchantmentTags.CURSE)));
            for (int i = 0; i < enchantment.length; i++) {
                if (selectedTier[i] > 0) {
                    proposed.enchant(EnchantRegistry.wrapAsHolder(EnchantRegistry.byId(enchantment[i])), selectedTier[i]);
                }
            }
            int enchantabilityUsed = EnchantabilityCosts.getEnchantabilityUsed(proposed);
            proposed.set(ModComponents.PLAYER_ENCHANTED, Boolean.TRUE);//Mark the item as player enchanted to prevent player from grinding it into books on the grindstone

            //Remove the wild enchantment text as the item can no longer be harvested
            List<Component> lines = new java.util.ArrayList<>(Objects.requireNonNull(proposed.getComponents().get(DataComponents.LORE)).lines());
            lines.removeIf((text) ->
                       text.equals(Component.translatable("enchanting-decisions.natural_enchantment1"))
                    || text.equals(Component.translatable("enchanting-decisions.natural_enchantment2"))
            );

            ItemLore newLore = new ItemLore(lines);
            proposed.set(DataComponents.LORE, newLore);


            if(     enchantability >= enchantabilityUsed //does not exceed items enchantability
                    && selectedTier[buttonID] != prevTier //the tier is actually changing
//                            && fuel.get() >= Math.max(usedEnchantable.get() - EnchantabilityCosts.getEnchantabilityUsed(proposed),0)// the player as the fuel for the new selection
            ) {
                inventory.setItem(2, proposed);
                usedEnchantable.set(enchantabilityUsed);
                //click works
                world.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.UI, 1.0F,  0.9F);

            } else {
                //click doesnt work
                selectedTier[buttonID] = prevTier;
                world.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.UI, 1.0F,  1.2F);
            }
        });
        return true;
    }


    public int getItemEnchantability(ItemStack item){
        Enchantable comp  = item.getComponents().get(DataComponents.ENCHANTABLE);
        int enchantability;

        try{
            enchantability = MiscToolEnchantabilities.getEnchantability(item.getItem()).get();
        } catch (NullPointerException e) {
            if(comp != null) {
                enchantability = comp.value();
            } else {
                enchantability = 0;
            }
        }


        return enchantability;

    }

    public ItemStack getproposed(){
        return inventory.getItem(2).copy();
    }

    public ItemStack getInput(){
        return inventory.getItem(0).copy();
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.context.execute((world, pos) -> {
            for(int i = 0; i < 2; i++){
                ItemStack stack = inventory.removeItemNoUpdate(i);
                boolean bl = player.isRemoved() && player.getRemovalReason() != Entity.RemovalReason.CHANGED_DIMENSION;
                boolean bl2 = player instanceof ServerPlayer serverPlayerEntity && serverPlayerEntity.hasDisconnected();
                if (bl || bl2) {
                    player.drop(stack, false, Prediction.SERVER_ONLY);
                } else if (player instanceof ServerPlayer) {
                    player.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
                }
            }
        });
    }

    public int[] getEnchants(){
        return enchantment;
    }

    public int[] getEnchantsTier(){
        return enchantmentTier;
    }

    public int[] getSelectedTier(){
        return selectedTier;
    }


    public int getLapisCount() {
        return fuel.get();
    }



    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.context, player, Blocks.ENCHANTING_TABLE);
    }


    @Override
    public ItemStack quickMoveStack(Player player, int slot) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot2 = this.slots.get(slot);
        if (slot2 != null && slot2.hasItem()) {
            ItemStack itemStack2 = slot2.getItem();
            itemStack = itemStack2.copy();
            if (slot == 0) {
                if (!this.moveItemStackTo(itemStack2, 2, 38, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (slot == 1) {
                if (!this.moveItemStackTo(itemStack2, 2, 38, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (itemStack2.is(Items.LAPIS_LAZULI)) {
                if (!this.moveItemStackTo(itemStack2, 1, 2, true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (this.slots.get(0).hasItem() || !this.slots.get(0).mayPlace(itemStack2)) {
                    return ItemStack.EMPTY;
                }

                ItemStack itemStack3 = itemStack2.copyWithCount(1);
                itemStack2.shrink(1);
                this.slots.get(0).setByPlayer(itemStack3);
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


