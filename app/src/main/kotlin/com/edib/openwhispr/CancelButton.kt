package com.edib.openwhispr

/** Placement of the ✕ button that discards a dictation in progress.
 *
 * Pure geometry, kept out of the accessibility service so it can be unit
 * tested the same way as [BubbleSize]. */
object CancelButton {
    /** Diameter of the button's window, in dp. */
    const val SIZE_DP = 36

    /** Space between the bubble and the ✕, in dp. */
    const val GAP_DP = 8

    /** Left edge of the ✕ for a bubble whose window is at [bubbleX] and
     * [bubbleWidth] wide, on a screen [screenW] pixels wide.
     *
     * The ✕ goes on the side of the bubble that faces the middle of the
     * screen: a bubble snapped to the left edge gets it on the right and
     * vice versa, so the button can never end up off-screen. */
    fun positionX(bubbleX: Int, bubbleWidth: Int, size: Int, screenW: Int, gap: Int): Int {
        val onLeftHalf = bubbleX + bubbleWidth / 2 < screenW / 2
        return if (onLeftHalf) bubbleX + bubbleWidth + gap else bubbleX - size - gap
    }

    /** Top edge that centres the ✕ vertically on the bubble, held at
     * [margin] from the top of the screen like the bubble itself. */
    fun positionY(bubbleY: Int, bubbleHeight: Int, size: Int, margin: Int): Int =
        maxOf(margin, bubbleY + (bubbleHeight - size) / 2)
}
