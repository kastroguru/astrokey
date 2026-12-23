package eu.kastroguru.astrodiary.domain.humandesign

/**
 * The four arrows read together. The code is the customary one: P is the Personality (mind, then
 * view), D the Design (body, then surroundings); L points left, R right.
 */
val HdVariables.code: String get() {
    fun l(a: HdArrow) = if (a == HdArrow.LEFT) "L" else "R"
    return "P${l(motivationArrow)}${l(perspectiveArrow)} D${l(determinationArrow)}${l(environmentArrow)}"
}

enum class HdArrowPlace { MIND, VIEW, BODY, SURROUNDINGS }

class HdArrowText(val name: Pair<String, String>, val text: Pair<String, String>)

object HdArrowTexts {
    val arrow: Map<Pair<HdArrowPlace, HdArrow>, HdArrowText> = mapOf(
        (HdArrowPlace.MIND to HdArrow.LEFT) to HdArrowText("strategic" to "стратегически",
            "Your mind likes a goal, a plan and steps. Give it something to work out, otherwise it starts working out your worries." to
                "Умът ви обича цел, план и стъпки. Дайте му нещо за решаване, иначе започва да решава тревогите ви."),
        (HdArrowPlace.MIND to HdArrow.RIGHT) to HdArrowText("receptive" to "възприемащ",
            "Your mind absorbs instead of planning. You know a great deal, but it comes out when somebody asks, and not on command." to
                "Умът ви попива, вместо да планира. Знаете много, но то излиза, когато някой ви попита, а не по поръчка."),
        (HdArrowPlace.VIEW to HdArrow.LEFT) to HdArrowText("focused" to "съсредоточен",
            "You look at one thing and see it down to the seam. What is to the side escapes you, so let someone else watch the edges." to
                "Гледате едно нещо и го виждате до шева. Онова отстрани ви убягва, затова нека някой друг гледа краищата."),
        (HdArrowPlace.VIEW to HdArrow.RIGHT) to HdArrowText("wide" to "широк",
            "You take in the whole room without staring at anything. You notice the mood, the background, the thing in the corner. Being told to concentrate only gets in your way." to
                "Обхващате цялата стая, без да се взирате в нищо. Забелязвате настроението, фона, нещото в ъгъла. Подканата да се съсредоточите само ви пречи."),
        (HdArrowPlace.BODY to HdArrow.LEFT) to HdArrowText("active" to "деен",
            "Your body and brain want regular food, regular movement and a task. A skipped meal is felt at once in the mood." to
                "Тялото и мозъкът ви искат редовна храна, редовно движение и задача. Прескочено ядене веднага се усеща в настроението."),
        (HdArrowPlace.BODY to HdArrow.RIGHT) to HdArrowText("at ease" to "спокоен",
            "Your body works best without a regime. It takes in more when it is relaxed, and a strict schedule only closes it." to
                "Тялото ви работи най-добре без режим. Поема повече, когато е отпуснато, а строгият график само го затваря."),
        (HdArrowPlace.SURROUNDINGS to HdArrow.LEFT) to HdArrowText("lively" to "оживена",
            "You need a place where something is happening and where you take part. In too much quiet you go sour." to
                "Трябва ви място, където нещо се случва и вие участвате. В прекалена тишина се вкисвате."),
        (HdArrowPlace.SURROUNDINGS to HdArrow.RIGHT) to HdArrowText("restful" to "отпускаща",
            "You need a place where nobody wants anything from you. You watch, and the surroundings do their work by themselves." to
                "Трябва ви място, където никой не иска нищо от вас. Вие гледате, а средата сама си върши работата."),
    )

    /** All sixteen combinations, each written as one portrait. */
    val portrait: Map<String, Pair<String, String>> = mapOf(
        "PLL DLL" to (
            "Everything in you points forward. You have a goal, you see it clearly, your body wants to move and the place around you must keep up. You are the person who gets things done, and rest seems to you a waste of time. That is your only real danger: when there is no goal, you invent one, just so as not to stop. Eat on time, move every day, and choose goals you would also want if nobody were watching." to
                "Всичко у вас сочи напред. Имате цел, виждате я ясно, тялото иска да се движи, а мястото около вас трябва да смогва. Вие сте човекът, който свършва нещата, а почивката ви се струва загуба на време. Това е и единствената истинска опасност: няма ли цел, си измисляте някаква, само и само да не спрете. Яжте навреме, движете се всеки ден и избирайте цели, които бихте искали и ако никой не гледа."),
        "PLL DLR" to (
            "A sharp mind and an active body that want to come home to quiet. You make plans and carry them out, but not in the crowd: noise eats your strength faster than the work. Colleagues know you as energetic and are surprised that you leave first. Do not apologise for it. An hour in a calm place gives you what others get from a whole weekend." to
                "Остър ум и дейно тяло, които искат да се приберат на тихо. Правите планове и ги изпълнявате, но не сред тълпата — шумът изяжда силите ви по-бързо от работата. Колегите ви знаят като енергичен и се чудят, че си тръгвате пръв. Не се извинявайте за това. Един час на спокойно място ви дава онова, което другите получават от цял уикенд."),
        "PLL DRL" to (
            "Your head hurries, your body does not. You have already arrived with the plan, and it is still lying down and digesting. You take this for laziness and drive it with coffee and will. But it is precisely from this slowness that the good ideas come. Be among people and movement, plan boldly, but leave the body without a timetable, and it will catch up by itself." to
                "Главата ви бърза, тялото — не. С плана вече сте пристигнали, а то още лежи и смила. Приемате го за мързел и го подкарвате с кафе и воля. А точно от тази бавност идват добрите идеи. Бъдете сред хора и движение, планирайте смело, но оставете тялото без разписание и то само ще ви настигне."),
        "PLL DRR" to (
            "Two different people live in you. One draws maps and knows exactly where to go, the other would lie under a tree and look at the leaves. As long as they quarrel, you are tired without having done anything. Let the first choose the direction and the second the pace. You will arrive later than planned and see much more on the way." to
                "У вас живеят двама души. Единият чертае карти и знае точно накъде, другият би легнал под едно дърво да гледа листата. Докато се карат, сте уморен, без да сте свършили нищо. Нека първият избира посоката, а вторият — темпото. Ще стигнете по-късно от плана и ще видите много повече по пътя."),
        "PLR DLL" to (
            "Your mind sets goals, and your eyes wander over everything around. So you set off for one thing and come back with three others, and often one of them turns out more important. An active body in a lively place gives you enough strength for that. Write down the goal where you can see it, and do not scold yourself for the detours: that is how you find what the straight walkers pass by." to
                "Умът ви поставя цели, а очите шарят по всичко наоколо. Затова тръгвате за едно, а се връщате с три други, и често едно от тях се оказва по-важно. Дейното тяло на оживено място ви дава достатъчно сили за това. Запишете целта някъде, където я виждате, и не се карайте за отклоненията — така намирате онова, което вървящите направо подминават."),
        "PLR DLR" to (
            "In your head there are grand plans, and your gaze is that of a philosopher. You see so many connections that it is hard to choose one thing and stay with it, so you have probably changed several occupations and hobbies. People sense that you know something about them which they do not know, and they are right. Your body is active and wants regular food and movement, but it recovers only where nobody hurries it. Do not force yourself to conquer the world: say what you see, and it will move without you." to
                "В главата ви има грандиозни планове, а погледът ви е на философ. Виждате толкова много връзки, че е трудно да изберете едно и да останете при него, затова сигурно сте сменили няколко занимания и увлечения. Хората усещат, че знаете за тях нещо, което те не знаят, и са прави. Тялото ви е дейно и иска редовна храна и движение, но се възстановява само там, където никой не го припира. Не се насилвайте да завладявате света — кажете какво виждате и той ще се размърда и без вас."),
        "PLR DRL" to (
            "You think like a strategist, look like an artist and move like a cat: long nothing, then all at once. In a lively place you pick up what is in the air and turn it into a plan before the others have noticed it. Your body does not like being told when. Work on wishes rather than deadlines, and where a deadline is unavoidable, start early so that you may be lazy in the middle." to
                "Мислите като стратег, гледате като художник и се движите като котка: дълго нищо, после изведнъж. На оживено място улавяте какво витае във въздуха и го превръщате в план, преди другите да са го забелязали. Тялото ви не обича да му казват кога. Работете по желание, а не по срок, а където срокът е неизбежен, почнете рано, за да можете да помързелувате по средата."),
        "PLR DRR" to (
            "Only one thing in you pushes: the mind that wants a plan. Everything else watches, absorbs and waits. That is why your plans seem to you never good enough, for the rest of you knows how much is missing from them. Use the plan as a pencil sketch and do not sign it in ink. In a calm place, without a schedule, you become a person to whom others come for good sense." to
                "Само едно нещо у вас бута — умът, който иска план. Всичко останало гледа, попива и чака. Затова плановете ви все не ви изглеждат достатъчно добри: останалата част от вас знае колко много липсва в тях. Ползвайте плана като скица с молив и не го подписвайте с мастило. На спокойно място и без график ставате човек, при когото другите идват за здрав разум."),
        "PRL DLL" to (
            "You do not look for goals, yet you look sharply, and your body is ready to go. So you easily become the engine of other people's plans: you see exactly what needs doing, and you do it. Before you get up, ask yourself whether you were asked and whether you want it. When the thing is right, in a lively place you are tireless, and you remember every detail." to
                "Не търсите цели, но гледате остро, а тялото е готово да тръгне. Затова лесно ставате мотор на чужди планове: виждате точно какво трябва да се направи и го правите. Преди да станете от стола, попитайте се помолили ли са ви и искате ли го. Когато нещото е ваше, на оживено място сте неуморим и помните всяка подробност."),
        "PRL DLR" to (
            "A calm mind with a magnifying glass. You do not chase after things, but what lands before your eyes you see through completely. The body wants to be busy and well fed, and around you it should be quiet. This is the design of a craftsman, a researcher, a good doctor. Do not let them make you a manager merely because you are diligent." to
                "Спокоен ум с лупа. Не гоните нещата, но онова, което попадне пред очите ви, виждате докрай. Тялото иска да е заето и нахранено, а около вас да е тихо. Така са устроени майсторът, изследователят, добрият лекар. Не позволявайте да ви направят началник само защото сте усърден."),
        "PRL DRL" to (
            "You take in much and force nothing, but your gaze picks out one thing in the crowd and does not let go. You need life around you: a café, a market, an open office, so that there is something to choose from. You do your best work when it looks as though you are doing nothing. Explain this to those close to you, otherwise they will keep finding you something to do." to
                "Приемате много и не насилвате нищо, но погледът ви избира едно нещо от тълпата и не го пуска. Трябва ви живот наоколо — кафене, пазар, отворен офис, — за да има от какво да се избира. Най-добрата си работа вършите, когато изглежда, че не правите нищо. Обяснете го на близките, иначе все ще ви намират занимание."),
        "PRL DRR" to (
            "You are quiet almost all through, with one sharp point: your gaze. Nobody notices you in the corner, and you have noticed everything. Do not wait for an ambition to come, and do not think something is wrong with you because it does not. In peace and without a regime you gather a rare depth in one field, and one day somebody asks exactly about that." to
                "Тих сте почти изцяло, с един остър връх — погледа. В ъгъла никой не ви забелязва, а вие сте забелязали всичко. Не чакайте да ви дойде амбиция и не мислете, че нещо ви има, щом не идва. На спокойствие и без режим трупате рядка дълбочина в една област и един ден някой пита точно за нея."),
        "PRR DLL" to (
            "Your body is a runner and your mind is a lake. Seen from outside you are active, sociable and always on the go, and inside you float and have no idea where you are heading. That is not emptiness. Let the body lead: move, eat regularly, be among people, and the knowledge will come out of you in the middle of a conversation, to your own surprise." to
                "Тялото ви е бегач, а умът — езеро. Отвън сте деен, общителен и винаги в движение, а отвътре се носите и нямате представа накъде сте тръгнали. Това не е празнота. Нека води тялото: движете се, яжте редовно, бъдете сред хора и знанието ще излезе от вас по средата на някой разговор, за ваша собствена изненада."),
        "PRR DLR" to (
            "You have hands that want work and a head that wants peace. Give the hands something real, wood, dough, a garden, an instrument, and the head will arrange itself without being asked. In noise and under questions you go blank, and later you know precisely what you should have said. Ask for time to answer. Yours is worth waiting for." to
                "Имате ръце, които искат работа, и глава, която иска мир. Дайте на ръцете нещо истинско — дърво, тесто, градина, инструмент — и главата ще се подреди, без да я карате. В шум и под въпроси ви става бяло, а после знаете точно какво е трябвало да кажете. Поискайте време за отговор. Вашият си струва чакането."),
        "PRR DRL" to (
            "You are a sponge in the middle of a square. You take in voices, faces, moods, and in the evening you do not know which of them are yours. You need life around you, but as a spectator with a good seat, not as an organiser. Do not try to be consistent, and do not promise what you will think tomorrow. When the right person asks, you tell them about their life as if you had been there." to
                "Вие сте гъба насред площад. Попивате гласове, лица, настроения и вечер не знаете кое от тях е ваше. Трябва ви живот наоколо, но като зрител с хубаво място, а не като организатор. Не се мъчете да сте последователен и не обещавайте какво ще мислите утре. Попита ли ви точният човек, му разказвате за живота му, сякаш сте били там."),
        "PRR DRR" to (
            "Everything in you receives. In a world that asks for goals, deadlines and five-year plans, you have probably long felt slow or lazy, and you are neither. You simply store everything without a label, and it comes out complete when someone puts the right question. You need peace, soft surroundings and people who do not hurry you. Do not plan your life: put yourself in a good place and let it find you there." to
                "Всичко у вас приема. В свят, който иска цели, срокове и петгодишни планове, сигурно отдавна се чувствате бавен или мързелив, а не сте нито едното. Просто складирате всичко без етикет и то излиза цяло, когато някой зададе точния въпрос. Трябват ви спокойствие, мека среда и хора, които не ви припират. Не планирайте живота си — застанете на хубаво място и го оставете да ви намери там."),
    )
}
