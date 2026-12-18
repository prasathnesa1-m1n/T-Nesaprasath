package com.example.util

import com.example.data.model.EquipmentAttachment
import com.example.data.model.PricingModel
import com.example.data.model.Tractor
import kotlin.math.roundToInt

data class PriceBreakdown(
    val baseAmount: Double,
    val fuelCharge: Double,
    val operatorCharge: Double,
    val equipmentCharge: Double,
    val transportCharge: Double,
    val platformFee: Double,
    val taxAmount: Double,
    val totalAmount: Double
)

object PriceCalculator {
    fun calculate(
        tractor: Tractor,
        pricingModel: PricingModel,
        durationHours: Int,
        landSizeAcres: Double,
        tractorCount: Int,
        operatorRequested: Boolean,
        selectedAttachments: List<String>,
        customNegotiatedBase: Double = 0.0,
        commissionPercent: Double = 5.0,
        taxPercent: Double = 5.0
    ): PriceBreakdown {
        val count = tractorCount.coerceIn(1, 10)
        val hours = durationHours.coerceIn(1, 720)
        val acres = landSizeAcres.coerceAtLeast(0.25)

        val unitBase = when (pricingModel) {
            PricingModel.HOURLY -> tractor.hourlyRate * hours
            PricingModel.HALF_DAY -> tractor.halfDayRate
            PricingModel.FULL_DAY -> tractor.fullDayRate
            PricingModel.PER_ACRE -> tractor.perAcreRate * acres
            PricingModel.CUSTOM -> customNegotiatedBase.coerceAtLeast(500.0)
        }
        val baseAmount = roundMoney(unitBase * count)

        val effectiveHours = when (pricingModel) {
            PricingModel.HALF_DAY -> 4
            PricingModel.FULL_DAY -> 8
            PricingModel.PER_ACRE -> (acres * 1.4).roundToInt().coerceAtLeast(1)
            else -> hours
        }

        val fuelCharge = if (tractor.fuelIncluded) {
            0.0
        } else {
            roundMoney(tractor.fuelChargePerHour * effectiveHours * count)
        }

        val operatorCharge = if (operatorRequested && tractor.operatorAvailable) {
            roundMoney(tractor.operatorChargePerHour * effectiveHours * count)
        } else {
            0.0
        }

        val attachmentSum = selectedAttachments.sumOf { key ->
            EquipmentAttachment.fromNameSafe(key)?.extraChargePerJob ?: 0.0
        }
        val equipmentCharge = roundMoney(attachmentSum * count)

        val transportCharge = if (tractor.transportAvailable) {
            roundMoney(tractor.transportFlatFee * count)
        } else {
            0.0
        }

        val subtotal = baseAmount + fuelCharge + operatorCharge + equipmentCharge + transportCharge
        val platformFee = roundMoney(subtotal * (commissionPercent / 100.0))
        val taxAmount = roundMoney(platformFee * (taxPercent / 100.0))
        val totalAmount = roundMoney(subtotal + platformFee + taxAmount)

        return PriceBreakdown(
            baseAmount = baseAmount,
            fuelCharge = fuelCharge,
            operatorCharge = operatorCharge,
            equipmentCharge = equipmentCharge,
            transportCharge = transportCharge,
            platformFee = platformFee,
            taxAmount = taxAmount,
            totalAmount = totalAmount
        )
    }

    private fun roundMoney(value: Double): Double = (value * 100.0).roundToInt() / 100.0
}
