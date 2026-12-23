package eu.kastroguru.astrodiary.domain.humandesign

/**
 * What a transit means, in two parts that are read one after the other:
 *
 *   [general]  "saturn_moon"  what these two bring up together, whatever the aspect
 *   [byAspect] "saturn_90"    how that transiting body goes about it through this aspect
 *
 * Pairs of English to Bulgarian. No text names its planets or its aspect: the heading above it does.
 * The reader is addressed in the formal plural, as in the rest of the corpus.
 */
object TransitInterpretations {

    val general: Map<String, Pair<String, String>> = buildMap {
        fun p(k: String, en: String, bg: String) = put(k, en to bg)

        // ── SUN ──
        p("sun_sun",
            "A few days when the question is simply what you want. Your energy is easy to read, by you and by everyone else, so put your name on one thing and drop one you have been carrying out of politeness.",
            "Няколко дни, в които въпросът е прост: какво искате вие. Личи ви отдалече кога сте на място и кога се насилвате, затова застанете зад едно нещо с името си и оставете друго, което носите само от учтивост.")
        p("sun_moon",
            "What you want and what you need sit down at the same table. A plan that looked fine on paper may turn out to cost you your evenings, and this is when you notice. Speak about home while it is clear.",
            "Това, което искате, и това, от което имате нужда, сядат на една маса. План, който е изглеждал добре на хартия, може да се окаже, че ви взема вечерите, и точно сега го забелязвате. Говорете за дома, докато ви е ясно.")
        p("sun_mercury",
            "Your thoughts come out in order and people listen to the end. Send the message you have rewritten five times, ask the direct question, sign up for the talk. Just leave a gap for the answer.",
            "Мислите ви излизат подредени и хората ви изслушват докрай. Пратете писмото, което пренаписвате от седмица, задайте прекия въпрос, кажете името си пръв. Само оставете място и за отговора.")
        p("sun_venus",
            "You are easier to like than usual, and you like yourself a little more too. Good days for a date, a new haircut, a gift without an occasion. Say the kind thing out loud instead of assuming it is known.",
            "По-лесно ви харесват, а и вие се харесвате малко повече. Хубави дни за среща, нова прическа или подарък без повод. Кажете доброто на глас, вместо да разчитате, че се подразбира.")
        p("sun_mars",
            "The engine is running and it wants a road. Start the thing that needs courage, move your body, finish what has been dragging. With no road in front of it, the same heat goes into arguments over parking.",
            "Моторът работи и иска път. Захванете онова, за което трябва смелост, раздвижете се, довършете проточеното. Остане ли без път, същата жега отива в караници кой къде е паркирал.")
        p("sun_jupiter",
            "The ceiling lifts for a few days. Ask for more than you normally would, because you will sound as if you mean it. Check the price before saying yes to everything: generosity runs ahead of the wallet.",
            "Таванът се вдига за няколко дни. Поискайте повече от обичайното, защото ще звучите убедено. Преди да се съгласите с всичко, погледнете цената: щедростта сега тича пред портфейла.")
        p("sun_saturn",
            "The bill arrives for what you promised, and so does the credit for what you did. It feels heavier than it is. Do one overdue thing properly and watch the weight halve by evening.",
            "Идва сметката за обещаното, но и признанието за свършеното. Изглежда по-тежко, отколкото е. Свършете докрай едно закъсняло нещо и до вечерта тежестта ще е наполовина.")
        p("sun_uranus",
            "The usual route bores you before you have left the house. Change one thing on purpose: the hour, the place, the answer you always give. Otherwise the day will change something for you, without asking.",
            "Обичайният път ви омръзва, преди да сте излезли от вкъщи. Променете едно нещо нарочно: часа, мястото, отговора, който винаги давате. Иначе денят ще смени нещо вместо вас, без да пита.")
        p("sun_neptune",
            "The edges are soft. Music, water, sleep and prayer do more for you now than any list. Postpone the contract and the big verdict about yourself; you are seeing through fog, and fog is lovely but shows no distances.",
            "Очертанията омекват. Музиката, водата и сънят ви дават повече от всеки списък. Отложете договора и голямата присъда над себе си: гледате през мъгла, а тя е красива, но не показва разстоянията.")
        p("sun_pluto",
            "You see who holds the strings, and sometimes that it is you. A conversation can go straight to the bone. Say the true thing without using it as a weapon, and one old grip will loosen.",
            "Виждате кой дърпа конците, а понякога се оказва, че сте вие. Разговорът може да стигне направо до кокала. Кажете истината, без да удряте с нея, и една стара хватка ще се отпусне.")
        p("sun_chiron",
            "A sore spot gets some light: a remark, a photo, a room where you once felt unwelcome. Let it hurt for a minute instead of joking it away. Someone near you has the same bruise and will be glad you said it first.",
            "Светлината пада върху едно болно място: забележка, снимка, стая, в която някога не сте били желан. Оставете го да поболи минута, вместо да го обърнете на шега. Някой до вас има същата синина и ще се зарадва, че сте проговорили пръв.")
        p("sun_rahu",
            "You are pulled towards people and rooms where you have no experience and no name yet. Go anyway, even briefly. The slight embarrassment of a beginner is the sign you are facing the right way.",
            "Тегли ви към хора и места, където нямате нито опит, нито име. Идете, макар и за малко. Лекото неудобство на начинаещия показва, че гледате в правилната посока.")
        p("sun_lilith",
            "The part of you that does not ask for permission walks into the room first. You may hear yourself refuse something you have always accepted. Do not apologise at once; first see how the refusal sits with you.",
            "Първа в стаята влиза онази ваша част, която не иска разрешение. Може да се чуете как отказвате нещо, което винаги сте приемали. Не се извинявайте веднага, първо вижте как ви стои отказът.")

        // ── MOON ──
        p("moon_sun",
            "For a few hours your mood and your purpose point the same way, or you notice clearly that they do not. Do what lifts you, in small portions. It passes by tomorrow.",
            "За няколко часа настроението и волята ви гледат в една посока, или пък ясно усещате, че не гледат. Правете на малки порции онова, което ви повдига. До утре ще е минало.")
        p("moon_moon",
            "You are more yourself at home and less patient outside it. Eat something you loved as a child, call the person who knows your voice. Do not decide anything about the future on this mood.",
            "Вкъщи сте повече себе си, а навън по-малко търпелив. Хапнете нещо, което сте обичали като дете, обадете се на човека, който ви познава по гласа. За бъдещето не решавайте нищо с това настроение.")
        p("moon_mercury",
            "You talk with your stomach today. A chat over coffee will tell you more than the report, and you will remember tones rather than facts. Write down what you felt, and check the numbers tomorrow.",
            "Днес говорите със стомаха си. Разговор на кафе ще ви каже повече от отчета, а ще запомните тона, не фактите. Запишете какво сте усетили, числата проверете утре.")
        p("moon_venus",
            "A soft evening is within reach. Set the table nicely even if you are alone, wear the good shirt, let someone take care of you. The craving for sweets is really a craving for tenderness.",
            "Мека вечер ви е на една ръка разстояние. Подредете масата, дори да сте сам, облечете хубавата риза, оставете някого да се погрижи за вас. Гладът за сладко всъщност е глад за нежност.")
        p("moon_mars",
            "Your fuse is short for a few hours. Something small at home sets you off, usually something you have swallowed before. Clean, walk, chop wood; then say it in one sentence instead of ten.",
            "Фитилът ви е къс за няколко часа. Вкъщи ви пали нещо дребно, обикновено нещо, което вече сте преглъщали. Изчистете, повървете, насечете дърва, после го кажете с едно изречение вместо с десет.")
        p("moon_jupiter",
            "The heart is roomy today. You forgive more easily, laugh louder and cook for more people than are coming. Enjoy it, and put the bank card in another room.",
            "Сърцето е широко днес. Прощавате по-лесно, смеете се по-силно и готвите за повече хора, отколкото ще дойдат. Радвайте се, а банковата карта оставете в друга стая.")
        p("moon_saturn",
            "A quiet, slightly grey stretch. You feel who is missing and what is not finished. Do not take it for the truth about your life: wash the dishes, go to bed early, and see how it looks in the morning.",
            "Тихи, леко сиви часове. Усещате кой липсва и какво не е довършено. Не го вземайте за истината за живота си: измийте чиниите, легнете рано и вижте как изглежда на сутринта.")
        p("moon_uranus",
            "Your mood jumps like a bird on a wire. Plans change at the door, and a sudden call can make the day. Leave the evening open; whatever you nail down now will come loose anyway.",
            "Настроението ви подскача като птица по жица. Плановете се сменят на вратата, а неочаквано обаждане може да направи деня. Оставете вечерта свободна, закованото сега и без това ще се разхлаби.")
        p("moon_neptune",
            "You soak up other people's feelings like bread in soup. Before you decide that you are sad, ask whose sadness it is. A bath, a film and an early night work better than explanations.",
            "Попивате чуждите чувства като хляб в супа. Преди да решите, че сте тъжен, попитайте чия е тъгата. Вана, филм и ранно лягане помагат повече от обясненията.")
        p("moon_pluto",
            "A feeling comes up from the cellar, bigger than the occasion. Jealousy, an old hurt, the need to know everything. Do not check anyone's phone; ask yourself what you are afraid of losing.",
            "От мазето се качва чувство, по-голямо от повода. Ревност, стара обида, нужда да знаете всичко. Не ровете в чужд телефон, а се попитайте какво ви е страх да не загубите.")
        p("moon_chiron",
            "A small thing stings more than it should. You are touchy exactly where you were once left alone. Be to yourself the adult who was not there then, even if only with a cup of tea.",
            "Нещо дребно боли повече, отколкото заслужава. Чувствителен сте точно там, където някога са ви оставили сам. Бъдете за себе си възрастният, който тогава е липсвал, пък било и само с чаша чай.")
        p("moon_rahu",
            "You are hungry for something you cannot name, so you scroll, shop or nibble. Under the restlessness there is a real wish. Give it ten quiet minutes and it will tell you its name.",
            "Гладен сте за нещо, което не можете да назовете, и затова ровите в телефона, пазарувате или хапвате. Под неспокойствието има истинско желание. Дайте му десет тихи минути и то ще си каже името.")
        p("moon_lilith",
            "You have no wish to be nice this evening. Whatever you usually swallow to keep the peace sticks in your throat. Be alone a little, or say no early, before it comes out with teeth.",
            "Тази вечер не ви се иска да сте мил. Онова, което обикновено преглъщате заради мира, засяда в гърлото. Побъдете малко сам или откажете навреме, преди отказът да е излязъл със зъби.")

        // ── MERCURY ──
        p("mercury_sun",
            "People want your opinion, and you have one. Talks, papers and short trips move along. Put the main thing in the first sentence; these days nobody reads as far as the third.",
            "Хората питат за мнението ви, а вие имате такова. Разговори, документи и кратки пътувания вървят. Сложете важното в първото изречение, тези дни до третото никой не стига.")
        p("mercury_moon",
            "You finally find words for something you have only felt. Tell the person it concerns, not the three friends around them. A conversation with family can clear up an old misunderstanding in ten minutes.",
            "Най-после намирате думи за нещо, което само сте усещали. Кажете го на човека, за когото се отнася, а не на трима приятели около него. Разговор със семейството може да изчисти старо недоразумение за десет минути.")
        p("mercury_mercury",
            "Your head is quick and so is your inbox. Good for learning, bargaining, fixing the wording, closing small tasks by the dozen. Read everything once more before sending: speed eats the commas and sometimes the sense.",
            "Главата ви работи бързо, пощата също. Време за учене, пазарене, поправяне на формулировки и отмятане на дребни задачи с дузини. Прочетете още веднъж, преди да пратите: бързината изяжда запетаите, а понякога и смисъла.")
        p("mercury_venus",
            "You find the pleasant way to say it. Write the letter, make up after a silence, bargain with a smile. A compliment you give now will be remembered longer than you think.",
            "Намирате приятния начин да го кажете. Напишете писмото, сдобрете се след мълчанието, пазарете се с усмивка. Комплимент, даден сега, ще се помни по-дълго, отколкото си мислите.")
        p("mercury_mars",
            "Your tongue is faster than your brakes. Perfect for defending an idea or getting a straight answer, dangerous in the family chat. If you wrote it in anger, leave it in drafts until morning.",
            "Езикът ви е по-бърз от спирачките. Чудесно е, когато защитавате идея или търсите ясен отговор, и опасно в семейния чат. Ако сте го написали ядосан, оставете го в чернови до сутринта.")
        p("mercury_jupiter",
            "You see the whole picture and talk about it with appetite. Good for a course, a pitch, a plan for a journey. The details have stayed at the bottom of the page, so go and collect them before you promise a date.",
            "Виждате цялата картина и говорите за нея с апетит. Хубаво е за курс, за представяне на идея, за план за пътуване. Подробностите са останали най-долу на страницата, идете да ги съберете, преди да обещаете срок.")
        p("mercury_saturn",
            "The mind slows down and sees the mistake. Read the contract, do the accounts, study the hard chapter. If your thoughts turn gloomy, notice that they are thorough rather than true.",
            "Умът забавя ход и вижда грешката. Прочетете договора, направете сметките, научете трудната глава. Ако мислите ви натежат, забележете, че са старателни, което не значи, че са верни.")
        p("mercury_uranus",
            "Ideas arrive sideways, in the shower or halfway through someone else's sentence. Catch them on paper, because they do not come twice. One in five is brilliant; you will know which one next week.",
            "Идеите идват отстрани, под душа или насред чуждо изречение. Хващайте ги на хартия, втори път не минават. Една на пет е гениална, коя точно ще разберете другата седмица.")
        p("mercury_neptune",
            "Facts blur and images sharpen. Wonderful for poetry, music and listening to someone who cannot explain. Not for signing things: confirm the address, the time and the sum, twice.",
            "Фактите се размиват, а образите се изострят. Прекрасно е за стихове, музика и за изслушване на човек, който не може да обясни. За подписи не е: потвърдете адреса, часа и сумата по два пъти.")
        p("mercury_pluto",
            "You ask the question everyone has been avoiding. You can find the missing document, the real reason, the thread in the tangle. Having found it, you do not have to use it against anyone.",
            "Задавате въпроса, който всички заобикалят. Можете да откриете липсващия документ, истинската причина, края на оплетената нишка. Намереното не е нужно да се използва срещу никого.")
        p("mercury_chiron",
            "A word hits an old place: a grade, an accent, being interrupted. Notice how fast you go silent or start proving yourself. Try saying the unfinished sentence now, calmly, to somebody who listens.",
            "Една дума удря старо място: оценка, акцент, прекъснато изречение. Забележете колко бързо млъквате или почвате да се доказвате. Опитайте да довършите онова изречение сега, спокойно, пред някого, който слуша.")
        p("mercury_rahu",
            "A conversation opens a door you had not seen: a stranger, an advert, a remark in passing. Write back the same day. You do not need to understand the field yet, only to ask the first silly question.",
            "Един разговор отваря врата, която не сте виждали: непознат, обява, реплика между другото. Отговорете още същия ден. Не е нужно да разбирате от темата, стига да зададете първия глупав въпрос.")
        p("mercury_lilith",
            "You say what is not said at this table. It may come out as dark humour or as a plain truth in the wrong company. Choose your listener and it will clear the air instead of poisoning it.",
            "Казвате онова, което на тази маса не се казва. Може да излезе като черен хумор или като гола истина пред неподходящи хора. Изберете кой ви слуша и думите ще проветрят, вместо да отровят.")

        // ── VENUS ──
        p("venus_sun",
            "You are noticed, and warmly. Ask for the favour, go to the party, have your picture taken. If you find yourself buying affection with gifts or agreement, stop: this week you get it for free.",
            "Забелязват ви, и то с топлина. Помолете за услугата, идете на празника, снимайте се. Хванете ли се, че купувате обич с подаръци или съгласие, спрете: тези дни я получавате даром.")
        p("venus_moon",
            "Tenderness comes home. Someone cooks for you, or you find the right blanket and the right silence. A good moment to say what makes you feel loved, since the other person really cannot guess.",
            "Нежността се прибира вкъщи. Някой ви сготвя или пък намирате точното одеяло и точното мълчание. Хубав момент да кажете какво ви кара да се чувствате обичан, другият наистина няма как да се досети.")
        p("venus_mercury",
            "Sweet talk works in both directions. Flirt, negotiate, thank people properly, choose the words for an invitation. You charm even the clerk, so take the difficult errand with you.",
            "Сладката дума работи и в двете посоки. Флиртувайте, договаряйте, благодарете както трябва, подберете думите за поканата. Очаровате дори служителя на гишето, така че вземете със себе си и трудната задача.")
        p("venus_venus",
            "Your taste is sharp: you know what is beautiful, what is worth the money and who is good for you. Rearrange a room or a relationship accordingly. What you merely put up with looks suddenly expensive.",
            "Вкусът ви е точен: знаете кое е красиво, кое си струва парите и кой ви понася. Преподредете според това стаята, а и отношенията. Онова, което само търпите, изведнъж изглежда скъпо.")
        p("venus_mars",
            "There is a spark, and you feel it in the skin. Wanting and being wanted meet easily; make the first move and make it gracefully. With no one to aim it at, dance, paint, or seduce your own project.",
            "Има искра и я усещате с кожата си. Да искате и да ви искат се срещат лесно, направете първата крачка и я направете красиво. Ако няма към кого, танцувайте, рисувайте, ухажвайте собствения си проект.")
        p("venus_jupiter",
            "Pleasant things come in larger portions. Invitations, money that arrives in time, people glad to see you. Say yes to the feast and no to the third shopping bag.",
            "Приятните неща идват на по-едри порции. Покани, пари, дошли навреме, хора, които ви се радват. На трапезата кажете „да“, на третата пазарска торба кажете „не“.")
        p("venus_saturn",
            "You see love without its make-up. One bond turns out to be solid, another was only a habit. Do something lasting for the solid one: a promise with a date, a repaired chair, an honest budget.",
            "Виждате любовта без грим. Една връзка се оказва здрава, друга е била само навик. За здравата направете нещо трайно: обещание с дата, поправен стол, честен бюджет.")
        p("venus_uranus",
            "You like someone or something quite unlike your type. Attraction flares quickly and may leave the same way. Enjoy the surprise and hold off on the tattoo and the joint loan.",
            "Харесва ви човек или нещо съвсем извън вашия вкус. Привличането пламва бързо и може да си тръгне също така. Радвайте се на изненадата, а с татуировката и общия кредит почакайте.")
        p("venus_neptune",
            "Everything is a little like in a film. You can fall in love with a face, a song, a city at dusk. Keep the magic and keep your eyes open: ask one practical question before you give your heart or your money.",
            "Всичко е малко като на кино. Можете да се влюбите в лице, в песен, в град по здрач. Пазете магията, но и очите си отворени: преди да дадете сърце или пари, задайте един практичен въпрос.")
        p("venus_pluto",
            "Half measures do not interest you. You want the whole person, the real answer, the thing itself. Passion is welcome; keeping score of who loves more is what spoils it.",
            "Половинчатото не ви интересува. Искате целия човек, истинския отговор, самото нещо. Страстта е добре дошла, разваля я воденето на сметка кой обича повече.")
        p("venus_chiron",
            "You remember an occasion on which you were not chosen. The old feeling sits next to you even at a nice dinner. Let someone be good to you now without testing whether they mean it.",
            "Сещате се за случай, в който не са избрали вас. Старото чувство сяда до вас дори на хубава вечеря. Оставете някого да бъде добър с вас, без да проверявате дали е искрен.")
        p("venus_rahu",
            "You are drawn to a new circle, another taste, a person from a different world. Something in it is ahead of you on your own road. Go to the exhibition, taste the dish, accept the introduction.",
            "Тегли ви към нов кръг, друг вкус, човек от различен свят. Нещо в него е по-напред по вашия собствен път. Идете на изложбата, опитайте ястието, приемете запознанството.")
        p("venus_lilith",
            "You stop dressing your wishes up. What you want may surprise you, and it may not suit the picture others have of you. You need not act on it today, but do not pretend you did not see it.",
            "Преставате да обличате желанията си прилично. Това, което искате, може да изненада и вас, и да не пасва на представата на другите. Не е нужно да го правите днес, но не се правете, че не сте го видели.")

        // ── MARS ──
        p("mars_sun",
            "About a week of extra fuel. You start before you have finished your coffee and slow people drive you mad. Give the energy a target with an end date, or it will find one by itself, usually your boss.",
            "Около седмица с повече гориво. Тръгвате, преди да сте си допили кафето, а бавните хора ви влудяват. Дайте на силата цел с краен срок, иначе сама ще си намери, най-често шефа ви.")
        p("mars_moon",
            "Feelings come up hot and at home first. You defend your people, your space, your plate. Ask for what you need before you are furious about not getting it.",
            "Чувствата излизат горещи, и то първо вкъщи. Браните своите хора, своето място, своята чиния. Поискайте каквото ви трябва, преди да сте бесен, че не сте го получили.")
        p("mars_mercury",
            "You think in short sentences and win most arguments, including those you did not need. Use it for the hard phone call and the stubborn text. While driving and writing, slow down by a third.",
            "Мислите с къси изречения и печелите повечето спорове, включително излишните. Използвайте го за трудния разговор и за инатестия текст. На пътя и на клавиатурата намалете с една трета.")
        p("mars_venus",
            "Desire stops waiting politely. You call first, choose the bolder colour, buy the ticket. Where two people want different things it can spark, so say what you would like before you take offence.",
            "Желанието спира да чака възпитано. Обаждате се пръв, избирате по-смелия цвят, купувате билета. Ако двама искат различни неща, може и да прехвърчат искри, затова кажете какво ви се иска, преди да сте се обидили.")
        p("mars_mars",
            "Your own way of fighting comes under the lamp: too early, too late or against the wrong person. The body wants to work. Take on something physical and finish it, and the anger will turn out to have been unspent strength.",
            "Под лампата е начинът, по който се борите: твърде рано, твърде късно или с погрешния човек. Тялото иска работа. Захванете нещо физическо и го довършете, и ще излезе, че гневът е бил неизхарчена сила.")
        p("mars_jupiter",
            "You believe you can do it, and belief is half the job. Apply, compete, set off. The other half is the calendar: you are about to promise three times more than fits in a week.",
            "Вярвате, че можете, а вярата е половината работа. Кандидатствайте, състезавайте се, тръгнете. Другата половина е календарът: на път сте да обещаете три пъти повече, отколкото се събира в една седмица.")
        p("mars_saturn",
            "One foot on the pedal, the other on the brake. Forcing it only burns the clutch. Pick the dullest, hardest part of the job and do it in even strokes; this week patience is the stronger muscle.",
            "Единият крак е на газта, другият на спирачката. Насилването само пали съединителя. Вземете най-скучната и най-тежката част от работата и я карайте равномерно, тази седмица търпението е по-силният мускул.")
        p("mars_uranus",
            "Sudden moves, sharp turns, a door slammed or finally opened. You can break a habit in one afternoon. Mind the tools, the kitchen knife and the kerb: your hands are ahead of your eyes.",
            "Резки движения, остри завои, врата, която се затръшва или най-после се отваря. Можете да счупите навик за един следобед. Пазете се от инструменти, кухненски ножове и бордюри: ръцете ви изпреварват очите.")
        p("mars_neptune",
            "You push and it gives way like sand. Strength leaks where the aim is unclear. Fight for somebody weaker, swim, make music; and if you feel tired, rest without calling it laziness.",
            "Натискате, а то поддава като пясък. Силата изтича там, където целта е неясна. Застъпете се за някого по-слаб, плувайте, свирете, а ако сте уморен, почивайте, без да го наричате мързел.")
        p("mars_pluto",
            "You have the strength to move something that has not moved for years. It goes well when you know exactly why, and badly when you only want to win. Leave the other person a way out of the room.",
            "Имате сила да поместите нещо, което не е мърдало от години. Става добре, когато знаете точно защо, и зле, когато искате само да победите. Оставете на другия откъде да излезе от стаята.")
        p("mars_chiron",
            "Somebody pokes the place where you once could not defend yourself, and you react for that time too. Count to three. Then stand up for yourself today, at today's size, not at the size of the old story.",
            "Някой бърка точно там, където някога не сте могли да се защитите, и вие отвръщате и за тогава. Пребройте до три. После се защитете за днес, колкото е днешното, а не колкото е старата история.")
        p("mars_rahu",
            "You are in a hurry to get somewhere new, before anyone has given you a map. Take the first step, not the whole flight of stairs. Beginner's courage is useful; beginner's debts are not.",
            "Бързате към нещо ново, преди някой да ви е дал карта. Направете първата крачка, не цялото стълбище. Смелостта на начинаещия върши работа, дълговете на начинаещия не.")
        p("mars_lilith",
            "Being obedient becomes physically difficult. You may slam the table over something you have tolerated for years. The anger is right about the subject and wrong about the volume.",
            "Да бъдете послушен ви става физически трудно. Може да ударите по масата за нещо, което търпите от години. Гневът е прав за темата и бърка само силата на звука.")

        // ── JUPITER ──
        p("jupiter_sun",
            "For several weeks people see more in you than you see in yourself. Accept the offer that feels one size too big. What grows now is what you feed, and that includes the waistline and the promises.",
            "Няколко седмици хората виждат у вас повече, отколкото вие самият. Приемете предложението, което ви изглежда с един номер по-голямо. Сега расте каквото храните, включително коремът и обещанията.")
        p("jupiter_moon",
            "Home gets wider: guests, a move, a baby in the family, more air between people. You feel safe enough to be generous. Let others look after you too, instead of only filling plates.",
            "Домът се разширява: гости, преместване, бебе в рода, повече въздух между хората. Чувствате се достатъчно спокоен, за да сте щедър. Оставете и другите да се погрижат за вас, вместо само вие да пълните чиниите.")
        p("jupiter_mercury",
            "The mind wants a bigger room. Enrol, publish, learn the language, find a teacher. You talk convincingly, so make sure that you have also read to the end.",
            "Умът иска по-голяма стая. Запишете се, публикувайте, учете езика, намерете си учител. Говорите убедително, погрижете се само да сте прочели и докрай.")
        p("jupiter_venus",
            "A pleasant stretch for love and money, in which things come because you are in a good mood and not the other way round. Celebrate, meet people, name your price. Only do not mistake comfort for happiness.",
            "Приятно време за любов и пари: нещата идват, защото сте в добро настроение, а не обратното. Празнувайте, запознавайте се, кажете си цената. Само не бъркайте удобството с щастие.")
        p("jupiter_mars",
            "Your efforts meet a tailwind. The thing you push actually moves, so push something worth it. Win generously: the people you overtake this month are the ones you will need next year.",
            "Усилията ви хващат попътен вятър. Каквото бутате, тръгва, затова бутайте нещо, което си струва. Побеждавайте щедро: хората, които изпреварвате този месец, ще ви трябват догодина.")
        p("jupiter_jupiter",
            "You take stock of what you believe in and how far it has brought you. A chapter of about twelve years sets its tone in moments like this. Choose a horizon, not a to-do list.",
            "Правите равносметка в какво вярвате и докъде ви е довело. В такива моменти се задава тонът на глава от около дванадесет години. Изберете си хоризонт, не списък със задачи.")
        p("jupiter_saturn",
            "Hope sits down with the accountant. You see which dream can carry weight and which was only pretty. Enlarge what already works; this is how a side job becomes a trade.",
            "Надеждата сяда на една маса със счетоводителя. Виждате коя мечта издържа тежест и коя е била само красива. Разширете това, което вече работи, така страничното занимание става занаят.")
        p("jupiter_uranus",
            "A window opens where there was a wall. An odd offer, a lucky meeting, a sudden free month. Such chances do not repeat politely, so decide quickly, and pack light.",
            "Там, където имаше стена, се отваря прозорец. Странно предложение, щастлива среща, внезапно свободен месец. Такива шансове не чакат учтиво втори път, решавайте бързо и тръгвайте с малко багаж.")
        p("jupiter_neptune",
            "Faith grows, and so do illusions. You are ready to give, to help, to believe in people. Give time and attention freely, and money only after you have seen the papers.",
            "Вярата расте, илюзиите също. Готов сте да давате, да помагате, да вярвате на хората. Време и внимание давайте щедро, а пари едва след като сте видели документите.")
        p("jupiter_pluto",
            "Your influence grows, quietly but noticeably. You can raise money, win over the person who decides, turn an ending into capital. Ask what this power is for, before it answers on its own.",
            "Влиянието ви расте, тихо, но осезаемо. Можете да намерите средства, да спечелите човека, който решава, да превърнете един край в капитал. Попитайте се за какво ви е тази сила, преди тя да си е отговорила сама.")
        p("jupiter_chiron",
            "What once made you feel smaller becomes something you can teach. A good teacher, a journey or a book can put the pain in a larger picture. It does not vanish, but there is more room around it.",
            "Онова, което някога ви е смалявало, се превръща в нещо, на което можете да учите другите. Добър учител, пътуване или книга слагат болката в по-голяма картина. Тя не изчезва, но около нея има повече място.")
        p("jupiter_rahu",
            "A door opens in the direction you are a little afraid of. Help arrives from people you have only just met. Say yes to the invitation, and leave the need to be the expert at home.",
            "Отваря се врата точно натам, накъдето малко ви е страх. Помощ идва от хора, с които току-що сте се запознали. Приемете поканата, а нуждата да сте най-знаещият оставете вкъщи.")
        p("jupiter_lilith",
            "What you were told was \"too much\" in you gets a stage. Your refusal to fit in may even bring followers. Enjoy the freedom and watch the moment when it turns into a sermon.",
            "Онова, за което са ви казвали, че е „прекалено“, получава сцена. Отказът ви да се вместите може дори да събере последователи. Радвайте се на свободата и следете кога започва да звучи като проповед.")

        // ── SATURN ──
        p("saturn_sun",
            "For a while life asks: is this really yours? Whatever you keep up only for show gets heavy; whatever is truly yours gets a spine. Fewer things, done properly, and the respect you earn now will last.",
            "За известно време животът пита: това наистина ли е ваше? Каквото поддържате само за пред хората, натежава, а истински вашето получава гръбнак. По-малко неща, но както трябва, и уважението, спечелено сега, остава.")
        p("saturn_moon",
            "Your feelings go quieter and more serious, and home asks for work: a repair, an ageing parent, a talk put off for years. You may feel alone even in company. It is not a verdict, it is a season for thicker walls and fewer guests.",
            "Чувствата ви стават по-тихи и по-сериозни, а домът иска работа: ремонт, остаряващ родител, разговор, отлаган с години. Може да ви е самотно и сред хора. Това не е присъда, а сезон за по-дебели стени и по-малко гости.")
        p("saturn_mercury",
            "The mind grows stricter. Exams, contracts and long texts are done now, by sitting down and not by inspiration. Do not believe the voice that says you are slow; you are being exact.",
            "Умът става по-строг. Изпити, договори и дълги текстове се правят сега, със седене, а не с вдъхновение. Не вярвайте на гласа, който ви казва, че сте бавен: просто сте точен.")
        p("saturn_venus",
            "Love and money are checked for cracks. You find out who stays when there is nothing to celebrate, and what you can do without. A bond that comes through this no longer needs proving.",
            "Любовта и парите минават проверка за пукнатини. Разбирате кой остава, когато няма какво да се празнува, и без какво можете. Връзка, която мине оттук, повече няма какво да доказва.")
        p("saturn_mars",
            "You press the accelerator and the car answers late. It annoys you, and it teaches you to spend strength like money. Train, build, dig slowly; a year from now you will be standing on this.",
            "Натискате газта, а колата отговаря със закъснение. Дразни ви, но ви учи да харчите силата си като пари. Тренирайте, градете, копайте бавно, след година ще стоите върху това.")
        p("saturn_jupiter",
            "Someone cuts the budget of your optimism. The plan shrinks to what can really be done, and becomes better for it. Keep the direction and change the scale.",
            "Някой орязва бюджета на оптимизма ви. Планът се свива до това, което наистина може да стане, и печели от това. Запазете посоката, сменете мащаба.")
        p("saturn_saturn",
            "An examination set by your own past. About every seven years life checks whether the walls you have built still hold you or only hold you back. Keep what has earned its place, and take down the rest yourself, before it falls.",
            "Изпит, съставен от собственото ви минало. На всеки седем години животът проверява дали стените, които сте вдигнали, още ви държат, или само ви задържат. Запазете каквото си е заслужило мястото, останалото съборете сам, преди да е паднало.")
        p("saturn_uranus",
            "The wish to break free meets the rent. You will not get far by smashing everything, nor by putting up with it. Plan the escape like an engineer: a date, a reserve, a first beam.",
            "Желанието да се освободите среща наема. Няма да стигнете далеч нито като разбиете всичко, нито като търпите. Планирайте бягството като инженер: дата, резерв, първа греда.")
        p("saturn_neptune",
            "The fog gets an outline. A dream asks for a deadline, and a disappointment turns out to be merely clear sight. Take one vague wish and give it an hour every day.",
            "Мъглата добива очертания. Мечтата иска срок, а едно разочарование се оказва просто ясно виждане. Вземете едно неясно желание и му дайте по час на ден.")
        p("saturn_pluto",
            "You meet something you cannot control: an institution, an illness in the family, a debt, a fear. You find that there is more strength in you than you thought, and that it is quiet. Let go of what has already ended.",
            "Срещате нещо, което не зависи от вас: институция, болест в семейството, дълг, страх. Откривате, че силата у вас е повече, отколкото сте мислили, и че е тиха. Пуснете онова, което вече е свършило.")
        p("saturn_chiron",
            "The old wound asks for a schedule instead of tears: the appointment, the exercise, the honest talk. You are not the child to whom it happened. The care you give now is slow, and it holds.",
            "Старата рана иска не сълзи, а график: записан час, упражнение, честен разговор. Вече не сте детето, на което се е случило. Грижата, която давате сега, е бавна и държи.")
        p("saturn_rahu",
            "Your future presents its requirements. The new road turns out to have an entrance exam, fees and early mornings. Whoever stays on it now is no longer dreaming about it but walking it.",
            "Бъдещето ви представя изискванията си. Оказва се, че новият път има приемен изпит, такса и ранни сутрини. Който остане на него сега, вече не мечтае, а върви.")
        p("saturn_lilith",
            "You run into a rule that was not written for you. Shame may try to put you back in your place. Work out which boundary is truly yours, state it once, and stop explaining it.",
            "Блъскате се в правило, което не е писано за вас. Срамът може да се опита да ви върне на мястото ви. Разберете коя граница наистина е ваша, заявете я веднъж и спрете да я обяснявате.")

        // ── URANUS ──
        p("uranus_sun",
            "Over a year or so you outgrow your own name tag. Work, look, address, the way you introduce yourself: something of this will be different. If you choose the change yourself, it will come as freedom and not as an accident.",
            "За около година израствате собствената си табелка. Работа, външност, адрес, начинът, по който се представяте: нещо от това ще е друго. Ако сам изберете промяната, ще дойде като свобода, а не като произшествие.")
        p("uranus_moon",
            "The floor at home moves. You no longer calm down with what used to calm you, and closeness needs more air than before. Do not take restlessness for a lack of love; ask for space before you run for it.",
            "Подът вкъщи се мести. Старите утешения вече не ви успокояват, а близостта иска повече въздух отпреди. Не вземайте неспокойствието за липса на обич: поискайте пространство, преди да сте хукнали за него.")
        p("uranus_mercury",
            "Your thinking changes its operating system. What seemed obvious last year sounds odd now, and strange books make sense. Sleep more, since the wires are hot, and write by hand at least sometimes.",
            "Мисленето ви сменя операционната си система. Очевидното отпреди година сега звучи странно, а чудатите книги се оказват ясни. Спете повече, защото жиците са нагрети, и поне понякога пишете на ръка.")
        p("uranus_venus",
            "Your heart does not consult your calendar. You may fall for someone unlikely, or need air in the love you have. What is alive will bear new rules; what was only arranged will come apart.",
            "Сърцето ви не се съветва с календара. Може да се влюбите в неочакван човек или да ви потрябва въздух в любовта, която имате. Живото ще понесе нови правила, само нагласеното ще се разпадне.")
        p("uranus_mars",
            "You cannot be led on a short rein. You quit, start on your own, take up a sport you never imagined. The courage is real; keep a helmet, a contract and one night's sleep between the impulse and the leap.",
            "Не можете да ходите на къса каишка. Напускате, започвате на своя глава, захващате спорт, който не сте си представяли. Смелостта е истинска, но между импулса и скока сложете каска, договор и една проспана нощ.")
        p("uranus_jupiter",
            "Luck behaves strangely: it knocks on the wrong door and it turns out to be yours. Travel without a full plan, study something useless, say yes to the odd one out. Keep some money for the way back.",
            "Късметът се държи странно: чука на грешната врата, а тя се оказва вашата. Пътувайте без пълен план, учете нещо безполезно, съгласете се с най-чудатото. Оставете си пари за връщане.")
        p("uranus_saturn",
            "Something you thought was permanent shows a crack: a post, a rule, a way of being responsible. Let some light through it before you plaster it over. You can keep the duty and change the form.",
            "В нещо, което сте смятали за вечно, се появява пукнатина: пост, правило, начин да бъдете отговорен. Оставете през нея да влезе светлина, преди да я замажете. Дългът може да остане, а формата да се смени.")
        p("uranus_uranus",
            "Your whole generation feels it, but you live it in your own kitchen. You ask where you disappeared to between the obligations. Bring back one freedom you had at twenty, in the size that suits you now.",
            "Усеща го цялото ви поколение, но вие го живеете в собствената си кухня. Питате се къде сте се изгубили между задълженията. Върнете си една свобода от двадесетте, в размера, който ви става сега.")
        p("uranus_neptune",
            "An old dream wakes with a jolt, or an old illusion ends in one day. You see what you had been believing out of habit. Clear, a little cold, and very refreshing.",
            "Стара мечта се събужда рязко или пък стара илюзия свършва за един ден. Виждате в какво сте вярвали по навик. Ясно е, малко студено и много освежаващо.")
        p("uranus_pluto",
            "The deep layers shift, and something you held under a lid gets out. It may look like a crisis and turn out to be a release. Do not rebuild the lid; decide what you would like to do with the strength.",
            "Дълбоките пластове се разместват и нещо, държано под капак, излиза. Може да изглежда като криза, а да се окаже освобождаване. Не правете нов капак, решете какво искате да правите със силата.")
        p("uranus_chiron",
            "The pain you had got used to suddenly has another explanation. One conversation or one unexpected method can turn the story round. You are not obliged to stay the person with that wound.",
            "Болката, с която сте свикнали, изведнъж получава друго обяснение. Един разговор или неочакван начин може да обърне историята. Не сте длъжен да останете човекът с тази рана.")
        p("uranus_rahu",
            "The road changes its lane without a signal. A meeting, a dismissal or an offer pushes you exactly where you would not have dared to go alone. Look at the direction, not at the jolt.",
            "Пътят сменя платното без мигач. Среща, уволнение или предложение ви бутва точно натам, където сам не бихте посмели. Гледайте посоката, а не друсането.")
        p("uranus_lilith",
            "You are done with being convenient. What you have hidden for the sake of peace wants out in daylight, and it does not ask how it looks. Free yourself without setting fire to the house you will go on living in.",
            "Приключихте с това да сте удобен. Скритото заради мира иска на светло и не пита как изглежда. Освободете се, без да палите къщата, в която ще продължите да живеете.")

        // ── NEPTUNE ──
        p("neptune_sun",
            "For a long while the answer to \"who are you?\" is not quite in focus. Ambition thins out and something quieter comes in: art, faith, care for someone. Do not rush to redraw the outline; only make sure that nobody else draws it for you.",
            "За дълго отговорът на въпроса „кой сте вие?“ не е съвсем на фокус. Амбицията изтънява и на нейно място идва нещо по-тихо: изкуство, вяра, грижа за някого. Не бързайте да очертаете образа си наново, само внимавайте друг да не го нарисува вместо вас.")
        p("neptune_moon",
            "Your skin is thinner than usual. You sense who is unhappy before they have come in, and you cry at songs. Guard your sleep and your home, and check whether you are helping someone or rescuing them.",
            "Кожата ви е по-тънка от обикновено. Усещате кой е нещастен, преди да е влязъл, и плачете на песни. Пазете съня и дома си и проверявайте дали помагате на някого, или го спасявате.")
        p("neptune_mercury",
            "You think in pictures and lose the keys. Imagination is worth writing down, dates are worth writing down twice. If a story sounds too good, ask for it again a month later and compare.",
            "Мислите в картини и си губите ключовете. Въображението си струва да се записва, а датите да се записват по два пъти. Ако някоя история звучи твърде хубаво, поискайте да ви я разкажат пак след месец и сравнете.")
        p("neptune_venus",
            "You love an image, and sometimes there is a person behind it. This can be the most beautiful time of your life or the most expensive one. Look at what they do on an ordinary Tuesday.",
            "Обичате един образ, а понякога зад него има и човек. Това може да е най-красивото време в живота ви или най-скъпото. Гледайте какво прави той в обикновен вторник.")
        p("neptune_mars",
            "Willpower no longer obeys orders; it answers only to meaning. What you do against yourself exhausts you, what you do for something larger goes by itself. Rest is part of the work now.",
            "Волята вече не изпълнява заповеди, отговаря само на смисъл. Направеното насила ви изтощава, а направеното за нещо по-голямо върви от само себе си. Почивката сега е част от работата.")
        p("neptune_jupiter",
            "You want to believe, and the heart opens wide. It can lead you to a real teacher or to a good salesman. The difference is simple: one gives you back to yourself, the other asks you to stay.",
            "Иска ви се да вярвате и сърцето се отваря широко. Това може да ви отведе при истински учител или при добър продавач. Разликата е проста: единият ви връща при вас самия, другият иска да останете при него.")
        p("neptune_saturn",
            "The walls you relied on become damp. A rule, a post or a certainty dissolves quietly, without a scandal. Do not pour concrete at once; find out what stays standing when nobody is holding it up.",
            "Стените, на които сте разчитали, овлажняват. Правило, пост или сигурност се разтварят тихо, без скандал. Не наливайте веднага бетон, вижте какво остава право, когато никой не го крепи.")
        p("neptune_uranus",
            "Your rebelliousness grows softer and asks what it was for. Freedom now means something inward: silence, a view, no need to prove anything. Strange dreams are worth more than bold statements.",
            "Бунтът ви омеква и пита за какво е бил. Свободата сега е нещо вътрешно: тишина, гледка, никаква нужда от доказване. Странните сънища струват повече от смелите изявления.")
        p("neptune_neptune",
            "What you dreamt of when you were young comes back to ask how it is getting on. Part of it was never yours, and you can let it go without shame. The rest needs a small daily place: ten minutes, a notebook, a candle.",
            "Онова, за което сте мечтали на младини, се връща да пита как е. Част от него никога не е било ваше и можете да го пуснете без срам. Останалото иска малко всекидневно място: десет минути, тетрадка, свещ.")
        p("neptune_pluto",
            "What is buried deepest starts to dissolve, like ice under a river. You do not fight the past, you simply find one day that it no longer has you by the hand. Dreams speak plainly; write them down.",
            "Най-дълбоко заровеното започва да се топи, като лед под река. Не се борите с миналото, просто един ден откривате, че вече не ви държи за ръката. Сънищата говорят ясно, записвайте ги.")
        p("neptune_chiron",
            "An old hurt becomes compassion. You understand people you used to judge, among them, slowly, yourself. Take care not to become a sponge: you may hold a hand without moving into the pain.",
            "Стара болка се превръща в състрадание. Разбирате хора, които сте съдили, и сред тях, полека, себе си. Пазете се да не станете попивателна: можете да държите нечия ръка, без да се нанасяте в болката.")
        p("neptune_rahu",
            "You feel called and you cannot say where. Follow the pull in small steps and look back often, because in such light a lantern and a mirage are alike. The real direction is still there after a night's sleep.",
            "Усещате, че нещо ви вика, а не можете да кажете накъде. Вървете след него с малки крачки и често поглеждайте назад, защото в такава светлина фенерът и миражът си приличат. Истинската посока е там и след като се наспите.")
        p("neptune_lilith",
            "What you have forbidden yourself returns as a dream, a fantasy, a face in the crowd. It is easier to look at in this disguise. Give it a page or a canvas before you give it your address.",
            "Това, което сте си забранили, се връща като сън, фантазия, лице в тълпата. В такава премяна се гледа по-лесно. Дайте му страница или платно, преди да му дадете адреса си.")

        // ── PLUTO ──
        p("pluto_sun",
            "A slow and thorough remaking, over a year or two. You cannot keep up the role you used to play, however well you know it. What falls away was borrowed; what remains can no longer be taken from you.",
            "Бавно и основно преправяне, за година-две. Не можете да държите досегашната си роля, колкото и добре да я знаете. Каквото падне, е било взето назаем, а каквото остане, никой вече не може да ви го вземе.")
        p("pluto_moon",
            "You go down to the roots: mother, home, the fear of being left. Feelings are strong, and none of them is new. Whoever stays with you here, without fixing anything, is family.",
            "Слизате при корените: майка, дом, страхът да не ви оставят. Чувствата са силни и нито едно не е ново. Който остане тук с вас, без да поправя нищо, е ваше семейство.")
        p("pluto_mercury",
            "You cannot settle for the official version. You dig, connect, and see through half-truths, your own included. Words have great weight now: one sentence can end something or save it.",
            "Не можете да се задоволите с официалната версия. Ровите, свързвате, прозирате полуистините, включително своите. Думите тежат много сега: едно изречение може да приключи нещо или да го спаси.")
        p("pluto_venus",
            "Love goes to the root or goes away. You discover what you have been paying for closeness, in money, silence or freedom. Stay where both of you are allowed to be whole.",
            "Любовта стига до корен или си отива. Откривате с какво сте плащали за близостта: с пари, с мълчание, със свобода. Останете там, където и двамата можете да сте цели.")
        p("pluto_mars",
            "You have more force than you are used to handling. You can climb out of any pit with it, or dig one. Choose a single great task, and refuse every fight that merely makes you feel strong.",
            "Имате повече сила, отколкото сте свикнали да държите. С нея можете да излезете от всяка яма, а можете и да изкопаете нова. Изберете една голяма задача и откажете всяка битка, която само ви кара да се чувствате силен.")
        p("pluto_jupiter",
            "Your faith is put through fire. A big ambition may bring influence, or show you what it costs. Ask yourself what you would still believe in if nobody were watching or paying.",
            "Вярата ви минава през огън. Голямата амбиция може да ви донесе влияние или да ви покаже цената му. Попитайте се в какво бихте вярвали, ако никой не гледаше и никой не плащаше.")
        p("pluto_saturn",
            "The supporting beams are being replaced while you live in the house. It is hard, slow and mostly invisible to others. Do not defend what is rotten merely because you built it.",
            "Носещите греди се сменят, докато живеете в къщата. Трудно е, бавно е и другите почти не го виждат. Не бранете изгнилото само защото вие сте го строили.")
        p("pluto_uranus",
            "The need for freedom goes deeper than a change of job or hairstyle. You ask who you would be without the fear. The answer comes slowly, and you cannot un-know it afterwards.",
            "Нуждата от свобода отива по-дълбоко от смяна на работа или прическа. Питате се кой бихте били без страха. Отговорът идва бавно и после не можете да се престорите, че не го знаете.")
        p("pluto_neptune",
            "Something you took for faith turns out to be fear, or the other way round. Illusions leave one at a time and each takes its time saying goodbye. What is left is small, plain and holds your weight.",
            "Нещо, което сте смятали за вяра, се оказва страх, или обратното. Илюзиите си тръгват една по една и всяка дълго се сбогува. Остава нещо малко, просто и достатъчно здраво да стъпите на него.")
        p("pluto_pluto",
            "You are at a crossing that everyone your age goes through, each in their own way. Power, loss and the question of what you leave behind stop being abstract. Settle the old account you have been avoiding; it is smaller than its shadow.",
            "На кръстопът сте, през който минава всеки на вашата възраст, всеки по своему. Властта, загубата и въпросът какво оставяте след себе си престават да са отвлечени. Уредете старата сметка, която избягвате, тя е по-малка от сянката си.")
        p("pluto_chiron",
            "The old pain is opened down to the bottom, this time in order to be cleaned. Do not do it alone: find someone who has seen such depths before. Afterwards the scar will be a place of strength and not of shame.",
            "Старата болка се отваря до дъно, този път за да се изчисти. Не го правете сам: намерете човек, който е виждал такива дълбочини. После белегът ще е място на сила, а не на срам.")
        p("pluto_rahu",
            "There is no way back to the former life, and somewhere inside you knew it. A strong person, a loss or a great opportunity pushes you on. Leave behind what you have outgrown, even if it was dear to you.",
            "Към предишния живот няма връщане и вътре в себе си сте го знаели. Силен човек, загуба или голяма възможност ви тласкат нататък. Оставете каквото сте надраснали, дори да ви е било скъпо.")
        p("pluto_lilith",
            "You meet what you have kept under lock and key the longest: rage, desire, the right to refuse. Seen at close quarters it is less a monster than a prisoner. Let it out slowly, and give it work.",
            "Срещате онова, което най-дълго сте държали под ключ: ярост, желание, право на отказ. Отблизо прилича по-малко на чудовище и повече на затворник. Пуснете го бавно и му дайте работа.")

        // ── CHIRON ──
        p("chiron_sun",
            "The question \"am I good enough?\" is asked again, and this time you may answer it yourself. You see where you have been hiding behind achievements. Show one imperfect thing and watch who comes closer.",
            "Въпросът „достатъчно добър ли съм?“ се задава отново и този път можете да си отговорите сам. Виждате къде сте се криели зад постижения. Покажете нещо несъвършено и вижте кой ще дойде по-близо.")
        p("chiron_moon",
            "Something from childhood is still waiting for someone to come. You notice it when you ask for too much, or do not ask at all. Give yourself the simple things: food, warmth, a voice that does not hurry you.",
            "Нещо от детството още чака някой да дойде. Забелязвате го, когато искате твърде много или не искате нищо. Дайте си простите неща: храна, топлина, глас, който не ви пришпорва.")
        p("chiron_mercury",
            "You hear how you talk to yourself, and you would not let anyone speak to a friend that way. Change the wording: it is a small thing that changes the whole day. What you were ashamed to say may be what others needed to hear.",
            "Чувате как си говорите, а не бихте позволили някой да говори така на приятел. Сменете думите: дребно нещо, което променя целия ден. Онова, което ви е било срам да кажете, може да е точно каквото другите имат нужда да чуят.")
        p("chiron_venus",
            "You find out what you believe you have to do in order to be loved. Pretty, useful, undemanding: everyone has their own fee. Try coming without a gift for once, and see that the door opens all the same.",
            "Разбирате какво според вас трябва да правите, за да ви обичат. Красив, полезен, удобен: всеки си има такса. Опитайте веднъж да отидете без подарък и вижте, че вратата пак се отваря.")
        p("chiron_mars",
            "You feel where your anger was once forbidden or punished. Since then you either explode or freeze. Practise the middle: a calm \"I do not like this\", said on the same day.",
            "Усещате къде някога гневът ви е бил забранен или наказан. Оттогава или избухвате, или замръзвате. Упражнявайте средното: едно спокойно „това не ми харесва“, казано още същия ден.")
        p("chiron_jupiter",
            "Somebody's grand truth once hurt you, a teacher, a church, a father who was always right. Now you can look for a meaning of your own. It will be more modest, and it will fit.",
            "Нечия голяма истина някога ви е наранила: учител, вяра, баща, който винаги е прав. Сега можете да потърсите свой смисъл. Ще е по-скромен и ще ви е по мярка.")
        p("chiron_saturn",
            "You are tired of carrying a duty that was handed to you too early. Say so to someone, at least once. Responsibility that you choose weighs half as much as the kind you were given.",
            "Уморен сте да носите дълг, който са ви връчили твърде рано. Кажете го на някого, поне веднъж. Отговорност, която сте избрали, тежи наполовина на онази, която са ви дали.")
        p("chiron_uranus",
            "You remember what it was like to be the odd one in the class. The very thing they laughed at is now of use to somebody. Go where nobody asks you to be the same as everyone else.",
            "Сещате се какво е да си странният в класа. Точно онова, на което са се смели, сега върши работа на някого. Отидете там, където не искат от вас да сте като всички.")
        p("chiron_neptune",
            "A disappointment in something beautiful asks to be mourned: a faith, an artist, a great love. Do not be ashamed that you believed. The tenderness remains yours, even if the picture was wrong.",
            "Разочарованието от нещо красиво иска да бъде оплакано: вяра, кумир, голяма любов. Не се срамувайте, че сте вярвали. Нежността си остава ваша, дори картината да е била погрешна.")
        p("chiron_pluto",
            "You touch a hurt linked with power: somebody could, and did. You do not have to forgive on schedule. It is enough to know today that the door has a handle on your side.",
            "Докосвате болка, свързана с власт: някой е можел и го е направил. Не сте длъжен да простите по график. Днес е достатъчно да знаете, че вратата има дръжка и от вашата страна.")
        p("chiron_chiron",
            "Life returns to the first wound, to show how much you have grown around it. Around fifty this circle closes completely. You know by now what helps; perhaps it is time to pass it on.",
            "Животът се връща при първата рана, за да ви покаже колко сте израснали около нея. Около петдесетте този кръг се затваря напълно. Вече знаете какво помага, може би е време да го предадете нататък.")
        p("chiron_rahu",
            "The road ahead passes right through the sore spot. You keep bypassing it, and it keeps turning up at the next corner. Go through it slowly; on the other side the work that suits you is waiting.",
            "Пътят напред минава точно през болното място. Заобикаляте го, а то пак ви чака на следващия ъгъл. Минете през него бавно, от другата страна е работата, която ви приляга.")
        p("chiron_lilith",
            "Shame shows its face, and it turns out to be somebody else's. Once you were rejected for something alive in you. Take it back quietly, without an audience and without explanations.",
            "Срамът си показва лицето и се оказва чужд. Някога са ви отхвърлили заради нещо живо у вас. Приберете си го тихо, без публика и без обяснения.")

        // ── RAHU ──
        p("rahu_sun",
            "For a couple of months you want more than usual: to be seen, to rise, to become somebody. Go for it, but check whose applause you are after. An ambition that is really yours does not leave you empty in the evening.",
            "За месец-два искате повече от обикновено: да ви видят, да се издигнете, да станете някой. Действайте, но проверете чии аплодисменти гоните. Амбиция, която наистина е ваша, не ви оставя празен вечер.")
        p("rahu_moon",
            "Your needs grow and will not be calmed with the usual things. You may long for another home, another family story, another way of being close. Listen to the longing without packing the suitcase the same night.",
            "Нуждите ви растат и не се успокояват с обичайното. Може да ви се иска друг дом, друга семейна история, друга близост. Чуйте копнежа, без да стягате куфара още същата нощ.")
        p("rahu_mercury",
            "Curiosity will not let you sleep. A new language, a new technology, people who talk about things you do not understand. Learn greedily, but before you pass something on, find out whether it is true.",
            "Любопитството не ви дава да заспите. Нов език, нова технология, хора, които говорят за неща, от които не разбирате. Учете лакомо, но преди да предадете нещо нататък, проверете дали е вярно.")
        p("rahu_venus",
            "You want what you have not tasted. An unusual attraction or an expensive taste shows you what you have been missing. Take the lesson from it, even if you do not take it home.",
            "Искате онова, което не сте вкусвали. Необичайно привличане или скъп вкус ви показва какво ви е липсвало. Вземете си поуката, дори да не вземете него вкъщи.")
        p("rahu_mars",
            "You are more daring than your experience allows. You can break through where others queue. Keep one sober person nearby, with the right to tell you \"enough\".",
            "Дързостта ви е по-голяма от опита. Можете да пробиете там, където другите чакат на опашка. Дръжте наблизо един трезв човек с право да ви каже „стига“.")
        p("rahu_jupiter",
            "Everything looks possible and slightly larger than it is. A great chance may come through foreign people or faraway places. Take it, after subtracting a third from every promise.",
            "Всичко изглежда възможно и малко по-голямо, отколкото е. Голям шанс може да дойде чрез чужденци или далечни места. Вземете го, след като извадите една трета от всяко обещание.")
        p("rahu_saturn",
            "The new pulls you, the old asks for a signature. You cannot take a leap here, but you can build a ramp. What you set up patiently in these weeks will carry a much larger step.",
            "Новото ви дърпа, старото иска подпис. Тук скок няма да стане, но рампа може да се построи. Каквото наредите търпеливо тези седмици, ще издържи много по-голяма крачка.")
        p("rahu_uranus",
            "Fate and chance work the same shift. A sudden turn takes you to people who live quite differently. Before you join them, notice what excites you: the freedom, or merely the noise.",
            "Съдбата и случайността са в една смяна. Внезапен завой ви отвежда при хора, които живеят съвсем различно. Преди да тръгнете с тях, забележете какво ви вълнува: свободата или само шумът.")
        p("rahu_neptune",
            "You are chasing something that glows. It may be a calling, and it may be a screen. Turn off the light for one evening and see whether it still glows inside.",
            "Гоните нещо, което свети. Може да е призвание, а може да е екран. Угасете лампата за една вечер и вижте дали продължава да свети отвътре.")
        p("rahu_pluto",
            "You are drawn to power, secrets and people who have both. You can learn a great deal there, provided you know where the exit is. Do not trade in what you would be ashamed to name aloud.",
            "Привличат ви власт, тайни и хора, които имат и двете. Там можете да научите много, стига да знаете къде е изходът. Не търгувайте с нещо, което би ви било срам да назовете на глас.")
        p("rahu_chiron",
            "The new asks you to be a beginner exactly where you were once laughed at. That is why it feels harder than it is. Tell one person that you are afraid, and then go.",
            "Новото иска да сте начинаещ точно там, където някога са ви се присмели. Затова изглежда по-трудно, отколкото е. Кажете на един човек, че ви е страх, и после отидете.")
        p("rahu_rahu",
            "You are at a marker on your own road. Every nine years or so life asks whether you are still heading where you meant to go. Look at who you spend your days with; they are the clearest signpost.",
            "Стигнали сте до знак на собствения си път. На около девет години животът пита дали още вървите натам, накъдето сте тръгнали. Погледнете с кого минават дните ви, това е най-ясната табела.")
        p("rahu_lilith",
            "Forbidden fruit is served on a silver tray. Part of the appetite is honest, part of it only wants to shock. Take what makes you more whole, and leave what merely makes noise.",
            "Забраненият плод ви се поднася на сребърен поднос. Част от апетита е честна, друга част иска само да стресне. Вземете каквото ви прави по-цял, оставете каквото само вдига шум.")

        // ── LILITH ──
        p("lilith_sun",
            "You can no longer be the good version of yourself on request. For some weeks the untamed part wants its place beside the polite one. Those who love only the polite one will notice, and so will you.",
            "Вече не можете да бъдете добрата си версия по поръчка. Няколко седмици неопитомената ви част иска място до възпитаната. Които обичат само възпитаната, ще го забележат, а и вие ще забележите тях.")
        p("lilith_moon",
            "Your needs come out raw. You may want to be held and left alone in the same minute. Do not force yourself into someone else's idea of closeness; say which of the two it is tonight.",
            "Нуждите ви излизат сурови. Може да искате да ви прегърнат и да ви оставят на мира в една и съща минута. Не се вмествайте в чужда представа за близост, кажете кое от двете е тази вечер.")
        p("lilith_mercury",
            "You read between the lines and say it straight. Gossip, silence and hints lose their power when you ask openly. The sharpest sentence may stay in your notebook; it has done its work there.",
            "Четете между редовете и го казвате направо. Клюките, мълчанието и намеците губят сила, щом попитате открито. Най-острото изречение може да остане в тетрадката, то си е свършило работата и там.")
        p("lilith_venus",
            "You attract without trying to please, which is why you attract. What you like no longer fits the approved list. Notice who respects your no; that is where your yes is safe.",
            "Привличате, без да се стараете да се харесате, и точно затова привличате. Вкусът ви вече не пасва на одобрения списък. Забележете кой уважава вашето „не“, при него е на сигурно и вашето „да“.")
        p("lilith_mars",
            "Something ancient in you shows its teeth when a line is crossed. It protects you well and knows no measure. Say the boundary early, and it will not have to bite.",
            "Нещо древно у вас показва зъби, щом някой прекрачи чертата. Пази ви добре, но не знае мярка. Кажете границата рано и няма да му се наложи да хапе.")
        p("lilith_jupiter",
            "You laugh at the sermon and look for a faith that has room for the body and for doubt. You may leave a group whose rules have become tight. You need not found another one the next day.",
            "Смеете се на проповедта и търсите вяра, в която има място за тялото и за съмнението. Може да напуснете общност, чиито правила са отеснели. Не е нужно още на другия ден да основете нова.")
        p("lilith_saturn",
            "You and authority look each other in the eye. \"That is how it is done\" is no longer an answer. Break the rule that humiliates you, and keep the one that supports you; they often look alike.",
            "Вие и властта се гледате в очите. „Така е прието“ вече не е отговор. Нарушете правилото, което ви унижава, и запазете онова, което ви крепи, често си приличат.")
        p("lilith_uranus",
            "A combination with no brakes. What you have endured for years can end in five minutes, by a slammed door or a single message. If you still want it tomorrow morning, then do it.",
            "Съчетание без спирачки. Каквото сте търпели с години, може да свърши за пет минути, със затръшната врата или с едно съобщение. Ако и утре сутринта още го искате, направете го.")
        p("lilith_neptune",
            "You are drawn to what cannot be explained: night, secrets, someone unavailable. The longing is real, the object often is not. Let it become a song, a picture or a prayer.",
            "Тегли ви към необяснимото: нощ, тайни, недостъпен човек. Копнежът е истински, предметът му често не е. Нека стане песен, картина или молитва.")
        p("lilith_pluto",
            "You go down to where shame and strength are kept in the same drawer. It is intense and it is private; not everybody has to know. You come back up with something that had been taken from you.",
            "Слизате там, където срамът и силата стоят в едно чекмедже. Силно е и е лично, не е нужно всички да знаят. Качвате се обратно с нещо, което ви е било отнето.")
        p("lilith_chiron",
            "The place where you were told \"you should not be like this\" starts to ache. This time you can take your own side. Do it gently: the wild part and the hurt part turn out to be the same one.",
            "Заболява мястото, на което са ви казвали „не бива да си такъв“. Този път можете да застанете на своя страна. Направете го меко: дивата ви част и наранената се оказват една и съща.")
        p("lilith_rahu",
            "Your road leads through what you would not admit to at a family dinner. Strangers may accept it before your nearest do. Walk towards the place where you do not have to edit yourself.",
            "Пътят ви минава през онова, което не бихте признали на семейна вечеря. Непознати може да го приемат преди най-близките. Вървете натам, където не се налага да се редактирате.")
        p("lilith_lilith",
            "You meet your own untamed self again, a few years older. You see what you have given up in order to be accepted, and what it has cost. Take one refusal and one desire back, and put your name on both.",
            "Срещате отново неопитоменото си аз, с няколко години по-възрастно. Виждате от какво сте се отказали, за да ви приемат, и колко е струвало. Върнете си един отказ и едно желание и се подпишете под двете.")
    }

    val byAspect: Map<String, Pair<String, String>> = buildMap {
        fun p(k: String, en: String, bg: String) = put(k, en to bg)

        // ── SUN ──
        p("sun_0",
            "Today it stands in full light: this is the day of the year to begin here.",
            "Днес това е на пълна светлина: ден от годината, в който да започнете точно оттук.")
        p("sun_60",
            "The light falls from the side and shows you an easy opening. Take the small step while you see it.",
            "Светлината пада отстрани и ви показва лесен вход. Направете малката крачка, докато го виждате.")
        p("sun_90",
            "You are in your own way a little. The friction shows precisely what needs adjusting this week.",
            "Малко си пречите сам. Търкането показва точно какво има за нагласяне тази седмица.")
        p("sun_120",
            "It goes without effort, so easily that you may forget to use it. Put something on the calendar.",
            "Върви без усилие, толкова леко, че може да забравите да го използвате. Сложете си нещо в календара.")
        p("sun_150",
            "Two things that do not belong together share one day. Small corrections help more than a decision.",
            "Две неща, които не си подхождат, се падат в един ден. Дребните поправки помагат повече от решението.")
        p("sun_180",
            "You see it best in another person now. What they tell you, or how they annoy you, is half the answer.",
            "Сега го виждате най-добре в другия. Това, което ви казва, или с което ви дразни, е половината отговор.")

        // ── MOON ──
        p("moon_0",
            "It is all in the mood, close and immediate. A few hours, and it has gone.",
            "Всичко е в настроението, близо и веднага. Няколко часа и го няма.")
        p("moon_60",
            "A light, friendly hour. Use it for a call or a short visit.",
            "Лек, дружелюбен час. Използвайте го за обаждане или кратко гостуване.")
        p("moon_90",
            "An itch that wants an argument. Eat, walk around the block, then speak.",
            "Сърбеж, който си търси кавга. Хапнете, обиколете квартала, после говорете.")
        p("moon_120",
            "Things settle by themselves for a while. No need to do anything but enjoy it.",
            "За малко нещата се нареждат сами. Няма какво да правите, освен да се радвате.")
        p("moon_150",
            "Something feels off and you cannot say what. Change the room, not the plan.",
            "Нещо не е както трябва и не можете да кажете какво. Сменете стаята, не плана.")
        p("moon_180",
            "Your mood comes back to you from other people's faces. Do not answer it too fast.",
            "Настроението ви се връща от лицата на другите. Не му отговаряйте твърде бързо.")

        // ── MERCURY ──
        p("mercury_0",
            "The subject is on the tip of your tongue. Say it, write it, ask it in these few days.",
            "Темата ви е на върха на езика. Кажете я, напишете я, попитайте за нея през тези няколко дни.")
        p("mercury_60",
            "The right word finds the right person. A short message is enough.",
            "Точната дума намира точния човек. Достатъчно е кратко съобщение.")
        p("mercury_90",
            "Expect crossed wires: a wrong date, a tone misread. Ask \"do you mean this?\" before you reply.",
            "Очаквайте разминавания: сбъркана дата, криво разбран тон. Попитайте „това ли имаш предвид?“, преди да отвърнете.")
        p("mercury_120",
            "You explain it and it is understood the first time. Have the conversation now.",
            "Обяснявате го и ви разбират от първия път. Проведете разговора сега.")
        p("mercury_150",
            "You are talking about two different things under one name. Define the word first.",
            "Говорите за две различни неща с едно име. Първо се разберете за думата.")
        p("mercury_180",
            "Somebody holds the opposite opinion and has a point. Listen to the end, then decide.",
            "Някой е на обратното мнение и не е без право. Изслушайте го докрай, после решавайте.")

        // ── VENUS ──
        p("venus_0",
            "It comes with a smile and wants to be enjoyed. Do not hurry it.",
            "Идва с усмивка и иска да му се насладите. Не го припирайте.")
        p("venus_60",
            "A pleasant chance, politely offered. It needs only your yes.",
            "Приятна възможност, поднесена любезно. Трябва ѝ само вашето „да“.")
        p("venus_90",
            "You want two pleasant things that exclude each other. Choose, or you will pay for both.",
            "Искате две приятни неща, които взаимно се изключват. Изберете, иначе ще платите и двете.")
        p("venus_120",
            "Grace without effort. Whatever you make beautiful now stays beautiful.",
            "Лекота без усилие. Каквото разхубавите сега, остава хубаво.")
        p("venus_150",
            "Your taste and your need do not match. Do not solve it by shopping.",
            "Вкусът и нуждата ви не съвпадат. Не го решавайте с пазаруване.")
        p("venus_180",
            "Someone else shows you what you value. Meet them halfway, but no further than that.",
            "Друг ви показва какво цените. Срещнете го по средата, но не по-нататък.")

        // ── MARS ──
        p("mars_0",
            "It is ignited. A new two-year cycle of effort starts here, so choose where the first blow falls.",
            "Запалено е. Оттук тръгва нов двугодишен цикъл на усилия, затова изберете къде пада първият удар.")
        p("mars_60",
            "Strength is there when you call it. A little initiative goes a long way.",
            "Силата е налице, щом я повикате. Малко инициатива стига далеч.")
        p("mars_90",
            "Collision. Decide in advance what you will not fight about, and save your strength for the one thing that matters.",
            "Сблъсък. Решете предварително за какво няма да се карате и пазете силите за единственото важно.")
        p("mars_120",
            "Hand and will move together. Do the heavy lifting this week.",
            "Ръката и волята се движат заедно. Свършете тежкото тази седмица.")
        p("mars_150",
            "You are straining the wrong muscle. Stop for a minute and change your grip.",
            "Напрягате грешния мускул. Спрете за минута и сменете хватката.")
        p("mars_180",
            "The heat comes from the other side. Not every challenge deserves an answer; pick the honest opponent.",
            "Жегата идва от отсрещната страна. Не всяко предизвикателство заслужава отговор, изберете си честния противник.")

        // ── JUPITER ──
        p("jupiter_0",
            "A new twelve-year chapter opens on this subject. Plant generously.",
            "По тази тема се отваря нова дванадесетгодишна глава. Засаждайте щедро.")
        p("jupiter_60",
            "A door stands ajar. It will not open wider on its own, so knock.",
            "Една врата е открехната. Сама няма да се отвори повече, почукайте.")
        p("jupiter_90",
            "Too much of a good thing. Growth is asking you to choose, not to take it all.",
            "Твърде много от хубавото. Растежът иска да изберете, а не да вземете всичко.")
        p("jupiter_120",
            "Luck of the quiet kind: help comes before you have asked. Say thank you and use it.",
            "Късмет от тихия вид: помощта идва, преди да сте помолили. Благодарете и я използвайте.")
        p("jupiter_150",
            "The offer is good but cut for somebody else. Alter it to fit you before you put it on.",
            "Предложението е добро, но е кроено за друг. Преправете го по себе си, преди да го облечете.")
        p("jupiter_180",
            "Others promise a great deal, and so do you. Half of it, really done, would be plenty.",
            "Другите обещават много, вие също. Половината, наистина свършена, ще е предостатъчна.")

        // ── SATURN ──
        p("saturn_0",
            "A foundation stone. What you begin or end here holds for close to thirty years, so do not rush it.",
            "Основен камък. Каквото започнете или приключите тук, държи близо тридесет години, затова не бързайте.")
        p("saturn_60",
            "Steady support for those who work. Someone experienced is ready to help if you ask concretely.",
            "Стабилна опора за онзи, който работи. Опитен човек е готов да помогне, ако помолите конкретно.")
        p("saturn_90",
            "The wall is in front of you, and it is a real one. Do not ram it: find what it asks you to strengthen.",
            "Стената е пред вас и е истинска. Не я блъскайте, вижте какво иска да укрепите.")
        p("saturn_120",
            "The effort of earlier years pays its pension. Good for anything that must last.",
            "Усилията от минали години плащат пенсия. Добре е за всичко, което трябва да трае.")
        p("saturn_150",
            "A duty sits crookedly on you. Do not throw it off; renegotiate its terms.",
            "Едно задължение ви седи накриво. Не го захвърляйте, предоговорете условията.")
        p("saturn_180",
            "Somebody else sets the limit: a boss, a partner, a date. It shows you clearly how far your own part goes.",
            "Границата я поставя друг: шеф, партньор, срок. Така ясно виждате докъде стига вашата част.")

        // ── URANUS ──
        p("uranus_0",
            "Lightning strikes on the spot itself. Nothing here will be quite as it was, and that is the point.",
            "Мълнията пада на самото място. Тук нищо няма да е съвсем както преди и в това е смисълът.")
        p("uranus_60",
            "Change offered in a friendly way. Experiment while it is optional.",
            "Промяна, предложена приятелски. Експериментирайте, докато е по желание.")
        p("uranus_90",
            "It shakes whatever has gone stiff. The stronger you hold on, the louder it will come loose.",
            "Раздрусва всичко вкоравено. Колкото по-здраво държите, толкова по-шумно ще се откъсне.")
        p("uranus_120",
            "Freedom without a scandal. You change and even your family gets used to it quickly.",
            "Свобода без скандал. Променяте се и дори семейството бързо свиква.")
        p("uranus_150",
            "The new does not fit the furniture you have. Move one thing at a time.",
            "Новото не пасва на старите мебели. Местете по едно нещо.")
        p("uranus_180",
            "Others bring the surprise: they leave, arrive, change their minds. Ask what in you has been calling for it.",
            "Изненадата идва от другите: тръгват си, появяват се, размислят. Попитайте се какво у вас я е викало.")

        // ── NEPTUNE ──
        p("neptune_0",
            "The sea comes in over this place and stays a long time. Let it soften the shape; keep one firm thing beside you.",
            "Морето залива това място и остава дълго. Нека омекоти формата, а до себе си дръжте едно твърдо нещо.")
        p("neptune_60",
            "A fine thread of inspiration. Pull gently, a little every day.",
            "Тънка нишка вдъхновение. Дърпайте леко, по малко всеки ден.")
        p("neptune_90",
            "The compass wavers. Do not make a final decision on this subject without a second pair of eyes.",
            "Стрелката на компаса трепти. По тази тема не вземайте окончателно решение без втори чифт очи.")
        p("neptune_120",
            "You trust, and this time you are carried. Creative and spiritual work goes deep.",
            "Доверявате се и този път водата ви държи. Творческото и духовното стигат надълбоко.")
        p("neptune_150",
            "Something is leaking and you do not see where: time, money or strength. Measure it for a week.",
            "Нещо изтича и не виждате откъде: време, пари или сили. Меренето за една седмица ще ви покаже.")
        p("neptune_180",
            "You see in the other person a saint or a deceiver. Most likely it is a tired human being.",
            "В другия виждате светец или измамник. Най-вероятно е просто уморен човек.")

        // ── PLUTO ──
        p("pluto_0",
            "Once in a lifetime. The old form burns down and what is genuine is what does not burn.",
            "Веднъж в живота. Старата форма изгаря, а истинското е онова, което не гори.")
        p("pluto_60",
            "Deep change with the wind behind you. You can put things right without breaking them.",
            "Дълбока промяна с вятър в гърба. Можете да оправите нещата, без да ги чупите.")
        p("pluto_90",
            "Pressure that does not let up until you give in to the truth. Yield on form, never on substance.",
            "Натиск, който не отпуска, докато не признаете истината. Отстъпете за формата, не и за същината.")
        p("pluto_120",
            "A great force works quietly on your side. Use it for something that will outlive the season.",
            "Голяма сила тихо работи за вас. Използвайте я за нещо, което ще надживее сезона.")
        p("pluto_150",
            "A small obsession hides a large question. Follow it down one more step.",
            "Дребна натрапчива мисъл крие голям въпрос. Слезте след нея още едно стъпало.")
        p("pluto_180",
            "A struggle for power, open or silent. You win it on the day you no longer need to.",
            "Борба за надмощие, явна или мълчалива. Печелите я в деня, в който вече не ви трябва.")

        // ── CHIRON ──
        p("chiron_0",
            "The finger is right on the sore spot. What you tend now heals to the end.",
            "Пръстът е точно на болното място. За каквото се погрижите сега, зараства докрай.")
        p("chiron_60",
            "Help comes disguised as an ordinary conversation. Accept it.",
            "Помощта идва, преоблечена като обикновен разговор. Приемете я.")
        p("chiron_90",
            "It hurts because it is moving. Do not blame the person who happened to touch it.",
            "Боли, защото се раздвижва. Не обвинявайте човека, който случайно го е докоснал.")
        p("chiron_120",
            "Your experience becomes useful to somebody, and in helping them you recover too.",
            "Опитът ви става полезен на някого и докато помагате, се съвземате и вие.")
        p("chiron_150",
            "You are treating the wrong place. Ask when it hurt for the first time.",
            "Лекувате не онова място. Попитайте се кога ви е заболяло за пръв път.")
        p("chiron_180",
            "You meet your wound in someone else's eyes. Be as gentle with yourself as you are with them.",
            "Срещате раната си в чужди очи. Бъдете към себе си толкова мек, колкото сте към него.")

        // ── RAHU ──
        p("rahu_0",
            "The road goes exactly through here. What happens now has a long continuation.",
            "Пътят минава точно оттук. Случилото се сега има дълго продължение.")
        p("rahu_60",
            "A useful acquaintance, a timely hint. Follow it up.",
            "Полезно запознанство, навременен намек. Проследете го.")
        p("rahu_90",
            "You stand at a fork, with habit pulling one way and the future the other. Do not stay standing there.",
            "На разклон сте, навикът дърпа натам, бъдещето насам. Само не оставайте да стоите на него.")
        p("rahu_120",
            "You are travelling with the current. The right people turn up on the way.",
            "Пътувате по течението. Точните хора се появяват по пътя.")
        p("rahu_150",
            "The goal is right, the shoes are wrong. Adjust how, not where.",
            "Целта е вярна, обувките са грешни. Поправете как, а не накъде.")
        p("rahu_180",
            "The past calls you back with a familiar voice. Say hello to it and go on.",
            "Миналото ви вика обратно с познат глас. Поздравете го и продължете.")

        // ── LILITH ──
        p("lilith_0",
            "It stands in front of you undressed. Once in about nine years you see it this plainly.",
            "Стои пред вас без премяна. Толкова ясно се вижда веднъж на около девет години.")
        p("lilith_60",
            "You may be bold here at no great cost. Try a small, honest refusal.",
            "Тук можете да сте дързък, без да ви струва много. Опитайте с един малък, честен отказ.")
        p("lilith_90",
            "What was suppressed pushes from below. Give it a voice before it takes the wheel.",
            "Потиснатото напира отдолу. Дайте му думата, преди да е хванало волана.")
        p("lilith_120",
            "Your wild side and your everyday life get on well for a while. Remember how it felt.",
            "Дивото у вас и всекидневието ви се разбират за известно време. Запомнете усещането.")
        p("lilith_150",
            "Something in you objects, though everything looks in order. Take the objection seriously.",
            "Нещо у вас възразява, макар всичко да изглежда наред. Приемете възражението сериозно.")
        p("lilith_180",
            "Someone lives out loud what you do not allow yourself. That is why they irritate or enchant you.",
            "Някой живее на глас онова, което не си позволявате. Затова ви дразни или омайва.")
    }

    fun getGeneral(transitKey: String, natalKey: String): Pair<String, String>? = general["${transitKey}_$natalKey"]

    fun getByAspect(transitKey: String, aspectDeg: Int): Pair<String, String>? = byAspect["${transitKey}_$aspectDeg"]
}
