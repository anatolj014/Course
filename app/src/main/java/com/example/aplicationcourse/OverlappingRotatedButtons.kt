

package com.example.aplicationcourse

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex

// Выносим sealed class на верхний уровень, чтобы исправить ошибки
sealed class ButtonState {
    object Collapsed : ButtonState()  // Обе кнопки видны частично (свернутое состояние)
    data class Expanded(val selectedId: Int) : ButtonState()  // Одна кнопка развернута (выбрана)
}

// Основной компонент для перекрывающихся кнопок с анимацией вращения
@Composable
fun OverlappingRotatedButton(
    modifier: Modifier = Modifier,
    initialTopButton: Int = 1,         // Какая кнопка изначально сверху (1 или 2)
    buttonSize: Dp = 64.dp,            // Размер обеих кнопок
    rotationAngle: Float = 30f,        // Угол поворота в свернутом состоянии
    expandedAngle: Float = 90f,        // Угол поворота невыбранной кнопки в развернутом состоянии
    offset: Dp = 10.dp,                // Смещение для создания эффекта перекрытия
    durationMillis: Int = 500,         // Длительность анимации в миллисекундах
    onButton1Click: () -> Unit = {},   // Обработчик клика по первой кнопке
    onButton2Click: () -> Unit = {},   // Обработчик клика по второй кнопке
    button1Icon: Int,                  // Ресурс иконки для первой кнопки
    button2Icon: Int                   // Ресурс иконки для второй кнопки
) {
    // Текущее состояние композиции (свернутое или развернутое)
    var state by remember { mutableStateOf<ButtonState>(ButtonState.Collapsed) }

    // Анимированное значение угла поворота для первой кнопки
    val rotation1 by animateFloatAsState(
        targetValue = when (state) {
            // В свернутом состоянии: повернута на -rotationAngle
            ButtonState.Collapsed -> -rotationAngle

            // В развернутом состоянии:
            is ButtonState.Expanded -> {
                // Если эта кнопка выбрана - поворачиваем в 0° (ровно)
                if ((state as ButtonState.Expanded).selectedId == 1) 0f
                // Иначе поворачиваем на expandedAngle (скрываем)
                else expandedAngle
            }
        },
        animationSpec = tween(durationMillis) // Настройки анимации
    )

    // Анимированное значение угла поворота для второй кнопки
    val rotation2 by animateFloatAsState(
        targetValue = when (state) {
            // В свернутом состоянии: повернута на +rotationAngle
            ButtonState.Collapsed -> rotationAngle

            // В развернутом состоянии:
            is ButtonState.Expanded -> {
                // Если эта кнопка выбрана - поворачиваем в 0°
                if ((state as ButtonState.Expanded).selectedId == 2) 0f
                // Иначе поворачиваем на -expandedAngle
                else -expandedAngle
            }
        },
        animationSpec = tween(durationMillis) // Настройки анимации
    )
    // Обработка кликов
    // Z-индекс для управления порядком отрисовки (какая кнопка сверху)
    val zIndex1 = when (state) {
        // В свернутом состоянии: если задана как верхняя
        ButtonState.Collapsed -> if (initialTopButton == 1) 1f else 0f

        // В развернутом состоянии: если выбрана - наверх
        is ButtonState.Expanded -> if ((state as ButtonState.Expanded).selectedId == 1) 1f else 0f
    }

    // Z-индекс для второй кнопки (противоположный первой)
    val zIndex2 = when (state) {
        ButtonState.Collapsed -> if (initialTopButton == 2) 1f else 0f
        is ButtonState.Expanded -> if ((state as ButtonState.Expanded).selectedId == 2) 1f else 0f
    }


// Контейнер для кнопок
    Box(modifier = modifier) {
        Image(
            painter = painterResource(id = button1Icon),
            contentDescription = "Button 1",
            modifier = Modifier
                .zIndex(zIndex1)
                .size(buttonSize)
                .align(Alignment.Center)
                .offset(x = -offset, y = -offset)
                .graphicsLayer(rotationZ = rotation1)
                .clickable { // Обработка кликов
                    when (state) {
                        // В свернутом состоянии - разворачиваем вторую кнопку
                        ButtonState.Collapsed -> {
                            state = ButtonState.Expanded(2)
                            onButton1Click() // Вызываем обработчик клика
                        }
                        // В развернутом состоянии:
                        is ButtonState.Expanded -> {
                            // Если кликнули на активную кнопку - сворачиваем
                            if ((state as ButtonState.Expanded).selectedId == 1) {
                                state = ButtonState.Collapsed
                                onButton1Click() // Вызываем обработчик клика
                            }
                        }
                    }
                }
        )
    }
    Image(
        painter = painterResource(id = button2Icon),
        contentDescription = "Button 2",
        modifier = Modifier
            .zIndex(zIndex2)
            .size(buttonSize)
           // .align(Alignment.Center)
            .offset(x = offset, y = offset)
            .graphicsLayer(rotationZ = rotation2)
            .clickable { // Обработка кликов
                when (state) {
                    // В свернутом состоянии - разворачиваем вторую кнопку
                    ButtonState.Collapsed -> {
                        state = ButtonState.Expanded(2)
                        onButton2Click() // Вызываем обработчик клика
                    }
                    // В развернутом состоянии:
                    is ButtonState.Expanded -> {
                        // Если кликнули на активную кнопку - сворачиваем
                        if ((state as ButtonState.Expanded).selectedId == 2) {
                            state = ButtonState.Collapsed
                            onButton2Click() // Вызываем обработчик клика
                        }
                    }
                }
            }
    )
}


