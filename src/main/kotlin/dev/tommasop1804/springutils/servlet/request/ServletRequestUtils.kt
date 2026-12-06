/*
 * Copyright © 2026 Tommaso Pastorelli (TommasoP1804) | Spring-Utils
 */

@file:JvmName("ServletResponseUtilsKt")
@file:Since("1.0.0")
@file:Suppress("unused", "FunctionName", "FunctionName", "UNCHECKED_CAST", "RETURN_VALUE_NOT_USED",
    "UastIncorrectHttpHeaderInspection"
)
@file:MustUseReturnValues

package dev.tommasop1804.springutils.servlet.request

import dev.tommasop1804.kutils.*
import dev.tommasop1804.kutils.annotations.*
import dev.tommasop1804.kutils.classes.web.*
import jakarta.servlet.http.HttpServletRequest
import org.springframework.web.context.request.RequestContextHolder
import org.springframework.web.context.request.ServletRequestAttributes

/**
 * Retrieves the current `ServletRequestAttributes` instance from the `RequestContextHolder`.
 *
 * This property provides access to the attributes of the current HTTP request in a web
 * context. It casts the result from `RequestContextHolder.getRequestAttributes()` to
 * `ServletRequestAttributes`.
 *
 * @throws ClassCastException if the current request attributes cannot be cast to
 * `ServletRequestAttributes`. Ensure that the caller is within a Spring web context.
 * @return The `ServletRequestAttributes` associated with the current request.
 * @since 5.3.0
 */
val attributes
    get() = RequestContextHolder.getRequestAttributes() as ServletRequestAttributes

/**
 * Provides access to the current HTTP request associated with the execution context.
 *
 * This property is typically used to extract details about the incoming HTTP request,
 * such as headers, parameters, or other metadata.
 *
 * Note: Ensure the necessary context is properly configured so this property can provide a valid request object.
 * @since 5.3.0
 */
val request get() = attributes.request
/**
 * Provides access to the HTTP response associated with the current request context.
 *
 * This property retrieves the `response` object from a predefined set of attributes.
 * It is commonly used to manipulate or inspect the response object, for example,
 * to set headers, configure response status, or write output content.
 *
 * Ensure that the necessary attributes are properly initialized before accessing
 * this property to avoid potential issues.
 * @since 5.3.0
 */
val response get() = attributes.response

/**
 * Provides a read-only property to retrieve the HTTP method of the request
 * as an instance of the [HttpMethod] enum.
 *
 * The property accesses the `method` field of the [HttpServletRequest] object
 * and converts it to a corresponding [HttpMethod] enum constant.
 *
 * If the HTTP method is not a valid enum constant, an exception may be thrown.
 * @since 5.3.0
 */
val HttpServletRequest.methodConst: HttpMethod
    get() = method.toEnumEntry()

/**
 * Retrieves the attribute with the specified name and scope from the servlet request.
 *
 * @param name the name of the attribute to retrieve.
 * @param scope the scope of the attribute, such as request or session scope.
 * @return the value of the attribute, or null if no attribute with the specified name exists in the given scope.
 * @since 5.3.0
 */
operator fun ServletRequestAttributes.get(name: String, scope: Int) = getAttribute(name, scope)
/**
 * Sets an attribute in the specified scope for the current servlet request.
 *
 * @param name The name of the attribute to set.
 * @param scope The scope in which to set the attribute (e.g., request, session).
 * @param value The value to associate with the specified attribute name.
 * @since 5.3.0
 */
operator fun ServletRequestAttributes.set(name: String, scope: Int, value: Any) = setAttribute(name, value, scope)

/**
 * Retrieves the value of the attribute associated with the specified name from the HTTP servlet request.
 *
 * @param name the name of the attribute to retrieve from the request.
 * @return the attribute value associated with the specified name, or null if no such attribute exists.
 * @since 5.3.0
 */
operator fun HttpServletRequest.get(name: String): Any? = getAttribute(name)
/**
 * Sets an attribute in the current HTTP servlet request.
 *
 * @param name The name of the attribute to set.
 * @param value The value of the attribute to set. If null, the attribute will be removed.
 * @since 5.3.0
 */
operator fun HttpServletRequest.set(name: String, value: Any?) = setAttribute(name, value)
