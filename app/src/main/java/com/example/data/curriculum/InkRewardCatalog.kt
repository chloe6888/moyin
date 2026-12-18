package com.example.data.curriculum

enum class RewardKind {
    TITLE,
    SEAL
}

data class InkRewardItem(
    val id: String,
    val kind: RewardKind,
    val name: String,
    val sealChars: String = "",
    val description: String,
    val cost: Int,
    val isDefault: Boolean = false
)

object InkRewardCatalog {

    const val DEFAULT_TITLE_ID = "title_default"
    const val DEFAULT_SEAL_ID = "seal_default"

    const val POINTS_PER_PRACTICE = 10
    const val POINTS_HIGH_SCORE_BONUS = 5
    const val POINTS_DAILY_CHALLENGE_CLEAR = 50
    const val POINTS_MISTAKE_MASTERED = 15

    val titles: List<InkRewardItem> = listOf(
        InkRewardItem(
            id = DEFAULT_TITLE_ID,
            kind = RewardKind.TITLE,
            name = "初砚学童",
            description = "初入墨韵书院，提笔吐纳，正音启蒙",
            cost = 0,
            isDefault = true
        ),
        InkRewardItem(
            id = "title_runmo",
            kind = RewardKind.TITLE,
            name = "润墨书生",
            description = "日日涵泳声韵，字头起落渐显章法",
            cost = 60
        ),
        InkRewardItem(
            id = "title_qingyin",
            kind = RewardKind.TITLE,
            name = "清音居士",
            description = "声母清晰利落，吐字如清泉漱石",
            cost = 120
        ),
        InkRewardItem(
            id = "title_zhuyu",
            kind = RewardKind.TITLE,
            name = "珠玉落盘",
            description = "声韵调严丝合缝，语流如珠落玉盘",
            cost = 200
        ),
        InkRewardItem(
            id = "title_qiangyuan",
            kind = RewardKind.TITLE,
            name = "字正腔圆客",
            description = "易混音切换自如，出口自带播音质感",
            cost = 320
        ),
        InkRewardItem(
            id = "title_dajia",
            kind = RewardKind.TITLE,
            name = "墨韵大家",
            description = "久练成章，声韵兼美，墨韵书院至高雅号",
            cost = 500
        )
    )

    val seals: List<InkRewardItem> = listOf(
        InkRewardItem(
            id = DEFAULT_SEAL_ID,
            kind = RewardKind.SEAL,
            name = "勤学正音印",
            sealChars = "勤学正音",
            description = "墨韵书院初始朱砂方印，见证每日坚持",
            cost = 0,
            isDefault = true
        ),
        InkRewardItem(
            id = "seal_qingyin",
            kind = RewardKind.SEAL,
            name = "清音雅韵印",
            sealChars = "清音雅韵",
            description = "清雅含蓄，适合日常打卡海报落款",
            cost = 80
        ),
        InkRewardItem(
            id = "seal_tuziruzhu",
            kind = RewardKind.SEAL,
            name = "吐字如珠印",
            sealChars = "吐字如珠",
            description = "赞誉吐字清晰圆润、归音饱满利落",
            cost = 150
        ),
        InkRewardItem(
            id = "seal_moxiang",
            kind = RewardKind.SEAL,
            name = "墨香正音印",
            sealChars = "墨香正音",
            description = "新中式文人篆刻风格，气韵温润典雅",
            cost = 240
        ),
        InkRewardItem(
            id = "seal_jinsheng",
            kind = RewardKind.SEAL,
            name = "金声玉振印",
            sealChars = "金声玉振",
            description = "典藏级高阶方印，彰显炉火纯青之功",
            cost = 380
        )
    )

    val allRewards: List<InkRewardItem> = titles + seals

    fun findById(id: String): InkRewardItem? = allRewards.firstOrNull { it.id == id }

    fun resolveTitle(id: String): InkRewardItem =
        titles.firstOrNull { it.id == id } ?: titles.first()

    fun resolveSeal(id: String): InkRewardItem =
        seals.firstOrNull { it.id == id } ?: seals.first()
}
