package com.example.mvvmcode4
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mvvmcode4.model.StudentDatabase
import com.example.mvvmcode4.model.StudentRepository
import com.example.mvvmcode4.ui.theme.Mvvmcode4Theme
import com.example.mvvmcode4.view.StudentApp
import com.example.mvvmcode4.viewmodel.StudentViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        

        val database = StudentDatabase.getDatabase(this)
        val repository = StudentRepository(database.studentDao())
        

        val viewModelFactory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return StudentViewModel(repository) as T
            }
        }

        setContent {
            Mvvmcode4Theme {

                val viewModel: StudentViewModel = viewModel(factory = viewModelFactory)
                

                StudentApp(viewModel = viewModel)
            }
        }
    }
}
