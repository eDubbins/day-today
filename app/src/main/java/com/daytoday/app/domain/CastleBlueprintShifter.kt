package com.daytoday.app.domain

import com.daytoday.app.data.local.CastleRoomEntity
import kotlin.random.Random

object CastleBlueprintShifter {

    private const val GRID_COLUMNS = 8

    /**
     * Deterministically shifts castle room positions and generates connecting corridors
     * & vertical stair shafts for the given calendar date (YYYY-MM-DD).
     */
    fun generateBlueprintForDate(
        date: String,
        rooms: List<CastleRoomEntity>
    ): ShiftedCastleBlueprint {
        if (rooms.isEmpty()) {
            return ShiftedCastleBlueprint(date = date, rooms = emptyList(), corridors = emptyList())
        }

        val seed = date.fold(1125899906842597L) { acc, ch -> acc * 31L + ch.code }
        val rng = Random(seed)

        val roomsByTier = rooms.groupBy { it.tier }
        val shiftedRooms = mutableListOf<ShiftedCastleRoom>()

        // Assign distinct column slots per tier (0..7) so rooms shift horizontally nightly
        for (tier in 0..5) {
            val tierRooms = roomsByTier[tier].orEmpty().sortedBy { it.id }
            val candidateCols = (0 until GRID_COLUMNS).toMutableList()
            // Narrow Spire (tier 5) keeps rooms tighter in central towers
            val allowedCols = if (tier == 5) {
                mutableListOf(2, 3, 4, 5)
            } else {
                candidateCols
            }
            allowedCols.shuffle(rng)

            val rowFromTop = 5 - tier
            val selectedCols = allowedCols.take(tierRooms.size).sorted()
            tierRooms.forEachIndexed { idx, room ->
                shiftedRooms.add(
                    ShiftedCastleRoom(
                        room = room,
                        shiftedX = selectedCols.getOrElse(idx) { idx * 2 + 1 },
                        rowFromTop = rowFromTop
                    )
                )
            }
        }

        val corridors = mutableListOf<CastleCorridorSegment>()
        val byRow = shiftedRooms.groupBy { it.rowFromTop }

        // Horizontal corridors connecting rooms on the same tier
        for (row in 0..5) {
            val rowRooms = byRow[row].orEmpty().sortedBy { it.shiftedX }
            for (i in 0 until rowRooms.size - 1) {
                corridors.add(
                    CastleCorridorSegment(
                        fromX = rowRooms[i].shiftedX,
                        fromRow = row,
                        toX = rowRooms[i + 1].shiftedX,
                        toRow = row,
                        isVerticalShaft = false
                    )
                )
            }
        }

        // Vertical staircase shafts connecting each tier to the tier below it
        for (row in 0..4) {
            val upper = byRow[row].orEmpty()
            val lower = byRow[row + 1].orEmpty()
            if (upper.isNotEmpty() && lower.isNotEmpty()) {
                val anchorUpper = upper[rng.nextInt(upper.size)]
                val nearestLower = lower.minByOrNull { kotlin.math.abs(it.shiftedX - anchorUpper.shiftedX) }
                    ?: lower.first()
                // Horizontal jog if needed, then vertical shaft
                if (anchorUpper.shiftedX != nearestLower.shiftedX) {
                    corridors.add(
                        CastleCorridorSegment(
                            fromX = anchorUpper.shiftedX,
                            fromRow = row + 1,
                            toX = nearestLower.shiftedX,
                            toRow = row + 1,
                            isVerticalShaft = false
                        )
                    )
                }
                corridors.add(
                    CastleCorridorSegment(
                        fromX = anchorUpper.shiftedX,
                        fromRow = row,
                        toX = anchorUpper.shiftedX,
                        toRow = row + 1,
                        isVerticalShaft = true
                    )
                )
            }
        }

        return ShiftedCastleBlueprint(
            date = date,
            rooms = shiftedRooms.sortedWith(compareBy({ it.rowFromTop }, { it.shiftedX })),
            corridors = corridors,
            columns = GRID_COLUMNS,
            rows = 6
        )
    }
}
