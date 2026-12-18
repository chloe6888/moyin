package com.example.data.ai

import com.example.data.model.ArticulationGuideId
import com.example.data.model.CharDiagnostic
import com.example.data.model.CustomPhraseAnnotation
import com.example.data.model.DiagnosticStatus
import com.example.data.model.PhoneticCategory
import com.example.data.model.PracticeItem
import com.example.data.model.PronunciationEvaluation
import kotlinx.coroutines.delay
import kotlin.math.abs

/**
 * Single AI gateway interface for pronunciation diagnosis and custom-phrase annotation.
 * Currently backed by [SamplePronunciationAiRepository] because Firebase AI Logic is not enabled.
 * Enabling Firebase allows plugging in a live Gemini multimodal implementation behind this interface.
 */
interface PronunciationAiRepository {
    suspend fun evaluatePronunciation(
        item: PracticeItem,
        audioBytes: ByteArray,
        durationMs: Long,
        peakAmplitude: Int
    ): PronunciationEvaluation

    suspend fun annotateCustomPhrase(rawText: String): CustomPhraseAnnotation
}

class SamplePronunciationAiRepository : PronunciationAiRepository {

    override suspend fun evaluatePronunciation(
        item: PracticeItem,
        audioBytes: ByteArray,
        durationMs: Long,
        peakAmplitude: Int
    ): PronunciationEvaluation {
        delay(600L)

        val chineseChars = item.text.filter { isChineseChar(it) }
        val pinyinTokens = item.pinyin
            .replace(",", " ")
            .replace("，", " ")
            .replace("·", " ")
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }

        val durationBonus = when {
            durationMs < 900L -> -6
            durationMs in 900L..9000L -> 4
            else -> 0
        }
        val ampBonus = if (peakAmplitude > 2200) 4 else -4
        val seed = abs(item.text.hashCode() + audioBytes.size) % 11

        val baseScore = (79 + durationBonus + ampBonus + (seed % 9)).coerceIn(66, 94)
        val initialScore = (baseScore - if (item.category == PhoneticCategory.HF_INITIALS) 5 else 2).coerceIn(60, 96)
        val finalScore = (baseScore + 3).coerceIn(65, 97)
        val toneScore = (baseScore - if (item.category == PhoneticCategory.TONES_TWISTERS) 4 else 1).coerceIn(62, 96)
        val expectedDurationMs = (chineseChars.length.coerceAtLeast(4) * 340L).coerceIn(1400L, 9500L)
        val pacingRatio = durationMs.toFloat() / expectedDurationMs.toFloat()
        val pacingDelta = when {
            pacingRatio in 0.65f..1.45f -> 4
            pacingRatio in 0.45f..1.85f -> -1
            else -> -6
        }
        val fluencyScore = (baseScore + pacingDelta).coerceIn(62, 96)
        val overallScore = (
            initialScore * 0.34f +
                finalScore * 0.22f +
                toneScore * 0.24f +
                fluencyScore * 0.20f
            ).toInt().coerceIn(62, 95)

        val diagnostics = chineseChars.mapIndexed { idx, ch ->
            val targetPy = pinyinTokens.getOrElse(idx) { lookupSamplePinyin(ch) }
            val isFocusH = targetPy.startsWith("h", ignoreCase = true)
            val isFocusF = targetPy.startsWith("f", ignoreCase = true)
            val isFocusRetro = targetPy.startsWith("zh", ignoreCase = true) ||
                targetPy.startsWith("ch", ignoreCase = true) ||
                targetPy.startsWith("sh", ignoreCase = true)
            val isFocusN = targetPy.startsWith("n", ignoreCase = true)
            val isFocusL = targetPy.startsWith("l", ignoreCase = true)
            val isBackNasal = targetPy.endsWith("ng", ignoreCase = true)

            when {
                isFocusH && overallScore < 88 && (idx == 0 || idx % 3 == 0) -> {
                    val confusedPy = "f" + targetPy.drop(1)
                    CharDiagnostic(
                        charText = ch.toString(),
                        targetPinyin = targetPy,
                        heardPinyin = confusedPy,
                        status = DiagnosticStatus.MISPRONOUNCED,
                        advice = "【示例诊断】「$ch」声母为舌根擦音 h，注意上齿不要触碰下唇，先对掌心轻轻哈气再顺势引出韵母。"
                    )
                }
                isFocusF && overallScore < 85 && idx % 4 == 1 -> {
                    CharDiagnostic(
                        charText = ch.toString(),
                        targetPinyin = targetPy,
                        heardPinyin = "h" + targetPy.drop(1),
                        status = DiagnosticStatus.NEEDS_WORK,
                        advice = "【示例诊断】「$ch」唇齿摩擦略弱，读音前让上排门牙轻触下唇内缘，送气更集中清晰。"
                    )
                }
                isFocusRetro && item.articulationGuideId == ArticulationGuideId.Z_VS_ZH && idx % 3 == 0 && overallScore < 88 -> {
                    CharDiagnostic(
                        charText = ch.toString(),
                        targetPinyin = targetPy,
                        heardPinyin = targetPy.replaceFirst("h", ""),
                        status = DiagnosticStatus.MISPRONOUNCED,
                        advice = "【示例诊断】「$ch」翘舌幅度略浅，舌尖再向硬腭前部轻卷收拢，避免读成平舌音。"
                    )
                }
                isFocusN && item.articulationGuideId == ArticulationGuideId.N_VS_L && idx % 3 == 0 && overallScore < 88 -> {
                    CharDiagnostic(
                        charText = ch.toString(),
                        targetPinyin = targetPy,
                        heardPinyin = "l" + targetPy.drop(1),
                        status = DiagnosticStatus.NEEDS_WORK,
                        advice = "【示例诊断】「$ch」鼻音共鸣偏弱，发声前轻触鼻翼确认有微微震动感。"
                    )
                }
                isFocusL && item.articulationGuideId == ArticulationGuideId.N_VS_L && idx % 4 == 1 && overallScore < 85 -> {
                    CharDiagnostic(
                        charText = ch.toString(),
                        targetPinyin = targetPy,
                        heardPinyin = "n" + targetPy.drop(1),
                        status = DiagnosticStatus.NEEDS_WORK,
                        advice = "【示例诊断】「$ch」略带鼻音，发边音 l 时抬起软腭封闭鼻腔、气流从舌两侧自然流出。"
                    )
                }
                isBackNasal && item.articulationGuideId == ArticulationGuideId.IN_VS_ING && idx % 3 == 0 && overallScore < 88 -> {
                    CharDiagnostic(
                        charText = ch.toString(),
                        targetPinyin = targetPy,
                        heardPinyin = targetPy.dropLast(1),
                        status = DiagnosticStatus.NEEDS_WORK,
                        advice = "【示例诊断】「$ch」后鼻韵尾收音偏前，归音时放平舌尖、舌根后抬贴向软腭。"
                    )
                }
                else -> {
                    CharDiagnostic(
                        charText = ch.toString(),
                        targetPinyin = targetPy,
                        heardPinyin = targetPy,
                        status = DiagnosticStatus.ACCURATE,
                        advice = "【示例诊断】字头清晰，声韵调衔接自然平稳。"
                    )
                }
            }
        }

        val sealTitle = when {
            overallScore >= 90 -> "字正腔圆"
            overallScore >= 80 -> "微瑕可塑"
            else -> "勤加摹习"
        }

        val (summary, steps) = when (item.articulationGuideId) {
            ArticulationGuideId.H_VS_F -> Pair(
                "【本地示例反馈】整体节奏稳健，重点聚焦 h 音节起音：双唇保持微张不触齿、舌根后抬轻擦送气，与 f 音节拉开清晰肌肉边界。",
                listOf(
                    "第一步：照镜子做轻哈气动作，确认上下唇分离、上门牙完全不碰下唇，连发 3 遍「hē · hú · huā」。",
                    "第二步：慢速交替朗读「湖 hú — 福 fú」，刻意感受发力点从喉后（h）瞬间跳到唇齿（f）。",
                    "第三步：开启 0.7x 慢速标准示范跟读两遍，再录一次原音回放对比差异。"
                )
            )
            ArticulationGuideId.Z_VS_ZH -> Pair(
                "【本地示例反馈】平翘舌辨析意识良好，遇到翘舌音字头可适当增加舌尖向硬腭前部上卷的保持感，避免语速加快时滑回平舌。",
                listOf(
                    "第一步：读平舌 z/c/s 时舌尖平抵齿背，读翘舌 zh/ch/sh 时舌尖后缩卷向硬腭。",
                    "第二步：把句中平翘舌相邻的词单独拆出慢读，确保每次转换舌位到位。"
                )
            )
            ArticulationGuideId.N_VS_L -> Pair(
                "【本地示例反馈】鼻边音整体清晰，可借助指尖轻按鼻翼来稳定区分 n 的鼻腔震动与 l 的舌侧清亮送气。",
                listOf(
                    "第一步：发 n 前先轻哼一声「嗯」，稳住鼻腔通道再顺势展开韵母。",
                    "第二步：发 l 时舌尖轻抵上齿龈后干脆弹开，感受气流从舌头两边流出。"
                )
            )
            ArticulationGuideId.IN_VS_ING -> Pair(
                "【本地示例反馈】前后鼻韵尾整体清楚，后鼻音 -ng 收尾时适当放大后口腔空间，让鼻腔共鸣更饱满。",
                listOf(
                    "第一步：发前鼻 -n 收尾时舌尖明确顶住上齿龈。",
                    "第二步：发后鼻 -ng 收尾时舌尖低放、舌根向软腭隆起，延长尾音 0.2 秒体会共鸣。"
                )
            )
            ArticulationGuideId.FOUR_TONES -> Pair(
                "【本地示例反馈】声调轮廓清晰，建议重点强化三声低拐与四声由高到低的完整落差，保持吐字归音利落。",
                listOf(
                    "第一步：手势辅助画五度调值线：一声平推、二声上挑、三声先落再扬、四声干脆下劈。",
                    "第二步：绕口令先按 0.7x 慢速守住声调与字头，准确后再逐步加速。"
                )
            )
        }

        return PronunciationEvaluation(
            overallScore = overallScore,
            initialScore = initialScore,
            finalScore = finalScore,
            toneScore = toneScore,
            fluencyScore = fluencyScore,
            sealTitle = sealTitle,
            summaryFeedback = summary,
            articulationTip = item.tip,
            correctionSteps = steps,
            charDiagnostics = diagnostics,
            suggestedForMistakeBook = overallScore < 86,
            isSampleMode = true
        )
    }

    override suspend fun annotateCustomPhrase(rawText: String): CustomPhraseAnnotation {
        delay(320L)
        val cleaned = rawText.trim()
        val chineseChars = cleaned.filter { isChineseChar(it) }
        val pinyinTokens = chineseChars.map { lookupSamplePinyin(it) }
        val joinedPinyin = pinyinTokens.joinToString(" ").ifBlank { "pǔ tōng huà liàn xí" }

        val hasHF = pinyinTokens.any { it.startsWith("h") || it.startsWith("f") }
        val hasNL = pinyinTokens.any { it.startsWith("n") || it.startsWith("l") }
        val hasRetro = pinyinTokens.any { it.startsWith("zh") || it.startsWith("ch") || it.startsWith("sh") }
        val hasNasalEnd = pinyinTokens.any { it.endsWith("ng") || it.endsWith("in") || it.endsWith("en") }

        val guide = when {
            hasHF -> ArticulationGuideId.H_VS_F
            hasRetro -> ArticulationGuideId.Z_VS_ZH
            hasNL -> ArticulationGuideId.N_VS_L
            hasNasalEnd -> ArticulationGuideId.IN_VS_ING
            else -> ArticulationGuideId.FOUR_TONES
        }

        val focusTag = when (guide) {
            ArticulationGuideId.H_VS_F -> "h / f 重点"
            ArticulationGuideId.Z_VS_ZH -> "平翘舌关注"
            ArticulationGuideId.N_VS_L -> "n / l 鼻边音"
            ArticulationGuideId.IN_VS_ING -> "前后鼻音"
            ArticulationGuideId.FOUR_TONES -> "四声语流"
        }

        val highlightIndices = cleaned.mapIndexedNotNull { idx, c ->
            val py = lookupSamplePinyin(c)
            val match = when (guide) {
                ArticulationGuideId.H_VS_F -> py.startsWith("h") || py.startsWith("f")
                ArticulationGuideId.Z_VS_ZH -> py.startsWith("zh") || py.startsWith("ch") || py.startsWith("sh") ||
                    py.startsWith("z") || py.startsWith("c") || py.startsWith("s")
                ArticulationGuideId.N_VS_L -> py.startsWith("n") || py.startsWith("l")
                ArticulationGuideId.IN_VS_ING -> py.endsWith("ng") || py.endsWith("in") || py.endsWith("en")
                ArticulationGuideId.FOUR_TONES -> false
            }
            if (match) idx else null
        }

        val tip = when (guide) {
            ArticulationGuideId.H_VS_F ->
                "【示例注音】检测到句中含 h/f 音节：发 h 时双唇离齿、舌根后抬哈气；发 f 时上齿轻触下唇送气。"
            ArticulationGuideId.Z_VS_ZH ->
                "【示例注音】注意平翘舌切换利落，先听一遍 0.7x 慢速标准示范再跟读。"
            ArticulationGuideId.N_VS_L ->
                "【示例注音】注意区分鼻音 n 的鼻腔共鸣与边音 l 的舌侧清亮送气。"
            ArticulationGuideId.IN_VS_ING ->
                "【示例注音】留心前鼻 -n（舌尖抵龈）与后鼻 -ng（舌根贴软腭）的归音差异。"
            ArticulationGuideId.FOUR_TONES ->
                "【示例注音】建议逐字饱满发出声调调值，特别留意三声与四声的音高落差。"
        }

        return CustomPhraseAnnotation(
            text = cleaned,
            pinyin = joinedPinyin,
            focusTag = focusTag,
            tip = tip,
            articulationGuideId = guide,
            highlightIndices = highlightIndices,
            isSampleMode = true
        )
    }

    private fun isChineseChar(c: Char): Boolean {
        return c in '\u4E00'..'\u9FFF'
    }

    private fun lookupSamplePinyin(ch: Char): String {
        return COMMON_PINYIN_MAP[ch] ?: "yīn"
    }

    companion object {
        private val COMMON_PINYIN_MAP: Map<Char, String> = mapOf(
            // h / f core vocabulary
            '湖' to "hú", '胡' to "hú", '花' to "huā", '红' to "hóng", '灰' to "huī",
            '和' to "hé", '河' to "hé", '喝' to "hē", '好' to "hǎo", '海' to "hǎi",
            '黑' to "hēi", '画' to "huà", '话' to "huà", '化' to "huà", '缓' to "huǎn",
            '欢' to "huān", '呼' to "hū", '凰' to "huáng", '黄' to "huáng", '回' to "huí",
            '会' to "huì", '火' to "huǒ", '活' to "huó", '禾' to "hé", '晃' to "huàng",
            '后' to "hòu", '很' to "hěn", '还' to "hái", '护' to "hù", '互' to "hù",
            '恢' to "huī", '耗' to "hào", '航' to "háng", '焕' to "huàn", '害' to "hài",
            '福' to "fú", '发' to "fā", '风' to "fēng", '飞' to "fēi", '放' to "fàng",
            '氟' to "fú", '拂' to "fú", '凤' to "fèng", '粉' to "fěn", '方' to "fāng",
            '房' to "fáng", '分' to "fēn", '丰' to "fēng", '佛' to "fó", '服' to "fú",
            '富' to "fù", '复' to "fù", '父' to "fù", '夫' to "fū", '非' to "fēi",
            '负' to "fù", '防' to "fáng", '费' to "fèi", '返' to "fǎn", '范' to "fàn",
            '肥' to "féi", '封' to "fēng", '奋' to "fèn",
            // z/zh, c/ch, s/sh, n/l, in/ing, en/eng & curriculum chars
            '泊' to "pō", '气' to "qì", '与' to "yǔ", '朵' to "duǒ", '初' to "chū",
            '绽' to "zhàn", '烟' to "yān", '灭' to "miè", '旗' to "qí", '迎' to "yíng",
            '展' to "zhǎn", '萝' to "luó", '卜' to "bo", '物' to "wù", '畔' to "pàn",
            '吹' to "chuī", '雀' to "què", '跃' to "yuè", '春' to "chūn", '面' to "miàn",
            '暗' to "àn", '翔' to "xiáng", '景' to "jǐng", '像' to "xiàng", '相' to "xiāng",
            '责' to "zé", '行' to "xíng", '舞' to "wǔ", '雪' to "xuě", '芽' to "yá",
            '苗' to "miáo", '动' to "dòng", '知' to "zhī", '道' to "dào", '资' to "zī",
            '助' to "zhù", '村' to "cūn", '落' to "luò", '山' to "shān", '水' to "shuǐ",
            '间' to "jiān", '散' to "sàn", '步' to "bù", '自' to "zì", '主' to "zhǔ",
            '支' to "zhī", '柱' to "zhù", '组' to "zǔ", '织' to "zhī", '财' to "cái",
            '产' to "chǎn", '操' to "cāo", '场' to "chǎng", '层' to "céng", '次' to "cì",
            '宿' to "sù", '舍' to "shè", '闪' to "shǎn", '烁' to "shuò", '思' to "sī",
            '索' to "suǒ", '竹' to "zhú", '子' to "zi", '长' to "zhǎng", '在' to "zài",
            '池' to "chí", '塘' to "táng", '边' to "biān", '早' to "zǎo", '晨' to "chén",
            '真' to "zhēn", '舒' to "shū", '畅' to "chàng", '牛' to "niú", '奶' to "nǎi",
            '配' to "pèi", '榴' to "liú", '莲' to "lián", '南' to "nán", '宁' to "níng",
            '蓝' to "lán", '领' to "lǐng", '恼' to "nǎo", '怒' to "nù", '老' to "lǎo",
            '路' to "lù", '脑' to "nǎo", '力' to "lì", '女' to "nǚ", '士' to "shì",
            '律' to "lǜ", '师' to "shī", '能' to "néng", '暖' to "nuǎn", '绿' to "lǜ",
            '柳' to "liǔ", '流' to "liú", '年' to "nián", '难' to "nán", '忘' to "wàng",
            '旧' to "jiù", '天' to "tiān", '来' to "lái", '人' to "rén", '民' to "mín",
            '任' to "rèn", '命' to "mìng", '亲' to "qīn", '近' to "jìn", '清' to "qīng",
            '静' to "jìng", '诚' to "chéng", '征' to "zhēng", '程' to "chéng", '侦' to "zhēn", '查' to "chá", '正' to "zhèng",
            '陈' to "chén", '成' to "chéng", '就' to "jiù", '沉' to "chén", '重' to "zhòng",
            '信' to "xìn", '兴' to "xīng", '音' to "yīn", '频' to "pín", '影' to "yǐng",
            '评' to "píng", '林' to "lín", '荫' to "yīn", '听' to "tīng", '声' to "shēng",
            // Tones & twisters
            '明' to "míng", '秀' to "xiù", '锦' to "jǐn", '绣' to "xiù", '光' to "guāng",
            '旖' to "yǐ", '旎' to "nǐ", '心' to "xīn", '平' to "píng", '百' to "bǎi",
            '炼' to "liàn", '钢' to "gāng", '妙' to "miào", '手' to "shǒu", '妈' to "mā",
            '骑' to "qí", '马' to "mǎ", '慢' to "màn", '骂' to "mà", '一' to "yī",
            '致' to "zhì", '起' to "qǐ", '般' to "bān", '不' to "bù", '对' to "duì",
            '怕' to "pà", '东' to "dōng", '西' to "xī", '地' to "dì", '白' to "bái",
            '园' to "yuán", '儿' to "r", '小' to "xiǎo", '曲' to "qǔ", '聊' to "liáo",
            '利' to "lì", '精' to "jīng", '神' to "shen", '大' to "dà", '意' to "yi",
            '四' to "sì", '是' to "shì", '十' to "shí", '墙' to "qiáng", '上' to "shàng",
            '八' to "bā", '标' to "biāo", '兵' to "bīng", '奔' to "bēn", '北' to "běi",
            '坡' to "pō", '炮' to "pào", '并' to "bìng", '排' to "pái", '跑' to "pǎo",
            '郎' to "láng", '恋' to "liàn", '刘' to "liú", '娘' to "niáng", '念' to "niàn",
            '调' to "diào", '到' to "dào", '敌' to "dí", '岛' to "dǎo", '打' to "dǎ",
            '特' to "tè", '盗' to "dào", '太' to "tài", '刁' to "diāo", '投' to "tóu",
            '短' to "duǎn", '刀' to "dāo", '石' to "shí", '狮' to "shī", '寺' to "sì",
            '前' to "qián", '有' to "yǒu", '个' to "gè", '藤' to "téng", '铜' to "tóng",
            '铃' to "líng", '停' to "tíng", '定' to "dìng",
            // Everyday common words
            '我' to "wǒ", '你' to "nǐ", '他' to "tā", '的' to "de", '了' to "le",
            '普' to "pǔ", '通' to "tōng", '中' to "zhōng", '文' to "wén", '练' to "liàn",
            '习' to "xí", '今' to "jīn", '日' to "rì", '过' to "guò", '去' to "qù",
            '说' to "shuō", '读' to "dú", '字' to "zì", '挖' to "wā", '井' to "jǐng"
        )
    }
}
