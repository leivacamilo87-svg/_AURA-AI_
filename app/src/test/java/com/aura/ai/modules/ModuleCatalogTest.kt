package com.aura.ai.modules

import org.junit.Assert.assertTrue
import org.junit.Test

class ModuleCatalogTest {
    @Test fun catalogHasUniqueIds() {
        val ids = ModuleCatalog.all.map { it.id }
        assertTrue(ids.size == ids.toSet().size)
    }
    @Test fun catalogIsNotMisrepresentedAsFullyComplete() {
        assertTrue(ModuleCatalog.all.any { it.state == ModuleState.NOT_IMPLEMENTED })
        assertTrue(ModuleCatalog.all.any { it.state == ModuleState.INTEGRATION_REQUIRED })
    }
}
