package com.aura.ai.core

import org.junit.Assert.assertTrue
import org.junit.Test

class AuraEngineTest {
    @Test fun greetingReturnsGreeting() { assertTrue(AuraEngine.reply("Hola").contains("Soy AURA")) }
    @Test fun unknownQuestionIsTransparent() { assertTrue(AuraEngine.reply("Explícame física cuántica").contains("no incluye un modelo")) }
}
