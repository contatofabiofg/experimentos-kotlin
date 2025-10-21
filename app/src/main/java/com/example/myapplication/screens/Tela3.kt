package com.example.myapplication.screens
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

@Composable
fun Tela3(navController: NavHostController) {

    // COMPONENTE WRAPPER SIMPLES
    @Composable
    fun ComponenteWraper(content: @Composable () -> Unit) {
        Card(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(6.dp)
        ) {

            Box(
                modifier = Modifier
                    .padding(16.dp)
            ) {
                content()
            }
        }
    }

    ComponenteWraper {
        Text(text = "Composable Filho")
    }


    //COMPONENTE WRAPPER COM SLOTS NOMEADOS
    @Composable
    fun ComponenteWraperComSlots(
        header: @Composable (() -> Unit)? = null,
        body: @Composable (() -> Unit)? = null,
        footer: @Composable (() -> Unit)? = null,
        modifier: Modifier = Modifier
    ) {
        Card(
            modifier = modifier
                .padding(12.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(6.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {

                header?.let {
                    it()
                    Spacer(Modifier.height(8.dp))
                }

                body?.let {
                    it()
                    Spacer(Modifier.height(8.dp))
                }

                footer?.let {
                    Spacer(Modifier.height(8.dp))
                    it()
                }
            }
        }
    }

    ComponenteWraperComSlots(
        header = {
            Text("Bem-vindo", style = MaterialTheme.typography.titleLarge)
        },
        body = {
            Text("Esse é um exemplo de Componente Wrapper com múltiplos slots nomeados.")
        },
        footer = {
            Button(onClick = { /* ação */ }) {
                Text("Entendido")
            }
        }
    )
}
