package eu.kastroguru.astrodiary.domain.sky

import eu.kastroguru.astrodiary.domain.interpretation.Bilingual
import eu.kastroguru.astrodiary.domain.interpretation.t

/** What each event in the sky is, and what it has always been taken to mean. */
object SkyEventTexts {

    fun of(e: SkyEvent): Bilingual = when (e.kind) {
        SkyEventKind.SOLAR_ECLIPSE -> solar
        SkyEventKind.LUNAR_ECLIPSE -> lunar
        SkyEventKind.MORNING_FIRST -> morningFirst.getValue(e.bodyKey!!)
        SkyEventKind.MORNING_LAST -> morningLast
        SkyEventKind.EVENING_FIRST -> if (e.bodyKey == "venus") eveningVenus else eveningMercury
        SkyEventKind.EVENING_LAST -> eveningLast
        SkyEventKind.CONJUNCTION -> conjunction
        SkyEventKind.MOON_MEETS_PLANET -> moonMeets
        SkyEventKind.RETROGRADE_BEGINS -> retrogradeBegins.getValue(e.bodyKey!!)
        SkyEventKind.RETROGRADE_ENDS -> retrogradeEnds
        SkyEventKind.NEW_MOON -> newMoon
        SkyEventKind.FULL_MOON -> fullMoon
        SkyEventKind.EQUINOX -> equinox
        SkyEventKind.SOLSTICE -> if (e.signIndex == 3) solsticeCancer else solsticeCapricorn
        SkyEventKind.SUN_ENTERS_SIGN -> ingress
    }

    private val solar = t(
        "The Moon steps in front of the Sun and for a while the day forgets itself. What is ready to end usually ends around now, and something you had not planned takes its place. Do not rush to decide; watch what drops away by itself.",
        "Луната застава пред Слънцето и за малко денят забравя, че е ден. Около затъмнение обикновено си отива онова, което и без това е свършило, а на негово място идва нещо, което не сте планирали. Не бързайте с решенията — гледайте какво отпада само.",
    )
    private val lunar = t(
        "The Earth's shadow crosses the full Moon and turns it to copper. Feelings that were kept in order come up all at once, often about home or someone close. What you see tonight was there before; now it is lit differently.",
        "Земната сянка минава през пълната Луна и я оцветява в мед. Чувства, които сте държали подредени, излизат наведнъж — често около дома или близък човек. Това, което виждате тази нощ, е било там и преди; просто сега светлината е друга.",
    )
    private val morningFirst = mapOf(
        "mercury" to t(
            "Mercury is back in the dawn after hiding behind the Sun's light. Ideas that went round in circles start to come out as sentences. A good few days to say the first version aloud, even if it is not polished.",
            "Меркурий отново се вижда призори, след като беше скрит в светлината на Слънцето. Мисли, които се въртяха в кръг, започват да излизат като изречения. Добри дни да кажете първата версия на глас, дори да не е излъскана.",
        ),
        "venus" to t(
            "Venus returns as the morning star. This is her bold face: she no longer waits to be chosen, she chooses. You may find you know what you want in love or money before you can explain it.",
            "Венера се връща като Зорница. Това е смелото ѝ лице: вече не чака да бъде избрана, а избира. Може да откриете, че знаете какво искате в любовта или с парите, преди да можете да го обясните.",
        ),
        "mars" to t(
            "Mars rises ahead of the Sun for the first time in months. The ancients watched for this morning as the start of a campaign. Strength that felt spent comes back, so give it a goal before it finds a quarrel.",
            "За първи път от месеци Марс изгрява преди Слънцето. Древните са чакали тази сутрин като начало на поход. Силата, която ви се струваше изчерпана, се връща — дайте ѝ цел, преди сама да си намери кавга.",
        ),
        "jupiter" to t(
            "Jupiter steps out of the Sun's light and into the dawn: the year's quiet promise. Something begins to grow that will not look like much for a while. Back it early.",
            "Юпитер излиза от светлината на Слънцето и се показва на зазоряване — тихото обещание на годината. Започва да расте нещо, което още известно време няма да изглежда голямо. Подкрепете го рано.",
        ),
        "saturn" to t(
            "Saturn is visible again before sunrise. A new stretch of work begins, the kind that is measured in years. Start with one duty you mean to keep, not with five.",
            "Сатурн отново се вижда преди изгрев. Започва нов отрязък работа — от онази, която се мери с години. Почнете с едно задължение, което наистина ще спазите, а не с пет.",
        ),
    )
    private val morningLast = t(
        "One last dawn, and then the planet slips into the Sun's light and out of sight. What it stands for goes on working where you cannot see it. Finish what is open; the next round starts in the evening sky.",
        "Още една сутрин и планетата потъва в светлината на Слънцето. Онова, за което отговаря, продължава да работи, само че скрито. Довършете започнатото — следващият кръг тръгва от вечерното небе.",
    )
    private val eveningVenus = t(
        "Venus appears at dusk as the evening star. This is the Venus that brings people together: easier company, warmer rooms, a taste for beautiful things. Invite someone.",
        "Венера се появява на здрачаване като Вечерница. Това е Венера, която събира хората: по-лесно общуване, по-топли стаи, вкус към красивото. Поканете някого.",
    )
    private val eveningMercury = t(
        "Mercury shows itself low in the dusk, for a week or two at most. Conversations come easier and news travels fast. Look west soon after sunset; it sets before the sky is fully dark.",
        "Меркурий се показва ниско в здрача, най-много за седмица-две. Разговорите вървят по-леко, а новините се движат бързо. Погледнете на запад скоро след залез — скрива се, преди да се е стъмнило съвсем.",
    )
    private val eveningLast = t(
        "The planet is seen at dusk for the last time and then goes under the Sun's rays. The ancients called it a planet going down into its rest. Do not force what it rules in the coming weeks; let it gather strength.",
        "Планетата се вижда за последно на здрачаване и после се скрива в лъчите на Слънцето. Древните са казвали, че слиза да почине. През следващите седмици не насилвайте нещата, за които отговаря — оставете ги да съберат сила.",
    )
    private val conjunction = t(
        "Two planets stand side by side, close enough to cover with a finger. What each of them stands for now happens in one place and at one time. Go out and look: this is a meeting you can see without a chart.",
        "Две планети стоят една до друга, толкова близо, че се закриват с пръст. Това, за което отговаря всяка от тях, сега се случва на едно място и по едно време. Излезте и погледнете — тази среща се вижда и без карта.",
    )
    private val moonMeets = t(
        "The Moon passes close to a bright planet tonight. It lasts only hours and colours the mood more than the events. An easy night to find that planet in the sky, even if you never have.",
        "Тази нощ Луната минава близо до ярка планета. Трае само часове и оцветява повече настроението, отколкото събитията. Лесна нощ да намерите тази планета на небето, дори никога да не сте я търсили.",
    )
    private val retrogradeBegins = mapOf(
        "mercury" to t(
            "Mercury stops and turns back. Messages get crossed, old names return, and what you thought was settled asks to be read again. Check twice, sign later, and answer the letter you never answered.",
            "Меркурий спира и тръгва назад. Съобщенията се разминават, стари имена се обаждат, а онова, което смятахте за решено, иска да бъде прочетено пак. Проверявайте по два пъти, подписвайте по-късно и отговорете на писмото, на което така и не отговорихте.",
        ),
        "venus" to t(
            "Venus stops and turns back, something she does only every year and a half. Old love, old prices and old tastes come up for review. Look at what you value now, and leave new haircuts and big purchases for later.",
            "Венера спира и тръгва назад — случва се само веднъж на година и половина. Стара любов, стари цени и стари вкусове идват за преглед. Вижте какво цените сега, а новата прическа и голямата покупка оставете за после.",
        ),
        "mars" to t(
            "Mars stops and turns back. Pushing harder brings less, and old anger may ask for its turn. Change the way you go about it instead of the goal.",
            "Марс спира и тръгва назад. Колкото повече натискате, толкова по-малко се получава, а стар гняв може да си поиска реда. Сменете начина, не целта.",
        ),
        "jupiter" to t(
            "Jupiter turns back for about four months. Outward growth slows so that you can catch up with it inwardly. Ask which of your promises you still believe in.",
            "Юпитер тръгва назад за около четири месеца. Растежът навън се забавя, за да го настигнете отвътре. Попитайте се в кои от обещанията си още вярвате.",
        ),
        "saturn" to t(
            "Saturn turns back for about four and a half months. Work you thought was finished comes back for correction, and usually rightly. Mend the foundation while nobody is hurrying you.",
            "Сатурн тръгва назад за около четири месеца и половина. Работа, която смятахте за приключена, се връща за поправка — обикновено с право. Оправете основата, докато никой не ви припира.",
        ),
        "uranus" to t(
            "Uranus turns back for about five months. The changes around you quiet down and the ones inside you get louder. You will know what you want to be free of before you know what comes instead.",
            "Уран тръгва назад за около пет месеца. Промените около вас утихват, а тези във вас се чуват по-силно. Ще разберете от какво искате да се освободите, преди да знаете какво идва на негово място.",
        ),
        "neptune" to t(
            "Neptune turns back for a little over five months. The haze thins and some things look plainer than you would like. Better to see them now than to go on guessing.",
            "Нептун тръгва назад за малко повече от пет месеца. Мъглата изтънява и някои неща изглеждат по-обикновени, отколкото ви се иска. По-добре да ги видите сега, отколкото да продължите да гадаете.",
        ),
        "pluto" to t(
            "Pluto turns back for about five months. The pressure moves from outside to inside, where the real grip is. Notice what you are still holding with both hands.",
            "Плутон тръгва назад за около пет месеца. Натискът се мести отвън навътре — там, където е истинската хватка. Забележете какво още държите с две ръце.",
        ),
    )
    private val retrogradeEnds = t(
        "The planet stops and moves forward again. What was stuck does not start at once; give it a week or two to gather speed. You now know something you did not know when it turned back.",
        "Планетата спира и отново тръгва напред. Заседналото не потегля веднага — дайте му седмица-две да набере скорост. Вече знаете нещо, което не знаехте, когато тя тръгна назад.",
    )
    private val newMoon = t(
        "The night sky is without a Moon: a clean page. Begin something small and say nothing about it yet. In two weeks you will see what came of it.",
        "Нощното небе е без Луна — чист лист. Започнете нещо малко и още не го разказвайте. След две седмици ще видите какво е излязло от него.",
    )
    private val fullMoon = t(
        "The Moon is fully lit and hides nothing. What you began two weeks ago shows its result, and people say more than they meant to. Sleep may be light; so may be the wallet.",
        "Луната е осветена цялата и не крие нищо. Започнатото преди две седмици показва резултата си, а хората казват повече, отколкото са мислили. Сънят може да е лек — и портфейлът също.",
    )
    private val equinox = t(
        "Day and night weigh the same and the season turns. It is a natural line to draw: what comes with you and what stays behind. Whatever you set in order now holds for a whole quarter.",
        "Денят и нощта тежат еднакво и сезонът се обръща. Естествено място да теглите черта: какво идва с вас и какво остава. Каквото подредите сега, държи цяло тримесечие.",
    )
    private val solsticeCancer = t(
        "The Sun has climbed as far north as it goes and stands still for a few days. North of the equator this is the longest day. A turning point at full light: enjoy what has grown before you ask for more.",
        "Слънцето е стигнало най-северната си точка и няколко дни сякаш стои на място. На север от екватора това е най-дългият ден. Обрат в пълна светлина: порадвайте се на пораслото, преди да искате още.",
    )
    private val solsticeCapricorn = t(
        "The Sun has gone as far south as it goes and stands still for a few days. North of the equator this is the longest night, and from here the light returns. A quiet, serious start: choose what you will carry through the winter.",
        "Слънцето е стигнало най-южната си точка и няколко дни сякаш стои на място. На север от екватора това е най-дългата нощ, а оттук нататък светлината се връща. Тихо и сериозно начало: изберете какво ще пренесете през зимата.",
    )
    private val ingress = t(
        "The Sun moves into the next sign and the month changes its tone. What mattered last week matters a little less, and something else steps forward. Notice what you reach for first.",
        "Слънцето влиза в следващия знак и месецът сменя тона си. Важното от миналата седмица тежи малко по-малко, а напред излиза друго. Забележете към какво посягате първо.",
    )
}
