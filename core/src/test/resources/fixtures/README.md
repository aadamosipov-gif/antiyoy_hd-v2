# Legacy level-code fixture

`upstream-120bd3c-rich-level-code.txt` is an immutable compatibility fixture generated with the unmodified export format at upstream commit `120bd3c`. It is the pre-Expanded save/level-code baseline for Milestone 1 and later work.

The fixture deliberately contains two player entities, two populated provinces, nonzero treasury values, multiple owned hexes, a unit, static pieces, non-initial turn state, and an enabled diplomacy relation. Tests must import this checked-in file directly. They must never regenerate or overwrite it with the current exporter.
