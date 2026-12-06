/*
 * Copyright © 2026 Tommaso Pastorelli (TommasoP1804) | Spring-Utils
 */

package dev.tommasop1804.springutils.config

import com.fasterxml.jackson.databind.Module
import dev.tommasop1804.kutils.*
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import tools.jackson.databind.JacksonModule

@Configuration
class JacksonConfig {
    @Bean
    fun kotlinUuidModule(): JacksonModule = KOTLIN_UUID_MODULE

    @Bean
    fun oldKotlinUuidModule(): Module = KOTLIN_UUID_OLD_MODULE
}