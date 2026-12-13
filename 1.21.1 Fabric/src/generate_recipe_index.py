"""Build a factual recipe index from a legally installed Minecraft 1.21.1 client jar. No game textures or executable code are included."""
from pathlib import Path
import zipfile,json,sys,collections
root=Path(__file__).resolve().parent
z=zipfile.ZipFile(sys.argv[1]); lang=json.loads(z.read('assets/minecraft/lang/en_us.json'))
# Common Russian names (nominative plus spoken aliases). Other items use English names / IDs.
ru={}
def add(id,name,*aliases):ru[id]=[name,*aliases]
for line in '''stick|палка|палки|палок
iron_ingot|железный слиток|железные слитки|слиток железа
iron_nugget|железный самородок
 gold_ingot|золотой слиток|слиток золота
 gold_nugget|золотой самородок
copper_ingot|медный слиток|слиток меди
diamond|алмаз|алмазы
netherite_ingot|незеритовый слиток|слиток незерита
netherite_scrap|незеритовый лом
 netherite_upgrade_smithing_template|шаблон незеритового улучшения
cobblestone|булыжник
stone|камень
smooth_stone|гладкий камень
obsidian|обсидиан
 glass|стекло
sand|песок
red_sand|красный песок
gravel|гравий
coal|уголь
charcoal|древесный уголь
paper|бумага|бумагу
book|книга|книгу
leather|кожа|кожу
string|нить|нитка|нити
feather|перо
flint|кремень
redstone|красная пыль|редстоун
lapis_lazuli|лазурит
quartz|кварц
amethyst_shard|осколок аметиста
emerald|изумруд
 slime_ball|слизь|сгусток слизи
blaze_rod|стержень ифрита
blaze_powder|огненный порошок
ender_pearl|эндер жемчуг|жемчуг края
ender_eye|око эндера|око края|очко эндера
magma_cream|магмовый крем
nether_star|звезда незера
ghast_tear|слеза гаста
spider_eye|паучий глаз
fermented_spider_eye|маринованный паучий глаз|ферментированный паучий глаз
sugar|сахар
brown_mushroom|коричневый гриб
red_mushroom|красный гриб
bone|кость
bone_meal|костная мука|костную муку
wheat|пшеница|пшеницу
wheat_seeds|семена пшеницы
bread|хлеб
carrot|морковь
potato|картофель|картошку
baked_potato|печёный картофель
beetroot|свёкла
melon_slice|ломтик арбуза
pumpkin|тыква|тыкву
carved_pumpkin|вырезанная тыква
pumpkin_pie|тыквенный пирог
cookie|печенье
cake|торт
 egg|яйцо
milk_bucket|ведро молока
water_bucket|ведро воды
lava_bucket|ведро лавы
apple|яблоко
golden_apple|золотое яблоко
golden_carrot|золотая морковь|золотую морковь
beef|сырая говядина
cooked_beef|стейк|жареная говядина
porkchop|сырая свинина
cooked_porkchop|жареная свинина
chicken|сырая курица
cooked_chicken|жареная курица
rabbit|сырая крольчатина
cooked_rabbit|жареная крольчатина
mutton|сырая баранина
cooked_mutton|жареная баранина
cod|сырая треска
cooked_cod|жареная треска
salmon|сырой лосось
cooked_salmon|жареный лосось
honey_bottle|бутылочка мёда
honeycomb|пчелиные соты
honey_block|блок мёда
slime_block|блок слизи
iron_block|железный блок
gold_block|золотой блок
diamond_block|алмазный блок
emerald_block|изумрудный блок
copper_block|медный блок
coal_block|угольный блок
redstone_block|редстоуновый блок
lapis_block|лазуритовый блок
netherite_block|незеритовый блок
brick|кирпич
bricks|кирпичи|кирпичный блок
nether_brick|незерский кирпич
nether_bricks|незерские кирпичи
clay_ball|комок глины
clay|глина
terracotta|терракота
quartz_block|кварцевый блок
stone_bricks|каменные кирпичи
mossy_stone_bricks|замшелые каменные кирпичи
cracked_stone_bricks|потрескавшиеся каменные кирпичи
chiseled_stone_bricks|резные каменные кирпичи
andesite|андезит
diorite|диорит
granite|гранит
tuff|туф
polished_andesite|полированный андезит
polished_diorite|полированный диорит
polished_granite|полированный гранит
deep slate|глубинный сланец
deepslate|глубинный сланец
cobbled_deepslate|колотый глубинный сланец
crafting_table|верстак
furnace|печь|печка|печку
blast_furnace|плавильная печь|плавильную печь
smoker|коптильня|коптильню
chest|сундук
trapped_chest|сундук ловушка|сундук-ловушка
ender_chest|эндер сундук|сундук края
barrel|бочка|бочку
hopper|воронка|воронку
anvil|наковальня|наковальню
enchanting_table|стол зачарования
brewing_stand|варочная стойка|варочную стойку
stonecutter|камнерез
smithing_table|кузнечный стол
grindstone|точило
loom|ткацкий станок
fletching_table|стол лучника
cartography_table|стол картографа
lectern|кафедра|кафедру
bookshelf|книжная полка|книжную полку
chiseled_bookshelf|резная книжная полка
composter|компостница|компостницу
cauldron|котёл|котел
beacon|маяк
conduit|морской проводник
respawn_anchor|якорь возрождения
lodestone|магнетит
jukebox|проигрыватель
note_block|нотный блок
torch|факел
soul_torch|факел душ
lantern|фонарь
soul_lantern|фонарь душ
campfire|костёр|костер
soul_campfire|костёр душ
ladder|лестница|лестницу
scaffolding|строительные леса
bamboo|бамбук
chain|цепь
iron_bars|железные решётки|железную решетку
iron_door|железная дверь|железную дверь
iron_trapdoor|железный люк
rail|рельсы|рельсу
powered_rail|энергорельсы|энергорельсу
detector_rail|нажимные рельсы
activator_rail|активирующие рельсы
minecart|вагонетка|вагонетку
chest_minecart|вагонетка с сундуком|вагонетку с сундуком
hopper_minecart|вагонетка с воронкой|вагонетку с воронкой
furnace_minecart|вагонетка с печью
 tnt_minecart|вагонетка с динамитом
tnt|динамит|тнт
 gunpowder|порох
piston|поршень
sticky_piston|липкий поршень
observer|наблюдатель|обсервер
repeater|повторитель
comparator|компаратор
lever|рычаг
redstone_torch|красный факел|редстоуновый факел
redstone_lamp|редстоуновая лампа|редстоуновую лампу
dispenser|раздатчик
dropper|выбрасыватель
target|мишень
tripwire_hook|крюк
 daylight_detector|датчик дневного света
 daylight_detector|датчик дневного света
calibrated_sculk_sensor|калиброванный скалк сенсор
 crafter|сборщик|крафтер
mace|булава|булаву
heavy_core|тяжёлое ядро
breeze_rod|стержень вихря
wind_charge|заряд ветра
bow|лук
crossbow|арбалет
arrow|стрела|стрелу|стрелы
shield|щит
fishing_rod|удочка|удочку
flint_and_steel|огниво
shears|ножницы
bucket|ведро
 compass|компас
 recovery_compass|компас восстановления
clock|часы
map|пустая карта|пустую карту
spyglass|подзорная труба|подзорную трубу
brush|кисть
lead|поводок
item_frame|рамка|рамку
 glow_item_frame|светящаяся рамка|светящуюся рамку
armor_stand|стойка для брони|стойку для брони
painting|картина|картину
flower_pot|цветочный горшок|горшок
bowl|миска|миску
 glass_bottle|бутылочка|пузырёк
fire_charge|огненный заряд
 firework_rocket|фейерверк
shulker_box|шалкеровый ящик|шалкер бокс
shulker_shell|панцирь шалкера
wolf_armor|волчья броня|волчью броню
armadillo_scute|щиток броненосца
 turtle_scute|щиток черепахи
 turtle_helmet|черепаший панцирь
trial_key|ключ испытаний
ominous_trial_key|зловещий ключ испытаний
'''.strip().splitlines():
 p=line.strip().split('|');add(*p)
materials={'wooden':('деревянный','деревянная','деревянную'),'stone':('каменный','каменная','каменную'),'iron':('железный','железная','железную'),'golden':('золотой','золотая','золотую'),'diamond':('алмазный','алмазная','алмазную'),'netherite':('незеритовый','незеритовая','незеритовую')}
for material,(m,f,a) in materials.items():
 for tool,noun,case in [('sword','меч','меч'),('axe','топор','топор'),('pickaxe','кирка','кирку'),('shovel','лопата','лопату'),('hoe','мотыга','мотыгу')]:
  add(material+'_'+tool,(m if noun==case else f)+' '+noun,(m if noun==case else a)+' '+case)
for material,m,f,plural in [('leather','кожаный','кожаная','кожаные'),('chainmail','кольчужный','кольчужная','кольчужные'),('iron','железный','железная','железные'),('golden','золотой','золотая','золотые'),('diamond','алмазный','алмазная','алмазные'),('netherite','незеритовый','незеритовая','незеритовые')]:
 for part,noun in [('helmet','шлем'),('chestplate','нагрудник'),('leggings','поножи'),('boots','ботинки')]:add(material+'_'+part,(plural if part in ('leggings','boots') else m)+' '+noun)
woods={'oak':('дубовый','дубовая','дубовые','дубовую'),'spruce':('еловый','еловая','еловые','еловую'),'birch':('берёзовый','берёзовая','берёзовые','берёзовую'),'jungle':('тропический','тропическая','тропические','тропическую'),'acacia':('акациевый','акациевая','акациевые','акациевую'),'dark_oak':('темнодубовый','темнодубовая','темнодубовые','темнодубовую'),'mangrove':('мангровый','мангровая','мангровые','мангровую'),'cherry':('вишнёвый','вишнёвая','вишнёвые','вишнёвую'),'bamboo':('бамбуковый','бамбуковая','бамбуковые','бамбуковую'),'crimson':('багровый','багровая','багровые','багровую'),'warped':('искажённый','искажённая','искажённые','искажённую')}
for wood,(m,f,pl,a) in woods.items():
 for suffix,name,form in [('planks','доски','pl'),('log','бревно','m'),('stairs','ступеньки','pl'),('slab','плита','f'),('fence','забор','m'),('fence_gate','калитка','f'),('door','дверь','f'),('trapdoor','люк','m'),('boat','лодка','f'),('button','кнопка','f'),('pressure_plate','нажимная плита','f'),('sign','табличка','f'),('hanging_sign','подвесная табличка','f')]:
  nomin={'m':m,'f':f,'pl':pl}[form]+' '+name; aliases=[]
  if form=='f':aliases.append(a+' '+(name[:-1]+'у' if name.endswith('а') else name))
  if suffix=='log':nomin='бревно '+{'oak':'дуба','spruce':'ели','birch':'берёзы','jungle':'тропического дерева','acacia':'акации','dark_oak':'тёмного дуба','mangrove':'мангрового дерева','cherry':'вишни','bamboo':'бамбука','crimson':'багрового дерева','warped':'искажённого дерева'}[wood]
  add(wood+'_'+suffix,nomin,*aliases)
colors={'white':'белый белая белые','orange':'оранжевый оранжевая оранжевые','magenta':'пурпурный пурпурная пурпурные','light_blue':'голубой голубая голубые','yellow':'жёлтый жёлтая жёлтые','lime':'лаймовый лаймовая лаймовые','pink':'розовый розовая розовые','gray':'серый серая серые','light_gray':'светло-серый светло-серая светло-серые','cyan':'бирюзовый бирюзовая бирюзовые','purple':'фиолетовый фиолетовая фиолетовые','blue':'синий синяя синие','brown':'коричневый коричневая коричневые','green':'зелёный зелёная зелёные','red':'красный красная красные','black':'чёрный чёрная чёрные'}
for color,forms in colors.items():
 m,f,pl=forms.split()
 for suffix,noun,form in [('wool','шерсть',f),('bed','кровать',f),('carpet','ковёр',m),('dye','краситель',m),('concrete_powder','сухой бетон',m),('terracotta','терракота',f),('glazed_terracotta','глазурованная терракота',f),('banner','флаг',m),('shulker_box','шалкеровый ящик',m),('candle','свеча',f)]:add(color+'_'+suffix,form+' '+noun)
TAGS={'planks':'любые доски','logs':'брёвна','logs_that_burn':'горючие брёвна','wool':'шерсть','stone_tool_materials':'камень для инструментов (напр. булыжник)','stone_crafting_materials':'камень для крафта (напр. булыжник)','wooden_slabs':'деревянные плиты','sand':'песок','coals':'уголь или древесный уголь','fishes':'рыба','small_flowers':'маленькие цветы','wooden_buttons':'деревянные кнопки','wooden_doors':'деревянные двери'}
def en(id):return lang.get('item.minecraft.'+id,lang.get('block.minecraft.'+id,id.replace('_',' ')))
def name(id):
 id=id.removeprefix('minecraft:');return ru.get(id,[en(id)])[0]
def ingredient(v):
 if isinstance(v,list):return ' или '.join(ingredient(i) for i in v)
 if 'item' in v:return name(v['item'])
 if 'tag' in v:
  t=v['tag'].removeprefix('minecraft:');return TAGS.get(t,'группа #'+t)
 raise ValueError(v)
rows=[]
for n in sorted(z.namelist()):
 if not n.startswith('data/minecraft/recipe/') or not n.endswith('.json'):continue
 d=json.loads(z.read(n)); t=d['type'].removeprefix('minecraft:'); r=d.get('result',{});id=r.get('id','').removeprefix('minecraft:') if isinstance(r,dict) else ''
 if not id:continue
 count=r.get('count',1);label=name(id);alias=list(dict.fromkeys([id,id.replace('_',' '),en(id),*ru.get(id,[])]));out=f'Результат: {label} ×{count}.'
 if t=='crafting_shaped':
  # include row pattern to disambiguate grid shapes
  key=d['key'];used=[]
  for k,v in key.items():used.append(k+' = '+ingredient(v))
  reply='Верстак: '+' / '.join(row.replace(' ','·') for row in d['pattern'])+'; '+', '.join(used)+'. «·» — пустая клетка. '+out;priority=0
 elif t=='crafting_shapeless':
  vals=collections.Counter(ingredient(i) for i in d['ingredients']);reply='Крафт в любом порядке: '+', '.join(str(v)+' × '+k for k,v in vals.items())+'. '+out;priority=1
 elif t=='smithing_transform':reply='Кузнечный стол: '+', '.join(ingredient(d[k]) for k in ('template','base','addition'))+'. '+out;priority=0
 elif t in ('smelting','blasting','smoking','campfire_cooking','stonecutting'):
  machine={'smelting':'Печь','blasting':'Плавильная печь','smoking':'Коптильня','campfire_cooking':'Костёр','stonecutting':'Камнерез'}[t];reply=machine+': '+ingredient(d['ingredient'])+'. '+out;priority={'smelting':2,'blasting':3,'smoking':3,'campfire_cooking':4,'stonecutting':2}[t]
 else:continue
 rows.append((id,priority,';'.join(alias),reply))
rows.sort(key=lambda r:(r[0],r[1],r[3]));target=root/'src/main/resources/assets/mcfriend/dialogue/recipes_1_21_1.tsv';target.parent.mkdir(parents=True,exist_ok=True)
target.write_text('\n'.join('\t'.join([id,alias,reply]) for id,_,alias,reply in rows)+'\n',encoding='utf-8');print(len(rows),'recipes',len(set(r[0] for r in rows)),'result items',len(ru),'Russian aliases')
