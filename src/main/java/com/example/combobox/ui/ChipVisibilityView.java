package com.example.combobox.ui;

import com.example.base.ui.ViewTitle;
import com.example.combobox.domain.Country;
import com.example.combobox.domain.CountryData;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox.AutoExpandMode;
import com.vaadin.flow.component.html.NativeLabel;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.RangeInput;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.LinkedHashSet;

/**
 * Demonstrates how a Multi-Select Combo Box collapses selected-item chips into
 * an overflow (+N) chip as its width shrinks, and how the Collapse-chips and
 * Auto-expand options affect that.
 */
@Route("chip-visibility")
@PageTitle("Chip visibility")
@Menu(order = 3, icon = "vaadin:resize-h", title = "Chip visibility")
public class ChipVisibilityView extends VerticalLayout {

    private static final int INITIAL_WIDTH = 300;

    private final MultiSelectComboBox<Country> comboBox = new MultiSelectComboBox<>("Countries");

    public ChipVisibilityView() {
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(new ViewTitle("Chip visibility at different widths"));
        add(new Paragraph(
                "The Multi-Select Combo Box shows as many selected-item chips as fit and collapses "
                        + "the rest into an overflow (+N) chip. Narrow the width slider to watch chips "
                        + "collapse; toggle the options to change the behavior."));

        // Combo box with several preselected countries.
        var countries = CountryData.all();
        comboBox.setItems(countries);
        comboBox.setItemLabelGenerator(Country::name);
        comboBox.setValue(new LinkedHashSet<>(countries.subList(0, 8)));
        comboBox.setWidth(INITIAL_WIDTH + "px");

        add(comboBox);
        add(buildControls());
    }

    private VerticalLayout buildControls() {
        // Width slider.
        var widthValue = new Span(INITIAL_WIDTH + "px");
        var slider = new RangeInput();
        slider.setMin(120);
        slider.setMax(720);
        slider.setStep(20d);
        slider.setValue((double) INITIAL_WIDTH);
        slider.setWidth("320px");
        slider.addValueChangeListener(e -> {
            int px = e.getValue() == null ? INITIAL_WIDTH : e.getValue().intValue();
            comboBox.setWidth(px + "px");
            widthValue.setText(px + "px");
        });
        var sliderRow = new HorizontalLayout(new NativeLabel("Width:"), slider, widthValue);
        sliderRow.setAlignItems(Alignment.CENTER);

        // Collapse chips toggle.
        var collapse = new Checkbox("Collapse all chips when they don't all fit");
        collapse.addValueChangeListener(e -> comboBox.setCollapseChips(e.getValue()));

        // Auto-expand mode.
        var autoExpand = new RadioButtonGroup<AutoExpandMode>();
        autoExpand.setLabel("Auto-expand");
        autoExpand.setItems(AutoExpandMode.values());
        autoExpand.setItemLabelGenerator(Enum::name);
        autoExpand.setValue(AutoExpandMode.NONE);
        autoExpand.addValueChangeListener(e -> comboBox.setAutoExpand(e.getValue()));

        var controls = new VerticalLayout(sliderRow, collapse, autoExpand);
        controls.setPadding(false);
        controls.setSpacing(true);
        controls.getStyle()
                .set("border", "1px solid var(--lumo-contrast-20pct)")
                .set("border-radius", "var(--lumo-border-radius-l)")
                .set("padding", "var(--lumo-space-m)")
                .set("max-width", "520px");
        return controls;
    }
}
