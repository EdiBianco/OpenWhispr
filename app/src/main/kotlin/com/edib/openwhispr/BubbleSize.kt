package com.edib.openwhispr

import kotlin.math.roundToInt

object BubbleSize {
    const val PREFERENCE_KEY = "bubble_size_percent"
    const val MIN_PERCENT = 90
    const val DEFAULT_PERCENT = 100
    const val MAX_PERCENT = 150
    const val STEP_PERCENT = 5

    const val BUTTON_DP = 44
    const val RING_DP = 56
    const val PADDING_DP = 10
    const val MIN_TOUCH_TARGET_DP = 48
    private const val TAP_THRESHOLD_DP = 10
    private const val FEEDBACK_OFFSET_DP = 64

    data class Dimensions(
        val buttonDp: Int,
        val ringDp: Int,
        val paddingDp: Int,
        val tapThresholdDp: Int,
        val feedbackOffsetDp: Int
    )

    data class Position(val x: Int, val y: Int)

    fun preferencePercent(value: Int?): Int =
        if (value != null && value in MIN_PERCENT..MAX_PERCENT &&
            (value - MIN_PERCENT) % STEP_PERCENT == 0
        ) {
            value
        } else {
            DEFAULT_PERCENT
        }

    fun sliderPercent(value: Int): Int {
        val bounded = value.coerceIn(MIN_PERCENT, MAX_PERCENT)
        return MIN_PERCENT + ((bounded - MIN_PERCENT + STEP_PERCENT / 2) / STEP_PERCENT) * STEP_PERCENT
    }

    fun dimensions(percent: Int): Dimensions {
        val scale = percent.coerceIn(MIN_PERCENT, MAX_PERCENT) / 100f
        fun scaled(value: Int) = (value * scale).roundToInt()

        return Dimensions(
            buttonDp = scaled(BUTTON_DP),
            ringDp = maxOf(MIN_TOUCH_TARGET_DP, scaled(RING_DP)),
            paddingDp = scaled(PADDING_DP),
            tapThresholdDp = scaled(TAP_THRESHOLD_DP),
            feedbackOffsetDp = scaled(FEEDBACK_OFFSET_DP)
        )
    }

    fun valueLabel(
        percent: Int,
        standard: String = "standard",
        smaller: String = "smaller",
        larger: String = "larger",
    ): String = when (percent) {
        DEFAULT_PERCENT -> "$percent% · $standard"
        in MIN_PERCENT until DEFAULT_PERCENT -> "$percent% · $smaller"
        else -> "$percent% · $larger"
    }

    fun accessibilityDescription(
        percent: Int,
        standard: String = "standard size",
        smaller: String = "smaller than standard",
        larger: String = "larger than standard",
        percentUnit: String = "percent",
    ): String = when (percent) {
        DEFAULT_PERCENT -> "$percent $percentUnit, $standard"
        in MIN_PERCENT until DEFAULT_PERCENT -> "$percent $percentUnit, $smaller"
        else -> "$percent $percentUnit, $larger"
    }

    fun clampPosition(
        x: Int,
        y: Int,
        screenWidth: Int,
        screenHeight: Int,
        ringSize: Int,
        margin: Int
    ): Position {
        val maxX = maxOf(margin, screenWidth - ringSize - margin)
        val maxY = maxOf(margin, screenHeight - ringSize - margin)
        return Position(x.coerceIn(margin, maxX), y.coerceIn(margin, maxY))
    }

    fun snappedX(x: Int, ringSize: Int, screenWidth: Int, margin: Int): Int {
        val maxX = maxOf(margin, screenWidth - ringSize - margin)
        return if (x + ringSize / 2 > screenWidth / 2) maxX else margin
    }

    const val POSITION_PERCENT_KEY = "overlay_position_percent"
    const val ON_LEFT_KEY = "overlay_on_left"
    const val DEFAULT_POSITION_PERCENT = 50

    fun positionPercent(value: Int?): Int = (value ?: DEFAULT_POSITION_PERCENT).coerceIn(0, 100)

    /** Where the bubble sits for a saved setting: [percent] is the share of the
     * available height (0 = top edge, 100 = bottom edge, margins included), so
     * the whole ring always stays on screen. */
    fun positionFor(
        percent: Int,
        onLeft: Boolean,
        screenWidth: Int,
        screenHeight: Int,
        ringSize: Int,
        margin: Int
    ): Position {
        val maxY = maxOf(margin, screenHeight - ringSize - margin)
        val y = margin + ((maxY - margin) * positionPercent(percent) / 100f).roundToInt()
        val x = if (onLeft) margin else screenWidth - ringSize - margin
        return clampPosition(x, y, screenWidth, screenHeight, ringSize, margin)
    }

    data class Box(val left: Int, val top: Int, val right: Int, val bottom: Int)

    /** The spot nearest [home], with x in [minX]..[maxX] and y in [minY]..[maxY],
     * where the bubble clears every button in [obstacles] by [gap]. A tie goes
     * to the lower spot, nearer the keyboard. No free spot: [home]. */
    fun freeSpot(
        home: Position, ringSize: Int, obstacles: List<Box>,
        minX: Int, maxX: Int, minY: Int, maxY: Int, gap: Int
    ): Position {
        fun free(p: Position) = obstacles.none {
            p.x < it.right + gap && p.x + ringSize + gap > it.left &&
                p.y < it.bottom + gap && p.y + ringSize + gap > it.top
        }
        // The nearest free spot always touches an obstacle edge on each axis it moved along.
        val xs = (listOf(home.x) + obstacles.flatMap { listOf(it.left - ringSize - gap, it.right + gap) })
            .filter { it in minX..maxX }.distinct()
        val ys = (listOf(home.y) + obstacles.flatMap { listOf(it.top - ringSize - gap, it.bottom + gap) })
            .filter { it in minY..maxY }.distinct()
        fun distance(p: Position) =
            (p.x - home.x).toLong() * (p.x - home.x) + (p.y - home.y).toLong() * (p.y - home.y)
        return xs.flatMap { x -> ys.map { y -> Position(x, y) } }
            .filter(::free)
            .sortedWith(compareBy<Position> { distance(it) }.thenByDescending { it.y })
            .firstOrNull() ?: home
    }
}
