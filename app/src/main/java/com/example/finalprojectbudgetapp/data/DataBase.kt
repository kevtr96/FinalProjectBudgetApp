package com.example.finalprojectbudgetapp.data

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Calendar

val cal = Calendar.getInstance()
val currentMonth = cal.get(Calendar.MONTH) + 1
val currentYear = cal.get(Calendar.YEAR) % 100

@Entity(tableName = "Expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val amount: Int?,
    val description: String,
    val day: Int?,
    val month: Int?,
    val year: Int?
) {
    fun amountInDollars(): String {
        var amount = "0.00"
        if (this.amount != null) {
            amount = NumberFormat.getCurrencyInstance().format(this.amount / 100.0)
        }
        return amount
    }
}

@Dao
interface ExpensesDao {
    @Query("SELECT * FROM Expenses")
    fun getAllExpenses(): Flow<List<Expense>>

    @Query("SELECT * FROM Expenses WHERE month = :month AND year = :year ORDER BY day DESC")
    suspend fun filterExpenses(month: Int, year: Int): List<Expense>

    @Query("SELECT * FROM Expenses WHERE month = :month AND year = :year ORDER BY day DESC")
    fun thisMonth(month: Int = currentMonth, year: Int = currentYear): Flow<List<Expense>>

    @Query("SELECT * FROM Expenses WHERE year = :year ORDER BY day DESC")
    fun yearToDate(year: Int = currentYear): Flow<List<Expense>>

    @Query ("SELECT * FROM Expenses WHERE id = :id")
    suspend fun getExpense(id: Int): Expense?

    @Query("DELETE FROM Expenses WHERE id = (SELECT MAX(id) FROM Expenses)")
    suspend fun deleteLastExpense()

    @Delete
    suspend fun deleteExpense(entry: Expense)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addExpense(entry: Expense)
}

@Database(
    entities = [Expense::class],
    version = 1
)
abstract class ExpensesDatabase: RoomDatabase() {
    abstract fun expensesDao(): ExpensesDao
}
fun createDatabase(context: Context): ExpensesDatabase {
    return Room.databaseBuilder(
        context,
        klass = ExpensesDatabase::class.java,
        name = "expenses_database"
    ).build()
}

class ExpensesRepository(private val expensesDao: ExpensesDao) {
    val allExpenses: Flow<List<Expense>> = expensesDao.getAllExpenses()
    val thisMonth: Flow<List<Expense>> = expensesDao.thisMonth()
    val yearToDate: Flow<List<Expense>> = expensesDao.yearToDate()

    suspend fun filter(month: Int, year: Int): List<Expense> {
        return expensesDao.filterExpenses(month, year)
    }

    suspend fun get(id: Int): Expense? {
        return expensesDao.getExpense(id)
    }

    suspend fun deleteLast() {
        expensesDao.deleteLastExpense()
    }

    suspend fun delete(expense: Expense) {
        expensesDao.deleteExpense(expense)
    }

    suspend fun insert(expense: Expense) {
        expensesDao.addExpense(expense)
    }
}

class ExpensesViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ExpensesRepository(
        createDatabase(application).expensesDao()
    )

    val expenses: StateFlow<List<Expense>> = repository.allExpenses
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val thisMonth: StateFlow<List<Expense>> = repository.thisMonth
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val yearToDate: StateFlow<List<Expense>> = repository.yearToDate
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val _expensesFiltered = MutableStateFlow<List<Expense>>(emptyList())
    val expensesFiltered: StateFlow<List<Expense>> = _expensesFiltered.asStateFlow()

    fun filterExpenses(month: Int?, year: Int?) {
        viewModelScope.launch {
            if (month != null && year != null ) {
                _expensesFiltered.value = repository.filter(month, year)
            } else {
                _expensesFiltered.value = repository.filter(0, 0)
            }
        }
    }

    val _specifiedExpense = MutableStateFlow<Expense?>(null)
    val specifiedExpense: StateFlow<Expense?> = _specifiedExpense.asStateFlow()

    fun getExpense(id: Int) {
        viewModelScope.launch {
            _specifiedExpense.value = repository.get(id)
        }
    }

    fun deleteExpense() {
        viewModelScope.launch {
            repository.deleteLast()
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            repository.delete(expense)
        }
    }

    fun addExpense(
        name: String,
        amount: Int?,
        description: String,
        day: Int?,
        month: Int?,
        year: Int?
    ) {
        viewModelScope.launch {
            repository.insert(
                Expense(
                    name = name,
                    amount = amount,
                    description = description,
                    day = day,
                    month = month,
                    year = year
                )
            )
        }
    }
}