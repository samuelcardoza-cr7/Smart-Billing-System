package com.example.smartbillingsystem1.data.local

import androidx.room.TypeConverter
import com.example.smartbillingsystem1.domain.model.DiscountType
import com.example.smartbillingsystem1.domain.model.PaymentMethod

class Converters {
    @TypeConverter
    fun fromPaymentMethod(value: PaymentMethod): String {
        return value.name
    }

    @TypeConverter
    fun toPaymentMethod(value: String): PaymentMethod {
        return try {
            PaymentMethod.valueOf(value)
        } catch (e: Exception) {
            PaymentMethod.CASH
        }
    }

    @TypeConverter
    fun fromDiscountType(value: DiscountType): String {
        return value.name
    }

    @TypeConverter
    fun toDiscountType(value: String): DiscountType {
        return try {
            DiscountType.valueOf(value)
        } catch (e: Exception) {
            DiscountType.FLAT_AMOUNT
        }
    }
}
