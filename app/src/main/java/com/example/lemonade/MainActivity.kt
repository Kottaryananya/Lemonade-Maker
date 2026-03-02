package com.example.lemonade

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lemonade.ui.theme.LemonadeTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import nl.dionsegijn.konfetti.compose.KonfettiView
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LemonadeTheme {
                LemonApp()
            }
        }
    }
}

@Composable
fun LemonApp() {

    // Current step (1–4)
    var currentStep by remember { mutableStateOf(1) }

    // Number of squeezes required
    var lemonSize by remember { mutableStateOf(0) }

    // Controls squeeze animation
    var isSqueezing by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    var parties by remember { mutableStateOf<List<Party>>(emptyList()) }
    val haptic = LocalHapticFeedback.current

    // Background color animation
    val bgColor by animateColorAsState(
        targetValue = when (currentStep) {
            1 -> Color(0xFFC3E9FF)
            2 -> Color(0xFFFFF0B3)
            3 -> Color(0xFFDFFFA1)
            else -> Color(0xFFF0F0F0)
        },
        animationSpec = spring(stiffness = Spring.StiffnessVeryLow),
        label = "bgColor"
    )

    // Animated scale value
    val scale by animateFloatAsState(
        targetValue = if (isSqueezing) 0.85f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy
        ),
        label = "lemonScale"
    )

    var targetRotation by remember { mutableStateOf(0f) }
    val rotation by animateFloatAsState(
        targetValue = targetRotation,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy
        ),
        label = "lemonRotation"
    )

    // Animation for images falling into place
    val fallAnimatable = remember { Animatable(0f) }
    LaunchedEffect(currentStep) {
        if (currentStep == 3) {
            parties = listOf(
                Party(
                    speed = 0f,
                    maxSpeed = 15f,
                    damping = 0.9f,
                    spread = 360,
                    colors = listOf(0xfce18a, 0xff726d, 0xf4306d, 0xb48def),
                    position = Position.Relative(0.5, 0.3),
                    emitter = Emitter(duration = 100, TimeUnit.MILLISECONDS).max(100)
                )
            )
            delay(1500)
            parties = emptyList()
        }
        fallAnimatable.snapTo(0f)
        if (currentStep in 2..4) {
            fallAnimatable.animateTo(
                1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
    }
    val translationY = (fallAnimatable.value - 1f) * 800f

    val borderColor = Color(105, 205, 216)

    Box(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = bgColor
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Lemonade Maker",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                Spacer(Modifier.height(32.dp))

                when (currentStep) {

                    // STEP 1: Select lemon
                    1 -> {
                        LemonTextAndImage(
                            text = stringResource(R.string.lemon_select),
                            imageRes = R.drawable.lemon_tree,
                            contentDesc = stringResource(R.string.lemon_tree_content_description),
                            borderColor = borderColor
                        ) {
                            currentStep = 2
                            lemonSize = (2..6).random()
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    }

                    // STEP 2: Squeeze lemon (ANIMATED)
                    2 -> {
                        LemonTextAndImage(
                            text = stringResource(R.string.lemon_squeeze),
                            imageRes = R.drawable.lemon_squeeze,
                            contentDesc = stringResource(R.string.lemon_content_description),
                            borderColor = borderColor,
                            imageScale = scale,
                            imageRotation = rotation,
                            imageTranslationY = translationY
                        ) {

                            isSqueezing = true
                            lemonSize--
                            targetRotation += ((-25..25).random()).toFloat()
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)

                            if (lemonSize == 0) {
                                currentStep = 3
                                targetRotation = 0f
                            }

                            // Reset animation quickly
                            coroutineScope.launch {
                                delay(150)
                                isSqueezing = false
                            }
                        }
                    }

                    // STEP 3: Drink lemonade
                    3 -> {
                        LemonTextAndImage(
                            text = stringResource(R.string.lemon_drink),
                            imageRes = R.drawable.lemon_drink,
                            contentDesc = stringResource(R.string.lemonade_content_description),
                            borderColor = borderColor,
                            imageTranslationY = translationY
                        ) {
                            currentStep = 4
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    }

                    // STEP 4: Restart
                    4 -> {
                        LemonTextAndImage(
                            text = stringResource(R.string.lemon_restart),
                            imageRes = R.drawable.lemon_restart,
                            contentDesc = stringResource(R.string.empty_glass_content_description),
                            borderColor = borderColor,
                            imageTranslationY = translationY
                        ) {
                            currentStep = 1
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    }
                }
            }
        }
        KonfettiView(
            modifier = Modifier.fillMaxSize(),
            parties = parties
        )
    }
}

@Composable
fun LemonTextAndImage(
    text: String,
    imageRes: Int,
    contentDesc: String,
    borderColor: Color,
    imageScale: Float = 1f,
    imageRotation: Float = 0f,
    imageTranslationY: Float = 0f,
    onImageClick: () -> Unit
) {

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = text,
            fontSize = 18.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Image(
            painter = painterResource(id = imageRes),
            contentDescription = contentDesc,
            modifier = Modifier
                .graphicsLayer(
                    scaleX = imageScale,
                    scaleY = imageScale,
                    rotationZ = imageRotation,
                    translationY = imageTranslationY
                )
                .clip(RoundedCornerShape(4.dp))
                .border(
                    width = 2.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(4.dp)
                )
                .clickable { onImageClick() }
                .padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LemonPreview() {
    LemonadeTheme {
        LemonApp()
    }
}
