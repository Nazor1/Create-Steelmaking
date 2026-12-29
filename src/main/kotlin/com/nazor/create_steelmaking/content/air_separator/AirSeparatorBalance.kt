/*
 * Create: Steelmaking
 * Copyright (c) 2026 Nazor. MIT License, see LICENSE.md
 */

package com.nazor.create_steelmaking.content.air_separator

/**
 * Placeholder values until steel recipes exist.
 *
 *     RPM | oxygen | nitrogen | stress
 *      32 | 1 mB/t |   4 mB/t |  256 SU
 *     128 | 4 mB/t |  16 mB/t | 1024 SU
 *     256 | 8 mB/t |  32 mB/t | 2048 SU
 */
object AirSeparatorBalance {
    /** mB/t per RPM */
    const val OXYGEN_PER_RPM = 1f / 32f

    /** Air is 78% nitrogen, 21% oxygen */
    const val NITROGEN_PER_OXYGEN = 4f

    /** SU per RPM, same as the Crushing Wheel */
    const val STRESS_IMPACT = 8.0

    /** mB per gas */
    const val TANK_CAPACITY = 1000
}
