import os
# key | 简中 | 繁中 | English
rows = '''
category|WTHIT 信息显示|WTHIT 資訊顯示|WTHIT Info
health|生命值|生命值|Health
armor|护甲|護甲|Armor
size|尺寸|尺寸|Size
coords|坐标|座標|Position
overdrive|超速|超速|Overdrive
slowed|减速|減速|Slowed
state|状态|狀態|State
disabled|已被停用|已被停用|Disabled
deconstructing|拆除中|拆除中|Deconstructing
constructing|建造中|建造中|Building
cost|造价|造價|Cost
progress|进度|進度|Progress
output|产出|產出|Output
input|原料|原料|Input
nextin|下次产出|下次產出|Next in
noore|下方没有可开采矿物|下方沒有可開採礦物|No mineable ore
drilling|开采|開採|Drilling
rate|钻探速度|鑽探速度|Drill rate
baserate|基础速度|基礎速度|Base rate
boostrate|液体强化上限|液體強化上限|Boosted max
pumping|抽取|抽取|Pumping
heat|热量|熱量|Heat
overheat|堆芯过热|爐心過熱|Core overheat
noplan|未选择单位|未選擇單位|No unit selected
producing|生产单位|生產單位|Producing
remaining|剩余时间|剩餘時間|Time left
stalled|已停滞|已停滯|Stalled
waitunit|等待单位进入|等待單位進入|Waiting for unit
upgrading|升级为|升級為|Upgrading to
efficiency|工作效率|工作效率|Efficiency
capacity|容量|容量|Capacity
each|（每种）|（每種）| each
stored|存量|存量|Stored
payload|载荷|載荷|Payload
generating|发电|發電|Generating
battery|储电|儲電|Charge
poweruse|耗电|耗電|Power use
satisfaction|供电率|供電率|Satisfaction
grid|电网收支|電網收支|Grid balance
gridstore|电网储电|電網儲電|Grid storage
links|连接|連接|Links
gridin|电网发电|電網發電|Grid input
gridout|电网用电|電網用電|Grid output
ammo|弹药|彈藥|Ammo
noammo|缺少弹药|缺少彈藥|Out of ammo
magazine|弹仓|彈倉|Magazine
range|射程/范围|射程/範圍|Range
tiles| 格| 格| tiles
dps|秒伤|秒傷|DPS
firerate|射速|射速|Fire rate
targets|可攻击|可攻擊|Targets
airground|对空 / 对地|對空 / 對地|Air / Ground
air|对空|對空|Air
ground|地面|地面|Ground
shield|护盾|護盾|Shield
broken|已过载|已過載|Overloaded
heals|修复量|修復量|Repair
boost|加速倍率|加速倍率|Speed boost
open|开启|開啟|Open
closed|关闭|關閉|Closed
throughput|运输速率|運輸速率|Throughput
carrying|携带|攜帶|Carrying
filter|筛选|篩選|Filter
none|无|無|None
link|连接至|連接至|Linked to
speed|速度|速度|Speed
ips| 指令/秒| 指令/秒| instr/s
codelines|代码行数|程式行數|Code lines
memory|内存|記憶體|Memory
slots| 格| 格| cells
movement|移动方式|移動方式|Movement
flying|飞行|飛行|Flying
naval|海军|海軍|Naval
status|状态效果|狀態效果|Effects
control|控制者|控制者|Controller
player|玩家|玩家|Player
logicai|逻辑处理器|邏輯處理器|Logic processor
command|指令|指令|Command
tps| 格/秒| 格/秒| tiles/s
buildspeed|建造速度|建造速度|Build speed
minetier|采矿等级|採礦等級|Mine tier
harvestable|可手动开采|可手動開採|Harvestable
yes|是|是|Yes
no|否|否|No
drops|掉落|掉落|Drops
hardness|硬度|硬度|Hardness
mindrill|最低钻头|最低鑽頭|Min. drill
liquid|液体|液體|Liquid
movespeed|移动速度|移動速度|Move speed
attribute|环境加成|環境加成|Attribute
attr.heat|(热)|(熱)|(heat)
attr.spores|(孢子)|(孢子)|(spores)
attr.water|(水)|(水)|(water)
attr.oil|(石油)|(石油)|(oil)
attr.light|(光照)|(光照)|(light)
attr.sand|(沙)|(沙)|(sand)
attr.silicate|(硅酸盐)|(矽酸鹽)|(silicate)
attr.steam|(蒸汽)|(蒸氣)|(steam)
persec|/秒|/秒|/s
sec| 秒| 秒|s
toggled.on|WTHIT：信息显示已开启|WTHIT：資訊顯示已開啟|WTHIT: overlay on
toggled.off|WTHIT：信息显示已关闭|WTHIT：資訊顯示已關閉|WTHIT: overlay off
theme.vanilla|原版 WTHIT|原版 WTHIT|WTHIT Vanilla
theme.dark|深色|深色|Dark
theme.mindustry|像素工厂|像素工廠|Mindustry
theme.custom|自定义|自訂|Custom
target.desktop.0|鼠标光标|滑鼠游標|Mouse cursor
target.desktop.1|屏幕中心|螢幕中心|Screen center
target.mobile.0|点按目标|點按目標|Tap
target.mobile.1|屏幕中心|螢幕中心|Screen center
target.mobile.2|按住时显示|按住時顯示|While holding
forever|一直显示|一直顯示|Forever
section.preview|实时预览|即時預覽|Live preview
section.appearance|外观与位置|外觀與位置|Appearance
section.behavior|行为与操作|行為與操作|Behavior
section.plugins|信息模块|資訊模組|Info modules
section.debugging|调试工具|除錯工具|Debugging
button.drag|拖动调整位置|拖動調整位置|Drag to position
button.copy|复制调试报告|複製除錯報告|Copy debug report
drag.hint|在屏幕上按住并拖动提示框到想要的位置|在螢幕上按住並拖動提示框到想要的位置|Press and drag to move the tooltip
copied|调试报告已复制到剪贴板|除錯報告已複製到剪貼簿|Debug report copied
'''
settings = '''
enabled|启用信息显示|啟用資訊顯示|Enable overlay
theme|主题|主題|Theme
c-bg|自定义：背景色 (HEX)|自訂：背景色 (HEX)|Custom background (HEX)
c-start|自定义：边框渐变起点|自訂：邊框漸層起點|Custom border start
c-end|自定义：边框渐变终点|自訂：邊框漸層終點|Custom border end
c-font|自定义：文字颜色|自訂：文字顏色|Custom text color
scale|缩放|縮放|Scale
alpha|背景不透明度|背景不透明度|Background opacity
x|水平位置|水平位置|Horizontal position
y|垂直位置（自顶部）|垂直位置（自頂部）|Vertical position
anim|淡入与尺寸动画|淡入與尺寸動畫|Animations
modname|显示所属模组名|顯示所屬模組名|Show mod name
desktoptarget|电脑端取样方式|電腦端取樣方式|Desktop targeting
mobiletarget|手机端取样方式|手機端取樣方式|Mobile targeting
duration|手机点按后停留时间|手機點按後停留時間|Mobile tap duration
details|总是显示详细信息|總是顯示詳細資訊|Always show details
highlight|在地图上高亮目标|在地圖上高亮目標|Highlight target
range|高亮时显示射程与连接|高亮時顯示射程與連接|Show range and links
hidebuild|建造/拆除时隐藏|建造/拆除時隱藏|Hide while building
blocks|显示建筑与方块|顯示建築與方塊|Show blocks
units|显示单位|顯示單位|Show units
ores|显示矿物|顯示礦物|Show ores
floor|显示普通地板|顯示普通地板|Show floors
enemy|显示敌方内部数据|顯示敵方內部資料|Show enemy internals
plugin-general|模块：生命与基础状态|模組：生命與基礎狀態|Module: General
plugin-production|模块：生产与配方|模組：生產與配方|Module: Production
plugin-items|模块：物品库存|模組：物品庫存|Module: Items
plugin-liquids|模块：液体|模組：液體|Module: Liquids
plugin-power|模块：电力|模組：電力|Module: Power
plugin-combat|模块：炮塔与防御|模組：砲塔與防禦|Module: Combat
plugin-logistics|模块：运输与分类|模組：運輸與分類|Module: Logistics
plugin-logic|模块：逻辑与信息板|模組：邏輯與訊息板|Module: Logic
plugin-units|模块：单位与单位工厂|模組：單位與單位工廠|Module: Units
plugin-terrain|模块：地形与矿物|模組：地形與礦物|Module: Terrain
debug|调试模式（显示目标内部信息与耗时）|除錯模式（顯示目標內部資訊與耗時）|Debug mode
'''
binds = [('category.wthit.name',['WTHIT 信息显示','WTHIT 資訊顯示','WTHIT']),
 ('keybind.wthit-toggle.name',['开关信息显示','開關資訊顯示','Toggle overlay']),
 ('keybind.wthit-details.name',['按住显示详细信息','按住顯示詳細資訊','Hold for details'])]
desc = {'enemy':['联机对战时建议关闭以保证公平','連線對戰時建議關閉以保持公平','Keep off in PvP'],
        'details':['电脑端也可按住 I 键临时查看；手机端点按提示框切换','電腦端亦可按住 I 鍵；手機端點按提示框切換','Hold I on desktop; tap the tooltip on mobile']}
for idx,(fn) in enumerate(['bundle_zh_CN','bundle_zh_TW','bundle']):
    out=[]
    for r in rows.strip().split('\n'):
        k,*v=r.split('|'); out.append(f'wthit.{k} = {v[idx]}')
    # format keys
    for r in settings.strip().split('\n'):
        k,*v=r.split('|'); out.append(f'setting.wthit-{k}.name = {v[idx]}')
    for k,v in desc.items(): out.append(f'setting.wthit-{k}.description = {v[idx]}')
    for k,v in binds: out.append(f'{k} = {v[idx]}')
    open(os.path.join(os.path.dirname(os.path.abspath(__file__)), f'assets/bundles/{fn}.properties'),'w',encoding='utf-8').write('\n'.join(out)+'\n')
