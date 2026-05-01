package com.fix_tfmgcontroller.content.enginecontrollersetting;

import com.fix_tfmgcontroller.TFMGEngineControllerFixConfig;
import com.fix_tfmgcontroller.gui.FTCGuiTextures;
import com.fix_tfmgcontroller.network.UpdateGearRatiosPayload;
import com.mojang.blaze3d.systems.RenderSystem;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.gui.widget.IconButton;
import com.simibubi.create.foundation.gui.widget.ScrollInput;
import net.createmod.catnip.platform.CatnipServices;
import net.createmod.catnip.gui.AbstractSimiScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;

public class EngineControllerSettingScreen extends AbstractSimiScreen {
    private final FTCGuiTextures background = FTCGuiTextures.ENGINE_CONTROLLER_SETTING;
    private final ItemStack previewStack;
    private final InteractionHand hand;

    private static final int ROW_HEIGHT = 18;
    private static final int START_Y = 6;
    private static final int RATIO_INPUT_X = 30;
    private static final int RATIO_INPUT_WIDTH = 56;
    private static final int BOTTOM_BUTTON_Y_OFFSET = 24;
    private static final int CONFIRM_BUTTON_X_OFFSET = 107;

    private final ScrollInput[] gearInputs = new ScrollInput[7];
    private final int[] editedRatios = new int[7];

    private IconButton confirmButton;
    private RedIconButton functionsToggleButton;
    private boolean functionsDisabled;

    public EngineControllerSettingScreen(ItemStack stack, InteractionHand hand) {
        super(Component.translatable("gui.fix_tfmgcontroller.engine_controller_setting.title"));
        this.previewStack = stack.copy();
        this.hand = hand;

        GearRatios ratios = GearRatios.DEFAULT;
        if (EngineControllerSettingItemData.hasSettings(stack)) {
            ratios = EngineControllerSettingItemData.readRatios(stack);
            functionsDisabled = EngineControllerSettingItemData.readFunctionsDisabled(stack);
        }
        if (!TFMGEngineControllerFixConfig.additionalFunctionsEnabled()) {
            functionsDisabled = false;
        }

        editedRatios[0] = Math.round(ratios.reverse() * 100.0F);
        editedRatios[1] = Math.round(ratios.first() * 100.0F);
        editedRatios[2] = Math.round(ratios.second() * 100.0F);
        editedRatios[3] = Math.round(ratios.third() * 100.0F);
        editedRatios[4] = Math.round(ratios.fourth() * 100.0F);
        editedRatios[5] = Math.round(ratios.fifth() * 100.0F);
        editedRatios[6] = Math.round(ratios.sixth() * 100.0F);
    }

    public static void open(ItemStack stack, InteractionHand hand) {
        Minecraft.getInstance().setScreen(new EngineControllerSettingScreen(stack, hand));
    }

    @Override
    protected void init() {
        setWindowSize(background.width, background.height);
        setWindowOffset(-20, 0);
        super.init();

        int x = guiLeft;
        int y = guiTop;

        for (int i = 0; i < 7; i++) {
            int index = i;
            int rowY = y + START_Y + ROW_HEIGHT * i;

            ScrollInput input = new CompactScrollInput(x + RATIO_INPUT_X, rowY + 2, RATIO_INPUT_WIDTH, 14)
                    .calling(state -> editedRatios[index] = state)
                    .withRange(
                            i == 0 ? -TFMGEngineControllerFixConfig.maxRationPercent() : 10,
                            i == 0 ? 0 : TFMGEngineControllerFixConfig.maxRationPercent() + 1
                    )
                    .withShiftStep(10)
                    .setState(editedRatios[i]);
            gearInputs[i] = input;
            addRenderableWidget(input);
        }

        int bottomY = y + background.height - BOTTOM_BUTTON_Y_OFFSET;

        functionsToggleButton = new RedIconButton(
                x + background.width - CONFIRM_BUTTON_X_OFFSET - 20,
                bottomY,
                functionsDisabled ? AllIcons.I_DISABLE : AllIcons.I_ACTIVE
        );
        functionsToggleButton.setRed(functionsDisabled);
        functionsToggleButton.withCallback(() -> {
            functionsDisabled = !functionsDisabled;
            updateFunctionsButtonIcon();
        });
        functionsToggleButton.visible = TFMGEngineControllerFixConfig.additionalFunctionsEnabled();
        functionsToggleButton.active = TFMGEngineControllerFixConfig.additionalFunctionsEnabled();
        addRenderableWidget(functionsToggleButton);

        confirmButton = new IconButton(x + background.width - CONFIRM_BUTTON_X_OFFSET,
                bottomY, AllIcons.I_CONFIRM);
        confirmButton.withCallback(this::onClose);
        addRenderableWidget(confirmButton);
    }

    private void updateFunctionsButtonIcon() {
        functionsToggleButton.setIcon(functionsDisabled ? AllIcons.I_DISABLE : AllIcons.I_ACTIVE);
        functionsToggleButton.setRed(functionsDisabled);
    }

    @Override
    protected void renderWindow(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        int x = guiLeft;
        int y = guiTop;

        background.render(graphics, x, y);

        graphics.renderItem(previewStack, x + background.width + 10, y + background.height - 54);
        graphics.renderItemDecorations(font, previewStack, x + background.width + 10, y + background.height - 54);

        for (int i = 0; i < 7; i++) {
            int rowY = y + START_Y + ROW_HEIGHT * i;
            String ratioText = formatRatio(gearInputs[i].getState());
            int ratioX = x + RATIO_INPUT_X + (RATIO_INPUT_WIDTH - font.width(ratioText)) / 2;
            graphics.drawString(font, ratioText, ratioX, rowY + 5, getRatioColor(gearInputs[i].getState()), false);
        }

    }

    @Override
    public void removed() {
        if (minecraft != null && minecraft.player != null) {
            boolean finalFunctionsDisabled = TFMGEngineControllerFixConfig.additionalFunctionsEnabled() && functionsDisabled;
            GearRatios ratios = new GearRatios(
                    gearInputs[0].getState() / 100.0F,
                    gearInputs[1].getState() / 100.0F,
                    gearInputs[2].getState() / 100.0F,
                    gearInputs[3].getState() / 100.0F,
                    gearInputs[4].getState() / 100.0F,
                    gearInputs[5].getState() / 100.0F,
                    gearInputs[6].getState() / 100.0F
            );

            ItemStack handStack = minecraft.player.getItemInHand(hand);
            if (!handStack.isEmpty()) {
                EngineControllerSettingItemData.write(handStack, ratios, finalFunctionsDisabled);
                minecraft.player.setItemInHand(hand, handStack);

                CatnipServices.NETWORK.sendToServer(new UpdateGearRatiosPayload(ratios.toItemTag(), finalFunctionsDisabled, hand == InteractionHand.MAIN_HAND));
            }
        }

        super.removed();
    }

    private static String formatRatio(int rawValue) {
        return String.format(Locale.ROOT, "%.2fx", rawValue / 100.0f);
    }

    private static int getRatioColor(int value) {
        if (value == 0) {
            return 0x9A9A9A;
        }
        return value < 0 ? 0xD97373 : 0xFFFFFF;
    }

    private static class CompactScrollInput extends ScrollInput {
        public CompactScrollInput(int x, int y, int width, int height) {
            super(x, y, width, height);
            title = null;
            updateTooltip();
        }

        @Override
        protected void updateTooltip() {
            toolTip.clear();
        }
    }

    private static class RedIconButton extends IconButton {
        private boolean red;

        public RedIconButton(int x, int y, net.createmod.catnip.gui.element.ScreenElement icon) {
            super(x, y, icon);
        }

        public void setRed(boolean red) {
            this.red = red;
            this.green = !red;
        }

        @Override
        protected void drawBg(GuiGraphics graphics, AllGuiTextures button) {
            if (red && button == AllGuiTextures.BUTTON) {
                RenderSystem.setShaderColor(1.0F, 0.35F, 0.35F, 1.0F);
                super.drawBg(graphics, button);
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                return;
            }
            super.drawBg(graphics, button);
        }
    }
}
