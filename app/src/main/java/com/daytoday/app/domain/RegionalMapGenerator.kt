package com.daytoday.app.domain

import com.daytoday.app.data.local.RegionalMapTileEntity
import kotlin.math.abs
import kotlin.random.Random

data class PoiDefinition(
    val id: String,
    val title: String,
    val biome: BiomeType,
    val lore: String
)

object RegionalMapGenerator {

    const val POI_DISCOVERY_PROBABILITY = 0.15

    val CURATED_POIS: List<PoiDefinition> = listOf(
        // Tundra POIs (North)
        PoiDefinition("poi_tundra_shrine", "Weathered Stone Shrine", BiomeType.TUNDRA, "Frost-rimmed runes mark a place where travelers pause to warm their hands."),
        PoiDefinition("poi_tundra_shelter", "Abandoned Mountaineer Shelter", BiomeType.TUNDRA, "Timber beams and dry kindling preserved against the mountain gale."),
        PoiDefinition("poi_tundra_statue", "Frozen Glacial Statue", BiomeType.TUNDRA, "An ancient sentinel carved into blue translucent glacier ice."),
        PoiDefinition("poi_tundra_aurora", "Aurora Overlook", BiomeType.TUNDRA, "A windswept ridge beneath shimmering pale ribbons of northern light."),

        // Desert POIs (South / East)
        PoiDefinition("poi_desert_ruins", "Sunken Sandstone Ruins", BiomeType.DESERT, "Sun-warmed colonnades half-buried beneath amber dunes."),
        PoiDefinition("poi_desert_crater", "Desert Glass Crater", BiomeType.DESERT, "Vitreous emerald shards glinting across an ancient desert basin."),
        PoiDefinition("poi_desert_obelisk", "Forgotten Obelisk", BiomeType.DESERT, "A weathered basalt spire casting crisp shadows across red canyon stone."),
        PoiDefinition("poi_desert_oasis", "Oasis Well", BiomeType.DESERT, "Cool spring water shaded by date palms and moss-lined limestone."),

        // Forest POIs (West)
        PoiDefinition("poi_forest_fairy_ring", "Mossy Fairy Ring", BiomeType.FOREST, "A silent circle of pale mushrooms nestled beneath old-growth oaks."),
        PoiDefinition("poi_forest_bridge", "Ancient Stone Bridge", BiomeType.FOREST, "Fern-draped arches spanning a clear silver creek."),
        PoiDefinition("poi_forest_springs", "Secluded Hot Springs", BiomeType.FOREST, "Steam drifting softly through quiet cedar boughs."),
        PoiDefinition("poi_forest_watchtower", "Overgrown Watchtower", BiomeType.FOREST, "Ivy-laced stonework looking west across emerald valleys.")
    )

    private val orthogonalOffsets = listOf(
        0 to -1, // North
        1 to 0,  // East
        0 to 1,  // South
        -1 to 0  // West
    )

    /**
     * Uncovers exactly one contiguous square tile orthogonally adjacent to an existing
     * tile of the same biome (or Castle origin (0,0) if none yet exist for that biome).
     */
    fun uncoverNextTile(
        existingTiles: List<RegionalMapTileEntity>,
        modality: EnergyModality,
        unlockedOnDate: String,
        random: Random = Random.Default
    ): RegionalMapTileEntity {
        val targetBiome = modality.biome
        val occupied = existingTiles.map { it.gridX to it.gridY }.toSet()

        // Prefer expanding from existing tiles of the same biome; fallback to Castle (0, 0)
        val anchorTiles = existingTiles.filter { it.biomeType == targetBiome.code }
            .ifEmpty { existingTiles.filter { it.gridX == 0 && it.gridY == 0 } }

        val biomeCandidates = collectOrthogonalCandidates(anchorTiles, occupied)
            .ifEmpty { collectOrthogonalCandidates(existingTiles, occupied) }

        val preferred = filterDirectionalCandidates(biomeCandidates, targetBiome)
            .ifEmpty { biomeCandidates }

        val chosenCoord = if (preferred.isNotEmpty()) {
            // Pick among the closest frontier tiles to keep map organic and contiguous
            val sorted = preferred.sortedBy { scoreCoordinateForBiome(it.first, it.second, targetBiome) }
            val poolSize = minOf(3, sorted.size)
            sorted[random.nextInt(poolSize)]
        } else {
            // Ultimate fallback if map somehow empty
            when (targetBiome) {
                BiomeType.TUNDRA -> 0 to -1
                BiomeType.DESERT -> 1 to 0
                BiomeType.FOREST -> -1 to 0
                BiomeType.CASTLE -> 0 to 0
            }
        }

        val discoveredPoi = if (random.nextDouble() < POI_DISCOVERY_PROBABILITY) {
            val foundIds = existingTiles.mapNotNull { it.poiId }.toSet()
            val biomePois = CURATED_POIS.filter { it.biome == targetBiome }
            val uncollected = biomePois.filterNot { it.id in foundIds }
            (uncollected.ifEmpty { biomePois }).randomOrNull(random)
        } else {
            null
        }

        return RegionalMapTileEntity(
            id = "tile_${chosenCoord.first}_${chosenCoord.second}",
            gridX = chosenCoord.first,
            gridY = chosenCoord.second,
            biomeType = targetBiome.code,
            unlockedOnDate = unlockedOnDate,
            hasPoi = if (discoveredPoi != null) 1 else 0,
            poiId = discoveredPoi?.id,
            poiTitle = discoveredPoi?.title
        )
    }

    private fun collectOrthogonalCandidates(
        anchors: List<RegionalMapTileEntity>,
        occupied: Set<Pair<Int, Int>>
    ): List<Pair<Int, Int>> {
        val candidates = linkedSetOf<Pair<Int, Int>>()
        for (tile in anchors) {
            for ((dx, dy) in orthogonalOffsets) {
                val nx = tile.gridX + dx
                val ny = tile.gridY + dy
                val coord = nx to ny
                if (coord !in occupied) {
                    candidates.add(coord)
                }
            }
        }
        return candidates.toList()
    }

    private fun filterDirectionalCandidates(
        candidates: List<Pair<Int, Int>>,
        biome: BiomeType
    ): List<Pair<Int, Int>> = when (biome) {
        BiomeType.TUNDRA -> candidates.filter { (_, y) -> y < 0 }
        BiomeType.DESERT -> candidates.filter { (x, y) -> x > 0 || y > 0 }
        BiomeType.FOREST -> candidates.filter { (x, _) -> x < 0 }
        BiomeType.CASTLE -> candidates
    }

    /**
     * Lower score = more preferred frontier coordinate (keeps biome growing outward in its
     * directional wedge without straying awkwardly thin).
     */
    private fun scoreCoordinateForBiome(x: Int, y: Int, biome: BiomeType): Int {
        val manhattan = abs(x) + abs(y)
        return when (biome) {
            BiomeType.TUNDRA -> manhattan * 2 + abs(x) * 2 + y
            BiomeType.DESERT -> manhattan * 2 - (x + y)
            BiomeType.FOREST -> manhattan * 2 + abs(y) * 2 + x
            BiomeType.CASTLE -> manhattan
        }
    }
}
