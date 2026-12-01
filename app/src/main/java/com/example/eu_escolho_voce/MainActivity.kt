package com.example.fpsflashcards

import android.os.Build.VERSION.SDK_INT
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.ImageLoader
import coil.compose.rememberAsyncImagePainter
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.request.ImageRequest

data class TechCard(
    val id: Int,
    val title: String,
    val game: String,
    val gifResId: Int,
    val tip: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    FpsFlashcardApp(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun FpsFlashcardApp(modifier: Modifier = Modifier) {
    val deck = remember {
        listOf(
            TechCard(
                id = 1,
                title = "Button Combo",
                game = "Halo 2",
                gifResId = R.raw.halo2_button_combo,
                tip = "Corte o tempo de animação combinando botões rapidamente (como B-X-B para cancelar recuperação do soco ou R-X-Y-Y para acelerar disparos) no ritmo exato do frame."
            ),
            TechCard(
                id = 2,
                title = "Sword Flying",
                game = "Halo 2",
                gifResId = R.raw.halo2_sword_flying,
                tip = "Mire com a Energy Sword até o retículo ficar vermelho em um inimigo distante, aperte o gatilho e troque rapidamente de arma antes do lunge terminar para voar até o alvo."
            ),
            TechCard(
                id = 3,
                title = "Super Bounce",
                game = "Halo",
                gifResId = R.raw.halo_super_bounce,
                tip = "Agache no momento exato em que o personagem encosta em superfícies inclinadas ou quinas específicas do mapa para acumular velocidade vertical e alcançar áreas altas."
            ),
            TechCard(
                id = 4,
                title = "Grenade Jump",
                game = "Halo (Série)",
                gifResId = R.raw.halo_grenade_jump,
                tip = "Posicione-se sobre uma granada de fragmentação no chão, pule e detone/deixe explodir no timing certo usando o impulso da explosão para ganhar altura."
            ),
            TechCard(
                id = 5,
                title = "Rocket Jump",
                game = "Vários jogos (TF2, Quake, Doom)",
                gifResId = R.raw.rocket_jump,
                tip = "Olhe para o chão ou parede próxima, pule e atire com o foguete logo em seguida usando o coice da explosão para impulsionar o personagem para longe ou para o alto."
            ),
            TechCard(
                id = 6,
                title = "Bunny Hopping",
                game = "Vários jogos (CS, Quake, Titanfall)",
                gifResId = R.raw.bunny_hopping,
                tip = "Encadeie pulos logo ao tocar o chão enquanto alterna direção (A + mouse para esquerda, D + mouse para direita) no ar para manter e ganhar momentum sem perder velocidade."
            ),
            TechCard(
                id = 7,
                title = "Skiing",
                game = "Tribes",
                gifResId = R.raw.tribes_skiing,
                tip = "Segure o botão de esquiar assim que encostar no chão e acompanhe as descidas do terreno para deslizar sem atrito e ganhar altíssima velocidade."
            ),
            TechCard(
                id = 8,
                title = "Slam Storage",
                game = "ULTRAKILL",
                gifResId = R.raw.slam_storage,
                tip = "Inicie um Slam no ar e, pouco antes de tocar o chão, faça um Dash ou Slide para guardar a carga da queda e liberá-la depois em um salto explosivo."
            ),
            TechCard(
                id = 9,
                title = "Projectile Boost",
                game = "ULTRAKILL",
                gifResId = R.raw.projectile_boost,
                tip = "Dispare com a Shotgun e dê um soco (F) no projétil logo na saída do cano para transformá-lo em uma explosão de alta velocidade e dano."
            ),
            TechCard(
                id = 10,
                title = "Dropshot",
                game = "Call of Duty",
                gifResId = R.raw.cod_dropshot,
                tip = "Deite-se (prone) no meio de uma troca de tiros para baixar sua hitbox de cabeça e surpreender a mira do oponente."
            ),
            TechCard(
                id = 11,
                title = "Slide Cancel",
                game = "Call of Duty",
                gifResId = R.raw.cod_slide_cancel,
                tip = "Inicie um slide e corte a animação logo em seguida (com pulo, sprint ou troca de ação) para resetar o cooldown do Tac Sprint e manter a mobilidade."
            ),
            TechCard(
                id = 12,
                title = "Animation Cancel",
                game = "Vários jogos (ex.: DOOM Eternal)",
                gifResId = R.raw.animation_cancel,
                tip = "Interrompa a finalização lenta de uma ação (como recarga, troca de arma ou melee) usando outra ação permitida pelo jogo, como Dash, Weapon Wheel ou Quick Swap."
            )
        )
    }

    var currentCard by remember { mutableStateOf<TechCard?>(null) }
    var isFlipped by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        FlashcardView(
            card = currentCard,
            isFlipped = isFlipped,
            onCardClick = {
                if (currentCard != null) {
                    isFlipped = !isFlipped
                }
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val pool = if (deck.size > 1 && currentCard != null) {
                    deck.filter { it.id != currentCard!!.id }
                } else {
                    deck
                }
                currentCard = pool.random()
                isFlipped = false
            }
        ) {
            Text(
                text = if (currentCard == null) "Sortear carta" else "Sortear outra"
            )
        }
    }
}

@Composable
fun FlashcardView(
    card: TechCard?,
    isFlipped: Boolean,
    onCardClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(380.dp)
            .clickable(enabled = card != null, onClick = onCardClick),
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 4.dp,
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                card == null -> {
                    Text(
                        text = "Baralho FPS pronto!\nClique em \"Sortear carta\" para puxar uma tech ou glitch.",
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )
                }

                !isFlipped -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = card.game.uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = card.title,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = "Toque na carta para virar e ver o GIF",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${card.title} • ${card.game}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        GifPlayer(
                            gifResId = card.gifResId,
                            contentDescription = "GIF de ${card.title} em ${card.game}",
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = card.tip,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GifPlayer(
    gifResId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val imageLoader = remember {
        ImageLoader.Builder(context)
            .components {
                if (SDK_INT >= 28) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .build()
    }
    val painter = rememberAsyncImagePainter(
        model = ImageRequest.Builder(context)
            .data(gifResId)
            .build(),
        imageLoader = imageLoader
    )

    Image(
        painter = painter,
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun FpsFlashcardAppPreview() {
    MaterialTheme {
        FpsFlashcardApp()
    }
}