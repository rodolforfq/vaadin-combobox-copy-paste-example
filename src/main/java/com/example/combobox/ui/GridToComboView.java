package com.example.combobox.ui;

import com.example.base.ui.ViewTitle;
import com.example.combobox.domain.Country;
import com.example.combobox.domain.CountryData;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.clipboard.Clipboard;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.Collection;
import java.util.stream.Collectors;

/**
 * Demonstrates copying multi-selected Grid rows to the clipboard and pasting
 * them into a Multi-Select Combo Box, where matching items are auto-selected.
 */
@Route("grid-to-combo")
@PageTitle("Grid → Combo")
@Menu(order = 2, icon = "vaadin:table", title = "Grid → Combo")
public class GridToComboView extends VerticalLayout {

    private final MultiSelectComboBox<Country> target = new MultiSelectComboBox<>("Target");

    public GridToComboView() {
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(new ViewTitle("Grid → Combo Box"));
        add(new Paragraph(
                "Select rows in the grid, click Copy rows, then Paste into the Multi-Select Combo "
                        + "Box (or focus it and press Ctrl/Cmd+V). Matching countries are auto-selected."));

        // --- Grid (multi-select) + copy preview ---
        var grid = new Grid<Country>();
        grid.setItems(CountryData.all());
        grid.setSelectionMode(Grid.SelectionMode.MULTI);
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        grid.addColumn(Country::name).setHeader("Country").setAutoWidth(true);
        grid.addColumn(Country::code).setHeader("Code").setAutoWidth(true);
        grid.addColumn(Country::continent).setHeader("Continent").setAutoWidth(true);
        grid.setHeight("360px");

        var preview = new TextArea("Clipboard preview (what gets copied)");
        preview.setReadOnly(true);
        preview.setWidthFull();
        preview.setMaxHeight("6em");
        grid.addSelectionListener(e -> preview.setValue(toText(e.getAllSelectedItems())));

        var copyButton = new Button("Copy rows", VaadinIcon.COPY.create());
        copyButton.addThemeVariants(ButtonVariant.PRIMARY);
        Clipboard.onClick(copyButton).writeText(preview,
                copied -> Notification.show("Copied to clipboard").addThemeVariants(NotificationVariant.SUCCESS),
                error -> notifyClipboardError("copy", error.message()));

        var gridColumn = new VerticalLayout(grid, preview, copyButton);
        gridColumn.setPadding(false);
        gridColumn.setSpacing(true);
        gridColumn.setWidth("520px");

        // --- Target combo + paste ---
        target.setItems(CountryData.all());
        target.setItemLabelGenerator(Country::name);
        target.setWidth("360px");

        var pasteButton = new Button("Paste & select", VaadinIcon.PASTE.create());
        Clipboard.onClick(pasteButton).readText(
                this::autoSelect,
                error -> notifyClipboardError("paste", error.message()));

        var clearButton = new Button("Clear target", e -> target.clear());

        Clipboard.onPaste(target, event -> {
            if (event.hasText()) {
                autoSelect(event.getText());
            }
        });
        // Prevent the browser from also inserting the pasted text into the combo's
        // filter input — Clipboard.onPaste only observes the paste, so we cancel the
        // native insertion here; the server listener above still fires and selects.
        target.getElement().executeJs(
                "this.addEventListener('paste', function(e){ e.preventDefault(); });");

        var targetButtons = new HorizontalLayout(pasteButton, clearButton);
        var targetColumn = new VerticalLayout(target, targetButtons);
        targetColumn.setPadding(false);
        targetColumn.setSpacing(true);
        targetColumn.setWidth("420px");

        var columns = new HorizontalLayout(gridColumn, targetColumn);
        columns.setWidthFull();
        columns.setWrap(true);
        add(columns);
    }

    private void autoSelect(String text) {
        if (text == null || text.isBlank()) {
            Notification.show("Clipboard is empty");
            return;
        }
        var result = CountryData.match(text);
        target.setValue(result.matched());
        var message = result.matched().size() + " selected";
        if (!result.unmatched().isEmpty()) {
            message += ", " + result.unmatched().size() + " not found: "
                    + String.join(", ", result.unmatched());
        }
        Notification.show(message).addThemeVariants(NotificationVariant.SUCCESS);
    }

    private static String toText(Collection<Country> countries) {
        return countries.stream().map(Country::name).collect(Collectors.joining(", "));
    }

    private void notifyClipboardError(String action, String detail) {
        Notification.show("Couldn't " + action + " (" + detail + ")")
                .addThemeVariants(NotificationVariant.ERROR);
    }
}
