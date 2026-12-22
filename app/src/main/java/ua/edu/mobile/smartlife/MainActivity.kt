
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
import ua.edu.mobile.smartlife.data.remote.WeatherNetwork
import ua.edu.mobile.smartlife.data.remote.WeatherRepository

import ua.edu.mobile.smartlife.ui.navigation.SmartLifeApp
import ua.edu.mobile.smartlife.ui.theme.SmartLifeTheme
import ua.edu.mobile.smartlife.ui.home.WeatherViewModel
import ua.edu.mobile.smartlife.ui.home.WeatherViewModelFactory
import ua.edu.mobile.smartlife.ui.viewmodel.RecordsViewModel
import ua.edu.mobile.smartlife.ui.viewmodel.RecordsViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = DatabaseProvider.getDatabase(applicationContext)

        val recordsFactory = RecordsViewModelFactory(
            RecordsRepository(database.recordDao()),
            applicationContext
        )

        val weatherRepository = WeatherRepository(
            applicationContext,
            WeatherNetwork.api
        )

        val weatherViewModelFactory = WeatherViewModelFactory(
            weatherRepository
        )

        setContent {
            SmartLifeTheme {

                val recordsViewModel: RecordsViewModel =
                    viewModel(factory = recordsFactory)

                val weatherViewModel: WeatherViewModel =
                    viewModel(factory = weatherViewModelFactory)

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SmartLifeApp(
                        viewModel = recordsViewModel,
                        weatherViewModel = weatherViewModel
                    )
                }
            }
        }
    }
}
