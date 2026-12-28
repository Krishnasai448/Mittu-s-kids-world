package com.example.content

import com.example.core.model.LocalizedText

enum class Class1Subject(val id: String, val title: LocalizedText, val colorHex: Long) {
    ENGLISH("english", LocalizedText("English", "ఇంగ్లీష్", "ஆங்கிலம்", "अंग्रेज़ी"), 0xFF339AF0),
    MATH("math", LocalizedText("Mathematics", "గణితం", "கணிதம்", "गणित"), 0xFFFF9B54),
    EVS("evs", LocalizedText("EVS", "పరిసరాల విజ్ఞానం", "சுற்றுச்சூழல்", "पर्यावरण"), 0xFF39B56A),
    GK("gk", LocalizedText("General Knowledge", "సాధారణ జ్ఞానం", "பொது அறிவு", "सामान्य ज्ञान"), 0xFF7B61FF)
}

data class Class1QuizQuestion(
    val id: String,
    val subject: Class1Subject,
    val level: Int, // 1 = Easy, 2 = Medium
    val topic: LocalizedText,
    val question: LocalizedText,
    val options: List<LocalizedText>,
    val answerIndex: Int
)

object Class1Content {
    val questions: List<Class1QuizQuestion> = listOf(
        // ENGLISH
        Class1QuizQuestion(
            "e1", Class1Subject.ENGLISH, 1,
            LocalizedText("Vowels", "అచ్చులు", "உயிர் எழுத்துகள்", "स्वर"),
            LocalizedText("Which letter is a vowel?", "కింది వాటిలో అచ్చు (Vowel) ఏది?", "கீழ்க்கண்டவற்றில் எது உயிர் எழுத்து?", "इनमें से कौन सा स्वर है?"),
            listOf(LocalizedText("E", "E", "E", "E"), LocalizedText("B", "B", "B", "B"), LocalizedText("T", "T", "T", "T")),
            0
        ),
        Class1QuizQuestion(
            "e2", Class1Subject.ENGLISH, 1,
            LocalizedText("Opposites", "వ్యతిరేక పదాలు", "எதிர்ச்சொற்கள்", "विलोम शब्द"),
            LocalizedText("What is the opposite of BIG?", "BIG (పెద్ద) కి వ్యతిరేక పదం ఏది?", "BIG என்பதன் எதிர்ச்சொல் என்ன?", "BIG (बड़ा) का विलोम क्या है?"),
            listOf(LocalizedText("Small", "చిన్న", "சிறிய", "छोटा"), LocalizedText("Tall", "పొడవైన", "உயரம்", "लंबा"), LocalizedText("Fast", "వేగంగా", "வேகம்", "तेज़")),
            0
        ),
        Class1QuizQuestion(
            "e3", Class1Subject.ENGLISH, 2,
            LocalizedText("Singular & Plural", "ఏకవచనం & బహువచనం", "ஒருமை & பன்மை", "एकवचन और बहुवचन"),
            LocalizedText("More than one CAT is:", "ఒకటి కంటే ఎక్కువ పిల్లులు:", "ஒன்றுக்கு மேற்பட்ட பூனைகள்:", "एक से अधिक बिल्ली को कहते हैं:"),
            listOf(LocalizedText("Cats", "Cats (పిల్లులు)", "Cats (பூனைகள்)", "Cats (बिल्लियां)"), LocalizedText("Cat", "Cat", "Cat", "Cat"), LocalizedText("Dog", "Dog", "Dog", "Dog")),
            0
        ),
        Class1QuizQuestion(
            "e4", Class1Subject.ENGLISH, 2,
            LocalizedText("Simple Sentences", "సరళ వాక్యాలు", "எளிய வாக்கியங்கள்", "सरल वाक्य"),
            LocalizedText("Fill in: The sun ___ bright.", "ఖాళీ పూరించండి: The sun ___ bright.", "நிரப்புக: The sun ___ bright.", "खाली स्थान भरें: The sun ___ bright."),
            listOf(LocalizedText("is", "is", "is", "is"), LocalizedText("are", "are", "are", "are"), LocalizedText("am", "am", "am", "am")),
            0
        ),

        // MATH
        Class1QuizQuestion(
            "m1", Class1Subject.MATH, 1,
            LocalizedText("Addition", "కూడిక", "கூட்டல்", "जोड़"),
            LocalizedText("What is 4 + 3?", "4 + 3 ఎంత?", "4 + 3 என்ன?", "4 + 3 कितना होता है?"),
            listOf(LocalizedText("6", "6", "6", "6"), LocalizedText("7", "7", "7", "7"), LocalizedText("8", "8", "8", "8")),
            1
        ),
        Class1QuizQuestion(
            "m2", Class1Subject.MATH, 1,
            LocalizedText("Comparisons", "పోలికలు", "ஒப்பீடு", "तुलना"),
            LocalizedText("Which number is BIGGER?", "ఏ సంఖ్య పెద్దది?", "எந்த எண் பெரியது?", "कौन सी संख्या बड़ी है?"),
            listOf(LocalizedText("9", "9", "9", "9"), LocalizedText("4", "4", "4", "4"), LocalizedText("2", "2", "2", "2")),
            0
        ),
        Class1QuizQuestion(
            "m3", Class1Subject.MATH, 2,
            LocalizedText("Subtraction", "తీసివేత", "கழித்தல்", "घटाव"),
            LocalizedText("What is 10 - 4?", "10 - 4 ఎంత?", "10 - 4 என்ன?", "10 - 4 कितना होता है?"),
            listOf(LocalizedText("5", "5", "5", "5"), LocalizedText("6", "6", "6", "6"), LocalizedText("7", "7", "7", "7")),
            1
        ),
        Class1QuizQuestion(
            "m4", Class1Subject.MATH, 2,
            LocalizedText("Word Problem", "సమస్య గణితం", "வார்த்தை கணக்கு", "शब्द प्रश्न"),
            LocalizedText("Bunny has 3 carrots and gets 5 more. Total?", "బన్నీ దగ్గర 3 క్యారెట్లు ఉన్నాయి, ఇంకో 5 వచ్చాయి. మొత్తం?", "பன்னியிடம் 3 கேரட், மேலும் 5 கிடைத்தால்?", "बन्नी के पास 3 गाजर हैं, 5 और मिलीं। कुल?"),
            listOf(LocalizedText("7", "7", "7", "7"), LocalizedText("8", "8", "8", "8"), LocalizedText("9", "9", "9", "9")),
            1
        ),

        // EVS
        Class1QuizQuestion(
            "v1", Class1Subject.EVS, 1,
            LocalizedText("My Body", "నా శరీరం", "என் உடல்", "मेरा शरीर"),
            LocalizedText("Which body part helps us see?", "మనం చూడటానికి ఏది సహాయం చేస్తుంది?", "பார்க்க உதவும் உறுப்பு எது?", "देखने में कौन सा अंग मदद करता है?"),
            listOf(LocalizedText("Eyes", "కళ్ళు", "கண்கள்", "आंखें"), LocalizedText("Ears", "చెవులు", "காதுகள்", "कान"), LocalizedText("Hands", "చేతులు", "கைகள்", "हाथ")),
            0
        ),
        Class1QuizQuestion(
            "v2", Class1Subject.EVS, 1,
            LocalizedText("Plants", "మొక్కలు", "தாவரங்கள்", "पौधे"),
            LocalizedText("Which part of a plant grows underground?", "మొక్క ఏ భాగం భూమి లోపల పెరుగుతుంది?", "மண்ணுக்குள் வளரும் பகுதி?", "पौधे का कौन सा भाग जमीन के नीचे उगता है?"),
            listOf(LocalizedText("Roots", "వేర్లు", "வேர்", "जड़ें"), LocalizedText("Flower", "పువ్వు", "பூ", "फूल"), LocalizedText("Leaf", "ఆకు", "இலை", "पत्ता")),
            0
        ),
        Class1QuizQuestion(
            "v3", Class1Subject.EVS, 2,
            LocalizedText("Weather", "వాతావరణం", "வானிலை", "मौसम"),
            LocalizedText("We use an umbrella on a ___ day.", "గొడుగును ఏ రోజున ఉపయోగిస్తాం?", "குடை பயன்படுத்தும் நாள் எது?", "हम छाता किस दिन इस्तेमाल करते हैं?"),
            listOf(LocalizedText("Rainy", "వర్షపు రోజు", "மழை நாள்", "बरसात का दिन"), LocalizedText("Windy", "గాలి రోజు", "காற்று நாள்", "हवा वाला दिन"), LocalizedText("Cold", "చలి రోజు", "குளிர் நாள்", "ठंडा दिन")),
            0
        ),
        Class1QuizQuestion(
            "v4", Class1Subject.EVS, 2,
            LocalizedText("Transport", "రవాణా", "போக்குவரத்து", "यातायात"),
            LocalizedText("Which vehicle flies in the sky?", "ఆకాశంలో ఎగిరే వాహనం ఏది?", "வானத்தில் பறக்கும் வாகனம் எது?", "आसमान में कौन सा वाहन उड़ता है?"),
            listOf(LocalizedText("Aeroplane", "విమానం", "விமானம்", "हवाई जहाज़"), LocalizedText("Bus", "బస్సు", "பேருந்து", "बस"), LocalizedText("Boat", "పడవ", "படகு", "नाव")),
            0
        ),

        // GENERAL KNOWLEDGE
        Class1QuizQuestion(
            "g1", Class1Subject.GK, 1,
            LocalizedText("National Bird", "జాతీయ పక్షి", "தேசிய பறவை", "राष्ट्रीय पक्षी"),
            LocalizedText("What is the national bird of India?", "భారతదేశ జాతీయ పక్షి ఏది?", "இந்தியாவின் தேசிய பறவை எது?", "भारत का राष्ट्रीय पक्षी कौन सा है?"),
            listOf(LocalizedText("Peacock", "నెమలి", "மயில்", "मोर"), LocalizedText("Crow", "కాకి", "காகம்", "कौआ"), LocalizedText("Duck", "బాతు", "வாத்து", "बतख")),
            0
        ),
        Class1QuizQuestion(
            "g2", Class1Subject.GK, 1,
            LocalizedText("National Flower", "జాతీయ పువ్వు", "தேசிய மலர்", "राष्ट्रीय फूल"),
            LocalizedText("Which is the national flower of India?", "భారతదేశ జాతీయ పువ్వు ఏది?", "இந்தியாவின் தேசிய மலர் எது?", "भारत का राष्ट्रीय फूल कौन सा है?"),
            listOf(LocalizedText("Lotus", "తామర", "தாமரை", "कमल"), LocalizedText("Rose", "గులాబీ", "ரோஜா", "गुलाब"), LocalizedText("Tulip", "ట్యూలిప్", "டூலிப்", "ट्यूलिप")),
            0
        ),
        Class1QuizQuestion(
            "g3", Class1Subject.GK, 2,
            LocalizedText("Planets", "గ్రహాలు", "கோள்கள்", "ग्रह"),
            LocalizedText("Which planet do we live on?", "మనం నివసించే గ్రహం ఏది?", "நாம் வாழும் கோள் எது?", "हम किस ग्रह पर रहते हैं?"),
            listOf(LocalizedText("Earth", "భూమి", "பூமி", "पृथ्वी"), LocalizedText("Mars", "అంగారకుడు", "செவ்வாய்", "मंगल"), LocalizedText("Saturn", "శని", "சனி", "शनि")),
            0
        ),
        Class1QuizQuestion(
            "g4", Class1Subject.GK, 2,
            LocalizedText("Continents", "ఖండాలు", "கண்டங்கள்", "महाद्वीप"),
            LocalizedText("How many continents are there?", "ప్రపంచంలో ఎన్ని ఖండాలు ఉన్నాయి?", "எத்தனை கண்டங்கள் உள்ளன?", "दुनिया में कितने महाद्वीप हैं?"),
            listOf(LocalizedText("5", "5", "5", "5"), LocalizedText("7", "7", "7", "7"), LocalizedText("9", "9", "9", "9")),
            1
        )
    )
}
