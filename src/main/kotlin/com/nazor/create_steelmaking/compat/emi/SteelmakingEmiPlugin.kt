package com.nazor.create_steelmaking.compat.emi

import com.nazor.create_steelmaking.HiddenContent
import com.nazor.create_steelmaking.SteelmakingFluids
import dev.emi.emi.api.EmiEntrypoint
import dev.emi.emi.api.EmiPlugin
import dev.emi.emi.api.EmiRegistry
import dev.emi.emi.api.stack.EmiStack

@EmiEntrypoint
class SteelmakingEmiPlugin : EmiPlugin {
    // EMI lists every registered fluid
    override fun register(registry: EmiRegistry) {
        if (HiddenContent.isNitrogenVisible) return
        registry.removeEmiStacks(EmiStack.of(SteelmakingFluids.NITROGEN.get().source))
    }
}
