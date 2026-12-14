"""Reproducible native-pixel inventory art, independent of the world core meshes.

Generate equipment icons, 27 perspective core sprites and four mineral bows (idle + three draw stages).
The ungraded natural Ordinal Crystal retains its original 3D block-model item.
World block models, animation surfaces and Voxy atlases are never written here.
"""
from pathlib import Path
import json
from PIL import Image, ImageDraw
from gem_icons import core_base
from item_icons import mineral_icon, door_icon
from equipment_icons import METALS, bow_icon, gear_icons
from core_item_projection import project

ROOT = Path(__file__).resolve().parents[1]
A = ROOT / 'src/main/resources/assets/guogaology'
T = A / 'textures/item'
FAMILIES = ('sequence_core', 'power_tower_core', 'hydra_bud', 'lho_trace',
            'laver_core', 'astra_critical_core', 'boundary_core', 'guogao_heart',
            'ordinal_crystal')
NUMBER_PIXELS = {
    1: ('010', '110', '010', '010', '111'),
    2: ('111', '001', '111', '100', '111'),
    3: ('111', '001', '111', '001', '111'),
}
def write(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2) + '\n', 'utf8')


def grade_badge(d, grade):
    # 3x5 digits at scale 4 remain actual readable 3x5 pixels in a 16px slot.
    # Upper right leaves Minecraft's lower-right stack count unobstructed.
    # All ornament stays inside the existing badge rectangle. The family art,
    # world model and vanilla stack-count corner are never altered.
    if grade == 1:
        d.rectangle((44, 0, 63, 27), fill='#16252d')
        d.rectangle((45, 1, 62, 26), fill='#29404b')
        d.line((45, 1, 62, 1), fill='#80a6b1')
        d.line((45, 1, 45, 26), fill='#80a6b1')
        ink = '#fff5d8'
    elif grade == 2:
        d.rectangle((44, 0, 63, 27), fill='#283a4c')
        d.rectangle((45, 1, 62, 26), fill='#829bab')
        d.rectangle((47, 3, 60, 24), fill='#263748')
        d.line((45, 25, 45, 1, 61, 1), fill='#f1fbff', width=2)
        d.line((47, 26, 62, 26, 62, 3), fill='#4d657d')
        ink = '#38bfff'
    else:
        d.rectangle((44, 0, 63, 27), fill='#56391a')
        d.rectangle((45, 1, 62, 26), fill='#d5a242')
        d.rectangle((47, 3, 60, 24), fill='#46341f')
        d.line((45, 25, 45, 1, 61, 1), fill='#fff2b6', width=2)
        d.line((46, 26, 62, 26, 62, 2), fill='#8f6126')
        # A second inset rail and squared corner clasps read at native pixel size.
        d.line((46, 3, 46, 24), fill='#b17a28')
        d.line((61, 3, 61, 24), fill='#f8d57c')
        for x, y in ((44, 0), (61, 0), (44, 25), (61, 25)):
            d.rectangle((x, y, x+2, y+2), fill='#fff2b6')
        ink = '#ffca24'
    for y, row in enumerate(NUMBER_PIXELS[grade]):
        for x, pixel in enumerate(row):
            if pixel == '1':
                d.rectangle((48+x*4, 4+y*4, 51+x*4, 7+y*4), fill=ink)


def update_badges():
    """Repaint only the existing top-right badge; no core bodies or models."""
    out = ROOT / 'build/art-0403-badges'
    out.mkdir(parents=True, exist_ok=True)
    sheet = Image.new('RGB', (900, len(FAMILIES)*90+32), '#202631')
    sd = ImageDraw.Draw(sheet)
    sd.text((12, 8), 'Digits: Lv1 ivory / Lv2 vivid blue / Lv3 bright gold — body pixels unchanged', fill='#eeeeee')
    changed = 0
    for row, family in enumerate(FAMILIES):
        sd.text((12, 48+row*90), family, fill='#eeeeee')
        for grade in (1, 2, 3):
            stage = grade+1 if family == 'ordinal_crystal' else grade
            name = family + (f'_lv{stage}' if stage>1 else '')
            path = T / f'{name}.png'
            before = Image.open(path).convert('RGBA')
            assert before.size == (64, 64)
            after = before.copy()
            grade_badge(ImageDraw.Draw(after), grade)
            for y in range(64):
                for x in range(64):
                    if x<44 or y>27:
                        assert before.getpixel((x,y)) == after.getpixel((x,y)), (name,x,y)
            if before.tobytes() != after.tobytes():
                changed += 1
                after.save(path)
            x, y = 224+(grade-1)*214, 32+row*90
            large=after.resize((80,80),Image.Resampling.NEAREST)
            sheet.paste(large,(x,y),large)
            small=after.resize((16,16),Image.Resampling.NEAREST)
            sheet.paste(small,(x+92,y+32),small)
    sheet.save(out/'grade-badges.png')
    print(f'CORE_BADGES_OK icons=27 changed={changed}; every pixel outside x44..63,y0..27 preserved')


def core_icon(family, level):
    im = core_base(FAMILIES.index(family))
    grade_badge(ImageDraw.Draw(im), level-1 if family == 'ordinal_crystal' else level)
    return im


def update_bows():
    """Regenerate only existing bow PNGs; core models/art remain untouched."""
    for tier, metal in enumerate(METALS):
        for stage in (-1,0,1,2):
            suffix = '' if stage < 0 else f'_pulling_{stage}'
            bow_icon(tier,stage).save(T/f'{metal}_bow{suffix}.png')
    print('BOW_ART_OK images=16; core art and all item models unchanged')


def redraw_materials():
    from material_icons import MATERIALS, material_icon, wood_icons
    for name in MATERIALS:
        material_icon(name).save(T / f"{name}.png")
    for name, icon in wood_icons():
        icon.save(T / f"{name}.png")


def redraw_gear():
    """Emit just the native sprites and the two generations of equipment UVs."""
    from equipment_icons import armor_sheet
    for name, image in gear_icons():
        image.save(T / f"{name}.png")
    for index, metal in enumerate(METALS):
        for layer, part in enumerate(("humanoid", "humanoid_leggings"), 1):
            uv = armor_sheet(index, layer)
            uv.save(A / f"textures/entity/equipment/{part}/{metal}.png")
            uv.save(A / f"textures/models/armor/{metal}_layer_{layer}.png")


def generate():
    from generate_core_item_views import generate as generate_core_item_views
    generate_core_item_views()
    T.mkdir(parents=True, exist_ok=True)
    redraw_gear()
    redraw_materials()
    for family in FAMILIES:
        for level in range(1, 5 if family == 'ordinal_crystal' else 4):
            name = family + (f'_lv{level}' if level > 1 else '')
            if family == 'ordinal_crystal' and level == 1:
                # Exact original 0.3.11 item model; never create a replacement sprite.
                (A / f'models/item/{name}.json').write_text('{"parent":"guogaology:block/ordinal_crystal"}', 'utf8')
                texture = T / f'{name}.png'
                assert texture.resolve().is_relative_to(T.resolve())
                texture.unlink(missing_ok=True)
                continue
            core_icon(family, level).save(T / f'{name}.png')
            write(A / f'models/item/{name}.json', {
                'parent': 'minecraft:item/generated', 'textures': {'layer0': f'guogaology:item/{name}'}})
    for tier, metal in enumerate(METALS):
        mineral_icon(tier).save(T / f"{metal}_material.png")
        name = metal + '_bow'
        bow_icon(tier, -1).save(T / f'{name}.png')
        write(A / f'models/item/{name}.json', {
            'parent': 'minecraft:item/bow', 'textures': {'layer0': f'guogaology:item/{name}'},
            'overrides': [
                {'predicate': {'pulling': 1}, 'model': f'guogaology:item/bows/{name}_pulling_0'},
                {'predicate': {'pulling': 1, 'pull': .65}, 'model': f'guogaology:item/bows/{name}_pulling_1'},
                {'predicate': {'pulling': 1, 'pull': .9}, 'model': f'guogaology:item/bows/{name}_pulling_2'}]})
        for stage in range(3):
            pull = f'{name}_pulling_{stage}'
            bow_icon(tier, stage).save(T / f'{pull}.png')
            # Variant models are not registered items; keep them out of the
            # inventory entrypoint directory and its localization/item-ID audits.
            write(A / f'models/item/bows/{pull}.json', {
                'parent': 'minecraft:item/bow', 'textures': {'layer0': f'guogaology:item/{pull}'}})
            legacy = A / f'models/item/{pull}.json'
            assert legacy.resolve().is_relative_to((A / 'models/item').resolve())
            legacy.unlink(missing_ok=True)
    for wood in ("laver", "dread"):
        door_icon(wood == "dread").save(T / f"{wood}_door.png")
    # Contact sheets are developer previews, never runtime resources.
    out = ROOT / 'build/art-0312'; out.mkdir(parents=True, exist_ok=True)
    sheet = Image.new('RGB', (5*224, 9*152+48), '#202631'); d = ImageDraw.Draw(sheet)
    d.text((16,8),'64px native crystal cases / identical family colours and shapes / corner grade numbers',fill='#eeeeee')
    d.text((16,24),'Left: native sprite at 2x.  Right: actual 16px inventory sample at 4x + true size.',fill='#a8bdc8')
    small_sheet = Image.new('RGB', (680, 9*64+40), '#202631'); sd=ImageDraw.Draw(small_sheet)
    sd.text((12,8),'16px inventory samples (nearest), enlarged 3x for inspection',fill='#eeeeee')
    for row,family in enumerate(FAMILIES):
        y = 48+row*152
        d.text((12,y+12),family,fill='#eeeeee')
        sy=40+row*64
        sd.text((12,sy+18),family,fill='#eeeeee')
        for level in range(1,5 if family == 'ordinal_crystal' else 4):
            x=224*level
            sx=220+(level-1)*108
            if family == 'ordinal_crystal' and level == 1:
                d.text((x,y+32),'Original crystal',fill='#eef2f5')
                d.text((x,y+62),'3D model unchanged',fill='#dddddd')
                sd.text((sx,sy+8),'Original',fill='#dddddd')
                sd.text((sx,sy+24),'3D model',fill='#dddddd')
                continue
            im=core_icon(family,level)
            big=im.resize((128,128),Image.Resampling.NEAREST)
            sheet.paste(big,(x,y),big)
            small=im.resize((16,16),Image.Resampling.NEAREST)
            zoom=small.resize((64,64),Image.Resampling.NEAREST)
            sheet.paste(zoom,(x+136,y+24),zoom)
            sheet.paste(small,(x+158,y+99),small)
            grade=level-1 if family == 'ordinal_crystal' else level
            d.text((x+136,y+4),f'Core Lv{grade}',fill='#dddddd')
            d.text((x+142,y+120),'16px',fill='#a8bdc8')
            inventory_zoom=small.resize((48,48),Image.Resampling.NEAREST)
            small_sheet.paste(inventory_zoom,(sx,sy),inventory_zoom)
            small_sheet.paste(small,(sx+56,sy+17),small)
            sd.text((sx+76,sy+21),str(grade),fill='#dddddd')
    sheet.save(out/'core-icons.png')
    small_sheet.save(out/'core-icons-16px.png')
    draft=ROOT/'build/art-0312-next'; draft.mkdir(parents=True,exist_ok=True)
    sheet.save(draft/'core-icons.png')
    small_sheet.save(draft/'core-icons-16px.png')
    reference = Image.new('RGB', (816, 9*160+40), '#202631'); rd=ImageDraw.Draw(reference)
    rd.text((12,8),'Authoritative WORLD mesh / inner mesh / 64px inventory sketch + actual 16px sample',fill='#eeeeee')
    for row,family in enumerate(FAMILIES):
        y=40+row*160
        rd.text((12,y+12),family,fill='#eeeeee')
        source='ordinal_crystal_lv2' if family=='ordinal_crystal' else family
        native=core_icon(family,2 if family=='ordinal_crystal' else 1)
        samples=(project(source,128,True,False), project(source,128,False,False),
                 native.resize((128,128),Image.Resampling.NEAREST))
        for col,sample in enumerate(samples):
            reference.paste(sample,(200+col*184,y),sample)
        small=native.resize((16,16),Image.Resampling.NEAREST)
        zoom=small.resize((48,48),Image.Resampling.NEAREST)
        reference.paste(zoom,(748,y+40),zoom)
        for x,label in ((200,'WORLD full mesh'),(384,'WORLD inner only'),(568,'Inventory sketch')):
            rd.text((x,y+136),label,fill='#a8bdc8')
    reference.save(draft/'source-and-sketch.png')
    sheet = Image.new('RGB',(4*176,4*192),'#202631'); d=ImageDraw.Draw(sheet)
    for row,metal in enumerate(METALS):
        d.text((12,row*192+4),metal,fill='#eeeeee')
        for col,stage in enumerate((-1,0,1,2)):
            im=bow_icon(row,stage).resize((144,144),Image.Resampling.NEAREST)
            sheet.paste(im,(col*176+12,row*192+24),im)
            d.text((col*176+12,row*192+172),'idle' if stage<0 else f'pull {stage}',fill='#eeeeee')
    sheet.save(out/'bows.png')
    print('Generated 27 perspective core sprites + original Ordinal Crystal 3D model + 16 bow images/models; world meshes untouched')


if __name__ == '__main__':
    import argparse
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--badges-only',action='store_true')
    parser.add_argument('--bows-only',action='store_true')
    args=parser.parse_args()
    if args.bows_only:
        update_bows()
    elif args.badges_only:
        update_badges()
    else:
        generate()
