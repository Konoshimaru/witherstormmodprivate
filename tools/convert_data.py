"""Converts the original 1.20.1 data (recipes, block/entity loot, tags) to the 1.21.1 format.
Run from the project root after unzipping reference/original-1.20.1-data.zip into reference/original-1.20.1/.
Only content already registered in the Java code is converted, so re-run it after adding blocks, items or entities."""
import json,glob,os,re
src='reference/original-1.20.1/data'; out='src/main/resources/data'
P=open('src/main/java/nonamecrackers2/witherstormmod/common/init/WitherStormModBlocks.java').read()
blocks=set(re.findall(r'BLOCKS\.register\("(\w+)"',P)); ITEMS=open('src/main/java/nonamecrackers2/witherstormmod/common/init/WitherStormModItems.java').read()
items=set(re.findall(r'register(?:SimpleItem)?\("(\w+)"',ITEMS))
have={'witherstormmod:'+b for b in blocks|items}
def ok(o):
    s=json.dumps(o)
    return all(i in have for i in re.findall(r'"(?:item|id|Name|name)": "(witherstormmod:[\w/]+)"',s))
def write(p,o):
    os.makedirs(os.path.dirname(p),exist_ok=True); json.dump(o,open(p,'w'),indent=2)
def tagfix(o):
    if isinstance(o,dict): return {k:tagfix(v) for k,v in o.items()}
    if isinstance(o,list): return [tagfix(v) for v in o]
    if isinstance(o,str): return o.replace('forge:','c:')
    return o
def silk(o):
    if isinstance(o,dict):
        if o.get('condition')=='minecraft:match_tool' and 'enchantments' in o.get('predicate',{}):
            o['predicate']={'predicates':{'minecraft:enchantments':[{'enchantments':e['enchantment'],'levels':e.get('levels',{})} for e in o['predicate']['enchantments']]}}
        for v in o.values(): silk(v)
    elif isinstance(o,list):
        for v in o: silk(v)
n={'recipe':0,'loot':0,'tag':0};left=[]
for f in glob.glob(src+'/**/*.json',recursive=True):
    r=os.path.relpath(f,src).split(os.sep); ns,kind=r[0],r[1]
    o=json.load(open(f))
    if kind=='recipes':
        t=o.get('type','').replace('minecraft:','')
        if t not in('crafting_shaped','crafting_shapeless','stonecutting','smelting','blasting','smoking','campfire_cooking') or not ok(o) or not o.get('result'): left.append(r[-1]);continue
        res=o['result']
        if isinstance(res,str): res={'id':res}
        elif 'item' in res: res['id']=res.pop('item')
        if t=='stonecutting': res['count']=o.pop('count',1)
        if res['id'].startswith('witherstormmod') and res['id'] not in have: left.append(r[-1]);continue
        o['result']=res; write(f'{out}/{ns}/recipe/'+'/'.join(r[2:]),tagfix(o));n['recipe']+=1
    elif kind=='loot_tables' and r[2]=='blocks' and ns=='witherstormmod':
        if r[-1][:-5] in blocks and ok(o): silk(o); write(f'{out}/{ns}/loot_table/blocks/{r[-1]}',o);n['loot']+=1
    elif kind=='tags' and r[2] in('blocks','items'):
        v=[x for x in o['values'] if not (isinstance(x,str) and x.startswith('witherstormmod:') and x not in have) and not (isinstance(x,str) and x.startswith('#witherstormmod'))]
        if v:
            o['values']=v; write(f'{out}/{"c" if ns=="forge" else ns}/tags/{r[2][:-1]}/'+'/'.join(r[3:]),tagfix(o));n['tag']+=1
print(n,len(left))
def loot(o):
    if isinstance(o,dict):
        if o.get('function')=='minecraft:looting_enchant': o.update(function='minecraft:enchanted_count_increase',enchantment='minecraft:looting')
        if o.get('condition')=='minecraft:random_chance_with_looting':
            c=o.pop('chance');m=o.pop('looting_multiplier')
            o.update(condition='minecraft:random_chance_with_enchanted_bonus',enchantment='minecraft:looting',unenchanted_chance=c,enchanted_chance={'type':'minecraft:linear','base':c+m,'per_level_above_first':m})
        for v in o.values(): loot(v)
    elif isinstance(o,list):
        for v in o: loot(v)
ENT=open('src/main/java/nonamecrackers2/witherstormmod/common/init/WitherStormModEntityTypes.java').read()
for n in re.findall(r'ENTITIES\.register\("(sickened_\w+)"',ENT):
    if not os.path.exists(f'{src}/witherstormmod/loot_tables/entities/{n}.json'): continue
    o=json.load(open(f'{src}/witherstormmod/loot_tables/entities/{n}.json')); loot(o); write(f'{out}/witherstormmod/loot_table/entities/{n}.json',o)

# Damage types keep the same format and folder name; copy them all (they are referenced by registry key from Java).
for f in glob.glob(src + '/witherstormmod/damage_type/*.json'):
    write(f'{out}/witherstormmod/damage_type/' + os.path.basename(f), json.load(open(f)))
