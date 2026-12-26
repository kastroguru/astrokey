package eu.kastroguru.astrodiary.ui.help

import android.content.Context
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import eu.kastroguru.astrodiary.R
import eu.kastroguru.astrodiary.data.loc

/** One word of the trade, explained to someone who meets it for the first time. English to Bulgarian. */
class Term(val name: Pair<String, String>, val text: Pair<String, String>)

/**
 * The words and signs the screens use. Opened from the question mark of any screen, and for the
 * planet table straight from its header, where the abbreviations are.
 */
object Glossary {

    /** What the planet table shows, in the order of its columns. */
    val table: List<Term> = listOf(
        Term("R and S beside a planet" to "R и S до планетата",
            "R means retrograde: seen from the Earth, the planet seems to go backwards. S means it is almost standing still, just before it turns. Both are read as a theme that works inwards first." to
                "R значи ретроградна: погледната от Земята, планетата сякаш върви назад. S значи, че почти е спряла, точно преди да обърне посоката. И двете се четат като тема, която първо работи навътре."),
        Term("Sign" to "Знак",
            "The sky is divided into twelve equal parts of 30 degrees, from Aries to Pisces. The sign says how the planet acts: directly, cautiously, warmly." to
                "Небето е разделено на дванадесет равни части по 30 градуса, от Овен до Риби. Знакът казва как действа планетата: направо, предпазливо, топло."),
        Term("Color of a sign" to "Цветът на знака",
            "It shows the element: red for fire, brown for earth, ochre for air, blue for water. Signs of one element understand each other easily." to
                "Показва стихията: червено за огън, кафяво за земя, охра за въздух, синьо за вода. Знаците от една стихия лесно се разбират."),
        Term("Dg · dignity" to "Дост. · достойнство",
            "How comfortable the planet is in its sign. Dm: at home, it does its work easily. Ex: an honoured guest, at its strongest. Dt: in a foreign place, it has to adapt. Fl: hardest of all, it needs patience. An empty cell means an ordinary position. It is not a mark for the person." to
                "Колко удобно ѝ е на планетата в нейния знак. Dm: у дома си, върши работата си лесно. Ex: на почит, най-силна. Dt: на чуждо място, трябва да се нагажда. Fl: най-трудно, иска търпение. Празна клетка значи обикновено положение. Това не е оценка за човека."),
        Term("Degree" to "Градус",
            "Exactly where in the sign the planet stands, from 0 to 29 degrees and from 0 to 59 minutes. Two planets at close degrees are likely to be connected by an aspect." to
                "Къде точно в знака стои планетата, от 0 до 29 градуса и от 0 до 59 минути. Две планети на близки градуси вероятно са свързани с аспект."),
        Term("H · house" to "Д · дом",
            "The houses are twelve areas of life: yourself, money, talk, home, love, work, partnership, crises, journeys, career, friends, solitude. The number says where in life the planet is seen most." to
                "Домовете са дванадесет области от живота: вие самите, парите, общуването, домът, любовта, работата, партньорството, кризите, пътуванията, кариерата, приятелите, самотата. Числото казва къде в живота планетата личи най-много."),
    )

    val chart: List<Term> = listOf(
        Term("Ascendant (Asc)" to "Асцендент (Asc)",
            "The degree that was rising in the east when you were born. It speaks of the first impression and the way you enter a room. It moves by about a degree every four minutes, so it needs an exact hour." to
                "Градусът, който е изгрявал на изток, когато сте се родили. Говори за първото впечатление и за начина, по който влизате в една стая. Мести се с около градус на всеки четири минути, затова иска точен час."),
        Term("Midheaven (MC)" to "Меридиан (MC)",
            "The highest point of the chart. It is read as the direction outwards: work, name, what people know you for." to
                "Най-високата точка на картата. Чете се като посока навън: работата, името, с какво ви знаят хората."),
        Term("Descendant and IC" to "Десцендент и Имум цели",
            "The points opposite the Ascendant and the Midheaven. The first speaks of what you look for in a partner, the second of home and roots." to
                "Точките срещу Асцендента и Меридиана. Първата говори какво търсите в партньора, втората за дома и корените."),
        Term("House cusp" to "Куспид на дом",
            "The line where a house begins. The sign on it colours the whole house." to
                "Линията, от която започва домът. Знакът върху нея оцветява целия дом."),
        Term("Ruler of a house" to "Владетел на дом",
            "The planet that rules the sign on the cusp. Where it stands, there the matters of that house are decided. We use the ancient rulers: Mars for Scorpio, Saturn for Aquarius, Jupiter for Pisces." to
                "Планетата, която управлява знака на куспида. Където стои тя, там се решават въпросите на този дом. Ползваме древните владетели: Марс за Скорпион, Сатурн за Водолей, Юпитер за Риби."),
        Term("House system" to "Домова система",
            "A way of dividing the sky into houses. The planets and signs do not change, only the borders of the houses. You choose it in Settings; if you are not sure, leave Placidus." to
                "Начин небето да се раздели на домове. Планетите и знаците не се променят, само границите на домовете. Избира се в Настройки; ако не сте сигурни, оставете Плацидус."),
        Term("North Node (Rahu)" to "Северен възел (Раху)",
            "Not a planet but a point where the Moon's path crosses the Sun's. It is read as what you are growing towards; the point opposite it, as what already comes naturally." to
                "Не е планета, а точка, в която пътят на Луната пресича този на Слънцето. Чете се като онова, към което растете, а точката срещу него като онова, което вече ви се удава."),
        Term("Lilith" to "Лилит",
            "The farthest point of the Moon's orbit. It is read as the place where you refuse to be tamed." to
                "Най-далечната точка от орбитата на Луната. Чете се като мястото, на което отказвате да ви опитомят."),
        Term("Chiron" to "Хирон",
            "A small body between Saturn and Uranus. It is read as a sore place that turns into a skill for helping others." to
                "Малко тяло между Сатурн и Уран. Чете се като болно място, което се превръща в умение да помагате на другите."),
    )

    val aspects: List<Term> = listOf(
        Term("Aspect" to "Аспект",
            "An angle between two planets at which they work together. The closer it is to the exact number, the stronger it is." to
                "Ъгъл между две планети, при който те действат заедно. Колкото по-близо е до точното число, толкова е по-силен."),
        Term("☌ Conjunction, 0°" to "☌ Конюнкция, 0°",
            "Two planets in one place. They merge and it is hard to tell one from the other." to
                "Две планети на едно място. Сливат се и трудно се различава едната от другата."),
        Term("✶ Sextile, 60°" to "✶ Секстил, 60°",
            "An opportunity. It helps, but only if you take a step yourself." to
                "Възможност. Помага, но само ако и вие направите крачка."),
        Term("□ Square, 90°" to "□ Квадрат, 90°",
            "Friction. The two want different things and make you act." to
                "Търкане. Двете искат различни неща и ви карат да действате."),
        Term("△ Trine, 120°" to "△ Тригон, 120°",
            "Ease. It flows by itself, and therefore we often fail to notice it." to
                "Лекота. Върви от само себе си и затова често не го забелязваме."),
        Term("⚻ Quincunx, 150°" to "⚻ Квинкунс, 150°",
            "Two that do not understand each other. It calls for constant small adjustments." to
                "Две планети, които не се разбират. Иска постоянни дребни нагаждания."),
        Term("☍ Opposition, 180°" to "☍ Опозиция, 180°",
            "Two ends of one rope. Often you live the one and meet the other in people." to
                "Двата края на едно въже. Често живеете единия, а другия срещате у хората."),
        Term("Orb" to "Орбис",
            "How many degrees the aspect is away from exact. A small number means strong." to
                "С колко градуса аспектът се разминава с точния. Малко число значи силен."),
        Term("Transit" to "Транзит",
            "A planet in today's sky touches a place in your birth chart. It lasts from hours for the Moon to months for the slow planets." to
                "Планета от днешното небе докосва място от рождената ви карта. Трае от часове при Луната до месеци при бавните планети."),
        Term("Primary directions" to "Примарни дирекции",
            "An old technique in which one degree of the sky's rotation is about a year of life. It speaks of large chapters, not of days." to
                "Стара техника, при която един градус от въртенето на небето е около година живот. Говори за големи глави, а не за дни."),
        Term("Synastry" to "Синастрия",
            "Comparing the charts of two people: what one needs and whether the other has it." to
                "Сравняване на картите на двама души: от какво има нужда единият и дали другият го носи."),
    )

    val humanDesign: List<Term> = listOf(
        Term("Type and strategy" to "Тип и стратегия",
            "There are five types. The type says how your energy works, the strategy is the simplest rule for using it without resistance." to
                "Типовете са пет. Типът казва как работи енергията ви, а стратегията е най-простото правило да я ползвате без съпротива."),
        Term("Authority" to "Авторитет",
            "The place in you from which reliable decisions come. In almost no one is it the head." to
                "Мястото във вас, от което идват сигурните решения. Почти при никого не е главата."),
        Term("Center" to "Център",
            "One of the nine shapes in the picture. Colored means defined, the energy there is constant. White means open: there you take in and amplify what is around you." to
                "Една от деветте фигури на картината. Оцветен значи дефиниран, там енергията ви е постоянна. Светъл значи отворен: там приемате и усилвате онова, което е около вас."),
        Term("Gate" to "Гейт",
            "One of the 64 numbers in the centers. It is active when a planet stood there. In 24.3 the first number is the gate, the second the line, that is the manner." to
                "Едно от 64-те числа в центровете. Активен е, когато там е стояла планета. В 24.3 първото число е гейтът, а второто линията, тоест начинът."),
        Term("Channel" to "Канал",
            "A line between two gates. When both are active, the centers at its ends are defined. If only one is, the gate hangs and looks for the other in people." to
                "Линия между два гейта. Когато и двата са активни, центровете в краищата ѝ са дефинирани. Ако е само единият, той виси и търси другия у хората."),
        Term("Personality and Design" to "Личност и Дизайн",
            "Two moments: birth, and about 88 days before it. The first is what you know about yourself, the second is what others see in you before you do." to
                "Два момента: раждането и около 88 дни преди него. Първият е онова, което знаете за себе си, вторият е онова, което другите виждат у вас преди вас."),
        Term("Profile" to "Профил",
            "Two numbers from 1 to 6, for example 3/5. It is the role in which you learn and in which others see you." to
                "Две числа от 1 до 6, например 3/5. Това е ролята, в която се учите и в която ви виждат другите."),
        Term("Not-self" to "Не-Аз",
            "The feeling that tells you that you have strayed: frustration, anger, bitterness or disappointment, according to the type. It is a signal, not a fault." to
                "Чувството, което показва, че сте се отклонили: раздразнение, гняв, горчивина или разочарование според типа. Това е сигнал, а не недостатък."),
        Term("Incarnation cross" to "Инкарнационен кръст",
            "The four gates of the Sun and the Earth at both moments. It is read as the broad theme of life. The names and texts in this app are our own." to
                "Четирите гейта на Слънцето и Земята в двата момента. Чете се като голямата тема на живота. Имената и текстовете в приложението са наши."),
    )

    val all: List<Term> = chart + table + aspects + humanDesign

    fun show(context: Context, terms: List<Term> = all) {
        MaterialAlertDialogBuilder(context)
            .setTitle(R.string.glossary)
            .setItems(terms.map { it.name.loc() }.toTypedArray()) { _, i ->
                MaterialAlertDialogBuilder(context)
                    .setTitle(terms[i].name.loc())
                    .setMessage(terms[i].text.loc())
                    .setNegativeButton(R.string.glossary_back) { _, _ -> show(context, terms) }
                    .setPositiveButton(R.string.help_got_it, null)
                    .show()
            }
            .setPositiveButton(R.string.help_got_it, null)
            .show()
    }
}
