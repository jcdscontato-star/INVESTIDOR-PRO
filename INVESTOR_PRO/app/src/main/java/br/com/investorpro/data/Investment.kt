package br.com.investorpro.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "investments")
data class Investment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ticker: String,
    val name: String,
    val category: String,
    val quantity: Double,
    val averagePrice: Double,
    val currentPrice: Double
) {
    val invested: Double get() = quantity * averagePrice
    val marketValue: Double get() = quantity * currentPrice
    val result: Double get() = marketValue - invested
    val resultPercent: Double get() = if (invested > 0) result / invested * 100 else 0.0
}
