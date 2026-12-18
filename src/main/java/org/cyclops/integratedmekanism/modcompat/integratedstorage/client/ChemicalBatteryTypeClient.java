package org.cyclops.integratedmekanism.modcompat.integratedstorage.client;

import mekanism.api.chemical.ChemicalStack;
import mekanism.client.gui.GuiUtils;
import mekanism.client.render.MekanismRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.network.chat.Component;
import org.cyclops.cyclopscore.client.gui.GuiGraphicsExtended;
import org.cyclops.integratedstorage.api.battery.client.IBatteryTypeClient;
import org.cyclops.integratedstorage.blockentity.BlockEntityIngredientBattery;

import javax.annotation.Nullable;

/**
 * Client handler for chemical batteries.
 * @author rubensworks
 */
public class ChemicalBatteryTypeClient implements IBatteryTypeClient<ChemicalStack> {

    @Override
    public BlockEntityRendererProvider<BlockEntityIngredientBattery> getBlockEntityRenderer() {
        return RenderBlockEntityChemicalBattery::new;
    }

    @Override
    public void renderPrototype(GuiGraphics guiGraphics, ChemicalStack prototype, int x, int y, @Nullable String quantity) {
        MekanismRenderer.color(guiGraphics, prototype);
        GuiUtils.drawTiledSprite(guiGraphics, x, y, 16, 16, 16, MekanismRenderer.getSprite(prototype.getChemical().getIcon()),
                16, 16, 100, GuiUtils.TilingDirection.UP_RIGHT);
        MekanismRenderer.resetColor(guiGraphics);
        if (quantity != null) {
            new GuiGraphicsExtended(guiGraphics).drawSlotText(Minecraft.getInstance().font, quantity, x, y);
        }
    }

    @Override
    public Component getName(ChemicalStack prototype) {
        return prototype.getTextComponent();
    }

}
