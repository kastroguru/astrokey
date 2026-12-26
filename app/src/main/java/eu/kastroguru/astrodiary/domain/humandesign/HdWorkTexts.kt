package eu.kastroguru.astrodiary.domain.humandesign

/** Work and money: what a type needs to work well, and what the money-related parts of a chart say. */
object HdWorkTexts {

    val type: Map<HdType, Pair<String, String>> = mapOf(
        HdType.GENERATOR to (
            "You work best at something you can do every day and grow better at. The right offer usually comes as a question, not as your own plan. Money follows when others see that you enjoy it; a well-paid job without joy leaves you with a full account and an empty battery." to
                "Работите най-добре нещо, което можете да правите всеки ден и да ставате все по-добър в него. Вярното предложение обикновено идва като въпрос, а не като ваш план. Парите идват, когато си личи, че ви е приятно, а добре платена работа без радост ви оставя с пълна сметка и празна батерия."),
        HdType.MANIFESTING_GENERATOR to (
            "One job title is too narrow for you. You need variety, speed and the right to change the way of doing things. Look for work that is paid by result and not by hour, for you often finish before the rest have started." to
                "Една длъжност ви е тясна. Трябват ви разнообразие, скорост и право да променяте начина. Търсете работа, която се плаща за резултат, а не за час, защото често свършвате, преди другите да са започнали."),
        HdType.PROJECTOR to (
            "You are paid for what you see, not for how long you sit. Three or four concentrated hours of yours are worth another person's day. Do not run after positions: become very good at one thing, be visible, and accept the offer in which you are named for what you really do." to
                "Плащат ви за онова, което виждате, а не за това колко седите. Три-четири ваши съсредоточени часа струват колкото чужд ден. Не тичайте след длъжности: станете много добър в едно нещо, бъдете видим и приемете предложението, в което ви ценят за истинското ви умение."),
        HdType.MANIFESTOR to (
            "You work well when nobody stands over you. Your strength is starting: an idea, a firm, a campaign. Arrange things so that others keep them going, and agree from the start on how you will be informed and not how you will be controlled." to
                "Работите добре, когато никой не стои над главата ви. Силата ви е в започването: идея, фирма, кампания. Уредете други да поддържат нещата и се разберете от самото начало как ще се осведомявате взаимно, а не как ще ви контролират."),
        HdType.REFLECTOR to (
            "For you the place and the people matter more than the job itself. In a healthy team you are the one who first notices what is going wrong. In a sick one you fall ill yourself, and no salary makes up for that. Ask for time before you sign anything." to
                "За вас мястото и хората са по-важни от самата работа. В здрав екип първи забелязвате какво се обърква. В болен се разболявате и вие и никоя заплата не го покрива. Поискайте време, преди да подпишете каквото и да е."),
    )

    /** The Heart: true when it is defined. */
    val heart: Map<Boolean, Pair<String, String>> = mapOf(
        true to (
            "You have reliable will. You can set a price, promise and deliver, and you need to feel that you are earning something for yourself. Name your price aloud and rest after each big push, because this motor works in turns and not without a break." to
                "Имате воля, на която може да се разчита. Можете да назовете цена, да обещаете и да го изпълните, и ви е нужно да усещате, че печелите и за себе си. Казвайте цената си на глас и почивайте след всяко голямо усилие, защото този двигател работи на смени, а не без спиране."),
        false to (
            "Your will comes and goes, and there is nothing wrong with that. The danger is working more cheaply or more than agreed in order to prove what you are worth. Fix your price in advance, in writing, on a calm day, and do not bargain with yourself on the spot." to
                "Волята ви идва и си отива и в това няма нищо лошо. Опасността е да работите по-евтино или повече от уговореното, за да докажете, че струвате нещо. Определете цената си предварително, писмено, в спокоен ден и не се пазарете сам със себе си на място."),
    )

    /** The Root, which is where deadlines are felt: true when it is defined. */
    val root: Map<Boolean, Pair<String, String>> = mapOf(
        true to (
            "You have your own pace under pressure, and an outside deadline barely changes it. That is good in an emergency, but colleagues may find you pressing. Say when you will be ready and keep to your own tempo." to
                "Под напрежение имате свой ход и чуждият срок почти не го променя. Това е ценно при авария, но на колегите може да им се струва, че ги притискате. Кажете кога ще сте готов и карайте със своето темпо."),
        false to (
            "Other people's hurry gets into you and you rush to be rid of it. You finish early and at once get the next task. Ask of every urgent thing whose hurry it is, and leave some of it for tomorrow." to
                "Чуждото бързане влиза във вас и вие препускате, за да се отървете от него. Свършвате рано и веднага получавате следващата задача. За всяко спешно нещо питайте чие е бързането и оставяйте част от него за утре."),
    )

    /** The four channels in which money and trade are the subject itself, keyed by [HdDescriptions.channelKey]. */
    val channel: Map<String, Pair<String, String>> = mapOf(
        "21-45" to (
            "Money wants to pass through your hands and be under your control. You do well with your own business or with a budget of your own. You find it hard to have someone else decide what you may spend." to
                "Парите искат да минават през ръцете ви и да ги управлявате вие. Добре ви е със собствен бизнес или поне със собствен бюджет. Трудно понасяте друг да решава колко можете да харчите."),
        "26-44" to (
            "You know what people need and how to present it to them. You sell best what you have tried yourself, and in the service of a team you trust. Agree on your share before the deal, not after it." to
                "Знаете от какво имат нужда хората и как да им го поднесете. Продавате най-добре каквото сте опитали сам и в полза на екип, на който вярвате. Уговорете своя дял преди сделката, а не след нея."),
        "32-54" to (
            "You carry an ambition that turns into money through patience. You rise when someone higher up notices your work, so let it be seen. You also sense what will not last: listen to that before you invest." to
                "Носите амбиция, която с търпение се превръща в пари. Издигате се, когато някой по-нагоре забележи труда ви, затова нека се вижда. Усещате и какво няма да издържи, чуйте го, преди да вложите."),
        "37-40" to (
            "For you work is an agreement: I give this, you give that. It holds as long as both sides keep to it and there is rest in it. Working with relatives and friends suits you, but write down the terms." to
                "За вас работата е уговорка: аз давам това, вие давате онова. Държи, докато и двете страни я спазват и в нея има почивка. Подхожда ви да работите с роднини и приятели, но записвайте условията."),
    )
}
