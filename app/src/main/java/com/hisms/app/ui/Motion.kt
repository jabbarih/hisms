package com.hisms.app.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith

/** The one easing used across the app: the CSS "ease" curve. */
val EasyEase = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)
private const val EASY_MS = 260

/** Slide up and fade in (menus, buttons, popups). */
val easyEnter: EnterTransition =
    slideInVertically(tween(EASY_MS, easing = EasyEase)) { it / 4 } +
        fadeIn(tween(EASY_MS, easing = EasyEase))

/** Slide down and fade out. */
val easyExit: ExitTransition =
    slideOutVertically(tween(EASY_MS, easing = EasyEase)) { it / 4 } +
        fadeOut(tween(EASY_MS, easing = EasyEase))

/** Screens slide sideways and fade when the route changes. */
fun <S> AnimatedContentTransitionScope<S>.easyRoute(): ContentTransform =
    (slideInHorizontally(tween(EASY_MS, easing = EasyEase)) { it / 6 } +
        fadeIn(tween(EASY_MS, easing = EasyEase))) togetherWith
        (slideOutHorizontally(tween(EASY_MS, easing = EasyEase)) { -it / 6 } +
            fadeOut(tween(EASY_MS, easing = EasyEase)))
