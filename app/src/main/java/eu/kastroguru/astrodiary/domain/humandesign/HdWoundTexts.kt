package eu.kastroguru.astrodiary.domain.humandesign

/**
 * The old hurt and the way out of it. Mars in the Design shows it: the line names the hurt and what
 * heals it, the gate names the talent waiting behind it ([HdGiftTexts]). Mars in the Personality
 * shows how you react when somebody touches it.
 */
class HdWound(
    val name: Pair<String, String>,
    val healer: Pair<String, String>,
    val hurt: Pair<String, String>,
    val healing: Pair<String, String>,
    val questions: Pair<String, String>,
)

class HdReaction(val name: Pair<String, String>, val text: Pair<String, String>)

object HdWoundTexts {
    val wound: Map<Int, HdWound> = mapOf(
        1 to HdWound("Keeping it in" to "Потискане", "Honesty" to "Честността",
            "You learned early that it was safer not to show what frightens you. So you hold it in the body: a tight throat, a clenched stomach, shallow breath. Others see composure, and only you know what it costs." to
                "Рано сте разбрали, че е по-безопасно да не показвате от какво ви е страх. Затова го държите в тялото — стегнато гърло, свит стомах, плитко дишане. Другите виждат самообладание, а само вие знаете какво струва.",
            "What helps is a small honesty said aloud, to one person, without preparation. It need not be the whole truth, only the first sentence of it. The body lets go when there is no longer anything to guard." to
                "Помага малката честност, казана на глас, пред един човек, без подготовка. Не е нужно да е цялата истина, а само първото ѝ изречение. Тялото отпуска, когато вече няма какво да пази.",
            "What am I afraid somebody will find out?\nWhere in my body do I hold it right now?\nWhom could I tell just the first sentence?" to
                "Какво ме е страх, че някой ще разбере?\nКъде в тялото го държа в този момент?\nНа кого мога да кажа само първото изречение?"),
        2 to HdWound("Not noticing" to "Отричане", "Ease" to "Лекотата",
            "You do not hide the pain, you honestly do not notice it. “Everything is fine” comes out by itself, and others see that it is not. When they tell you so, you feel attacked for no reason." to
                "Не криете болката — вие искрено не я забелязвате. „Всичко е наред“ излиза само, а другите виждат, че не е. Кажат ли ви го, се чувствате нападнат без причина.",
            "Do not force yourself to dig. Leave yourself in peace with music, water, a walk, and it will come up by itself when it is ready. Your way out is soft, as if you have remembered something long known." to
                "Не се насилвайте да ровите. Оставете се на мира с музика, вода, разходка и то само ще изплува, когато е готово. Вашият изход е мек, сякаш сте си спомнили нещо отдавна известно.",
            "What do people keep telling me that I always dismiss?\nWhen did I last cry, and over what?\nWhat would I feel now if nobody needed me to be fine?" to
                "Какво ми повтарят хората, а аз все отхвърлям?\nКога за последно плаках и за какво?\nКакво бих почувствал сега, ако на никого не му трябваше да съм добре?"),
        3 to HdWound("Shame" to "Срам", "Humour" to "Смехът",
            "You have tried and failed in front of others, and something in you has decided that this must not be seen again. So you do not begin, or you begin and laugh it off before they do. An old failure decides about new things." to
                "Опитвали сте и сте се проваляли пред други хора и нещо у вас е решило, че това не бива да се вижда повече. Затова не започвате или започвате и се подигравате сам, преди да са го направили другите. Стар провал решава вместо вас за новите неща.",
            "Laughter heals it, but the warm kind: not at yourself, but together with yourself. Tell your most awkward story to people who love you. When the table laughs, the shame loses its job, and what is left is experience." to
                "Лекува го смехът, но топлият: не над себе си, а заедно със себе си. Разкажете най-неловката си история на хора, които ви обичат. Когато масата се смее, срамът остава без работа, а от него остава опит.",
            "What do I not begin, so that nobody sees me fail?\nWhose voice do I hear when I am ashamed?\nWhich of my failures would make a good story by now?" to
                "Какво не започвам, за да не видят, че се провалям?\nЧий глас чувам, когато ме е срам?\nКой мой провал вече става за хубава история?"),
        4 to HdWound("Rejection" to "Отхвърляне", "Gentleness" to "Нежността",
            "Once somebody closed their heart to you, and since then you check whether it is happening again. An unanswered message is enough. You go cold first, so that it will hurt less, and so the thing you fear comes true." to
                "Някога някой е затворил сърцето си за вас и оттогава проверявате дали не се случва пак. Стига едно съобщение без отговор. Изстивате пръв, за да боли по-малко, и така се сбъдва точно онова, от което ви е страх.",
            "Gentleness heals it, and first of all towards yourself. Stay a minute longer when you want to leave, and say what you thought. More often than not the other person was not leaving at all." to
                "Лекува го нежността, и то първо към самия вас. Останете минута по-дълго, когато ви се иска да си тръгнете, и кажете какво сте си помислили. Най-често другият изобщо не си е тръгвал.",
            "Whom did I leave first, so that they would not leave me?\nHow do I check whether I am loved?\nWhat would I say if I were sure they would not turn away?" to
                "Кого съм оставил пръв, за да не ме остави той?\nКак проверявам дали ме обичат?\nКакво бих казал, ако бях сигурен, че няма да се обърнат?"),
        5 to HdWound("Guilt" to "Вина", "Forgiveness" to "Прошката",
            "You feel responsible for things that did not depend on you. You repay old debts with help, money and patience, and the debt does not shrink. Sometimes you turn it round and look for who is to blame, because it is too heavy to carry alone." to
                "Чувствате се отговорен за неща, които не са зависели от вас. Изплащате стари дългове с помощ, пари и търпение, а дългът не намалява. Понякога го обръщате и търсите кой е виновен, защото сам не се носи.",
            "Forgiveness heals it, and it begins with an account: what was really mine and what I took upon myself. For yours, apologise once and in earnest. The rest hand back, even if only in your mind." to
                "Лекува го прошката, а тя започва със сметка: кое наистина е било мое и кое съм поел сам. За своето се извинете веднъж и истински. Останалото върнете, та било то и само наум.",
            "To whom do I feel I owe something, and since when?\nDid they really ask it of me?\nWhat would I do on Saturday if I had already been forgiven?" to
                "На кого имам чувството, че дължа, и откога?\nНаистина ли са го искали от мен?\nКакво бих правил в събота, ако вече ми беше простено?"),
        6 to HdWound("Being apart" to "Откъснатост", "Caring" to "Грижата",
            "You feel as if you are watching life through a window. You see everything clearly, but you are not inside. Others take the distance for arrogance, and to you it seems that nobody would understand anyway." to
                "Имате чувството, че гледате живота през прозорец. Виждате всичко ясно, но не сте вътре. Другите вземат дистанцията за високомерие, а на вас ви се струва, че така или иначе никой няма да разбере.",
            "Caring for something alive heals it: a child, an animal, a garden, a sick friend. You need not understand people in order to be among them. While your hands are busy with someone, the glass disappears." to
                "Лекува го грижата за нещо живо — дете, животно, градина, болен приятел. Не е нужно да разбирате хората, за да сте сред тях. Докато ръцете ви са заети с някого, стъклото изчезва.",
            "When do I step back and start watching?\nWho would be glad if I came closer?\nFor whom do my hands do something without my thinking?" to
                "Кога се дръпвам назад и започвам да гледам отстрани?\nКой би се зарадвал, ако се приближа?\nЗа кого ръцете ми правят нещо, без да мисля?"),
    )

    /** Keyed by the line of Mars in the Personality. */
    val reaction: Map<Int, HdReaction> = mapOf(
        1 to HdReaction("Going quiet" to "Свиване",
            "When it hurts, you become small and doubt yourself. You go over what you did wrong, although nobody has said so. Ask one plain question instead of guessing: “Are you angry with me?”" to
                "Когато ви заболи, ставате малък и се съмнявате в себе си. Прехвърляте какво сте сбъркали, макар че никой не го е казал. Вместо да гадаете, задайте един прост въпрос: „Сърдиш ли ми се?“"),
        2 to HdReaction("Bristling" to "Настръхване",
            "Touched on the sore spot, you bite before you have understood what happened. Afterwards you behave as if it was nothing. Give yourself three breaths: usually the other person has not noticed that they stepped on anything." to
                "Докоснат по болното, хапете, преди да сте разбрали какво става. После се държите, сякаш нищо не е било. Дайте си три вдишвания — обикновено другият дори не е забелязал, че е настъпил нещо."),
        3 to HdReaction("Shrugging it off" to "Безразличие",
            "You say you do not care, and joke or slip away. In fact you care so much that you cannot stay. It is enough to say: “It does matter to me, but I need an hour.”" to
                "Казвате, че ви е все едно, и се шегувате или се измъквате. Всъщност ви е толкова важно, че не можете да останете. Достатъчно е да кажете: „Не ми е все едно, но ми трябва един час.“"),
        4 to HdReaction("Going cold" to "Изстиване",
            "The warmth vanishes from your voice, and the other person knows that they are being punished, but not for what. You wait for them to guess. Say it plainly, even clumsily: coldness lasts longer than any quarrel." to
                "Топлината изчезва от гласа ви и другият разбира, че е наказан, но не и за какво. Чакате сам да се сети. Кажете го направо, та макар и тромаво: студенината трае по-дълго от всяка караница."),
        5 to HdReaction("Looking down" to "Високомерие",
            "Hurt, you rise above it: you explain, correct, and suddenly know better. From above nothing hurts, but it is lonely there. Come down with one sentence that begins with “I felt” and not with “you always”." to
                "Нараните ли се, се издигате над положението: обяснявате, поправяте и изведнъж знаете по-добре. От високото не боли, но там е самотно. Слезте с едно изречение, което започва с „почувствах“, а не с „ти винаги“."),
        6 to HdReaction("Disappearing" to "Изчезване",
            "You close the shutters and are gone, sometimes while you are still sitting at the table. People knock, and you hear them from far away. Before you leave, say when you will be back." to
                "Спускате кепенците и ви няма, понякога докато още седите на масата. Хората чукат, а вие ги чувате отдалеч. Преди да си тръгнете, кажете кога ще се върнете."),
    )
}
