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
)

@Dao
interface ExpensesDao {
    @Query("SELECT * FROM Expenses")
    fun getAllExpenses(): Flow<List<Expense>>

    @Query("SELECT * FROM Expenses WHERE month = :month AND year = :year ORDER BY day DESC")
    suspend fun filterExpenses(month: Int, year: Int): List<Expense>

    @Query("SELECT * FROM Expenses WHERE month = :month AND year = :year ORDER BY day DESC")
    suspend fun thisMonth(month: Int, year: Int): List<Expense>

    @Query("SELECT * FROM Expenses WHERE year = :year ORDER BY day DESC")
    suspend fun yearToDate(year: Int): List<Expense>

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

    suspend fun filter(month: Int, year: Int): List<Expense> {
        return expensesDao.filterExpenses(month, year)
    }

    suspend fun thisMonth(month: Int, year: Int): List<Expense> {
        return expensesDao.thisMonth(month, year)
    }

    suspend fun yearToDate(year: Int): List<Expense> {
        return expensesDao.yearToDate(year)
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

    val _expensesThisMonth = MutableStateFlow<List<Expense>>(emptyList())
    val expensesThisMonth: StateFlow<List<Expense>> = _expensesThisMonth.asStateFlow()

    fun thisMonth(month: Int, year: Int) {
        viewModelScope.launch {
            _expensesThisMonth.value = repository.thisMonth(month, year)
        }
    }

    val _expensesYearToDate = MutableStateFlow<List<Expense>>(emptyList())
    val expensesYearToDate: StateFlow<List<Expense>> = _expensesYearToDate.asStateFlow()

    fun yearToDate(year: Int) {
        viewModelScope.launch {
            _expensesYearToDate.value = repository.yearToDate(year)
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