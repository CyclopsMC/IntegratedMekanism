package org.cyclops.integratedmekanism.client.render.value;

import com.mojang.blaze3d.vertex.PoseStack;
import mekanism.api.chemical.ChemicalStack;
import mekanism.client.render.MekanismRenderer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import org.apache.commons.lang3.tuple.Triple;
import org.cyclops.cyclopscore.helper.IModHelpers;
import org.cyclops.integrateddynamics.api.client.render.valuetype.IValueTypeWorldRenderer;
import org.cyclops.integrateddynamics.api.evaluate.variable.IValue;
import org.cyclops.integrateddynamics.api.part.IPartContainer;
import org.cyclops.integrateddynamics.api.part.IPartType;
import org.cyclops.integratedmekanism.value.ValueObjectTypeChemicalStack;

/**
 * A value type world renderer for chemicals.
 * @author rubensworks
 */
public class ChemicalValueTypeWorldRenderer implements IValueTypeWorldRenderer {

    @Override
    public void submitValue(BlockEntityRendererProvider.Context context, IPartContainer partContainer,
                            Direction direction, IPartType partType, IValue value, float partialTicks,
                            PoseStack matrixStack, SubmitNodeCollector nodeCollector,
                            int combinedLight, int combinedOverlay, float alpha) {
        ChemicalStack chemicalStack = ((ValueObjectTypeChemicalStack.ValueChemicalStack) value).getRawValue();
        if (!chemicalStack.isEmpty()) {
            int l2 = combinedLight >> 0x10 & 0xFFFF;
            int i3 = combinedLight & 0xFFFF;

            // Chemical
            matrixStack.pushPose();
            TextureAtlasSprite icon = MekanismRenderer.getChemicalTexture(chemicalStack.typeHolder());
            Triple<Float, Float, Float> color = IModHelpers.get().getBaseHelpers().intToRGB(chemicalStack.getChemical().tint());

            nodeCollector.submitCustomGeometry(matrixStack, RenderTypes.text(icon.atlasLocation()), (pose, vb) -> {
                float min = 0F;
                float max = 12.5F;
                float u1 = icon.getU0();
                float u2 = icon.getU1();
                float v1 = icon.getV0();
                float v2 = icon.getV1();
                vb.addVertex(pose, max, max, 0).setColor(color.getLeft(), color.getMiddle(), color.getRight(), alpha).setUv(u2, v2).setUv2(l2, i3);
                vb.addVertex(pose, max, min, 0).setColor(color.getLeft(), color.getMiddle(), color.getRight(), alpha).setUv(u2, v1).setUv2(l2, i3);
                vb.addVertex(pose, min, min, 0).setColor(color.getLeft(), color.getMiddle(), color.getRight(), alpha).setUv(u1, v1).setUv2(l2, i3);
                vb.addVertex(pose, min, max, 0).setColor(color.getLeft(), color.getMiddle(), color.getRight(), alpha).setUv(u1, v2).setUv2(l2, i3);
            });

            // Stack size
            matrixStack.translate(7F, 8.5F, 0.1F);
            String string = String.valueOf(chemicalStack.amount());
            float scale = ((float) 5) / (float) context.font().width(string);
            matrixStack.scale(scale, scale, 1F);
            nodeCollector.submitText(matrixStack, 0, 0, Component.literal(string).getVisualOrderText(),
                    false, Font.DisplayMode.NORMAL, combinedLight, IModHelpers.get().getBaseHelpers().RGBAToInt(200, 200, 200, (int) (alpha * 255F)),
                    0, 0);
            matrixStack.popPose();
        }
    }

}
