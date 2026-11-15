package com.daytoday.app.data.local

object SeedData {

    val DAY_1_STARTER_IDS: List<String> = listOf(
        "seed_water",
        "seed_medication",
        "seed_meal",
        "seed_focus_sprint",
        "seed_tidy_reset",
        "seed_doomscrolling"
    )

    fun initialBehaviors(nowMillis: Long = System.currentTimeMillis()): List<BehaviorEntity> = listOf(
        // Category 1: Self-Care & Restoration (SELF_CARE)
        BehaviorEntity(
            id = "seed_water",
            title = "Drink a Full Glass of Water",
            category = "SELF_CARE",
            baseWeight = 1.0,
            usageCount = 0,
            createdAt = nowMillis
        ),
        BehaviorEntity(
            id = "seed_medication",
            title = "Take Daily Medication / Supplements",
            category = "SELF_CARE",
            baseWeight = 1.2,
            usageCount = 0,
            createdAt = nowMillis
        ),
        BehaviorEntity(
            id = "seed_meal",
            title = "Eat a Real Meal",
            category = "SELF_CARE",
            baseWeight = 1.2,
            usageCount = 0,
            createdAt = nowMillis
        ),
        BehaviorEntity(
            id = "seed_fresh_air",
            title = "Step Outside / Fresh Air (10m)",
            category = "SELF_CARE",
            baseWeight = 1.3,
            usageCount = 0,
            createdAt = nowMillis
        ),
        BehaviorEntity(
            id = "seed_stretch",
            title = "Stretch / Gentle Movement",
            category = "SELF_CARE",
            baseWeight = 1.0,
            usageCount = 0,
            createdAt = nowMillis
        ),
        BehaviorEntity(
            id = "seed_wind_down",
            title = "Screen-Free Wind-Down (30m)",
            category = "SELF_CARE",
            baseWeight = 1.4,
            usageCount = 0,
            createdAt = nowMillis
        ),
        BehaviorEntity(
            id = "seed_hygiene",
            title = "Basic Hygiene / Shower",
            category = "SELF_CARE",
            baseWeight = 1.1,
            usageCount = 0,
            createdAt = nowMillis
        ),

        // Category 2: Execution & Maintenance (EXECUTION)
        BehaviorEntity(
            id = "seed_focus_sprint",
            title = "25-Minute Focus Sprint",
            category = "EXECUTION",
            baseWeight = 1.3,
            usageCount = 0,
            createdAt = nowMillis
        ),
        BehaviorEntity(
            id = "seed_tidy_reset",
            title = "Tidy One Surface / 5-Min Reset",
            category = "EXECUTION",
            baseWeight = 1.0,
            usageCount = 0,
            createdAt = nowMillis
        ),
        BehaviorEntity(
            id = "seed_admin_triage",
            title = "Clear Inbox / Admin Triage",
            category = "EXECUTION",
            baseWeight = 1.1,
            usageCount = 0,
            createdAt = nowMillis
        ),
        BehaviorEntity(
            id = "seed_plan_priorities",
            title = "Plan Top 1–2 Priorities",
            category = "EXECUTION",
            baseWeight = 1.1,
            usageCount = 0,
            createdAt = nowMillis
        ),
        BehaviorEntity(
            id = "seed_errand",
            title = "Run an Errand / Appointment",
            category = "EXECUTION",
            baseWeight = 1.3,
            usageCount = 0,
            createdAt = nowMillis
        ),
        BehaviorEntity(
            id = "seed_dishes",
            title = "Dishes / Kitchen Reset",
            category = "EXECUTION",
            baseWeight = 1.1,
            usageCount = 0,
            createdAt = nowMillis
        ),

        // Category 3: Play & Intrinsic Growth (PLAY)
        BehaviorEntity(
            id = "seed_creative_writing",
            title = "Creative Writing / Journaling",
            category = "PLAY",
            baseWeight = 1.2,
            usageCount = 0,
            createdAt = nowMillis
        ),
        BehaviorEntity(
            id = "seed_side_project",
            title = "Tinker / Build Side Project",
            category = "PLAY",
            baseWeight = 1.3,
            usageCount = 0,
            createdAt = nowMillis
        ),
        BehaviorEntity(
            id = "seed_reading",
            title = "Read Fiction or Non-Fiction",
            category = "PLAY",
            baseWeight = 1.1,
            usageCount = 0,
            createdAt = nowMillis
        ),
        BehaviorEntity(
            id = "seed_gaming",
            title = "Dedicated Gaming Session",
            category = "PLAY",
            baseWeight = 1.0,
            usageCount = 0,
            createdAt = nowMillis
        ),
        BehaviorEntity(
            id = "seed_music_hobby",
            title = "Play Music / Creative Hobby",
            category = "PLAY",
            baseWeight = 1.2,
            usageCount = 0,
            createdAt = nowMillis
        ),

        // Category 4: Vices & Drains (VICE)
        BehaviorEntity(
            id = "seed_doomscrolling",
            title = "Doomscrolling (30m+)",
            category = "VICE",
            baseWeight = -1.2,
            usageCount = 0,
            createdAt = nowMillis
        ),
        BehaviorEntity(
            id = "seed_skipped_meal",
            title = "Skipped a Meal",
            category = "VICE",
            baseWeight = -1.3,
            usageCount = 0,
            createdAt = nowMillis
        ),
        BehaviorEntity(
            id = "seed_bedtime_procrastination",
            title = "Revenge Bedtime Procrastination",
            category = "VICE",
            baseWeight = -1.5,
            usageCount = 0,
            createdAt = nowMillis
        ),
        BehaviorEntity(
            id = "seed_hyperfocus_rabbit_hole",
            title = "Unplanned Hyperfocus Rabbit Hole",
            category = "VICE",
            baseWeight = -1.1,
            usageCount = 0,
            createdAt = nowMillis
        ),
        BehaviorEntity(
            id = "seed_late_caffeine",
            title = "Excess Late Caffeine / Sugar",
            category = "VICE",
            baseWeight = -1.1,
            usageCount = 0,
            createdAt = nowMillis
        )
    )

    fun initialCastleRooms(): List<CastleRoomEntity> = listOf(
        // Tier 0: Subterranean Oubliette & Flooded Dungeons
        CastleRoomEntity(
            id = "room_t0_west",
            name = "Drowned Oubliette",
            tier = 0,
            wingName = "Subterranean Dungeons",
            mapX = 1,
            mapY = 5,
            description = "Damp flagstones, distant dripping water, cold iron grates, submerged stones."
        ),
        CastleRoomEntity(
            id = "room_t0_center",
            name = "Iron Grate Cistern",
            tier = 0,
            wingName = "Subterranean Dungeons",
            mapX = 3,
            mapY = 5,
            description = "Deepest emotional weight and stillness beneath the castle foundations."
        ),
        CastleRoomEntity(
            id = "room_t0_east",
            name = "Submerged Passage",
            tier = 0,
            wingName = "Subterranean Dungeons",
            mapX = 5,
            mapY = 5,
            description = "Quiet flooded vaults where only a steady brass lantern lights the ascent."
        ),

        // Tier 1: Lower Crypts & Forgotten Cisterns
        CastleRoomEntity(
            id = "room_t1_west",
            name = "Dusty Stone Vault",
            tier = 1,
            wingName = "Lower Crypts",
            mapX = 1,
            mapY = 4,
            description = "Dusty stone vaults, ancient sarcophagi, echoing subterranean arches."
        ),
        CastleRoomEntity(
            id = "room_t1_center",
            name = "Forgotten Cistern",
            tier = 1,
            wingName = "Lower Crypts",
            mapX = 3,
            mapY = 4,
            description = "Heaviness and lingering mental chill softened by flickering wall sconces."
        ),
        CastleRoomEntity(
            id = "room_t1_east",
            name = "Echoing Catacomb",
            tier = 1,
            wingName = "Lower Crypts",
            mapX = 6,
            mapY = 4,
            description = "A hushed passage leading up toward an underground waterfall."
        ),

        // Tier 2: Service Quarters & Wine Cellars
        CastleRoomEntity(
            id = "room_t2_west",
            name = "Oak Cask Cellar",
            tier = 2,
            wingName = "Service Quarters",
            mapX = 2,
            mapY = 3,
            description = "Oak casks, pantry hearths, low vaulted stone ceilings."
        ),
        CastleRoomEntity(
            id = "room_t2_center",
            name = "Pantry Hearth",
            tier = 2,
            wingName = "Service Quarters",
            mapX = 4,
            mapY = 3,
            description = "Sluggish, quiet, functional but withdrawn—warmed by banked kitchen embers."
        ),
        CastleRoomEntity(
            id = "room_t2_east",
            name = "Steward's Store",
            tier = 2,
            wingName = "Service Quarters",
            mapX = 6,
            mapY = 3,
            description = "Provisioned alcoves tucked beside the inner service staircase."
        ),

        // Tier 3: The Great Hall, Library & Courtyard Cloisters
        CastleRoomEntity(
            id = "room_t3_west",
            name = "Grand Library",
            tier = 3,
            wingName = "Cloisters & Great Hall",
            mapX = 1,
            mapY = 2,
            description = "Tall stained-glass windows, grand bookshelves, centered morning equilibrium."
        ),
        CastleRoomEntity(
            id = "room_t3_center",
            name = "Stained-Glass Hall",
            tier = 3,
            wingName = "Cloisters & Great Hall",
            mapX = 3,
            mapY = 2,
            description = "Open archways, shafts of morning light, steady and grounded."
        ),
        CastleRoomEntity(
            id = "room_t3_east",
            name = "Courtyard Cloisters",
            tier = 3,
            wingName = "Cloisters & Great Hall",
            mapX = 5,
            mapY = 2,
            description = "Suits of polished armor and a crisp morning breeze blowing from the gatehouse."
        ),

        // Tier 4: The Grand Solar & Aristocratic Suites
        CastleRoomEntity(
            id = "room_t4_west",
            name = "Crimson Tapestry Suite",
            tier = 4,
            wingName = "The Grand Solar",
            mapX = 2,
            mapY = 1,
            description = "Polished parquet wood, crimson tapestries, tall balcony doors framing bright sky."
        ),
        CastleRoomEntity(
            id = "room_t4_center",
            name = "Grand Solar Gallery",
            tier = 4,
            wingName = "The Grand Solar",
            mapX = 4,
            mapY = 1,
            description = "Clear, motivated, and forward-looking quarters bathed in early dawn."
        ),
        CastleRoomEntity(
            id = "room_t4_east",
            name = "Aristocrat's Balcony",
            tier = 4,
            wingName = "The Grand Solar",
            mapX = 6,
            mapY = 1,
            description = "Carved stone balustrades overlooking the misty castle courtyard below."
        ),

        // Tier 5: The Celestial Spire & Astronomy Tower
        CastleRoomEntity(
            id = "room_t5_west",
            name = "Astrolabe Study",
            tier = 5,
            wingName = "Celestial Spire",
            mapX = 2,
            mapY = 0,
            description = "Brass astrolabes, star charts, and profound morning clarity."
        ),
        CastleRoomEntity(
            id = "room_t5_center",
            name = "Celestial Spire",
            tier = 5,
            wingName = "Celestial Spire",
            mapX = 3,
            mapY = 0,
            description = "Open-air battlements with golden sunrise pouring across the horizon."
        ),
        CastleRoomEntity(
            id = "room_t5_east",
            name = "Astronomy Belfry",
            tier = 5,
            wingName = "Celestial Spire",
            mapX = 5,
            mapY = 0,
            description = "Highest peak of inspiration above all three surrounding realms."
        )
    )

    fun initialCastleOriginTile(): RegionalMapTileEntity = RegionalMapTileEntity(
        id = "tile_0_0",
        gridX = 0,
        gridY = 0,
        biomeType = "CASTLE",
        unlockedOnDate = "ORIGIN",
        hasPoi = 1,
        poiId = "poi_castle_keep",
        poiTitle = "The Shifting Gothic Castle"
    )
}
