---
version: alpha
name: Spine Still
description: "Silver-gelatin archive style: cool grey paper, grainy black-and-white stills bleeding to the edges, bold condensed caps over small grotesk and mono data, zero-radius 1pt graphite boxes. A full-height spine carries the collection name vertically; one black rhombus marks the film playing now."
colors:
  primary: "#1C1C1C"
  accent: "#1C1C1C"
  light:
    canvas: "#EBEAE8"
    well: "#E1E0DD"
    silver: "#C3C4C3"
    pewter: "#8E8F8E"
    graphite: "#5A5A5A"
    ink: "#1C1C1C"
    on-ink: "#EBEAE8"
    still-highlight: "#F5F5F5"
    still-shadow: "#0A0A0A"
  dark:
    canvas: "#161616"
    well: "#222222"
    silver: "#3A3A3A"
    pewter: "#6E6F6E"
    graphite: "#A4A5A4"
    ink: "#ECEBE9"
    on-ink: "#161616"
    still-highlight: "#E8E8E8"
    still-shadow: "#050505"
typography:
  display: { fontFamily: Avenir Next Condensed, fontSize: 46px, fontWeight: 700, lineHeight: 0.98, letterSpacing: 0px }
  screen-title: { fontFamily: Avenir Next Condensed, fontSize: 36px, fontWeight: 700, lineHeight: 1.0, letterSpacing: 0px }
  figure: { fontFamily: Avenir Next Condensed, fontSize: 46px, fontWeight: 700, lineHeight: 1.0, letterSpacing: 0px }
  row-title: { fontFamily: Avenir Next Condensed, fontSize: 19px, fontWeight: 700, lineHeight: 1.1, letterSpacing: 0px }
  label: { fontFamily: Avenir Next Condensed, fontSize: 12px, fontWeight: 600, lineHeight: 1.2, letterSpacing: 2px }
  spine: { fontFamily: Futura, fontSize: 11px, fontWeight: 700, lineHeight: 1.0, letterSpacing: 4.2px }
  badge: { fontFamily: Futura, fontSize: 11px, fontWeight: 500, lineHeight: 1.1, letterSpacing: 1.8px }
  body: { fontFamily: Avenir Next, fontSize: 14.5px, fontWeight: 400, lineHeight: 1.45 }
  meta: { fontFamily: Avenir Next, fontSize: 12.5px, fontWeight: 400, lineHeight: 1.3 }
  data: { fontFamily: SF Mono, fontSize: 10.5px, fontWeight: 400, lineHeight: 1.2, letterSpacing: 0.4px }
  tab: { fontFamily: Avenir Next Condensed, fontSize: 10.5px, fontWeight: 600, lineHeight: 1.0, letterSpacing: 1.4px }
rounded:
  none: 0px
  box: 0px
  still: 0px
  button: 0px
  dot: 9999px
spacing:
  spine: 40px
  margin: 18px
  rule: 0.75px
  hairline: 0.5px
  box-stroke: 1px
  section-gap: 26px
  row-height: 42px
  tab-height: 56px
---

# Design System: Spine Still (iOS)

All dimensions are iOS points (front matter writes `px`; 1px = 1pt). Reference device: iPhone 17 Pro, 402pt wide.

## 1. Visual Theme & Atmosphere

Spine Still feels like pulling a print box off a film-archive shelf. The canvas is a cool archival grey paper (`#EBEAE8`) — not white, not warm — and every image on it is a **silver-gelatin still**: strictly black-and-white, high-contrast, visibly grainy, darkening at the corners like an old contact print. There is no hue anywhere; hierarchy is value and type scale.

The signature anchor is two-part. **The spine**: a 40pt strip on the left edge running the full height of the screen, closed by a 0.75pt near-black rule, carrying the collection or series name set vertically (bottom-to-top) in widely spaced Futura caps, with a tiny black rhombus at its head — exactly like the label on a film-can spine. **The diamond**: one black rhombus badge (`NOW / PLAYING / 20:30`) with faint concentric inner outlines, which marks only the film currently being watched and straddles the bottom edge of the hero still.

Titles shout in bold condensed caps; facts whisper in small grotesk and mono. Surfaces are flat: zero radius, zero shadow.

**Key Characteristics:**
- Procedural B&W stills with grain + vignette, bleeding to the spine rule and the right screen edge
- Bold condensed uppercase titles (Avenir Next Condensed Bold) set large and tight
- Small Avenir Next body + SF Mono dates, times, formats and counts
- 1pt graphite hairline boxes for day tabs, search, facts tables, split figures; 0.5pt silver row rules
- Full-height vertical spine label + black rhombus head; it is the app's identity on every screen
- One black `NOW PLAYING` rhombus badge per app state — never decorative, never repeated

## 2. Color Palette & Roles

### Ink scale (the whole palette)
- **Ink** `#1C1C1C`: titles, spine rule and label, primary button fill, diamond badge, selected tab, peak bar.
- **Graphite** `#5A5A5A`: labels, venue copy, box strokes, filled rating dots, regular bars.
- **Pewter** `#8E8F8E`: tertiary metadata, unselected tabs, axis labels, rank numbers.
- **Silver** `#C3C4C3`: 0.5pt row separators, empty rating dots, future-week outlines, lightest week shade.
- **Well** `#E1E0DD`: zero-film weeks and pressed states.
- **Canvas** `#EBEAE8`: the only background; also the text colour on ink fills.

### Stills
- `#0A0A0A` shadows to `#F5F5F5` highlights; never tinted or sepia. Always grained (1 speck / 32pt², 13–16%) and vignetted (black 0 → 50%).

### Data shades
- Week strip: well → silver → `#9C9D9C` → `#767776` → graphite → ink as counts rise.

### Accent discipline
- There is no colour accent. Emphasis = ink weight + the rhombus shape. Only one ink-filled object of emphasis (diamond badge or primary button) per screen.

Contrast: Ink on Canvas 13.9:1; Graphite on Canvas 5.6:1; Pewter is metadata only.

## 3. Typography & Hierarchy

| Role | Font | Size | Weight | Tracking | Use |
|---|---|---|---|---|---|
| Display | Avenir Next Condensed | 42–46pt | Bold | 0 | Film title, uppercase, 2 lines max |
| Screen Title | Avenir Next Condensed | 36pt | Bold | 0 | TONIGHT / DIARY / SEASONS |
| Figure | Avenir Next Condensed | 46pt | Bold | 0 | Split counts, monospaced digits |
| Row Title | Avenir Next Condensed | 17–21pt | Bold / DemiBold | 0 | Diary rows, schedule, directors |
| Label | Avenir Next Condensed | 11.5–13pt | DemiBold | +1.4–2 | Section heads, fact keys, tabs |
| Spine | Futura | 11pt | Bold | +4.2 | Vertical spine label, uppercase |
| Badge | Futura | 11pt | Medium | +1.8 | NOW / PLAYING inside the rhombus |
| Body | Avenir Next | 14.5pt | Regular | 0 | Notes, fact values, search field |
| Meta | Avenir Next | 12.5pt | Regular | 0 | Venue · format lines |
| Data | SF Mono | 9.5–12.5pt | Regular / Medium | +0.4 | Dates, times, years, counts |

Principles: titles are always uppercase condensed; body copy is always sentence case. Numbers that line up (times, counts, decades) use SF Mono. Never mix a third family.

## 4. Component & Surface Craft

- **Spine**: 40pt wide, full height between the status bar and tab bar; 0.75pt ink rule on its right edge; 10pt ink rhombus 14pt from the top; label rotated −90°, aligned 30pt from the bottom. In lists, month names occupy the spine per section (top-aligned, with a mono count above).
- **Diamond badge**: 124×86pt ink rhombus, three inner rhombus outlines at 84/68/52% scale in white 16% / 0.6pt, Futura NOW / PLAYING + SF Mono time in canvas colour. Centred on the still's bottom edge, 16pt from the right.
- **Hero still**: full bleed from the spine rule to the right edge, 222–226pt tall, no frame, no radius. Thumbnails 84×60pt.
- **Day tabs**: three equal 58pt boxes sharing 1pt graphite borders; selected box gets an ink border and its day name jumps to 21pt Bold; others 13pt DemiBold graphite.
- **Hairline box**: 1pt graphite stroke, 0 radius, 12pt inner padding — search field, fact table, split figures, icon buttons (36×36pt).
- **Rows**: 42–44pt (schedule, directors) or 84pt (diary); 0.5pt silver rules from the text edge.
- **Rating**: five 6.5pt dots, filled graphite or 1pt silver ring.
- **Buttons**: 48pt tall, zero radius, condensed Bold 15pt tracked +1.6. Primary = ink fill, canvas text; secondary = 1pt ink outline.
- **Tab bar**: canvas background, 0.75pt ink top rule meeting the spine rule in an L; four items (Tonight, Diary, Seasons, Shelf) with light SF Symbols; selected = ink + filled glyph + 6pt rhombus above; others pewter.

## 5. Layout, Spacing & Rhythm

- Content column = screen − 40pt spine; inner margin 18pt; the still ignores the margin and bleeds.
- Screen title sits 4pt under the safe area; still 14pt below; title block 22pt below the badge's lower tip.
- Section gap 26pt; label-to-content 8–10pt; rows on a 42pt rhythm.
- Detail screens drop the tab bar and pin a 0.75pt-ruled action bar with two equal buttons.
- Content scrolls; the spine and tab bar never do.

## 6. Data, Media & Interactive States

- **Week strip**: 52 squares, 9.5pt with 3pt gaps, in two rows of 26 (JAN–JUN, JUL–DEC); future weeks are 0.75pt silver outlines.
- **Decade bars**: 7pt graphite bars on a shared max; the peak decade is ink; SF Mono labels left, counts right.
- **Ranked list**: mono two-digit rank in pewter, condensed Bold name, count in body graphite.
- **Split figures**: two adjoining hairline boxes, 46pt condensed figure, label, mono %.
- **Now**: only the diamond badge and the ink rhombus bullet in the schedule mark the current film.
- **Pressed**: Well fill inside the box; buttons invert. No scale, no glow.
- **Empty**: a hairline box, condensed “NO FILMS THIS WEEK”, one body line.

## 7. Do's & Don'ts

**Do**
- Keep the spine on every screen, full height, with a vertical label that names the collection or series.
- Keep every image strictly black-and-white, grained and edge-bleeding.
- Pair loud condensed caps with quiet grotesk and mono data.
- Use 1pt graphite boxes and square corners for every container.

**Don't**
- Don't introduce any hue — not for links, ratings, charts or selection.
- Don't round corners, add shadows, blur, or translucent materials.
- Don't show more than one NOW PLAYING diamond, or use the diamond as decoration.
- Don't use system grouped lists, large-title nav bars, or web-style top navigation.
- Don't set body copy in caps or titles in sentence case.
