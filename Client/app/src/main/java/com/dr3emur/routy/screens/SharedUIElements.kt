package com.dr3emur.routy.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dr3emur.routy.RoutyPasswordValidator
import com.dr3emur.routy.RoutyVerdeBosco

@Composable
fun IndicatoreSicurezzaPassword(
    password: String,
    modifier: Modifier = Modifier
) {
    if (password.isEmpty()) return

    val analisi = remember(password) { RoutyPasswordValidator.analizza(password) }
    val coloreBarra = when {
        !analisi.nessunSpazio || analisi.requisitiSoddisfatti <= 2 -> MaterialTheme.colorScheme.error
        analisi.requisitiSoddisfatti <= 4 -> Color(0xFFD9822B) // Ambra
        else -> RoutyVerdeBosco
    }

    val requisiti = listOf(
        "8+ caratteri" to analisi.haLunghezzaMinima,
        "Maiuscola (A-Z)" to analisi.haMaiuscola,
        "Minuscola (a-z)" to analisi.haMinuscola,
        "Numero (0-9)" to analisi.haNumero,
        "Simbolo (!@#$)" to analisi.haCarattereSpeciale
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Sicurezza password",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = analisi.etichettaSicurezza,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = coloreBarra
            )
        }

        LinearProgressIndicator(
            progress = { analisi.progressoSicurezza },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = coloreBarra,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        // Griglia compatta a 2 colonne dei 5 requisiti
        requisiti.chunked(2).forEach { coppia ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                coppia.forEach { (etichetta, soddisfatto) ->
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (soddisfatto) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (soddisfatto) RoutyVerdeBosco else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = etichetta,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (soddisfatto) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (coppia.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}