"""Small player-grown trees. Keep them separate from worldgen's terrain/carving templates."""
from pathlib import Path
import json

FAMILIES = {
    'loquat': ('minecraft:oak_log', 'guogaology:loquat_leaves'),
    'hell_loquat': ('minecraft:oak_log', 'guogaology:hell_loquat_leaves'),
    'laver': ('guogaology:laver_vein', 'guogaology:giant_laver'),
    'dread': ('guogaology:dread_log', 'guogaology:dread_leaves'),
}


def feature(family, target):
    modern = target == '26.3'
    log, leaves = FAMILIES[family]

    def provider(name, **properties):
        if modern:
            return dict(id=name, properties=properties) if properties else name
        state = {'Name': name}
        if properties:
            state['Properties'] = properties
        return {'type': 'minecraft:simple_state_provider', 'state': state}

    fir = family == 'dread'
    # Ranges stay within the native leaf-distance limit, including crown corners.
    foliage = {'type': 'minecraft:blob_foliage_placer', 'radius': 2, 'offset': 0, 'height': 3}
    if fir:
        foliage = {'type': 'minecraft:pine_foliage_placer', 'radius': 1, 'offset': 1,
                   'height': {'type': 'minecraft:uniform', 'min_inclusive': 3, 'max_inclusive': 4}}
    cfg = {'decorators': [], 'ignore_vines': True,
           'trunk_provider': provider(log, axis='y'),
           'foliage_provider': provider(leaves, persistent='false', distance='7', waterlogged='false'),
           'trunk_placer': {'type': 'minecraft:straight_trunk_placer', 'base_height': 6 if fir else 4,
                            'height_rand_a': 2, 'height_rand_b': 0},
           'foliage_placer': foliage,
           'minimum_size': {'type': 'minecraft:two_layers_feature_size', 'limit': 2 if fir else 1,
                            'lower_size': 0, 'upper_size': 2 if fir else 1}}
    if modern:
        return {'type': 'minecraft:tree', 'below_trunk_provider': 'minecraft:soil_beneath_tree', **cfg}
    if target == '26.2':
        cfg['below_trunk_provider'] = {'type': 'minecraft:rule_based_state_provider', 'rules': [{
            'if_true': {'type': 'minecraft:not', 'predicate': {'type': 'minecraft:matching_block_tag',
                        'tag': 'minecraft:cannot_replace_below_tree_trunk'}}, 'then': provider('minecraft:dirt')}]}
    else:
        cfg.update(dirt_provider=provider('minecraft:dirt'), force_dirt=False)
    return {'type': 'minecraft:tree', 'config': cfg}


def prepare(out, target):
    folder = Path(out) / 'data/guogaology/worldgen' / ('feature' if target == '26.3' else 'configured_feature')
    folder.mkdir(parents=True, exist_ok=True)
    for family in FAMILIES:
        path = folder / f'sapling_{family}.json'
        path.write_text(json.dumps(feature(family, target), indent=2) + '\n', 'utf8', newline='\n')
