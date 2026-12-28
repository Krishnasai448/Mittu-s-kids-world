package com.example.content

import com.example.audio.MelodyTrack
import com.example.core.model.CompanionCharacter
import com.example.core.model.LocalizedText

data class StoryPage(
    val sceneKind: String,
    val bgTopHex: Long,
    val bgBottomHex: Long,
    val speaker: CompanionCharacter,
    val text: LocalizedText
)

data class StoryItem(
    val id: String,
    val title: LocalizedText,
    val moral: LocalizedText,
    val coverColorHex: Long,
    val pages: List<StoryPage>,
    val quizQuestion: LocalizedText,
    val quizOptions: List<LocalizedText>,
    val quizAnswerIndex: Int
)

data class SongItem(
    val id: String,
    val title: LocalizedText,
    val category: LocalizedText,
    val licenseNote: String,
    val melody: MelodyTrack,
    val colorHex: Long,
    val lyrics: LocalizedText
)

object StoriesAndSongsContent {
    val stories: List<StoryItem> = listOf(
        StoryItem(
            id = "sharing_mangoes",
            title = LocalizedText("The Sharing Picnic", "పంచుకునే పిక్నిక్", "பகிர்ந்துண்ணும் சுற்றுலா", "बांटकर खाने की पिकनिक"),
            moral = LocalizedText("Sharing doubles our happiness!", "పంచుకుంటే ఆనందం రెట్టింపు అవుతుంది!", "பகிர்ந்துண்டால் மகிழ்ச்சி இரட்டிப்பாகும்!", "बांटने से खुशी दोगुनी होती है!"),
            coverColorHex = 0xFFFF9B54,
            pages = listOf(
                StoryPage("park", 0xFFDDF4FF, 0xFFDDF8E6, CompanionCharacter.MITTU,
                    LocalizedText("One sunny morning, Mittu found four sweet golden mangoes under the big garden tree.", "ఒక ఎండ ఉదయం, మిట్టుకి తోట చెట్టు కింద నాలుగు తియ్యని మామిడి పండ్లు దొరికాయి.", "ஒரு காலை, மிட்டுக்கு மரத்தடியில் நான்கு மாம்பழங்கள் கிடைத்தன.", "एक सुहानी सुबह, मिट्टू को पेड़ के नीचे चार मीठे आम मिले।")),
                StoryPage("friends", 0xFFFFF4C8, 0xFFDDF8E6, CompanionCharacter.BUNNY,
                    LocalizedText("Bunny and Leo waved hello. Mittu smiled wide and shared the mangoes happily with both friends.", "బన్నీ మరియు లియో వచ్చారు. మిట్టు నవ్వుతూ పండ్లను ఇద్దరితో పంచుకుంది.", "பன்னியும் லியோவும் வந்தார்கள். மிட்டு பழங்களை பகிர்ந்துகொண்டான்.", "बन्नी और लियो आए। मिट्टू ने खुशी-खुशी सभी दोस्तों के साथ आम बांटे।")),
                StoryPage("rainbow", 0xFFE3F6FF, 0xFFFFEBDA, CompanionCharacter.LEO,
                    LocalizedText("A bright rainbow smiled above them. The three friends learned that sharing makes every picnic sweeter!", "ఆకాశంలో అందమైన ఇంద్రధనస్సు మెరిసింది. పంచుకుంటేనే నిజమైన ఆనందం!", "வானில் வானவில் தோன்றியது. பகிர்வதே மகிழ்ச்சி என்றனர்!", "आसमान में इंद्रधनुष मुस्कुराया। सबने सीखा कि बांटने से खुशी बढ़ती है!"))
            ),
            quizQuestion = LocalizedText("What did Mittu do with the mangoes?", "మిట్టు మామిడి పండ్లను ఏం చేసింది?", "மிட்டு மாம்பழங்களை என்ன செய்தான்?", "मिट्टू ने आमों का क्या किया?"),
            quizOptions = listOf(
                LocalizedText("Shared with friends", "స్నేహితులతో పంచుకుంది", "நண்பர்களுடன் பகிர்ந்தான்", "दोस्तों के साथ बांटे"),
                LocalizedText("Hid them away", "దాచిపెట్టింది", "மறைத்து வைத்தான்", "छिपा दिए")
            ),
            quizAnswerIndex = 0
        ),
        StoryItem(
            id = "honest_bunny",
            title = LocalizedText("Bunny's Honest Heart", "బన్నీ నిజాయితీ", "பன்னியின் நேர்மை", "बन्नी की ईमानदारी"),
            moral = LocalizedText("Honesty makes everyone trust and love you.", "నిజాయితీ అందరి నమ్మకాన్ని గెలుస్తుంది.", "நேர்மை எப்போதும் வெற்றி தரும்.", "ईमानदारी से सबका प्यार मिलता है।"),
            coverColorHex = 0xFF7B61FF,
            pages = listOf(
                StoryPage("pot", 0xFFEDE8FF, 0xFFFFF3DC, CompanionCharacter.BUNNY,
                    LocalizedText("While hopping near the porch, Bunny accidentally knocked over Mittu's tiny flower pot.", "బన్నీ ఆడుకుంటూ పొరపాటున మిట్టు చిన్న పూల కుండీని పడేసింది.", "பன்னி விளையாடும்போது பூந்தொட்டி கீழே விழுந்தது.", "खेलते समय बन्नी से गलती से फूलों का गमला गिर गया।")),
                StoryPage("truth", 0xFFDDF4FF, 0xFFDDF8E6, CompanionCharacter.MITTU,
                    LocalizedText("Bunny felt shy, took a deep breath, and said 'I am sorry, Mittu. I dropped it by mistake.'", "బన్నీ ధైర్యంగా 'క్షమించు మిట్టు, నా వల్లే పడిపోయింది' అని నిజం చెప్పింది.", "பன்னி உண்மையைச் சொல்லி மன்னிப்பு கேட்டான்.", "बन्नी ने सच बताया और माफ़ी मांगी।")),
                StoryPage("garden", 0xFFDDF8E6, 0xFFFFF4C8, CompanionCharacter.LEO,
                    LocalizedText("Mittu hugged Bunny warmly. Together they planted fresh seeds and grew an even prettier flower!", "మిట్టు బన్నీని హత్తుకుంది. అందరూ కలిసి కొత్త విత్తనం నాటారు!", "மிட்டு பன்னியை அணைத்துக்கொண்டு புதிய பூவை நட்டான்!", "मिट्टू ने बन्नी को गले लगाया और मिलकर नया फूल लगाया!"))
            ),
            quizQuestion = LocalizedText("What did Bunny say after the pot fell?", "కుండీ పడిపోయాక బన్నీ ఏం చెప్పింది?", "தொட்டி விழுந்ததும் பன்னி என்ன சொன்னான்?", "गमला गिरने पर बन्नी ने क्या कहा?"),
            quizOptions = listOf(
                LocalizedText("Told the truth and said sorry", "నిజం చెప్పి క్షమాపణ కోరింది", "உண்மை சொல்லி மன்னிப்பு கேட்டான்", "सच बोला और माफ़ी मांगी"),
                LocalizedText("Ran away quietly", "సైలెంట్‌గా పారిపోయింది", "ஓடிவிட்டான்", "चुपचाप भाग गया")
            ),
            quizAnswerIndex = 0
        ),
        StoryItem(
            id = "leo_road_safety",
            title = LocalizedText("Leo Learns Road Safety", "లియో రోడ్డు భద్రత", "லியோ சாலை பாதுகாப்பு", "लियो की सड़क सुरक्षा"),
            moral = LocalizedText("Stop, Look, Listen before crossing!", "ఆగండి, చూడండి, వినండి!", "நில், பார், கேள்!", "रुकें, देखें, सुनें!"),
            coverColorHex = 0xFF1FA6A0,
            pages = listOf(
                StoryPage("road", 0xFFFFEBDA, 0xFFD8F6F4, CompanionCharacter.LEO,
                    LocalizedText("Leo saw a bright red butterfly across the street and wanted to run right after it.", "లియో రోడ్డు అవతల సీతాకోకచిలుకను చూసి పరిగెత్తబోయాడు.", "லியோ சாலையின் மறுபுறம் வண்ணத்துப்பூச்சியைப் பார்த்தான்.", "लियो ने सड़क के उस पार तितली देखी।")),
                StoryPage("traffic", 0xFFFFE5E1, 0xFFFFF4C8, CompanionCharacter.MITTU,
                    LocalizedText("Mittu called gently: 'Wait Leo! The signal is red. Always look right, left, and right on the zebra crossing.'", "మిట్టు చెప్పింది: 'ఆగు లియో! రెడ్ సిగ్నల్ ఉంది. జీబ్రా క్రాసింగ్‌పైనే దాటాలి.'", "மிட்டு சொன்னான்: 'நில் லியோ! சிவப்பு விளக்கு எரிகிறது!'", "मिट्टू ने कहा: 'रुको लियो! लाल बत्ती है, जेब्रा क्रॉसिंग से चलेंगे।'")),
                StoryPage("safe", 0xFFDDF8E6, 0xFFDDF4FF, CompanionCharacter.LEO,
                    LocalizedText("When the light turned green, Leo held Mittu's hand and crossed safely. Hooray for smart safety!", "గ్రీన్ లైట్ పడగానే లియో మిట్టు చేయి పట్టుకుని సురక్షితంగా దాటాడు.", "பச்சை விளக்கு வந்ததும் பாதுகாப்பாக கடந்தான்.", "हरी बत्ती होने पर लियो हाथ पकड़कर सुरक्षित पार गया।"))
            ),
            quizQuestion = LocalizedText("Which light tells us to STOP?", "ఆగాలి అని ఏ రంగు లైట్ చెబుతుంది?", "நிற்கச் சொல்லும் விளக்கு எது?", "रुकने को कौन सी बत्ती कहती है?"),
            quizOptions = listOf(
                LocalizedText("Red Light", "ఎరుపు లైట్", "சிவப்பு விளக்கு", "लाल बत्ती"),
                LocalizedText("Green Light", "ఆకుపచ్చ లైట్", "பச்சை விளக்கு", "हरी बत्ती")
            ),
            quizAnswerIndex = 0
        ),
        StoryItem(
            id = "kind_seed",
            title = LocalizedText("The Little Kind Seed", "దయగల చిట్టి విత్తనం", "அன்பான சிறு விதை", "दयालु नन्हा बीज"),
            moral = LocalizedText("Small acts of kindness make a big forest.", "చిన్న మంచి పనులే పెద్ద ఆనందాన్ని ఇస్తాయి.", "சிறிய அன்பு பெரிய உலகை உருவாக்கும்.", "छोटी दयालुता बड़ी खुशी देती है।"),
            coverColorHex = 0xFF39B56A,
            pages = listOf(
                StoryPage("seed", 0xFFDDF8E6, 0xFFFFFBF2, CompanionCharacter.MITTU,
                    LocalizedText("A tiny thirsty seed lived in dry soil. Mittu brought cool water in her watering can every morning.", "చిన్న విత్తనానికి దాహం వేసింది. మిట్టు ప్రతిరోజూ నీళ్ళు పోసింది.", "சிறிய விதைக்கு மிட்டு தினமும் தண்ணீர் ஊற்றினான்.", "नन्हे बीज को रोज़ मिट्टू ने पानी पिलाया।")),
                StoryPage("friends", 0xFFFFF4C8, 0xFFDDF8E6, CompanionCharacter.BUNNY,
                    LocalizedText("Soon it became a tall shady tree where little birds built nests and squirrels played happily.", "త్వరలోనే అది పెద్ద చెట్టయి పక్షులకు ఆశ్రయంగా మారింది.", "விரைவில் அது பெரிய மரமாகி பறவைகளுக்கு வீடானது.", "जल्द ही वह बड़ा पेड़ बन गया और चिड़ियों का घर बना।"))
            ),
            quizQuestion = LocalizedText("What helped the seed grow tall?", "విత్తనం పెరగడానికి ఏది సహాయపడింది?", "விதை வளர எது உதவியது?", "बीज को बढ़ने में किसने मदद की?"),
            quizOptions = listOf(
                LocalizedText("Water and care", "నీరు మరియు సంరక్షణ", "தண்ணீர் மற்றும் அன்பு", "पानी और देखभाल"),
                LocalizedText("Throwing trash", "చెత్త వేయడం", "குப்பை போடுதல்", "कचरा फेंकना")
            ),
            quizAnswerIndex = 0
        )
    )

    val songs: List<SongItem> = listOf(
        SongItem(
            "abc_song",
            LocalizedText("Mittu's ABC Song", "మిట్టు ABC పాట", "மிட்டுவின் ABC பாடல்", "मिट्टू का ABC गीत"),
            LocalizedText("Original Learning Song", "సొంత పాట", "அசல் பாடல்", "मौलिक गीत"),
            "Original composition • Mittu Kids World • Royalty-free",
            MelodyTrack.ABC_SONG,
            0xFF339AF0,
            LocalizedText(
                "A B C D E F G\nH I J K L M N O P\nQ R S and T U V\nW X, Y and Z!\nNow I know my ABCs,\nSing along with Mittu please!",
                "A B C D E F G\nH I J K L M N O P\nQ R S, T U V\nW X, Y మరియు Z!\nఇప్పుడు నాకు ABC వచ్చాయి,\nమిట్టుతో పాడదాం రాండి!",
                "A B C D E F G\nH I J K L M N O P\nQ R S, T U V\nW X, Y மற்றும் Z!\nமிட்டுவுடன் பாடுவோம்!",
                "A B C D E F G\nH I J K L M N O P\nQ R S, T U V\nW X, Y और Z!\nमिट्टू संग गाओ ABC!"
            )
        ),
        SongItem(
            "counting_song",
            LocalizedText("Bunny's Counting Song", "బన్నీ లెక్కల పాట", "பன்னியின் எண் பாடல்", "बन्नी का गिनती गीत"),
            LocalizedText("Original Learning Song", "సొంత పాట", "அசல் பாடல்", "मौलिक गीत"),
            "Original composition • Mittu Kids World • Royalty-free",
            MelodyTrack.COUNTING_SONG,
            0xFFFF9B54,
            LocalizedText(
                "One, two, hop with Bunny!\nThree, four, bright and sunny!\nFive, six, pick up sticks,\nSeven, eight, learning's great!\nNine, ten, count again!",
                "ఒకటి, రెండు, బన్నీతో ఎగురు!\nమూడు, నాలుగు, నవ్వుతూ పాడు!\nఐదు, ఆరు, పువ్వులు ఏరు!\nఏడు, ఎనిమిది, ఎంతో చక్కది!\nతొమ్మిది, పది, మళ్ళీ లెక్కిద్దాం!",
                "ஒன்று, இரண்டு, பன்னியுடன் துள்ளு!\nமூன்று, நான்கு, மகிழ்ச்சியாய் பாடு!\nஐந்து, ஆறு, பூக்கள் எடு!\nஏழு, எட்டு, கற்றுக்கொள்!\nஒன்பது, பத்து, மீண்டும் எண்ணு!",
                "एक, दो, बन्नी संग कूदो!\nतीन, चार, मुस्कुराकर गाओ!\nपांच, छह, फूल उठाओ!\nसात, आठ, मिलकर पढ़ो!\nनौ, दस, फिर गिनो!"
            )
        ),
        SongItem(
            "animal_song",
            LocalizedText("Leo's Animal Safari", "లియో జంతువుల పాట", "லியோ விலங்கு பாடல்", "लियो की जंगल सफारी"),
            LocalizedText("Original Learning Song", "సొంత పాట", "அசல் பாடல்", "मौलिक गीत"),
            "Original composition • Mittu Kids World • Royalty-free",
            MelodyTrack.ANIMAL_SAFARI,
            0xFF39B56A,
            LocalizedText(
                "Cow says moo and duck says quack,\nLittle frogs go hop and back!\nMittu trumpets loud and sweet,\nLeo dances to the beat!",
                "ఆవు అంబా అని, బాతు క్వాక్ అని!\nచిట్టి కప్ప గెంతుతుంది!\nమిట్టు ఏనుగు గళం విప్పి,\nలియోతో కలిసి ఆడుతుంది!",
                "பசு அம்மா என்கிறது,\nவாத்து குவாக் என்கிறது!\nதவளை தாவிக் குதிக்கிறது,\nமிட்டு லியோ ஆடுகிறார்!",
                "गाय रंभाए, बतख क्वाक कहे,\nनन्हा मेंढक फुदकता जाए!\nमिट्टू हाथी संग झूमो,\nलियो संग जंगल घूमो!"
            )
        ),
        SongItem(
            "good_habits",
            LocalizedText("Happy Habits Song", "మంచి అలవాట్ల పాట", "நல்ல பழக்கப் பாடல்", "अच्छी आदतों का गीत"),
            LocalizedText("Original Learning Song", "సొంత పాట", "அசல் பாடல்", "मौलिक गीत"),
            "Original composition • Mittu Kids World • Royalty-free",
            MelodyTrack.GOOD_HABITS,
            0xFFEC5B99,
            LocalizedText(
                "Brush your teeth and wash your hands,\nSmile and greet your happy friends!\nSay please, sorry, and thank you too,\nKindness shines in all we do!",
                "పళ్ళు తోముకో, చేతులు కడుక్కో,\nస్నేహితులకు నమస్కారం చెప్పు!\nదయచేసి, ధన్యవాదాలు అని,\nప్రతిరోజూ మంచిగా ఉండు!",
                "பல் துலக்கு, கை கழுவு,\nநண்பர்களைப் பார்த்துப் புன்னகை செய்!\nதயவுசெய்து, நன்றி சொல்லி,\nநல்ல பழக்கங்களை வளர்த்துக்கொள்!",
                "दांत साफ करो, हाथ धोओ,\nदोस्तों से मुस्कुराकर मिलो!\nकृपया और धन्यवाद कहकर,\nहर दिन अच्छे काम करो!"
            )
        ),
        SongItem(
            "twinkle_pd",
            LocalizedText("Twinkle Little Star", "ట్వింకిల్ లిటిల్ స్టార్", "மின்னும் நட்சத்திரமே", "ट्विंकल लिटिल स्टार"),
            LocalizedText("Public Domain Rhyme (EN)", "సంప్రదాయ రైమ్", "பொது உரிமைப் பாடல்", "पारंपरिक बालगीत"),
            "Public Domain melody (Traditional French folk tune) • Original music-box synth",
            MelodyTrack.TWINKLE,
            0xFF7B61FF,
            LocalizedText(
                "Twinkle, twinkle, little star,\nHow I wonder what you are!\nUp above the world so high,\nLike a diamond in the sky!",
                "మిణుకు మిణుకు చిట్టి తారా,\nనువ్వు ఎక్కడ ఉంటావురా!\nఆకాశంలో చాలా ఎత్తున,\nవజ్రం లాగా మెరుస్తావురా!",
                "மின்னும் மின்னும் குட்டி நட்சத்திரமே,\nநீ எங்கே இருக்கிறாய்!\nவானத்தில் உயரத்தில்,\nவைரம் போல மின்னுகிறாய்!",
                "चमको चमको नन्हे तारे,\nकितने सुंदर कितने प्यारे!\nऊंचे आसमान में चमकते,\nहीरे जैसे तुम दमकते!"
            )
        ),
        SongItem(
            "moon_te",
            LocalizedText("Chandamama Rave", "చందమామ రావే", "நிலா நிலா ஓடி வா", "चंदा मामा दूर के"),
            LocalizedText("Traditional Moon Rhyme (TE / TA / HI)", "తెలుగు • తమిళ • హిందీ", "பாரம்பரிய நிலாப் பாடல்", "पारंपरिक चंदा गीत"),
            "Traditional folk verses • Original gentle music-box arrangement • Mittu Kids World",
            MelodyTrack.MOON_LULLABY,
            0xFF1FA6A0,
            LocalizedText(
                "Come down friendly silver moon,\nBring sweet dreams and lullaby tune!\nShine upon our garden bright,\nKeep us smiling through the night.",
                "చందమామ రావే జాబిల్లి రావే!\nకొండెక్కి రావే గోగుపూలు తేవే!\nబంతిపూలు తేవే బంగారం తేవే!\nచక్కని బంగారు బొమ్మను తేవే!",
                "நிலா நிலா ஓடி வா\nநில்லாமல் ஓடி வா\nமலை மீது ஏறி வா\nமல்லிகைப் பூ கொண்டு வா!",
                "चंदा मामा दूर के\nपुए पकाएं बूर के\nआप खाएं थाली में\nमुन्ने को दें प्याली में!"
            )
        ),
        SongItem(
            "shapes_colours",
            LocalizedText("Rainbow Shapes & Colours", "రంగులు & ఆకారాలు", "வண்ணங்களும் வடிவங்களும்", "रंग और आकार"),
            LocalizedText("Original Learning Song", "సొంత పాట", "அசல் பாடல்", "मौलिक गीत"),
            "Original composition • Mittu Kids World • Royalty-free",
            MelodyTrack.SHAPES_COLOURS,
            0xFF5C9CE6,
            LocalizedText(
                "Red and yellow, green and blue,\nRainbow colours shine for you!\nCircles roll and squares stand tall,\nTriangles point up to all!",
                "ఎరుపు, పసుపు, ఆకుపచ్చ, నీలం,\nఇంద్రధనస్సు రంగులు చూడు!\nవృత్తం గుండ్రంగా తిరుగుతుంది,\nత్రిభుజం ఎత్తుగా చూస్తుంది!",
                "சிவப்பு மஞ்சள் பச்சை நீலம்,\nவானவில் வண்ணம் பாருங்கள்!\nவட்டம் உருண்டு ஓடுகிறது,\nசதுரம் நேராக நிற்கிறது!",
                "लाल पीला हरा और नीला,\nइंद्रधनुष रंगों से सजीला!\nगोला घूमे गोल-गोल,\nवर्ग खड़ा रहे डोल-डोल!"
            )
        )
    )
}
