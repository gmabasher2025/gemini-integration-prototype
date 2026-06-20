package com.example.model

data class AbacusRod(
    var upperBeadsActive: Int = 0, // Soroban: 0..1, Suanpan: 0..2
    var lowerBeadsActive: Int = 0  // Soroban: 0..4, Suanpan: 0..5
) {
    fun getValue(): Int {
        return (upperBeadsActive * 5) + lowerBeadsActive
    }
}

class AbacusMatrix(
    val isSuanpan: Boolean = false, // false = Soroban (1:4), true = Suanpan (2:5)
    val numRods: Int = 5
) {
    val rods: List<AbacusRod> = List(numRods) { AbacusRod() }

    val calculatedTotal: Long
        get() {
            var total = 0L
            for (i in 0 until numRods) {
                val weight = Math.pow(10.0, (numRods - 1 - i).toDouble()).toLong()
                total += rods[i].getValue() * weight
            }
            return total
        }

    fun reset() {
        for (rod in rods) {
            rod.upperBeadsActive = 0
            rod.lowerBeadsActive = 0
        }
    }

    fun setRodValue(rodIndex: Int, value: Int) {
        if (rodIndex !in rods.indices) return
        val rod = rods[rodIndex]
        val maxLower = if (isSuanpan) 5 else 4
        
        val upperNeeded = value / 5
        val lowerNeeded = value % 5
        
        rod.upperBeadsActive = if (isSuanpan) {
            upperNeeded.coerceIn(0, 2)
        } else {
            (if (value >= 5) 1 else 0)
        }
        
        val extraLowerForSuanpan = if (isSuanpan && upperNeeded > 2) {
            (upperNeeded - 2) * 5
        } else 0
        
        rod.lowerBeadsActive = (lowerNeeded + extraLowerForSuanpan).coerceIn(0, maxLower)
    }
}
