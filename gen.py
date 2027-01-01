"""Генератор контента: мобы, модели, текстуры, данжи, JSON. Запуск: python3 tools/gen.py"""
import os, json, gzip, struct, random, math
from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..')
ID = 'bossrush'
RES = f'{ROOT}/src/main/resources'
A, D = f'{RES}/assets/{ID}', f'{RES}/data/{ID}'
JAVA = f'{ROOT}/src/main/java/com/example/bossrush'

def put(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', encoding='utf-8') as f:
        f.write(obj if isinstance(obj, str) else json.dumps(obj, ensure_ascii=False, indent=2))

def C(h): return tuple(int(h[i:i+2], 16) for i in (0, 2, 4))

# ---------------- геометрия моделей (y вниз, земля = 24, перёд = -z) ----------------
def P(name, pivot, *boxes, rot=(0,0,0)):
    return dict(name=name, pivot=pivot, boxes=list(boxes), rot=rot)
def B(x,y,z,w,h,d,mat='skin'): return (x,y,z,w,h,d,mat)

def humanoid(bw=8, limb=4, legh=12):
    top = 24 - legh - 12
    return [
        P('head', (0,top,0), B(-4,-8,-4,8,8,8,'face')),
        P('body', (0,top,0), B(-bw/2,0,-2,bw,12,4,'armor')),
        P('arm_r', (-bw/2,top+2,0), B(-limb,-2,-limb/2,limb,13,limb)),
        P('arm_l', (bw/2,top+2,0), B(0,-2,-limb/2,limb,13,limb)),
        P('leg_r', (-2,24-legh,0), B(-2,0,-2,4,legh,4,'dark')),
        P('leg_l', (2,24-legh,0), B(-2,0,-2,4,legh,4,'dark')),
    ]

def beast():
    return [
        P('body', (0,13,0), B(-5,-4,-8,10,9,16,'skin'), B(-2,-6,-6,4,2,11,'dark')),
        P('head', (0,11,-8), B(-4,-4,-7,8,8,7,'face'), B(-5,1,-8,2,2,4,'accent'), B(3,1,-8,2,2,4,'accent'),
          B(-4,-6,-3,2,2,2,'dark'), B(2,-6,-3,2,2,2,'dark')),
        P('leg_r', (-3,17,-5), B(-2,0,-2,4,7,4,'dark')), P('leg_l', (3,17,-5), B(-2,0,-2,4,7,4,'dark')),
        P('leg_br', (-3,17,6), B(-2,0,-2,4,7,4,'dark')), P('leg_bl', (3,17,6), B(-2,0,-2,4,7,4,'dark')),
        P('tail', (0,10,8), B(-1,-1,0,2,2,9,'accent'), rot=(0.4,0,0)),
    ]

def crawler():
    parts = [P('body', (0,17,3), B(-6,-5,-4,12,9,12,'skin'), B(-2,-7,-1,4,2,6,'accent')),
             P('head', (0,18,-1), B(-4,-3,-7,8,7,7,'face'), B(-3,3,-8,2,3,2,'accent'), B(1,3,-8,2,3,2,'accent'))]
    for i,z in enumerate((-1,2,5)):
        parts.append(P(f'leg_r{i}', (-5,18,z), B(-10,-1,-1,11,2,2,'dark'), rot=(0,(i-1)*0.5,-0.55)))
        parts.append(P(f'leg_l{i}', (5,18,z), B(-1,-1,-1,11,2,2,'dark'), rot=(0,-(i-1)*0.5,0.55)))
    return parts

def wisp():
    return [
        P('head', (0,6,0), B(-4,-8,-4,8,8,8,'face')),
        P('body', (0,6,0), B(-4,0,-2,8,8,4,'armor'), B(-3,8,-1.5,6,5,3,'skin'), B(-1,13,-1,2,4,2,'accent')),
        P('arm_r', (-5,8,0), B(-3,-2,-1.5,3,11,3)), P('arm_l', (5,8,0), B(0,-2,-1.5,3,11,3)),
        P('float_a', (0,8,0), B(-11,-2,-1,2,6,2,'accent')), P('float_b', (0,8,0), B(9,-2,-1,2,6,2,'accent')),
        P('float_c', (0,8,0), B(-1,-2,8,2,6,2,'accent')),
    ]

def add(parts, name, *boxes):
    for p in parts:
        if p['name'] == name: p['boxes'] += boxes

def extras(parts, kind):
    top = next(p for p in parts if p['name']=='body')['pivot'][1]
    if kind == 'horns':
        add(parts,'head', B(-7,-8,-1,3,2,2,'accent'), B(4,-8,-1,3,2,2,'accent'), B(-7,-12,-1,2,4,2,'accent'), B(5,-12,-1,2,4,2,'accent'))
    if kind == 'crown':
        add(parts,'head', B(-4.5,-10,-4.5,9,2,9,'gold'), B(-4.5,-13,-4.5,2,3,2,'gold'), B(2.5,-13,-4.5,2,3,2,'gold'),
            B(-1,-14,-4.5,2,4,2,'accent'), B(-4.5,-13,2.5,2,3,2,'gold'), B(2.5,-13,2.5,2,3,2,'gold'))
    if kind == 'shoulders':
        add(parts,'arm_r', B(-6,-5,-3.5,7,5,7,'accent')); add(parts,'arm_l', B(-1,-5,-3.5,7,5,7,'accent'))
    if kind == 'wings':
        for s,n in ((-1,'wing_r'),(1,'wing_l')):
            x = -14 if s<0 else 0
            parts.append(P(n, (s*3,top+2,3), B(x,-6,0,14,3,1,'accent'), B(x if s>0 else x+2,-3,0,12,10,1,'armor'), rot=(0,-s*0.35,0)))
    if kind == 'robe': add(parts,'body', B(-5,10,-3,10,11,6,'armor'))
    if kind == 'fins':
        add(parts,'head', B(-1,-12,-3,2,4,7,'accent')); add(parts,'body', B(-1,1,2,2,9,3,'accent'))
    if kind == 'antlers':
        add(parts,'head', B(-9,-11,-1,6,2,2,'dark'), B(3,-11,-1,6,2,2,'dark'), B(-9,-15,-1,2,4,2,'dark'),
            B(7,-15,-1,2,4,2,'dark'), B(-6,-14,-1,2,3,2,'accent'), B(4,-14,-1,2,3,2,'accent'))

# id, ru, en, тип, базовый цвет, броня, акцент, глаза, биомы, hp, урон, эффект, extras
MOBS = [
 ('forest_lurker','Лесной скрытень','Forest Lurker','humanoid','4f6b2f','5a4326','9cc24a','eaff5c',['forest','birch_forest','dark_forest','flower_forest'],30,4,'POISON',['antlers']),
 ('sand_stalker','Песчаный охотник','Sand Stalker','humanoid','d2b072','8a6a3c','2fa7a0','35f0ff',['desert'],28,5,'WEAKNESS',['horns']),
 ('frost_wraith','Ледяной призрак','Frost Wraith','wisp','a8d8f0','4d7ea8','e8fbff','ffffff',['snowy_plains','snowy_taiga','ice_spikes','grove','snowy_slopes'],26,4,'MOVEMENT_SLOWDOWN',[]),
 ('swamp_shambler','Болотный топляк','Swamp Shambler','humanoid','5d7258','36422e','8f7a2c','d6ff3d',['swamp','mangrove_swamp'],34,4,'HUNGER',['fins']),
 ('jungle_prowler','Джунглевый хищник','Jungle Prowler','beast','c77f2a','4a2f14','2e8b3a','7dff4a',['jungle','sparse_jungle','bamboo_jungle'],30,6,'POISON',[]),
 ('mountain_golem','Горный голем','Mountain Golem','humanoid','8a8d91','5c5f66','59d0c8','8ffff4',['stony_peaks','jagged_peaks','frozen_peaks','windswept_hills','meadow'],44,6,'MOVEMENT_SLOWDOWN',['shoulders']),
 ('plains_tusker','Степной клыкач','Plains Tusker','beast','8b5a3c','4e2f20','efe6cc','ff5a36',['plains','sunflower_plains','savanna'],32,5,'',[]),
 ('cave_crawler','Пещерный ползун','Cave Crawler','crawler','4a3f55','2a2433','b35ce0','ff3df0',['dripstone_caves','lush_caves','plains','forest','taiga'],24,4,'BLINDNESS',[]),
 ('tide_drowner','Приливный глубинник','Tide Drowner','humanoid','2f7f7a','1e4d5c','ff8a65','ffe14d',['beach','stony_shore','snowy_beach'],30,5,'DIG_SLOWDOWN',['fins']),
 ('ember_imp','Угольный бес','Ember Imp','wisp','b23a1e','3a1c16','ffb02e','ffe66b',['badlands','eroded_badlands','wooded_badlands','savanna_plateau'],26,5,'WITHER',['horns']),
]
BOSSES = [
 ('grove_king','Король чащи','Grove King','humanoid','6b4a2b','2f5d2a','8fd14f','c6ff4a',['forest','birch_forest','dark_forest','taiga'],200,8,'POISON',['antlers','shoulders','wings']),
 ('sand_pharaoh','Фараон песков','Sand Pharaoh','humanoid','c9a66b','1f4e8c','e8c23a','3df5ff',['desert','savanna'],220,9,'WEAKNESS',['crown','shoulders','robe']),
 ('frost_queen','Ледяная королева','Frost Queen','humanoid','cfeaff','3a6ea5','9ff3ff','ffffff',['snowy_plains','snowy_taiga','ice_spikes'],210,8,'MOVEMENT_SLOWDOWN',['crown','robe','wings']),
 ('mire_lord','Владыка топей','Mire Lord','humanoid','58704a','3b2b45','a6d63a','e5ff3d',['swamp','mangrove_swamp'],230,9,'HUNGER',['horns','fins','robe','shoulders']),
 ('stone_titan','Каменный титан','Stone Titan','humanoid','7d8087','4a4d55','4fe0d0','7ffff2',['meadow','windswept_hills','plains','stony_peaks'],280,11,'MOVEMENT_SLOWDOWN',['shoulders','horns']),
 ('inferno_overlord','Повелитель пекла','Inferno Overlord','humanoid','7a1f16','1c1214','ff8c1a','fff04a',['badlands','eroded_badlands','wooded_badlands','savanna_plateau'],260,11,'WITHER',['horns','wings','shoulders']),
]

def build_parts(m):
    kind = m[3]
    golem = 'golem' in m[0] or 'titan' in m[0]
    parts = {'humanoid':lambda: humanoid(12,5,11) if golem else humanoid(), 'beast':beast,'crawler':crawler,'wisp':wisp}[kind]()
    for e in m[12]: extras(parts, e)
    return parts

# ---------------- UV-упаковка и рисование ----------------
def pack(parts, W=128):
    boxes = [(pi,bi,b) for pi,p in enumerate(parts) for bi,b in enumerate(p['boxes'])]
    boxes.sort(key=lambda t: -(t[2][5]+t[2][4]))
    uv, x, y, row = {}, 0, 0, 0
    for pi,bi,(_,_,_,w,h,d,_) in boxes:
        fw, fh = int(2*(w+d)), int(d+h)
        if x+fw > W: x, y, row = 0, y+row+1, 0
        uv[pi,bi] = (x,y); x += fw+1; row = max(row,fh)
    H = 64
    while H < y+row: H *= 2
    return uv, W, H

def noise(seed):
    r = random.Random(seed)
    g = [[r.random() for _ in range(40)] for _ in range(40)]
    def n(x,y):
        xi,yi = int(x)%39, int(y)%39; fx,fy = x%1, y%1
        a = g[yi][xi]*(1-fx)+g[yi][xi+1]*fx; b = g[yi+1][xi]*(1-fx)+g[yi+1][xi+1]*fx
        return a*(1-fy)+b*fy
    return n

def shade(c, f): return tuple(max(0,min(255,int(v*f))) for v in c)+(255,)

def paint(m, parts, uv, W, H):
    name = m[0]; skin, armor, acc, eye = map(C,(m[4],m[5],m[6],m[7]))
    mats = dict(skin=skin, face=skin, armor=armor, accent=acc, gold=C('e9bd3c'), dark=tuple(int(v*0.65) for v in skin))
    img, glow = Image.new('RGBA',(W,H)), Image.new('RGBA',(W,H))
    n = noise(name); r = random.Random(name+'d')
    for pi,p in enumerate(parts):
        for bi,(_,_,_,w,h,d,mat) in enumerate(p['boxes']):
            u,v = uv[pi,bi]; w,h,d = int(w),int(h),int(d)
            faces = dict(top=(u+d,v,w,d,1.18), bottom=(u+d+w,v,w,d,0.6), right=(u,v+d,d,h,0.82),
                         front=(u+d,v+d,w,h,1.0), left=(u+d+w,v+d,d,h,0.82), back=(u+2*d+w,v+d,w,h,0.72))
            for face,(fx,fy,fw,fh,light) in faces.items():
                base = mats[mat]
                for j in range(fh):
                    for i in range(fw):
                        f = light * (0.82 + 0.3*n((fx+i)/3.0,(fy+j)/3.0)) * r.uniform(0.94,1.06)
                        if face not in ('top','bottom'): f *= 1.1 - 0.25*j/max(1,fh-1)
                        if i in (0,fw-1) or j in (0,fh-1): f *= 0.84
                        if mat=='armor' and (j%4==3): f *= 0.72
                        if mat=='gold' and (i+j)%5==0: f *= 1.25
                        if mat=='accent' and (i-j)%4==0: f *= 1.18
                        img.putpixel((fx+i,fy+j), shade(base,f))
                def dot(i,j,col,g=False):
                    if 0<=i<fw and 0<=j<fh:
                        img.putpixel((fx+i,fy+j), col+(255,))
                        if g: glow.putpixel((fx+i,fy+j), col+(255,))
                if mat=='face' and face=='front':
                    ey = fh//2 - 1
                    for s in (1, fw-3):
                        for i in (0,1):
                            dot(s+i, ey-1, tuple(v//4 for v in base))
                            dot(s+i, ey, eye, True)
                        dot(s+(1 if s==1 else 0), ey+1, shade(eye,0.55)[:3], True)
                    for i in range(2, fw-2):
                        dot(i, fh-2, (25,12,14))
                        if i%2==0: dot(i, fh-2, (235,232,215))
                # руны на броне (светятся)
                if mat=='armor' and face=='front' and w>=8 and h>=8:
                    cx, cy = fw//2, min(5,fh//2)
                    for di,dj in ((0,-2),(-1,-1),(1,-1),(-2,0),(0,0),(2,0),(-1,1),(1,1),(0,2)):
                        dot(cx+di-(1 if fw%2==0 else 0), cy+dj, eye, True)
                # трещины у големов
                if ('golem' in name or 'titan' in name or 'inferno' in name) and face in ('front','back') and mat in ('skin','dark') and fw>=4:
                    x = r.randrange(fw)
                    for j in range(fh):
                        x = max(0,min(fw-1,x+r.choice((-1,0,1)))); dot(x,j,eye,True)
    os.makedirs(f'{A}/textures/entity', exist_ok=True)
    img.save(f'{A}/textures/entity/{name}.png'); glow.save(f'{A}/textures/entity/{name}_glow.png')
    return img

def preview(m, parts, uv, img):
    S = 6; out = Image.new('RGBA',(48*S,56*S),(24,26,34,255)); faces=[]
    for pi,p in enumerate(parts):
        for bi,(x,y,z,w,h,d,_) in enumerate(p['boxes']):
            u,v = uv[pi,bi]; px,py,pz = p['pivot']
            crop = img.crop((int(u+d),int(v+d),int(u+d+w),int(v+d+h))).resize((int(w*S),int(h*S)), Image.NEAREST)
            rz = p['rot'][2]
            ox, oy = int((24+px+x)*S), int((30+py+y)*S)
            if rz:
                big = Image.new('RGBA',(48*S,56*S)); big.paste(crop,(ox,oy))
                crop = big.rotate(-math.degrees(rz), center=((24+px)*S,(30+py)*S)); ox=oy=0
            faces.append((pz+z, crop, ox, oy))
    for _,c,ox,oy in sorted(faces, key=lambda t:-t[0]):
        layer = Image.new('RGBA', out.size); layer.paste(c,(ox,oy)); out.alpha_composite(layer)
    return out

def jf(v): return f'{float(v)}F'

# ---------------- генерация моделей, спецификаций, JSON ----------------
models, specs, previews = [], [], []
for m in MOBS+BOSSES:
    name = m[0]; boss = m in BOSSES
    parts = build_parts(m); uv,W,H = pack(parts)
    img = paint(m, parts, uv, W, H); previews.append(preview(m, parts, uv, img))
    code = [f'    private static LayerDefinition {name}() {{',
            '        MeshDefinition mesh = new MeshDefinition();', '        PartDefinition root = mesh.getRoot();']
    for pi,p in enumerate(parts):
        cubes = ''.join(f'.texOffs({uv[pi,bi][0]}, {uv[pi,bi][1]}).addBox({",".join(jf(v) for v in b[:6])})' for bi,b in enumerate(p['boxes']))
        pose = ','.join(jf(v) for v in (*p['pivot'], *p['rot']))
        code.append(f'        root.addOrReplaceChild("{p["name"]}", CubeListBuilder.create(){cubes}, PartPose.offsetAndRotation({pose}));')
    code += [f'        return LayerDefinition.create(mesh, {W}, {H});','    }']
    models.append((name, '\n'.join(code), [p['name'] for p in parts]))

    big = 'titan' in name
    scale = (1.9 if big else 1.6) if boss else (1.15 if 'golem' in name else 0.75 if 'imp' in name else 1.0)
    wid, hei = {'beast':(1.0,1.0),'crawler':(1.1,0.7),'wisp':(0.7,1.7),'humanoid':(0.7,1.95)}[m[3]]
    specs.append(f'        new Spec("{name}", {str(boss).lower()}, {jf(scale)}, {jf(round(wid*scale,2))}, {jf(round(hei*scale,2))}, {m[9]}, {m[10]}, "{m[11]}", 0x{m[4]}, 0x{m[6]})')

    if not boss:
        put(f'{D}/forge/biome_modifier/spawn_{name}.json', {"type":"forge:add_spawns","biomes":[f"minecraft:{b}" for b in m[8]],
            "spawners":{"type":f"{ID}:{name}","weight":25 if name=='cave_crawler' else 40,"minCount":1,"maxCount":2}})

put(f'{JAVA}/Spec.java', f'''package com.example.bossrush;

/** Сгенерировано tools/gen.py */
public record Spec(String id, boolean boss, float scale, float width, float height, int health, int damage,
                   String effect, int color1, int color2) {{
    public static final Spec[] ALL = {{
{(","+chr(10)).join(specs)}
    }};
}}
''')
cases = '\n'.join(f'            case "{n}" -> {n}();' for n,_,_ in models)
names = '\n'.join(f'            case "{n}" -> new String[]{{{", ".join(chr(34)+x+chr(34) for x in p)}}};' for n,_,p in models)
put(f'{JAVA}/client/ModModels.java', f'''package com.example.bossrush.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Сгенерировано tools/gen.py: геометрия совпадает с развёрткой текстур. */
public final class ModModels {{
    public static LayerDefinition create(String id) {{
        return switch (id) {{
{cases}
            default -> throw new IllegalArgumentException(id);
        }};
    }}
    public static String[] parts(String id) {{
        return switch (id) {{
{names}
            default -> new String[0];
        }};
    }}
{chr(10).join(c for _,c,_ in models)}
}}
''')

# ---------------- NBT ----------------
class I(int): pass
class By(int): pass
class Db(float): pass
def tid(v):
    return {By:1,I:3,Db:6,str:8,list:9,dict:10}[type(v)]
def enc(v):
    t = type(v)
    if t is By: return struct.pack('>b',v)
    if t is I: return struct.pack('>i',v)
    if t is Db: return struct.pack('>d',v)
    if t is str: b=v.encode(); return struct.pack('>H',len(b))+b
    if t is list: return struct.pack('>bi', tid(v[0]) if v else 0, len(v))+b''.join(map(enc,v))
    return b''.join(struct.pack('>b',tid(x))+enc(k)+enc(x) for k,x in v.items())+b'\0'

# ---------------- данжи ----------------
S, HGT = 25, 16
def dungeon(did, boss, guard, floor, wall, trim, light, pillar, style):
    blocks = {}
    def st(x,y,z,name,nbt=None,**props): blocks[x,y,z] = (name, tuple(sorted(props.items())), nbt)
    r = random.Random(did); c = S//2
    for x in range(S):
        for z in range(S):
            for y in range(HGT): st(x,y,z,'minecraft:air')
            st(x,0,z, floor if (x+z)%7 else trim)
            edge = x in (0,S-1) or z in (0,S-1)
            if edge:
                gate = abs(x-c)<=2 and z==0
                for y in range(1,7):
                    if not (gate and y<=4): st(x,y,z, trim if y in (1,6) or r.random()<0.12 else wall)
                if (x+z)%2==0: st(x,7,z,wall)
    # угловые башни
    for bx in (0,S-5):
        for bz in (0,S-5):
            for x in range(bx,bx+5):
                for z in range(bz,bz+5):
                    side = x in (bx,bx+4) or z in (bz,bz+4)
                    for y in range(1,11):
                        door = (x==bx+2 or z==bz+2) and y<=3 and abs(x-c)<abs(bx+2-c)+ (0 if x!=bx+2 else 1) and abs(z-c)<=abs(bz+2-c)
                        if side and not door: st(x,y,z, trim if y%5==0 else wall)
                    st(x,11,z,trim)
                    if side and (x+z)%2==0: st(x,12,z,wall)
            st(bx+2,1,bz+2,'minecraft:chest', {"id":"minecraft:chest","LootTable":f"{ID}:chests/dungeon"}, facing='north')
            st(bx+2,10,bz+2,light)
    # дорожка, колонны, арена
    for z in range(0,c):
        for x in range(c-1,c+2): st(x,0,z,trim)
    for px in (6,S-7):
        for pz in (5,10,15,20):
            h = 6 if style!='ruin' else r.randint(3,6)
            for y in range(1,h): st(px,y,pz,pillar)
            st(px,h,pz,light)
    for x in range(S):
        for z in range(S):
            dist = math.hypot(x-c, z-(c+3))
            if 5.5<dist<6.5: st(x,0,z,light)
            elif dist<=5.5: st(x,0,z, wall if int(dist)%2 else trim)
    # трон в глубине
    for x in range(c-3,c+4):
        for z in range(S-5,S-1):
            st(x,1,z,trim)
    for y in range(2,8):
        for x in (c-2,c+2): st(x,y,S-2,pillar)
        st(c,y,S-2, light if y==7 else wall)
    st(c-1,2,S-3,'minecraft:chest', {"id":"minecraft:chest","LootTable":f"{ID}:chests/boss"}, facing='north')
    st(c+1,2,S-3,'minecraft:chest', {"id":"minecraft:chest","LootTable":f"{ID}:chests/boss"}, facing='north')
    # тематическая крыша/шпили
    if style=='pyramid':
        for k in range(0,9):
            for x in range(4+k,S-4-k):
                for z in range(4+k,S-4-k):
                    if x in (4+k,S-5-k) or z in (4+k,S-5-k):
                        if not (z==4+k and abs(x-c)<=2 and k<2): st(x,7+k,z, trim if k%3==0 else wall)
    else:
        for x,z in ((3,c),(S-4,c),(c,S-4)):
            for y in range(1,14): st(x,y,z,pillar if y<12 else light)
    palette, index, out = [], {}, []
    for pos,(name,props,nbt) in blocks.items():
        key=(name,props)
        if key not in index:
            index[key]=len(palette); e={"Name":name}
            if props: e["Properties"]={k:str(v) for k,v in props}
            palette.append(e)
        b={"pos":[I(v) for v in pos],"state":I(index[key])}
        if nbt: b["nbt"]=nbt
        out.append(b)
    ents=[]
    for eid,x,z in [(boss,c,c+3),(guard,c-4,6),(guard,c+4,6),(guard,c,9)]:
        ents.append({"pos":[Db(x+.5),Db(1.0),Db(z+.5)],"blockPos":[I(x),I(1),I(z)],
                     "nbt":{"id":f"{ID}:{eid}","PersistenceRequired":By(1)}})
    root={"DataVersion":I(3465),"size":[I(S),I(HGT),I(S)],"palette":palette,"blocks":out,"entities":ents}
    os.makedirs(f'{D}/structures', exist_ok=True)
    with gzip.open(f'{D}/structures/{did}.nbt','wb') as f: f.write(b'\x0a\x00\x00'+enc(root))

M='minecraft:'
DUNGEONS = [
 ('grove_temple','grove_king','forest_lurker','mossy_cobblestone','mossy_stone_bricks','stripped_dark_oak_wood','shroomlight','dark_oak_log','ruin'),
 ('sand_pyramid','sand_pharaoh','sand_stalker','smooth_sandstone','cut_sandstone','chiseled_sandstone','glowstone','quartz_pillar','pyramid'),
 ('ice_citadel','frost_queen','frost_wraith','snow_block','packed_ice','blue_ice','sea_lantern','blue_ice','castle'),
 ('mire_crypt','mire_lord','swamp_shambler','mud_bricks','deepslate_bricks','mossy_cobblestone','verdant_froglight','mangrove_log','ruin'),
 ('titan_fortress','stone_titan','mountain_golem','polished_andesite','stone_bricks','chiseled_stone_bricks','sea_lantern','polished_deepslate','castle'),
 ('inferno_forge','inferno_overlord','ember_imp','blackstone','polished_blackstone_bricks','red_nether_bricks','ochre_froglight','polished_basalt','castle'),
]
for i,(did,boss,guard,fl,wa,tr,li,pi,style) in enumerate(DUNGEONS):
    dungeon(did,boss,guard,M+fl,M+wa,M+tr,M+li,M+pi,style)
    biomes = next(m for m in BOSSES if m[0]==boss)[8]
    put(f'{D}/worldgen/template_pool/{did}.json', {"fallback":"minecraft:empty","elements":[{"weight":1,"element":{
        "element_type":"minecraft:single_pool_element","location":f"{ID}:{did}","projection":"rigid","processors":"minecraft:empty"}}]})
    put(f'{D}/worldgen/structure/{did}.json', {"type":"minecraft:jigsaw","biomes":[M+b for b in biomes],
        "step":"surface_structures","spawn_overrides":{},"terrain_adaptation":"beard_thin","start_pool":f"{ID}:{did}",
        "size":1,"start_height":{"absolute":0},"project_start_to_heightmap":"WORLD_SURFACE_WG",
        "max_distance_from_center":80,"use_expansion_hack":False})
    put(f'{D}/worldgen/structure_set/{did}.json', {"structures":[{"structure":f"{ID}:{did}","weight":1}],
        "placement":{"type":"minecraft:random_spread","spacing":20,"separation":8,"salt":918200+i*37}})

def chest(name, rolls, items):
    put(f'{D}/loot_tables/chests/{name}.json', {"type":"minecraft:chest","pools":[{"rolls":rolls,"entries":[
        {"type":"minecraft:item","name":M+i,"weight":w,"functions":[{"function":"minecraft:set_count","count":{"type":"minecraft:uniform","min":1,"max":q}}]} for i,w,q in items]}]})
chest('dungeon',5,[('bread',10,4),('iron_ingot',8,5),('gold_ingot',5,4),('golden_apple',2,1),('diamond',2,2),('arrow',8,12)])
chest('boss',7,[('diamond',8,4),('emerald',8,8),('golden_apple',5,3),('experience_bottle',5,10),('enchanted_golden_apple',1,1),('netherite_scrap',1,1)])

for lang,idx in (('ru_ru',1),('en_us',2)):
    ru = lang=='ru_ru'
    t = {f"itemGroup.{ID}":"Битвы с боссами" if ru else "Boss Rush"}
    for m in MOBS+BOSSES:
        t[f"entity.{ID}.{m[0]}"]=m[idx]
        t[f"item.{ID}.{m[0]}_spawn_egg"]=("Яйцо призыва: " if ru else "Spawn Egg: ")+m[idx]
    put(f'{A}/lang/{lang}.json', t)

put(f'{RES}/pack.mcmeta', {"pack":{"pack_format":15,"description":"Boss Rush"}})

sheet = Image.new('RGBA',(288*6, 336*3),(24,26,34,255))
for i,p in enumerate(previews): sheet.paste(p,((i%6)*288,(i//6)*336))
sheet.save(f'{ROOT}/preview.png')
print('OK', len(models), 'mobs,', len(DUNGEONS), 'dungeons')
