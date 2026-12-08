package uk.ac.chester.fuelaround.domain.models

import androidx.compose.ui.graphics.Color

enum class PriceBracket {
    LOW, MID, HIGH;
    fun colour(defaultColour: Color) : Color {
        return when (this){
            LOW -> Color.Green
            MID -> defaultColour
            HIGH -> Color.Red
        }
    }
}
