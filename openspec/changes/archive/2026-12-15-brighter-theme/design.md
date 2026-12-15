# Design

Only the values in `core/presentation/theme/Color.kt` and the label/body weights in `Type.kt`
change; every screen already reads its colours from `AnisColors`, so no screen code changes. The
amber bead keeps its deep shade (#B8913F) so the bead still looks round. No toggle, so no new
setting, state or storage.
