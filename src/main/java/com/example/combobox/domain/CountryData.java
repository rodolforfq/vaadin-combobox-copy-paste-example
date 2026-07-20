package com.example.combobox.domain;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Static demo data plus the shared logic that matches pasted clipboard text
 * back to {@link Country} items. Both the Combo→Combo and Grid→Combo demos
 * reuse {@link #match(String)} so the paste-parsing lives in one place.
 */
public final class CountryData {

    private static final List<Country> COUNTRIES = List.of(
            new Country("Argentina", "AR", "South America"),
            new Country("Australia", "AU", "Oceania"),
            new Country("Austria", "AT", "Europe"),
            new Country("Belgium", "BE", "Europe"),
            new Country("Brazil", "BR", "South America"),
            new Country("Canada", "CA", "North America"),
            new Country("Chile", "CL", "South America"),
            new Country("China", "CN", "Asia"),
            new Country("Denmark", "DK", "Europe"),
            new Country("Egypt", "EG", "Africa"),
            new Country("Finland", "FI", "Europe"),
            new Country("France", "FR", "Europe"),
            new Country("Germany", "DE", "Europe"),
            new Country("Greece", "GR", "Europe"),
            new Country("India", "IN", "Asia"),
            new Country("Ireland", "IE", "Europe"),
            new Country("Italy", "IT", "Europe"),
            new Country("Japan", "JP", "Asia"),
            new Country("Mexico", "MX", "North America"),
            new Country("Netherlands", "NL", "Europe"),
            new Country("New Zealand", "NZ", "Oceania"),
            new Country("Norway", "NO", "Europe"),
            new Country("Poland", "PL", "Europe"),
            new Country("Portugal", "PT", "Europe"),
            new Country("Spain", "ES", "Europe"),
            new Country("Sweden", "SE", "Europe"),
            new Country("Switzerland", "CH", "Europe"),
            new Country("Turkey", "TR", "Asia"),
            new Country("United Kingdom", "GB", "Europe"),
            new Country("United States", "US", "North America"));

    private CountryData() {
    }

    /** All demo countries, in a fresh mutable list. */
    public static List<Country> all() {
        return new ArrayList<>(COUNTRIES);
    }

    /**
     * The result of matching pasted text against the known countries.
     *
     * @param matched  countries recognized from the pasted text, in paste order
     * @param unmatched tokens that did not match any country name or code
     */
    public record MatchResult(Set<Country> matched, List<String> unmatched) {
    }

    /**
     * Parses clipboard text (comma-, semicolon-, newline- or tab-separated)
     * and matches each token, case-insensitively, against a country's name or
     * ISO code.
     */
    public static MatchResult match(String pasted) {
        Set<Country> matched = new LinkedHashSet<>();
        List<String> unmatched = new ArrayList<>();
        if (pasted == null || pasted.isBlank()) {
            return new MatchResult(matched, unmatched);
        }
        for (String rawToken : pasted.split("[,;\\n\\r\\t]+")) {
            String token = rawToken.trim();
            if (token.isEmpty()) {
                continue;
            }
            Country found = findByNameOrCode(token);
            if (found != null) {
                matched.add(found);
            } else {
                unmatched.add(token);
            }
        }
        return new MatchResult(matched, unmatched);
    }

    private static Country findByNameOrCode(String token) {
        String normalized = token.toLowerCase(Locale.ROOT);
        for (Country country : COUNTRIES) {
            if (country.name().toLowerCase(Locale.ROOT).equals(normalized)
                    || country.code().toLowerCase(Locale.ROOT).equals(normalized)) {
                return country;
            }
        }
        return null;
    }
}
