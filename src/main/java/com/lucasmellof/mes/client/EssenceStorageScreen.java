package com.lucasmellof.mes.client;

import com.lucasmellof.mes.MysticalEssenceConfig;
import com.lucasmellof.mes.menu.EssenceStorageMenu;
import com.lucasmellof.mes.storage.EssenceTier;
import com.lucasmellof.mes.storage.EssenceTierManager;
import com.lucasmellof.mes.MysticalEssenceStorage;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/*
 * @author Lucasmellof, Lucas de Mello Freitas created on 24/11/2026
 */
public final class EssenceStorageScreen extends AbstractContainerScreen<EssenceStorageMenu> {
    private static final String KEY = "gui.mysticalessencestorage.";
    private static final ResourceLocation TEXTURE = MysticalEssenceStorage.of("textures/gui/container/menu.png");
    private static final int BAR_X = 61;
    private static final int BAR_Y = 106;
    private static final int BAR_WIDTH = 52;
    private static final int BAR_HEIGHT = 3;
    private static final int BAR_HOVER_X = 58;
    private static final int BAR_HOVER_Y = 104;
    private static final int BAR_HOVER_WIDTH = 58;
    private static final int BAR_HOVER_HEIGHT = 7;
    private static final int PAGE_SIZE = 6;
    private static final int PAGE_BUTTON_WIDTH = 10;
    private static final int PAGE_BUTTON_HEIGHT = 14;
    private static final int PREV_BUTTON_X = 7;
    private static final int NEXT_BUTTON_X = 157;
    private static final int PAGE_BUTTON_Y = 56;
    private static final int PREV_BUTTON_U = 176;
    private static final int NEXT_BUTTON_U = 186;
    private static final int PAGE_BUTTON_V = 0;
    private final Button[] tiers = new Button[PAGE_SIZE];
    private Button prevButton;
    private Button nextButton;
    private int page;
    private boolean compartmentRightClick;

    public EssenceStorageScreen(EssenceStorageMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 213;
        inventoryLabelY = imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        for (int i = 0; i < tiers.length; i++) {
            int slot = i;
            int x = leftPos + 20 + i % 3 * 47;
            int y = topPos + 28 + i / 3 * 38;
            tiers[i] = addRenderableWidget(new Button(x, y, 40, 32, Component.empty(),
                button -> {
                    int tierIndex = page * PAGE_SIZE + slot;
                    if (tierIndex < EssenceTierManager.tiers().size()) {
                        click(EssenceStorageMenu.encodeButton(tierIndex, hasShiftDown()
                            ? EssenceStorageMenu.ACTION_QUICK_MOVE : EssenceStorageMenu.ACTION_LEFT_CLICK));
                    }
                },
                    Supplier::get) {
                @Override
                public boolean mouseClicked(double mouseX, double mouseY, int button) {
                    int tierIndex = page * PAGE_SIZE + slot;
                    if (tierIndex >= EssenceTierManager.tiers().size()) {
                        return false;
                    }
                    if (clicked(mouseX, mouseY) && canClone(InputConstants.Type.MOUSE.getOrCreate(button))) {
                        click(EssenceStorageMenu.encodeButton(tierIndex, EssenceStorageMenu.ACTION_CLONE));
                        return true;
                    }
                    if (button == 1 && clicked(mouseX, mouseY)) {
                        compartmentRightClick = true;
                        playDownSound(minecraft.getSoundManager());
                        int action = hasShiftDown() ? EssenceStorageMenu.ACTION_QUICK_MOVE
                            : EssenceStorageMenu.ACTION_RIGHT_CLICK;
                        click(EssenceStorageMenu.encodeButton(tierIndex, action));
                        return true;
                    }
                    return super.mouseClicked(mouseX, mouseY, button);
                }

                @Override
                protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
                    int x = getX();
                    int y = getY();
                    int tierIndex = page * PAGE_SIZE + slot;
                    if (tierIndex >= EssenceTierManager.tiers().size()) {
                        return;
                    }
                    EssenceTier tier = EssenceTierManager.tiers().get(tierIndex);
                    if (isHoveredOrFocused()) {
                        graphics.fill(x, y, x + getWidth(), y + getHeight(), 0x38ffffff);
                    }
                    graphics.renderItem(tier.getStack(), x + 12, y + 4);
                    String count = formatCount(menu.stored() / tier.getMultiplier());
                    graphics.pose().pushPose();
                    graphics.pose().translate(0, 0, 200);
                    graphics.drawString(font, count, x + (getWidth() - font.width(count)) / 2, y + getHeight() - 10,
                        0xffffff, true);
                    graphics.pose().popPose();
                }
            });
        }
        prevButton = addPageButton(leftPos + PREV_BUTTON_X, topPos + PAGE_BUTTON_Y, PREV_BUTTON_U, () -> {
            if (hasPrevPage()) {
                page--;
                updateButtons();
            }
        });
        nextButton = addPageButton(leftPos + NEXT_BUTTON_X, topPos + PAGE_BUTTON_Y, NEXT_BUTTON_U, () -> {
            if (hasNextPage()) {
                page++;
                updateButtons();
            }
        });
        updateButtons();
    }

    private Button addPageButton(int x, int y, int u, Runnable onPress) {
        return addRenderableWidget(new Button(x, y, PAGE_BUTTON_WIDTH, PAGE_BUTTON_HEIGHT, Component.empty(),
            button -> onPress.run(), Supplier::get) {
            @Override
            protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
                graphics.blit(TEXTURE, getX(), getY(), u, PAGE_BUTTON_V, getWidth(), getHeight());
                if (isHoveredOrFocused()) {
                    graphics.fill(getX() + 1, getY() + 1, getX() + getWidth() - 1, getY() + getHeight() - 1,
                        0x38ffffff);
                }
            }
        });
    }

    private boolean hasPrevPage() {
        return page > 0;
    }

    private boolean hasNextPage() {
        return (page + 1) * PAGE_SIZE < EssenceTierManager.tiers().size();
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
                    int tierIndex = page * PAGE_SIZE + slot;
                    if (tierIndex < EssenceTierManager.tiers().size()) {
                        click(EssenceStorageMenu.encodeButton(tierIndex, EssenceStorageMenu.ACTION_CLONE));
                        return true;
                    }
                }
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void updateButtons() {
        long stored = menu.stored();
        List<EssenceTier> allTiers = EssenceTierManager.tiers();
        int maxPage = Math.max(0, (allTiers.size() - 1) / PAGE_SIZE);
        if (page > maxPage) {
            page = maxPage;
        }
        for (int i = 0; i < tiers.length; i++) {
            Button button = tiers[i];
            int tierIndex = page * PAGE_SIZE + i;
            if (tierIndex >= allTiers.size()) {
                button.visible = false;
                button.active = false;
                continue;
            }
            EssenceTier tier = allTiers.get(tierIndex);
            ItemStack item = tier.getStack();
            button.visible = !item.isEmpty();
            if (!button.visible) {
                button.active = false;
                continue;
            }
            long available = stored / tier.getMultiplier();
            ItemStack carried = menu.getCarried();
            button.active = hasShiftDown() || carried.isEmpty()
                ? available > 0 : carried.is(item.getItem()) && !carried.hasTag();
            Component label = Component.translatable(KEY + "tier", item.getHoverName(), available);
            button.setMessage(label);
            button.setTooltip(Tooltip.create(label));
        }
        prevButton.visible = prevButton.active = hasPrevPage();
        nextButton.visible = nextButton.active = hasNextPage();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        updateButtons();
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);

        int x = leftPos + BAR_HOVER_X;
        int y = topPos + BAR_HOVER_Y;
        if (mouseX >= x && mouseX < x + BAR_HOVER_WIDTH && mouseY >= y && mouseY < y + BAR_HOVER_HEIGHT) {
            graphics.renderTooltip(font,
                Component.translatable(KEY + "balance", menu.stored(), MysticalEssenceConfig.CAPACITY.get()), mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        long stored = menu.stored();
        long capacity = MysticalEssenceConfig.CAPACITY.get();
        int fill = stored > 0 ? (int) Math.min(BAR_WIDTH, (stored * BAR_WIDTH + capacity - 1) / capacity) : 0;
        if (fill > 0) {
            int x = leftPos + BAR_X;
            int y = topPos + BAR_Y;
            graphics.fill(x, y, x + fill, y + BAR_HEIGHT, 0xff9fbb53);
        }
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

