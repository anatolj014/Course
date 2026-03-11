
package com.example.applicationcourse

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.aplicationcourse.R

class ExampleScreen { // it is not called
    @Composable
    fun ExamplesScreen() {  // it is not called
        // Первый экземпляр кнопок
        OverlappingRotatedButtons(
            button1Icon = R.drawable.ic_heart,
            button2Icon = R.drawable.ic_star,
            onButton1Click = { /* действие */ },
            onButton2Click = { /* действие */ },
            modifier = Modifier.size(150.dp)
        )

        // Второй экземпляр кнопок
        OverlappingRotatedButtons(
            initialTopButton = 2,
            buttonSize = 80.dp,
            rotationAngle = 25f,
            expendedAngle = 120f,
            offset = 15.dp,
            durationMillis = 700,
            onButton1Click = { /* действие */ },
            onButton2Click = { /* действие */ },
            button1Icon = R.drawable.settings,
            button2Icon = R.drawable.profile,
            modifier = Modifier.padding(20.dp)
        )
    }

    // Кастомный компонент для перекрывающихся вращающихся кнопок
    @Composable
    fun OverlappingRotatedButtons(
        initialTopButton: Int = 1,         // Какая кнопка сверху по умолчанию
        buttonSize: Dp = 60.dp,            // Размер кнопок
        rotationAngle: Float = 30f,        // Базовый угол поворота
        expendedAngle: Float = 90f,        // Угол между кнопками при раскрытии
        offset: Dp = 10.dp,                // Смещение от центра
        durationMillis: Int = 500,         // Длительность анимации
        onButton1Click: () -> Unit = {},   // Обработчик клика 1
        onButton2Click: () -> Unit = {},   // Обработчик клика 2
        button1Icon: Int,                  // Ресурс иконки 1
        button2Icon: Int,                  // Ресурс иконки 2
        modifier: Modifier = Modifier      // Модификатор контейнера
    ) {
        // Состояние для отслеживания активной (верхней) кнопки
        var topButton by remember { mutableStateOf(initialTopButton) }

        // Анимация угла для первой кнопки
        val button1Angle by animateFloatAsState(
            targetValue = when {
                topButton == 1 -> 0f
                else -> -expendedAngle
            },
            animationSpec = tween(durationMillis),
            label = "Button1Animation"
        )

        // Анимация угла для второй кнопки
        val button2Angle by animateFloatAsState(
            targetValue = when {
                topButton == 2 -> 0f
                else -> expendedAngle
            },
            animationSpec = tween(durationMillis),
            label = "Button2Animation"
        )

        // Контейнер для кнопок
        Box(
            modifier = modifier,
            contentAlignment = Alignment.Center
        ) {
            // Первая кнопка
            RotatableButton(
                angle = rotationAngle + button1Angle,
                offset = if (topButton == 1) 0.dp else offset,
                size = buttonSize,

                icon = painterResource(id = button1Icon),  // Используем переданный ресурс
                onClick = {
                    if (topButton != 1) topButton = 1 else onButton1Click()
                }
            )

            // Вторая кнопка
            RotatableButton(
                angle = rotationAngle + button2Angle,
                offset = if (topButton == 2) 0.dp else offset,
                size = buttonSize,
                icon = painterResource(id = button2Icon),  // Используем переданный ресурс
                onClick = {
                    if (topButton != 2) topButton = 2 else onButton2Click()
                }
            )
        }
    }

    // Компонент вращающейся кнопки
    @Composable
    fun RotatableButton(
        angle: Float,              // Текущий угол поворота
        offset: Dp,                // Смещение от центра
        size: Dp,                  // Размер кнопки
        icon: Painter,             // Иконка
        onClick: () -> Unit        // Обработчик клика
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .offset(x = offset) // Горизонтальное смещение
                .rotate(angle)      // Применение поворота
        ) {
            Image(
                painter = icon,
                contentDescription = "Кнопка",
                modifier = Modifier.size(size)
            )
        }
    }
}
