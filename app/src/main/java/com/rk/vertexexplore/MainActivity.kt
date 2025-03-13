package com.rk.vertexexplore

import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.lifecycleScope
import com.google.firebase.Firebase
import com.google.firebase.vertexai.type.ImagenAspectRatio
import com.google.firebase.vertexai.type.ImagenGenerationConfig
import com.google.firebase.vertexai.type.ImagenImageFormat
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import com.google.firebase.vertexai.type.PublicPreviewAPI
import com.google.firebase.vertexai.vertexAI
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.rk.vertexexplore.ui.theme.VertexExploreTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    @OptIn(PublicPreviewAPI::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()




        setContent {
            VertexExploreTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    var isLoading by remember { mutableStateOf(false) }
                    var bitmap: Bitmap? by remember { mutableStateOf(null) }



                    var inputFiled = rememberSaveable { mutableStateOf("") }
                    val defaultBitmap = remember {
                        val drawable = ContextCompat.getDrawable(
                            this@MainActivity,
                            R.drawable.ic_launcher_background
                        )
                        if (drawable is BitmapDrawable) {
                            drawable.bitmap
                        } else {
                            Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize()
                    ) {


                        if (isLoading == true) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        } else {
                            Image(
                                bitmap = (bitmap ?: defaultBitmap).asImageBitmap(),
                                contentDescription = "image from api",
                                contentScale = ContentScale.Fit
                            )
                        }


                        Column(
                            modifier = Modifier
                                .padding(10.dp)
                                .fillMaxWidth()
                                .align(alignment = Alignment.BottomEnd)
                        ) {

                            TextField(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .wrapContentHeight(),
                                value = inputFiled.value,
                                onValueChange = { newText -> inputFiled.value = newText },
                                label = {
                                    Text("Enter the prompt")
                                },
                            )

                            Button(
                                modifier = Modifier
                                    .wrapContentSize()
                                    .align(alignment = Alignment.CenterHorizontally),
                                onClick = {
                                    isLoading = true
                                    lifecycleScope.launch {
                                        bitmap = initializeFirebase(inputFiled.value)
                                        isLoading = false
                                    }
                                }) {
                                Text("Submit")
                            }

                        }


                    }


                }
            }
        }
    }
}


@OptIn(PublicPreviewAPI::class)
suspend fun initializeFirebase(value: String): Bitmap? {
    /*val generativeModel = Firebase.vertexAI.generativeModel("gemini-2.0-flash")

    val prompt = "Write a story about a magic backpack."
    val response = generativeModel.generateContent(prompt)
    print(response.text)*/


    val imagenModel = Firebase.vertexAI.imagenModel(
        modelName = "imagen-3.0-generate-002",
        generationConfig = ImagenGenerationConfig(
            negativePrompt = "frogs",
            numberOfImages = 1,
            aspectRatio = ImagenAspectRatio.LANDSCAPE_16x9,
            imageFormat = ImagenImageFormat.jpeg(compressionQuality = 100),
            addWatermark = false
        )
    )

    val imageResponse = imagenModel.generateImages(
        prompt = value,
    )
    val image = imageResponse.images.firstOrNull()
    val bitmapImage = image?.asBitmap()

    return bitmapImage
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier, bitmap: Bitmap?) {
    Text(
        text = "Hello $name!",
        modifier = modifier,
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    VertexExploreTheme {
        Greeting("Android", Modifier, null)
    }
}
