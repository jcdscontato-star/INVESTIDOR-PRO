package br.com.investorpro.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dividends")
data class Dividend(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ticker: String,
    val description: String,
    val amount: Double,
    val paymentDate: String
)
