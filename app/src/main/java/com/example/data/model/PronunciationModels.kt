package com.example.data.model

enum class PhoneticCategory(
    val displayName: String,
    val shortLabel: String,
    val subtitle: String,
    val defaultGuide: ArticulationGuideId
) {
    HF_INITIALS(
        displayName = "h/f 声母专项",
        shortLabel = "h/f 专项",
        subtitle = "攻克舌根擦音 h 与唇齿擦音 f 混淆",
        defaultGuide = ArticulationGuideId.H_VS_F
    ),
    RETROFLEX_NASAL(
        displayName = "平翘舌与鼻边音",
        shortLabel = "平翘·鼻边",
        subtitle = "分辨 z/zh、c/ch、s/sh、n/l 与前后鼻音",
        defaultGuide = ArticulationGuideId.Z_VS_ZH
    ),
    TONES_TWISTERS(
        displayName = "四声与绕口令",
        shortLabel = "声调·绕口令",
        subtitle = "校准五度调值拐点与连续语流清晰度",
        defaultGuide = ArticulationGuideId.FOUR_TONES
    ),
    CUSTOM(
        displayName = "自定义词句",
        shortLabel = "自定义",
        subtitle = "自由输入任意词句，注音并随时跟读测评",
        defaultGuide = ArticulationGuideId.H_VS_F
    )
}

enum class ArticulationGuideId(
    val title: String,
    val targetSymbol: String,
    val confusedSymbol: String,
    val targetTitle: String,
    val confusedTitle: String,
    val targetMouthCues: List<String>,
    val confusedMouthCues: List<String>,
    val mnemonic: String,
    val quickDrillPairs: List<Pair<String, String>>
) {
    H_VS_F(
        title = "h 与 f 声母对比",
        targetSymbol = "h",
        confusedSymbol = "f",
        targetTitle = "h · 舌根软腭清擦音（不咬唇）",
        confusedTitle = "f · 唇齿清擦音（上齿触下唇）",
        targetMouthCues = listOf(
            "双唇自然微张，上齿绝不接触下唇",
            "舌根向软腭后部隆起，留出窄缝送出轻柔气流",
            "发「喝、湖、花」前先做轻轻哈气动作，感受喉咙前上方暖流"
        ),
        confusedMouthCues = listOf(
            "上排门牙轻触下唇内缘，形成明显唇齿窄缝",
            "气流从唇齿间挤出产生清晰摩擦声",
            "发「福、发、飞」时下唇微向内收，舌根保持平放放松"
        ),
        mnemonic = "发 h 像哈气，唇开不咬齿；发 f 轻咬唇，气流过齿缝。",
        quickDrillPairs = listOf(
            "湖泊 hú" to "福气 fú",
            "花朵 huā" to "发动 fā",
            "红旗 hóng" to "风景 fēng",
            "灰暗 huī" to "飞翔 fēi"
        )
    ),
    Z_VS_ZH(
        title = "平舌 z/c/s 与翘舌 zh/ch/sh",
        targetSymbol = "zh",
        confusedSymbol = "z",
        targetTitle = "zh/ch/sh · 舌尖后翘舌音",
        confusedTitle = "z/c/s · 舌尖前平舌音",
        targetMouthCues = listOf(
            "舌尖向上翘起，轻抵或靠近硬腭前部（上齿龈后方）",
            "舌身略微后缩，口腔空间更饱满厚重",
            "发「知、春、山」时舌尖绝不顶住门牙背面"
        ),
        confusedMouthCues = listOf(
            "舌尖平伸，轻抵上齿背或下齿背，舌面放平",
            "气流从舌尖与齿背之间的窄缝直射而出，音色清脆",
            "发「资、村、散」时避免卷舌，保持唇形自然展开"
        ),
        mnemonic = "平舌抵齿背，清脆向前推；翘舌卷硬腭，浑厚留余韵。",
        quickDrillPairs = listOf(
            "知道 zhī" to "资助 zī",
            "春风 chūn" to "村落 cūn",
            "山水 shān" to "散步 sǎn"
        )
    ),
    N_VS_L(
        title = "鼻音 n 与边音 l 对比",
        targetSymbol = "n",
        confusedSymbol = "l",
        targetTitle = "n · 舌尖中浊鼻音",
        confusedTitle = "l · 舌尖中浊边音",
        targetMouthCues = listOf(
            "舌尖顶住上齿龈，口腔通道完全封闭",
            "软腭下降，打开鼻腔通道，发声时轻按鼻翼有明显震动",
            "先哼出轻微「嗯」的鼻腔共鸣，再顺势打开韵母"
        ),
        confusedMouthCues = listOf(
            "舌尖轻顶上齿龈，但舌头两侧自然放松下垂",
            "软腭抬起封闭鼻腔，气流从舌头两边流出，鼻翼无震动",
            "发「蓝、柳、榴」时舌尖弹动利落清亮"
        ),
        mnemonic = "发 n 鼻翼震，气流走鼻梁；发 l 舌边通，弹舌脆又亮。",
        quickDrillPairs = listOf(
            "牛奶 niú" to "榴莲 liú",
            "南宁 nán" to "蓝领 lán",
            "恼怒 nǎo" to "老路 lǎo"
        )
    ),
    IN_VS_ING(
        title = "前鼻音 in/en 与后鼻音 ing/eng",
        targetSymbol = "ing",
        confusedSymbol = "in",
        targetTitle = "ing/eng · 后鼻韵尾 (-ng)",
        confusedTitle = "in/en · 前鼻韵尾 (-n)",
        targetMouthCues = listOf(
            "收尾时舌根抬起抵住软腭，舌尖自然放低离开上齿龈",
            "口型略微张开，鼻腔共鸣靠后且浑厚悠长",
            "发「清、明、成」尾音保持后腔共鸣不前移"
        ),
        confusedMouthCues = listOf(
            "收尾时舌尖向上轻抵上齿龈，舌面靠前",
            "口腔开度较小，鼻音短促轻巧靠前",
            "发「亲、民、真」尾音舌尖明确触碰上齿龈"
        ),
        mnemonic = "前鼻舌尖顶齿龈，收音靠前轻又紧；后鼻舌根贴软腭，共鸣靠后宽且深。",
        quickDrillPairs = listOf(
            "人民 mín" to "任命 mìng",
            "真诚 zhēn" to "侦查 zhēng",
            "林荫 yīn" to "清风 qīng"
        )
    ),
    FOUR_TONES(
        title = "普通话四声五度调值",
        targetSymbol = "55→51",
        confusedSymbol = "214",
        targetTitle = "四声完整调域（阴平·阳平·上声·去声）",
        confusedTitle = "常见调值难点：上声 214 与去声 51",
        targetMouthCues = listOf(
            "一声阴平 (55)：高平起调不下滑，气息稳如平川",
            "二声阳平 (35)：由中音干脆上扬至高音，不拖泥带水",
            "三声上声 (214)：先降到底再上扬，句中常读半上 (21)",
            "四声去声 (51)：从最高点果断直降到底，短促有力"
        ),
        confusedMouthCues = listOf(
            "三声易误读为二声：注意起点要低，先沉下去再抬起",
            "四声易降得不够低：起音要敢于抬高，落音果断收束",
            "绕口令连读时放慢 0.7x 速度，先保声调轮廓再提语速"
        ),
        mnemonic = "一声高平，二声上扬，三声拐弯，四声全降。",
        quickDrillPairs = listOf(
            "妈 mā (55)" to "麻 má (35)",
            "马 mǎ (214)" to "骂 mà (51)"
        )
    )
}

data class PracticeItem(
    val id: String,
    val text: String,
    val pinyin: String,
    val category: PhoneticCategory,
    val subGroup: String = "基础训练",
    val focusPhoneme: String,
    val contrastPair: String,
    val difficulty: Int,
    val tip: String,
    val articulationGuideId: ArticulationGuideId,
    val highlightIndices: List<Int> = emptyList(),
    val isCustom: Boolean = false
)

enum class DiagnosticStatus {
    ACCURATE,
    NEEDS_WORK,
    MISPRONOUNCED
}

data class CharDiagnostic(
    val charText: String,
    val targetPinyin: String,
    val heardPinyin: String,
    val status: DiagnosticStatus,
    val advice: String
)

data class PronunciationEvaluation(
    val overallScore: Int,
    val initialScore: Int,
    val finalScore: Int,
    val toneScore: Int,
    val fluencyScore: Int = 82,
    val sealTitle: String,
    val summaryFeedback: String,
    val articulationTip: String,
    val correctionSteps: List<String> = emptyList(),
    val charDiagnostics: List<CharDiagnostic>,
    val suggestedForMistakeBook: Boolean,
    val isSampleMode: Boolean = true
)

data class CustomPhraseAnnotation(
    val text: String,
    val pinyin: String,
    val focusTag: String,
    val tip: String,
    val articulationGuideId: ArticulationGuideId,
    val highlightIndices: List<Int>,
    val isSampleMode: Boolean = true
)
