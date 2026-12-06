package br.com.investorpro.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface InvestmentDao {
    @Query("SELECT * FROM investments ORDER BY ticker")
    fun observeInvestments(): Flow<List<Investment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvestment(item: Investment)

    @Delete
    suspend fun deleteInvestment(item: Investment)

    @Query("SELECT * FROM dividends ORDER BY paymentDate DESC")
    fun observeDividends(): Flow<List<Dividend>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDividend(item: Dividend)
}
