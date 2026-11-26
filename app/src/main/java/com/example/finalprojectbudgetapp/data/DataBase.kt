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
import com.example.finalprojectbudgetapp.auth.AuthViewModel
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
    val year: Int?,
    val uid: String?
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
    @Query("SELECT * FROM Expenses WHERE uid = :uid")
    suspend fun getAllExpenses(uid: String?): List<Expense>

    @Query("SELECT * FROM Expenses WHERE month = :month AND year = :year AND uid = :uid ORDER BY day DESC")
    suspend fun filterExpenses(month: Int, year: Int, uid: String?): List<Expense>

    @Query("SELECT * FROM Expenses WHERE month = :month AND year = :year AND uid = :uid ORDER BY day DESC")
    suspend fun thisMonth(month: Int = currentMonth, year: Int = currentYear, uid: String?): List<Expense>

    @Query("SELECT * FROM Expenses WHERE year = :year AND uid = :uid ORDER BY day DESC")
    suspend fun yearToDate(year: Int = currentYear, uid: String?): List<Expense>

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
    suspend fun allExpenses(uid: String?): List<Expense> { return expensesDao.getAllExpenses(uid = uid) }
    suspend fun thisMonth(uid: String?): List<Expense> { return expensesDao.thisMonth(uid = uid) }
    suspend fun yearToDate(uid: String?): List<Expense> { return expensesDao.yearToDate(uid = uid) }

    suspend fun filter(month: Int, year: Int, uid: String?): List<Expense> {
        return expensesDao.filterExpenses(month, year, uid)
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

    var userId: String? = null
    fun setUid(uid: String?) { userId = uid }

    /*val expenses: StateFlow<List<Expense>> = repository.allExpenses(uid = userId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )*/
    val _expenses = MutableStateFlow<List<Expense>>(emptyList())
    val expenses: StateFlow<List<Expense>> = _expenses.asStateFlow()
    fun expenses(uid: String?): StateFlow<List<Expense>> {
        viewModelScope.launch {
            _expenses.value = repository.allExpenses(uid = uid)
        }
        return expenses
    }

    /*val thisMonth: StateFlow<List<Expense>> = repository.thisMonth(uid = userId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )*/
    val _thisMonth = MutableStateFlow<List<Expense>>(emptyList())
    val thisMonth: StateFlow<List<Expense>> = _thisMonth.asStateFlow()
    fun thisMonth(uid: String?): StateFlow<List<Expense>> {
        viewModelScope.launch {
            _thisMonth.value = repository.thisMonth(uid = uid)
        }
        return thisMonth
    }

    /*val yearToDate: StateFlow<List<Expense>> = repository.yearToDate(uid = userId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )*/
    val _yearToDate = MutableStateFlow<List<Expense>>(emptyList())
    val yearToDate: StateFlow<List<Expense>> = _yearToDate.asStateFlow()
    fun yearToDate(uid: String?): StateFlow<List<Expense>> {
        viewModelScope.launch {
            _yearToDate.value = repository.yearToDate(uid = uid)
        }
        return yearToDate
    }

    val _expensesFiltered = MutableStateFlow<List<Expense>>(emptyList())
    val expensesFiltered: StateFlow<List<Expense>> = _expensesFiltered.asStateFlow()

    fun filterExpenses(month: Int?, year: Int?, uid: String? = userId) {
        viewModelScope.launch {
            if (month != null && year != null ) {
                _expensesFiltered.value = repository.filter(month, year, uid)
            } else {
                _expensesFiltered.value = repository.filter(0, 0, uid = null)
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
                    year = year,
                    uid = userId
                )
            )
        }
    }
}