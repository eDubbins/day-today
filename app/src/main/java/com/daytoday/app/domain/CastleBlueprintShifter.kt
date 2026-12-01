package com.daytoday.app.domain

import com.daytoday.app.data.local.CastleRoomEntity
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

object CastleBlueprintShifter {

    private const val GRID_COLUMNS = 14
    private const val GRID_ROWS = 12

    /**
     * Generates a sprawling Castlevania: Symphony of the Night style gothic cross-section
     * deterministically randomized per calendar date (YYYY-MM-DD):
     * - 14 x 12 cell canvas across 6 elevation bands (2 rows per tier, Tier 5 at top -> Tier 0 at bottom)
     * - Non-selectable connective corridors, grand halls, stair shafts, towers, and caverns
     * - Outer Courtyard Gatehouse on Tier 3
     * - Collision-free placement with white-walled pixel rooms & doorway cutouts
     */
    fun generateBlueprintForDate(
        date: String,
        rooms: List<CastleRoomEntity>
    ): ShiftedCastleBlueprint {
        if (rooms.isEmpty()) {
            return ShiftedCastleBlueprint(
                date = date,
                rooms = emptyList(),
                corridors = emptyList(),
                columns = GRID_COLUMNS,
                rows = GRID_ROWS
            )
        }

        val seed = date.fold(1125899906842597L) { acc, ch -> acc * 31L + ch.code }
        val rng = Random(seed)

        // Track room ID (> 0) occupying each cell so chambers & hallways never collide
        val occupancy = Array(GRID_ROWS) { IntArray(GRID_COLUMNS) }
        var nextId = 1

        fun canPlace(x: Int, y: Int, w: Int, h: Int): Boolean {
            if (x < 0 || y < 0 || x + w > GRID_COLUMNS || y + h > GRID_ROWS) return false
            for (dy in 0 until h) {
                for (dx in 0 until w) {
                    if (occupancy[y + dy][x + dx] != 0) return false
                }
            }
            return true
        }

        fun mark(x: Int, y: Int, w: Int, h: Int, id: Int) {
            for (dy in 0 until h) {
                for (dx in 0 until w) {
                    occupancy[y + dy][x + dx] = id
                }
            }
        }

        val shiftedRooms = mutableListOf<ShiftedCastleRoom>()
        val connectiveRooms = mutableListOf<CastleConnectiveRoom>()
        val tierRanges = mapOf(
            5 to (4..9),
            4 to (2..11),
            3 to (1..12),
            2 to (1..12),
            1 to (2..11),
            0 to (3..10)
        )

        // Place Outer Courtyard Gatehouse on either the West (x=0) or East (x=13) castle flank
        val gateOnLeft = rng.nextBoolean()
        val gateX = if (gateOnLeft) 0 else GRID_COLUMNS - 1
        val gateY = 5 // lower row of Tier 3 (surface level)
        if (canPlace(gateX, gateY - 1, 1, 2)) {
            val id = nextId++
            mark(gateX, gateY - 1, 1, 2, id)
            connectiveRooms.add(
                CastleConnectiveRoom(
                    x = gateX,
                    y = gateY - 1,
                    widthCells = 1,
                    heightCells = 2,
                    kind = CastleConnectiveKind.GATEHOUSE
                )
            )
        }

        val roomsByTier = rooms.groupBy { it.tier }
        val tierSpanBounds = mutableMapOf<Int, Pair<Int, Int>>()

        // Place all selectable starting rooms within their tier's 2-row band (rowBase..rowBase+1)
        for (tier in 5 downTo 0) {
            val bandTop = (5 - tier) * 2
            val allowedRange = tierRanges[tier] ?: (2..11)
            val tierRooms = roomsByTier[tier].orEmpty().sortedBy { it.id }
            val candidateCols = allowedRange.toMutableList().also { it.shuffle(rng) }

            val placedXs = mutableListOf<Int>()
            for ((idx, room) in tierRooms.withIndex()) {
                val wantWide = (tier in 2..4) && rng.nextFloat() < 0.45f && tierRooms.size <= 3
                val w = if (wantWide) 2 else 1
                var placed = false

                // Try shuffled columns in both top/bottom row of the tier band for staggered castle look
                val colOrder = candidateCols + allowedRange.toList()
                for (cx in colOrder) {
                    val rowPick = if ((idx + rng.nextInt(2)) % 2 == 0) bandTop else bandTop + 1
                    val rowsToTry = listOf(rowPick, if (rowPick == bandTop) bandTop + 1 else bandTop)
                    for (cy in rowsToTry) {
                        if (canPlace(cx, cy, w, 1)) {
                            val id = nextId++
                            mark(cx, cy, w, 1, id)
                            shiftedRooms.add(
                                ShiftedCastleRoom(
                                    room = room,
                                    shiftedX = cx,
                                    rowFromTop = cy,
                                    widthCells = w,
                                    heightCells = 1
                                )
                            )
                            placedXs.add(cx)
                            if (w == 2) placedXs.add(cx + 1)
                            placed = true
                            break
                        }
                    }
                    if (placed) break
                }

                // Fallback 1x1 scan anywhere inside tier band
                if (!placed) {
                    outer@ for (cy in bandTop..bandTop + 1) {
                        for (cx in 0 until GRID_COLUMNS) {
                            if (canPlace(cx, cy, 1, 1)) {
                                val id = nextId++
                                mark(cx, cy, 1, 1, id)
                                shiftedRooms.add(
                                    ShiftedCastleRoom(
                                        room = room,
                                        shiftedX = cx,
                                        rowFromTop = cy,
                                        widthCells = 1,
                                        heightCells = 1
                                    )
                                )
                                placedXs.add(cx)
                                break@outer
                            }
                        }
                    }
                }
            }

            if (tier == 3) placedXs.add(gateX)
            val minX = (placedXs.minOrNull() ?: allowedRange.first)
            val maxX = (placedXs.maxOrNull() ?: allowedRange.last)
            tierSpanBounds[tier] = minX to maxX
        }

        // Helper to carve horizontal connective hallway / cavern passage along a row between xStart..xEnd
        fun carveConnectiveRun(xStart: Int, xEnd: Int, y: Int, kind: CastleConnectiveKind) {
            val lo = min(xStart, xEnd).coerceIn(0, GRID_COLUMNS - 1)
            val hi = max(xStart, xEnd).coerceIn(0, GRID_COLUMNS - 1)
            var cursor = lo
            while (cursor <= hi) {
                if (occupancy[y][cursor] != 0) {
                    cursor++
                    continue
                }
                var runEnd = cursor
                while (runEnd + 1 <= hi && occupancy[y][runEnd + 1] == 0 && (runEnd - cursor + 1) < 3) {
                    runEnd++
                }
                val runW = runEnd - cursor + 1
                val id = nextId++
                mark(cursor, y, runW, 1, id)
                connectiveRooms.add(
                    CastleConnectiveRoom(
                        x = cursor,
                        y = y,
                        widthCells = runW,
                        heightCells = 1,
                        kind = kind
                    )
                )
                cursor = runEnd + 1
            }
        }

        // Build each tier's horizontal spine (on bandTop + 1 for grounded traversal) & link upper-band rooms vertically
        val spineRowForTier = IntArray(6) { t -> (5 - t) * 2 + 1 }
        for (tier in 5 downTo 0) {
            val bandTop = (5 - tier) * 2
            val spineY = spineRowForTier[tier]
            val (minX, maxX) = tierSpanBounds[tier] ?: (4 to 9)
            val spineKind = when (tier) {
                0, 1 -> CastleConnectiveKind.CAVERN_PASSAGE
                3, 4 -> CastleConnectiveKind.GRAND_HALL
                else -> CastleConnectiveKind.HALLWAY
            }
            carveConnectiveRun(minX, maxX, spineY, spineKind)

            // Any selectable room placed on bandTop needs an adjacent vertical connector down into spineY if not directly above an occupied cell
            val upperRooms = shiftedRooms.filter { it.room.tier == tier && it.rowFromTop == bandTop }
            for (sr in upperRooms) {
                var connectedBelow = false
                for (dx in 0 until sr.widthCells) {
                    if (occupancy[bandTop + 1][sr.shiftedX + dx] != 0) {
                        connectedBelow = true
                        break
                    }
                }
                if (!connectedBelow) {
                    val connX = sr.shiftedX.coerceIn(0, GRID_COLUMNS - 1)
                    if (canPlace(connX, bandTop + 1, 1, 1)) {
                        val id = nextId++
                        mark(connX, bandTop + 1, 1, 1, id)
                        connectiveRooms.add(
                            CastleConnectiveRoom(
                                x = connX,
                                y = bandTop + 1,
                                widthCells = 1,
                                heightCells = 1,
                                kind = CastleConnectiveKind.VERTICAL_SHAFT
                            )
                        )
                    }
                }
            }
        }

        // Build vertical stair shafts & grand tower connectors linking adjacent tiers
        val corridors = mutableListOf<CastleCorridorSegment>()
        for (upperTier in 5 downTo 1) {
            val lowerTier = upperTier - 1
            val upperMin = tierSpanBounds[upperTier]?.first ?: 4
            val upperMax = tierSpanBounds[upperTier]?.second ?: 9
            val lowerMin = tierSpanBounds[lowerTier]?.first ?: 3
            val lowerMax = tierSpanBounds[lowerTier]?.second ?: 10
            val overlapLo = max(upperMin, lowerMin)
            val overlapHi = min(upperMax, lowerMax)

            val shaftCount = if (upperTier in 2..4) 2 else 1
            val shaftCandidates = (overlapLo..overlapHi).toMutableList().also { it.shuffle(rng) }
            var placedShafts = 0
            val usedShaftXs = mutableListOf<Int>()

            for (sx in shaftCandidates) {
                if (placedShafts >= shaftCount) break
                if (usedShaftXs.any { kotlin.math.abs(it - sx) < 3 }) continue
                val upperRow = spineRowForTier[upperTier]
                val bridgeRow = upperRow + 1 // top row of lowerTier
                val lowerRow = spineRowForTier[lowerTier]

                // Carve 1-cell shaft bridge cell where unoccupied so tiers always connect seamlessly
                if (occupancy[bridgeRow][sx] == 0) {
                    val id = nextId++
                    mark(sx, bridgeRow, 1, 1, id)
                    connectiveRooms.add(
                        CastleConnectiveRoom(
                            x = sx,
                            y = bridgeRow,
                            widthCells = 1,
                            heightCells = 1,
                            kind = CastleConnectiveKind.VERTICAL_SHAFT
                        )
                    )
                }
                // Also ensure top & bottom anchor cells exist
                if (occupancy[upperRow][sx] == 0) {
                    val id = nextId++
                    mark(sx, upperRow, 1, 1, id)
                    connectiveRooms.add(
                        CastleConnectiveRoom(x = sx, y = upperRow, widthCells = 1, heightCells = 1, kind = CastleConnectiveKind.HALLWAY)
                    )
                }
                if (occupancy[lowerRow][sx] == 0) {
                    val id = nextId++
                    mark(sx, lowerRow, 1, 1, id)
                    connectiveRooms.add(
                        CastleConnectiveRoom(x = sx, y = lowerRow, widthCells = 1, heightCells = 1, kind = CastleConnectiveKind.HALLWAY)
                    )
                }

                corridors.add(
                    CastleCorridorSegment(
                        fromX = sx,
                        fromRow = upperRow,
                        toX = sx,
                        toRow = lowerRow,
                        isVerticalShaft = true
                    )
                )
                usedShaftXs.add(sx)
                placedShafts++
            }
        }

        // Add decorative gothic castle wing alcoves, battlements & clock towers for SotN sprawling silhouette
        val decorativeSlots = listOf(
            Triple(5, 0, CastleConnectiveKind.TOWER_ROOM),
            Triple(8, 0, CastleConnectiveKind.TOWER_ROOM),
            Triple(2, 2, CastleConnectiveKind.TOWER_ROOM),
            Triple(11, 2, CastleConnectiveKind.TOWER_ROOM),
            Triple(1, 4, CastleConnectiveKind.GRAND_HALL),
            Triple(11, 4, CastleConnectiveKind.GRAND_HALL),
            Triple(0, 6, CastleConnectiveKind.HALLWAY),
            Triple(13, 6, CastleConnectiveKind.HALLWAY),
            Triple(1, 8, CastleConnectiveKind.CAVERN_PASSAGE),
            Triple(11, 8, CastleConnectiveKind.CAVERN_PASSAGE),
            Triple(4, 10, CastleConnectiveKind.CAVERN_PASSAGE),
            Triple(9, 10, CastleConnectiveKind.CAVERN_PASSAGE)
        ).shuffled(rng)

        var addedAlcoves = 0
        for ((dx, dy, kind) in decorativeSlots) {
            if (addedAlcoves >= 6) break
            // Only attach alcoves adjacent to an already occupied cell so there are no floating disconnected rooms
            val touchesOccupied = (dy > 0 && occupancy[dy - 1][dx] != 0) ||
                (dy < GRID_ROWS - 1 && occupancy[dy + 1][dx] != 0) ||
                (dx > 0 && occupancy[dy][dx - 1] != 0) ||
                (dx < GRID_COLUMNS - 1 && occupancy[dy][dx + 1] != 0)
            if (touchesOccupied && canPlace(dx, dy, 1, 1)) {
                val id = nextId++
                mark(dx, dy, 1, 1, id)
                connectiveRooms.add(
                    CastleConnectiveRoom(x = dx, y = dy, widthCells = 1, heightCells = 1, kind = kind)
                )
                addedAlcoves++
            }
        }

        // Compute clean 1-cell doorways between adjacent distinct room/corridor IDs
        val doorways = mutableListOf<CastleDoorway>()
        val linkedPairs = HashSet<Long>()
        val horizontalEdges = mutableListOf<Triple<Long, Int, Int>>() // pairKey, x, y
        val verticalEdges = mutableListOf<Triple<Long, Int, Int>>()

        for (y in 0 until GRID_ROWS) {
            for (x in 0 until GRID_COLUMNS) {
                val a = occupancy[y][x]
                if (a == 0) continue
                if (x + 1 < GRID_COLUMNS) {
                    val b = occupancy[y][x + 1]
                    if (b != 0 && a != b) {
                        val key = (min(a, b).toLong() shl 20) or max(a, b).toLong()
                        horizontalEdges.add(Triple(key, x, y))
                    }
                }
                if (y + 1 < GRID_ROWS) {
                    val b = occupancy[y + 1][x]
                    if (b != 0 && a != b) {
                        val key = (min(a, b).toLong() shl 20) or max(a, b).toLong()
                        verticalEdges.add(Triple(key, x, y))
                    }
                }
            }
        }

        for ((key, x, y) in horizontalEdges) {
            if (linkedPairs.add(key)) {
                doorways.add(CastleDoorway(x = x, y = y, horizontalWall = false))
            }
        }
        for ((key, x, y) in verticalEdges) {
            if (linkedPairs.add(key)) {
                doorways.add(CastleDoorway(x = x, y = y, horizontalWall = true))
            }
        }

        return ShiftedCastleBlueprint(
            date = date,
            rooms = shiftedRooms.sortedWith(compareBy({ -it.room.tier }, { it.shiftedX })),
            corridors = corridors,
            connectiveRooms = connectiveRooms,
            doorways = doorways,
            gateX = gateX,
            gateY = gateY,
            columns = GRID_COLUMNS,
            rows = GRID_ROWS
        )
    }
}
