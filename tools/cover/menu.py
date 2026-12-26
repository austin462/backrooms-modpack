"""主選單素材＋FancyMenu 版面。menu.py 橫幅.npy 全景前綴 字型資料夾"""
import sys, os, subprocess, glob, base64, numpy as np, cv2
from grade import grade
ROOT = os.path.abspath(os.path.dirname(__file__) + "/../.."); GUI = ROOT + "/mod/src/main/resources/assets/minecraft/textures/gui"; TX = ROOT + "/mod/src/main/resources/assets/backrooms/textures/block/"
FM = ROOT + "/pack/config/fancymenu"; AS = FM + "/assets"; SP = GUI + "/sprites/widget"; PA = GUI + "/title/background"
for d in (AS, FM + "/customization", SP, PA, ROOT + "/pack/config/drippyloadingscreen"): os.makedirs(d, exist_ok=True)
wide, pano, fonts = sys.argv[1:4]
cv2.imwrite(AS + "/background.jpg", grade(wide, .705, .5, True)[:, :, ::-1], [cv2.IMWRITE_JPEG_QUALITY, 93])
for k in range(6):
    a = np.load(f"{pano}{k}.png.npy"); m = np.stack([cv2.medianBlur(a[..., i], 5) for i in range(3)], -1); a = np.where(a > m * 1.5 + .02, m, a) * .8
    a = (a * (2.51 * a + .03)) / (a * (2.43 * a + .59) + .14); cv2.imwrite(f"{PA}/panorama_{k}.png", (np.clip(a, 0, 1) ** (1 / 2.2) * 255).astype(np.uint8)[:, :, ::-1])
# ---- 按鈕：發霉的黃壁紙；滑上去像頭頂的日光燈亮起來
wall = cv2.imread(TX + "yellow_wallpaper.png")[:16, :16, ::-1].astype(float) * (1.12, .93, .5); conc = cv2.imread(TX + "wet_concrete.png")[:16, :16, ::-1].astype(float)
def sheet(t, gain, edge, hi, lo, glow=0):
    a = np.tile(t, (2, 13, 1))[:20, :200] * gain
    if glow: a += np.linspace(glow, 0, 20)[:, None, None] * np.array([1, .86, .5])
    a[1, 1:-1] = hi; a[1:-1, 1] = a[1:-1, 1] * .5 + np.array(hi) * .5; a[-3:-1, 1:-1] = lo; a[1:-1, -2] = lo; a[0] = a[-1] = edge; a[:, 0] = a[:, -1] = edge
    return np.clip(a, 0, 255)
def save(n, a):
    b = 1 if "handle" in n else 3; open(f"{SP}/{n}.png.mcmeta", "w").write('{"gui": {"scaling": {"type": "nine_slice", "width": %d, "height": 20, "border": %d}}}\n' % (a.shape[1], b))
    cv2.imwrite(f"{SP}/{n}.png", np.dstack([a[:, :, ::-1], np.full(a.shape[:2], 255.)]).astype(np.uint8))
save("button", sheet(wall, .46, (20, 16, 6), (136, 114, 50), (52, 32, 14)))
save("button_highlighted", sheet(wall, .56, (255, 246, 205), (255, 240, 180), (110, 74, 30), 38))
save("button_disabled", sheet(conc, .5, (14, 14, 14), (62, 62, 60), (26, 26, 26)))
save("slider", sheet(conc, .42, (14, 14, 12), (20, 20, 18), (62, 60, 52))); save("slider_highlighted", sheet(conc, .5, (255, 246, 205), (30, 30, 26), (76, 72, 60)))
for n, src in (("slider_handle", sheet(wall, .8, (20, 16, 6), (190, 164, 84), (70, 46, 20))), ("slider_handle_highlighted", sheet(wall, 1, (255, 246, 205), (255, 240, 180), (130, 92, 40), 40))): save(n, np.hstack([src[:, :4], src[:, -4:]]))
# ---- 標題字與載入畫面（用瀏覽器排字）
f64 = base64.b64encode(open(fonts + "/barlow/package/files/barlow-condensed-latin-600-normal.woff2", "rb").read()).decode()
css = f"<meta charset=utf-8><style>@font-face{{font-family:bc;font-weight:600;src:url(data:font/woff2;base64,{f64})}}*{{margin:0}}body{{font-family:bc;font-weight:600;color:#f4e8c4;overflow:hidden}}i{{font-style:normal;position:relative;display:inline-block}}"
teeth = "".join(f'<rect x="{960 + s * (24 + k * 46) - 18}" y="{470 - k * k * 6.2:.0f}" width="36" height="{62 - k * 6}"/>' for s in (-1, 1) for k in range(6)) + "".join(f'<rect x="{960 + s * 155 - 27}" y="215" width="55" height="42"/><rect x="{960 + s * 195 - 20}" y="196" width="40" height="22"/>' for s in (-1, 1))
D = css + f"body{{width:1920px;height:1080px;background:#050504}}svg{{position:absolute;left:0;top:60px;filter:drop-shadow(0 0 14px #fffbe8) drop-shadow(0 0 60px #cfc9a8)}}p{{position:absolute;top:800px;width:100%;text-align:center;font-size:54px;letter-spacing:.3em;text-indent:.3em}}</style><svg width=1920 height=700 fill=#fffdf2>{teeth}</svg><p>LIMINAL DESCENT</p>"
shots = [(D, 1920, 1080, AS + "/loading.png")]
js = "const{chromium}=require('playwright');(async()=>{const b=await chromium.launch();"
for k, (h, w, hh, out) in enumerate(shots):
    p = f"{fonts}/menu{k}.html"; open(p, "w").write(h)
    js += f"{{const p=await b.newPage({{viewport:{{width:{w},height:{hh}}}}});await p.goto('file://{p}');await p.evaluate(()=>document.fonts.ready);await p.waitForTimeout(300);await p.screenshot({{path:'{out}',omitBackground:true}})}}"
subprocess.run(["node", "-e", js + "await b.close()})()"], check=True)
from logo_box import box
t, (x0, y0, x1, y1) = box(fonts + "/../logo.png"); cv2.imwrite(AS + "/title.png", cv2.resize(t, None, fx=.6, fy=.6, interpolation=cv2.INTER_AREA)); q = 196 / (x1 - x0); th, tw = t.shape[:2]
ic = cv2.imread(ROOT + "/docs/cover/icon.png"); [cv2.imwrite(f"{AS}/icon{s}.png", cv2.cvtColor(cv2.resize(ic, (s, s), interpolation=cv2.INTER_AREA), cv2.COLOR_BGR2BGRA))      # 一定要有透明通道，不然視窗圖示會變雜訊 for s in (16, 32)]
# ---- 版面
A = "[source:local]/config/fancymenu/assets/"
def sec(t, **k): return t + " {\n" + "".join(f"  {a} = {b}\n" for a, b in k.items()) + "}\n\n"
def layout(ident, bg, body): return "type = fancymenu_layout\n\n" + sec("layout-meta", identifier=ident, render_custom_elements_behind_vanilla="false", last_edited_time=0, is_enabled="true", widget_identifier_revision=2, randommode="false", randomgroup=1, randomonlyfirsttime="false", layout_index=0) + sec("menu_background", background_type="image", show_background="true", **bg) + sec("customization", action="backgroundoptions", keepaspectratio="true") + body
def el(typ, ident, anchor, x, y, w, h, **k): return sec("vanilla_button" if typ == "vanilla_button" else "element", element_type=typ, instance_identifier=ident, anchor_point=anchor, x=x, y=y, width=w, height=h, stay_on_screen=str(typ != "image").lower(), **k)
hide = lambda i: sec("vanilla_button", element_type="vanilla_button", instance_identifier=i, is_hidden="true")
X, W = 22, 124; H = (y1 - y0) * q; top = -(H * .8 + 14 + 89) / 2; by = round(top + H * .8 + 14);   # 按鈕塞在樓梯字的下面
bt = lambda n: f"mc_titlescreen_{n}_button"
body = el("image", "backrooms_title", "mid-left", round(X - x0 * q), round(top - y0 * q), round(tw * q), round(th * q), source=A + "title.png")
for i, n in enumerate((bt("singleplayer"), bt("multiplayer"), "titlescreen_mods_button")): body += el("vanilla_button", n, "mid-left", X, by + i * 23, W, 20)
body += el("vanilla_button", bt("options"), "mid-left", X, by + 69, 60, 20) + el("vanilla_button", bt("quit"), "mid-left", X + 64, by + 69, 60, 20)
body += el("vanilla_button", bt("language"), "top-right", -52, 8, 20, 20) + el("vanilla_button", bt("accessibility"), "top-right", -28, 8, 20, 20)
body += "".join(map(hide, (bt("realms"), "minecraft_logo_widget", "minecraft_splash_widget", "minecraft_branding_widget", "minecraft_realms_notification_icons_widget")))
open(FM + "/customization/backrooms_title.txt", "w").write(layout("title_screen", dict(image_path=A + "background.jpg", parallax="true", parallax_intensity_x=.015, parallax_intensity_y=.015), body))
DS = "de.keksuccino.drippyloadingscreen.customization.DrippyOverlayScreen"
open(FM + "/customization/backrooms_loading.txt", "w").write(layout(DS, dict(image_path=A + "loading.png"), hide("mojang_logo")))
open(FM + "/customizablemenus.txt", "w").write("type = customizablemenus\n\n" + sec("net.minecraft.client.gui.screens.TitleScreen") + sec(DS))
open(FM + "/options.txt", "w").write(f"""##[customization]

B:show_customization_overlay = 'false';


##[window]

B:show_custom_window_icon = 'true';
S:custom_window_icon_16 = '/config/fancymenu/assets/icon16.png';
S:custom_window_icon_32 = '/config/fancymenu/assets/icon32.png';
S:custom_window_title = 'Liminal Descent';


##[global_customizations]

S:global_button_label_base_color = '#F4E8C4';
S:global_button_label_hover_color = '#FFFFFF';


##[tutorial]

B:show_welcome_screen = 'false';
""")
