package org.cyclops.integratedmekanism.modcompat.integratedstorage.client;

import mekanism.api.chemical.ChemicalStack;
import mekanism.client.render.MekanismRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import org.cyclops.integratedmekanism.Reference;
import org.cyclops.integratedstorage.client.render.blockentity.RenderBlockEntityCapsuleBattery;

/**
 * Renders the largest chemicals of a chemical battery as stacked bands in the capsule of its side faces.
 * @author rubensworks
 */
public class RenderBlockEntityChemicalBattery extends RenderBlockEntityCapsuleBattery<ChemicalStack> {

    public static final ResourceLocation TEXTURE_GLASS = ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "block/chemical_battery_glass");

    public RenderBlockEntityChemicalBattery(BlockEntityRendererProvider.Context context) {
        super(TEXTURE_GLASS);
    }

    @Override
    protected TextureAtlasSprite getSprite(ChemicalStack chemicalStack) {
        return MekanismRenderer.getSprite(chemicalStack.getChemical().getIcon());
    }

    @Override
    protected int getColor(ChemicalStack chemicalStack) {
        return chemicalStack.getChemicalTint() | 0xFF000000;
    }

}
