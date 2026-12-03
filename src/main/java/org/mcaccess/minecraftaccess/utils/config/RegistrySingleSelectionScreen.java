package org.mcaccess.minecraftaccess.utils.config;

import java.util.Comparator;
import java.util.Objects;

import com.mojang.blaze3d.platform.InputConstants;
import net.blay09.mods.balm.platform.config.schema.ConfigControlBinding;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import org.mcaccess.minecraftaccess.MainClass;

final class RegistrySingleSelectionScreen extends Screen {
    private final @Nullable Screen previous;
    private final ConfigControlBinding<Identifier> binding;
    private final Class<?> registry;
    private final String registryI18n;
    private HeaderAndFooterLayout layout;
    private SelectionList selectionList;
    private Button doneButton;

    RegistrySingleSelectionScreen(
            @Nullable Screen previous,
            Component title,
            ConfigControlBinding<Identifier> binding,
            ConfigControls.RegistryOptions options
    ) {
        super(title);
        this.previous = previous;
        this.binding = binding;
        registry = options.registry();
        registryI18n = options.i18n();
    }

    @Override
    protected void init() {
        layout = new HeaderAndFooterLayout(this);
        layout.addTitleHeader(title, minecraft.font);
        selectionList = layout.addToContents(new SelectionList());
        LinearLayout footer = layout.addToFooter(LinearLayout.horizontal().spacing(8));
        footer.addChild(Button.builder(CommonComponents.GUI_CANCEL, _ -> onClose()).build());
        doneButton = footer.addChild(Button.builder(CommonComponents.GUI_DONE, _ -> {
            if (selectionList.getSelected() != null) {
                binding.set(selectionList.getSelected().value);
            }
            onClose();
        }).build());
        layout.visitWidgets(this::addRenderableWidget);
        repositionElements();
    }

    @Override
    protected void setInitialFocus() {
        setInitialFocus(selectionList);
    }

    @Override
    protected void repositionElements() {
        layout.arrangeElements();
        selectionList.updateSize(width, layout);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().gui.setScreen(previous);
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor guiGraphicsExtractor, int mouseX, int mouseY, float partialTick) {
        doneButton.active = selectionList.getSelected() != null;
        super.extractRenderState(guiGraphicsExtractor, mouseX, mouseY, partialTick);
    }

    private final class SelectionList extends ObjectSelectionList<SelectionList.RegistryEntry> {
        private SelectionList() {
            super(
                    RegistrySingleSelectionScreen.this.minecraft,
                    RegistrySingleSelectionScreen.this.width,
                    layout.getContentHeight(),
                    layout.getHeaderHeight(),
                    16
            );
            MainClass.registry(registry).keySet().stream()
                    .sorted(Comparator.comparing(key -> I18n.get(key.toLanguageKey(registryI18n))))
                    .map(RegistryEntry::new)
                    .forEachOrdered(this::addEntry);
            children().stream()
                    .filter(entry -> Objects.equals(entry.value, binding.get()))
                    .findAny()
                    .ifPresent(entry -> {
                        setSelected(entry);
                        centerScrollOn(entry);
                    });
        }

        @Override
        public @Nullable ComponentPath nextFocusPath(FocusNavigationEvent navigationEvent) {
            if (getItemCount() == 0) {
                return null;
            }
            if (isFocused() && navigationEvent instanceof FocusNavigationEvent.ArrowNavigation arrowNavigation) {
                RegistryEntry entry = nextEntry(arrowNavigation.direction());
                return entry != null ? ComponentPath.path(this, ComponentPath.leaf(entry)) : null;
            }
            return super.nextFocusPath(navigationEvent);
        }

        @Override
        public void updateWidgetNarration(NarrationElementOutput output) {
            RegistryEntry narrated = minecraft.getLastInputType().isKeyboard()
                    ? getSelected()
                    : Objects.requireNonNullElseGet(getHovered(), this::getSelected);
            if (narrated != null) {
                narrateListElementPosition(output.nest(), narrated);
                narrated.updateNarration(output);
            }
            if (isFocused()) {
                output.add(NarratedElementType.USAGE, Component.translatable("narration.selection.usage"));
            }
        }

        private final class RegistryEntry extends ObjectSelectionList.Entry<RegistryEntry> {
            private final Identifier value;

            private RegistryEntry(Identifier value) {
                this.value = value;
            }

            @Override
            public @NotNull Component getNarration() {
                return Component.translatable(value.toLanguageKey(registryI18n));
            }

            @Override
            public void extractContent(GuiGraphicsExtractor guiGraphicsExtractor, int mouseX, int mouseY, boolean isHovering, float partialTick) {
                guiGraphicsExtractor.text(minecraft.font, getNarration(), getContentX() + 5, getContentYMiddle() - minecraft.font.lineHeight / 2, -1);
            }

            @Override
            public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
                if (event.buttonInfo().button() == InputConstants.MOUSE_BUTTON_LEFT && (isFocused() || isDoubleClick)) {
                    binding.set(value);
                    onClose();
                    return true;
                }
                return super.mouseClicked(event, isDoubleClick);
            }

            @Override
            public boolean keyPressed(KeyEvent event) {
                if (event.isSelection()) {
                    binding.set(value);
                    onClose();
                    return true;
                }
                return super.keyPressed(event);
            }
        }
    }
}
