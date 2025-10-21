package com.example.myapplication.screens
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.myapplication.ui.theme.BotaoPrimario
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.widget.Button
import android.widget.TextView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.material.icons.Icons
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import com.example.myapplication.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import com.example.myapplication.R


val CLOUD_VISION_KEY = BuildConfig.CLOUD_VISION_KEY
val SERVER_TRANSLATE_LOCAL = BuildConfig.SERVER_TRANSLATE_LOCAL

@Composable
fun Tela1(navController: NavHostController) {
    var texto by remember { mutableStateOf("") }
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var descricao by remember { mutableStateOf("") }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { capturedBitmap ->
        if (capturedBitmap != null) {
            bitmap = capturedBitmap

            scope.launch {
                descricao = detectarImagem(capturedBitmap, context)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(text = "Analisador", fontSize = 24.sp)
        Text(text = "Tire uma foto que faremos uma análise para você dos " +
                "principais elementos presentes", fontSize = 16.sp, textAlign = TextAlign.Center)
        // Botão para tirar foto
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { takePictureLauncher.launch(null) }, Modifier.width(150.dp)) {

            Image(
                painter = painterResource(id = R.drawable.camera), // nome do arquivo .png
                contentDescription = "Ícone de câmera",
                modifier = Modifier.size(30.dp),
                contentScale = ContentScale.Crop,
                colorFilter = ColorFilter.tint(Color.White)



            )
        }
        Spacer(modifier = Modifier.height(16.dp))

        bitmap?.let {
            Image(bitmap = it.asImageBitmap(), contentDescription = "Imagem capturada",
                modifier = Modifier
                    .width(200.dp)
                    .height(200.dp),
                contentScale = ContentScale.Crop )

            Spacer(modifier = Modifier.height(16.dp))
        }

        if (descricao.isNotEmpty()) {
            Text(text = "O elementos que estão na imagem são: $descricao", textAlign = TextAlign.Center)
        }

        Spacer(modifier = Modifier.height(16.dp))


    }
}


suspend fun detectarImagem(bitmap: Bitmap, context: Context): String {
    return withContext(Dispatchers.IO) {
        try {
            val byteArrayOutputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, byteArrayOutputStream)
            val base64Image = Base64.encodeToString(byteArrayOutputStream.toByteArray(), Base64.NO_WRAP)

            val json = """
                {
                  "requests":[
                    {
                      "image":{"content":"$base64Image"},
                      "features":[{"type":"LABEL_DETECTION","maxResults":5}]
                    }
                  ]
                }
            """.trimIndent()

            val url = URL("https://vision.googleapis.com/v1/images:annotate?key=${CLOUD_VISION_KEY}")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                doOutput = true
            }

            conn.outputStream.use { it.write(json.toByteArray(Charsets.UTF_8)) }

            val response = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()

            // Extrair labels (simples)
            val regex = """"description":\s*"([^"]+)"""".toRegex()

            val labels = regex.findAll(response).map { it.groupValues[1] }.toList()

            val elementosEmIngles = labels.joinToString(", ")

            traduzirTextoLibre(elementosEmIngles)



        } catch (e: Exception) {
            e.printStackTrace()
            "Erro ao detectar imagem"
        }
    }
}




class MainActivity : AppCompatActivity() {

    private lateinit var tvResult: TextView
    private lateinit var btnTakePhoto: Button
    private var currentPhotoPath: String? = null


    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            currentPhotoPath?.let { path ->
                val file = File(path)
                if (file.exists()) {
                    // Carrega bitmap de forma segura (diminuindo tamanho)
                    val bitmap = decodeSampledBitmapFromFile(path, 1280, 1280)
                    processImage(bitmap)
                } else {
                    tvResult.text = "Arquivo da foto não encontrado."
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(androidx.appcompat.R.layout.abc_screen_simple) // substitua por seu layout
        // Para facilitar, crie um layout simples com um Button e um TextView
        // aqui só para exemplo ; no seu projeto, substitua pelos IDs reais.
        tvResult = TextView(this).apply { id = android.R.id.text1; text = "Pronto" }
        btnTakePhoto = Button(this).apply { text = "Tirar foto" }

        // Você deve inflar/usar seu XML; o snippet é só ilustrativo.
        setContentView(android.R.layout.simple_list_item_1) // substitua por layout real
        addContentView(btnTakePhoto, android.view.ViewGroup.LayoutParams(
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT,
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        addContentView(tvResult, android.view.ViewGroup.LayoutParams(
            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        ))

        btnTakePhoto.setOnClickListener {
            dispatchTakePictureIntent()
        }
    }

    private fun dispatchTakePictureIntent() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        // cria arquivo temporário para a foto
        val photoFile: File? = try {
            createImageFile()
        } catch (ex: Exception) {
            null
        }
        photoFile?.also {
            val photoURI: Uri = FileProvider.getUriForFile(
                this,
                "${applicationContext.packageName}.fileprovider",
                it
            )
            intent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
            cameraLauncher.launch(intent)
        } ?: run {
            tvResult.text = "Erro ao criar arquivo da foto."
        }
    }

    private fun createImageFile(): File {
        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val storageDir: File = cacheDir
        return File.createTempFile(
            "JPEG_${timeStamp}_",
            ".jpg",
            storageDir
        ).apply {
            currentPhotoPath = absolutePath
        }
    }

    private fun processImage(bitmap: Bitmap) {
        tvResult.text = "Processando..."
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val jpegBytes = compressBitmap(bitmap, 80, 1280) // compress e resize
                val description = withContext(Dispatchers.IO) {
                    detectAndDescribeImage(CLOUD_VISION_KEY, jpegBytes)
                }
                tvResult.text = description
            } catch (e: Exception) {
                tvResult.text = "Erro: ${e.localizedMessage}"
            }
        }
    }

    // util: decodifica bitmap com downsampling
    private fun decodeSampledBitmapFromFile(path: String, reqWidth: Int, reqHeight: Int): Bitmap {
        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeFile(path, options)
        // calcula inSampleSize
        options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight)
        options.inJustDecodeBounds = false
        return BitmapFactory.decodeFile(path, options)
    }

    private fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
        val (height: Int, width: Int) = options.run { outHeight to outWidth }
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight: Int = height / 2
            val halfWidth: Int = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }

    private fun compressBitmap(bitmap: Bitmap, quality: Int, maxDim: Int): ByteArray {
        val scaled = scaleBitmapPreservingAspect(bitmap, maxDim)
        val baos = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
        return baos.toByteArray()
    }

    private fun scaleBitmapPreservingAspect(bitmap: Bitmap, maxDim: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxDim && h <= maxDim) return bitmap
        val ratio = w.toFloat() / h.toFloat()
        val newW: Int
        val newH: Int
        if (ratio > 1) { // paisagem
            newW = maxDim
            newH = (maxDim / ratio).toInt()
        } else {
            newH = maxDim
            newW = (maxDim * ratio).toInt()
        }
        return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
    }
}

/* -------------------------
   Funções de rede / Vision
   ------------------------- */

suspend fun detectAndDescribeImage(apiKey: String, imageBytes: ByteArray): String {
    // Monta JSON com LABEL_DETECTION e WEB_DETECTION
    val featureLabels = JSONObject().put("type", "LABEL_DETECTION").put("maxResults", 10)
    val featureWeb = JSONObject().put("type", "WEB_DETECTION").put("maxResults", 5)

    val encoded = Base64.encodeToString(imageBytes, Base64.NO_WRAP)
    val imageJson = JSONObject().put("content", encoded)
    val requestJson = JSONObject()
        .put("image", imageJson)
        .put("features", JSONArray().put(featureLabels).put(featureWeb))
    val root = JSONObject().put("requests", JSONArray().put(requestJson))

    val client = OkHttpClient()
    val mediaType = "application/json; charset=utf-8".toMediaType()
    val body = root.toString().toRequestBody(mediaType)
    val req = Request.Builder()
        .url("https://vision.googleapis.com/v1/images:annotate?key=$apiKey")
        .post(body)
        .build()

    client.newCall(req).execute().use { resp ->
        val respStr = resp.body?.string() ?: throw Exception("Resposta vazia")
        if (!resp.isSuccessful) {
            throw Exception("Erro API: ${resp.code} - $respStr")
        }
        return parseVisionResponseToDescription(respStr)
    }
}

fun parseVisionResponseToDescription(responseStr: String): String {
    val root = JSONObject(responseStr)
    val responses = root.optJSONArray("responses") ?: return "Nada detectado"
    if (responses.length() == 0) return "Nada detectado"

    val r0 = responses.getJSONObject(0)

    // Labels
    val labelsArr = r0.optJSONArray("labelAnnotations")
    val labelsList = mutableListOf<String>()
    if (labelsArr != null) {
        for (i in 0 until labelsArr.length()) {
            val obj = labelsArr.getJSONObject(i)
            val desc = obj.optString("description")
            val score = obj.optDouble("score", 0.0)
            if (desc.isNotBlank()) {
                // formata pontuação como porcentagem
                val pct = (score * 100).toInt()
                labelsList.add("$desc ($pct%)")
            }
        }
    }

    // Web entities (opcional, ajudam com "descrição")
    val web = r0.optJSONObject("webDetection")
    val webEntitiesList = mutableListOf<String>()
    if (web != null) {
        val entities = web.optJSONArray("webEntities")
        if (entities != null) {
            for (i in 0 until minOf(3, entities.length())) {
                val e = entities.getJSONObject(i)
                val desc = e.optString("description")
                if (desc.isNotBlank()) webEntitiesList.add(desc)
            }
        }
    }

    // Monta descrição amigável
    val sb = StringBuilder()
    if (labelsList.isNotEmpty()) {
        sb.append("Parece conter: ")
        sb.append(labelsList.joinToString(", "))
        sb.append(".")
    } else {
        sb.append("Nenhuma etiqueta confiável detectada.")
    }
    if (webEntitiesList.isNotEmpty()) {
        sb.append(" Possíveis referências: ")
        sb.append(webEntitiesList.joinToString(", "))
        sb.append(".")
    }

    return sb.toString()
}

suspend fun traduzirTextoLibre(texto: String, source: String = "en", target: String = "pt"): String {
    return withContext(Dispatchers.IO) {
        try {
            val client = OkHttpClient()
            val json = """
                {
                  "q": "$texto",
                  "source": "$source",
                  "target": "$target",
                  "format": "text"
                }
            """.trimIndent()

            val requestBody = json.toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url(SERVER_TRANSLATE_LOCAL)
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: return@withContext "Erro na tradução"

            // Parse do JSON
            val jsonObj = JSONObject(responseBody)
            jsonObj.getString("translatedText")
        } catch (e: Exception) {
            e.printStackTrace()
            "Erro na tradução"
        }
    }
}
