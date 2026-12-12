"""Generate the glass Astra Lv1 and its three inventory-grade illustrations.

The authoritative source is the exact 0.5.11 mesh/model, before the 0.5.12
conductor-and-chip redesign. Higher-grade world geometry is independent and
is never written here. Keep the original clasp, glass, colours and stepped
outline. Give each of the six emblems a square surface to avoid stretching.
"""
import copy
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
A = ROOT/'src/main/resources/assets/guogaology'
NAME = 'astra_critical_core'
REFERENCE = ROOT/'tools/reference/astra-lv1.json'


def write(path,value):
    path.write_bytes((json.dumps(value,ensure_ascii=False,separators=(',',':'))+'\n').encode('utf8'))


def square_emblems(mesh):
    """Replace two intersecting prisms with a cube and shallow end plates.

    The source has a 9 x 7.6 waist and a 7.2 x 9.4 vertical prism. A full
    glyph on each of their sides also exposes a second, cropped glyph above
    and below the waist. Reuse only the edge pixels on those two rims.
    """
    fixed=[]
    for face in mesh['quads']:
        if face['t']!='selected_body':
            fixed.append(face)
            continue
        if any(v[1] in (4.2,11.8) for v in face['v']):
            for v in face['v']:
                v[:]=[3.75 if c<8 else 12.25 for c in v]
            fixed.append(face)
        elif len({v[1] for v in face['v']})==1:
            fixed.append(face)
        else:
            for y0,y1,v0 in ((12.25,12.7,0.0),(3.3,3.75,15/16)):
                rim=copy.deepcopy(face)
                for v,uv in zip(rim['v'],rim['uv']):
                    v[1]=y0 if v[1]<8 else y1
                    uv[1]=v0+uv[1]/16
                fixed.append(rim)
    mesh['quads']=fixed


def generate():
    source=json.loads(REFERENCE.read_text('utf8'))
    mesh=copy.deepcopy(source['mesh'])
    square_emblems(mesh)
    write(A/f'core_meshes/{NAME}.json',mesh)
    write(A/f'models/block/{NAME}.json',source['block_model'])
    manifest=ROOT/'src/main/resources/guogaology/core_design_sources.json'
    sources=json.loads(manifest.read_text('utf8'))
    for entry in sources:
        if entry['id']==NAME:
            entry['revision_source']='tools/reference/astra-lv1.json; 2769de8 casing with square emblem faces and trimmed end plates'
    write(manifest,sources)
    grades=ROOT/'src/main/resources/guogaology/core_grades.json'
    inventory=json.loads(grades.read_text('utf8'))
    for entry in inventory:
        if entry['id']==NAME:
            entry.update(quads=len(mesh['quads']),dynamic_quads=sum(q.get('part',0)>0 for q in mesh['quads']),
                         motion=mesh.get('motion','still'),extended=mesh.get('extended',False))
    write(grades,inventory)
    import core_item_projection
    core_item_projection.mesh.cache_clear();core_item_projection.project.cache_clear()
    from generate_inventory_art import core_icon
    for grade in (1,2,3):
        suffix='' if grade==1 else f'_lv{grade}'
        core_icon(NAME,grade).save(A/f'textures/item/{NAME}{suffix}.png')
    # Only remove these two rejected-design textures once no current resource
    # uses them; leave all other families and retained materials alone.
    for name in ('astra_lead','astra_chip'):
        resource='guogaology:block/core_d/'+name
        if not any(resource in path.read_text('utf8') for path in A.rglob('*.json')):
            path=A/f'textures/block/core_d/{name}.png'
            if path.exists():path.unlink()
    print(f'ASTRA_CORE_OK quads={len(mesh["quads"])} icons=3 source=2769de8 square_emblems=6')


if __name__=='__main__':generate()
