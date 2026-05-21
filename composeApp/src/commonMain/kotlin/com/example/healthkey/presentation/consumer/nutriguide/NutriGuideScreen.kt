package com.example.healthkey.presentation.consumer.nutriguide

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Hub
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.healthkey.core.AppLanguage
import com.example.healthkey.core.LocalAppLanguage
import com.example.healthkey.core.appLanguage
import com.example.healthkey.data.repository.FirebaseAuthRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class NutriMessage(
    val text: String,
    val isFromBot: Boolean,
    val hasQuickReplies: Boolean = false,
    val isTyping: Boolean = false,
)

private fun detectLanguage(input: String): AppLanguage {
    val arabicPattern = Regex("[؀-ۿ]")
    val frenchWords = listOf(
        "bonjour", "salut", "merci", "comment", "manger", "santé", "je", "tu", "vous",
        "bien", "oui", "non", "quoi", "repas", "régime"
    )
    val tunisianWords = listOf(
        "chneya", "kifesh", "wesh", "bech", "brabi", "yaaser", "aaslema", "taw",
        "barsha", "nakol", "kifek", "labas", "sahit", "bslama", "mabrook", "tfaddhal"
    )
    val lower = input.lowercase()
    return when {
        arabicPattern.containsMatchIn(input) -> AppLanguage.ARABIC
        tunisianWords.any { lower.contains(it) } -> AppLanguage.TUNISIAN
        frenchWords.any { lower.contains(it) } -> AppLanguage.FRENCH
        else -> appLanguage
    }
}

private fun classifyTopic(input: String): String {
    val lower = input.lowercase()
    val greetings = listOf(
        "hello", "hi", "hey", "bonjour", "salut", "aaslema", "marhba", "salam", "ahla",
        "welcome", "sup", "good morning", "good evening", "bonsoir", "kifek", "labas", "wesh"
    )
    val thanks = listOf(
        "thanks", "thank you", "merci", "شكرا", "yaaser", "barak", "mabrook", "thx", "ty", "3aychek"
    )
    val farewells = listOf(
        "bye", "goodbye", "au revoir", "bslama", "مع السلامة", "cya", "see you", "later", "yalla"
    )
    val dietWords = listOf(
        "eat", "food", "meal", "breakfast", "lunch", "dinner", "snack", "drink", "diet",
        "nutrition", "recipe", "cook", "manger", "repas", "petit-déjeuner", "déjeuner",
        "dîner", "nourriture", "régime", "recette", "أكل", "وجبة", "فطور", "غداء", "عشاء",
        "nakol", "kol", "makla", "wesh nakol", "chneya nakol", "kifesh", "small-déjeuner"
    )
    val healthWords = listOf(
        "diabetes", "diabète", "diabétique", "hypertension", "anemia", "obesity", "obésité",
        "cholesterol", "heart", "cardiac", "sugar", "sucre", "blood", "pression",
        "كوليسترول", "سكري", "ضغط", "calories", "weight", "poids", "wazn", "slim",
        "lose weight", "maigrir", "condition", "sick", "malade", "santewi"
    )
    val productWords = listOf(
        "where", "buy", "find", "product", "farmer", "organic", "local", "région", "store",
        "market", "أين", "فين", "وين", "acheter", "trouver", "produit", "agriculteur",
        "bio", "nakhou", "win njib"
    )
    val offTopicKeywords = listOf(
        "football", "soccer", "music", "movie", "film", "politics", "president", "war",
        "حرب", "siyasa", "kora", "musique", "politique", "crypto", "bitcoin", "weather",
        "meteo", "تقس", "barca", "real madrid", "phone", "computer", "iphone", "android",
        "game", "jeu", "lol", "meme"
    )
    return when {
        greetings.any { lower.contains(it) } -> "GREETING"
        thanks.any { lower.contains(it) } -> "THANKS"
        farewells.any { lower.contains(it) } -> "FAREWELL"
        offTopicKeywords.any { lower.contains(it) } -> "OFF_TOPIC"
        healthWords.any { lower.contains(it) } -> "HEALTH"
        productWords.any { lower.contains(it) } -> "PRODUCT"
        dietWords.any { lower.contains(it) } -> "DIET"
        lower.length < 3 -> "TOO_SHORT"
        else -> "OFF_TOPIC"
    }
}

private fun buildResponse(
    input: String,
    profile: String,
    lang: AppLanguage,
    recentTopics: List<String>,
): String {
    val topic = classifyTopic(input)
    val lower = input.lowercase()
    @Suppress("UNUSED_VARIABLE")
    val varied = recentTopics.lastOrNull() == topic

    return when (topic) {
        "OFF_TOPIC" -> when (lang) {
            AppLanguage.ENGLISH -> "I'm NutriGuide, your nutrition assistant 🌿 I can only help with diet, food, and health questions. What would you like to know about healthy eating?"
            AppLanguage.FRENCH -> "Je suis NutriGuide, votre assistant nutrition 🌿 Je me spécialise uniquement en alimentation et santé. Qu'aimeriez-vous savoir sur une alimentation saine?"
            AppLanguage.ARABIC -> "أنا NutriGuide، مساعدك الغذائي 🌿 أتخصص فقط في التغذية والصحة. ماذا تريد أن تعرف عن الأكل الصحي؟"
            AppLanguage.TUNISIAN -> "Ana NutriGuide, l'assistant mte3ek lel nutrition 🌿 Njem nestarak bass fi les questions mte3 l'alimentation w saha. Chneya tħeb ta3ref 3la l'akl sahi?"
        }
        "TOO_SHORT" -> when (lang) {
            AppLanguage.ENGLISH -> "Could you tell me a bit more? I'm here to help with nutrition and diet 😊"
            AppLanguage.FRENCH -> "Pouvez-vous préciser votre question? Je suis là pour vous aider en nutrition 😊"
            AppLanguage.ARABIC -> "هل يمكنك إخباري بالمزيد؟ أنا هنا للمساعدة في التغذية 😊"
            AppLanguage.TUNISIAN -> "Zid 3tini details akther? Ana hna bech nestarak fel nutrition 😊"
        }
        "GREETING" -> when (lang) {
            AppLanguage.ENGLISH -> "Hello! I'm NutriGuide 🌿 I'm here to help you with nutrition, diet plans, and finding healthy local Tunisian products. What can I help you with today?"
            AppLanguage.FRENCH -> "Bonjour! Je suis NutriGuide 🌿 Je suis là pour vous aider avec la nutrition et les produits locaux tunisiens sains. Comment puis-je vous aider?"
            AppLanguage.ARABIC -> "مرحباً! أنا NutriGuide 🌿 هنا لمساعدتك في التغذية والمنتجات التونسية الصحية. كيف يمكنني مساعدتك اليوم؟"
            AppLanguage.TUNISIAN -> "Aaslema! Ana NutriGuide 🌿 Hna bech nestarak fel nutrition w les produits locaux tunisiens. Kifesh njem nestarak elyoum?"
        }
        "THANKS" -> when (lang) {
            AppLanguage.ENGLISH -> "You're welcome! Stay healthy and enjoy your meals 🌱 Let me know if you have more nutrition questions!"
            AppLanguage.FRENCH -> "De rien! Restez en bonne santé et profitez de vos repas 🌱 N'hésitez pas si vous avez d'autres questions!"
            AppLanguage.ARABIC -> "على الرحب والسعة! ابق بصحة جيدة واستمتع بوجباتك 🌱 لا تتردد في السؤال!"
            AppLanguage.TUNISIAN -> "Bla jmil! Estahel sahtek w thana bel makla 🌱 Iza 3andek akther as2ila, ana hna!"
        }
        "FAREWELL" -> when (lang) {
            AppLanguage.ENGLISH -> "Take care and eat well! Come back anytime for nutrition advice 🌿 Goodbye!"
            AppLanguage.FRENCH -> "Prenez soin de vous et mangez bien! Revenez quand vous voulez 🌿 Au revoir!"
            AppLanguage.ARABIC -> "اعتنِ بنفسك وتناول طعاماً صحياً! ارجع متى شئت 🌿 وداعاً!"
            AppLanguage.TUNISIAN -> "A3ess rasek w akol sahih! Erja3 wa9teh ma theb 🌿 Bslama!"
        }
        "DIET" -> {
            val isBreakfast = lower.contains("breakfast") || lower.contains("matin") || lower.contains("sbah") || lower.contains("فطور") || lower.contains("petit-déj")
            val isLunch = lower.contains("lunch") || lower.contains("déjeuner") || lower.contains("غداء") || lower.contains("ghedwa")
            val isDinner = lower.contains("dinner") || lower.contains("dîner") || lower.contains("عشاء") || lower.contains("3cha")
            val isSnack = lower.contains("snack") || lower.contains("grignoter") || lower.contains("وجبة خفيفة") || lower.contains("casse-croûte")
            val isProtein = lower.contains("protein") || lower.contains("protéine")
            val isIron = lower.contains("iron") || lower.contains("fer") || lower.contains("حديد") || lower.contains("anémie")

            when {
                isBreakfast && profile.contains("PATIENT", true) -> when (lang) {
                    AppLanguage.ENGLISH -> "For a healthy patient breakfast 🌅\n• Oats with almonds and a few dates from Tozeur\n• Unsweetened mint tea\n• Avoid white bread and sugary cereals\n• Add a boiled egg for protein"
                    AppLanguage.FRENCH -> "Petit-déjeuner sain pour patient 🌅\n• Flocons d'avoine avec amandes et dattes de Tozeur\n• Thé à la menthe sans sucre\n• Évitez le pain blanc et céréales sucrées\n• Ajoutez un œuf dur pour les protéines"
                    AppLanguage.ARABIC -> "فطور صحي للمريض 🌅\n• الشوفان مع اللوز وبعض التمر من توزر\n• شاي نعناع بدون سكر\n• تجنب الخبز الأبيض والحبوب المحلاة\n• أضف بيضة مسلوقة للبروتين"
                    AppLanguage.TUNISIAN -> "Ftour sahi lil maridh 🌅\n• Avoine m3a lawz w chwaya tmar men Tozeur\n• Atay bla soukar\n• Tbei3 el khoubz el abyedh\n• Zid 3adhra mslou9a lel proteines"
                }
                isBreakfast && profile.contains("ATHLETE", true) -> when (lang) {
                    AppLanguage.ENGLISH -> "Athlete breakfast for performance 💪\n• Oats with banana and almond butter\n• 2 boiled eggs\n• Fresh orange juice (from Nabeul citrus)\n• Handful of almonds and dates for energy"
                    AppLanguage.FRENCH -> "Petit-déjeuner athlète pour la performance 💪\n• Avoine avec banane et beurre d'amande\n• 2 œufs durs\n• Jus d'orange frais (agrumes de Nabeul)\n• Poignée d'amandes et dattes pour l'énergie"
                    AppLanguage.ARABIC -> "فطور الرياضي للأداء 💪\n• الشوفان مع الموز وزبدة اللوز\n• بيضتان مسلوقتان\n• عصير برتقال طازج (حمضيات نابل)\n• حفنة لوز وتمر للطاقة"
                    AppLanguage.TUNISIAN -> "Ftour lil sportif 💪\n• Avoine m3a mawz w beurre d'amande\n• 2 3adhret mslou9a\n• 3asir portokal frais (men Nabeul)\n• Lo9met lawz w tmar lel t9a"
                }
                isBreakfast -> when (lang) {
                    AppLanguage.ENGLISH -> "A balanced breakfast 🌅\n• Whole grain bread with olive oil (Sfax olives)\n• 2 eggs any style\n• Fresh seasonal fruit\n• Mint tea or coffee\nTip: Eat within 1 hour of waking up!"
                    AppLanguage.FRENCH -> "Un petit-déjeuner équilibré 🌅\n• Pain complet avec huile d'olive (olives de Sfax)\n• 2 œufs à votre goût\n• Fruit frais de saison\n• Thé à la menthe ou café\nConseil: Mangez dans l'heure après le réveil!"
                    AppLanguage.ARABIC -> "فطور متوازن 🌅\n• خبز كامل مع زيت زيتون (زيتون صفاقس)\n• بيضتان على طريقتك\n• فاكهة طازجة موسمية\n• شاي نعناع أو قهوة\nنصيحة: تناول الطعام في غضون ساعة من الاستيقاظ!"
                    AppLanguage.TUNISIAN -> "Ftour mwezen 🌅\n• Khoubz bil zitouna (zitouna mte3 Sfax)\n• 2 3adhret kifma theb\n• Fakha fraîche de saison\n• Atay aw 9ahwa\nConseil: Akol fi s3a b3ad ma t9oum!"
                }
                isLunch -> when (lang) {
                    AppLanguage.ENGLISH -> "A healthy lunch 🥗\n• Grilled fish or chicken with vegetables\n• Chickpea or lentil salad\n• Seasonal vegetables from your region\n• Small portion of whole grain bread\n• Water or fresh juice — no soda!"
                    AppLanguage.FRENCH -> "Un déjeuner sain 🥗\n• Poisson grillé ou poulet avec légumes\n• Salade de pois chiches ou lentilles\n• Légumes de saison de votre région\n• Petite portion de pain complet\n• Eau ou jus frais — pas de soda!"
                    AppLanguage.ARABIC -> "غداء صحي 🥗\n• سمك مشوي أو دجاج مع خضروات\n• سلطة حمص أو عدس\n• خضروات موسمية من منطقتك\n• كمية صغيرة من الخبز الكامل\n• ماء أو عصير طازج — لا صودا!"
                    AppLanguage.TUNISIAN -> "Ghedwa sahi 🥗\n• Hout mashwi walla djej m3a khodhra\n• Salade homs walla 3ades\n• Khodhra de saison men mantiqa mte3ek\n• Chwaya khoubz\n• Ma walla 3asir frais — mafish gazoza!"
                }
                isDinner -> when (lang) {
                    AppLanguage.ENGLISH -> "A light healthy dinner 🌙\n• Vegetable soup or lentil soup\n• Grilled or steamed fish\n• Light salad with olive oil\n• Avoid heavy meals after 8pm\n• Herbal tea before sleep"
                    AppLanguage.FRENCH -> "Un dîner léger et sain 🌙\n• Soupe de légumes ou soupe de lentilles\n• Poisson grillé ou vapeur\n• Salade légère avec huile d'olive\n• Évitez les repas lourds après 20h\n• Tisane avant le sommeil"
                    AppLanguage.ARABIC -> "عشاء خفيف وصحي 🌙\n• حساء خضروات أو حساء عدس\n• سمك مشوي أو على البخار\n• سلطة خفيفة بزيت الزيتون\n• تجنب الوجبات الثقيلة بعد الساعة 8\n• شاي أعشاب قبل النوم"
                    AppLanguage.TUNISIAN -> "3cha khfif w sahi 🌙\n• Chorba khodhra walla chorba 3ades\n• Hout mashwi\n• Salade khfifa bel zitouna\n• Tbei3 l'akl thqi9 b3ad 8 lil\n• Infusion 9bal norqod"
                }
                isSnack -> when (lang) {
                    AppLanguage.ENGLISH -> "Healthy snack ideas 🥜\n• Handful of almonds (from Sfax/Gafsa)\n• Fresh fruit: apple, orange, or cactus pear\n• Dates with walnuts\n• Plain yogurt with honey\n• Avoid chips, candy, and processed snacks"
                    AppLanguage.FRENCH -> "Idées de collations saines 🥜\n• Poignée d'amandes (de Sfax/Gafsa)\n• Fruit frais: pomme, orange ou figue de barbarie\n• Dattes avec noix\n• Yaourt nature avec miel\n• Évitez chips, bonbons et snacks transformés"
                    AppLanguage.ARABIC -> "أفكار للوجبات الخفيفة الصحية 🥜\n• حفنة لوز (من صفاقس/قفصة)\n• فاكهة طازجة: تفاحة أو برتقالة أو صبّار\n• تمر مع جوز\n• زبادي طبيعي مع عسل\n• تجنب رقائق البطاطس والحلوى"
                    AppLanguage.TUNISIAN -> "Snacks sahia 🥜\n• Lo9met lawz (men Sfax/Gafsa)\n• Fakha fraîche: teffaha walla portokal walla hendiya\n• Tmar m3a joz\n• Yaourt nature m3a 3assel\n• Tbei3 chips w bonbons"
                }
                isProtein -> when (lang) {
                    AppLanguage.ENGLISH -> "Best local protein sources 💪\n• Chickpeas (high protein, fiber)\n• Lentils (iron + protein)\n• Eggs (complete protein)\n• Tuna (omega-3 + protein)\n• Almonds from Sfax/Gafsa\n• Greek yogurt or dairy\nThese are all available locally in Tunisia!"
                    AppLanguage.FRENCH -> "Meilleures sources de protéines locales 💪\n• Pois chiches (protéines et fibres)\n• Lentilles (fer + protéines)\n• Œufs (protéines complètes)\n• Thon (oméga-3 + protéines)\n• Amandes de Sfax/Gafsa\n• Yaourt grec ou produits laitiers\nTout est disponible localement en Tunisie!"
                    AppLanguage.ARABIC -> "أفضل مصادر البروتين المحلية 💪\n• الحمص (بروتين وألياف)\n• العدس (حديد + بروتين)\n• البيض (بروتين كامل)\n• التونة (أوميغا-3 + بروتين)\n• اللوز من صفاقس/قفصة\n• الزبادي اليوناني أو منتجات الألبان\nكلها متوفرة محلياً في تونس!"
                    AppLanguage.TUNISIAN -> "A7sen sources proteines locales 💪\n• Homs (proteines w fibres)\n• 3ades (hadid + proteines)\n• 3adhret (proteines complets)\n• Thon (omega-3 + proteines)\n• Lawz men Sfax/Gafsa\n• Yaourt grec walla produits laitiers\nKol hedha mawjoud fi Tounes!"
                }
                isIron -> when (lang) {
                    AppLanguage.ENGLISH -> "Iron-rich foods for better energy ⚡\n• Spinach (pair with lemon for absorption)\n• Dates from Tozeur/Kebili\n• Lentils and chickpeas\n• Red meat (twice a week max)\n• Parsley — add to every salad\nTip: Always pair iron-rich foods with vitamin C (orange, lemon) for better absorption!"
                    AppLanguage.FRENCH -> "Aliments riches en fer pour plus d'énergie ⚡\n• Épinards (associer au citron pour l'absorption)\n• Dattes de Tozeur/Kebili\n• Lentilles et pois chiches\n• Viande rouge (2x par semaine max)\n• Persil — ajoutez à toutes vos salades\nConseil: Associez toujours les aliments riches en fer avec de la vitamine C pour une meilleure absorption!"
                    AppLanguage.ARABIC -> "أطعمة غنية بالحديد لطاقة أفضل ⚡\n• السبانخ (مع الليمون لتحسين الامتصاص)\n• التمر من توزر/قبلي\n• العدس والحمص\n• اللحم الأحمر (مرتين في الأسبوع كحد أقصى)\n• البقدونس — أضفه لكل سلاطة\nنصيحة: اقرن دائماً الأطعمة الغنية بالحديد مع فيتامين C لامتصاص أفضل!"
                    AppLanguage.TUNISIAN -> "Makla ghania bel hadid lel t9a ⚡\n• Spinach (m3a citron lel absorption)\n• Tmar men Tozeur/Kebili\n• 3ades w homs\n• L7em a7mar (2 fois pal semaine max)\n• Ma3dnouss — zideh fi kol salade\nConseil: Dima 9ren el makla bel hadid m3a vitamine C lel absorption a7sen!"
                }
                else -> when (lang) {
                    AppLanguage.ENGLISH -> "For a balanced diet, I recommend focusing on local Tunisian seasonal produce 🌿\n• Vegetables: tomatoes (Nabeul), carrots, spinach, artichokes\n• Fruits: citrus (Nabeul), dates (Tozeur), pomegranates\n• Proteins: chickpeas, lentils, eggs, fish\n• Fats: olive oil from Sfax\nWhat specific meal or food are you curious about?"
                    AppLanguage.FRENCH -> "Pour une alimentation équilibrée, concentrez-vous sur les produits locaux tunisiens de saison 🌿\n• Légumes: tomates (Nabeul), carottes, épinards, artichauts\n• Fruits: agrumes (Nabeul), dattes (Tozeur), grenades\n• Protéines: pois chiches, lentilles, œufs, poisson\n• Graisses: huile d'olive de Sfax\nQuel repas ou aliment spécifique vous intéresse?"
                    AppLanguage.ARABIC -> "لاتباع نظام غذائي متوازن، ركز على المنتجات التونسية المحلية الموسمية 🌿\n• خضروات: طماطم (نابل)، جزر، سبانخ، خرشوف\n• فواكه: حمضيات (نابل)، تمر (توزر)، رمان\n• بروتينات: حمص، عدس، بيض، سمك\n• دهون: زيت زيتون من صفاقس\nما الوجبة أو الطعام المحدد الذي تريد معرفته؟"
                    AppLanguage.TUNISIAN -> "Lel makla mwezna, rakez 3la les produits locaux tunisiens de saison 🌿\n• Khodhra: tmatem (Nabeul), jzar, spinach, 9ornabeet\n• Fakha: citrus (Nabeul), tmar (Tozeur), remmen\n• Proteines: homs, 3ades, 3adhret, hout\n• Gras: zitouna men Sfax\nChneya bel zat tħeb ta3ref 3lih?"
                }
            }
        }
        "HEALTH" -> {
            val isCardiac = lower.contains("heart") || lower.contains("cardiac") || lower.contains("cœur") || lower.contains("قلب")
            val isDiabetes = lower.contains("diabet") || lower.contains("sugar") || lower.contains("sucre") || lower.contains("سكري")
            val isHypertension = lower.contains("hypertension") || lower.contains("blood pressure") || lower.contains("pression") || lower.contains("ضغط")
            val isObesity = lower.contains("obesi") || lower.contains("weight") || lower.contains("poids") || lower.contains("وزن") || lower.contains("slim") || lower.contains("lose")

            when {
                isDiabetes -> when (lang) {
                    AppLanguage.ENGLISH -> "Diabetes nutrition tips 🩺\n• Choose low glycemic foods: oats, legumes, vegetables\n• Avoid: white bread, white rice, sugary drinks, sweets\n• Eat dates in moderation (2-3 max at a time)\n• Best local choices: artichokes, spinach, chickpeas, lentils\n• Eat 5 small meals instead of 3 large ones"
                    AppLanguage.FRENCH -> "Conseils nutrition pour le diabète 🩺\n• Choisissez des aliments à faible indice glycémique\n• Évitez: pain blanc, riz blanc, boissons sucrées\n• Dattes avec modération (2-3 max à la fois)\n• Meilleurs choix locaux: artichauts, épinards, pois chiches\n• Faites 5 petits repas au lieu de 3 grands"
                    AppLanguage.ARABIC -> "نصائح تغذية لمرضى السكري 🩺\n• اختر أطعمة منخفضة السكر: الشوفان، البقوليات، الخضروات\n• تجنب: الخبز الأبيض، الأرز الأبيض، المشروبات السكرية\n• التمر باعتدال (2-3 حبات كحد أقصى)\n• أفضل الخيارات المحلية: خرشوف، سبانخ، حمص، عدس\n• تناول 5 وجبات صغيرة بدلاً من 3 كبيرة"
                    AppLanguage.TUNISIAN -> "Conseils nutrition lil diabétique 🩺\n• Ikhtaar makla b9imal glycémique: avoine, b9oul, khodhra\n• Tbei3: khoubz abyedh, roz abyedh, boissons sucrées\n• Tmar b modération (2-3 max)\n• A7sen ikhtiyarat mahalia: 9ornabeet, spinach, homs, 3ades\n• Akol 5 wejbet s'ghiyer 3iwedh 3 kbara"
                }
                isHypertension -> when (lang) {
                    AppLanguage.ENGLISH -> "Hypertension nutrition tips 🩺\n• Reduce salt drastically — use herbs instead\n• DASH diet: fruits, vegetables, whole grains, low-fat dairy\n• Best local choices: spinach, tomatoes (Nabeul), artichokes, bananas\n• Avoid: processed food, canned food, fast food\n• Drink 2L of water daily"
                    AppLanguage.FRENCH -> "Conseils nutrition pour l'hypertension 🩺\n• Réduisez drastiquement le sel — utilisez des herbes\n• Régime DASH: fruits, légumes, céréales complètes\n• Meilleurs choix locaux: épinards, tomates (Nabeul), artichauts\n• Évitez: plats préparés, conserves, fast food\n• Buvez 2L d'eau par jour"
                    AppLanguage.ARABIC -> "نصائح تغذية لارتفاع ضغط الدم 🩺\n• قلل الملح بشكل كبير — استخدم الأعشاب بدلاً منه\n• نظام DASH: فواكه وخضروات وحبوب كاملة\n• أفضل الخيارات المحلية: سبانخ، طماطم (نابل)، خرشوف\n• تجنب: الأطعمة المعالجة، المعلبات، الوجبات السريعة\n• اشرب 2 لتر ماء يومياً"
                    AppLanguage.TUNISIAN -> "Conseils nutrition lil ضغط 🩺\n• Na9es mel meleh barsha — iste3mel a3shab 3iwedha\n• DASH diet: fakha, khodhra, céréales complètes\n• A7sen ikhtiyarat: spinach, tmatem (Nabeul), 9ornabeet\n• Tbei3: plats préparés, conserves, fast food\n• Chreb 2 litres ma f nhar"
                }
                isObesity -> when (lang) {
                    AppLanguage.ENGLISH -> "Healthy weight management tips 🩺\n• High fiber low calorie foods: artichokes, carrots, cucumbers, lettuce\n• Local fruits: cactus pear (very filling, low calorie)\n• Avoid: fried food, white bread, sugary drinks\n• Eat slowly and stop before feeling full\n• Walk 30 minutes daily minimum"
                    AppLanguage.FRENCH -> "Conseils gestion du poids sain 🩺\n• Aliments riches en fibres faibles en calories: artichauts, carottes, concombres\n• Fruits locaux: figue de barbarie (très rassasiante, peu calorique)\n• Évitez: friture, pain blanc, boissons sucrées\n• Mangez lentement et arrêtez avant d'être rassasié\n• Marchez 30 minutes par jour minimum"
                    AppLanguage.ARABIC -> "نصائح إدارة الوزن الصحي 🩺\n• أطعمة غنية بالألياف وقليلة السعرات: خرشوف، جزر، خيار، خس\n• فواكه محلية: الصبار (مشبع جداً، قليل السعرات)\n• تجنب: الأطعمة المقلية، الخبز الأبيض، المشروبات السكرية\n• كُل ببطء وقف قبل الشعور بالشبع\n• امشِ 30 دقيقة يومياً على الأقل"
                    AppLanguage.TUNISIAN -> "Conseils wazn sahi 🩺\n• Makla ghania bel fibres w 9lil calories: 9ornabeet, jzar, 5yar, 5ass\n• Fakha mahalia: hendiya (tkhamem barsha, 9lil calories)\n• Tbei3: makla mchawiya, khoubz abyedh, boissons sucrées\n• Akol bchwaya w wa9ef 9bal ma teshba3\n• Imshi 30 da9i9a f nhar au minimum"
                }
                isCardiac -> when (lang) {
                    AppLanguage.ENGLISH -> "Heart health nutrition tips 🩺\n• Mediterranean diet is your best friend\n• Olive oil from Sfax — use instead of butter\n• Eat fatty fish twice a week (omega-3)\n• Walnuts, almonds, legumes\n• Reduce red meat, avoid processed meats\n• Tomatoes, garlic, leafy greens daily"
                    AppLanguage.FRENCH -> "Conseils nutrition pour la santé cardiaque 🩺\n• Le régime méditerranéen est votre meilleur allié\n• Huile d'olive de Sfax — utilisez à la place du beurre\n• Mangez du poisson gras 2x par semaine (oméga-3)\n• Noix, amandes, légumineuses\n• Réduisez la viande rouge, évitez les charcuteries\n• Tomates, ail, légumes feuillus quotidiennement"
                    AppLanguage.ARABIC -> "نصائح تغذية لصحة القلب 🩺\n• النظام الغذائي المتوسطي هو أفضل صديق لك\n• زيت زيتون صفاقس — استخدمه بدلاً من الزبدة\n• تناول السمك الدهني مرتين في الأسبوع (أوميغا-3)\n• الجوز واللوز والبقوليات\n• قلل اللحم الأحمر وتجنب اللحوم المعالجة\n• طماطم وثوم وخضروات ورقية يومياً"
                    AppLanguage.TUNISIAN -> "Conseils nutrition lil 9alb 🩺\n• Mediterranean diet a7sen 7aja lak\n• Zitouna men Sfax — iste3melha 3iwedh zbedha\n• Akol hout greasy 2x fel jom3a (omega-3)\n• Joz, lawz, b9oul\n• Na9es l7em a7mar, tbei3 charcuteries\n• Tmatem, thoum, khodhra wra9iya kol nhar"
                }
                else -> when (lang) {
                    AppLanguage.ENGLISH -> "For health-related nutrition, food choices make a big difference 🩺\nCould you be more specific about your condition? I can give tailored advice for diabetes, hypertension, heart health, weight management, or anemia.\n\n⚠️ Always consult your doctor for medical diagnosis and treatment."
                    AppLanguage.FRENCH -> "Pour la nutrition liée à la santé, les choix alimentaires font une grande différence 🩺\nPouvez-vous préciser votre condition? Je peux donner des conseils pour le diabète, l'hypertension, la santé cardiaque, la gestion du poids ou l'anémie.\n\n⚠️ Consultez toujours votre médecin pour le diagnostic et le traitement."
                    AppLanguage.ARABIC -> "للتغذية المرتبطة بالصحة، الاختيارات الغذائية تصنع فارقاً كبيراً 🩺\nهل يمكنك تحديد حالتك؟ يمكنني تقديم نصائح للسكري وارتفاع الضغط وصحة القلب وإدارة الوزن أو الأنيميا.\n\n⚠️ استشر طبيبك دائماً للتشخيص والعلاج."
                    AppLanguage.TUNISIAN -> "Lel nutrition marbout bel saha, l'ikhtiyarat el ghidhaiya ta3mel farq kbir 🩺\nTa9der tzid ta7ded condition mte3ek? Njem na3tik conseils lel diabète, ضغط, 9alb, wazn walla anémie.\n\n⚠️ Dima istasher tbibek lel diagnostic w traitement."
                }
            }
        }
        "PRODUCT" -> when (lang) {
            AppLanguage.ENGLISH -> "Find the best local Tunisian products 🛒\n• Dates → Tozeur & Kebili (best quality)\n• Olive oil → Sfax (world-class)\n• Citrus (oranges, lemons) → Nabeul\n• Tomatoes → Nabeul & Sousse\n• Almonds → Sfax & Gafsa\n• Artichokes → Nabeul & Bizerte\n• Figs → Beja & Zaghouan\n\nCheck the Products tab to find certified organic farmers near you!"
            AppLanguage.FRENCH -> "Trouvez les meilleurs produits locaux tunisiens 🛒\n• Dattes → Tozeur & Kebili (meilleure qualité)\n• Huile d'olive → Sfax (classe mondiale)\n• Agrumes (oranges, citrons) → Nabeul\n• Tomates → Nabeul & Sousse\n• Amandes → Sfax & Gafsa\n• Artichauts → Nabeul & Bizerte\n• Figues → Béja & Zaghouan\n\nConsultez l'onglet Produits pour trouver des agriculteurs bio certifiés près de chez vous!"
            AppLanguage.ARABIC -> "اعثر على أفضل المنتجات التونسية المحلية 🛒\n• التمر → توزر وقبلي (أفضل جودة)\n• زيت الزيتون → صفاقس (عالمي المستوى)\n• الحمضيات → نابل\n• الطماطم → نابل وسوسة\n• اللوز → صفاقس وقفصة\n• الخرشوف → نابل وبنزرت\n• التين → باجة وزغوان\n\nتحقق من تبويب المنتجات للعثور على مزارعين عضويين معتمدين بالقرب منك!"
            AppLanguage.TUNISIAN -> "Lqa a7sen produits locaux tunisien 🛒\n• Tmar → Tozeur w Kebili (a7sen 9awda)\n• Zitouna → Sfax (mondial)\n• Citrus (bortokal, citron) → Nabeul\n• Tmatem → Nabeul w Sousse\n• Lawz → Sfax w Gafsa\n• 9ornabeet → Nabeul w Bizerte\n• Kern → Beja w Zaghouan\n\nShouuf tab Produits bech tlqa mezare3 bio معتمد 9ribin minek!"
        }
        else -> when (lang) {
            AppLanguage.ENGLISH -> "I'm NutriGuide 🌿 I specialize in nutrition and healthy eating. I can help you with meal ideas, diet advice for specific conditions, and finding local Tunisian products. What would you like to know?"
            AppLanguage.FRENCH -> "Je suis NutriGuide 🌿 Je me spécialise en nutrition et alimentation saine. Je peux vous aider avec des idées de repas, des conseils diététiques et des produits locaux tunisiens. Que souhaitez-vous savoir?"
            AppLanguage.ARABIC -> "أنا NutriGuide 🌿 أتخصص في التغذية والأكل الصحي. يمكنني مساعدتك بأفكار وجبات ونصائح غذائية ومنتجات تونسية محلية. ماذا تريد أن تعرف؟"
            AppLanguage.TUNISIAN -> "Ana NutriGuide 🌿 Nkhayes fel nutrition w l'akl sahi. Njem nestarak b ideas makla, conseils diét, w produits locaux tunisien. Chneya tħeb ta3ref?"
        }
    }
}

private fun typingText(lang: AppLanguage): String = when (lang) {
    AppLanguage.ENGLISH -> "NutriGuide is thinking... 💭"
    AppLanguage.FRENCH -> "NutriGuide réfléchit... 💭"
    AppLanguage.ARABIC -> "NutriGuide يفكر... 💭"
    AppLanguage.TUNISIAN -> "NutriGuide ykhamem... 💭"
}

private fun emptyInputToast(lang: AppLanguage): String = when (lang) {
    AppLanguage.ENGLISH -> "Please type your question"
    AppLanguage.FRENCH -> "Veuillez saisir votre question"
    AppLanguage.ARABIC -> "يرجى كتابة سؤالك"
    AppLanguage.TUNISIAN -> "Brabi ekteb su2alek"
}

class NutriGuideScreen : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val lang = LocalAppLanguage.current
        val isRtl = lang == AppLanguage.ARABIC
        val navigator = LocalNavigator.currentOrThrow
        val auth = remember { FirebaseAuthRepository() }
        val user = auth.currentUser()
        val profileKey = user?.profileType?.takeIf { it.isNotBlank() } ?: "NORMAL"

        var messageText by remember { mutableStateOf("") }
        val scope = rememberCoroutineScope()
        val snackbarHostState = remember { SnackbarHostState() }
        val listState = rememberLazyListState()

        val chatMessages = remember {
            mutableStateListOf(
                NutriMessage(
                    text = "Hello! I'm NutriGuide 🌿 Ask me anything about nutrition, diet, or local Tunisian products.",
                    isFromBot = true,
                    hasQuickReplies = true,
                ),
            )
        }
        val recentTopics = remember { mutableStateListOf<String>() }

        fun handleSend(text: String) {
            val trimmed = text.trim()
            val lang = if (trimmed.isNotEmpty()) detectLanguage(trimmed) else appLanguage
            if (trimmed.length < 2) {
                scope.launch { snackbarHostState.showSnackbar(emptyInputToast(lang)) }
                return
            }
            chatMessages.add(NutriMessage(trimmed, isFromBot = false))
            messageText = ""

            val typing = NutriMessage(typingText(lang), isFromBot = true, isTyping = true)
            chatMessages.add(typing)

            val topic = classifyTopic(trimmed)
            recentTopics.add(topic)
            while (recentTopics.size > 3) recentTopics.removeAt(0)

            scope.launch {
                delay(800)
                val idx = chatMessages.indexOf(typing)
                if (idx >= 0) chatMessages.removeAt(idx)
                val response = buildResponse(trimmed, profileKey, lang, recentTopics.toList())
                chatMessages.add(NutriMessage(response, isFromBot = true))
            }
        }

        LaunchedEffect(chatMessages.size) {
            if (chatMessages.isNotEmpty()) {
                listState.animateScrollToItem(chatMessages.size - 1)
            }
        }

        CompositionLocalProvider(LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
        Scaffold(
            topBar = {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onTertiary,
                            )
                        }
                    },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.2f))
                                    .border(1.dp, MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.3f), CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Default.Hub,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    "NutriGuide AI",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiary,
                                )
                                Text(
                                    "Powered by HealthKey",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.7f),
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                    ),
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                NutriInputBar(
                    value = messageText,
                    onValueChange = { messageText = it },
                    onSend = { handleSend(messageText) },
                )
            },
        ) { paddingValues ->
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp),
            ) {
                items(chatMessages) { message ->
                    NutriBubble(message, onQuickReply = { handleSend(it) })
                }
            }
        }
        }
    }

    @Composable
    private fun NutriBubble(message: NutriMessage, onQuickReply: (String) -> Unit) {
        val bubbleColor = if (message.isFromBot) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.tertiary
        val textColor = if (message.isFromBot) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onTertiary
        val shape = if (message.isFromBot) {
            RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 2.dp, bottomEnd = 16.dp)
        } else {
            RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 2.dp)
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = if (message.isFromBot) Alignment.Start else Alignment.End,
        ) {
            Surface(
                color = bubbleColor,
                shape = shape,
                modifier = Modifier.widthIn(max = 300.dp),
            ) {
                Text(
                    text = message.text,
                    color = textColor,
                    fontSize = 15.sp,
                    fontWeight = if (message.isTyping) FontWeight.Normal else FontWeight.Normal,
                    modifier = Modifier.padding(12.dp),
                )
            }

            if (message.isFromBot && message.hasQuickReplies) {
                Spacer(modifier = Modifier.height(8.dp))
                val lang = LocalAppLanguage.current
                val breakfastReply = if (lang == AppLanguage.ARABIC) "ماذا آكل للفطور؟ 🌅"
                    else if (lang == AppLanguage.FRENCH) "Que manger au petit-déjeuner? 🌅"
                    else if (lang == AppLanguage.TUNISIAN) "Chneya nakol fel sbah? 🌅"
                    else "What to eat for breakfast? 🌅"
                val proteinReply = if (lang == AppLanguage.ARABIC) "أفضل مصادر البروتين 💪"
                    else if (lang == AppLanguage.FRENCH) "Meilleures sources de protéines 💪"
                    else if (lang == AppLanguage.TUNISIAN) "A7sen sources proteines 💪"
                    else "Best protein sources 💪"
                val snackReply = if (lang == AppLanguage.ARABIC) "أفكار وجبات خفيفة صحية 🥜"
                    else if (lang == AppLanguage.FRENCH) "Idées de collations saines 🥜"
                    else if (lang == AppLanguage.TUNISIAN) "Snacks sahia 🥜"
                    else "Healthy snack ideas 🥜"
                val productsReply = if (lang == AppLanguage.ARABIC) "ابحث عن منتجات محلية 🛒"
                    else if (lang == AppLanguage.FRENCH) "Trouver des produits locaux 🛒"
                    else if (lang == AppLanguage.TUNISIAN) "Lqa produits locaux 🛒"
                    else "Find local products 🛒"
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val replies = listOf(
                        breakfastReply,
                        proteinReply,
                        "Iron-rich foods ⚡",
                        snackReply,
                        productsReply,
                    )
                    items(replies) { reply ->
                        SuggestionChip(
                            onClick = { onQuickReply(reply) },
                            label = { Text(reply, fontSize = 12.sp) },
                            shape = RoundedCornerShape(16.dp),
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                labelColor = MaterialTheme.colorScheme.tertiary,
                            ),
                            border = SuggestionChipDefaults.suggestionChipBorder(
                                borderColor = MaterialTheme.colorScheme.tertiary,
                                enabled = true,
                            ),
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun NutriInputBar(value: String, onValueChange: (String) -> Unit, onSend: () -> Unit) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .navigationBarsPadding()
                    .imePadding(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    placeholder = { Text("Ask NutriGuide...", fontSize = 14.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.outline,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    ),
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = onSend,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.tertiary),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = MaterialTheme.colorScheme.onTertiary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}
