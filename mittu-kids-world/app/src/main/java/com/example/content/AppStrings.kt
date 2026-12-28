package com.example.content

import com.example.core.model.LocalizedText

object AppStrings {
    val appTitle = LocalizedText(
        "Mittu Kids World",
        "మిట్టు కిడ్స్ వరల్డ్",
        "மிட்டு கிட்ஸ் வேர்ல்ட்",
        "मिट्टू किड्स वर्ल्ड"
    )
    val tagline = LocalizedText(
        "Play • Learn • Listen • Explore",
        "ఆడు • నేర్చుకో • విను • అన్వేషించు",
        "விளையாடு • கல் • கேள் • ஆராய்",
        "खेलो • सीखो • सुनो • खोजो"
    )
    val welcomeGreeting = LocalizedText(
        "Hello, little superstar! Welcome back to Mittu Kids World! Shall we play and learn today?",
        "హలో, చిట్టి సూపర్ స్టార్! మిట్టు కిడ్స్ వరల్డ్‌కి స్వాగతం! ఈరోజు ఆడుకుంటూ నేర్చుకుందామా?",
        "ஹலோ, குட்டி சூப்பர்ஸ்டார்! மிட்டு கிட்ஸ் வேர்ல்டுக்கு வரவேற்கிறோம்! இன்று விளையாடி கற்போமா?",
        "नमस्ते, छोटे सुपरस्टार! मिट्टू किड्स वर्ल्ड में आपका स्वागत है! क्या आज हम खेलें और सीखें?"
    )
    val skip = LocalizedText("Skip", "దాటవేయి", "தவிர்", "छोड़ें")
    val startPlaying = LocalizedText("Let's Play!", "ఆడుకుందాం!", "விளையாடுவோம்!", "चलो खेलें!")
    val chooseLanguage = LocalizedText(
        "Choose Your Language",
        "మీ భాషను ఎంచుకోండి",
        "உங்கள் மொழியைத் தேர்ந்தெடுக்கவும்",
        "अपनी भाषा चुनें"
    )
    val continueText = LocalizedText("Continue", "కొనసాగించు", "தொடரவும்", "आगे बढ़ें")

    // Bottom Navigation
    val navWorlds = LocalizedText("Worlds", "ప్రపంచాలు", "உலகங்கள்", "दुनिया")
    val navClass1 = LocalizedText("Class 1", "1వ తరగతి", "வகுப்பு 1", "कक्षा 1")
    val navStories = LocalizedText("Stories", "కథలు", "கதைகள்", "कहानियां")
    val navSongs = LocalizedText("Songs", "పాటలు", "பாடல்கள்", "गीत")
    val navGarden = LocalizedText("Garden", "తోట", "தோட்டம்", "बगीचा")

    // Worlds
    val abcGarden = LocalizedText("ABC Garden", "ABC తోట", "ABC தோட்டம்", "ABC बगीचा")
    val abcSub = LocalizedText("Letters, Words & Tracing", "అక్షరాలు, పదాలు & రాయడం", "எழுத்துகள் & சொற்கள்", "अक्षर, शब्द और लेखन")

    val numberLand = LocalizedText("Number Land", "సంఖ్యల లోకం", "எண்கள் உலகம்", "संख्या लोक")
    val numberSub = LocalizedText("1–100, Counting & Math", "1–100, లెక్కలు & గణితం", "1–100, எண்ணல் & கணிதம்", "1–100, गिनती और गणित")

    val animalKingdom = LocalizedText("Animal Kingdom", "జంతు ప్రపంచం", "விலங்கு உலகம்", "पशु साम्राज्य")
    val animalSub = LocalizedText("Sounds, Homes & Quiz", "శబ్దాలు, ఆవాసాలు & క్విజ్", "ஒலிகள் & வாழ்விடங்கள்", "आवाज़ें और घर")

    val creativeWorld = LocalizedText("Creative World", "సృజనాత్మక లోకం", "படைப்பு உலகம்", "रचनात्मक दुनिया")
    val creativeSub = LocalizedText("Draw, Colour & Cards", "గీయడం, రంగులు & కార్డులు", "வரைதல் & வண்ணம்", "ड्रॉइंग, रंग और कार्ड")

    val brainGames = LocalizedText("Brain Games", "మేధావి ఆటలు", "மூளை விளையாட்டு", "ब्रेन गेम्स")
    val brainSub = LocalizedText("Memory, Mazes & Puzzles", "మెమరీ, పజిల్స్ & ఆటలు", "நினைவகம் & புதிர்கள்", "याददाश्त और पहेलियां")

    val dailyLife = LocalizedText("My Daily Life", "నా రోజువారీ అలవాట్లు", "என் அன்றாட வாழ்க்கை", "मेरा दैनिक जीवन")
    val dailySub = LocalizedText("Habits, Safety & Manners", "మంచి అలవాట్లు & భద్రత", "நல்ல பழக்கங்கள் & பாதுகாப்பு", "अच्छी आदतें और सुरक्षा")

    // Daily Mission & Encouragement
    val dailyMission = LocalizedText("Today's Mission", "ఈరోజు లక్ష్యం", "இன்றைய பணி", "आज का मिशन")
    val missionComplete = LocalizedText(
        "Yay! You finished today's learning mission! Great time to rest your eyes.",
        "భేష్! ఈరోజు లక్ష్యం పూర్తయింది! ఇప్పుడు కొంచెం విశ్రాంతి తీసుకోండి.",
        "சபாஷ்! இன்றைய பணி முடிந்தது! கண்களுக்கு சிறிது ஓய்வு கொடுங்கள்.",
        "वाह! आज का मिशन पूरा हुआ! अब आंखों को थोड़ा आराम दें।"
    )
    val praiseMessages = listOf(
        LocalizedText("Wow! Excellent work!", "వావ్! అద్భుతంగా చేశారు!", "வாவ்! அருமையான வேலை!", "वाह! बहुत बढ़िया काम!"),
        LocalizedText("Wonderful! You did it!", "అభినందనలు! మీరు సాధించారు!", "அற்புதம்! நீ செய்துவிட்டாய்!", "शानदार! आपने कर दिखाया!"),
        LocalizedText("Superstar! Keep shining!", "సూపర్ స్టార్! ఇలాగే మెరుస్తూ ఉండు!", "சூப்பர்ஸ்டார்! தொடர்ந்து ஜொலி!", "सुपरस्टार! ऐसे ही चमकते रहो!")
    )
    val tryAgain = LocalizedText(
        "Don't worry. Let's try again!",
        "పర్వాలేదు. మళ్ళీ ప్రయత్నిద్దాం!",
        "கவலைப்படாதே. மீண்டும் முயல்வோம்!",
        "कोई बात नहीं। फिर से कोशिश करें!"
    )
    val starsLabel = LocalizedText("Stars", "నక్షత్రాలు", "நட்சத்திரங்கள்", "सितारे")
    val listen = LocalizedText("Listen", "వినండి", "கேள்", "सुनें")
    val speakAnswer = LocalizedText("Speak Answer", "చెప్పి సమాధానం ఇవ్వండి", "பேசி பதில் சொல்", "बोलकर जवाब दें")
    val next = LocalizedText("Next", "తరువాత", "அடுத்து", "आगे")
    val done = LocalizedText("Done", "పూర్తి", "முடிந்தது", "हो गया")
    val correct = LocalizedText("Correct!", "సరైన సమాధానం!", "சரி!", "सही!")
    val clear = LocalizedText("Clear", "తుడిపివేయి", "அழி", "साफ़ करें")
    val save = LocalizedText("Save", "సేవ్ చేయి", "சேமி", "सहेजें")
    val saved = LocalizedText("Saved!", "సేవ్ అయింది!", "சேமிக்கப்பட்டது!", "सहेजा गया!")
    val parentZone = LocalizedText("Parents", "తల్లిదండ్రులు", "பெற்றோர்", "माता-पिता")
    val parentDashboard = LocalizedText("Parent Dashboard", "తల్లిదండ్రుల డాష్‌బోర్డ్", "பெற்றோர் பலகை", "माता-पिता डैशबोर्ड")

    // Bedtime & Screen Limit
    val bedtimeTitle = LocalizedText(
        "Time to Sleep, Little Star!",
        "నిద్రపోయే సమయం, చిట్టి తారా!",
        "தூங்கும் நேரம், குட்டி நட்சத்திரமே!",
        "सोने का समय, नन्हे सितारे!"
    )
    val bedtimeBody = LocalizedText(
        "Mittu, Bunny, and Leo are resting now. Sweet dreams and see you tomorrow!",
        "మిట్టు, బన్నీ మరియు లియో ఇప్పుడు విశ్రాంతి తీసుకుంటున్నారు. రేపు కలుద్దాం!",
        "மிட்டு, பன்னி, லியோ இப்போது ஓய்வெடுக்கிறார்கள். நாளை சந்திப்போம்!",
        "मिट्टू, बन्नी और लियो अब आराम कर रहे हैं। कल मिलते हैं!"
    )
    val limitTitle = LocalizedText(
        "Great Learning Today!",
        "ఈరోజు బాగా నేర్చుకున్నారు!",
        "இன்று அருமையாகக் கற்றாய்!",
        "आज बहुत अच्छा सीखा!"
    )
    val limitBody = LocalizedText(
        "You reached today's screen-time goal. Let's stretch, drink water, and play outside!",
        "ఈరోజు స్క్రీన్-టైమ్ సమయం పూర్తయింది. నీళ్ళు తాగి, బయట ఆడుకుందాం!",
        "இன்றைய திரை நேரம் முடிந்தது. தண்ணீர் குடித்து விளையாடலாம்!",
        "आज का स्क्रीन समय पूरा हो गया। पानी पिएं और बाहर खेलें!"
    )
    val parentOverride = LocalizedText("Parent Unlock", "తల్లిదండ్రుల అన్‌లాక్", "பெற்றோர் திறப்பு", "माता-पिता अनलॉक")
}
