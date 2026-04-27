package com.example.sdg4_education

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

// ====================== Lab3 Material3 Theme 开始 ======================
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF1976D2),
    secondary = Color(0xFF388E3C),
    surface = Color.White,
    background = Color.White
)

@Composable
fun Sdg4Theme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography(),
        shapes = Shapes(
            medium = RoundedCornerShape(16.dp),
            small = RoundedCornerShape(8.dp)
        )
    ) {
        content()
    }
}
// ====================== Lab3 Material3 Theme 结束 ======================

// ====================== 【新增】Data Class ======================
data class StudyInfo(
    val task: String = "",
    val time: String = ""
)

// ====================== 【新增】ViewModel ======================
class StudyViewModel : ViewModel() {
    private val _studyData = mutableStateOf(StudyInfo())
    val studyData: State<StudyInfo> = _studyData

    fun setTask(task: String) {
        _studyData.value = _studyData.value.copy(task = task)
    }

    fun setTime(time: String) {
        _studyData.value = _studyData.value.copy(time = time)
    }
}

// ====================== 【新增】导航路由 ======================
object Route {
    const val Main = "main"
    const val Record = "record"
    const val Detail = "detail"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Sdg4Theme {
                val navController = rememberNavController()
                val vm: StudyViewModel = viewModel()

                NavHost(
                    navController = navController,
                    startDestination = Route.Main
                ) {
                    composable(Route.Main) {
                        MainScreen(navController, vm)
                    }
                    composable(Route.Record) {
                        RecordScreen(navController, vm)
                    }
                    composable(Route.Detail) {
                        DetailScreen(navController, vm)
                    }
                }
            }
        }
    }
}

// ====================== 你原来的 MainScreen（完全没动） ======================
@Composable
fun MainScreen(navController: NavController, vm: StudyViewModel) {
    var userInput by remember { mutableStateOf("") }
    var studyRecord by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp),
        horizontalAlignment = Alignment.Start
    ) {
        // 标题
        Text(
            text = "SDG4 Quality Education",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 子标题
        Text(
            text = "A208142: Lin Bohan",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 输入框
        TextField(
            value = userInput,
            onValueChange = { userInput = it },
            label = { Text("Enter today's study task") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 按钮
        Button(
            onClick = {
                if (userInput.isNotBlank()) {
                    studyRecord = "✅ Recorded: $userInput"
                    vm.setTask(userInput)
                    userInput = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Study Task", fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 显示记录
        if (studyRecord.isNotEmpty()) {
            Text(
                text = studyRecord,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(20.dp))
        }

        // ====================== 【新增】导航按钮 ======================
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(onClick = { navController.navigate(Route.Record) }) {
                Text("Detail")
            }
            Button(onClick = { navController.navigate(Route.Detail) }) {
                Text("Record")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ====================== Lab3 Card + 展开动画 ======================
        CardItem(title = "Study Time ⏱️", desc = "Track your daily learning duration")
        Spacer(modifier = Modifier.height(12.dp))
        CardItem(title = "Assignments 📝", desc = "Manage homework and submission")
        Spacer(modifier = Modifier.height(12.dp))
        CardItem(title = "Courses 📚", desc = "View enrolled learning courses")
        Spacer(modifier = Modifier.height(12.dp))
        CardItem(title = "Daily Feedback ⭐", desc = "Rate your learning experience")
    }
}

// ====================== 【新增】Record 屏幕 ======================
@Composable
fun RecordScreen(navController: NavController, vm: StudyViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "Study Record",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(Modifier.padding(20.dp)) {
                Text("Task: ${vm.studyData.value.task}")
                Text("Time: ${vm.studyData.value.time}")
            }
        }

        Spacer(Modifier.height(30.dp))
        Button(onClick = { navController.popBackStack() }) {
            Text("Back")
        }
    }
}

// ====================== 【新增】Detail 屏幕 ======================
@Composable
fun DetailScreen(navController: NavController, vm: StudyViewModel) {
    var timeInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            "Study Detail",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(20.dp))

        TextField(
            value = timeInput,
            onValueChange = { timeInput = it },
            label = { Text("Input study time (e.g., 2h)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        Button(onClick = { vm.setTime(timeInput) }) {
            Text("Save Time")
        }

        Spacer(Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Column(Modifier.padding(20.dp)) {
                Text("Full Study Info")
                Text("Task: ${vm.studyData.value.task}")
                Text("Time: ${vm.studyData.value.time}")
            }
        }

        Spacer(Modifier.height(30.dp))
        Button(onClick = { navController.popBackStack() }) {
            Text("Back")
        }
    }
}

// ====================== 你原来的 CardItem（完全没动） ======================
@Composable
fun CardItem(title: String, desc: String) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        onClick = { expanded = !expanded }
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = title,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = desc,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewMain() {
    Sdg4Theme {
        MainScreen(rememberNavController(), viewModel())
    }
}