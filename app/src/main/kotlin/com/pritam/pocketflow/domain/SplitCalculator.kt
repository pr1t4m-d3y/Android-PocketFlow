package com.pritam.pocketflow.domain

import com.pritam.pocketflow.data.FriendEntity
import java.math.BigDecimal
import java.math.RoundingMode

object SplitCalculator {

    /**
     * Splits a total amount among participants using Banker's Rounding.
     * 
     * @param total The total bill amount.
     * @param participants List of friends + UserEntity placeholder (as a FriendEntity for code simplicity).
     * @param lockedAmounts Map of Participant IDs to their manual fixed amounts.
     * @return Map of Participant IDs to their calculated BigDecimal shares.
     */
    fun calculateSplits(
        total: BigDecimal,
        participants: List<FriendEntity>,
        lockedAmounts: Map<String, BigDecimal>
    ): Map<String, BigDecimal> {
        if (participants.isEmpty()) return emptyMap()

        val totalLocked = lockedAmounts.values.fold(BigDecimal.ZERO) { acc, amt -> acc.add(amt) }
        val remainingToSplit = total.subtract(totalLocked).max(BigDecimal.ZERO)
        
        val unlockedParticipants = participants.filter { !lockedAmounts.containsKey(it.id) }
        
        if (unlockedParticipants.isEmpty()) {
            return lockedAmounts
        }

        // Calculate auto-split amount using Banker's Rounding (HALF_EVEN)
        val perPerson = remainingToSplit.divide(
            BigDecimal(unlockedParticipants.size),
            2, // 2 decimal places for currency
            RoundingMode.HALF_EVEN
        )

        val finalSplits = mutableMapOf<String, BigDecimal>()
        
        // Add locked amounts
        lockedAmounts.forEach { (id, amt) -> finalSplits[id] = amt }
        
        // Add unlocked amounts
        unlockedParticipants.forEach { participant ->
            finalSplits[participant.id] = perPerson
        }

        return finalSplits
    }
}
