package com.example.calculadora

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.example.calculadora.ui.theme.CalculadoraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalculadoraTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CalculadoraCompleta(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun CalculadoraCompleta(modifier: Modifier = Modifier) {
    // --- ESTADOS DA LÓGICA ---
    var numeroNoVisor by remember { mutableStateOf("0") }
    var primeiroValor by remember { mutableStateOf(0.0) }
    var operacaoEscolhida by remember { mutableStateOf("") }
    var deveLimparTela by remember { mutableStateOf(false) }

    // --- FUNÇÕES AUXILIARES ---
    val aoDigitar: (String) -> Unit = { digito ->
        if (numeroNoVisor == "0" || deveLimparTela) {
            numeroNoVisor = digito
            deveLimparTela = false
        } else {
            numeroNoVisor += digito
        }
    }

    val aoCalcular: () -> Unit = {
        val segundoValor = numeroNoVisor.toDoubleOrNull() ?: 0.0
        val resultado = when (operacaoEscolhida) { "+" -> primeiroValor + segundoValor
            "-" -> primeiroValor - segundoValor
            "*" -> primeiroValor * segundoValor
            "/" -> if (segundoValor != 0.0) primeiroValor / segundoValor else 0.0
            else -> segundoValor
        }
        numeroNoVisor = if (resultado % 1 == 0.0) resultado.toInt().toString() else resultado.toString()
        deveLimparTela = true
    }

    // --- LAYOUT ---
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        // VISOR
        Text(
            text = numeroNoVisor,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 48.dp),
            style = MaterialTheme.typography.displayLarge,
            textAlign = TextAlign.End,
            maxLines = 1
        )

        // GRADE DE BOTÕES
        val botoes = listOf(
            listOf("7", "8", "9", "/"),
            listOf("4", "5", "6", "*"),
            listOf("1", "2", "3", "-"),
            listOf("C", "0", "=", "+")
        )

        botoes.forEach { linha ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                linha.forEach { texto ->
                    BotaoCalculadora(
                        texto = texto,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            when (texto) {
                                "C" -> {
                                    numeroNoVisor = "0"
                                    primeiroValor = 0.0
                                    operacaoEscolhida = ""
                                }
                                "=" -> aoCalcular()
                                "+", "-", "*", "/" -> {
                                    primeiroValor = numeroNoVisor.toDoubleOrNull() ?: 0.0
                                    operacaoEscolhida = texto
                                    deveLimparTela = true
                                }
                                else -> aoDigitar(texto)
                            }
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun BotaoCalculadora(texto: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    // Cores diferentes para operadores
    val corBotao = when (texto) {
        "=", "+", "-", "*", "/" -> ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        "C" -> ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        else -> ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = Color.Black)
    }

    Button(
        onClick = onClick,
        modifier = modifier.height(80.dp),
        shape = MaterialTheme.shapes.medium,
        colors = corBotao
    ) {
        Text(text = texto, style = MaterialTheme.typography.titleLarge)
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewCalculadora() {
    CalculadoraTheme {
        CalculadoraCompleta()
    }
}