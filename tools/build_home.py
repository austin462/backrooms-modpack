"""「家」的房子。產生器來自 minecraft-architect skill：SKILL=<skill>/scripts python3 tools/build_home.py [預覽資料夾]
輸出 mod/src/main/resources/data/backrooms/structure/home.nbt。座標：草地 y=0，室內空間 |x|,|z|<=R、y 1..TOP-1。"""
import os, sys
sys.path.insert(0, os.environ["SKILL"])
from mcb import *; from landscape import *; from massing import *; from furnish import *; from gamecheck import *
from parts import Pen, st, sl, tr, bt, H, noise
import massing, landscape, furnish
R, TOP, LOW = 20, 31, -4
OUT = sys.argv[1] if len(sys.argv) > 1 else None


def shot(b, name, eye, look, fov=65, w=1000, h=700, **k):
    A, G, o = from_dict(b, pad=2); S = Scene(A, G)
    W = lambda t: tuple(a + c for a, c in zip(t, o))
    k.setdefault("spp", 10)
    im = S.shot(w, h, W(eye), W(look), fov=fov, sun=(-.45, .65, .6), **k)
    cv2.imwrite(os.path.join(OUT, name), im); return im



furnish.POT = ('potted_fern', 'potted_oxeye_daisy', 'potted_allium', 'potted_red_tulip')
CHN = 'chain[axis=y,waterlogged=false]'
HX, HZ = -3, -7
# ---------- 體塊：主屋（東西向屋脊）＋側翼（南北向，矮一截）＋西側大煙囪 ----------
MAIN = timber_house('主屋', (HX, 1, HZ), 1, 5, 7, seed=1, kick=(.5, .5, 1, 1, 1),
                    gp=(('blank', 'blank'), ('win', 'slit', 'win'), ('win', 'vine'), ('win', 'door', 'blank')),
                    fp=(('blank', 'blank'), ('win1', 'brace', 'win2'), ('win1', 'blank'), ('blank', 'win1', 'win2')))
WING = timber_house('側翼', (HX + 6, 1, HZ + 6), 0, 4, 6, seed=2, kick=(.5, .5, 1, 1), steep=1,
                    gp=(('win', 'win'), ('win', 'blank'), ('vine', 'win'), ('blank', 'win', 'vine')),
                    fp=(('win2', 'win2'), ('win1', 'blank', 'win1'), ('win1', 'blank'), ('brace', 'win1', 'blank')))
b = merge([MAIN, WING])
P = lambda x, y, z, r=0: Pen(b, (x, y, z), r)          # r：0 朝南、1 朝西、2 朝北、3 朝東
W0 = P(0, 0, 0)
LOOT, NBT = {}, {}


def box(x, y, z, face, loot=None, block='barrel', restock=False):
    b[x, y, z] = f'barrel[facing={face},open=false]' if block == 'barrel' else f'chest[facing={face},type=single,waterlogged=false]'
    if loot: LOOT[x, y, z] = (loot, restock)


chimney(P(HX - 8, 0, HZ, 1), 1, 27, seed=3)

# ---------- 一樓：客廳（壁爐是主角）----------
fireplace(P(HX - 6, 2, HZ, 3), 5)
rug(P(0, 1, 0), -7, -4, -9, -5, 'red_wool', 'brown_wool', 'orange_wool', y=0)
sofa(P(-4, 2, HZ + 1, 1), 3)
W0(-5, 2, -9, st('spruce', 'north')); W0(-6, 2, -9, tr('spruce', 'west')); 
for i in range(6):                                      # 靠北牆的樓梯，往西上
    x = 2 - i
    W0(x, 2 + i, -10, st('spruce', 'west'))
    for y in range(2, 2 + i): W0(x, y, -10, 'spruce_planks')
    for y in range(3 + i, 7 + i): W0(x, y, -10, None)
    if i < 5: W0(x, 3 + i, -9, None)
for x, y, q in ((-2, 2, 'barrel'), (-2, 4, 'book'), (-1, 2, 'barrel'), (-1, 3, 'book'), (0, 2, 'barrel')):
    W0(x, y, -10, 'barrel[facing=south,open=false]' if q == 'barrel' else shelf_book())
W0(2, 2, -9, 'spruce_fence'); W0(2, 3, -9, LAN)
for z in (-8, -7, -6):                                  # 東牆：矮櫃＋畫框位置＋唱片機
    box(2, 2, z, 'west')
W0(2, 3, -8, 'potted_fern'); W0(2, 3, -7, 'jukebox[has_record=false]'); W0(2, 3, -6, cd(3))
for x in (-7, -2): 
    for z in range(-9, -3): W0(x, 6, z, 'stripped_dark_oak_log[axis=z]') if z > -10 else None
W0(-5, 6, -6, CHN); W0(-5, 5, -6, LANH); W0(0, 6, -6, CHN); W0(0, 5, -6, LANH)
W0(-8, 2, -4, 'decorated_pot[cracked=false,facing=south,waterlogged=false]'); W0(-8, 3, -4, 'azalea_leaves' + LV)

# ---------- 側翼一樓：廚房 ----------
K = {-4: 'barrel', -3: 'smoker', -2: 'barrel', -1: 'cauldron', 0: 'craft', 1: 'barrel'}
for z, q in K.items():
    b[5, 2, z] = {'smoker': 'smoker[facing=west,lit=true]', 'cauldron': 'water_cauldron[level=3]', 'craft': 'crafting_table'}.get(q, 'barrel[facing=west,open=false]')
box(5, 2, -4, 'west', 'home_food', restock=True); box(5, 2, -2, 'west', 'home_food'); box(5, 2, 1, 'west', 'home_garden')
W0(5, 3, -4, 'potted_red_tulip'); W0(5, 3, -2, cd(2)); W0(5, 3, 1, 'potted_fern')
W0(5, 4, -3, st('polished_blackstone_brick', 'east', 'top')); W0(5, 5, -3, 'polished_blackstone_brick_wall'); 
for z in (-4, -2, -1): W0(5, 5, z, 'barrel[facing=west,open=false]' if z != -2 else shelf_book('west')); W0(5, 4, z, tr('spruce', 'east', 0, 'top'))
table(P(1, 2, 0, 0), 2, 3, wood='spruce', items=0)
for z in (0, 1, 2):
    W0(1, 2, z, 'dark_oak_fence' if z != 1 else sl('spruce', 'top')); W0(2, 2, z, 'dark_oak_fence' if z != 1 else sl('spruce', 'top'))
    W0(1, 3, z, 'spruce_pressure_plate[powered=false]'); W0(2, 3, z, 'spruce_pressure_plate[powered=false]')
W0(1, 3, 1, cd(3)); W0(2, 3, 1, 'cake[bites=0]'); W0(3, 2, 0, st('oak', 'east')); W0(3, 2, 2, st('oak', 'east'))
W0(4, 2, 3, 'hay_block[axis=y]'); W0(5, 2, 3, 'hay_block[axis=x]'); W0(5, 3, 3, 'jack_o_lantern[facing=west]'); W0(5, 2, 2, 'melon')
for z in (-3, 1): 
    for x in range(1, 6): W0(x, 6, z, 'stripped_dark_oak_log[axis=x]')
W0(3, 6, -1, CHN); W0(3, 5, -1, LANH)
rug(P(0, 1, 0), 2, 4, -4, -2, 'light_gray_wool', 'brown_wool', y=0)

# ---------- 二樓主屋：臥室＋書房 ----------
for x in range(-4, 3): W0(x, 8, -9, 'dark_oak_fence')     # 樓梯口欄杆
W0(3, 7, -10, 'spruce_planks')
BED = P(-9, 8, -7, 3)
bed4(BED, 'spruce', 'red_wool', 'white_wool', 3, 'spruce')
for z in (-7, -8, -6): 
    if z != -6 or 'wool' in b.get((-7, 8, z), ''): W0(-6, 8, z, None); W0(-7, 8, z, sl('spruce')); W0(-9, 9, z, None)
UP = (-8, -4, -9, -5, 'red_carpet', 'brown_carpet', 'orange_carpet')
W0(-9, 8, -5, 'barrel[facing=east,open=false]'); W0(-9, 9, -5, LAN); W0(-9, 8, -10, 'barrel[facing=east,open=false]'); W0(-9, 9, -10, 'potted_allium')
bookcase(P(3, 8, -9, 1), 3, 4, 'oak', 'dark_oak', 3)
W0(2, 8, -4, 'enchanting_table'); W0(3, 8, -4, 'bookshelf'); W0(3, 9, -4, cd(3)); 
W0(0, 8, -6, 'lectern[facing=west,has_book=false,powered=false]')
W0(-3, 8, -3, 'cartography_table'); W0(-2, 8, -3, 'barrel[facing=north,open=false]'); W0(-2, 9, -3, 'potted_red_tulip')
box(-9, 8, -4, 'east', 'home_medicine')
for x in (-6, 0):                                        # 屋架橫樑，燈從這裡掛
    for z in range(-11, -2): W0(x, 13, z, 'stripped_dark_oak_log[axis=z]', 1)
    for d in (1,): W0(x, 12, -11, st('dark_oak', 'north', 'top'), 1); W0(x, 12, -3, st('dark_oak', 'south', 'top'), 1)
chandelier(P(-6, 0, -7), 12, 1, 2); chandelier(P(0, 0, -7), 12, 1, 1)

# ---------- 側翼二樓：工作間與倉庫 ----------
for z in (-3, -2, 0, 1): box(6, 8, z, 'west', block='chest')
LOOT[6, 8, -3] = ('home_tools', False)
for z in (-3, -2, 0, 1): W0(6, 9, z, None)
for z in (-1, 2): W0(6, 8, z, 'stripped_dark_oak_log[axis=y]'); W0(6, 9, z, LAN if z > 0 else 'potted_fern')
W0(0, 8, 0, 'anvil[facing=south]'); W0(0, 8, 1, 'grindstone[face=floor,facing=east]'); W0(0, 8, 2, 'smithing_table'); W0(0, 8, 3, 'blast_furnace[facing=east,lit=false]')
W0(0, 9, 3, 'flower_pot'); W0(3, 8, 4, 'loom[facing=north]'); W0(2, 8, 4, 'barrel[facing=up,open=false]'); W0(4, 8, 4, 'stonecutter[facing=north]')
W0(2, 9, 4, cd(2))
for z in (-3, 2):
    for x in range(-1, 8): W0(x, 12, z, 'stripped_dark_oak_log[axis=x]', 1)
W0(3, 11, 2, CHN); W0(3, 10, 2, LANH); W0(3, 11, -3, CHN); W0(3, 10, -3, LANH)
for x0, x1, z0, z1, m, e, c in (UP, (2, 4, -1, 2, 'gray_carpet', 'brown_carpet', 'brown_carpet')):
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1): W0(x, 8, z, c if x in (x0, x1) and z in (z0, z1) else e if x in (x0, x1) or z in (z0, z1) else m, 1)
for (x, y, z), v in list(b.items()):                     # 一樓換成木地板，廚房留石板
    if y == 1 and -8 <= x <= 2 and -10 <= z <= -4 and v in ('polished_andesite', 'stone_bricks'): b[x, y, z] = 'dark_oak_planks' if x in (-8, 2) or z in (-10, -4) else 'spruce_planks'
b.pop((-3, 7, 0), None)

# ---------- 院子 ----------
G = {}
for x in range(-R, R + 1):
    for z in range(-R, R + 1):
        d = math.hypot((x + 12) / 1.25, z - 13) + (noise(x, z, 3, 3, 7) - .5) * 1.6     # 西南角的小池塘
        deep = 2 if d < 2.6 else 1 if d < 4.6 else 0
        G[x, z] = deep
        for y in range(LOW + 1, 0): b.setdefault((x, y, z), 'dirt')
        if deep:
            b[x, 0, z] = 'water[level=0]'
            if deep == 2: b[x, -1, z] = 'water[level=0]'; b[x, -2, z] = 'clay'
            else: b[x, -1, z] = 'gravel' if H(x, z) < .5 else 'sand'
        elif b.get((x, 0, z)) is None: b[x, 0, z] = 'grass_block[snowy=false]' if d > 5.4 or H(x, z, 3) < .5 else 'coarse_dirt'
DOOR = [k for k, v in b.items() if 'dark_oak_door' in v and 'half=lower' in v]
dx = min(k[0] for k in DOOR); GX = -4
for z in range(1, R + 1):                                 # 從門口到牆上那扇門的小路
    c = GX + .5 + 1.4 * math.sin((z - 1) / 19 * math.pi) 
    for x in range(-9, 6):
        if abs(x - c) < 1.5 + (noise(x, z, 3, 3, 9) - .5) and (x, 1, z) not in b or abs(x - c) < 1:
            b[x, 0, z] = pick(('packed_mud', 'gravel', 'dirt_path', 'coarse_dirt'), noise(x, z, 3, 3, 21))
# 菜園：東側
for x in range(12, 19):
    for z in range(-15, -3):
        e = x in (12, 18) or z in (-15, -4)
        if e: b[x, 1, z] = 'spruce_fence' if (x, z) != (12, -9) else 'spruce_fence_gate[facing=east,in_wall=false,open=false,powered=false]'
        elif x == 15: b[x, 0, z] = 'water[level=0]' if z in (-13, -10, -7) else 'dirt_path'; 
        else:
            b[x, 0, z] = 'farmland[moisture=7]'
            b[x, 1, z] = ('wheat[age=%d]' if z < -11 else 'carrots[age=%d]' if z < -8 else 'potatoes[age=%d]' if z < -6 else 'beetroots[age=%d]') % (int(H(x, z) * 8) if not -6 <= z else int(H(x, z) * 4))
for x, z in ((12, -15), (18, -15), (12, -4), (18, -4)): b[x, 2, z] = LAN
b[12, 2, -4] = LAN; b[11, 1, -5] = 'composter[level=4]'; box(11, 1, -6, 'west', 'home_garden'); b[11, 1, -13] = 'hay_block[axis=y]'; b[11, 1, -12] = 'pumpkin'
b[15, 1, -5] = 'spruce_fence'; b[15, 2, -5] = 'hay_block[axis=y]'; b[15, 3, -5] = 'carved_pumpkin[facing=west]'; b[14, 2, -5] = b[16, 2, -5] = 'spruce_fence'
tree(b, 13, 1, 10, h=9, seed=5, spread=4)
conifer(b, -17, 1, -15, h=11, seed=3, R=3); conifer(b, -18, 1, -9, h=7, seed=8, R=2)
b[9, 1, 13] = st('spruce', 'east'); b[9, 1, 14] = st('spruce', 'east'); b[9, 1, 12] = tr('spruce', 'north'); b[9, 1, 15] = tr('spruce', 'south')
lamp_hook(P(0, 1, 15)); lamp_hook(P(-8, 1, 6, 2)); 
for x, z in ((-7, 14), (-7, 11), (-13, 8)): b.setdefault((x, 1, z), 'mossy_cobblestone')
b[-9, 1, 10] = 'campfire[facing=south,lit=true,signal_fire=false,waterlogged=false]'
for x, z in ((-11, 13), (-13, 12), (-14, 14)): b[x, 1, z] = 'lily_pad'
FLW = ('oxeye_daisy', 'cornflower', 'allium', 'poppy', 'azure_bluet')
for x in range(-R, R + 1):
    for z in range(-R, R + 1):
        if (x, 1, z) in b or not b.get((x, 0, z), '').startswith('grass'): continue
        if any((x, y, z) in b for y in range(2, 9)) and H(x, z, 4) < .5: continue
        n, v = noise(x, z, 5, 5, 31), H(x, z, 32)
        if n > .7 and v < .5: b[x, 1, z] = FLW[int(noise(x, z, 9, 9, 5) * 4.99)]
        elif n > .45 and v < .55: b[x, 1, z] = 'short_grass' if v < .45 else 'fern'

# ---------- 外殼：畫著天空的牆，有幾塊剝落，露出黃色壁紙。全部挖不動 ----------
SHELL = {}
def mural(u, y):
    if noise(u, y, 5, 4, 61) > .86 and y < 17: return 'home_wallpaper'
    far = 7 + 3 * math.sin(u / 17) + 2 * math.sin(u / 7 + 1); near = 3.4 + 1.6 * math.sin(u / 11 + 2) + .8 * math.sin(u / 4)
    if y <= near: return 'home_hill'
    if y <= far: return 'home_hill_far'
    return 'home_cloud' if noise(u / 2.6, y * 1.3, 4, 3, 71) > .66 and y > 12 else 'home_sky'
for x in range(-R - 1, R + 2):
    for z in range(-R - 1, R + 2):
        SHELL[x, LOW, z] = 'home_wallpaper'
        SHELL[x, TOP, z] = 'home_cloud' if noise(x / 1.7, z / 1.7, 4, 4, 81) > .66 else 'home_sky'
        if max(abs(x), abs(z)) == R + 1:
            u = x if z < 0 and abs(z) == R + 1 else 200 + z if x > R else 400 - x if z > R else 600 - z
            for y in range(LOW + 1, TOP): SHELL[x, y, z] = 'home_wallpaper' if y < 1 else mural(u, y)
XD = GX                                                  # 牆上的門：走出去就回到剛才的地方
EXIT = (XD, 1, R + 1)
for x in (XD - 1, XD + 1):
    for y in (1, 2): b[x, y, R] = 'stripped_dark_oak_log[axis=y]'
for x in (XD - 1, XD, XD + 1): b[x, 3, R] = sl('dark_oak') if x != XD else 'dark_oak_planks'
b[XD, 4, R] = LAN

SWAP = {'iron_chain': 'chain', 'wildflowers': 'pink_petals', 'bush': 'fern'}
for k, v in list(b.items()):
    if v is None or v == 'air': del b[k]; continue
    n = v.split('[')[0]
    if n in SWAP: b[k] = SWAP[n] + v[len(n):]
fix_stairs(b); connect_all(b); tidy(b)
SHOW = {'home_wallpaper': 'yellow_terracotta', 'home_hill': 'lime_terracotta', 'home_hill_far': 'green_terracotta', 'home_sky': 'light_blue_concrete', 'home_cloud': 'white_concrete'}


def export(path):
    import nbtlib as N
    pal, idx, blocks = [], {}, []
    allb = {**b, **{k: 'backrooms:' + v for k, v in SHELL.items()}}
    allb[EXIT] = 'backrooms:return_door[upper=false]'; allb[XD, 2, R + 1] = 'backrooms:return_door[upper=true]'
    for x in (XD - 1, XD, XD + 1):
        for y in range(0, 4): allb[x, y, R + 2] = 'backrooms:home_wallpaper'   # 門後面不能是虛空
    for z in (-7, -8):                                   # 真的床（雙人）
        allb[-9, 8, z] = 'red_bed[facing=west,occupied=false,part=head]'; allb[-8, 8, z] = 'red_bed[facing=west,occupied=false,part=foot]'
    for (x, y, z), v in sorted(allb.items(), key=lambda t: (t[0][1], t[0][2], t[0][0])):
        if v not in idx:
            n, _, p = v.rstrip(']').partition('[')
            e = {'Name': N.String(n if ':' in n else 'minecraft:' + n)}
            if p: e['Properties'] = N.Compound({a: N.String(c) for a, c in (q.split('=') for q in p.split(','))})
            idx[v] = len(pal); pal.append(N.Compound(e))
        o = {'pos': N.List[N.Int]([x + R + 1, y - LOW, z + R + 1]), 'state': N.Int(idx[v])}
        if (x, y, z) in LOOT:
            t, again = LOOT[x, y, z]
            e = {'id': N.String('minecraft:chest' if v.startswith('chest') else 'minecraft:barrel'), 'LootTable': N.String('backrooms:chests/' + t)}
            if again: e['NeoForgeData'] = N.Compound({'backrooms_restock': N.String('backrooms:chests/' + t)})
            o['nbt'] = N.Compound(e)
        blocks.append(N.Compound(o))
    S = 2 * R + 3
    N.File({'DataVersion': N.Int(3955), 'size': N.List[N.Int]([S, TOP - LOW + 1, S + 1]), 'palette': N.List[N.Compound](pal),
            'blocks': N.List[N.Compound](blocks), 'entities': N.List[N.Compound]([])}, gzipped=True).save(path)
    print('exported', len(blocks), 'blocks,', len(pal), 'states')


if __name__ == '__main__':
    c = check(b); print({k: v for k, v in c.items() if k in ('無效方塊', '懸空群組數', '懸空群組')}); print(game_check(b)); print(thin_report(b))
    door = min(DOOR); start = (GX, 1, 15)
    seen = walk(b, start); print('門', DOOR, '走得到', len(seen))
    ROOMS = {'客廳': ((-8, 2, -10), (2, 5, -4)), '廚房': ((1, 2, -3), (5, 5, 3)), '臥室書房': ((-9, 8, -11), (3, 11, -3)), '工作間': ((0, 8, -2), (6, 11, 4))}
    print(room_report(b, ROOMS, seen))
    if OUT:
        full = {**b, **{k: SHOW[v] for k, v in SHELL.items() if k[1] < TOP and k[2] < R + 1 and k[0] > -R - 1}}
        im = shot(full, '2.png', (-19, 13, 21), (-1, 8, -5), 70); print(value_report(im, os.path.join(OUT, 'gray.png')))
        shot(full, '3.png', (-4, 3, 17), (-2, 9, -4), 75)
        A, Gd, o = from_dict(b, pad=2); S = Scene(A, Gd)
        for i, (n, (lo, hi)) in enumerate(ROOMS.items()):
            im = room_shot(S, b, lo, hi, seen, o, W=800, H=600)
            if im is not None: cv2.imwrite(f'{OUT}/r{i}.png', im)
        R4 = [cv2.imread(f'{OUT}/r{i}.png') for i in range(4)]
        if all(x is not None for x in R4): cv2.imwrite(f'{OUT}/rooms.png', np.vstack([np.hstack(R4[:2]), np.hstack(R4[2:])]))
    export(os.path.join(os.path.dirname(os.path.abspath(__file__)), '../mod/src/main/resources/data/backrooms/structure/home.nbt'))
