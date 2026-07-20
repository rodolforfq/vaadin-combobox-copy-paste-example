# Vaadin ComboBox copy/paste & chip-visibility demo

A Spring Boot + Vaadin 25.2 application that demonstrates two recent capabilities, all in pure Java:

1. **Copy / paste with auto-select**, built on the new framework-wide
   [Clipboard API](https://vaadin.com/docs/latest/flow/advanced/clipboard-api)
   (`com.vaadin.flow.component.clipboard.Clipboard`, introduced in Vaadin 25.2). You copy a
   component's current selection to the system clipboard and paste it into a
   `MultiSelectComboBox`, which **auto-selects the matching items**.
2. **`MultiSelectComboBox` chip collapsing** — how selected-item chips collapse into an overflow
   (`+N`) chip as the component's width shrinks, and how the *Collapse chips* and *Auto-expand*
   options change that.

---

## What's inside

The app has an overview landing page plus three demo views. Navigation in the drawer is generated
automatically from each view's `@Menu` annotation.

| View | Route | What it shows |
| --- | --- | --- |
| **Overview** | `/` | Landing page linking to the three demos. |
| **Combo → Combo** | `/combo-to-combo` | Copy the selection of one `MultiSelectComboBox` and paste it into another — matching countries auto-select. Works via the Copy/Paste buttons **or** native Ctrl/Cmd+V into the target field. |
| **Grid → Combo** | `/grid-to-combo` | Multi-select rows in a `Grid`, copy them, and paste into a `MultiSelectComboBox` — matching countries auto-select. |
| **Chip visibility** | `/chip-visibility` | A width slider (`RangeInput`) plus *Collapse chips* and *Auto-expand* controls show how selected chips collapse into the `+N` overflow chip. |

All demos use a shared set of ~30 `Country` items (name, ISO code, continent).

## How the copy/paste works

- **Copy** — a read-only "clipboard preview" field mirrors the current selection as text, and the
  Copy button is bound to it once with `Clipboard.onClick(copyButton).writeText(previewField)`.
  `writeText(field)` reads the field's value on the client at click time, so a single binding always
  reflects the latest selection.
- **Paste** — the Paste button uses `Clipboard.onClick(pasteButton).readText(...)`, and the target
  combo also registers `Clipboard.onPaste(target, ...)` for native Ctrl/Cmd+V. Either way, the
  pasted text is matched to items by **`CountryData.match(...)`** (case-insensitive, by country name
  or ISO code) and the matches are selected; a notification reports how many matched / were not
  found.
- Because `Clipboard.onPaste` only *observes* the paste (the browser would otherwise also type the
  text into the combo's filter input), each target combo adds a small client-side `paste` listener
  that calls `preventDefault()`. This cancels the native text insertion while still letting the
  server-side listener auto-select. Typing to filter is unaffected — only pasting is intercepted.

> The Clipboard API requires a secure context, which **includes `localhost`**, so everything works
> in development. Your browser may prompt for clipboard-read permission on the first paste.

---

## Running the app

> **Requires JDK 25.**

From the project folder:

```bash
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

For **live reload** of Java changes without a restart, install the **Vaadin plugin** for your IDE
and start the app through its *Debug using Hotswap Agent* action.

## Project structure

```
src/main/java/com/example/
├── Application.java                     # Spring Boot entry point + Vaadin app shell
├── base/ui/
│   ├── MainLayout.java                  # App layout; builds the drawer nav from @Menu entries
│   └── ViewTitle.java                   # Reusable per-view header (drawer toggle + title)
└── combobox/
    ├── domain/
    │   ├── Country.java                 # Demo item; equals()/hashCode() on ISO code
    │   └── CountryData.java             # 30 countries + match(String) paste matcher
    └── ui/
        ├── OverviewView.java            # "/"
        ├── ComboToComboView.java        # "/combo-to-combo"
        ├── GridToComboView.java         # "/grid-to-combo"
        └── ChipVisibilityView.java      # "/chip-visibility"
```

## Build for production

```bash
./mvnw package
```

## Learn more

- [Clipboard API](https://vaadin.com/docs/latest/flow/advanced/clipboard-api) — copy/paste from server-side Java
- [Combo Box](https://vaadin.com/docs/latest/components/combo-box) and [Multi-Select Combo Box](https://vaadin.com/docs/latest/components/multi-select-combo-box)
- [Components](https://vaadin.com/docs/latest/components) — 50+ UI components, all callable from Java
- [Full documentation](https://vaadin.com/docs)
