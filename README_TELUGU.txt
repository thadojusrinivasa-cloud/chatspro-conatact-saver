CHATSPROMO CLONE TOOLS — ANDROID PROJECT v9
Package: com.dhivoice.chatspromoclone
Version: 5.1.0 (versionCode 6)

ప్రస్తుతంగా అమలైన ఫీచర్లు:
- Phone Book contacts read/search/select
- CSV/VCF import helpers మరియు CSV/VCF export
- Duplicate phone number filtering
- Contact batch save
- Message templates: create, edit, delete, select
- Spintax {Hi|Hello}, {name}, {greeting}
- Campaign history persistence
- WhatsApp individual chat handoff queue: Start, Pause/Resume, Open Next
- Group invite link share మరియు multiple-contact invitation queue

GROUP MEMBER ADD LIMITATION:
ఈ యాప్ Phone Book నుంచి అనేక contacts ఎంచుకుని, ఒక్కొక్కరికి Group Invite Linkతో WhatsApp chat తెరుస్తుంది. WhatsAppలో ప్రతి ఆహ్వానాన్ని user స్వయంగా పరిశీలించి పంపాలి. Third-party Android app నుంచి WhatsApp Groupలో అనేక మందిని నేరుగా చేర్చే public official API లేదు. WhatsApp UI/Privacy/Admin పరిమితులను దాటే hidden automation ఇందులో లేదు.

GITHUB BROWSER BUILD STEPS:
1. ZIP extract చేయండి.
2. GitHubలో కొత్త repository సృష్టించండి (ఉదా: Chatspromo-Clone-Tools).
3. Repository > Add file > Upload files ఎంచుకోండి.
4. Extract చేసిన Chatspromo-Clone-Tools-v9 ఫోల్డర్ లోపల ఉన్న అన్ని files/folders upload చేయండి; ZIPను అలాగే upload చేయవద్దు.
5. Commit changes చేయండి.
6. Repository > Actions > Android APK Build > Run workflow.
7. Build విజయవంతమైతే workflow runలో Artifacts దగ్గర chatspromo-debug-apk download చేయండి.
8. ZIP extract చేసి app-debug.apk ను Android ఫోన్‌కు పంపి install చేయండి.

BUILD VERIFICATION:
ఈ source project ఇక్కడ Android SDK/Gradle లేకపోవడం వల్ల compile చేసి పరీక్షించబడలేదు. GitHub Actions success అయ్యేవరకు APK build అయినట్లు పరిగణించవద్దు. Build fail అయితే Actionsలోని మొదటి error log ఆధారంగా సరిచేయాలి.
