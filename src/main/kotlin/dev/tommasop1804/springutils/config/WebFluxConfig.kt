/*
 * Copyright © 2026 Tommaso Pastorelli (TommasoP1804) | Spring-Utils
 */

package dev.tommasop1804.springutils.config

import dev.tommasop1804.kutils.classes.coding.*
import org.springframework.context.annotation.Configuration
import org.springframework.http.codec.ServerCodecConfigurer
import org.springframework.http.codec.json.JacksonJsonDecoder
import org.springframework.http.codec.json.JacksonJsonEncoder
import org.springframework.web.reactive.config.WebFluxConfigurer
import tools.jackson.databind.DeserializationContext
import tools.jackson.databind.deser.std.FromStringDeserializer
import tools.jackson.databind.module.SimpleModule
import tools.jackson.databind.ser.std.ToStringSerializer
import kotlin.uuid.Uuid

@Configuration
class WebFluxConfig : WebFluxConfigurer {
    override fun configureHttpMessageCodecs(configurer: ServerCodecConfigurer) {
        val objectMapper = Json.MAPPER.rebuild()
            .addModule(SimpleModule().apply {
                addSerializer(Json::class.java, Json.Serializer())
                addDeserializer(Json::class.java, Json.Deserializer())
            }).addModule(SimpleModule("KotlinUuidModule").apply {
                addSerializer(Uuid::class.java, ToStringSerializer.instance)
                addDeserializer(
                    Uuid::class.java,
                    object : FromStringDeserializer<Uuid>(Uuid::class.java) {
                        override fun _deserialize(value: String, ctxt: DeserializationContext): Uuid =
                            Uuid.parse(value)
                    }
                )
            }).build()!!
        configurer.defaultCodecs().jacksonJsonEncoder(JacksonJsonEncoder(objectMapper))
        configurer.defaultCodecs().jacksonJsonDecoder(JacksonJsonDecoder(objectMapper))
    }
}