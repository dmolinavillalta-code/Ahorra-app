package es.ahorra.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import es.ahorra.app.R

/**
 * Símbolo geométrico de GOMV: segundo identificador gráfico, complementario del logotipo original ([GomvLogo]), que no
 * sustituye. El recurso `gomv_symbol` se deriva sin redibujar del archivo de origen (`brand/gomv_symbol_source.jpg`);
 * es una máscara blanca con transparencia que se tiñe con [tint] para encajar en fondos claros u oscuros.
 */
@Composable
fun GomvSymbol(size: Dp, tint: Color, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.gomv_symbol),
        contentDescription = null,
        modifier = modifier.size(size),
        colorFilter = ColorFilter.tint(tint),
    )
}
