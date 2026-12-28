package com.example.content

import com.example.audio.SoundEffect
import com.example.core.model.LocalizedText

enum class AnimalCategory(val label: LocalizedText) {
    DOMESTIC(LocalizedText("Domestic", "పెంపుడు", "வீட்டு விலங்கு", "पालतू")),
    WILD(LocalizedText("Wild", "అడవి", "காட்டு விலங்கு", "जंगली")),
    BIRDS(LocalizedText("Birds", "పక్షులు", "பறவைகள்", "पक्षी")),
    INSECTS(LocalizedText("Insects", "కీటకాలు", "பூச்சிகள்", "कीड़े")),
    SEA(LocalizedText("Sea", "సముద్రం", "கடல்", "समुद्र"))
}

data class AnimalItem(
    val id: String,
    val category: AnimalCategory,
    val name: LocalizedText,
    val habitat: LocalizedText,
    val soundWord: String,
    val fact: LocalizedText,
    val sfx: SoundEffect,
    val colorHex: Long
)

data class DailyLifeLesson(
    val id: String,
    val title: LocalizedText,
    val tip: LocalizedText,
    val interactiveKind: String,
    val colorHex: Long,
    val steps: List<LocalizedText>
)

data class SafetyQuizItem(
    val question: LocalizedText,
    val isSafe: Boolean,
    val explanation: LocalizedText
)

object AnimalsAndDailyLifeContent {
    val animals: List<AnimalItem> = listOf(
        AnimalItem("cow", AnimalCategory.DOMESTIC, LocalizedText("Cow", "ఆవు", "பசு", "गाय"), LocalizedText("Farm", "పొలం", "பண்ணை", "खेत"), "Moo!", LocalizedText("A cow gives us healthy milk.", "ఆవు మనకు ఆరోగ్యకరమైన పాలు ఇస్తుంది.", "பசு நமக்கு பால் தருகிறது.", "गाय हमें दूध देती है।"), SoundEffect.COW, 0xFF8D6E63),
        AnimalItem("dog", AnimalCategory.DOMESTIC, LocalizedText("Dog", "కుక్క", "நாய்", "कुत्ता"), LocalizedText("Home", "ఇల్లు", "வீடு", "घर"), "Woof!", LocalizedText("Dogs are loyal and playful friends.", "కుక్కలు నమ్మకమైన స్నేహితులు.", "நாய்கள் அன்பான நண்பர்கள்.", "कुत्ते वफ़ादार दोस्त होते हैं।"), SoundEffect.DOG, 0xFFF09A19),
        AnimalItem("cat", AnimalCategory.DOMESTIC, LocalizedText("Cat", "పిల్లి", "பூனை", "बिल्ली"), LocalizedText("Home", "ఇల్లు", "வீடு", "घर"), "Meow!", LocalizedText("Cats love soft naps and playing.", "పిల్లులు ఆడుకోవడానికి ఇష్టపడతాయి.", "பூனைகள் விளையாட விரும்பும்.", "बिल्लियां खेलना पसंद करती हैं।"), SoundEffect.CAT, 0xFFFF8C42),
        AnimalItem("duck", AnimalCategory.DOMESTIC, LocalizedText("Duck", "బాతు", "வாத்து", "बतख"), LocalizedText("Pond", "చెరువు", "குளம்", "तालाब"), "Quack!", LocalizedText("Ducks swim easily with webbed feet.", "బాతులు నీటిలో హాయిగా ఈదుతాయి.", "வாத்துகள் நீரில் நீந்தும்.", "बतख पानी में तैरती है।"), SoundEffect.DUCK, 0xFFFFC93C),
        AnimalItem("elephant", AnimalCategory.WILD, LocalizedText("Elephant", "ఏనుగు", "யானை", "हाथी"), LocalizedText("Forest", "అడవి", "காடு", "जंगल"), "Trumpet!", LocalizedText("Elephants are gentle giants with trunks.", "ఏనుగులు తొండంతో నీరు త్రాగుతాయి.", "யானைக்கு நீண்ட தும்பிக்கை உண்டு.", "हाथी की लंबी सूंड होती है।"), SoundEffect.ELEPHANT, 0xFF339AF0),
        AnimalItem("lion", AnimalCategory.WILD, LocalizedText("Lion", "సింహం", "சிங்கம்", "शेर"), LocalizedText("Savannah", "అడవి", "காடு", "जंगल"), "Roar!", LocalizedText("Lions live together in a family pride.", "సింహాలు కుటుంబంగా కలిసి ఉంటాయి.", "சிங்கங்கள் கூட்டமாக வாழும்.", "शेर परिवार में रहते हैं।"), SoundEffect.LION, 0xFFF09A19),
        AnimalItem("frog", AnimalCategory.WILD, LocalizedText("Frog", "కప్ప", "தவளை", "मेंढक"), LocalizedText("Pond", "చెరువు", "குளம்", "तालाब"), "Ribbit!", LocalizedText("Frogs jump high and sing in the rain.", "కప్పలు వానలో పాటలు పాడతాయి.", "தவளைகள் மழையில் குதிக்கும்.", "मेंढक बारिश में कूदते हैं।"), SoundEffect.FROG, 0xFF39B56A),
        AnimalItem("parrot", AnimalCategory.BIRDS, LocalizedText("Parrot", "చిలక", "கிளி", "तोता"), LocalizedText("Trees", "చెట్లు", "மரங்கள்", "पेड़"), "Chirp!", LocalizedText("Parrots love eating sweet fruits.", "చిలకలకు తియ్యని పండ్లు ఇష్టం.", "கிளிகள் பழங்களை விரும்பும்.", "तोता मीठे फल खाता है।"), SoundEffect.BIRD, 0xFF39B56A),
        AnimalItem("sparrow", AnimalCategory.BIRDS, LocalizedText("Sparrow", "పిచ్చుక", "குருவி", "गौरैया"), LocalizedText("Gardens", "తోటలు", "தோட்டம்", "बगीचा"), "Tweet!", LocalizedText("Little sparrows build cozy nests.", "పిచ్చుకలు చిన్న గూళ్ళు కట్టుకుంటాయి.", "குருவிகள் கூடு கட்டும்.", "गौरैया प्यारा घोंसला बनाती है।"), SoundEffect.BIRD, 0xFF748FFC),
        AnimalItem("bee", AnimalCategory.INSECTS, LocalizedText("Honey Bee", "తేనెటీగ", "தேனீ", "मधुमक्खी"), LocalizedText("Flowers", "పువ్వులు", "பூக்கள்", "फूल"), "Buzz!", LocalizedText("Bees make sweet golden honey.", "తేనెటీగలు తియ్యని తేనె తయారు చేస్తాయి.", "தேனீக்கள் தேன் சேகரிக்கும்.", "मधुमक्खी मीठा शहद बनाती है।"), SoundEffect.BEE, 0xFFFFC93C),
        AnimalItem("butterfly", AnimalCategory.INSECTS, LocalizedText("Butterfly", "సీతాకోకచిలుక", "வண்ணத்துப்பூச்சி", "तितली"), LocalizedText("Garden", "తోట", "தோட்டம்", "बगीचा"), "Flutter!", LocalizedText("Butterflies help flowers grow seeds.", "సీతాకోకచిలుకలు పువ్వులపై ఎగురుతాయి.", "வண்ணத்துப்பூச்சி பூக்களில் அமரும்.", "तितलियां फूलों पर उड़ती हैं।"), SoundEffect.BIRD, 0xFFEC5B99),
        AnimalItem("dolphin", AnimalCategory.SEA, LocalizedText("Dolphin", "డాల్ఫిన్", "டால்பின்", "डॉल्फ़िन"), LocalizedText("Ocean", "సముద్రం", "கடல்", "समुद्र"), "Splash!", LocalizedText("Dolphins are playful ocean swimmers.", "డాల్ఫిన్లు సముద్రంలో సరదాగా ఈదుతాయి.", "டால்பின் கடலில் மகிழ்ச்சியாக நீந்தும்.", "डॉल्फ़िन समझदार समुद्री दोस्त है।"), SoundEffect.WATER, 0xFF22B8CF),
        AnimalItem("fish", AnimalCategory.SEA, LocalizedText("Clownfish", "చేప", "மீன்", "मछली"), LocalizedText("Coral Reef", "సముద్రం", "கடல்", "समुद्र"), "Blub!", LocalizedText("Fish breathe underwater with gills.", "చేపలు నీటిలో మొప్పలతో శ్వాసిస్తాయి.", "மீன்கள் நீரில் சுவாசிக்கும்.", "मछलियां पानी में सांस लेती हैं।"), SoundEffect.WATER, 0xFFFF7A59),
        AnimalItem("turtle", AnimalCategory.SEA, LocalizedText("Sea Turtle", "తాబేలు", "ஆமை", "कछुआ"), LocalizedText("Ocean", "సముద్రం", "கடல்", "समुद्र"), "Splash!", LocalizedText("Turtles carry a strong shell home.", "తాబేలుకు గట్టి కవచం ఉంటుంది.", "ஆமைக்கு வலுவான ஓடு உண்டு.", "कछुए पर मजबूत खोल होता है।"), SoundEffect.WATER, 0xFF1FA6A0)
    )

    val dailyLessons: List<DailyLifeLesson> = listOf(
        DailyLifeLesson(
            "brush_teeth",
            LocalizedText("Brushing Teeth", "పళ్ళు తోముకోవడం", "பல் துலக்குதல்", "दांत साफ करना"),
            LocalizedText("Brush morning and night for shiny healthy teeth!", "ఉదయం మరియు రాత్రి పళ్ళు తోముకోండి!", "காலை, இரவு பல் துலக்கவும்!", "सुबह और रात दांत साफ करें!"),
            "brush",
            0xFF339AF0,
            listOf(
                LocalizedText("Put a pea-size paste on your brush", "చిన్న పేస్ట్ వేయండి", "சிறிது பற்பசை வைக்கவும்", "थोड़ा पेस्ट लगाएं"),
                LocalizedText("Brush gently up, down and circles", "పైకి కిందికి మెల్లగా తోమండి", "மெதுவாக மேலும் கீழும் துலக்கவும்", "ऊपर-नीचे धीरे ब्रश करें"),
                LocalizedText("Rinse your mouth with clean water", "శుభ్రమైన నీటితో పుక్కిలించండి", "தண்ணீரில் வாய் கொப்பளிக்கவும்", "साफ पानी से कुल्ला करें")
            )
        ),
        DailyLifeLesson(
            "wash_hands",
            LocalizedText("Washing Hands", "చేతులు కడుక్కోవడం", "கை கழுவுதல்", "हाथ धोना"),
            LocalizedText("Wash with soap before eating and after playing!", "తినే ముందు, ఆడిన తర్వాత సబ్బుతో కడుక్కోండి!", "உணவுக்கு முன் சோப்பு போட்டு கழுவவும்!", "खाने से पहले साबुन से हाथ धोएं!"),
            "hands",
            0xFF1FA6A0,
            listOf(
                LocalizedText("Wet hands with clean water", "నీటితో చేతులు తడుపుకోండి", "தண்ணீரில் கைகளை நனைக்கவும்", "हाथ गीले करें"),
                LocalizedText("Rub soap between fingers for 20 sec", "సబ్బుతో బాగా రుద్దండి", "சோப்பு போட்டு தேய்க்கவும்", "साबुन से अच्छे से रगड़ें"),
                LocalizedText("Rinse and dry with a clean towel", "శుభ్రమైన తువ్వాలుతో తుడుచుకోండి", "சுத்தமான துண்டால் துடைக்கவும்", "साफ तौलिये से पोंछें")
            )
        ),
        DailyLifeLesson(
            "traffic_light",
            LocalizedText("Traffic Signals", "ట్రాఫిక్ సిగ్నల్స్", "போக்குவரத்து விளக்கு", "ट्रैफिक सिग्नल"),
            LocalizedText("Tap the colours to learn road safety!", "రంగులను తాకి రోడ్డు భద్రత నేర్చుకోండి!", "வண்ணங்களைத் தட்டி சாலை பாதுகாப்பு கற்கவும்!", "रंग दबाकर सड़क सुरक्षा सीखें!"),
            "traffic",
            0xFFFF6B6B,
            listOf(
                LocalizedText("RED means STOP right now", "ఎరుపు అంటే ఆగాలి", "சிவப்பு என்றால் நில்", "लाल मतलब रुकें"),
                LocalizedText("YELLOW means WAIT and look", "పసుపు అంటే వేచి చూడండి", "மஞ்சள் என்றால் காத்திரு", "पीला मतलब इंतज़ार करें"),
                LocalizedText("GREEN means GO safely", "ఆకుపచ్చ అంటే జాగ్రత్తగా వెళ్ళండి", "பச்சை என்றால் பாதுகாப்பாக செல்", "हरा मतलब सुरक्षित चलें")
            )
        ),
        DailyLifeLesson(
            "healthy_food",
            LocalizedText("Healthy Food", "ఆరోగ్యకరమైన ఆహారం", "ஆரோக்கிய உணவு", "स्वस्थ भोजन"),
            LocalizedText("Fruits, vegetables and water help you grow strong!", "పండ్లు, కూరగాయలు బలాన్ని ఇస్తాయి!", "பழங்களும் காய்கறிகளும் பலம் தரும்!", "फल और सब्जियां ताकत देते हैं!"),
            "food",
            0xFF39B56A,
            listOf(
                LocalizedText("Eat colourful fruits every day", "ప్రతిరోజూ పండ్లు తినండి", "தினமும் பழங்கள் சாப்பிடவும்", "रोज़ फल खाएं"),
                LocalizedText("Drink plenty of clean water", "శుభ్రమైన నీరు ఎక్కువగా త్రాగండి", "நிறைய தண்ணீர் குடிக்கவும்", "खूब पानी पिएं"),
                LocalizedText("Enjoy green vegetables and dal", "ఆకుకూరలు, పప్పు తినండి", "கீரைகளும் பருப்பும் உண்ணவும்", "हरी सब्जियां खाएं")
            )
        ),
        DailyLifeLesson(
            "magic_words",
            LocalizedText("Magic Words", "మంచి మాటలు", "மந்திர வார்த்தைகள்", "जादुई शब्द"),
            LocalizedText("Use Please, Sorry, and Thank You every day!", "దయచేసి, క్షమించండి, ధన్యవాదాలు అని చెప్పండి!", "தயவுசெய்து, மன்னிக்கவும், நன்றி சொல்லுங்கள்!", "कृपया, माफ़ कीजिए और धन्यवाद बोलें!"),
            "manners",
            0xFF7B61FF,
            listOf(
                LocalizedText("Say PLEASE when asking", "అడిగేటప్పుడు 'దయచేసి' చెప్పండి", "கேட்கும்போது 'தயவுசெய்து'", "मांगते समय 'कृपया' बोलें"),
                LocalizedText("Say THANK YOU for help", "సహాయానికి 'ధన్యవాదాలు'", "உதவிக்கு 'நன்றி'", "मदद के लिए 'धन्यवाद'"),
                LocalizedText("Say SORRY if you make a mistake", "తప్పు జరిగితే 'క్షమించండి'", "தவறுக்கு 'மன்னிக்கவும்'", "गलती पर 'माफ़ कीजिए'")
            )
        ),
        DailyLifeLesson(
            "stranger_safety",
            LocalizedText("Personal Safety", "వ్యక్తిగత భద్రత", "தனிப்பட்ட பாதுகாப்பு", "व्यक्तिगत सुरक्षा"),
            LocalizedText("Stay near parents and never take gifts from strangers.", "తల్లిదండ్రుల దగ్గరే ఉండండి, అపరిచితుల నుండి ఏమీ తీసుకోకండి.", "பெற்றோர் அருகே இருங்கள்.", "माता-पिता के पास रहें और अनजान से कुछ न लें।"),
            "safety",
            0xFFEC5B99,
            listOf(
                LocalizedText("Always hold a trusted adult's hand outdoors", "బయట పెద్దల చేయి పట్టుకోండి", "வெளியில் பெரியவர் கையைப் பிடிக்கவும்", "बाहर बड़ों का हाथ पकड़ें"),
                LocalizedText("Say NO and tell parents if uncomfortable", "ఇబ్బందిగా అనిపిస్తే తల్లిదండ్రులకు చెప్పండి", "சங்கடமாக இருந்தால் பெற்றோரிடம் சொல்லவும்", "अच्छा न लगे तो माता-पिता को बताएं"),
                LocalizedText("Know your parents' name and phone", "అమ్మా నాన్న పేరు గుర్తుపెట్టుకోండి", "பெற்றோர் பெயரை நினைவில் கொள்ளுங்கள்", "माता-पिता का नाम याद रखें")
            )
        ),
        DailyLifeLesson(
            "tidy_toys",
            LocalizedText("Tidy Toys & Sharing", "బొమ్మలు సర్దడం", "பொம்மைகளை அடுக்குதல்", "खिलौने समेटना"),
            LocalizedText("Put toys back after playing and share with friends!", "ఆడిన తర్వాత బొమ్మలను సర్ది, స్నేహితులతో పంచుకోండి!", "விளையாடிய பின் பொம்மைகளை அடுக்கவும்!", "खेलने के बाद खिलौने जगह पर रखें!"),
            "tidy",
            0xFFFF9B54,
            listOf(
                LocalizedText("Put toys in their basket", "బొమ్మలను బుట్టలో పెట్టండి", "பொம்மைகளை கூடையில் வைக்கவும்", "खिलौने टोकरी में रखें"),
                LocalizedText("Share turns kindly with friends", "స్నేహితులతో పంచుకోండి", "நண்பர்களுடன் பகிரவும்", "दोस्तों के साथ बांटें"),
                LocalizedText("Help parents keep home neat", "ఇల్లు శుభ్రంగా ఉంచడంలో సహాయం చేయండి", "வீட்டை சுத்தமாக வைக்க உதவவும்", "घर साफ रखने में मदद करें")
            )
        )
    )

    val safetyQuizzes: List<SafetyQuizItem> = listOf(
        SafetyQuizItem(
            LocalizedText("Holding mummy's hand while crossing the road", "రోడ్డు దాటేటప్పుడు అమ్మ చేయి పట్టుకోవడం", "சாலை கடக்கும்போது அம்மா கை பிடிப்பது", "सड़क पार करते समय मां का हाथ पकड़ना"),
            true,
            LocalizedText("Great choice! Always hold a trusted adult's hand.", "భేష్! ఎప్పుడూ పెద్దల చేయి పట్టుకోండి.", "நல்ல முடிவு! எப்போதும் பெரியவர் கை பிடிக்கவும்.", "बहुत अच्छा! हमेशा बड़ों का हाथ पकड़ें।")
        ),
        SafetyQuizItem(
            LocalizedText("Taking sweets from an unknown stranger", "తెలియని వ్యక్తి నుండి స్వీట్లు తీసుకోవడం", "தெரியாதவரிடம் மிட்டாய் வாங்குவது", "अनजान व्यक्ति से मिठाई लेना"),
            false,
            LocalizedText("Unsafe! Politely say NO and tell your parents.", "అసురక్షితం! వద్దు అని చెప్పి తల్లిదండ్రులకు చెప్పండి.", "பாதுகாப்பற்றது! வேண்டாம் எனச் சொல்லவும்.", "असुरक्षित! मना करें और माता-पिता को बताएं।")
        ),
        SafetyQuizItem(
            LocalizedText("Washing hands with soap before eating lunch", "భోజనానికి ముందు సబ్బుతో చేతులు కడుక్కోవడం", "உணவுக்கு முன் கை கழுவுவது", "खाने से पहले साबुन से हाथ धोना"),
            true,
            LocalizedText("Safe and healthy! Clean hands stop germs.", "మంచిది! శుభ్రమైన చేతులు ఆరోగ్యాన్ని ఇస్తాయి.", "ஆரோக்கியமானது! சுத்தமான கைகள் நல்லது.", "बहुत अच्छा! साफ हाथ सेहतमंद रखते हैं।")
        ),
        SafetyQuizItem(
            LocalizedText("Touching a hot stove or electric plug", "వేడి పొయ్యి లేదా ప్లగ్‌ను తాకడం", "சூடான அடுப்பு அல்லது பிளக்கைத் தொடுவது", "गर्म चूल्हे या बिजली के प्लग को छूना"),
            false,
            LocalizedText("Unsafe! Stay away from hot stoves and plugs.", "ప్రమాదం! వేడి వస్తువులు, ప్లగ్‌లకు దూరంగా ఉండండి.", "ஆபத்து! சூடான பொருட்களைத் தொடாதே.", "खतरा! गर्म चीजों और प्लग से दूर रहें।")
        )
    )
}
