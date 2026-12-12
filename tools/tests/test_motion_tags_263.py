"""The26.3 tag overlay is explicit, complete and preserves imported/native tags."""
import json
from pathlib import Path
import sys
import tempfile
import unittest

sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
from prepare_263_motion_tags import classification,prepare
from audit_block_pixels import registry_inventory

ROOT=Path(__file__).resolve().parents[2]


class MotionTags263(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        (ROOT / 'build').mkdir(exist_ok=True)

    def test_catalog_covers_actual_registrations_and_physical_exceptions(self):
        data=classification()
        groups=[set(data[key]) for key in ('motion_no_leaves','leaf_blocks','legacy_non_motion')]
        self.assertEqual([len(group) for group in groups],[185,6,39])
        self.assertEqual(set.union(*groups),set(registry_inventory()))
        self.assertEqual(groups[1],{'dread_leaves','y_leaves','christmas_leaves',
                                               'loquat_leaves','hell_loquat_leaves','giant_laver'})
        for name in ('ordinal_stone','ordinal_stone_9','set_glass','set_membrane','cloud_pearl','guogao_drop',
                     'guogao_lamp_shaper','laver_wood','dread_log'):
            self.assertIn(name,groups[0])
        for name in ('matrix_sheet','hydra_sprig','chair','nuke_chair','snake_head','graham','fruit_portal',
                     'lho_trace','lho_trace_lv2','lho_trace_lv3','fffz_trace','fos_trace','dread_sign','laver_sign','dread_wall_sign','laver_wall_sign',
                     'laver_hanging_sign','laver_wall_hanging_sign','dread_hanging_sign','dread_wall_hanging_sign'):
            self.assertIn(name,groups[2])
        self.assertEqual(set(data['native_inherited_exceptions']),{'dread_pressure_plate','laver_hanging_sign','laver_wall_hanging_sign','dread_hanging_sign','dread_wall_hanging_sign'})

    def test_last_overlay_preserves_donor_additions_and_is_idempotent(self):
        with tempfile.TemporaryDirectory(dir=ROOT/'build') as directory:
            root=Path(directory)
            path=root/'data/minecraft/tags/block/blocks_motion_no_leaves.json'
            path.parent.mkdir(parents=True)
            original={'replace':False,'values':['minecraft:stone','guogaology:ordinal_bricks']}
            path.write_text(json.dumps(original),encoding='utf-8')
            prepare(root);first=path.read_bytes();prepare(root)
            self.assertEqual(first,path.read_bytes())
            result=json.loads(first)
            self.assertFalse(result['replace'])
            self.assertIn('minecraft:stone',result['values'])
            self.assertEqual(result['values'].count('guogaology:ordinal_bricks'),1)
            self.assertEqual(len(result['values']),186)
            data=classification()
            for key in ('leaf_blocks','legacy_non_motion'):
                self.assertFalse({'guogaology:'+name for name in data[key]}&set(result['values']))


if __name__=='__main__':
    unittest.main()
