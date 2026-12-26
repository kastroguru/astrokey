package eu.kastroguru.astrodiary.domain.humandesign

/** How to take one real decision with an authority, in the order it happens. */
class HdDecision(
    val before: Pair<String, String>,
    val signal: Pair<String, String>,
    val trap: Pair<String, String>,
    val practice: Pair<String, String>,
)

/** The shape of the emotional wave: it follows from the channel that defines the Solar Plexus. */
enum class HdWave { TRIBAL, INDIVIDUAL, COLLECTIVE }

private val WAVE_OF_GATE = mapOf(6 to HdWave.TRIBAL, 37 to HdWave.TRIBAL, 49 to HdWave.TRIBAL,
    22 to HdWave.INDIVIDUAL, 55 to HdWave.INDIVIDUAL, 30 to HdWave.COLLECTIVE, 36 to HdWave.COLLECTIVE)

/** Several can run at once when more than one channel defines the center. */
fun HumanDesignChart.waves(): List<HdWave> =
    definedChannels.mapNotNull { WAVE_OF_GATE[it.a] ?: WAVE_OF_GATE[it.b] }.distinct().sorted()

/** The first week, the first months and the years of trying the type out in real life. */
class HdExperiment(val week: Pair<String, String>, val months: Pair<String, String>, val years: Pair<String, String>)

object HdPracticeTexts {

    val decision: Map<HdAuthority, HdDecision> = mapOf(
        HdAuthority.EMOTIONAL to HdDecision(
            before = "Say „I will tell you tomorrow“ and mean it. For small things one night is enough, for a house, a wedding or a new job give yourself weeks. Nobody serious runs away because you asked for time." to
                "Кажете „ще ви отговоря утре“ и наистина го направете. За дребните неща стига една нощ, за къща, сватба или нова работа си дайте седмици. Никой сериозен няма да избяга, защото сте поискали време.",
            signal = "Return to the question in a good mood, in a bad one and in an ordinary one. If the answer stays the same in all three, that is it. It feels calm, almost boring, without fireworks." to
                "Върнете се към въпроса в добро настроение, в лошо и в обикновено. Ако отговорът е един и същ и в трите, това е той. Усеща се спокойно, почти скучно, без фойерверки.",
            trap = "The trap is the peak: everything looks wonderful and you sign. The other trap is the bottom, when you break off something good because today is grey." to
                "Капанът е върхът: всичко изглежда чудесно и подписвате. Другият капан е дъното, когато късате нещо хубаво, защото днес е сиво.",
            practice = "For two weeks write down in the evening one word for the mood and one line about the decision that awaits you. Read all of it at once and you will see your own wave." to
                "Две седмици записвайте вечер по една дума за настроението и по един ред за решението, което ви чака. Прочетете всичко наведнъж и ще видите собствената си вълна."),
        HdAuthority.SACRAL to HdDecision(
            before = "Ask someone close to put the question so that it can be answered with yes or no. „What do you want to eat“ goes to the head; „do you want soup“ goes to the belly." to
                "Помолете близък да ви зададе въпроса така, че да се отговаря с „да“ или „не“. „Какво ти се яде“ отива в главата, „искаш ли супа“ отива в корема.",
            signal = "The answer comes at once, as a sound or a pull forward, before you have thought up a reason. If nothing stirs, for the moment it is no." to
                "Отговорът идва веднага, като звук или като тласък напред, преди да сте измислили причина. Ако нищо не трепне, засега е „не“.",
            trap = "The trap is explaining: the belly says no, and the head finds five reasons why you should. Later you pay with tiredness." to
                "Капанът е обяснението: коремът казва „не“, а главата намира пет причини защо трябва. После плащате с умора.",
            practice = "Every day let someone ask you ten trivial questions in a row, and answer only with a sound. After a week you will recognise your yes among a thousand others." to
                "Всеки ден нека някой ви задава десет дребни въпроса подред, а вие отговаряйте само със звук. След седмица ще познавате своето „да“ сред хиляда други."),
        HdAuthority.SPLENIC to HdDecision(
            before = "Do not prepare. Go and look at the place, meet the person, touch the thing. Your sense works only on what is in front of you now." to
                "Не се подготвяйте. Идете да видите мястото, срещнете човека, пипнете вещта. Усетът ви работи само с онова, което е пред вас в момента.",
            signal = "It is a soft tug, a shiver, a sudden relaxation. It says it once. Two minutes later the mind has already covered it with its own voice." to
                "Това е леко подръпване, тръпка, внезапно отпускане. Казва го веднъж. Две минути по-късно умът вече го е заглушил със своя глас.",
            trap = "The trap is waiting for proof. The other one is fear that repeats and shouts; the true signal neither repeats nor shouts." to
                "Капанът е да чакате доказателство. Другият е страхът, който се повтаря и вика, а истинският сигнал нито се повтаря, нито вика.",
            practice = "Start with things without consequences: which street to take, which queue to stand in. Follow the first hint and note what came of it." to
                "Започнете с неща без последствия: по коя улица да минете, на коя опашка да застанете. Послушайте първия намек и отбележете какво е станало."),
        HdAuthority.EGO to HdDecision(
            before = "Ask yourself directly: do I want this, and what is in it for me? For you that is not selfishness, it is the only honest measure." to
                "Попитайте се направо: искам ли го и какво печеля аз? При вас това не е егоизъм, а единствената честна мярка.",
            signal = "Listen to what you say before you have had time to polish it. If the word „I want“ comes out by itself, you have the strength. If „I have to“ comes out, you do not." to
                "Чуйте какво казвате, преди да сте успели да го изгладите. Ако „искам“ излезе само, имате сили за това. Ако излезе „трябва“, нямате.",
            trap = "The trap is proving yourself: you promise in order to look strong. A promise the heart does not want exhausts the body." to
                "Капанът е да се доказвате: обещавате, за да изглеждате силен. Обещание, което сърцето не иска, изтощава тялото.",
            practice = "For one month promise half of what you usually would and keep all of it. Note after which promises you slept well." to
                "Един месец обещавайте половината от обичайното и го спазвайте докрай. Отбелязвайте след кои обещания сте спали добре."),
        HdAuthority.SELF_PROJECTED to HdDecision(
            before = "Find a person who can listen without giving advice. Tell them in advance you want an ear, not an opinion." to
                "Намерете човек, който умее да слуша, без да съветва. Кажете му отрано, че ви трябва ухо, а не мнение.",
            signal = "Talk and listen to your own voice. When you speak about what is right for you, it sounds alive and more like you; otherwise it goes flat." to
                "Говорете и слушайте собствения си глас. Когато говорите за вярното, той звучи живо и повече като вас, иначе става равен.",
            trap = "The trap is to leave with somebody else's opinion in your pocket. The direction is in how you said it, not in what they answered." to
                "Капанът е да си тръгнете с чуждо мнение в джоба. Посоката е в това как сте го казали, а не в това какво са ви отговорили.",
            practice = "Record yourself for three minutes on the question that troubles you. Listen to it the next day as if a friend were talking." to
                "Запишете се за три минути по въпроса, който ви мъчи. Чуйте записа на другия ден, все едно говори ваш приятел."),
        HdAuthority.MENTAL to HdDecision(
            before = "Change the place. Go through the question in several surroundings: at home, in a café, on a walk. Where you feel bad, you do not think well either." to
                "Сменете мястото. Минете през въпроса на няколко места: вкъщи, в кафене, на разходка. Където ви е зле, там и не мислите добре.",
            signal = "Talk it over with several people you trust and notice when the same thing is said by you for the third time, more simply. That is where the answer lies." to
                "Обсъдете го с няколко човека, на които вярвате, и забележете кога казвате едно и също за трети път, все по-просто. Там е отговорът.",
            trap = "The trap is deciding alone, in front of the screen, at night. The mind can argue for everything and the opposite of everything." to
                "Капанът е да решавате сам, пред екрана, през нощта. Умът може да защити всичко, както и точно обратното.",
            practice = "Make a list of three places and three people who make your head clear. For any bigger question go through at least two of each." to
                "Направете списък с три места и трима души, при които главата ви се прояснява. За всеки по-голям въпрос минавайте поне през две от местата и двама от хората."),
        HdAuthority.LUNAR to HdDecision(
            before = "For what is important, ask for a month. It sounds like a lot, but a month is one full circle of the Moon and you go through all your moods with it." to
                "За важното поискайте един месец. Звучи много, но месецът е една пълна обиколка на Луната и с нея минавате през всичките си настроения.",
            signal = "Through the month the question looks different each few days. What remains after the whole circle is yours; the rest was borrowed from the people around you." to
                "През месеца въпросът изглежда различно на всеки няколко дни. Каквото остане след целия кръг, е ваше, а другото сте го взели назаем от хората наоколо.",
            trap = "The trap is other people's hurry. In a noisy company you feel sure, and on the way home you no longer know why." to
                "Капанът е чуждото бързане. В шумна компания се чувствате сигурен, а на път за вкъщи вече не знаете защо.",
            practice = "Keep a calendar of the Moon with one line a day: how you are and with whom you were. After three months the pattern repeats and you can plan by it." to
                "Водете лунен календар с по един ред на ден: как сте и с кого сте били. След три месеца шарката се повтаря и можете да планирате по нея."),
    )

    val wave: Map<HdWave, Pair<String, String>> = mapOf(
        HdWave.TRIBAL to (
            "Your wave builds up quietly. For weeks everything seems fine, a little more gathers each day, and then a trifle makes it burst. A touch, a shared meal and a clear agreement let the pressure out before that." to
                "Вашата вълна се трупа тихо. Седмици наред всичко уж е наред, всеки ден се събира по малко, а после някоя дреболия я пуква. Прегръдка, обща вечеря и ясна уговорка изпускат напрежението, преди да се стигне дотам."),
        HdWave.INDIVIDUAL to (
            "Your wave is mostly even and then suddenly jumps or drops without a cause. Do not look for a reason in others: often there is none. On such days solitude and music do more than a conversation." to
                "Вашата вълна е почти равна и изведнъж скача или пада без повод. Не търсете причината в другите, често просто няма такава. В такива дни самотата и музиката помагат повече от разговор."),
        HdWave.COLLECTIVE to (
            "Your wave climbs on expectation. You imagine how it will be, you rise with the picture, and reality drops you down. Go into the new without a script, for the experience itself, and the fall becomes shorter." to
                "Вашата вълна се качва по очакването. Представяте си как ще бъде, издигате се с картината, а действителността ви сваля. Влизайте в новото без сценарий, заради самото преживяване, и падането става по-кратко."),
    )

    val experimentIntro =
        "You do not have to believe any of this. Try it on small things and watch what changes; what does not work, leave out." to
            "Не е нужно да вярвате на всичко това. Опитайте го с дребни неща и гледайте какво се променя, а което не върши работа, оставете."

    val experiment: Map<HdType, HdExperiment> = mapOf(
        HdType.GENERATOR to HdExperiment(
            "This week begin nothing big on your own. Wait for something to come: a question, a call, a smell from the kitchen. See what your belly says and act on that." to
                "Тази седмица не започвайте сам нищо голямо. Изчакайте нещо да дойде: въпрос, обаждане, мирис от кухнята. Вижте какво казва коремът и действайте по него.",
            "Strike off your list one thing a month that you do without a wish. In the evening ask yourself whether you are pleasantly tired or merely worn out, that is your thermometer." to
                "Всеки месец махайте от списъка по едно нещо, което вършите без желание. Вечер се питайте дали сте приятно уморен, или просто изтощен, това е вашият термометър.",
            "With the years around you remain mainly things you have said yes to. The work may even be the same, but you no longer drag it behind you." to
                "С годините около вас остават предимно неща, на които сте казали „да“. Работата може дори да е същата, но вече не я влачите след себе си."),
        HdType.MANIFESTING_GENERATOR to HdExperiment(
            "This week, before each new thing, wait for a second to hear whether the belly wants it, and then say to those affected what you are about to do. Two short steps, no more." to
                "Тази седмица преди всяко ново нещо изчакайте секунда, за да чуете иска ли го коремът, и после кажете на засегнатите какво ще направите. Две кратки стъпки, не повече.",
            "Allow yourself to give up things that have gone out, without calling it failure. See which skipped steps you have had to go back for, and next time skip others." to
                "Позволете си да оставяте угасналите неща, без да го наричате провал. Вижте за кои прескочени стъпки се е наложило да се връщате и следващия път прескачайте други.",
            "Over time you stop apologising that you do three things at once. You have found your own mixture, and people come precisely for it." to
                "С времето спирате да се извинявате, че правите три неща наведнъж. Намерили сте своята смес и хората идват точно за нея."),
        HdType.PROJECTOR to HdExperiment(
            "This week give advice only where you have been asked. Count how many times you wanted to and kept silent. Go to bed before you are tired, even with a book." to
                "Тази седмица давайте съвет само там, където са ви попитали. Бройте колко пъти ви се е искало и сте замълчали. Лягайте си, преди да сте уморен, дори само с книга.",
            "Study one thing you love and let it be seen. Note who sees you and who only uses you, and move your hours from the second to the first." to
                "Изучавайте едно любимо нещо и нека се вижда. Отбелязвайте кой ви забелязва и кой само ви използва и прехвърляйте часовете си от вторите към първите.",
            "In time you work fewer hours and are worth more. The invitations are not many, but they are precise and last for years." to
                "След време работите по-малко часове и струвате повече. Поканите не са много, но са точни и траят с години."),
        HdType.MANIFESTOR to HdExperiment(
            "This week tell people what you intend before you do it. You are not asking for permission: one sentence is enough. Watch how much less they get in your way." to
                "Тази седмица казвайте на хората какво смятате да направите, преди да го направите. Не искате разрешение, стига едно изречение. Гледайте колко по-малко ви се пречкат.",
            "Notice your bursts and the empty days after them. Plan rest right after every big push and stop calling it laziness." to
                "Забелязвайте своите пориви и празните дни след тях. Предвиждайте почивка веднага след всяко голямо усилие и спрете да я наричате мързел.",
            "With the years anger comes seldom, because no one holds you back in the dark any more. You start things and calmly leave them to those who like to continue." to
                "С годините гневът идва рядко, защото вече никой не ви спира на тъмно. Започвате нещата и спокойно ги оставяте на онези, които обичат да продължават."),
        HdType.REFLECTOR to HdExperiment(
            "This week observe the places. After each one ask: did I feel good here, or only useful? Say to nobody a final yes before the week is out." to
                "Тази седмица наблюдавайте местата. След всяко се питайте: добре ли ми беше тук, или бях само полезен? Не казвайте на никого окончателно „да“, преди седмицата да е минала.",
            "Follow one full Moon after another and write a line a day. Find the one or two places where you breathe, and arrange to be there often." to
                "Следвайте луните една след друга и пишете по ред на ден. Намерете едното-две места, където дишате, и се уредете да сте там често.",
            "In time you learn that your changeability is not a lack of character. People ask you how they are doing, and you see it more clearly than they do." to
                "С времето научавате, че променливостта ви не е липса на характер. Хората ви питат как са, а вие го виждате по-ясно от тях."),
    )
}
