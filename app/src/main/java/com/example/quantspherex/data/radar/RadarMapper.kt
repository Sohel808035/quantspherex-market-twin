package com.example.quantspherex.data.radar

object RadarMapper {

    /**
     * Normalizes raw impact percentage to radar axis value between -100.0 and +100.0.
     * Example mapping:
     * +2.5 -> 90.0
     * +1.0 -> 55.0
     * 0.0  -> 15.0
     * -1.0 -> -45.0
     * -2.5 -> -90.0
     */
    fun normalizeImpact(impactPercent: Double): Double {
        val clamped = impactPercent.coerceIn(-3.0, 3.0)
        return when {
            clamped > 0.0 -> 15.0 + (clamped / 3.0) * 85.0
            clamped < 0.0 -> -15.0 + (clamped / 3.0) * 85.0
            else -> 0.0
        }
    }

    /**
     * Maps sector impacts array into 5 radar points for 5 axes:
     * Banking (-90°), IT (-18°), Auto (54°), Energy (126°), FMCG (198°)
     */
    fun mapToRadarPoints(sectorImpacts: List<SectorImpact>): List<RadarPoint> {
        val targetSectors = listOf("Banking", "IT", "Auto", "Energy", "FMCG")
        val angles = listOf(-90f, -18f, 54f, 126f, 198f)

        return targetSectors.mapIndexed { index, sectorName ->
            val match = sectorImpacts.firstOrNull { it.sector.equals(sectorName, ignoreCase = true) }
            val impactVal = match?.impact ?: 0.0
            val normalized = normalizeImpact(impactVal)

            RadarPoint(
                label = sectorName,
                value = normalized,
                angleDegrees = angles.getOrElse(index) { 0f }
            )
        }
    }
}
