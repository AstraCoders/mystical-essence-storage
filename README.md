# Mystical Essence Storage

<p align="center"><img src="docs/images/logo.png" alt="Compacting Essence Storage block displaying purple essence and its count" width="200"></p>

The **Compacting Essence Storage** block stores Mystical Agriculture essence as a single balance measured in Inferium equivalents. Deposit essence in one tier and withdraw it in any supported tier you can afford. The front of the block shows the highest tier you can withdraw and how many of that tier are available.

<p align="center"><img src="docs/images/menu.png" alt="Storage menu showing six essence tiers, the fill bar, and an exact Insanium count in a tooltip" width="560"></p>


## Automation

The block exposes Forge's item handler so hoppers, pipes, and storage networks can insert and extract essence. Each tier draws from the same balance.

<p align="center"><img src="docs/images/applied.png" alt="Storage network crafting terminal listing six essence tiers from the block" width="340"></p>

## Custom essence tiers

Datapacks can add tiers or override the defaults. The menu displays six tiers per page. Use the side arrows when additional pages are available.

<p align="center"><img src="docs/images/multiple_tiers.png" alt="Two storage menu pages showing the six standard tiers and a custom seventh tier" width="720"></p>

Create one JSON file per tier at `data/<namespace>/essence_tiers/<name>.json`.

```json
{
  "item": "mysticalagriculture:inferium_essence",
  "multiplier": 1
}
```

- `item` is the item ID for the tier.
- `multiplier` is the positive number of Inferium equivalents per item.
- `enabled` is optional. Set it to `false` to disable the tier.

The built-in tiers live under `data/mysticalessencestorage/essence_tiers/`.

| Tier | Inferium equivalents per item |
| --- | ---: |
| Inferium | 1 |
| Prudentium | 4 |
| Tertium | 16 |
| Imperium | 64 |
| Supremium | 256 |
| Insanium (Mystical Agradditions) | 1024 |

Use a new path to add a tier. To change a built-in tier, mirror its file path in your datapack. To disable it, override that file with `{ "enabled": false }`.

Run `/reload` to load the changes and sync them to clients. The mod supports up to 64 tiers, sorted by multiplier from lowest to highest. It skips tiers whose items are unavailable and logs warnings for invalid files.

## License

MIT.
