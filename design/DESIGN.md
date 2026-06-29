# myVacation — Design System

> Portable design-system description (Stitch/Claude Design readable). Kept in sync
> with `tokens.json` (machine format). The generated Compose theme lives under
> `composeApp/.../theme/` and must only be changed by editing tokens, not by hand.

## Identity

Warm, sunny, and calm — a travel companion you reach for on a beach or a bus.
Tropical **teal** as the primary brand color, **sunset coral** as the secondary
accent, on **warm off-white** neutrals (with a true dark mode). Rounded, friendly
shapes; generous spacing; large readable type for one-handed use outdoors.

## Color roles

| Role | Light | Dark |
| ---- | ----- | ---- |
| primary | `#0E7C86` | `#0E7C86` |
| secondary | `#F2784B` | `#F2784B` |
| accent | `#F2C14E` | `#F2C14E` |
| background | `#FBF7F0` | `#14140F` |
| surface | `#FFFFFF` | `#201F1A` |
| onSurface | `#1C1B1A` | `#ECE6DC` |

## Spacing & shape

- Spacing scale: 4 / 8 / 16 / 24 / 32 dp (`xs…xl`).
- Corner radius: 8 / 16 / 24 dp (`sm/md/lg`). Cards use `md`, sheets use `lg`.

## Layout / adaptivity

- Mobile-first; every screen works at ~360 dp.
- Navigation adapts via `WindowSizeClass`: bottom `NavigationBar` on Compact,
  `NavigationRail` on Medium/Expanded. Breakpoint logic lives only in
  `navigation/AdaptiveScaffold.kt`.

## Components (catalog — see CATALOG.md)

- `TripCard` — a trip with destination, date range, and a color cover.
- `PrimaryButton` / `TextField` — Material3 wrappers using tokens only.
- `EmptyState` — icon + message + optional action.

## Screens (registry — see screens/)

- `signin` — Google sign-in.
- `trips` — list of trips + create.
