package eu.kastroguru.astrodiary.domain.humandesign

/** The questions people actually ask about their type, answered in everyday language. */
class HdTypeAnswers(
    val who: Pair<String, String>,
    val resistance: Pair<String, String>,
    val offTrack: Pair<String, String>,
    val secret: Pair<String, String>,
    val reward: Pair<String, String>,
)

object HdTypeGuide {
    val answers: Map<HdType, HdTypeAnswers> = mapOf(
        HdType.GENERATOR to HdTypeAnswers(
            who = "You are the one who has the strength to do things and to go on doing them. In the morning the battery is full, and it wants to be emptied by evening on something you like. People feel that warmth and come to you with requests, questions and offers." to
                "Вие сте човекът, който има сили да прави нещата и да продължава да ги прави. Сутрин батерията е пълна и до вечерта иска да се изпразни за нещо, което ви харесва. Хората усещат тази топлина и идват при вас с молби, въпроси и предложения.",
            resistance = "Things resist when you start them from the head: because it is time, because it is sensible, because others are doing it. The second cause is a polite yes. You have promised with your mouth while your belly was silent, and now every step weighs a ton." to
                "Нещата се опъват, когато ги започвате от главата: защото е време, защото е разумно, защото другите го правят. Втората причина е учтивото „да“. Обещали сте с уста, докато коремът ви е мълчал, и сега всяка крачка тежи тон.",
            offTrack = "Off track you are irritated and do not know at whom. You quit just before the result, start something else, and in half a year you are at the same spot. In the evening you are tired but not sleepy, because the strength was spent on somebody else's things." to
                "Извън пътя сте раздразнен и не знаете на кого. Отказвате се точно преди резултата, започвате друго и след половин година сте на същото място. Вечер сте уморен, но не ви се спи, защото силите са отишли за чужди неща.",
            secret = "Do not look for the thing, let it come to you and notice what your body says. A question that can be answered with yes or no works best: ask someone close to put it to you aloud. The first sound, before the explanation, is the answer." to
                "Не търсете нещото — оставете го да дойде и забележете какво казва тялото. Най-добре работи въпрос, на който се отговаря с „да“ или „не“: помолете близък да ви го зададе на глас. Първият звук, преди обяснението, е отговорът.",
            reward = "The reward is satisfaction: that good tiredness after a day spent on what is yours. You need nobody to praise you, because the work itself has already paid you. From there money and people come more easily than from any plan." to
                "Наградата е удовлетворението — онази хубава умора след ден, прекаран във вашето нещо. Не ви трябва някой да ви похвали, защото самата работа вече ви е платила. Оттам парите и хората идват по-лесно, отколкото от който и да е план."),
        HdType.MANIFESTING_GENERATOR to HdTypeAnswers(
            who = "You are quick and you do several things at once, and that is not a lack of discipline. You find the short way by walking it, and leave behind what no longer works. Your life looks like a zigzag from the outside, and from the inside it is a straight line." to
                "Вие сте бърз и правите няколко неща наведнъж, и това не е липса на дисциплина. Намирате прекия път, като минете по него, и оставяте онова, което вече не работи. Отвън животът ви прилича на зигзаг, а отвътре си е права линия.",
            resistance = "People brake you when you have already changed direction and have not told them. The other brake is the skipped step: you ran past something small, and now you must go back for it. And the heaviest one is trying to be a person with a single profession." to
                "Хората ви спират, когато вече сте сменили посоката, а не сте им казали. Другата спирачка е прескочената стъпка: минали сте на бегом покрай нещо малко и сега трябва да се върнете за него. А най-тежката е опитът да сте човек с една-единствена професия.",
            offTrack = "Off track you are both impatient and angry. You drive ten things at once and none of them pleases you, you snap at slow people and finish their sentences. The body has long since said no, but the speed has drowned it out." to
                "Извън пътя сте едновременно нетърпелив и ядосан. Движите десет неща и нито едно не ви радва, сопвате се на бавните и им довършвате изреченията. Тялото отдавна е казало „не“, но скоростта го е заглушила.",
            secret = "First the inner yes, then a test, then full speed. Try the thing for an hour before you promise it for a year. And say in one sentence what you are about to do: it takes ten seconds and saves a week of explanations." to
                "Първо вътрешното „да“, после проба, после пълна скорост. Опитайте нещото за час, преди да го обещаете за година. И кажете с едно изречение какво ще направите — отнема десет секунди и спестява седмица обяснения.",
            reward = "You receive satisfaction with a taste of peace: a lot has been done, and nobody is chasing you. The scattered interests turn out to be parts of one thing that only you could have put together." to
                "Получавате удовлетворение с вкус на спокойствие: свършено е много и никой не ви гони. Разпилените интереси се оказват части от едно нещо, което само вие сте можели да сглобите."),
        HdType.MANIFESTOR to HdTypeAnswers(
            who = "You are the one who starts things. You do not need permission, a sign or a team in order to begin, and others notice that you have entered before you say a word. You are not made for steady pushing: you light the fire, and somebody else keeps it." to
                "Вие сте човекът, който поставя началото. Не ви трябва разрешение, знак или екип, за да тръгнете, и другите забелязват, че сте влезли, преди да сте казали дума. Не сте създаден за равномерно бутане: вие палите огъня, а го поддържа друг.",
            resistance = "Resistance comes from surprise. People have no idea what you are up to, so they try to stop you or keep an eye on you. Often this began in childhood, when you were told to ask first, and you learned to act in secret." to
                "Съпротивата идва от изненадата. Хората нямат представа какво сте намислили и затова се опитват да ви спрат или да ви държат под око. Често това е започнало още в детството, когато са ви казвали първо да питате, а вие сте се научили да действате тайно.",
            offTrack = "Off track you are angry, openly or with an icy silence. You either break through and leave people behind you hurt, or you give up and do as you are told. The second is worse, because nobody sees what it costs you." to
                "Извън пътя сте гневен — открито или с ледено мълчание. Или пробивате и зад вас остават наранени хора, или се отказвате и правите каквото ви кажат. Второто е по-лошо, защото никой не вижда какво ви струва.",
            secret = "Tell those it will touch, before you do it. This is not asking: it is a sentence, not a question. And rest between two pushes without guilt, because your strength comes in waves and not from a socket." to
                "Кажете на онези, които ще засегне, преди да го направите. Това не е питане: то е изречение, а не въпрос. И почивайте между два тласъка без вина, защото силата ви идва на вълни, а не от контакт.",
            reward = "The reward is peace. Nobody is pulling you by the sleeve, the thing has got moving, and you can walk away from it. In that quiet the next beginning comes." to
                "Наградата е мирът. Никой не ви дърпа за ръкава, нещото е тръгнало и вие можете да се отдалечите от него. В тази тишина идва следващото начало."),
        HdType.PROJECTOR to HdTypeAnswers(
            who = "You see people. While others are working, you notice who is in the wrong place, where strength is being lost and how it could be easier. You are not made for eight hours of pushing, but one good question of yours can be worth somebody's week." to
                "Вие виждате хората. Докато другите работят, вие забелязвате кой не е на мястото си, къде изтича сила и как би станало по-лесно. Не сте създаден за осем часа бутане, но един ваш добър въпрос може да струва колкото нечия седмица.",
            resistance = "It begins the moment you give advice nobody asked for. You are right, and precisely for that reason they are cross with you. The other source is the pace: you try to keep up with people who have a motor, on a borrowed charge." to
                "Започва в мига, в който дадете съвет, който никой не е поискал. Прав сте и точно затова ви се сърдят. Другият източник е темпото: опитвате се да вървите в крак с хора, които имат мотор, а вие карате на зает ток.",
            offTrack = "Off track you are bitter: you gave so much, and they thanked someone else. You prove yourself with more work, collapse, and then envy those who manage. Bitterness is not your character, it is a signal that you entered without being invited." to
                "Извън пътя ви горчи: толкова сте дали, а са благодарили на друг. Доказвате се с още работа, рухвате и после завиждате на онези, които смогват. Горчивината не е характер, а сигнал, че сте влезли непоканен.",
            secret = "Study what you love and let it show, then wait to be asked. For the big things, such as work, love and home, look for a real invitation: the person names precisely what they see in you. Until then rest more than seems decent to you." to
                "Учете онова, което обичате, и нека си личи, а после изчакайте да ви попитат. За големите неща — работа, любов, дом — търсете истинска покана: човекът назовава точно какво вижда у вас. Дотогава почивайте повече, отколкото ви се струва прилично.",
            reward = "The reward is success, and of a particular kind: you are seen for what you really are. The right people come with the right question, and what costs you little is of great worth to them." to
                "Наградата е успехът, и то особен вид успех: виждат ви такъв, какъвто сте. Точните хора идват с точния въпрос и онова, което на вас струва малко, за тях е ценно."),
        HdType.REFLECTOR to HdTypeAnswers(
            who = "You are a mirror. In a merry company you are merry, in a tense office your stomach hurts, and by evening you no longer know what was yours. This is how you know a place better than those who live in it." to
                "Вие сте огледало. Във весела компания сте весел, в напрегнат офис ви боли стомах, а вечер вече не знаете кое е било ваше. Точно така познавате едно място по-добре от хората, които живеят в него.",
            resistance = "Everything becomes hard when they hurry you. They want an answer by Friday, and your answer today is different from the one yesterday. The second cause is the place itself: in the wrong surroundings no effort helps." to
                "Всичко се затруднява, когато ви припират. Искат отговор до петък, а днешният ви отговор е различен от вчерашния. Втората причина е самото място: в грешна среда никакво усилие не помага.",
            offTrack = "Off track you are disappointed in people and in yourself. You choose one of other people's roles so as finally to be someone, and it soon chafes. You feel invisible, while you are looking at everyone." to
                "Извън пътя сте разочарован от хората и от себе си. Избирате си някоя чужда роля, за да сте най-после някой, и тя скоро започва да убива. Чувствате се невидим, а през това време вие гледате всички.",
            secret = "For big decisions give yourself a full month and talk it over with different people, listening mostly to yourself. Choose the place first and only then the work and the people. And spend some time alone every day, to put down what is not yours." to
                "За големите решения си дайте цял месец и говорете с различни хора, като слушате най-вече себе си. Изберете първо мястото, а чак после работата и хората. И всеки ден оставайте малко сам, за да оставите чуждото.",
            reward = "The reward is wonder. Every day is a little different, and you meet it with the curiosity of a guest. People come to you to learn how things really are with them." to
                "Наградата е удивлението. Всеки ден е малко по-различен и вие го посрещате с любопитството на гост. Хората идват при вас, за да разберат как са наистина."),
    )
}
