package com.twohorse.app.domain.model

data class ScoreComponent(
    val key: String,
    val score: Double?,
    val configuredWeight: Double,
    val effectiveWeight: Double
)

data class ExpertConsensusSummary(
    val sourceCount: Int = 0,
    val bankoCount: Int = 0,
    val favoriteCount: Int = 0,
    val strongCount: Int = 0,
    val starCount: Int = 0,
    val rivalCount: Int = 0,
    val surpriseCount: Int = 0,
    val avoidCount: Int = 0,
    /* Experts counted once each, by the strongest role they gave. */
    val primaryCount: Int? = null,
    val strongOnlyCount: Int? = null,
    val secondaryCount: Int? = null,
    val surpriseOnlyCount: Int? = null,
    val bankoScore: Double = 0.0,
    val favoriteScore: Double = 0.0,
    val strongScore: Double = 0.0,
    val starScore: Double = 0.0,
    val rivalScore: Double = 0.0,
    val surpriseScore: Double = 0.0,
    val avoidScore: Double = 0.0,
    val expertScore: Double? = null,
    val supportConfidence: Double? = null,
    val labels: List<String> = emptyList(),
    val summary: String = ""
)

data class MarketMovement(
    val score: Double? = null,
    val sampleSize: Int = 0,
    val firstAgf: Double? = null,
    val latestAgf: Double? = null,
    val absoluteDelta: Double? = null,
    val relativeDelta: Double? = null,
    val spanMinutes: Double? = null,
    val direction: String = "unknown"
)

data class FieldSignal(
    val score: Double? = null,
    val tjkScore: Double? = null,
    val expertScore: Double? = null,
    val tjkSampleSize: Int = 0
)

data class RaceUncertainty(
    val level: String,
    val score: Double,
    val topMargin: Double,
    val leaderScore: Double,
    val secondScore: Double?,
    /* Null on an older backend, or when the race kept the weighted score. */
    val topProbability: Double? = null,
    val probabilityGap: Double? = null,
    /* "margin" when the field is close, "data" when our own inputs are thin. */
    val driver: String? = null,
    val expansionPressure: Double
)

data class RaceCouponStrategy(
    val mode: String,
    val horseNumbers: List<Int>,
    val confidence: Double,
    val expansionPressure: Double,
    val reason: String
)

/* The value model's separate opinion (backend §71): its win probability
 * next to the market's, and a label when they clearly disagree. */
data class ValueModelOpinion(
    val probability: Double,
    val agfProbability: Double? = null,
    val ganyanProbability: Double? = null,
    val odds: Double? = null,
    val label: String? = null
)

data class Horse(
    val number: Int,
    val name: String,
    val jockey: String = "",
    val weight: Double? = null,
    val hp: Int? = null,
    val agfPercent: Double? = null,
    val recentForm: String = "",
    val score: Double? = null,
    val confidence: Double? = null,

    val baseScore: Double? = null,
    val learningAdjustment: Double? = null,
    val scoreComponents: List<ScoreComponent> = emptyList(),

    val expertConsensus: ExpertConsensusSummary? = null,
    val marketMovement: MarketMovement? = null,
    val fieldSignal: FieldSignal? = null,
    val valueModel: ValueModelOpinion? = null,

    val finishPosition: Int? = null,

    /*
     * Tomorrow's card only (`nextDay` runners): how many expert
     * sources already pick this horse, and the backend's counts-only
     * Turkish consensus sentence. Never a source name. 0 / "" when
     * absent (today's runners, free tier, nothing published yet).
     */
    val expertPickCount: Int = 0,
    /* Of those, sources calling it banko/favori/yıldız. */
    val expertPrimaryCount: Int = 0,
    /* Strongest role experts gave it ("favorite", "strong", "second",
     * "surprise") and how many gave that role; "" / 0 when absent. */
    val expertRole: String = "",
    val expertRoleCount: Int = 0,
    val expertSummary: String = ""
)

data class Race(
    val number: Int,
    val city: String,
    val startsAt: String?,
    val title: String = "",
    val distance: String = "",
    val surface: String = "",
    val horses: List<Horse> = emptyList(),
    val uncertainty: RaceUncertainty? = null,
    val couponStrategy: RaceCouponStrategy? = null,
    val raceDate: String? = null,
    /* Distinct expert sources with any pick in this race (paid tiers). */
    val expertSourceCount: Int? = null,
    /* Value-model surprise: an outsider (not AGF top 3) AGF underrates. */
    val surpriseNumber: Int? = null,
    /* TJK has not opened AGF yet: no model score, advice or coupon. */
    val agfPending: Boolean = false,
    /* Stored gallops are current; otherwise the İdman tab is hidden. */
    val trainingAvailable: Boolean = false,
    /* Tomorrow's card: the no-AGF model favourite (paid tiers). */
    val modelFavoriteNumber: Int? = null
)

data class Meeting(
    val city: String,
    val date: String,
    val races: List<Race> = emptyList(),
    /* The meeting's altılı/beşli windows; empty on an older backend. */
    val couponWindows: List<CouponWindow> = emptyList()
)

/* One TJK pool window: "sixfold" (altılı) or "fivefold" (beşli), 1st or 2nd, from its first leg. */
data class CouponWindow(
    val pool: String,
    val number: Int,
    val startRace: Int
)

data class TodayData(
    val date: String,
    val meetings: List<Meeting>,
    /* Tomorrow's TJK card; sent only once today's races are over. */
    val nextDay: NextDayProgram? = null
)

/* Read-only next-day program: schedule and runners, no scores or AGF. */
data class NextDayProgram(
    val date: String,
    val meetings: List<Meeting>
)

data class CouponHorse(
    val horseNumber: Int,
    val horseName: String,
    val score: Double?,
    val probability: Double?
)

data class CouponLeg(
    val raceNumber: Int,
    val horses: List<CouponHorse>,
    val coverageProbability: Double?
)

data class Coupon(
    val profile: String,
    val budgetTl: Double,
    val totalTl: Double,
    val combinations: Long,
    val estimatedSurvivalProbability: Double?,
    val legs: List<CouponLeg>,
    /* Lower edge of the coupon's price band; budgetTl is the upper edge. */
    val bandMinTl: Double? = null
)

data class CouponResult(
    val city: String,
    val sixfold: Int,
    val startRace: Int?,
    val endRace: Int?,
    val budgetTl: Double,
    val coupons: List<Coupon>,
    /* Same price tiers, built with the value model and its surprises. */
    val riskLoverCoupons: List<Coupon> = emptyList(),
    val date: String? = null,
    val unitPriceTl: Double? = null,
    val multiplier: Int = 1,
    val generatedAt: String? = null,
    val pool: String = "sixfold"
)

data class HistoryRace(
    val raceDate: String,
    val city: String,
    val raceNumber: Int,
    val startTime: String,
    val startsAt: String?,
    val distanceMeters: Int?,
    val track: String,
    val runners: List<Horse>,
    val expertPredictionCount: Int,
    val finalizedAt: String?
)

data class HorseVideo(
    val label: String,
    val url: String
)

data class TrainingSplit(
    val distanceMeters: Int,
    val time: String
)

data class HorseTraining(
    val horseNumber: Int,
    val horseName: String,
    val trainingDate: String?,
    val track: String?,
    val trackCondition: String?,
    val trainingType: String?,
    val hippodrome: String?,
    val jockey: String?,
    val splits: List<TrainingSplit>,
    val videoUrl: String?
)

data class RaceTraining(
    /* "ready", "empty" or "unavailable" (backend contract). */
    val status: String,
    val fetchedAt: String?,
    val horses: List<HorseTraining>
)

data class FormRun(
    val raceDate: String,
    val city: String?,
    val distanceMeters: Int?,
    val track: String?,
    val finishPosition: Int?,
    val finishTime: String?,
    val jockey: String?,
    val weight: Double?,
    val odds: Double?,
    val raceClass: String?
)

data class HorseForm(
    val horseNumber: Int,
    val horseName: String,
    val runs: List<FormRun>
)

data class RaceForm(
    val horses: List<HorseForm>
)

data class ForeignRunner(
    val number: Int,
    val name: String,
    val jockey: String?,
    val weight: Double?,
    val agfPercent: Double?,
    val recentForm: String?,
    /* Calibrated AGF win probability (0..1); Gold+ only, null otherwise. */
    val winProb: Double? = null
)

data class ForeignRankedHorse(
    val number: Int,
    val name: String
)

/* An outside AI prediction site's picks for one foreign race. */
data class ForeignAiPick(
    val ranked: List<ForeignRankedHorse>,
    val selection: List<Int>,
    val comment: String
)

data class ForeignAiLeg(
    val raceNumber: Int,
    val selection: List<Int>
)

data class ForeignAiCoupon(
    val altili: Int,
    val startTime: String?,
    val legs: List<ForeignAiLeg>,
    val combinations: Int?,
    val amountTl: Double?
)

/* Our own altılı for a foreign card, from the corrected win chances. */
data class ForeignModelLeg(
    val raceNumber: Int,
    val selection: List<Int>,
    val coverageProbability: Double?
)

data class ForeignModelCoupon(
    val altili: Int,
    val startTime: String?,
    val legs: List<ForeignModelLeg>,
    val combinations: Int?,
    val amountTl: Double?,
    val estimatedSurvivalProbability: Double?
)

data class ForeignRace(
    val raceNumber: Int,
    val time: String?,
    val distanceMeters: Int?,
    val track: String?,
    val runners: List<ForeignRunner>,
    val aiPick: ForeignAiPick? = null,
    /* TJK's official top three once the race is run. */
    val result: List<ForeignResultRunner> = emptyList()
)

data class ForeignResultRunner(
    val number: Int,
    val name: String,
    val position: Int
)

data class ForeignMeeting(
    val city: String,
    val country: String?,
    val races: List<ForeignRace>,
    val aiCoupons: List<ForeignAiCoupon> = emptyList(),
    val modelCoupons: List<ForeignModelCoupon> = emptyList(),
    /* The card's own race date, as the server reports it. */
    val raceDate: String? = null
)

/* Premium's daily "AI'ya sor" questions as the server reports them; 20 only before it answers. */
val MembershipUser?.premiumAskAiLimit: Int
    get() = this?.premiumAskAiPerDay ?: 20

data class MembershipUser(
    val id: String,
    val email: String,
    val displayName: String?,
    val tier: String,
    val tierSource: String,
    val trialEndsAt: String?,
    val subscriptionExpiresAt: String?,
    /* false once the member cancelled in Google Play (runs to expiry). */
    val subscriptionAutoRenew: Boolean? = null,
    /* Plan a scheduled switch moves to at the next renewal. */
    val subscriptionPendingTier: String? = null,
    /* "AI'ya sor" questions a day, from the server (null on an old server). */
    val askAiPerDay: Int? = null,
    val premiumAskAiPerDay: Int? = null
) {
    val isFree: Boolean get() = tier == "free"
    val isGold: Boolean get() = tier == "gold"
    val isPremium: Boolean get() = tier == "premium"
}

data class CouponHistoryLeg(
    val raceNumber: Int,
    val horseNumbers: List<Int>
)

data class CouponHistoryEntry(
    val pool: String,
    val raceDate: String,
    val city: String,
    val windowNumber: Int,
    val budgetTl: Double,
    val totalTl: Double,
    val combinations: Int,
    val evaluated: Boolean,
    val legCount: Int,
    val hitLegs: Int?,
    val allLegsHit: Boolean?,
    val legs: List<CouponHistoryLeg>
)

/* "Kuponlarım": a coupon the member saved, graded once every leg has run. */
data class MyCouponLeg(
    val raceNumber: Int,
    val horseNumbers: List<Int>,
    val winner: Int?
) {
    val hit: Boolean? get() = winner?.let { it in horseNumbers }
}

data class MyCoupon(
    val id: Long,
    val raceDate: String,
    val city: String,
    val pool: String,
    val windowNumber: Int,
    val budgetTl: Double,
    val totalTl: Double,
    val combinations: Long,
    val evaluated: Boolean,
    val legCount: Int,
    val hitLegs: Int?,
    val allLegsHit: Boolean?,
    /* First leg's off (ISO, UTC); null for foreign meetings. */
    val startsAt: String? = null,
    val legs: List<MyCouponLeg>
)

/* "AI'ya sor": one answer and the member's allowance after it. */
data class AskAnswer(
    val answer: String,
    val cached: Boolean,
    val used: Int,
    val limit: Int
)
