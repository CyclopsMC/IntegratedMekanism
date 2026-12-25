package org.cyclops.integratedmekanism.modcompat.integratedstorage.client;

import mekanism.api.chemical.ChemicalStack;
import mekanism.client.gui.GuiUtils;
import mekanism.client.render.MekanismRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.network.chat.Component;
import org.cyclops.cyclopscore.client.gui.GuiGraphicsExtended;
import org.cyclops.integratedstorage.api.battery.client.IBatteryTypeClient;
import org.cyclops.integratedmekanism.core.ChemicalHelpers;
import org.cyclops.integratedstorage.blockentity.BlockEntityIngredientBattery;
import org.cyclops.integratedstorage.client.render.blockentity.RenderBlockEntityCapsuleBattery;

import javax.annotation.Nullable;

/**
 * Client handler for chemical batteries.
 * @author rubensworks
 */
public class ChemicalBatteryTypeClient implements IBatteryTypeClient<ChemicalStack> {

    @Override
    public BlockEntityRendererProvider<BlockEntityIngredientBattery, RenderBlockEntityCapsuleBattery.RenderState<ChemicalStack>> getBlockEntityRenderer() {
        return RenderBlockEntityChemicalBattery::new;
    }

    @Override
    public void renderPrototype(GuiGraphicsExtractor guiGraphics, ChemicalStack prototype, int x, int y, @Nullable String quantity) {
        GuiUtils.drawTiledSprite(guiGraphics, x, y, 16, 16, MekanismRenderer.getChemicalTexture(prototype),
                GuiUtils.TilingDirection.UP_RIGHT, MekanismRenderer.color(prototype));
        if (quantity != null) {
            new GuiGraphicsExtended(guiGraphics).drawSlotText(Minecraft.getInstance().font, quantity, x, y);
        }
    }

    @Override
    public Component getName(ChemicalStack prototype) {
        return ChemicalHelpers.getDisplayName(prototype);
    }

}
