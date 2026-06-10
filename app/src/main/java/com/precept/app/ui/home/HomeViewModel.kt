package com.precept.app.ui.home

import com.precept.app.data.model.RecordEntity
import com.precept.app.domain.usecase.CalculateStreakUseCase
import com.precept.app.domain.usecase.GetRecordsByDateUseCase
import com.precept.app.domain.usecase.Quotes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val calculateStreakUseCase: CalculateStreakUseCase,
    private val getRecordsByDateUseCase: GetRecordsByDateUseCase
) : ViewModel() {

    data class HomeUiState(
        val currentStreak: Int = 0,
        val todayRecords: List<RecordEntity> = emptyList(),
        val todayDate: String = "",
        val dayOfWeek: String = "",
        val quote: String = ""
    )

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val dayOfWeekNames = mapOf(
        1 to "周一", 2 to "周二", 3 to "周三", 4 to "周四",
        5 to "周五", 6 to "周六", 7 to "周日"
    )

    init {
        loadHomeData()
    }

    private fun loadHomeData() {
        val today = LocalDate.now()
        val dateStr = today.format(DateTimeFormatter.ISO_LOCAL_DATE)
        val dayOfWeek = dayOfWeekNames[today.dayOfWeek.value] ?: ""
        val monthDay = "${today.monthValue}月${today.dayOfMonth}日"
        val dateDisplay = "$dayOfWeek，$monthDay"

        viewModelScope.launch {
            getRecordsByDateUseCase(dateStr).collect { records ->
                val streak = with(Dispatchers.Default) { calculateStreakUseCase() }
                _uiState.update {
                    it.copy(
                        currentStreak = streak,
                        todayRecords = records,
                        todayDate = dateDisplay,
                        dayOfWeek = dayOfWeek,
                        quote = Quotes.random()
                    )
                }
            }
        }
    }
}