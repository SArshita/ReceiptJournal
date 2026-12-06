# Design system

Receipt Journal aims to feel like a thoughtful personal-finance notebook: quietly confident, useful at a glance and friendly without treating money casually.

## Palette

| Token | Value | Use |
|---|---|---|
| Primary purple | `#7352B5` | Primary actions, links and focus accents |
| Dark charcoal | `#252437` | Navigation, main type |
| Lavender | `#EAE2FA` | Savings, charts, secondary surfaces |
| Blush | `#F8DCE6` | Expenses and receipts |
| Mint | `#DDF2E8` | Income and positive progress |
| Butter | `#FFF0C7` | Planning and gentle reminders |
| Sky | `#DDEBFA` | Neutral account details |
| Background | `#F7F7FB` | Application canvas |
| Surface | `#FFFFFF` | Panels and forms |
| Secondary text | `#777586` | Supporting labels |

Surfaces use a thin light border, restrained shadow and 12–17 px corners. Charts use tooltips and labels; progress color also has a percentage/amount label so status is not conveyed by color alone.

## Type and figures

- Plus Jakarta Sans for expressive page titles and financial callouts.
- DM Sans / Inter fallback for navigation, details and long-form text.
- Indian currency uses `Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' })`, up to two decimals.
- Editable transaction amounts are kept as decimal strings in the browser until server-side `BigDecimal` validation; binary floating point is not used to post money.

## Layout

- Fixed, collapsible charcoal navigation on desktop; compact bottom navigation and a quick-add control on narrow screens.
- A full-width workspace header sits above one responsive, constrained content column.
- Dashboard KPI cards and charts use a two-column bento grid that becomes one column on mobile.
- Dense histories use horizontal overflow and semantic table headings rather than hiding financial fields.
- Dialogs use explicit labels, focus-visible outlines, errors and confirmation before destructive changes.

## Interaction

- Pending data is represented by skeleton rows/cards; empty states explain the next action.
- API failures return inline form/export errors; they are not reported as successful saves.
- Destructive receipt and transaction actions ask for confirmation.
- Light/dark preference toggles the application design tokens.
- Receipt uploads and document forms use aligned responsive grids, and receipt/document cards preserve readable surfaces in both themes.
- The category activity view groups real saved income or expense transactions by category and shows per-category totals.
- `prefers-reduced-motion` is honored and visible keyboard focus is maintained.

## Original visuals

Landing-page illustrations use small inline SVG shapes drawn for this product. There is no use of proprietary template or third-party financial imagery.
