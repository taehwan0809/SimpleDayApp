package com.example.myapplication.project

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.simpledayapp.ui.theme.GStyles
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import com.example.simpledayapp.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Calendar


data class Day(
    val title: String,
    val data: LocalDate
)

class SimpleDayViewModel: ViewModel() {
    private val dayFormater = DateTimeFormatter.ofPattern("yyyy. MM. dd")

    private val _days = MutableStateFlow<List<Day>>(emptyList())
    val days: StateFlow<List<Day>> = _days

    fun add(title: String, dateStr: String) {
        val date = parseDate(dateStr)

        if (date != null) _days.value += Day(title, date)
    }

}

private val dayFormater = DateTimeFormatter.ofPattern("yyyy. MM. dd")
private fun formatDate(date: LocalDate): Pair<String, String> {
    val today = LocalDate.now()
    val diff = ChronoUnit.DAYS.between(today, date)

    val label = when {
        diff > 0 -> "D-$diff"
        diff == 0L -> "D-Day"
        else -> "D+${-diff}"
    }
    val day = date.format(dayFormater)
    return day to label
}
private fun parseDate(input: String): LocalDate? = runCatching {
    LocalDate.parse(input, dayFormater)
}.getOrNull()

private fun isValidDate(input: String): Boolean {
    return parseDate(input)!= null
}

@Composable
fun SimpleDayApp(
    vm: SimpleDayViewModel = viewModel()
){
    val state by vm.days.collectAsStateWithLifecycle()

    val scrollState = rememberScrollState()
    var showDialog by remember { mutableStateOf(false) }


    if (showDialog) {
        DayDialog(
            onDismiss = { showDialog = false},
            onSubmit = { title, dateStr ->
                if (isValidDate(dateStr) && title.isNotEmpty()){
                    vm.add(title, dateStr)
                    showDialog = false
                }
            }
        )
    }

    Scaffold(
        bottomBar = {
            Box(
                modifier = Modifier
                    .navigationBarsPadding()
                    .fillMaxWidth()
                    .height(58.dp)
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.Black)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = LocalIndication.current
                    ){ showDialog = true },
                contentAlignment = Alignment.Center
            ){
                Text(
                    text = "새로운 디데이 만들기",
                    color = Color.White,
                    style = GStyles.Medium,
                    fontSize = 18.sp
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .paint(
                    painterResource(id = R.drawable.bg_paper),
                    contentScale = ContentScale.Crop
                )
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(scrollState)
        ){
            Spacer(modifier = Modifier.height(266.dp))
            Text(
                modifier = Modifier.padding(10.dp),
                text = "디데이 목록",
                color = Color.Black,
                fontSize = 24.sp,
                style = GStyles.Medium
            )
            Spacer(modifier = Modifier.height(12.dp))

            for (item in state) {
                DayItem(item)
                Spacer(modifier = Modifier.height(7.dp))
            }

        }
    }
}

@Composable
private fun DayItem(item: Day) {
    val (date, label) = formatDate(item.data)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(83.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(
                BorderStroke(1.dp, Color(0xFFD8D8D8)),
                RoundedCornerShape(12.dp)
            )
            .background(Color.White)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = item.title,
                color = Color.Black,
                style = GStyles.Medium,
                fontSize = 20.sp
            )
            Spacer(modifier = Modifier.height(9.dp))
            Text(
                text = date,
                color = Color(0xFF7A7A7A),
                style = GStyles.Medium,
                fontSize = 14.sp
            )
        }

        Text(
            text = label,
            color = Color.Black,
            style = GStyles.Bold,
            fontSize = 24.sp
        )
    }
}

@Composable
private fun DayDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String) -> Unit
){
    var title by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }

    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(25.dp))
                .background(Color.White)
                .padding(20.dp)
        ){
            Column {
                Text(
                    modifier = Modifier.padding(vertical = 10.dp),
                    text = "새로운 디데이",
                    style = GStyles.Medium,
                    fontSize = 24.sp,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(25.dp))


                DayInput(
                    title = "이름",
                    placehoder = "이름을 입력해주세요",
                    value = title,
                    onValueChange = { title = it }
                )

                Spacer(modifier = Modifier.height(24.dp))


                Text(
                    text = "날짜",
                    style = GStyles.Medium,
                    fontSize = 24.sp,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFF0F0F0))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            DatePickerDialog(
                                context,
                                { _, year, month, dayOfMonth ->
                                    val selectedDate = LocalDate.of(year, month + 1, dayOfMonth)
                                    date = selectedDate.format(dayFormater)
                                },
                                calendar.get(Calendar.YEAR),
                                calendar.get(Calendar.MONTH),
                                calendar.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        },
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = if (date.isNotEmpty()) date else "날짜를 선택해주세요",
                        color = if (date.isNotEmpty()) Color.Black else Color.Gray,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(25.dp))


                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {

                    Box(
                        modifier = Modifier
                            .size(69.dp, 47.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                BorderStroke(1.dp, Color(0x33000000)),
                                RoundedCornerShape(14.dp)
                            )
                            .background(Color.White)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onDismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("취소", color = Color(0xFF252525), style = GStyles.Medium, fontSize = 16.sp)
                    }

                    Spacer(Modifier.width(8.dp))

                    // 디데이 생성 버튼
                    Box(
                        modifier = Modifier
                            .size(118.dp, 47.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.Black)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                if (isValidDate(date) && title.isNotEmpty()) {
                                    onSubmit(title, date)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("디데이 생성", color = Color.White, style = GStyles.Medium, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun DayInput(
    title: String,
    placehoder: String,

    value: String,
    onValueChange: (String) -> Unit
){
    Text(
        modifier = Modifier.padding(vertical = 4.dp),
        text = title,
        style = GStyles.Medium,
        fontSize = 24.sp,
        color = Color.Black
    )

    Spacer(modifier = Modifier.height(12.dp))

    TextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placehoder,
                style = GStyles.Medium,
                fontSize = 16.sp,
                color = Color(0x42000000)
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,

            focusedContainerColor = Color(0xFFF0F0F0),
            unfocusedContainerColor = Color(0xFFF0F0F0),

            errorContainerColor = Color(0xFFF0F0F0),
            disabledContainerColor = Color(0xFFF0F0F0),
        )
    )
}

@Preview(showBackground = true)
@Composable
private fun PreviewSimpleDayApp() {
    MaterialTheme{
        SimpleDayApp()
}

}
