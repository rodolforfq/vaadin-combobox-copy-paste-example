package com.example.combobox.ui;

import com.example.base.ui.ViewTitle;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

/**
 * Landing page describing the three Combo Box demos.
 */
@Route("")
@PageTitle("Combo Box demos")
@Menu(order = 0, icon = "vaadin:home", title = "Overview")
public class OverviewView extends VerticalLayout {

    public OverviewView() {
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(new ViewTitle("Combo Box copy / paste demos"));
        add(new Paragraph(
                "These views demonstrate two recent Vaadin capabilities: the new framework-wide "
                        + "Clipboard API (Vaadin 25.2) used to copy a selection and auto-select "
                        + "matching items on paste, and the chip collapsing / overflow behavior of "
                        + "the Multi-Select Combo Box at different widths."));

        add(card("1. Combo Box → Combo Box",
                "Copy the selection from one Multi-Select Combo Box and paste it into another. "
                        + "Matching countries are auto-selected. Works via Copy/Paste buttons or "
                        + "native Ctrl/Cmd+V into the target field.",
                "combo-to-combo", "Open Combo → Combo"));

        add(card("2. Grid → Combo Box",
                "Multi-select rows in a Grid, copy them, and paste into a Multi-Select Combo Box "
                        + "where the matching countries are auto-selected.",
                "grid-to-combo", "Open Grid → Combo"));

        add(card("3. Chip visibility at different widths",
                "See how selected-item chips collapse into the overflow (+N) chip as the component "
                        + "narrows, and how the Collapse-chips and Auto-expand options change that.",
                "chip-visibility", "Open Chip visibility"));

        add(new Paragraph(
                "Tip: the Clipboard API needs a secure context — localhost counts, so everything "
                        + "works in development. Your browser may prompt for clipboard access on the "
                        + "first paste."));
    }

    private Div card(String title, String description, String route, String linkText) {
        var box = new Div();
        box.getStyle()
                .set("border", "1px solid var(--lumo-contrast-20pct)")
                .set("border-radius", "var(--lumo-border-radius-l)")
                .set("padding", "var(--lumo-space-m)")
                .set("max-width", "640px");
        box.add(new H2(title));
        box.add(new Span(description));
        var link = new RouterLink(linkText, resolve(route));
        var linkWrapper = new Paragraph();
        linkWrapper.add(link);
        box.add(linkWrapper);
        return box;
    }

    // Route strings are simple; resolve them to the concrete view classes.
    private Class<? extends com.vaadin.flow.component.Component> resolve(String route) {
        return switch (route) {
            case "combo-to-combo" -> ComboToComboView.class;
            case "grid-to-combo" -> GridToComboView.class;
            case "chip-visibility" -> ChipVisibilityView.class;
            default -> OverviewView.class;
        };
    }
}
