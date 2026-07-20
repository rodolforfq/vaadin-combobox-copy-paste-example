package com.example.combobox.domain;

import java.util.Objects;

/**
 * A demo item type used by the ComboBox / Grid demos.
 *
 * <p>Equality is based solely on {@link #code()} so that Combo Box and
 * Multi-Select Combo Box can match selected values to their items via
 * {@code equals()}/{@code hashCode()} — which is what makes paste-driven
 * auto-selection work.
 */
public record Country(String name, String code, String continent) {

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Country other)) {
            return false;
        }
        return Objects.equals(code, other.code);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(code);
    }
}
