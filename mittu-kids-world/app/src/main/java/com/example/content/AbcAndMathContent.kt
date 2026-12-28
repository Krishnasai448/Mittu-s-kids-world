package com.example.content

import com.example.core.model.LocalizedText

data class AbcLetterItem(
    val upper: Char,
    val lower: Char,
    val word: String,
    val phonetic: String,
    val meaning: LocalizedText,
    val sentence: LocalizedText,
    val colorHex: Long,
    val emojiIcon: String
)

data class SpellingWordItem(
    val word: String,
    val hint: LocalizedText,
    val symbol: String
)

data class MathShapeItem(
    val id: String,
    val name: LocalizedText,
    val sides: Int,
    val colorHex: Long
)

data class PatternQuestion(
    val sequence: List<String>,
    val options: List<String>,
    val answer: String,
    val colorHex: Long
)

object AbcAndMathContent {
    val letters: List<AbcLetterItem> = listOf(
        AbcLetterItem('A', 'a', "Apple", "æ-pul", LocalizedText("Apple", "యాపిల్", "ஆப்பிள்", "सेब"), LocalizedText("A is for sweet red Apple.", "A అంటే తియ్యని ఎర్ర యాపిల్.", "A என்றால் இனிப்பான ஆப்பிள்.", "A से मीठा लाल सेब।"), 0xFFFF6B6B, "apple"),
        AbcLetterItem('B', 'b', "Ball", "bawl", LocalizedText("Ball", "బంతి", "பந்து", "गेंद"), LocalizedText("B is for bouncing Ball.", "B అంటే ఎగిరే బంతి.", "B என்றால் துள்ளும் பந்து.", "B से उछलती गेंद।"), 0xFF339AF0, "ball"),
        AbcLetterItem('C', 'c', "Cat", "kat", LocalizedText("Cat", "పిల్లి", "பூனை", "बिल्ली"), LocalizedText("C is for cute soft Cat.", "C అంటే ముద్దుల పిల్లి.", "C என்றால் அழகான பூனை.", "C से प्यारी बिल्ली।"), 0xFFFF9B54, "cat"),
        AbcLetterItem('D', 'd', "Duck", "duk", LocalizedText("Duck", "బాతు", "வாத்து", "बतख"), LocalizedText("D is for yellow Duck.", "D అంటే పసుపు బాతు.", "D என்றால் மஞ்சள் வாத்து.", "D से पीली बतख।"), 0xFFFFC93C, "duck"),
        AbcLetterItem('E', 'e', "Elephant", "el-e-fant", LocalizedText("Elephant", "ఏనుగు", "யானை", "हाथी"), LocalizedText("E is for Mittu the Elephant.", "E అంటే మిట్టు ఏనుగు.", "E என்றால் மிட்டு யானை.", "E से मिट्टू हाथी।"), 0xFF5C9CE6, "elephant"),
        AbcLetterItem('F', 'f', "Fish", "fish", LocalizedText("Fish", "చేప", "மீன்", "मछली"), LocalizedText("F is for swimming Fish.", "F అంటే ఈదే చేప.", "F என்றால் நீந்தும் மீன்.", "F से तैरती मछली।"), 0xFF1FA6A0, "fish"),
        AbcLetterItem('G', 'g', "Grapes", "grayps", LocalizedText("Grapes", "ద్రాక్ష", "திராட்சை", "अंगूर"), LocalizedText("G is for juicy Grapes.", "G అంటే తియ్యని ద్రాక్ష.", "G என்றால் சுவையான திராட்சை.", "G से मीठे अंगूर।"), 0xFF7B61FF, "grapes"),
        AbcLetterItem('H', 'h', "House", "hows", LocalizedText("House", "ఇల్లు", "வீடு", "घर"), LocalizedText("H is for cozy House.", "H అంటే అందమైన ఇల్లు.", "H என்றால் அழகான வீடு.", "H से प्यारा घर।"), 0xFFEC5B99, "house"),
        AbcLetterItem('I', 'i', "Ice", "ice", LocalizedText("Ice", "మంచు", "பனிக்கட்டி", "बर्फ"), LocalizedText("I is for cool Ice cube.", "I అంటే చల్లని మంచు.", "I என்றால் குளிர் பனிக்கட்டி.", "I से ठंडी बर्फ।"), 0xFF4FC3F7, "ice"),
        AbcLetterItem('J', 'j', "Jug", "jug", LocalizedText("Jug", "జగ్", "குவளை", "जग"), LocalizedText("J is for water Jug.", "J అంటే నీళ్ళ జగ్.", "J என்றால் தண்ணீர் குவளை.", "J से पानी का जग।"), 0xFF39B56A, "jug"),
        AbcLetterItem('K', 'k', "Kite", "kyte", LocalizedText("Kite", "గాలిపటం", "பட்டம்", "पतंग"), LocalizedText("K is for flying Kite.", "K అంటే ఎగిరే గాలిపటం.", "K என்றால் பறக்கும் பட்டம்.", "K से उड़ती पतंग।"), 0xFFFF7A59, "kite"),
        AbcLetterItem('L', 'l', "Lion", "ly-un", LocalizedText("Lion", "సింహం", "சிங்கம்", "शेर"), LocalizedText("L is for Leo the Lion.", "L అంటే లియో సింహం.", "L என்றால் லியோ சிங்கம்.", "L से लियो शेर।"), 0xFFF09A19, "lion"),
        AbcLetterItem('M', 'm', "Mango", "man-go", LocalizedText("Mango", "మామిడి", "மாம்பழம்", "आम"), LocalizedText("M is for golden Mango.", "M అంటే పసందైన మామిడి.", "M என்றால் சுவையான மாம்பழம்.", "M से मीठा आम।"), 0xFFFFB703, "mango"),
        AbcLetterItem('N', 'n', "Nest", "nest", LocalizedText("Nest", "గూడు", "கூடு", "घोंसला"), LocalizedText("N is for bird Nest.", "N అంటే పక్షి గూడు.", "N என்றால் பறவை கூடு.", "N से चिड़िया का घोंसला।"), 0xFF8D6E63, "nest"),
        AbcLetterItem('O', 'o', "Orange", "or-inj", LocalizedText("Orange", "నారింజ", "ஆரஞ்சு", "संतरा"), LocalizedText("O is for bright Orange.", "O అంటే తాజా నారింజ.", "O என்றால் ஆரஞ்சு பழம்.", "O से रसीला संतरा।"), 0xFFFF8C42, "orange"),
        AbcLetterItem('P', 'p', "Parrot", "par-ut", LocalizedText("Parrot", "చిలక", "கிளி", "तोता"), LocalizedText("P is for green Parrot.", "P అంటే ఆకుపచ్చ చిలక.", "P என்றால் பச்சை கிளி.", "P से हरा तोता।"), 0xFF43AA8B, "parrot"),
        AbcLetterItem('Q', 'q', "Queen", "kween", LocalizedText("Queen", "రాణి", "ராணி", "रानी"), LocalizedText("Q is for kind Queen.", "Q అంటే దయగల రాణి.", "Q என்றால் அன்பான ராணி.", "Q से दयालु रानी।"), 0xFF9B5DE5, "queen"),
        AbcLetterItem('R', 'r', "Rabbit", "rab-it", LocalizedText("Rabbit", "కుందేలు", "முயல்", "खरगोश"), LocalizedText("R is for Bunny the Rabbit.", "R అంటే బన్నీ కుందేలు.", "R என்றால் பன்னி முயல்.", "R से बन्नी खरगोश।"), 0xFFEC5B99, "rabbit"),
        AbcLetterItem('S', 's', "Sun", "sun", LocalizedText("Sun", "సూర్యుడు", "சூரியன்", "सूरज"), LocalizedText("S is for shining Sun.", "S అంటే ప్రకాశించే సూర్యుడు.", "S என்றால் ஒளிரும் சூரியன்.", "S से चमकता सूरज।"), 0xFFFFC93C, "sun"),
        AbcLetterItem('T', 't', "Tree", "tree", LocalizedText("Tree", "చెట్టు", "மரம்", "पेड़"), LocalizedText("T is for shady Tree.", "T అంటే నీడనిచ్చే చెట్టు.", "T என்றால் நிழல் தரும் மரம்.", "T से हरा पेड़।"), 0xFF39B56A, "tree"),
        AbcLetterItem('U', 'u', "Umbrella", "um-brel-a", LocalizedText("Umbrella", "గొడుగు", "குடை", "छाता"), LocalizedText("U is for rain Umbrella.", "U అంటే వాన గొడుగు.", "U என்றால் மழைக் குடை.", "U से बारिश का छाता।"), 0xFF339AF0, "umbrella"),
        AbcLetterItem('V', 'v', "Van", "van", LocalizedText("Van", "వ్యాన్", "வேன்", "वैन"), LocalizedText("V is for school Van.", "V అంటే స్కూల్ వ్యాన్.", "V என்றால் பள்ளி வேன்.", "V से स्कूल वैन।"), 0xFF5C7CFA, "van"),
        AbcLetterItem('W', 'w', "Water", "waw-ter", LocalizedText("Water", "నీరు", "தண்ணீர்", "पानी"), LocalizedText("W is for clean Water.", "W అంటే శుభ్రమైన నీరు.", "W என்றால் சுத்தமான தண்ணீர்.", "W से साफ़ पानी।"), 0xFF22B8CF, "water"),
        AbcLetterItem('X', 'x', "Xylophone", "zy-lo-fone", LocalizedText("Xylophone", "జైలోఫోన్", "சைலோபோன்", "ज़ाइलोफ़ोन"), LocalizedText("X is for musical Xylophone.", "X అంటే సంగీత జైలోఫోన్.", "X என்றால் இசை சைலோபோன்.", "X से संगीतमय ज़ाइलोफ़ोन।"), 0xFFF06595, "xylophone"),
        AbcLetterItem('Y', 'y', "Yoyo", "yo-yo", LocalizedText("Yoyo", "యోయో", "யோயோ", "योयो"), LocalizedText("Y is for spinning Yoyo.", "Y అంటే తిరిగే యోయో.", "Y என்றால் சுற்றும் யோயோ.", "Y से घूमता योयो।"), 0xFFFCC419, "yoyo"),
        AbcLetterItem('Z', 'z', "Zebra", "zee-bra", LocalizedText("Zebra", "జీబ్రా", "வரிக்குதிரை", "ज़ेबरा"), LocalizedText("Z is for striped Zebra.", "Z అంటే చారల జీబ్రా.", "Z என்றால் கோடுள்ள வரிக்குதிரை.", "Z से धारीदार ज़ेबरा।"), 0xFF495057, "zebra")
    )

    val spellingWords: List<SpellingWordItem> = listOf(
        SpellingWordItem("CAT", LocalizedText("A furry pet that says meow", "మ్యావ్ అనే పెంపుడు జంతువు", "மியாவ் சொல்லும் செல்லப்பிள்ளை", "म्याऊं बोलने वाली प्यारी पालतू"), "CAT"),
        SpellingWordItem("DOG", LocalizedText("A friendly pet that wags its tail", "తోక ఊపే స్నేహపూర్వక కుక్క", "வால் ஆட்டும் நண்பன்", "पूंछ हिलाने वाला प्यारा दोस्त"), "DOG"),
        SpellingWordItem("SUN", LocalizedText("Bright yellow light in the sky", "ఆకాశంలో వెలిగే సూర్యుడు", "வானத்தில் ஒளிரும் சூரியன்", "आसमान में चमकता सूरज"), "SUN"),
        SpellingWordItem("TREE", LocalizedText("Gives us shade and fruits", "నీడ, పండ్లు ఇచ్చే చెట్టు", "நிழலும் பழமும் தரும் மரம்", "छाया और फल देने वाला पेड़"), "TREE"),
        SpellingWordItem("FISH", LocalizedText("Swims happily in water", "నీటిలో ఈదే చేప", "தண்ணீரில் நீந்தும் மீன்", "पानी में तैरने वाली मछली"), "FISH"),
        SpellingWordItem("BALL", LocalizedText("Round toy to bounce and play", "ఆడుకునే గుండ్రని బంతి", "உருண்டையான விளையாட்டுப் பந்து", "खेलने वाली गोल गेंद"), "BALL"),
        SpellingWordItem("BOOK", LocalizedText("Full of stories and pictures", "కథలు, బొమ్మలు ఉన్న పుస్తకం", "கதைகள் கொண்ட புத்தகம்", "कहानियों वाली किताब"), "BOOK"),
        SpellingWordItem("STAR", LocalizedText("Twinkles in the night sky", "రాత్రి ఆకాశంలో మెరిసే నక్షత్రం", "இரவு வானில் மின்னும் நட்சத்திரம்", "रात में चमकने वाला सितारा"), "STAR")
    )

    val numberWords: Map<Int, LocalizedText> = mapOf(
        1 to LocalizedText("One", "ఒకటి", "ஒன்று", "एक"),
        2 to LocalizedText("Two", "రెండు", "இரண்டு", "दो"),
        3 to LocalizedText("Three", "మూడు", "மூன்று", "तीन"),
        4 to LocalizedText("Four", "నాలుగు", "நான்கு", "चार"),
        5 to LocalizedText("Five", "ఐదు", "ஐந்து", "पांच"),
        6 to LocalizedText("Six", "ఆరు", "ஆறு", "छह"),
        7 to LocalizedText("Seven", "ఏడు", "ஏழு", "सात"),
        8 to LocalizedText("Eight", "ఎనిమిది", "எட்டு", "आठ"),
        9 to LocalizedText("Nine", "తొమ్మిది", "ஒன்பது", "नौ"),
        10 to LocalizedText("Ten", "పది", "பத்து", "दस"),
        11 to LocalizedText("Eleven", "పదకొండు", "பதினொன்று", "ग्यारह"),
        12 to LocalizedText("Twelve", "పన్నెండు", "பன்னிரண்டு", "बारह"),
        13 to LocalizedText("Thirteen", "పదమూడు", "பதின்மூன்று", "तेरह"),
        14 to LocalizedText("Fourteen", "పద్నాలుగు", "பதினான்கு", "चौदह"),
        15 to LocalizedText("Fifteen", "పదిహేను", "பதினைந்து", "पंद्रह"),
        16 to LocalizedText("Sixteen", "పదహారు", "பதினாறு", "सोलह"),
        17 to LocalizedText("Seventeen", "పదిహేడు", "பதினேழு", "सत्रह"),
        18 to LocalizedText("Eighteen", "పద్దెనిమిది", "பதினெட்டு", "अठारह"),
        19 to LocalizedText("Nineteen", "పంతొమ్మిది", "பத்தொன்பது", "उन्नीस"),
        20 to LocalizedText("Twenty", "ఇరవై", "இருபது", "बीस")
    )

    val shapes: List<MathShapeItem> = listOf(
        MathShapeItem("circle", LocalizedText("Circle", "వృత్తం", "வட்டம்", "गोला"), 0, 0xFFFF6B6B),
        MathShapeItem("square", LocalizedText("Square", "చతురస్రం", "சதுரம்", "वर्ग"), 4, 0xFF339AF0),
        MathShapeItem("triangle", LocalizedText("Triangle", "త్రిభుజం", "முக்கோணம்", "त्रिकोण"), 3, 0xFFFFC93C),
        MathShapeItem("rectangle", LocalizedText("Rectangle", "దీర్ఘచతురస్రం", "செவ்வகம்", "आयत"), 4, 0xFF39B56A),
        MathShapeItem("star", LocalizedText("Star", "నక్షత్రం", "நட்சத்திரம்", "तारा"), 5, 0xFF7B61FF),
        MathShapeItem("diamond", LocalizedText("Diamond", "వజ్రం", "வைரம்", "हीरा"), 4, 0xFFEC5B99)
    )

    val patternQuestions: List<PatternQuestion> = listOf(
        PatternQuestion(listOf("Circle", "Square", "Circle", "Square"), listOf("Circle", "Triangle", "Star"), "Circle", 0xFF339AF0),
        PatternQuestion(listOf("Star", "Star", "Circle", "Star", "Star"), listOf("Square", "Circle", "Triangle"), "Circle", 0xFF7B61FF),
        PatternQuestion(listOf("Triangle", "Diamond", "Triangle", "Diamond"), listOf("Triangle", "Circle", "Square"), "Triangle", 0xFFFF9B54),
        PatternQuestion(listOf("Square", "Triangle", "Circle", "Square", "Triangle"), listOf("Circle", "Diamond", "Star"), "Circle", 0xFF39B56A)
    )
}
