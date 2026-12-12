"""0.5.5 source-controlled raw materials, crystal mining, recipes and bilingual copy.

Textures and small vanilla models are deterministic and have no runtime geometry
generator. Run --check after historical generators to detect stale resources.
"""
from pathlib import Path
import argparse
import copy
import io
import json
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / 'src/main/resources'
A = RES / 'assets/guogaology'
D = RES / 'data/guogaology'
MATERIALS = {
    'matrix_sheet': ('矩阵薄片', 'Matrix Sheet'),
    'scg_node': ('SCG结点', 'SCG Junction'),
    'hydra_sprig': ('Hydra芽穗', 'Hydra Sprig'),
    'cloud_pearl': ('核爆晶块', 'Nuclear Blast Block'),
    'set_membrane': ('集合膜', 'Set Membrane'),
    'guogao_drop': ('馃槹', 'Guogao'),
}
REMOVED_MATERIALS = ('arrow_knot','laver_gel','dread_resin')
ORES = ('ordinal_crystal_ore', 'empty_crystal_ore', 'dread_crystal_ore')
REGIONAL = ('sequence_core', 'power_tower_core', 'hydra_bud', 'lho_trace',
            'laver_core', 'astra_critical_core', 'boundary_core', 'guogao_heart')
# Raw materials are ordinary Minecraft blocks, not a second set of jewels.
CUBES = frozenset(('scg_node','cloud_pearl','guogao_drop'))
TAG_VALUES = {
    'guogao_lamps': ['guogao_lantern'] + [f'{c}_guogao_lantern' for c in ('cyan','rose','lime','violet','scarlet')],
    'absence_fragments': ['fffz_trace','fos_trace'],
    'ordinal_branch_stones': ['epsilon_symbol','omega_symbol','great_omega_symbol','zeta_symbol','psi_symbol','phi_symbol'],
    'ordinal_flowers': ['epsilon_bloom','omega_bloom','great_omega_bloom','zeta_vine','psi_fern','phi_bloom'],
}
# Ring order: NW,N,NE,W,E,SW,S,SE. Opposite slots carry matching
# ingredients where their counts permit it; all four-of-a-kind occupy corners.
FIRST = {
    'sequence_core': ['ordinal_bricks','matrix_sheet','ordinal_bricks','ridge_lamina','ridge_lamina','ordinal_bricks','matrix_sheet','ordinal_bricks'],
    'power_tower_core': ['power_bricks','ordinal_bricks','power_bricks','ordinal_bricks','ordinal_bricks','power_bricks','ordinal_bricks','power_bricks'],
    'hydra_bud': ['#ordinal_branch_stones','hydra_sprig','#ordinal_branch_stones','#ordinal_flowers','#ordinal_flowers','#ordinal_branch_stones','hydra_sprig','#ordinal_branch_stones'],
    'lho_trace': ['absence_glass','stellar_stone','absence_glass','fffz_trace','fos_trace','absence_glass','stellar_stone','absence_glass'],
    'laver_core': ['laver_ribbon','iblp_marked','laver_ribbon','iblp_marked','iblp_marked','laver_ribbon','iblp_marked','laver_ribbon'],
    'astra_critical_core': ['compute_chip','cloud_pearl','compute_chip','nuke_mushroom','nuke_mushroom','compute_chip','nuke_mushroom','compute_chip'],
    'boundary_core': ['turing_tape','turing_endcap','turing_tape','set_membrane','set_membrane','turing_tape','turing_endcap','turing_tape'],
    'guogao_heart': ['fruit_cake_gel','guogao_drop','fruit_cake_gel','#fruit_guogao','#fruit_guogao','fruit_cake_gel','#fruit_guogao','fruit_cake_gel'],
}
POWER_SECOND = ['power_tower_core','scg_node','power_tower_core','tree_node_red','tree_node_green',
                'power_tower_core','tree_node_blue','power_tower_core']
NEW_COPY = {
    'block.guogaology.ordinal_crystal_ore': ('序数晶矿', 'Ordinal Crystal Ore'),
    'block.guogaology.empty_crystal_ore': ('空境序数晶矿', 'Voidglass Ordinal Crystal Ore'),
    'block.guogaology.dread_crystal_ore': ('冥岩序数晶矿', 'Understone Ordinal Crystal Ore'),
    'block.guogaology.turing_endcap': ('图灵终符', 'Turing Terminus'),
    'block.guogaology.guogao_lamp_shaper': ('果糕灯塑形台', 'Guogao Lamp Shaper'),
    'lamp.guogaology.input_hint': ('放入同色果糕灯，选择形态', 'Insert a Guogao lamp and choose its shape'),
    'lamp.guogaology.emotion': ('表情：%s', 'Face: %s'),
    'lamp.guogaology.full': ('完整 1×1×1', 'Full 1×1×1'),
    'lamp.guogaology.tile': ('3×3×3 分块：%s', '3×3×3 part: %s'),
    'lamp.guogaology.previous': ('上一页', 'Previous'),
    'lamp.guogaology.next': ('下一页', 'Next'),
    'mining.guogaology.enchantment_socket_conflict': ('附魔与镶嵌不能共存', 'Enchantments and sockets cannot coexist'),
    'mining.guogaology.enchanted_no_sockets': ('已附魔：去除附魔后可镶嵌', 'Enchanted: remove enchantments before socketing'),
    'mining.guogaology.socketed_no_enchantments': ('已镶嵌：拆空后可附魔', 'Socketed: remove all contents before enchanting'),
    'mining.guogaology.install.enchanted': ('已附魔的装备无法镶嵌', 'Enchanted equipment cannot accept sockets'),
}


def read(path):
    return json.loads(path.read_text(encoding='utf8'))


def self_loot(name):
    return {'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':'guogaology:'+name}],
                                            'conditions':[{'condition':'minecraft:survives_explosion'}]}]}


def gel_entity_loot(entity, count):
    """Ordinary guaranteed gel drops plus vanilla Looting's uniform 0..1 bonus."""
    return {'type':'minecraft:entity','pools':[{'rolls':1,'entries':[{
        'type':'minecraft:item','name':'guogaology:fruit_cake_gel','functions':[
            {'function':'minecraft:set_count','count':count},
            {'function':'minecraft:enchanted_count_increase','enchantment':'minecraft:looting',
             'count':{'type':'minecraft:uniform','min':0.0,'max':1.0}}]}]}],
        'random_sequence':'guogaology:'+entity}


def ore_loot(name):
    return {'type':'minecraft:block','pools':[{'rolls':1,'entries':[{
        'type':'minecraft:alternatives','children':[
            {'type':'minecraft:item','name':'guogaology:'+name,'conditions':[{
                'condition':'minecraft:match_tool','predicate':{'predicates':{'minecraft:enchantments':[
                    {'enchantments':'minecraft:silk_touch','levels':{'min':1}}]}}}]},
            {'type':'minecraft:item','name':'guogaology:ordinal_shard','functions':[
                {'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':4,'max':6}},
                {'function':'minecraft:apply_bonus','enchantment':'minecraft:fortune','formula':'minecraft:ore_drops'},
                {'function':'minecraft:explosion_decay'}]}]}]}]}


def collectible_laver_loot(value):
    """Preserve Alice's ribbon probabilities, but also let ordinary shears collect leaves.

    Accepts either the original26.3 or shared legacy loot schema, before the
    existing per-version converter. Explicit enchantments remain in the recipe
    ecosystem, but the first Laver core never requires an existing core.
    """
    value = copy.deepcopy(value)
    first = value['pools'][0]['entries'][0]['children'][0]
    if first.get('conditions'):
        original = first['conditions'][0]
        if original.get('condition') == 'minecraft:any_of':
            return value
        first['conditions'] = [{'condition':'minecraft:any_of','terms':[original,
            {'condition':'minecraft:match_tool','predicate':{'items':'minecraft:shears'}}]}]
    elif first.get('condition'):
        original = first['condition']
        if original.get('type') == 'minecraft:any_of':
            return value
        first['condition'] = {'type':'minecraft:any_of','terms':[original,
            {'type':'minecraft:match_tool','predicate':{'items':'minecraft:shears'}}]}
    else:
        raise ValueError('Review the Laver source loot schema before regenerating')
    return value


def ingredient(name):
    return {'tag':'guogaology:'+name[1:]} if name.startswith('#') else {'item':'guogaology:'+name}


def shapeless(materials, result, count=1):
    return {'type':'minecraft:crafting_shapeless','category':'misc',
            'ingredients':[ingredient(n) for n in materials],'result':{'id':'guogaology:'+result,'count':count}}


def centered(materials, center, result):
    """Eight perimeter slots and one fixed center, using native shaped recipes."""
    assert len(materials)==8
    symbols={};key={'S':ingredient(center)};ring=[]
    for name in materials:
        if name not in symbols:
            symbol='ABCDEFGH'[len(symbols)];symbols[name]=symbol;key[symbol]=ingredient(name)
        ring.append(symbols[name])
    return {'type':'minecraft:crafting_shaped','category':'misc',
            'pattern':[''.join(ring[:3]),ring[3]+'S'+ring[4],''.join(ring[5:])],
            'key':key,'result':{'id':'guogaology:'+result,'count':1}}


def generated_files():
    out={}
    def put(path,value):out[path]=value

    # Other models are maintained separately, including generate_enhancement_art.py.
    # Keep acquisition data independent so regeneration never replaces them.
    from set_membrane_art import membrane_model, membrane_texture
    from guogao_block_art import guogao_cube_model, guogao_face_texture
    for name, model, texture in (
        ('set_membrane', membrane_model, membrane_texture),
        ('guogao_drop', guogao_cube_model, guogao_face_texture),
    ):
        put(A/f'models/block/{name}.json', model())
        put(A/f'textures/block/{name}.png', texture())
    for name in MATERIALS:
        put(A/f'blockstates/{name}.json',{'variants':{'':{'model':'guogaology:block/'+name}}})
        if name=='hydra_sprig':
            put(A/f'blockstates/{name}.json',{'variants':{
                'hanging=false':{'model':'guogaology:block/hydra_sprig'},
                'hanging=true':{'model':'guogaology:block/hydra_sprig','x':180}}})
        put(A/f'models/item/{name}.json',{'parent':'guogaology:block/'+name})
        put(D/f'loot_table/blocks/{name}.json',self_loot(name))
    for name in (*ORES,'turing_endcap'):
        put(A/f'blockstates/{name}.json',{'variants':{'':{'model':'guogaology:block/'+name}}})
        put(A/f'models/block/{name}.json',{'parent':'minecraft:block/cube_all','textures':{'all':'guogaology:block/'+name}})
        put(A/f'models/item/{name}.json',{'parent':'guogaology:block/'+name})
        put(D/f'loot_table/blocks/{name}.json',ore_loot(name) if name in ORES else self_loot(name))
    put(D/'loot_table/blocks/ordinal_crystal.json',self_loot('ordinal_crystal'))
    for entity,count in (('fruit_cake_slime',2),('fruit_slime',1)):
        put(D/f'loot_table/entities/{entity}.json',gel_entity_loot(entity,count))
    path=D/'loot_table/blocks/giant_laver.json'
    put(path,collectible_laver_loot(read(path)))
    for name,values in TAG_VALUES.items():
        put(D/f'tags/item/{name}.json',{'replace':False,'values':['guogaology:'+n for n in values]})
    recipes={}
    for core,materials in FIRST.items():
        assert len(materials)==8
        recipes[core]=centered(materials,'ordinal_crystal',core)
        for grade in (2,3):
            source=core+('' if grade==2 else '_lv2')
            ring=POWER_SECOND if core=='power_tower_core' and grade==2 else [source]*8
            recipes[f'{core}_lv{grade}']=centered(ring,'epsilon_block' if grade==2 else 'gamma_block',f'{core}_lv{grade}')
    recipes['stellar_stone_block']={'type':'minecraft:crafting_shaped','category':'misc',
        'pattern':['MMM','MMM','MMM'],'key':{'M':ingredient('stellar_stone')},
        'result':{'id':'guogaology:stellar_stone_block','count':1}}
    recipes['ordinal_crystal']=shapeless(['ordinal_shard']*4,'ordinal_crystal')
    recipes['ordinal_shards_from_crystal']=shapeless(['ordinal_crystal'],'ordinal_shard',4)
    for stage in (2,3,4):
        source='ordinal_crystal'+('' if stage==2 else f'_lv{stage-1}')
        recipes[f'ordinal_crystal_lv{stage}']=shapeless([source]*9,f'ordinal_crystal_lv{stage}')
        recipes[f'ordinal_crystal_lv{stage}_unpack']=shapeless([f'ordinal_crystal_lv{stage}'],source,9)
    recipes['guogao_lamp_shaper']={'type':'minecraft:crafting_shaped','category':'misc','pattern':[' L ','QQQ','CIC'],
        'key':{'L':{'tag':'guogaology:guogao_lamps'},'Q':{'item':'minecraft:quartz'},'C':{'item':'minecraft:copper_ingot'},'I':{'item':'minecraft:iron_ingot'}},
        'result':{'id':'guogaology:guogao_lamp_shaper','count':1}}
    recipes['turing_endcap']={'type':'minecraft:crafting_shaped','category':'misc','pattern':[' P ','PSP',' P '],
        'key':{'P':{'item':'guogaology:proof_stone'},'S':{'tag':'minecraft:stone_crafting_materials'}},
        'result':{'id':'guogaology:turing_endcap','count':4}}
    for name,value in recipes.items():
        put(D/f'recipe/{name}.json',value)
        materials=set()
        for ing in (*value.get('ingredients',[]),*value.get('key',{}).values()):
            materials.add(ing.get('item','#'+ing['tag']) if 'tag' in ing else ing['item'])
        criteria={f'ingredient_{i}':{'trigger':'minecraft:inventory_changed','conditions':{'items':[{'items':v}]}}
                  for i,v in enumerate(sorted(materials))}
        criteria['has_recipe']={'trigger':'minecraft:recipe_unlocked','conditions':{'recipe':'guogaology:'+name}}
        put(D/f'advancement/recipes/{name}.json',{'parent':'minecraft:recipes/root','criteria':criteria,
             'requirements':[list(criteria)],'rewards':{'recipes':['guogaology:'+name]}})
    balance=read(RES/'guogaology/block_balance.json')
    for name in REMOVED_MATERIALS:balance.pop(name,None)
    for name in (*MATERIALS,*ORES,'turing_endcap'):
        balance[name]={'hardness':3 if name in ORES else 0.8,'resistance':3 if name in ORES else 1.5,
            'tool':'pickaxe','tier':0,'light':15 if name=='guogao_drop' else 1 if name=='cloud_pearl' else 0,
            'drop':'4～6晶屑；时运增产；精准采集矿石' if name in ORES else 'self',
            'use':'序数晶体的采矿来源；徒手可采集，镐加速' if name in ORES else '本群系晶核的自然原料；徒手／任意工具完整采集，镐加速',
            'friction':0.6,'collision':'完整方块' if name in ORES or name in CUBES or name=='turing_endcap' else '自然材料形状',
            'renewable':'采集／合成' if name=='turing_endcap' else '自然生成'}
    for name in ('tree_node_red','tree_node_green','tree_node_blue'):
        balance[name].update(hardness=1.5,tool='pickaxe',tier=0,use='TREE三色普通节点原料；任意工具完整采集，镐加速')
    balance['ordinal_crystal'].update(drop='self',use='徒手／任意工具完整采集，镐加速；4晶屑可合成或反向拆解；稳定周围两圈LHO材料')
    for core in REGIONAL:
        for grade in (1,2,3):
            name=core+('' if grade==1 else f'_lv{grade}')
            balance[name]['use']='群系材料合成；巨构仅有少量一阶陈列，任意工具完整采集，镐加速'
    # Final harvest policy supersedes historical hardness-only descriptions.
    from generate_core_harvest import profile_updates
    balance=profile_updates(balance)
    put(RES/'guogaology/block_balance.json',balance)
    new_ids={'guogaology:'+n for n in (*MATERIALS,*ORES,'turing_endcap')}
    for path in (RES/'data/minecraft/tags/block').rglob('*.json'):
        name=path.relative_to(RES/'data/minecraft/tags/block').with_suffix('').as_posix()
        if not name.startswith(('mineable/','needs_','incorrect_for_')):continue
        data=read(path)
        data['values']=[v for v in data['values'] if (v if isinstance(v,str) else v.get('id')) not in {'guogaology:'+n for n in REMOVED_MATERIALS}]
        if name=='mineable/pickaxe':data['values']=list(dict.fromkeys(data['values']+sorted(new_ids)))
        else:data['values']=[v for v in data['values'] if (v if isinstance(v,str) else v.get('id')) not in new_ids]
        put(path,data)
    catalog=read(ROOT/'tools/copy_catalog.json')
    for locale,index in (('zh_cn',0),('en_us',1)):
        values=catalog['translations'][locale]
        for name in REMOVED_MATERIALS:values.pop('block.guogaology.'+name,None)
        for name,pair in MATERIALS.items():values['block.guogaology.'+name]=pair[index]
        for key,pair in NEW_COPY.items():values[key]=pair[index]
        for root,pair in {'sequence_core':('矩阵晶核','Matrix Core'),'lho_trace':('空无晶核','Absence Core'),'astra_critical_core':('核爆之心','Heart of Nuclear Awe')}.items():
            for grade in (1,2,3):values['block.guogaology.'+root+('' if grade==1 else f'_lv{grade}')]=pair[index]+f' · Lv{grade}'
        data=read(A/f'lang/{locale}.json');data.update(values)
        for name in REMOVED_MATERIALS:data.pop('block.guogaology.'+name,None)
        put(A/f'lang/{locale}.json',data)
    put(ROOT/'tools/copy_catalog.json',catalog)
    return out


def generate(check=False):
    changed=[]
    obsolete=[path for name in REMOVED_MATERIALS for path in (
        A/f'blockstates/{name}.json',A/f'models/block/{name}.json',A/f'models/item/{name}.json',
        A/f'textures/block/{name}.png',D/f'loot_table/blocks/{name}.json')]
    obsolete += [A/f'textures/block/{name}.png' for name in ('cloud_pearl_cloud','cloud_pearl_root','guogao_drop_top','guogao_drop_bottom')]
    obsolete += [D/f'tags/item/{name}.json' for name in ('ancient_notation_materials','numbered_lamps','graham_materials')]
    for path in obsolete:
        if path.exists():
            changed.append('remove '+str(path.relative_to(ROOT)))
            if not check:path.unlink()
    for path,value in generated_files().items():
        if isinstance(value,Image.Image):
            buffer=io.BytesIO();value.save(buffer,format='PNG');expected=buffer.getvalue()
        else:
            if path.exists() and read(path)==value:continue
            expected=(json.dumps(value,ensure_ascii=False,indent=2)+'\n').encode('utf8')
        if path.exists() and path.read_bytes()==expected:continue
        changed.append(str(path.relative_to(ROOT)))
        if not check:path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(expected)
    print(f'CORE_RESOURCES_055_OK changed={len(changed)} check={check}')
    if check and changed:raise SystemExit('\n'.join(changed))
    return changed


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--check',action='store_true')
    generate(parser.parse_args().check)
