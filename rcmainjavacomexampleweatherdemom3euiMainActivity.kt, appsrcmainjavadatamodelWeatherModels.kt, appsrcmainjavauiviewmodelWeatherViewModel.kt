warning: in the working copy of 'app/src/main/java/com/example/weatherdemom3eui/MainActivity.kt', LF will be replaced by CRLF the next time Git touches it
[1mdiff --git a/app/src/main/java/com/example/weatherdemom3eui/MainActivity.kt b/app/src/main/java/com/example/weatherdemom3eui/MainActivity.kt[m
[1mindex c0ff68d..acfa195 100644[m
[1m--- a/app/src/main/java/com/example/weatherdemom3eui/MainActivity.kt[m
[1m+++ b/app/src/main/java/com/example/weatherdemom3eui/MainActivity.kt[m
[36m@@ -4,14 +4,22 @@[m [mimport android.os.Bundle[m
 import androidx.activity.ComponentActivity[m
 import androidx.activity.compose.setContent[m
 import androidx.activity.enableEdgeToEdge[m
[32m+[m[32mimport androidx.compose.foundation.layout.Box[m
 import androidx.compose.foundation.layout.fillMaxSize[m
 import androidx.compose.foundation.layout.padding[m
[32m+[m[32mimport androidx.compose.material3.CircularProgressIndicator[m
[32m+[m[32mimport androidx.compose.material3.MaterialTheme[m
 import androidx.compose.material3.Scaffold[m
 import androidx.compose.material3.Text[m
[31m-import androidx.compose.runtime.Composable[m
[32m+[m[32mimport androidx.compose.runtime.collectAsState[m
[32m+[m[32mimport androidx.compose.runtime.getValue[m
[32m+[m[32mimport androidx.compose.ui.Alignment[m
 import androidx.compose.ui.Modifier[m
[31m-import androidx.compose.ui.tooling.preview.Preview[m
[32m+[m[32mimport androidx.lifecycle.viewmodel.compose.viewModel[m
[32m+[m[32mimport com.example.weatherdemom3eui.ui.components.BentoGridScreen[m
 import com.example.weatherdemom3eui.ui.theme.WeatherDemoM3EUITheme[m
[32m+[m[32mimport com.example.weatherdemom3eui.ui.viewmodel.WeatherUiState[m
[32m+[m[32mimport com.example.weatherdemom3eui.ui.viewmodel.WeatherViewModel[m
 [m
 class MainActivity : ComponentActivity() {[m
     override fun onCreate(savedInstanceState: Bundle?) {[m
[36m@@ -20,28 +28,42 @@[m [mclass MainActivity : ComponentActivity() {[m
         setContent {[m
             WeatherDemoM3EUITheme {[m
                 Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->[m
[31m-                    Greeting([m
[31m-                        name = "Android",[m
[31m-                        modifier = Modifier.padding(innerPadding)[m
[31m-                    )[m
[32m+[m[32m                        val weatherViewModel: WeatherViewModel = viewModel()[m
[32m+[m[32m                    val state by weatherViewModel.uiState.collectAsState()[m
[32m+[m
[32m+[m[32m                    when (val current = state) {[m
[32m+[m[32m                        is WeatherUiState.Loading -> {[m
[32m+[m[32m                            Box([m
[32m+[m[32m                                modifier = Modifier[m
[32m+[m[32m                                    .fillMaxSize()[m
[32m+[m[32m                                    .padding(innerPadding),[m
[32m+[m[32m                                contentAlignment = Alignment.Center[m
[32m+[m[32m                            ) {[m
[32m+[m[32m                                CircularProgressIndicator()[m
[32m+[m[32m                            }[m
[32m+[m[32m                        }[m
[32m+[m[32m                        is WeatherUiState.Success -> {[m
[32m+[m[32m                            BentoGridScreen([m
[32m+[m[32m                                weather = current.data,[m
[32m+[m[32m                                modifier = Modifier.padding(innerPadding)[m
[32m+[m[32m                            )[m
[32m+[m[32m                        }[m
[32m+[m[32m                        is WeatherUiState.Error -> {[m
[32m+[m[32m                            Box([m
[32m+[m[32m                                modifier = Modifier[m
[32m+[m[32m                                    .fillMaxSize()[m
[32m+[m[32m                                    .padding(innerPadding),[m
[32m+[m[32m                                contentAlignment = Alignment.Center[m
[32m+[m[32m                            ) {[m
[32m+[m[32m                                Text([m
[32m+[m[32m                                    text = "Error: ${current.message}",[m
[32m+[m[32m                                    color = MaterialTheme.colorScheme.error[m
[32m+[m[32m                                )[m
[32m+[m[32m                            }[m
[32m+[m[32m                        }[m
[32m+[m[32m                    }[m
                 }[m
             }[m
         }[m
     }[m
 }[m
[31m-[m
[31m-@Composable[m
[31m-fun Greeting(name: String, modifier: Modifier = Modifier) {[m
[31m-    Text([m
[31m-        text = "Hello $name!",[m
[31m-        modifier = modifier[m
[31m-    )[m
[31m-}[m
[31m-[m
[31m-@Preview(showBackground = true)[m
[31m-@Composable[m
[31m-fun GreetingPreview() {[m
[31m-    WeatherDemoM3EUITheme {[m
[31m-        Greeting("Android")[m
[31m-    }[m
[31m-}[m
\ No newline at end of file[m
