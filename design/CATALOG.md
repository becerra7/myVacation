# Component Catalog

Implement each once, in `composeApp/.../presentation/components/`, using semantic
tokens only (no raw hex / magic numbers). Add new patterns here before reusing.

| Component | Variants / states | Tokens used |
| --------- | ----------------- | ----------- |
| `TripCard` | default, pressed; with/without dates | surface, onSurface, radius.md, spacing.md, coverColor |
| `PrimaryButton` | enabled, disabled, loading | brand.primary, brand.onPrimary, radius.sm |
| `AppTextField` | default, error, focused | surface, outline, error |
| `EmptyState` | with action / without | onSurface, secondary |
