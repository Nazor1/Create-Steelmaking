/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

package com.nazor.create_steelmaking

/**
 * This interface allows you to define platform specific code, and call it in
 */
interface ModPlatform {
    fun getModLoader(): String
    fun isModLoaded(id: String): Boolean
}