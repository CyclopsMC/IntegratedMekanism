package org.cyclops.integratedmekanism.modcompat.integratedterminals;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Either;
import mekanism.api.chemical.ChemicalStack;
import mekanism.client.gui.GuiUtils;
import mekanism.client.render.MekanismRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import org.cyclops.cyclopscore.client.gui.GuiGraphicsExtended;
import org.cyclops.cyclopscore.helper.IModHelpers;
import org.cyclops.integratedmekanism.core.ChemicalHelpers;
import org.cyclops.integratedterminals.api.ingredient.IIngredientComponentTerminalStorageHandlerClient;
import org.cyclops.integratedterminals.client.gui.container.ContainerScreenTerminalStorage;
import org.cyclops.integratedterminals.client.gui.tooltip.TooltipRenderHelpers;
import org.cyclops.integratedterminals.core.terminalstorage.query.SearchMode;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

/**
 * Client-side terminal storage handler for chemicals.
 * @author rubensworks
 */
public class IngredientComponentTerminalStorageHandlerChemicalStackClient implements IIngredientComponentTerminalStorageHandlerClient<ChemicalStack, Integer> {

    private final IngredientComponentTerminalStorageHandlerChemicalStack handler;

    public IngredientComponentTerminalStorageHandlerChemicalStackClient(IngredientComponentTerminalStorageHandlerChemicalStack handler) {
        this.handler = handler;
    }

    @Override
    public void drawInstance(GuiGraphicsExtractor guiGraphics, ChemicalStack instance, long maxQuantity, @Nullable String label, AbstractContainerScreen gui,
                             ContainerScreenTerminalStorage.DrawLayer layer, float partialTick, int x, int y,
                             int mouseX, int mouseY, @Nullable List<Component> additionalTooltipLines,
                             @Nullable List<Either<FormattedText, TooltipComponent>> additionalTooltipElements) {
        if (instance != null) {
            int slotSize = IModHelpers.get().getGuiHelpers().getSlotSizeInner();
            if (layer == ContainerScreenTerminalStorage.DrawLayer.BACKGROUND) {
                // Draw chemical
                GuiUtils.drawTiledSprite(guiGraphics, x, y, slotSize, slotSize, MekanismRenderer.getChemicalTexture(instance),
                        GuiUtils.TilingDirection.UP_RIGHT, MekanismRenderer.color(instance));

                // Draw amount
                GuiGraphicsExtended renderItem = new GuiGraphicsExtended(guiGraphics);
                renderItem.drawSlotText(Minecraft.getInstance().font, label != null ? label : IModHelpers.get().getGuiHelpers().quantityToScaledString(instance.amount()), x, y);
            } else {
                TooltipRenderHelpers.renderTooltip(gui, guiGraphics, x, y, slotSize, slotSize, mouseX, mouseY, () -> {
                    List<Component> lines = Lists.newArrayList();
                    lines.add(ChemicalHelpers.getDisplayName(instance)
                            .withStyle(Style.EMPTY.withColor(instance.getChemical().colorRepresentation())));
                    // The first line is the name, which is already added above
                    List<Component> chemicalLines = instance.getTooltipLines(Item.TooltipContext.EMPTY, null, TooltipFlag.NORMAL);
                    lines.addAll(chemicalLines.subList(Math.min(1, chemicalLines.size()), chemicalLines.size()));
                    handler.addQuantityTooltip(lines, instance);
                    if (additionalTooltipLines != null) {
                        lines.addAll(additionalTooltipLines);
                    }
                    return lines;
                }, additionalTooltipElements);
            }
        }
    }

    @Override
    public Predicate<ChemicalStack> getInstanceFilterPredicate(SearchMode searchMode, String query) {
        return switch (searchMode) {
            case MOD -> i -> ChemicalHelpers.getId(i).getNamespace()
                    .toLowerCase(Locale.ENGLISH).matches(".*" + query + ".*");
            case TOOLTIP -> i -> false; // Chemicals have no tooltip
            case TAG -> i -> i.typeHolder().tags()
                    .filter(tag -> tag.location().toString().toLowerCase(Locale.ENGLISH).matches(".*" + query + ".*"))
                    .anyMatch(tag -> ChemicalHelpers.getStackRegistry().get(tag).isPresent());
            case DEFAULT -> i -> i != null && ChemicalHelpers.getDisplayName(i).getString().toLowerCase(Locale.ENGLISH).matches(".*" + query + ".*");
        };
    }

}
