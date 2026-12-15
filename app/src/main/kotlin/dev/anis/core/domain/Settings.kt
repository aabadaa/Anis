package dev.anis.core.domain

data class Settings(
    val haptics: Boolean = true,
    val autoAdvance: Boolean = true,
    /** Count with one pinch instead of two, on watches where Anis detects the pinch itself. */
    val singlePinch: Boolean = false,
    val pinchSensitivity: Int = Sensitivity.DEFAULT,
)
