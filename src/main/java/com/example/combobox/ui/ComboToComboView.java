package com.example.combobox.ui;

import com.example.base.ui.ViewTitle;
import com.example.combobox.domain.Country;
import com.example.combobox.domain.CountryData;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.clipboard.Clipboard;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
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

import java.util.stream.Collectors;

/**
 * Demonstrates copying the selection of one Multi-Select Combo Box to the
 * clipboard and pasting it into another, where matching items are
 * auto-selected. Uses the Vaadin 25.2 {@link Clipboard} API.
 */
@Route("combo-to-combo")
@PageTitle("Combo → Combo")
@Menu(order = 1, icon = "vaadin:copy", title = "Combo → Combo")
public class ComboToComboView extends VerticalLayout {

    private final MultiSelectComboBox<Country> target = new MultiSelectComboBox<>("Target");

    public ComboToComboView() {
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(new ViewTitle("Combo Box → Combo Box"));
        add(new Paragraph(
                "Select countries in the source, click Copy, then click Paste (or focus the target "
                        + "and press Ctrl/Cmd+V). Matching countries are auto-selected in the target."));

        // --- Source combo + copy preview ---
        var source = new MultiSelectComboBox<Country>("Source");
        source.setItems(CountryData.all());
        source.setItemLabelGenerator(Country::name);
        source.setWidth("360px");

        // A read-only field that mirrors the current source selection as text.
        // The Copy button is bound ONCE to this field; writeText(field) reads
        // its value on the client at click time, so it always reflects the
        // latest selection without re-binding.
        var preview = new TextArea("Clipboard preview (what gets copied)");
        preview.setReadOnly(true);
        preview.setWidthFull();
        preview.setMaxHeight("6em");
        source.addValueChangeListener(e -> preview.setValue(toText(e.getValue())));

        var copyButton = new Button("Copy selection", VaadinIcon.COPY.create());
        copyButton.addThemeVariants(ButtonVariant.PRIMARY);
        Clipboard.onClick(copyButton).writeText(preview,
                copied -> Notification.show("Copied to clipboard").addThemeVariants(NotificationVariant.SUCCESS),
                error -> notifyClipboardError("copy", error.message()));

        var sourceColumn = new VerticalLayout(source, preview, copyButton);
        sourceColumn.setPadding(false);
        sourceColumn.setSpacing(true);
        sourceColumn.setWidth("420px");

        // --- Target combo + paste ---
        target.setItems(CountryData.all());
        target.setItemLabelGenerator(Country::name);
        target.setWidth("360px");

        var pasteButton = new Button("Paste & select", VaadinIcon.PASTE.create());
        Clipboard.onClick(pasteButton).readText(
                this::autoSelect,
                error -> notifyClipboardError("paste", error.message()));

        var clearButton = new Button("Clear target", e -> target.clear());

        // Native Ctrl/Cmd+V into the (focused) target field also auto-selects.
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

        var columns = new HorizontalLayout(sourceColumn, targetColumn);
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

    private static String toText(java.util.Set<Country> countries) {
        return countries.stream().map(Country::name).collect(Collectors.joining(", "));
    }

    private void notifyClipboardError(String action, String detail) {
        Notification.show("Couldn't " + action + " (" + detail + ")")
                .addThemeVariants(NotificationVariant.ERROR);
    }
}
