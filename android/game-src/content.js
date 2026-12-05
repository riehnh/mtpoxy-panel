const FISH_DB = {
  sardine_common: { name: 'Обычная сардина', rarity: 'common', baseValue: 1, desc: 'Самая обычная. Но своя.' },
  sardine_big: { name: 'Жирная сардина', rarity: 'common', baseValue: 2, desc: 'Питательная. Наверное.' },
  sardine_small: { name: 'Мелкая сардинка', rarity: 'common', baseValue: 1, desc: 'Совсем крошка.' },
  anchovy: { name: 'Анчоус', rarity: 'common', baseValue: 2, desc: 'Солёный, как судьба.' },
  sprat: { name: 'Шпрот', rarity: 'common', baseValue: 3, desc: 'Классика жанра.' },
  herring: { name: 'Сельдь', rarity: 'common', baseValue: 3, desc: 'Под шубой было бы лучше.' },
  goby: { name: 'Бычок', rarity: 'common', baseValue: 2, desc: 'Смотрит с укором.' },
  roach: { name: 'Плотва', rarity: 'common', baseValue: 3, desc: 'Ничего особенного.' },
  bream: { name: 'Лещ', rarity: 'common', baseValue: 4, desc: 'Широкий и важный.' },
  carp: { name: 'Карп', rarity: 'common', baseValue: 4, desc: 'Мечтает о пруде.' },
  sardine_shiny: { name: 'Блестящая сардина', rarity: 'uncommon', baseValue: 6, desc: 'Блестит под светом лампы.' },
  can_key: { name: 'Ржавый ключ', rarity: 'uncommon', baseValue: 8, desc: 'От чего он? Неизвестно.' },
  old_coin: { name: 'Старая монета', rarity: 'uncommon', baseValue: 10, desc: 'Кто-то потерял. Теперь ваша.' },
  mystery_meat: { name: 'Странное мясо', rarity: 'uncommon', baseValue: 12, desc: 'Лучше не спрашивать.' },
  tuna: { name: 'Тунец', rarity: 'uncommon', baseValue: 14, desc: 'Крупный. В банке не помещался.' },
  mackerel: { name: 'Скумбрия', rarity: 'uncommon', baseValue: 15, desc: 'С характером.' },
  pike: { name: 'Щука', rarity: 'uncommon', baseValue: 16, desc: 'Зубастая. Осторожно.' },
  catfish: { name: 'Сом', rarity: 'uncommon', baseValue: 18, desc: 'Усатый философ.' },
  eel: { name: 'Угорь', rarity: 'uncommon', baseValue: 20, desc: 'Скользкий тип.' },
  shell: { name: 'Ракушка', rarity: 'uncommon', baseValue: 22, desc: 'Может, внутри жемчуг?' },
  gold_sardine: { name: 'Золотая сардина', rarity: 'rare', baseValue: 40, desc: 'Настоящее золото? Нет, краска.' },
  ghost_fish: { name: 'Рыба-призрак', rarity: 'rare', baseValue: 50, desc: 'Полупрозрачная. Моргает.' },
  crystal_fish: { name: 'Кристальная рыба', rarity: 'rare', baseValue: 60, desc: 'Звенит при встряхивании.' },
  company_badge: { name: 'Значок компании', rarity: 'rare', baseValue: 70, desc: 'Логотип... какой-то компании.' },
  pearl: { name: 'Жемчужина', rarity: 'rare', baseValue: 90, desc: 'Круглая. Идеальная.' },
  swordfish: { name: 'Рыба-меч', rarity: 'rare', baseValue: 100, desc: 'Осторожно, острая.' },
  puffer: { name: 'Рыба-ёж', rarity: 'rare', baseValue: 110, desc: 'Надулась. Не трогать.' },
  angler: { name: 'Удильщик', rarity: 'rare', baseValue: 130, desc: 'Светится в темноте.' },
  octopus: { name: 'Осьминог', rarity: 'rare', baseValue: 150, desc: 'Восемь рук — восемь проблем.' },
  ancient_coin: { name: 'Древняя монета', rarity: 'rare', baseValue: 180, desc: 'Ей больше лет, чем компании.' },
  golden_anchor: { name: 'Золотой якорь', rarity: 'epic', baseValue: 400, desc: 'Тяжёлый. Очень.' },
  talking_fish: { name: 'Говорящая рыба', rarity: 'epic', baseValue: 500, desc: 'Говорит: "Отпусти меня".' },
  ceo_photo: { name: 'Фото директора', rarity: 'epic', baseValue: 700, desc: 'Он улыбается. Слишком.' },
  mermaid_scale: { name: 'Чешуя русалки', rarity: 'epic', baseValue: 900, desc: 'Переливается всеми цветами.' },
  kraken_ink: { name: 'Чернила кракена', rarity: 'epic', baseValue: 1100, desc: 'Чёрные-чёрные.' },
  sunken_ring: { name: 'Затонувшее кольцо', rarity: 'epic', baseValue: 1300, desc: 'Чьё-то обещание.' },
  trident: { name: 'Трезубец', rarity: 'epic', baseValue: 1600, desc: 'Похоже, настоящий.' },
  ghost_ship: { name: 'Корабль-призрак', rarity: 'epic', baseValue: 2000, desc: 'В банке?! Как?!' },
  forbidden_can: { name: 'Запретная банка', rarity: 'legendary', baseValue: 4000, desc: 'Внутри что-то шевелится.' },
  golden_fish: { name: 'Золотая рыбка', rarity: 'legendary', baseValue: 6000, desc: 'Исполняет одно желание. Может быть.' },
  leviathan: { name: 'Левиафан', rarity: 'legendary', baseValue: 9000, desc: 'Миниатюрный. Но левиафан.' },
  poseidon: { name: 'Статуэтка Посейдона', rarity: 'legendary', baseValue: 12000, desc: 'Смотрит прямо в душу.' },
  atlantis_key: { name: 'Ключ от Атлантиды', rarity: 'legendary', baseValue: 18000, desc: 'Дверь где-то есть.' },
  the_truth: { name: 'Истина', rarity: 'legendary', baseValue: 30000, desc: 'Вы не должны были это найти.' },
};
const RARITY_NAMES = { common: 'Обычная', uncommon: 'Необычная', rare: 'Редкая', epic: 'Эпическая', legendary: 'Легендарная' };
const TIER_POOLS = [
  { primary: ['sardine_common','sardine_big','sardine_small','anchovy','sprat','herring','goby','roach','bream','carp'], universal: ['sardine_shiny','can_key','old_coin'] },
  { primary: ['sardine_shiny','can_key','old_coin','mystery_meat','tuna','mackerel','pike','catfish','eel','shell'], universal: ['gold_sardine','ghost_fish','pearl'] },
  { primary: ['gold_sardine','ghost_fish','crystal_fish','company_badge','pearl','swordfish','puffer','angler','octopus','ancient_coin'], universal: ['golden_anchor','talking_fish','mermaid_scale'] },
  { primary: ['golden_anchor','talking_fish','ceo_photo','mermaid_scale','kraken_ink','sunken_ring','trident','ghost_ship'], universal: ['forbidden_can','golden_fish','leviathan','poseidon','atlantis_key','the_truth'] },
];
const TIERS = [
  { name: 'Базовая', cost: 5, hp: 10, baseMult: 1, emptyChance: 0.15 },
  { name: 'Средняя', cost: 60, hp: 22, baseMult: 6, emptyChance: 0.18 },
  { name: 'Люкс', cost: 800, hp: 35, baseMult: 30, emptyChance: 0.20 },
  { name: 'Элита', cost: 8000, hp: 50, baseMult: 120, emptyChance: 0.22 },
];
const PROLOGUE = {
  title: 'На сдачу',
  text: 'В пятницу вы с Мишей и Леной скинулись на две бутылки водки. На сдачу взяли шпроты. После первой бутылки Миша поддел крышку и уронил вилку: на шпротах лежала золотая рыбка. Она открыла рот и выдохнула пузырёк. На кухне пахнуло морем.\n\nУтром рыбка всё ещё была золотой. Скупщик с рынка заплатил за неё столько, сколько вы трое вместе не зарабатывали за неделю. Миша предложил обмыть удачу. Лена записала номер партии. Вы на выручку выкупили у киоска все оставшиеся банки.'
};
const STORY_THRESHOLDS = [3,6,10,15,20];
const LORE = [
  { title: 'Одна и та же пятница', text: 'В первой партии оказались обыкновенные шпроты и ржавый ключ. Миша уже подсчитывал убытки, когда Лена нашла под крышкой бумажный талон. Дата на нём совпадала с той пятницей, а адрес вёл на консервный завод «Сардинка». Такие талоны стали попадаться и в других банках. Лена разложила их по номерам и заметила, что они складываются в инструкцию для ночной смены.' },
  { title: 'Голос из жести', text: 'Миша продал очередную блестящую находку и на следующий день не пришёл. На телефон он отвечал, но каждый раз говорил одно и то же: «Я уже подхожу». В тот вечер из банки донеслось то же самое, его голосом. Лена сняла крышку до конца. Внутри была пуговица от Мишиной куртки. Вы убрали её в карман и пошли на завод.' },
  { title: 'Ночная смена', text: 'Ржавый ключ подошёл к боковой двери. В цехе никого не было, хотя конвейер работал. Под ним стояли ящики с адресами покупателей. На одном был ваш. Лена нашла журнал смены: после каждой проданной редкости завод мог забрать что-то у продавца. Сначала мелочь, потом голос или воспоминание, потом человека целиком. Скупщик покупал находки от имени завода.' },
  { title: 'Обратная сторона', text: 'За цехом была лестница под воду. Снизу Миша стучал по трубе три раза — так он обычно просил открыть дверь, когда забывал ключи. Вы попробовали спуститься, но на третьей ступени пол исчез. Лена сверила чертёж с талонами. Шлюз можно открыть с суши, если собрать шесть предметов из элитных партий. Их завод пустил в продажу, когда пытался спрятать следы аварии.' },
  { title: 'Последняя смена', text: 'Лена выдернула из шкафа бухгалтера последнюю страницу. Первая золотая рыбка числилась там как аванс. Завод заранее знал, кому её продаст и кто вернётся за следующей. Вы достали из кармана Мишину пуговицу и положили её на пульт. Из трубы ответили три удара. Пока шлюз закрыт, у вас ещё есть время решить, что делать с заводом.' },
];
const FINALE_CHOICES = [
  { id: 'destroy', name: 'Остановить завод', desc: 'Открыть шлюз и обесточить цех.', reward: '×3 доход навсегда', apply: s => { s.finaleMult = 3; }, color: '#a34d3e',
    epilogue: 'Когда конвейер замолчал, вода вытолкнула Мишу на бетон. В кармане у него нашлась вторая пуговица. Вы втроём переждали рассвет у проходной. Позже Лена нашла честного оптовика, и вы стали продавать улов сами. Банки, оставшиеся на складе, иногда стучат изнутри. Их вы открываете вместе.' },
  { id: 'join', name: 'Возглавить завод', desc: 'Вписать своё имя в журнал смены.', reward: '+50% удача навсегда', apply: s => { s.finaleLuck = 0.5; }, color: '#755a90',
    epilogue: 'Первым распоряжением вы вернули Мишу и вычеркнули из журнала адреса покупателей. Лена осталась проверить, выполнит ли завод приказ. К утру голоса в трубах стихли. Теперь редкие банки чаще попадают к вам, а в конце каждой ночной смены в журнале появляется новая пустая строка.' },
  { id: 'escape', name: 'Уйти втроём', desc: 'Вытащить Мишу и бросить ключи.', reward: '+10 ко всем авто-скоростям', apply: s => { s.finaleAuto = 10; }, color: '#3e8074',
    epilogue: 'Лена удерживала рычаг, пока вы тащили Мишу вверх по мокрой лестнице. На причале вы бросили шесть ключей в воду. Завод продолжил работать, но три ваших адреса исчезли из журнала. Теперь вы вскрываете оставшийся запас у Миши на кухне. Если по трубе стучат три раза, Миша первым идёт открывать.' },
];
const FINALE_TEXT = 'Шесть находок легли в пазы, и вода под лестницей ушла. Миша зовёт снизу. Лена держит рычаг шлюза. На пульте мигает лампа, а рядом лежат журнал смены и ключ от рубильника. Как вы закончите эту смену?';
const TREE = {
  tap: [
    { id: 'tap1', name: 'Сила тапа', desc: '+1 к силе тапа', maxLevel: 20, baseCost: 10, costGrowth: 1.6, req: [], effect: { tap: 1 } },
    { id: 'tap2', name: 'Крепкий палец', desc: '+50% к силе тапа', maxLevel: 10, baseCost: 500, costGrowth: 1.8, req: [{id:'tap1', lvl:5}], effect: { tapMult: 0.5 } },
    { id: 'tap3', name: 'Критический удар', desc: '+5% шанс двойного тапа', maxLevel: 10, baseCost: 2000, costGrowth: 2.0, req: [{id:'tap2', lvl:3}], effect: { crit: 0.05 } },
  ],
  luck: [
    { id: 'luck1', name: 'Чутьё', desc: '+2% к удаче', maxLevel: 15, baseCost: 100, costGrowth: 1.7, req: [], effect: { luck: 0.02 } },
    { id: 'luck2', name: 'Золотая банка', desc: '+10% шанс золотой банки', maxLevel: 5, baseCost: 3000, costGrowth: 2.2, req: [{id:'luck1', lvl:5}], effect: { goldenChance: 0.1 } },
    { id: 'luck3', name: 'Фортуна', desc: '+5% к удаче', maxLevel: 10, baseCost: 8000, costGrowth: 2.2, req: [{id:'luck2', lvl:2}], effect: { luck: 0.05 } },
  ],
  autoTap: [
    { id: 'at1', name: 'Авто-тап', desc: 'Включает авто-тап', maxLevel: 1, baseCost: 200, costGrowth: 1, req: [{id:'tap1', lvl:3}], effect: { autoTapUnlock: 1 } },
    { id: 'at2', name: 'Скорость', desc: '+20% скорость авто-тапа', maxLevel: 10, baseCost: 500, costGrowth: 1.8, req: [{id:'at1', lvl:1}], effect: { autoTapSpeed: 0.2 } },
    { id: 'at3', name: 'Двойной тап', desc: '+50% сила авто-тапа', maxLevel: 8, baseCost: 2500, costGrowth: 2.0, req: [{id:'at2', lvl:5}], effect: { autoTapPower: 0.5 } },
  ],
  autoOpen: [
    { id: 'ao1', name: 'Авто-открывашка', desc: 'Включает авто-открытие', maxLevel: 1, baseCost: 1500, costGrowth: 1, req: [{id:'at1', lvl:1}], effect: { autoOpenUnlock: 1 } },
    { id: 'ao2', name: 'Скорость', desc: '+20% скорость авто-открывашки', maxLevel: 10, baseCost: 4000, costGrowth: 2.0, req: [{id:'ao1', lvl:1}], effect: { autoOpenSpeed: 0.2 } },
    { id: 'ao3', name: 'Бонус продажи', desc: '+10% к цене авто-продажи', maxLevel: 8, baseCost: 12000, costGrowth: 2.1, req: [{id:'ao2', lvl:5}], effect: { autoSellBonus: 0.1 } },
  ],
  income: [
    { id: 'inc1', name: 'Наценка', desc: '+10% к цене рыбы', maxLevel: 15, baseCost: 150, costGrowth: 1.7, req: [], effect: { income: 0.1 } },
    { id: 'inc2', name: 'Опт', desc: '+25% к цене рыбы', maxLevel: 8, baseCost: 4000, costGrowth: 2.0, req: [{id:'inc1', lvl:5}], effect: { income: 0.25 } },
    { id: 'inc3', name: 'Монополия', desc: '+50% к цене рыбы', maxLevel: 5, baseCost: 20000, costGrowth: 2.5, req: [{id:'inc2', lvl:3}], effect: { income: 0.5 } },
  ],
};
const SHOP_ITEMS = [
  { id: 'pickle', name: 'Соленье', icon: '🥒', desc: '+25% удачи на следующую банку', baseCost: 100, growth: 1.5 },
  { id: 'voucher', name: 'Ваучер', icon: '🎫', desc: '+1 ваучер для тайны', baseCost: 250, growth: 1.8 },
  { id: 'double', name: 'Двойная добыча', icon: '✖️', desc: 'Следующая банка даст ×2 денег', baseCost: 500, growth: 2.0 },
  { id: 'instant', name: 'Мгновенное вскрытие', icon: '⚡', desc: 'Сразу открыть текущую банку', baseCost: 150, growth: 1.4 },
];