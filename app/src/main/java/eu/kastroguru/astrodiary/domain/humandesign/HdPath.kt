package eu.kastroguru.astrodiary.domain.humandesign

/**
 * The path: eleven planets of the chart in the order in which a person usually gets to know
 * themselves, in three stretches. The order follows a widely taught sequence over the same
 * activations; the names, the questions and every text here are our own.
 */
enum class HdPathPart { SELF, LOVE, SUCCESS }

enum class HdStep(val part: HdPathPart, val body: HdBody, val isDesign: Boolean) {
    WORK(HdPathPart.SELF, HdBody.SUN, false),
    LESSON(HdPathPart.SELF, HdBody.EARTH, false),
    VITALITY(HdPathPart.SELF, HdBody.SUN, true),
    GROUND(HdPathPart.SELF, HdBody.EARTH, true),
    ATTRACTION(HdPathPart.LOVE, HdBody.MOON, true),
    THOUGHTS(HdPathPart.LOVE, HdBody.VENUS, false),
    FEELINGS(HdPathPart.LOVE, HdBody.MARS, false),
    HEART(HdPathPart.LOVE, HdBody.VENUS, true),
    HURT(HdPathPart.SUCCESS, HdBody.MARS, true),
    PEOPLE(HdPathPart.SUCCESS, HdBody.JUPITER, true),
    PLENTY(HdPathPart.SUCCESS, HdBody.JUPITER, false),
}

data class HdPathStop(val step: HdStep, val gate: Int, val line: Int)

/** Empty when an activation is missing, so the screen can simply leave the path out. */
fun HumanDesignChart.path(): List<HdPathStop> = HdStep.values().map { step ->
    val a = (if (step.isDesign) design else personality).firstOrNull { it.body == step.body } ?: return emptyList()
    HdPathStop(step, a.gate, a.line)
}

class HdStepText(val name: Pair<String, String>, val question: Pair<String, String>)

object HdPathTexts {
    val intro: Pair<String, String> =
        "Three questions that everybody asks: who am I, how do I love, how do I succeed. Follow the line from one to eleven. Each stop is a planet from your chart, and the gate beside it says what waits there. Do not read it all in one evening: stay with one stop for as long as you recognise something in it." to
            "Три въпроса, които си задава всеки: кой съм, как обичам, как успявам. Вървете по линията от едно до единайсет. Всяка спирка е планета от вашата карта, а гейтът до нея казва какво ви чака там. Не четете всичко за една вечер — стойте на една спирка, докато разпознавате нещо свое в нея."

    val part: Map<HdPathPart, Pair<String, String>> = mapOf(
        HdPathPart.SELF to ("Who you are" to "Кой сте"),
        HdPathPart.LOVE to ("How you love" to "Как обичате"),
        HdPathPart.SUCCESS to ("How you succeed" to "Как успявате"),
    )

    val step: Map<HdStep, HdStepText> = mapOf(
        HdStep.WORK to HdStepText("Your work" to "Делото",
            "What others see when you are doing what is yours. It is not a profession but a way in which you do anything at all." to
                "Онова, което другите виждат, когато правите своето. Не е професия, а начинът, по който вършите каквото и да е."),
        HdStep.LESSON to HdStepText("The lesson" to "Урокът",
            "What life keeps putting in your way until you learn to deal with it. When things get stuck, look here first." to
                "Онова, което животът ви поднася отново и отново, докато се научите да се справяте с него. Заседнат ли нещата, погледнете първо тук."),
        HdStep.VITALITY to HdStepText("The vitality" to "Жизнеността",
            "What your body needs in order to shine. You do not see it, but those close to you know at once when it is missing." to
                "Онова, от което тялото ви има нужда, за да свети. Вие не го виждате, но близките веднага разбират кога липсва."),
        HdStep.GROUND to HdStepText("The ground" to "Опората",
            "What you stand on when everything else shakes. The older you grow, the more clearly you feel it." to
                "Онова, на което стъпвате, когато всичко друго се клати. Колкото повече остарявате, толкова по-ясно го усещате."),
        HdStep.ATTRACTION to HdStepText("The attraction" to "Привличането",
            "Whom you attract and what for. The same kind of people keep coming until you see what they show you about yourself." to
                "Кого привличате и за какво. Едни и същи хора идват отново, докато видите какво ви показват за самия вас."),
        HdStep.THOUGHTS to HdStepText("The thoughts about love" to "Мислите за любовта",
            "What you tell yourself when a relationship becomes difficult. It took shape in your teens and still sounds like the truth." to
                "Какво си казвате, когато във връзката стане трудно. Оформило се е в юношеството и още звучи като истина."),
        HdStep.FEELINGS to HdStepText("The feelings" to "Чувствата",
            "How you defend yourself when you are hurt. This defence is as old as your school bag, and it did help you then." to
                "Как се пазите, когато ви наранят. Тази защита е на възрастта на ученическата ви раница и тогава наистина ви е помагала."),
        HdStep.HEART to HdStepText("The open heart" to "Отвореното сърце",
            "What love is like in you before you learned to guard it. It comes back whenever you feel safe." to
                "Каква е любовта у вас, преди да сте се научили да я пазите. Връща се всеки път, когато се почувствате в безопасност."),
        HdStep.HURT to HdStepText("The old hurt and the calling" to "Старата болка и призванието",
            "What once hurt most is also what you later do best for others. Here the path turns from love towards the world." to
                "Онова, което някога е боляло най-много, после правите най-добре за другите. Тук пътят завива от любовта към света."),
        HdStep.PEOPLE to HdStepText("Your people" to "Вашите хора",
            "With whom you succeed. Not everyone is for you, and this gate tells by what you will know your own." to
                "С кого успявате. Не всички са за вас и този гейт казва по какво да познаете своите."),
        HdStep.PLENTY to HdStepText("The plenty" to "Изобилието",
            "How it comes to you when you stop chasing it. It usually arrives by the same way you have already opened for someone else." to
                "Как идва при вас, когато спрете да го гоните. Обикновено минава оттам, откъдето вече сте пуснали някой друг."),
    )

    /** How to get from a stop to the next one; the last stop has none. */
    val onward: Map<HdStep, Pair<String, String>> = mapOf(
        HdStep.WORK to ("Whatever you do best sooner or later meets an obstacle. Do not avoid it: it leads to the lesson." to
            "Каквото и да правите най-добре, рано или късно среща пречка. Не я заобикаляйте — тя води към урока."),
        HdStep.LESSON to ("When you stop fighting the lesson, strength is freed at once. You feel it in the body, not in the head." to
            "Щом спрете да се борите с урока, веднага се освобождава сила. Усещате го в тялото, а не в главата."),
        HdStep.VITALITY to ("Look after your body for a few weeks and the hurry goes away. Under it there is something firm." to
            "Погрижете се няколко седмици за тялото и бързането изчезва. Под него има нещо твърдо."),
        HdStep.GROUND to ("When you stand firmly, different people begin to notice you. And you no longer need them to hold you up." to
            "Когато стоите здраво, започват да ви забелязват други хора. А и вече не ви трябват, за да ви крепят."),
        HdStep.ATTRACTION to ("Notice what keeps repeating in your meetings. It is not punishment but an unfinished conversation." to
            "Забележете какво се повтаря в срещите ви. Не е наказание, а недовършен разговор."),
        HdStep.THOUGHTS to ("Catch the thought before you believe it. Behind it there is always a feeling that wants to be heard." to
            "Хванете мисълта, преди да ѝ повярвате. Зад нея винаги стои чувство, което иска да бъде чуто."),
        HdStep.FEELINGS to ("Stay with the feeling a minute longer than is comfortable. When the defence tires, the heart is under it." to
            "Останете с чувството минута повече, отколкото е удобно. Щом защитата се умори, под нея е сърцето."),
        HdStep.HEART to ("Only when you feel loved do you dare look at what hurts. That is why this stop comes before the hurt and not after it." to
            "Чак когато се почувствате обичан, се осмелявате да погледнете онова, което боли. Затова тази спирка идва преди болката, а не след нея."),
        HdStep.HURT to ("Offer to others what has helped you. Those for whom it matters will come by themselves." to
            "Предложете на другите онова, което е помогнало на вас. Хората, за които е важно, ще дойдат сами."),
        HdStep.PEOPLE to ("Among your own people you no longer have to prove anything. There giving and receiving become one and the same." to
            "Сред своите вече няма какво да доказвате. Там даването и получаването стават едно и също."),
    )

    /** The line after the dot: in what manner the gate works. Name first, then the text. */
    val line: Map<Int, HdStepText> = mapOf(
        1 to HdStepText("from the ground up" to "от основите",
            "First you need to know what you are standing on. Take your time to study it, and then you are calm." to
                "Първо ви трябва да знаете на какво стъпвате. Дайте си време да го проучите и после сте спокоен."),
        2 to HdStepText("by nature" to "по природа",
            "It comes to you by itself and you do not know how. Do not analyse it: do it, and let others call you out." to
                "Идва ви отвътре и не знаете как. Не го разнищвайте — правете го и оставете другите да ви повикат."),
        3 to HdStepText("by trial and error" to "с проба и грешка",
            "You learn by bumping into things. What did not work is not a failure, but knowledge that nobody can take from you." to
                "Учите се, като се блъскате в нещата. Онова, което не е станало, не е провал, а знание, което никой не може да ви вземе."),
        4 to HdStepText("through friends" to "чрез приятели",
            "It opens up through people you already know. One warm conversation does more than a hundred letters to strangers." to
                "Отваря се чрез хора, които вече познавате. Един топъл разговор върши повече от сто писма до непознати."),
        5 to HdStepText("for everyone" to "за всички",
            "People expect a solution from you and see in you more than you have said. Give something practical and then step back in time." to
                "Хората очакват от вас решение и виждат у вас повече, отколкото сте казали. Дайте нещо практично и се оттеглете навреме."),
        6 to HdStepText("with time" to "с времето",
            "You see it whole only from a distance and ripen late. Do not hurry: what you are still trying out today you will later simply be." to
                "Виждате го цяло едва отдалеч и узрявате късно. Не бързайте — онова, което днес още пробвате, един ден просто ще бъдете."),
    )
}
