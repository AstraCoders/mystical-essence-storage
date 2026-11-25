package com.lucasmellof.mes.client;

import com.lucasmellof.mes.MysticalEssenceConfig;
import com.lucasmellof.mes.menu.EssenceStorageMenu;
import com.lucasmellof.mes.storage.EssenceTier;
import com.lucasmellof.mes.MysticalEssenceStorage;
import com.lucasmellof.mes.block.EssenceStorageBlockEntity;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.Locale;
import java.util.function.Supplier;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 24/11/2026
 */
public final class EssenceStorageScreen extends AbstractContainerScreen<EssenceStorageMenu> {
    private static final String KEY = "gui.mysticalessencestorage.";
    private static final int BAR_WIDTH = 40;
    private static final int BAR_HEIGHT = 8;
    private final Button[] tiers = new Button[EssenceTier.TIERS.length];
    private Button modeButton;
    private boolean compartmentRightClick;

    public EssenceStorageScreen(EssenceStorageMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 193;
        inventoryLabelY = 100;
    }

    @Override
    protected void init() {
        super.init();
        for (int i = 0; i < tiers.length; i++) {
            int slot = i;
            int x = leftPos + 28 + i % 3 * 41;
            int y = topPos + 36 + i / 3 * 29;
            tiers[i] = addRenderableWidget(new Button(x, y, 38, 27, Component.empty(),
                button -> click(hasShiftDown() ? EssenceStorageMenu.QUICK_MOVE_BUTTON_START + slot : slot),
                    Supplier::get) {
                @Override
                public boolean mouseClicked(double mouseX, double mouseY, int button) {
                    if (clicked(mouseX, mouseY) && canClone(InputConstants.Type.MOUSE.getOrCreate(button))) {
                        click(EssenceStorageMenu.CLONE_BUTTON_START + slot);
                        return true;
                    }
                    if (button == 1 && clicked(mouseX, mouseY)) {
                        compartmentRightClick = true;
                        playDownSound(minecraft.getSoundManager());
                        int start = hasShiftDown() ? EssenceStorageMenu.QUICK_MOVE_BUTTON_START
                            : EssenceStorageMenu.RIGHT_CLICK_BUTTON_START;
                        click(start + slot);
                        return true;
                    }
                    return super.mouseClicked(mouseX, mouseY, button);
                }

                @Override
                protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
                    int x = getX();
                    int y = getY();
                    recess(graphics, x, y, getWidth(), getHeight(), 0xff757575);
                    EssenceTier tier = EssenceTier.TIERS[slot];
                    if (isHoveredOrFocused()) {
                        graphics.fill(x + 2, y + 2, x + getWidth() - 2, y + getHeight() - 2, 0x38ffffff);
                    }
                    graphics.renderItem(tier.getStack(), x + 11, y + 4);
                    long stored = menu.stored();
                    boolean exposed = EssenceStorageBlockEntity.exposes(tier, stored, menu.mode());
                    String count = exposed ? formatCount(stored / tier.getMultiplier()) : "-";
                    graphics.pose().pushPose();
                    graphics.pose().translate(0, 0, 200);
                    graphics.drawString(font, count, x + getWidth() - font.width(count) - 3, y + 16,
                        exposed ? 0xffffff : 0xb0b0b0, true);
                    graphics.pose().popPose();
                }
            });
        }
        modeButton = addRenderableWidget(Button.builder(Component.empty(), button -> click(EssenceStorageMenu.MODE_BUTTON))
            .bounds(leftPos + 54, topPos + 17, 114, 14).build());
        updateButtons();
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 1 && compartmentRightClick) {
            compartmentRightClick = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void click(int id) {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
    }

    private boolean canClone(InputConstants.Key key) {
        return minecraft.player.getAbilities().instabuild && menu.getCarried().isEmpty()
            && minecraft.options.keyPickItem.isActiveAndMatches(key);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (canClone(InputConstants.getKey(keyCode, scanCode))) {
            for (int slot = 0; slot < tiers.length; slot++) {
                if (tiers[slot].active && tiers[slot].isHovered()) {
                    click(EssenceStorageMenu.CLONE_BUTTON_START + slot);
                    return true;
                }
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void updateButtons() {
        long stored = menu.stored();
        for (int i = 0; i < tiers.length; i++) {
            EssenceTier tier = EssenceTier.TIERS[i];
            Button button = tiers[i];
            ItemStack item = tier.getStack();
            button.visible = !item.isEmpty();
            if (!button.visible) {
                button.active = false;
                continue;
            }
            boolean exposed = EssenceStorageBlockEntity.exposes(tier, stored, menu.mode());
            long available = exposed ? stored / tier.getMultiplier() : 0;
            ItemStack carried = menu.getCarried();
            button.active = hasShiftDown() || carried.isEmpty()
                ? available > 0 : carried.is(item.getItem()) && !carried.hasTag();
            Component label = Component.translatable(KEY + (exposed ? "tier" : "hidden"), item.getHoverName(), available);
            button.setMessage(label);
            button.setTooltip(Tooltip.create(label));
        }
        modeButton.setMessage(Component.translatable(KEY + "mode." + menu.mode().name().toLowerCase(Locale.ROOT)));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        updateButtons();
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);

        int x = barX();
        int y = barY();
        if (mouseX >= x && mouseX < x + BAR_WIDTH && mouseY >= y && mouseY < y + BAR_HEIGHT) {
            graphics.renderTooltip(font,
                Component.translatable(KEY + "balance", menu.stored(), MysticalEssenceConfig.CAPACITY.get()), mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xff252525);
        graphics.fill(leftPos + 1, topPos + 1, leftPos + imageWidth - 1, topPos + imageHeight - 1, 0xff555555);
        graphics.fill(leftPos + 1, topPos + 1, leftPos + imageWidth - 2, topPos + imageHeight - 2, 0xfffafafa);
        graphics.fill(leftPos + 3, topPos + 3, leftPos + imageWidth - 3, topPos + imageHeight - 3, 0xffc6c6c6);

        int innerWidth = BAR_WIDTH - 2;
        int fill = (int) Math.min(innerWidth, menu.stored() * innerWidth / MysticalEssenceConfig.CAPACITY.get());
        int x = barX();
        int y = barY();
        recess(graphics, x, y, BAR_WIDTH, BAR_HEIGHT, 0xff525252);
        if (fill > 0) {
            graphics.fill(x + 1, y + 1, x + 1 + fill, y + BAR_HEIGHT - 2, 0xff9fbb53);
        }
    }

    private int barX() {
        return leftPos + (imageWidth - BAR_WIDTH) / 2;
    }

    private int barY() {
        return topPos + imageHeight / 2;
    }

    private static void recess(GuiGraphics graphics, int x, int y, int width, int height, int color) {
        graphics.fill(x, y, x + width, y + height, 0xffeeeeee);
        graphics.fill(x, y, x + width - 1, y + height - 1, 0xff545454);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, color);
    }

    static String formatCount(long count) {
        if (count >= 1_000_000_000) {
            return String.format(Locale.ROOT, "%.1fB", count / 1_000_000_000.0);
        }
        if (count >= 1_000_000) {
            return String.format(Locale.ROOT, "%.1fM", count / 1_000_000.0);
        }
        return count >= 1_000 ? count / 1_000 + "K" : Long.toString(count);
    }

}

