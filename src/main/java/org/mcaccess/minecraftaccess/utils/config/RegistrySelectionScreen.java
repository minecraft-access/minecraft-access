package org.mcaccess.minecraftaccess.utils.config;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import net.blay09.mods.balm.platform.config.schema.ConfigControlBinding;
import net.minecraft.ChatFormatting;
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
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import org.mcaccess.minecraftaccess.MainClass;

final class RegistrySelectionScreen extends Screen {
    private final @Nullable Screen previous;
    private final ConfigControlBinding<List<Identifier>> binding;
    private final Class<?> registry;
    private final String registryI18n;
    private final List<Identifier> selection;
    private HeaderAndFooterLayout layout;
    private SelectionList availableList;
    private SelectionList selectedList;

    RegistrySelectionScreen(
            @Nullable Screen previous,
            Component title,
            ConfigControlBinding<List<Identifier>> binding,
            ConfigControls.RegistryOptions options
    ) {
        super(title);
        this.previous = previous;
        this.binding = binding;
        registry = options.registry();
        registryI18n = options.i18n();
        selection = new ArrayList<>(binding.get());
    }

    @Override
    protected void init() {
        layout = new HeaderAndFooterLayout(this);
        layout.addTitleHeader(title, minecraft.font);
        availableList = addRenderableWidget(new SelectionList(false));
        selectedList = addRenderableWidget(new SelectionList(true));
        LinearLayout footer = layout.addToFooter(LinearLayout.horizontal().spacing(8));
        footer.addChild(Button.builder(CommonComponents.GUI_CANCEL, _ -> onClose()).build());
        footer.addChild(Button.builder(CommonComponents.GUI_DONE, _ -> {
            binding.set(List.copyOf(selection));
            onClose();
        }).build());
        layout.visitWidgets(this::addRenderableWidget);
        repositionElements();
    }

    @Override
    protected void repositionElements() {
        layout.arrangeElements();
        availableList.updateSizeAndPosition(200, layout.getContentHeight(), width / 2 - 215, layout.getHeaderHeight());
        selectedList.updateSizeAndPosition(200, layout.getContentHeight(), width / 2 + 15, layout.getHeaderHeight());
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().gui.setScreen(previous);
    }

    private final class SelectionList extends ObjectSelectionList<SelectionList.BaseEntry> {
        private final boolean isSelectedList;

        private SelectionList(boolean isSelectedList) {
            super(RegistrySelectionScreen.this.minecraft, 200, layout.getContentHeight(), layout.getHeaderHeight(), 36);
            this.isSelectedList = isSelectedList;
            update();
        }

        private void update() {
            boolean wasFocused = isFocused();
            int previousIndex = children().indexOf(getFocused());
            Identifier focussed = getFocused() instanceof RegistryEntry registryEntry ? registryEntry.value : null;
            clearEntries();
            addEntry(new HeadingEntry(
                            Component.translatable(isSelectedList ? "pack.selected.title" : "pack.available.title")
                                    .withStyle(ChatFormatting.BOLD, ChatFormatting.UNDERLINE)
                    ),
                    16
            );
            if (isSelectedList) {
                selection.stream()
                        .map(RegistryEntry::new)
                        .forEachOrdered(this::addEntry);
            } else {
                MainClass.registry(registry).keySet().stream()
                        .filter(key -> !selection.contains(key))
                        .sorted(Comparator.comparing(key -> I18n.get(key.toLanguageKey(registryI18n))))
                        .map(RegistryEntry::new)
                        .forEachOrdered(this::addEntry);
            }
            if (wasFocused) {
                BaseEntry target = focussed == null ? null : children().stream()
                        .filter(entry -> entry instanceof RegistryEntry registryEntry && Objects.equals(registryEntry.value, focussed))
                        .findAny()
                        .orElse(null);
                if (target == null && !children().isEmpty()) {
                    target = children().get(Math.clamp(previousIndex, 0, children().size() - 1));
                }
                setFocused(target);
            } else {
                setFocused(null);
            }
            refreshScrollAmount();
        }

        @Override
        public @Nullable ComponentPath nextFocusPath(FocusNavigationEvent navigationEvent) {
            if (getItemCount() == 0) {
                return null;
            }
            if (isFocused() && navigationEvent instanceof FocusNavigationEvent.ArrowNavigation arrowNavigation) {
                BaseEntry entry = nextEntry(arrowNavigation.direction());
                return entry != null ? ComponentPath.path(this, ComponentPath.leaf(entry)) : null;
            }
            return super.nextFocusPath(navigationEvent);
        }

        @Override
        public void updateWidgetNarration(NarrationElementOutput output) {
            BaseEntry narrated = minecraft.getLastInputType().isKeyboard()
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

        @Override
        protected int scrollBarX() {
            return getRight() - 6;
        }

        @Override
        public int getRowWidth() {
            return width - 4;
        }

        private abstract class BaseEntry extends ObjectSelectionList.Entry<BaseEntry> {
            @Override
            public int getWidth() {
                return super.getWidth() - (scrollable() ? 6 : 0);
            }
        }

        private final class HeadingEntry extends BaseEntry {
            private final Component text;

            private HeadingEntry(Component text) {
                this.text = text;
            }

            @Override
            public @NotNull Component getNarration() {
                return text;
            }

            @Override
            public void extractContent(GuiGraphicsExtractor guiGraphicsExtractor, int mouseX, int mouseY, boolean isHovering, float partialTick) {
                guiGraphicsExtractor.centeredText(minecraft.font, text, getX() + getWidth() / 2, getContentYMiddle() - minecraft.font.lineHeight / 2, -1);
            }
        }

        private final class RegistryEntry extends BaseEntry {
            private final Identifier value;

            private RegistryEntry(Identifier value) {
                this.value = value;
            }

            private void enable() {
                selection.add(value);
                availableList.update();
                selectedList.update();
            }

            private void disable() {
                selection.remove(value);
                availableList.update();
                selectedList.update();
            }

            private void moveUp() {
                int index = selection.indexOf(value);
                selection.remove(value);
                selection.add(index - 1, value);
                selectedList.update();
            }

            private void moveDown() {
                int index = selection.indexOf(value);
                selection.remove(value);
                selection.add(index + 1, value);
                selectedList.update();
            }

            @Override
            public @NotNull Component getNarration() {
                return Component.translatable(value.toLanguageKey(registryI18n));
            }

            @Override
            public void extractContent(GuiGraphicsExtractor guiGraphicsExtractor, int mouseX, int mouseY, boolean isHovering, float partialTick) {
                guiGraphicsExtractor.text(minecraft.font, getNarration(), getContentX() + 34, getContentYMiddle() - minecraft.font.lineHeight / 2, -1);

                int relativeX = mouseX - getContentX();
                int relativeY = mouseY - getContentY();
                if (isSelectedList) {
                    guiGraphicsExtractor.blitSprite(
                            RenderPipelines.GUI_TEXTURED,
                            isHovering && relativeX < 16
                                    ? Identifier.withDefaultNamespace("transferable_list/unselect_highlighted")
                                    : Identifier.withDefaultNamespace("transferable_list/unselect"),
                            getContentX(), getContentY(),
                            32, 32
                    );
                    if (!Objects.equals(selection.getFirst(), value)) {
                        guiGraphicsExtractor.blitSprite(
                                RenderPipelines.GUI_TEXTURED,
                                isHovering && relativeX > 16 && relativeX < 32 && relativeY < 16
                                        ? Identifier.withDefaultNamespace("transferable_list/move_up_highlighted")
                                        : Identifier.withDefaultNamespace("transferable_list/move_up"),
                                getContentX(), getContentY(),
                                32, 32
                        );
                    }
                    if (!Objects.equals(selection.getLast(), value)) {
                        guiGraphicsExtractor.blitSprite(
                                RenderPipelines.GUI_TEXTURED,
                                isHovering && relativeX > 16 && relativeX < 32 && relativeY > 16
                                        ? Identifier.withDefaultNamespace("transferable_list/move_down_highlighted")
                                        : Identifier.withDefaultNamespace("transferable_list/move_down"),
                                getContentX(), getContentY(),
                                32, 32
                        );
                    }
                } else {
                    guiGraphicsExtractor.blitSprite(
                            RenderPipelines.GUI_TEXTURED,
                            isHovering && relativeX < 32
                                    ? Identifier.withDefaultNamespace("transferable_list/select_highlighted")
                                    : Identifier.withDefaultNamespace("transferable_list/select"),
                            getContentX(), getContentY(),
                            32, 32
                    );
                }
            }

            @Override
            public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
                double relativeX = event.x() - getContentX();
                double relativeY = event.y() - getContentY();
                if (isSelectedList) {
                    if (relativeX < 16) {
                        disable();
                        return true;
                    }
                    if (relativeX < 32 && relativeX > 16 && relativeY < 16 && !Objects.equals(selection.getFirst(), value)) {
                        moveUp();
                        return true;
                    }
                    if (relativeX < 32 && relativeX > 16 && relativeY > 16 && !Objects.equals(selection.getLast(), value)) {
                        moveDown();
                        return true;
                    }
                } else if (relativeX < 32) {
                    enable();
                    return true;
                }
                return super.mouseClicked(event, isDoubleClick);
            }

            @Override
            public boolean keyPressed(@NotNull KeyEvent event) {
                if (isSelectedList) {
                    if (event.isConfirmation()) {
                        disable();
                        return true;
                    }
                    if (event.hasShiftDown()) {
                        if (event.isUp() && !Objects.equals(selection.getFirst(), value)) {
                            moveUp();
                            return true;
                        }
                        if (event.isDown() && !Objects.equals(selection.getLast(), value)) {
                            moveDown();
                            return true;
                        }
                    }
                } else if (event.isConfirmation()) {
                    enable();
                    return true;
                }
                return super.keyPressed(event);
            }
        }
    }
}
