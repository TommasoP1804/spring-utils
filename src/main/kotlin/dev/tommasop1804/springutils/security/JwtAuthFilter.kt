/*
 * Copyright © 2026 Tommaso Pastorelli (TommasoP1804) | Spring-Utils
 */

package dev.tommasop1804.springutils.security

import dev.tommasop1804.kutils.DataMap
import dev.tommasop1804.kutils.Instant
import dev.tommasop1804.kutils.annotations.*
import dev.tommasop1804.kutils.classes.coding.*
import dev.tommasop1804.kutils.classes.security.*
import dev.tommasop1804.kutils.classes.web.*
import dev.tommasop1804.kutils.onBefore
import dev.tommasop1804.kutils.onNotNull
import dev.tommasop1804.kutils.orNullIfBlank
import dev.tommasop1804.kutils.toUri
import dev.tommasop1804.kutils.tryOrNull
import dev.tommasop1804.springutils.*
import dev.tommasop1804.springutils.exception.*
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.core.env.Environment
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import kotlin.text.startsWith

/**
 * A filter for handling JWT-based authentication in a Spring web application.
 *
 * This filter intercepts incoming HTTP requests, extracts the JWT token from the
 * specified request header, validates its structure and content, and sets the
 * authentication context accordingly. The filter rejects requests with invalid
 * or expired tokens and assigns appropriate roles to the authenticated user
 * based on the token's payload.
 *
 * This filter extends `OncePerRequestFilter` to ensure it is executed only once
 * per request dispatch.
 *
 * Authentication Workflow:
 * - Reads the JWT token from the specified request header.
 * - Verifies the token structure and content, including expiration validation.
 * - Extracts user roles from the token based on configurable settings.
 * - Constructs a `UsernamePasswordAuthenticationToken` for the user and sets it
 *   in the `SecurityContextHolder` for downstream request processing.
 *
 * Error Handling:
 * Throws `UnauthorizedException` if the token is missing, expired, or invalid.
 *
 * @since 5.3.0
 * @author Tommaso Pastorelli
 */
@Component
class JwtAuthFilter(private val environment: Environment) : OncePerRequestFilter() {
    @OptIn(Beta::class)
    @Suppress("UNCHECKED_CAST")
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        chain: FilterChain
    ) {
        request.getHeader(environment.getPropertyOrDefault("spring-utils.security.jwt-header") { HttpHeader.AUTHORIZATION })
            ?.takeIf { it.startsWith("Bearer ") }
            ?.let { token -> tryOrNull { Jwt(token) }?.also { jwt -> jwt.pl_expiration.onNotNull {
                it.onBefore(Instant()) {
                    response.status = HttpStatus.Unauthorized.value
                    val simple = environment.getPropertyOrDefault("spring-utils.exceptions.body") { "RFC" } == "RFC"
                    val internalErrorCode = environment.getProperty("spring-utils.exceptions.internal-error-code.token-expired")
                    val body = if (simple) SimpleErrorResponse(
                        HttpStatus.Unauthorized.reasonPhrase,
                        "Token expired",
                        internalErrorCode
                    ).toJson() else ProblemDetail(
                        HttpStatus.Unauthorized.reasonPhrase,
                        HttpStatus.Unauthorized,
                        request.requestURI.toUri()(),
                        detail = "Token expired",
                        internalErrorCode = internalErrorCode
                    ).toJson()
                    val accept = request.getHeader(HttpHeader.ACCEPT)
                    response.contentType = when (accept) {
                        MediaType.APPLICATION_JSON.toString() -> MediaType.APPLICATION_JSON
                        MediaType.APPLICATION_XML.toString(), MediaType.TEXT_XML.toString() -> MediaType.APPLICATION_XML
                        MediaType.APPLICATION_YAML.toString() -> MediaType.APPLICATION_YAML
                        else -> MediaType.APPLICATION_JSON
                    }.toString()
                    response.outputStream.write(when (accept) {
                        MediaType.APPLICATION_XML.toString(), MediaType.TEXT_XML.toString() -> body.toXml("error").toString().toByteArray()
                        MediaType.APPLICATION_YAML.toString() -> body.toYaml().toString().toByteArray()
                        else -> body.toString().toByteArray()
                    })
                    return
                }
            } } }?.let { token ->
                val authorities = (if (environment.getPropertyOrDefault("spring-utils.security.roles.from-realm") { false.toString() }.toBoolean())
                    token.pl_kc_realmAccessRoles
                else ((token.payload["resource_access"] as? DataMap)?.get(
                    environment.getProperty("spring-utils.security.roles.from-resource")
                ) as? DataMap)?.get("roles") as? List<String>).orEmpty()
                    .map(::SimpleGrantedAuthority)

                UsernamePasswordAuthenticationToken(token.pl_kc_preferredUsername?.orNullIfBlank() ?: token.pl_subject!!, null, authorities)
                    .apply { details = WebAuthenticationDetailsSource().buildDetails(request) }
                    .also { SecurityContextHolder.getContext().authentication = it }
            }

        chain.doFilter(request, response)
    }
}