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

// ====================== 【Lab5 新增】Room 依赖导入 ======================
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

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

// ====================== 原有 Data Class 不动 ======================
data class StudyInfo(
    val task: String = "",
    val time: String = ""
)

// ====================== 【Lab5 新增 1】数据库实体类 ======================
// 对应数据库中的表，存储学习记录
@Entity(tableName = "study_records")
data class StudyRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0, // 自增主键
    val task: String,
    val studyTime: String
)

// ====================== 【Lab5 新增 2】数据访问接口 ======================
// 定义数据库操作方法
@Dao
interface StudyRecordDao {
    // 插入一条学习记录
    @Insert
    suspend fun insertRecord(record: StudyRecord)

    // 查询所有记录，按时间倒序
    @Query("SELECT * FROM study_records ORDER BY id DESC")
    fun getAllRecords(): Flow<List<StudyRecord>>
}

// ====================== 【Lab5 新增 3】Room 数据库类 ======================
// 数据库单例，全局唯一
@Database(entities = [StudyRecord::class], version = 1, exportSchema = false)
abstract class StudyDatabase : RoomDatabase() {
    abstract fun studyRecordDao(): StudyRecordDao

    companion object {
        @Volatile
        private var INSTANCE: StudyDatabase? = null

        fun getInstance(context: android.content.Context): StudyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StudyDatabase::class.java,
                    "study_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

// ====================== 【Lab5 新增 4】数据仓库 ======================
// 连接ViewModel和DAO，统一管理数据
class StudyRepository(private val studyRecordDao: StudyRecordDao) {
    val allRecords: Flow<List<StudyRecord>> = studyRecordDao.getAllRecords()

    suspend fun insertRecord(record: StudyRecord) {
        studyRecordDao.insertRecord(record)
    }
}

// ====================== 【Lab5 增强】ViewModel 原有代码不动，只新增 ======================
class StudyViewModel : ViewModel() {
    private val _studyData = mutableStateOf(StudyInfo())
    val studyData: State<StudyInfo> = _studyData

    // ====================== Lab5 新增 ======================
    private lateinit var repository: StudyRepository
    val recordList = mutableStateListOf<StudyRecord>()

    // 初始化数据库仓库
    fun initRepository(context: android.content.Context) {
        val db = StudyDatabase.getInstance(context)
        repository = StudyRepository(db.studyRecordDao())
        // 监听数据库数据变化（在 viewModelScope 中收集，不阻塞主线程）
        viewModelScope.launch {
            repository.allRecords.collect {
                recordList.clear()
                recordList.addAll(it)
            }
        }
    }

    // 保存数据到Room数据库
    fun saveRecordToDatabase(task: String, time: String) {
        viewModelScope.launch {
            val record = StudyRecord(task = task, studyTime = time)
            repository.insertRecord(record)
        }
    }
    // ====================== Lab5 新增结束 ======================

    // 原有方法完全不动
    fun setTask(task: String) {
        _studyData.value = _studyData.value.copy(task = task)
    }

    fun setTime(time: String) {
        _studyData.value = _studyData.value.copy(time = time)
    }
}

// ====================== 导航路由 不动 ======================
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

                // ====================== Lab5 新增：初始化ViewModel数据库 ======================
                LaunchedEffect(Unit) {
                    vm.initRepository(this@MainActivity)
                }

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

// ====================== 原有 MainScreen 完全不动 ======================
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
        Text(
            text = "SDG4 Quality Education",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "A208142: Lin Bohan",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(24.dp))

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

        if (studyRecord.isNotEmpty()) {
            Text(
                text = studyRecord,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(20.dp))
        }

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

        CardItem(title = "Study Time ⏱️", desc = "Track your daily learning duration")
        Spacer(modifier = Modifier.height(12.dp))
        CardItem(title = "Assignments 📝", desc = "Manage homework and submission")
        Spacer(modifier = Modifier.height(12.dp))
        CardItem(title = "Courses 📚", desc = "View enrolled learning courses")
        Spacer(modifier = Modifier.height(12.dp))
        CardItem(title = "Daily Feedback ⭐", desc = "Rate your learning experience")
    }
}

// ====================== 增强 RecordScreen：显示数据库数据 ======================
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

        Spacer(Modifier.height(20.dp))

        // ====================== Lab5 新增：显示所有数据库记录 ======================
        Text("Saved Records", fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))

        if (vm.recordList.isEmpty()) {
            Text("No records yet")
        } else {
            vm.recordList.forEach { record ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Task: ${record.task}")
                        Text("Time: ${record.studyTime}")
                    }
                }
            }
        }

        Spacer(Modifier.height(30.dp))
        Button(onClick = { navController.popBackStack() }) {
            Text("Back")
        }
    }
}

// ====================== 增强 DetailScreen：保存到数据库 ======================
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

        // ====================== Lab5 新增：保存到数据库 ======================
        Button(onClick = {
            vm.setTime(timeInput)
            vm.saveRecordToDatabase(vm.studyData.value.task, timeInput)
            timeInput = ""
        }) {
            Text("Save Time & Record")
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

// ====================== 原有 CardItem 完全不动 ======================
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