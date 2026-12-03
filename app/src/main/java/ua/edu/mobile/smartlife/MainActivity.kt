package ua.edu.mobile.smartlife

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import ua.edu.mobile.smartlife.data.local.DatabaseProvider
import ua.edu.mobile.smartlife.data.repository.RecordsRepository
import ua.edu.mobile.smartlife.ui.records.RecordsScreen
import ua.edu.mobile.smartlife.ui.theme.SmartLifeTheme
import ua.edu.mobile.smartlife.ui.viewmodel.RecordsViewModel
import ua.edu.mobile.smartlife.ui.viewmodel.RecordsViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = DatabaseProvider.getDatabase(applicationContext)
        val repository = RecordsRepository(database.recordDao())
        val factory = RecordsViewModelFactory(repository)

        setContent {
            SmartLifeTheme {
                val recordsViewModel: RecordsViewModel = viewModel(
                    factory = factory
                )

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    RecordsScreen(viewModel = recordsViewModel)
                }
            }
        }
    }
}