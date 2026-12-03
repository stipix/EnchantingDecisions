package stipix.enchanting_decisions;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundRenameItemPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.Objects;

@Environment(EnvType.CLIENT)
public class CustomAnvilScreen extends ItemCombinerScreen<CustomAnvilScreenHandler> {
    private static final Identifier TEXT_FIELD_TEXTURE = Identifier.parse("container/anvil/text_field");
    private static final Identifier TEXT_FIELD_DISABLED_TEXTURE = Identifier.parse("container/anvil/text_field_disabled");
    private static final Identifier ERROR_TEXTURE = Identifier.parse("container/anvil/error");
    private static final Identifier TEXTURE = Identifier.parse("textures/gui/container/anvil.png");
    private EditBox nameField;
    private final Player player;

    public CustomAnvilScreen(CustomAnvilScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title, TEXTURE);
        this.player = inventory.player;
        this.titleLabelX = 60;
    }

    @Override
    protected void subInit() {
        int i = (this.width - this.imageWidth) / 2;
        int j = (this.height - this.imageHeight) / 2;
        this.nameField = new EditBox(this.font, i + 62, j + 24, 103, 12, Component.translatable("container.repair"));
        this.nameField.setCanLoseFocus(false);
        this.nameField.setTextColor(-1);
        this.nameField.setTextColorUneditable(-1);
        this.nameField.setBordered(false);
        this.nameField.setMaxLength(50);
        this.nameField.setResponder(this::onRenamed);
        this.nameField.setValue("");
        this.addRenderableWidget(this.nameField);
        this.nameField.setEditable(this.menu.getSlot(0).hasItem());
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        this.minecraft.player.experienceDisplayStartTick = this.minecraft.player.tickCount;
    }

    @Override
    protected void setInitialFocus() {
        this.setInitialFocus(this.nameField);
    }

    @Override
    public void resize(int width, int height) {
        String string = this.nameField.getValue();
        this.init(width, height);
        this.nameField.setValue(string);
    }

    @Override
    public boolean keyPressed(KeyEvent input) {
        if (input.isEscape()) {
            this.minecraft.player.closeContainer();
            return true;
        } else {
            return !this.nameField.keyPressed(input) && !this.nameField.isActive() ? super.keyPressed(input) : true;
        }
    }

    private void onRenamed(String name) {
        Slot slot = this.menu.getSlot(0);
        if (slot.hasItem()) {
            String string = name;
            if (!slot.getItem().has(DataComponents.CUSTOM_NAME) && name.equals(slot.getItem().getHoverName().getString())) {
                string = "";
            }

            if (this.menu.setNewItemName(string)) {
                assert Objects.requireNonNull(this.minecraft).player != null;
                this.minecraft.player.connection.send(new ServerboundRenameItemPacket(string));
            }
        }
    }

//    @Override
//    protected void renderLabels(GuiGraphicsExtractor context, int mouseX, int mouseY) {
//        super.renderLabels(context, mouseX, mouseY);
//        /*
//        int i = this.handler.getLevelCost();
//        if (i > 0) {
//            int j = -8323296;
//            Text text;
//            if (i >= 40 && !this.client.player.isInCreativeMode()) {
//                text = TOO_EXPENSIVE_TEXT;
//                j = -40864;
//            } else if (!this.handler.getSlot(2).hasStack()) {
//                text = null;
//            } else {
//                text = Text.translatable("container.repair.cost", new Object[]{i});
//                if (!this.handler.getSlot(2).canTakeItems(this.player)) {
//                    j = -40864;
//                }
//            }
//
//            if (text != null) {
//                int k = this.imageWidth - 8 - this.textRenderer.getWidth(text) - 2;
//                int l = 69;
//                context.fill(k - 2, 67, this.imageWidth - 8, 79, 1325400064);
//                context.drawTextWithShadow(this.textRenderer, text, k, 69, j);
//            }
//        }
//        */
//    }

    @Override
    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, final float a){
        super.extractBackground(context, mouseX, mouseY, a);
        context.blitSprite(
                RenderPipelines.GUI_TEXTURED, this.menu.getSlot(0).hasItem() ? TEXT_FIELD_TEXTURE : TEXT_FIELD_DISABLED_TEXTURE, this.leftPos + 59, this.topPos + 20, 110, 16
        );
    }

    @Override
    protected void extractErrorIcon(GuiGraphicsExtractor context, int x, int y) {
        if ((this.menu.getSlot(0).hasItem() || this.menu.getSlot(1).hasItem()) && !this.menu.getSlot(this.menu.getResultSlot()).hasItem()) {
            context.blitSprite(RenderPipelines.GUI_TEXTURED, ERROR_TEXTURE, x + 99, y + 45, 28, 21);
        }
    }

    @Override
    public void slotChanged(AbstractContainerMenu handler, int slotId, ItemStack stack) {
        if (slotId == 0) {
            this.nameField.setValue(stack.isEmpty() ? "" : stack.getHoverName().getString());
            this.nameField.setEditable(!stack.isEmpty());
            this.setFocused(this.nameField);
        }
    }
}

