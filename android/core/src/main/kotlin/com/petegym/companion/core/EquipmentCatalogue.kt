package com.petegym.companion.core

data class CatalogueEntry(val name: String, val bodyArea: String, val category: String) {
    val id: String get() = name.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')
    val loggingSupported: Boolean get() = name.equals("Elliptical", true) || category !in setOf("Cardio", "Duration")
    val suggestedScale: LoadScale get() = if (category == "Bodyweight" || category == "Reps only") LoadScale.LEVEL else LoadScale.LB
}

/** Independently authored names and browsing labels; no vendor assets or training advice. */
object EquipmentCatalogue {
    val entries: List<CatalogueEntry> = buildList {
        fun group(body: String, category: String, names: String) {
            names.split(';').map(String::trim).filter(String::isNotEmpty).forEach { add(CatalogueEntry(it, body, category)) }
        }
        group("Chest", "Barbell", "Bench Press (Barbell); Incline Bench Press (Barbell); Decline Bench Press (Barbell); Floor Press (Barbell); Wide Grip Bench Press (Barbell); Spoto Press; Pin Press")
        group("Chest", "Dumbbell", "Bench Press (Dumbbell); Incline Bench Press (Dumbbell); Decline Bench Press (Dumbbell); Floor Press (Dumbbell); Chest Fly (Dumbbell); Incline Chest Fly (Dumbbell); Decline Chest Fly (Dumbbell); Squeeze Press (Dumbbell); Pullover (Dumbbell); Around the World (Dumbbell)")
        group("Chest", "Cable", "Chest Fly (Cable); High to Low Chest Fly (Cable); Low to High Chest Fly (Cable); Chest Press (Cable); Incline Chest Press (Cable); Single Arm Chest Fly (Cable)")
        group("Chest", "Machine/Other", "Chest Press (Machine); Incline Chest Press (Machine); Decline Chest Press (Machine); Pec Deck; Chest Fly (Machine); Pullover (Machine)")
        group("Chest", "Smith machine", "Bench Press (Smith Machine); Incline Bench Press (Smith Machine); Decline Bench Press (Smith Machine)")
        group("Chest", "Bodyweight", "Push Up; Incline Push Up; Decline Push Up; Wide Grip Push Up; Ring Push Up; Chest Dip")
        group("Chest", "Assisted bodyweight", "Chest Dip (Assisted)")
        group("Chest", "Band", "Chest Press (Band); Chest Fly (Band); Push Up (Band)")
        group("Back", "Barbell", "Bent Over Row (Barbell); Pendlay Row; T Bar Row; Landmine Row; Meadows Row; Good Morning (Barbell); Rack Pull; Snatch Grip Row (Barbell)")
        group("Back", "Dumbbell", "Bent Over Row (Dumbbell); One Arm Row (Dumbbell); Chest Supported Row (Dumbbell); Incline Row (Dumbbell); Renegade Row; Seal Row (Dumbbell)")
        group("Back", "Cable", "Lat Pulldown (Cable); Close Grip Lat Pulldown (Cable); Wide Grip Lat Pulldown (Cable); Reverse Grip Lat Pulldown (Cable); Single Arm Lat Pulldown (Cable); Seated Row (Cable); Wide Grip Seated Row (Cable); Single Arm Row (Cable); Straight Arm Pulldown (Cable); Face Pull (Cable)")
        group("Back", "Machine/Other", "Seated Row (Machine); High Row (Machine); Low Row (Machine); Lat Pulldown (Machine); Chest Supported Row (Machine); Back Extension (Machine); Reverse Hyperextension; T Bar Row (Machine)")
        group("Back", "Bodyweight", "Pull Up; Chin Up; Neutral Grip Pull Up; Wide Grip Pull Up; Inverted Row; Back Extension; Superman")
        group("Back", "Assisted bodyweight", "Pull Up (Assisted); Chin Up (Assisted); Neutral Grip Pull Up (Assisted)")
        group("Back", "Band", "Bent Over Row (Band); Lat Pulldown (Band); Pull Apart (Band); Face Pull (Band)")
        group("Back", "Kettlebell", "Row (Kettlebell)")
        group("Arms", "Barbell", "Bicep Curl (Barbell); Bicep Curl (EZ Bar); Preacher Curl (EZ Bar); Reverse Curl (Barbell); Drag Curl (Barbell); Skull Crusher (EZ Bar); Close Grip Bench Press (Barbell); Overhead Triceps Extension (Barbell); Wrist Curl (Barbell); Reverse Wrist Curl (Barbell)")
        group("Arms", "Dumbbell", "Bicep Curl (Dumbbell); Hammer Curl (Dumbbell); Incline Curl (Dumbbell); Concentration Curl (Dumbbell); Preacher Curl (Dumbbell); Spider Curl (Dumbbell); Zottman Curl; Cross Body Hammer Curl; Triceps Kickback (Dumbbell); Overhead Triceps Extension (Dumbbell); Skull Crusher (Dumbbell); Wrist Curl (Dumbbell); Reverse Wrist Curl (Dumbbell)")
        group("Arms", "Cable", "Bicep Curl (Cable); Rope Hammer Curl (Cable); Single Arm Curl (Cable); Bayesian Curl (Cable); Preacher Curl (Cable); Triceps Pushdown (Cable); Rope Triceps Pushdown (Cable); Reverse Grip Triceps Pushdown (Cable); Overhead Triceps Extension (Cable); Single Arm Triceps Extension (Cable)")
        group("Arms", "Machine/Other", "Preacher Curl (Machine); Bicep Curl (Machine); Triceps Extension (Machine); Triceps Dip (Machine); Wrist Roller; Grip Trainer")
        group("Arms", "Bodyweight", "Bench Dip; Triceps Dip; Diamond Push Up; Bodyweight Triceps Extension")
        group("Arms", "Assisted bodyweight", "Triceps Dip (Assisted)")
        group("Arms", "Band", "Bicep Curl (Band); Triceps Pushdown (Band); Overhead Triceps Extension (Band)")
        group("Shoulders", "Barbell", "Overhead Press (Barbell); Seated Overhead Press (Barbell); Push Press (Barbell); Upright Row (Barbell); Front Raise (Barbell); Shrug (Barbell); Landmine Press")
        group("Shoulders", "Dumbbell", "Shoulder Press (Dumbbell); Seated Shoulder Press (Dumbbell); Arnold Press (Dumbbell); Lateral Raise (Dumbbell); Front Raise (Dumbbell); Rear Delt Fly (Dumbbell); Incline Rear Delt Fly (Dumbbell); Upright Row (Dumbbell); Shrug (Dumbbell); Cuban Press (Dumbbell)")
        group("Shoulders", "Cable", "Lateral Raise (Cable); Front Raise (Cable); Rear Delt Fly (Cable); Shoulder Press (Cable); Upright Row (Cable); External Rotation (Cable); Internal Rotation (Cable)")
        group("Shoulders", "Machine/Other", "Shoulder Press (Machine); Lateral Raise (Machine); Reverse Pec Deck; Shrug (Machine)")
        group("Shoulders", "Smith machine", "Shoulder Press (Smith Machine); Shrug (Smith Machine)")
        group("Shoulders", "Bodyweight", "Pike Push Up; Handstand Push Up; Scapular Push Up")
        group("Shoulders", "Band", "Lateral Raise (Band); Front Raise (Band); Shoulder Press (Band); External Rotation (Band)")
        group("Shoulders", "Kettlebell", "Overhead Press (Kettlebell)")
        group("Legs", "Barbell", "Back Squat (Barbell); Front Squat (Barbell); Zercher Squat; Box Squat (Barbell); Romanian Deadlift (Barbell); Stiff Leg Deadlift (Barbell); Sumo Deadlift (Barbell); Hip Thrust (Barbell); Glute Bridge (Barbell); Lunge (Barbell); Reverse Lunge (Barbell); Split Squat (Barbell); Calf Raise (Barbell)")
        group("Legs", "Dumbbell", "Goblet Squat (Dumbbell); Squat (Dumbbell); Bulgarian Split Squat (Dumbbell); Lunge (Dumbbell); Reverse Lunge (Dumbbell); Walking Lunge (Dumbbell); Step Up (Dumbbell); Romanian Deadlift (Dumbbell); Single Leg Romanian Deadlift (Dumbbell); Hip Thrust (Dumbbell); Calf Raise (Dumbbell)")
        group("Legs", "Machine/Other", "Leg Press; Single Leg Press; Hack Squat; Pendulum Squat; Belt Squat; Leg Extension; Single Leg Extension; Seated Leg Curl; Lying Leg Curl; Standing Leg Curl; Hip Abduction (Machine); Hip Adduction (Machine); Glute Kickback (Machine); Hip Thrust (Machine); Seated Calf Raise; Standing Calf Raise (Machine); Calf Press (Leg Press); Tibialis Raise (Machine); Nordic Curl (Machine)")
        group("Legs", "Cable", "Glute Kickback (Cable); Hip Abduction (Cable); Hip Adduction (Cable); Pull Through (Cable); Squat (Cable); Standing Leg Curl (Cable)")
        group("Legs", "Smith machine", "Squat (Smith Machine); Split Squat (Smith Machine); Romanian Deadlift (Smith Machine); Hip Thrust (Smith Machine); Calf Raise (Smith Machine)")
        group("Legs", "Bodyweight", "Bodyweight Squat; Split Squat; Bulgarian Split Squat; Lunge; Reverse Lunge; Step Up; Glute Bridge; Single Leg Glute Bridge; Nordic Curl; Sissy Squat; Standing Calf Raise; Single Leg Calf Raise; Pistol Squat; Cossack Squat")
        group("Legs", "Band", "Squat (Band); Glute Bridge (Band); Lateral Walk (Band); Clamshell (Band); Leg Curl (Band); Hip Abduction (Band)")
        group("Legs", "Kettlebell", "Goblet Squat (Kettlebell); Front Squat (Kettlebell); Lunge (Kettlebell); Romanian Deadlift (Kettlebell)")
        group("Core", "Bodyweight", "Ab Wheel; Crunch; Reverse Crunch; Bicycle Crunch; Sit Up; Hanging Leg Raise; Hanging Knee Raise; Lying Leg Raise; Captain's Chair Leg Raise; Dead Bug; Bird Dog; Heel Touch; Flutter Kick; V Up; Russian Twist; Side Bend")
        group("Core", "Cable", "Crunch (Cable); Kneeling Crunch (Cable); Wood Chop (Cable); Reverse Wood Chop (Cable); Pallof Press (Cable)")
        group("Core", "Machine/Other", "Ab Crunch (Machine); Torso Rotation (Machine); Decline Sit Up; Stability Ball Crunch; Stability Ball Rollout")
        group("Core", "Dumbbell", "Russian Twist (Dumbbell); Side Bend (Dumbbell); Weighted Crunch (Dumbbell)")
        group("Core", "Duration", "Plank; Side Plank; Hollow Hold; Dead Hang; L Sit")
        group("Full Body", "Barbell", "Deadlift (Barbell); Trap Bar Deadlift; Thruster (Barbell); Landmine Thruster")
        group("Full Body", "Dumbbell", "Thruster (Dumbbell); Man Maker (Dumbbell); Clean and Press (Dumbbell)")
        group("Full Body", "Kettlebell", "Kettlebell Swing; Kettlebell Clean; Kettlebell Snatch; Kettlebell Clean and Press; Turkish Get Up; Kettlebell Thruster; Kettlebell Deadlift")
        group("Full Body", "Reps only", "Ball Slam; Wall Ball; Burpee; Mountain Climber; Jump Squat; Box Jump; Jumping Jack")
        group("Full Body", "Duration", "Farmer Carry; Suitcase Carry; Sled Push; Sled Pull; Bear Crawl")
        group("Olympic", "Barbell", "Clean; Power Clean; Hang Clean; Hang Power Clean; Clean and Jerk; Snatch; Power Snatch; Hang Snatch; Snatch Pull; Clean Pull; Split Jerk; Push Jerk; Overhead Squat")
        group("Cardio", "Cardio", "Aerobics; Battle Ropes; Stationary Bike; Air Bike; Recumbent Bike; Spinning Bike; Treadmill; Outdoor Run; Walking; Incline Walking; Elliptical; Rowing Ergometer; Ski Ergometer; Stair Climber; Step Mill; Jump Rope; Swimming; Outdoor Cycling")
        group("Other", "Duration", "Stretching; Foam Rolling; Mobility Session; Yoga")
    }.sortedBy { it.name.lowercase() }

    val bodyAreas = entries.map { it.bodyArea }.distinct().sorted()
    val categories = entries.map { it.category }.distinct().sorted()
    private fun signature(name: String) = words(name).filter(String::isNotBlank).map {
        when (it) { "biceps" -> "bicep"; "hamstring" -> "leg"; else -> it }
    }.sorted()
    private val aliases = mapOf("standing cable curl" to "Bicep Curl (Cable)", "cable curl" to "Bicep Curl (Cable)")
    fun matches(name: String): List<CatalogueEntry> {
        val alias = aliases[name.trim().lowercase()]
        if (alias != null) return entries.filter { it.name == alias }
        val key = signature(name)
        val exact = entries.filter { signature(it.name) == key }
        return exact.ifEmpty { entries.filter { signature(it.name.replace(Regex("\\([^)]*\\)"), "")) == key } }
    }
    private fun words(text: String) = text.lowercase().replace(Regex("[^a-z0-9]+"), " ").trim().split(Regex("\\s+"))
    fun search(query: String = "", areas: Set<String> = emptySet(), kinds: Set<String> = emptySet(), descending: Boolean = false): List<CatalogueEntry> {
        val tokens = words(query).filter(String::isNotBlank)
        val result = entries.filter { e ->
            (areas.isEmpty() || e.bodyArea in areas) && (kinds.isEmpty() || e.category in kinds) &&
                tokens.all { token -> words("${e.name} ${e.bodyArea} ${e.category}").any { it.startsWith(token) } }
        }
        return if (descending) result.reversed() else result
    }
}
