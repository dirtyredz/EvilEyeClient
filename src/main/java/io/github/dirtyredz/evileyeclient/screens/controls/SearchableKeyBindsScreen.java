package io.github.dirtyredz.evileyeclient.screens.controls;

import io.github.dirtyredz.evileyeclient.screens.controls.mixin.KeyBindsScreenAccessor;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsList;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * The vanilla Key Binds screen plus a search box and filter buttons. Rows, rebinding and conflict marking
 * are vanilla's: the list's children are swapped for a filtered selection of the original entries.
 */
public final class SearchableKeyBindsScreen extends KeyBindsScreen {
    private static final int HEADER_HEIGHT = 52;
    private static final int FOOTER_HEIGHT = 58;
    private static final int BUTTON_WIDTH = 100;

    // View state survives a window resize (init runs again); the index and widgets are rebuilt then.
    private String queryText = "";
    private KeySearchQuery query = KeySearchQuery.EMPTY;
    private boolean unboundOnly;
    private boolean conflictsOnly;
    private SortOrder sort = SortOrder.NONE;
    private boolean freeKeys;
    private boolean resetPending;

    private KeyBindsList vanillaList;
    private FreeKeysList freeList;
    private List<KeyBindsList.Entry> allEntries = List.of();
    private KeyIndex index;
    private long bindingSignature;

    private EditBox searchBox;
    private Button unboundButton;
    private Button conflictsButton;
    private Button sortButton;
    private Button freeKeysButton;
    private Button resetAllButton;

    public SearchableKeyBindsScreen(Screen lastScreen, Options options) {
        super(lastScreen, options);
    }

    @Override
    protected void addTitle() {
        layout.setHeaderHeight(HEADER_HEIGHT);
        layout.setFooterHeight(FOOTER_HEIGHT);
        LinearLayout header = LinearLayout.vertical().spacing(4);
        header.defaultCellSetting().alignHorizontallyCenter();
        header.addChild(new StringWidget(title, font));
        searchBox = new EditBox(font, 0, 0, 200, 18, Component.translatable("evileye_client.controls.search"));
        searchBox.setHint(Component.translatable("evileye_client.controls.search.hint")
                .withStyle(ChatFormatting.DARK_GRAY));
        searchBox.setMaxLength(128);
        searchBox.setValue(queryText);
        searchBox.setResponder(this::onSearchChanged);
        header.addChild(searchBox);
        layout.addToHeader(header);
    }

    @Override
    protected void addContents() {
        super.addContents();
        vanillaList = ((KeyBindsScreenAccessor) (Object) this).evileye_client$getKeyBindsList();
        freeList = new FreeKeysList(minecraft, width, layout);
        allEntries = new ArrayList<>(vanillaList.children());
    }

    @Override
    protected void addFooter() {
        unboundButton = footerButton(button -> {
            unboundOnly = !unboundOnly;
            viewChanged();
        });
        conflictsButton = footerButton(button -> {
            conflictsOnly = !conflictsOnly;
            viewChanged();
        });
        sortButton = footerButton(button -> {
            sort = sort.next();
            viewChanged();
        });
        freeKeysButton = footerButton(button -> {
            freeKeys = !freeKeys;
            viewChanged();
        });
        resetAllButton = footerButton(button -> onResetAll());
        ((KeyBindsScreenAccessor) (Object) this).evileye_client$setResetButton(resetAllButton);
        Button done = Button.builder(CommonComponents.GUI_DONE, button -> onClose()).width(BUTTON_WIDTH).build();

        GridLayout grid = layout.addToFooter(new GridLayout().spacing(4));
        GridLayout.RowHelper rows = grid.createRowHelper(3);
        rows.addChild(unboundButton);
        rows.addChild(conflictsButton);
        rows.addChild(sortButton);
        rows.addChild(freeKeysButton);
        rows.addChild(resetAllButton);
        rows.addChild(done);
        updateButtonLabels();
    }

    private Button footerButton(Button.OnPress onPress) {
        return Button.builder(Component.empty(), onPress).width(BUTTON_WIDTH).build();
    }

    @Override
    protected void init() {
        super.init();
        index = KeyIndex.build(allEntries, options.keyMappings);
        bindingSignature = signature();
        freeList.refresh(options.keyMappings);
        applyFilter(true);
        applyViewMode();
    }

    @Override
    protected void setInitialFocus() {
        setInitialFocus(searchBox);
    }

    @Override
    protected void repositionElements() {
        super.repositionElements();
        if (freeList != null) {
            freeList.updateSize(width, layout);
        }
    }

    // --- view state -------------------------------------------------------------------------------

    private void onSearchChanged(String text) {
        queryText = text;
        query = KeySearchQuery.parse(text);
        cancelReset();
        applyFilter(true);
    }

    private void viewChanged() {
        cancelReset();
        updateButtonLabels();
        applyFilter(true);
        applyViewMode();
    }

    private void updateButtonLabels() {
        unboundButton.setMessage(CommonComponents.optionStatus(
                Component.translatable("evileye_client.controls.show_unbound"), unboundOnly));
        conflictsButton.setMessage(CommonComponents.optionStatus(
                Component.translatable("evileye_client.controls.show_conflicts"), conflictsOnly));
        sortButton.setMessage(Component.translatable("evileye_client.controls.sort",
                Component.translatable("evileye_client.controls.sort." + sort.name().toLowerCase(java.util.Locale.ROOT))));
        freeKeysButton.setMessage(CommonComponents.optionStatus(
                Component.translatable("evileye_client.controls.free_keys"), freeKeys));
        resetAllButton.setMessage(resetPending
                ? Component.translatable("evileye_client.controls.reset_confirm").withStyle(ChatFormatting.RED)
                : Component.translatable("controls.resetAll"));
    }

    /** Swaps the vanilla list for the free keys list (or back) without touching the layout. */
    private void applyViewMode() {
        boolean showingFree = children().contains(freeList);
        if (freeKeys && !showingFree) {
            removeWidget(vanillaList);
            addRenderableWidget(freeList);
        } else if (!freeKeys && showingFree) {
            removeWidget(freeList);
            addRenderableWidget(vanillaList);
        }
        // The search box and list-only buttons mean nothing for the read-only key list.
        searchBox.active = !freeKeys;
        unboundButton.active = !freeKeys;
        conflictsButton.active = !freeKeys;
        sortButton.active = !freeKeys;
    }

    /** One pass over the cached index; rebuilds nothing. */
    private void applyFilter(boolean resetScroll) {
        double scroll = vanillaList.getScrollAmount();
        List<KeyEntryFilter.Row> rows = KeyEntryFilter.filter(index.records(), query,
                new KeyEntryFilter.Options(unboundOnly, conflictsOnly, sort));
        vanillaList.setFocused(null);
        vanillaList.setSelected(null);
        vanillaList.children().clear();
        vanillaList.children().addAll(index.entriesFor(rows));
        vanillaList.refreshEntries();
        vanillaList.setScrollAmount(resetScroll ? 0 : scroll);
    }

    // --- binding changes --------------------------------------------------------------------------

    private void onResetAll() {
        if (!resetPending) {
            resetPending = true;
            updateButtonLabels();
            return;
        }
        resetPending = false;
        for (KeyMapping mapping : options.keyMappings) {
            mapping.setToDefault();
        }
        vanillaList.resetMappingAndUpdateButtons();
        updateButtonLabels();
        bindingsMayHaveChanged();
    }

    private void cancelReset() {
        if (resetPending) {
            resetPending = false;
            updateButtonLabels();
        }
    }

    private long signature() {
        long hash = 17;
        for (KeyMapping mapping : options.keyMappings) {
            hash = hash * 31 + mapping.getKey().hashCode();
            hash = hash * 31 + mapping.getKeyModifier().ordinal();
        }
        return hash;
    }

    /** Rebuilds the index only when some binding actually changed. */
    private void bindingsMayHaveChanged() {
        long now = signature();
        if (now == bindingSignature) {
            return;
        }
        bindingSignature = now;
        index = KeyIndex.build(allEntries, options.keyMappings);
        freeList.refresh(options.keyMappings);
        applyFilter(false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (resetPending && !resetAllButton.isMouseOver(mouseX, mouseY)) {
            cancelReset();
        }
        boolean handled = super.mouseClicked(mouseX, mouseY, button);
        bindingsMayHaveChanged();
        return handled;
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        boolean handled = super.keyReleased(keyCode, scanCode, modifiers);
        bindingsMayHaveChanged();
        return handled;
    }
}
