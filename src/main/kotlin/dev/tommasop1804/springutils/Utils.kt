/*
 * Copyright © 2026 Tommaso Pastorelli (TommasoP1804) | Spring-Utils
 */

@file:JvmName("UtilsKt")
@file:Suppress("unused", "FunctionName", "UnusedReceiverParameter")
@file:MustUseReturnValues

package dev.tommasop1804.springutils

import dev.tommasop1804.kutils.*
import dev.tommasop1804.kutils.classes.functional.*
import dev.tommasop1804.kutils.classes.web.*
import dev.tommasop1804.kutils.errors.*
import dev.tommasop1804.kutils.exceptions.*
import dev.tommasop1804.springutils.annotations.*
import dev.tommasop1804.springutils.exception.*
import dev.tommasop1804.springutils.request.*
import org.springframework.core.env.PropertyResolver
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ProblemDetail
import org.springframework.security.authentication.LockedException
import org.springframework.util.LinkedMultiValueMap
import org.springframework.util.MimeType
import org.springframework.util.MultiValueMap
import java.lang.reflect.Method
import kotlin.reflect.typeOf

/**
 * Constructs an instance of `ExtendedProblemDetail` by populating its fields based on the provided
 * arguments and additional extensions.
 *
 * @param title The title of the problem. Defaults to `null`.
 * @param status The HTTP status associated with the problem.
 * @param type A URI reference that identifies the problem type. Defaults to `null`.
 * @param detail A detailed message explaining the problem. Defaults to `null`.
 * @param instance A URI reference to identify the specific occurrence of the problem. Defaults to `null`.
 * @param internalErrorCode An optional internal error code for the problem. Defaults to `null`.
 * @param exception An optional string representation of the associated exception. Defaults to `null`.
 * @param extensions A map of additional properties to include in the problem detail. Defaults to an empty map.
 * @return An instance of `ExtendedProblemDetail` populated with the given data.
 * @since 1.2.0
 */
fun ProblemDetail(
    title: String? = null,
    status: HttpStatus,
    type: Uri? = null,
    detail: String? = null,
    instance: Uri? = null,
    internalErrorCode: String? = null,
    exception: String? = null,
    extensions: DataMapNN = emptyMap()
): dev.tommasop1804.springutils.exception.ExtendedProblemDetail {
    val result = ProblemDetail.forStatus(status)
    if (title.isNotNull) result.title = title
    if (type.isNotNull) result.type = type
    if (detail.isNotNull) result.detail = detail
    if (instance.isNotNull) result.instance = instance
    for ((key, value) in extensions) result.setProperty(key, value)
    return ExtendedProblemDetail(result, internalErrorCode, exception)
}
/**
 * Constructs an instance of `ExtendedProblemDetail` by populating its fields based on the provided
 * arguments and additional extensions.
 *
 * @param title The title of the problem. Defaults to `null`.
 * @param status The HTTP status associated with the problem.
 * @param type A URI reference that identifies the problem type. Defaults to `null`.
 * @param detail A detailed message explaining the problem. Defaults to `null`.
 * @param instance A URI reference to identify the specific occurrence of the problem. Defaults to `null`.
 * @param internalErrorCode An optional internal error code for the problem. Defaults to `null`.
 * @param exception An optional string representation of the associated exception. Defaults to `null`.
 * @param extensions A map of additional properties to include in the problem detail. Defaults to an empty map.
 * @return An instance of `ExtendedProblemDetail` populated with the given data.
 * @since 5.3.0
 */
fun ProblemDetail(
    title: String? = null,
    status: dev.tommasop1804.kutils.classes.web.HttpStatus,
    type: Uri? = null,
    detail: String? = null,
    instance: Uri? = null,
    internalErrorCode: String? = null,
    exception: String? = null,
    extensions: DataMapNN = emptyMap()
): ExtendedProblemDetail {
    val result = ProblemDetail.forStatus(status.value)
    if (title.isNotNull) result.title = title
    if (type.isNotNull) result.type = type
    if (detail.isNotNull) result.detail = detail
    if (instance.isNotNull) result.instance = instance
    for ((key, value) in extensions) result.setProperty(key, value)
    return ExtendedProblemDetail(result, internalErrorCode, exception)
}
/**
 * Creates an instance of [ExtendedProblemDetail] with the provided parameters and extensions.
 *
 * @param title Optional title describing the problem.
 * @param status HTTP status code representing the problem. Must not be null.
 * @param type Optional URI reference that identifies the problem type.
 * @param detail Optional detailed message providing additional information about the problem.
 * @param instance Optional URI that identifies the specific occurrence of the problem.
 * @param internalErrorCode Optional internal error code for additional context.
 * @param exception Optional exception message or identifier related to the problem.
 * @param extensions Additional properties to be included in the problem detail.
 * @return An instance of [ExtendedProblemDetail] containing the provided and extended properties.
 * @since 1.2.0
 */
fun ProblemDetail(
    title: String? = null,
    status: Int,
    type: Uri? = null,
    detail: String? = null,
    instance: Uri? = null,
    internalErrorCode: String? = null,
    exception: String? = null,
    extensions: DataMapNN = emptyMap()
): ExtendedProblemDetail {
    val result = ProblemDetail.forStatus(status)
    if (title.isNotNull) result.title = title
    if (type.isNotNull) result.type = type
    if (detail.isNotNull) result.detail = detail
    if (instance.isNotNull) result.instance = instance
    for ((key, value) in extensions) result.setProperty(key, value)
    return ExtendedProblemDetail(result, internalErrorCode, exception)
}

internal fun findCallerMethod(): Method? = tryOrNull {
    val stackTrace = Thread.currentThread().stackTrace

    for (i in stackTrace.indices) {
        val element = stackTrace[i]
        try {
            if (element.className.startsWith("java.") || element.className.startsWith("kotlin.")) continue
            val clazz = Class.forName(element.className).let {
                if ($$$"$$EnhancerBySpringCGLIB$$" in it.name || $$$"$$SpringCGLIB$$" in it.name) it.superclass else it
            }
            val methods = clazz.declaredMethods

            val method = methods.find {
                it.name == element.methodName
            }

            if (method?.getAnnotation(Feature::class.java).isNotNull)
                return@tryOrNull method
        } catch (e: Exception) {
            continue
        }
    }
    null
}

/**
 * Converts the current MultiMap instance into a MultiValueMap.
 *
 * @return a new MultiValueMap containing the same key-value pairs as the current MultiMap
 * @since 2.3.1
 */
fun <K : Any, V : Any> MultiMap<K, V>.toMultiValueMap(): MultiValueMap<K, V> = LinkedMultiValueMap<K, V>().also { it.putAll(this) }
/**
 * Converts the current `SetMap` instance into a `MultiValueMap`.
 *
 * This method transforms the values of the `SetMap`, which are sets, into lists,
 * and places them into a new `MultiValueMap` instance.
 *
 * @return a `MultiValueMap` containing the same key-value mappings as the `SetMap`,
 *         but with the sets of values converted to lists.
 * @since 3.7.2
 */
@JvmName("toMultiValueMapSetMap")
fun <K : Any, V : Any> SetMap<K, V>.toMultiValueMap(): MultiValueMap<K, V> = LinkedMultiValueMap<K, V>().also { newMap -> newMap.putAll(mapValues { it.value.toList() }) }
/**
 * Converts a `MultiValueMap` to a `MultiMap`.
 *
 * The resulting `MultiMap` preserves the key-value pairs of the `MultiValueMap`,
 * maintaining their order of insertion.
 *
 * @return A `MultiMap` containing the same key-value mappings as the original `MultiValueMap`.
 * @since 2.3.1
 */
fun <K : Any, V : Any> MultiValueMap<K, V>.toMultiMap(): MultiMap<K, V> = LinkedHashMap<K, List<V>>().also { it.putAll(this) }

/**
 * Converts a MediaType object to a new instance with the same type, subtype, and parameters.
 *
 * @receiver The original MediaType object to be converted.
 * @return A new MediaType instance with the same type, subtype, and parameters as the receiver.
 * @since 2.2.0
 */
fun MediaType.toKutilsMediaType() = MediaType(type, subtype, parameters)
/**
 * Converts the current [MimeType] instance to a new [dev.tommasop1804.kutils.classes.web.MimeType] object with the same type and subtype.
 *
 * @receiver The MimeType instance to be converted.
 * @return A new MimeType instance containing the type and subtype of the original MimeType.
 * @since 2.2.0
 */
fun MimeType.toKutilsMimeType() = MimeType(type, subtype)
/**
 * Converts a custom `MediaType` object from the `dev.tommasop1804.kutils.classes.web` package
 * to a Spring Framework `MediaType` object.
 *
 * @receiver A `MediaType` instance from the custom package.
 * @return A corresponding `MediaType` instance from the Spring Framework,
 * constructed using the type, subtype, and parameters of the receiver.
 * @since 2.2.0
 */
fun dev.tommasop1804.kutils.classes.web.MediaType.toSpringMediaType() = MediaType(type, subType, parameters)

/**
 * Converts the current instance of `HttpMethod` to its corresponding
 * Spring Framework `HttpMethod` representation.
 *
 * @return The equivalent `org.springframework.http.HttpMethod` based on the name of the current `HttpMethod`.
 * @since 3.3.0
 */
fun HttpMethod.toSpringHttpMethod() = org.springframework.http.HttpMethod.valueOf(value)
/**
 * Converts a Spring `HttpMethod` instance to a `HttpMethod` instance from KUtils.
 *
 * This extension function maps the `name` of the current `HttpMethod`
 * instance from the Spring framework to a corresponding `HttpMethod`
 * in KUtils, ensuring type compatibility between the two frameworks.
 *
 * @receiver The `HttpMethod` instance from Spring framework.
 * @return The corresponding `HttpMethod` instance from KUtils or `null`.
 * @since 5.1.0
 */
fun org.springframework.http.HttpMethod.toKutilsHttpMethod() = HttpMethod of name()

/**
 * Converts a custom [dev.tommasop1804.kutils.classes.web.HttpStatus] instance to a Spring Framework's [HttpStatus].
 * If the conversion fails, it safely returns `null`.
 *
 * @receiver The custom [dev.tommasop1804.kutils.classes.web.HttpStatus] instance to convert.
 * @return The corresponding Spring [HttpStatus] if the conversion is successful; otherwise `null`.
 */
fun dev.tommasop1804.kutils.classes.web.HttpStatus.toSpringHttpStatus() = tryOrNull{ HttpStatus.valueOf(value) }
/**
 * Converts an instance of `org.springframework.http.HttpStatus` to its corresponding
 * `dev.tommasop1804.kutils.classes.web.HttpStatus` representation.
 *
 * The conversion is performed using the numeric status code value of the input HTTP status.
 *
 * @receiver The `org.springframework.http.HttpStatus` object to be converted.
 * @return The corresponding `dev.tommasop1804.kutils.classes.web.HttpStatus` representation.
 */
fun HttpStatus.toKutilsHttpStatus() = dev.tommasop1804.kutils.classes.web.HttpStatus.of(value())

/**
 * Resolves the appropriate HTTP status based on the provided exception type.
 *
 * This method maps specific exception types to corresponding HTTP status codes
 * to facilitate standardized error handling. For example, different categories
 * of errors such as bad requests, resource conflicts, or server-side errors are
 * represented by their respective HTTP status codes.
 *
 * @receiver The exception for which the HTTP status should be determined.
 * @return The corresponding HTTP status for the provided exception.
 * @since 3.7.6
 */
val Throwable.httpStatus get() = getStatus(this).toKutilsHttpStatus()

internal fun getStatus(e: Throwable) = when (e) {
    is ResponseException -> e.status.toSpringHttpStatus()!!
    is ExternalServiceHttpException -> HttpStatus.BAD_GATEWAY
    is RequiredPropertyException,
    is RequiredParameterException,
    is RequiredHeaderException,
    is NumberSignException,
    is JsonSchemaValidationException,
    is XmlSchemaValidationException,
    is MalformedInputException,
    is NoSuchEntryException,
    is NoSuchHeaderException -> HttpStatus.BAD_REQUEST
    is ResourceAlreadyExistsException, is ResourceConflictException, is ResourceInUseException -> HttpStatus.CONFLICT
    is InsufficientPermissionsException -> HttpStatus.FORBIDDEN
    is ResourceDeletedException -> HttpStatus.GONE
    is LockedException, is ResourceLockedException -> HttpStatus.LOCKED
    is ResourceNotFoundException -> HttpStatus.NOT_FOUND
    is ResourceNotAcceptableException -> HttpStatus.UNPROCESSABLE_CONTENT
    else -> HttpStatus.INTERNAL_SERVER_ERROR
}

internal val STATUS_CODE_EXCEPTIONS = arrayOf(
    ExternalServiceHttpException::class,
    RequiredPropertyException::class,
    RequiredParameterException::class,
    RequiredPathVariableException::class,
    RequiredQueryParamException::class,
    RequiredHeaderException::class,
    MalformedPathVariableException::class,
    MalformedQueryParamException::class,
    MalformedHeaderException::class,
    MalformedInputException::class,
    MalformedPropertyException::class,
    MalformedParameterException::class,
    NumberSignException::class,
    ResourceUnaccessibleException::class,
    ResourceAlreadyExistsException::class,
    ResourceConflictException::class,
    InsufficientPermissionsException::class,
    ResourceDeletedException::class,
    ResourceLockedException::class,
    ResourceNotFoundException::class,
    ResourceNotAcceptableException::class,
    ResourceInUseException::class,
    DatabaseOperationException::class,
    JsonSchemaValidationException::class,
    XmlSchemaValidationException::class,
    NoSuchEntryException::class,
    NoSuchHeaderException::class
)

internal fun findCorrectException(e: Throwable) =
    if (e::class in STATUS_CODE_EXCEPTIONS) e else e.cause ?: e

/**
 * Represents a custom HTTP header key "From-Service".
 * This header is typically used to identify the originating service
 * in inter-service communication within distributed systems.
 *
 * @since 2.2.6
 */
companion val HttpHeader.FROM_SERVICE get() = "From-Service"
/**
 * Represents the HTTP header name "Request-Id", which is typically used to trace and correlate
 * individual requests across distributed systems or microservices.
 *
 * Usage of this header allows for easier debugging and analysis of request flows by tagging
 * each request with a unique identifier.
 * @since 2.2.6
 */
companion val HttpHeader.REQUEST_ID get() = "Request-Id"
/**
 * A constant representing the HTTP header key "Feature-Code".
 * Used to specify or retrieve feature-related codes in HTTP requests or responses.
 * @since 2.3.1
 */
companion val HttpHeader.FEATURE_CODE get() = "Feature-Code"

/**
 * Retrieves the request identifier from the HTTP headers.
 * The method attempts to extract and parse the value associated with `HttpHeader.REQUEST_ID`.
 * If the header is missing or if there is an error during parsing, an `IterableError.NotFound` is returned.
 *
 * @return Either a `RequestId` instance containing the parsed request identifier,
 * or an `IterableError.NotFound` if the `HttpHeader.REQUEST_ID` is not found.
 * @since 5.1.0
 */
fun HttpHeaders.getRequestId(): Either<IterableError.NotFound, RequestId> = getOrError(HttpHeader.REQUEST_ID)
    .thenMergeWith { it.firstOrError() }
    .mapLeft { IterableError.NotFound(HttpHeader.REQUEST_ID) }
    .map(::RequestId)
/**
 * Sets the request identifier in the HTTP headers.
 *
 * This method adds or updates the value of the `REQUEST_ID` header with the string representation
 * of the provided [RequestId].
 *
 * @param requestId The request identifier to be set in the headers.
 * @since 2.3.1
 */
fun HttpHeaders.setRequestId(requestId: RequestId) = set(HttpHeader.REQUEST_ID, requestId.value)

/**
 * Converts this instance of `HttpHeaders` into an instance of `org.springframework.http.HttpHeaders`.
 *
 * The method iterates through all header entries in this `HttpHeaders` object and copies
 * each header name and its associated values into the resulting `org.springframework.http.HttpHeaders` object.
 *
 * @receiver The `HttpHeaders` instance to be converted.
 * @return A new instance of `org.springframework.http.HttpHeaders` containing the same header names and values.
 * @since 2.3.1
 */
fun HttpHeaders.toSpringHttpHeaders() = org.springframework.http.HttpHeaders().apply {
    forEach { [name, values] -> addAll(name, values) }
}
/**
 * Converts an instance of `org.springframework.http.HttpHeaders` to a new instance
 * of `HttpHeaders` from the `kutils` library by copying all header entries.
 *
 * For each header key-value pair in the source, the method adds it to the new
 * `HttpHeaders` instance being created.
 *
 * @receiver The `org.springframework.http.HttpHeaders` instance to be converted.
 * @return A new `HttpHeaders` instance containing the same headers as the original.
 * @since 2.3.1
 */
fun org.springframework.http.HttpHeaders.toKutilsHttpHeaders() = HttpHeaders().apply {
    this@toKutilsHttpHeaders.forEach { key, values -> this += key to values }
}

/**
 * Adds the specified HTTP header and its associated values to the current HttpHeaders instance.
 *
 * @param header the HttpHeader containing the header name and values to be added
 * @since 2.3.1
 */
fun org.springframework.http.HttpHeaders.add(header: HttpHeader) {
    addAll(header.name, header.values)
}
/**
 * Adds all header entries from the provided HttpHeaders instance to this HttpHeaders instance.
 *
 * If a header key already exists, the values from the provided headers are appended to the existing values.
 *
 * @param headers the HttpHeaders instance containing the entries to be added
 * @since 2.3.1
 */
fun org.springframework.http.HttpHeaders.addAll(headers: HttpHeaders) {
    headers.forEach { [key, values] -> addAll(key, values) }
}

/**
 * Adds the headers from a given `org.springframework.http.HttpHeaders` instance to the current `HttpHeaders` instance.
 *
 * @param headers The `org.springframework.http.HttpHeaders` instance whose headers are to be added to the current instance.
 * @since 3.3.4
 */
operator fun HttpHeaders.plusAssign(headers: org.springframework.http.HttpHeaders) {
    this += headers.toKutilsHttpHeaders()
}
/**
 * Combines the current instance of `HttpHeaders` with another instance of
 * `org.springframework.http.HttpHeaders` by converting the latter to a `HttpHeaders`
 * object and merging their contents.
 *
 * The resulting `HttpHeaders` instance contains all the header entries from both
 * the original `HttpHeaders` instance and the provided `org.springframework.http.HttpHeaders`
 * instance. If duplicate keys exist, their values are combined.
 *
 * @param headers The `org.springframework.http.HttpHeaders` instance to be merged with
 * the current instance.
 * @return A new `HttpHeaders` instance containing the combined header entries.
 * @since 3.3.4
 */
operator fun HttpHeaders.plus(headers: org.springframework.http.HttpHeaders) = this + headers.toKutilsHttpHeaders()
/**
 * Removes the headers specified in the given `org.springframework.http.HttpHeaders`
 * instance from the current `HttpHeaders` instance.
 *
 * @param headers The `org.springframework.http.HttpHeaders` instance containing
 * the headers to be removed. All key-value pairs in this instance will be
 * removed from the current `HttpHeaders`.
 * @since 3.3.4
 */
operator fun HttpHeaders.minusAssign(headers: org.springframework.http.HttpHeaders) {
    this -= headers.toKutilsHttpHeaders()
}
/**
 * Subtracts the headers from a provided `HttpHeaders` object from the current `HttpHeaders` instance.
 *
 * @param headers The `HttpHeaders` to be subtracted from the current instance.
 * @since 3.3.4
 */
operator fun HttpHeaders.minus(headers: org.springframework.http.HttpHeaders) = this - headers.toKutilsHttpHeaders()

/**
 * Retrieves the property value associated with the specified key.
 *
 * @param key The key used to look up the desired property value.
 * @return The property value corresponding to the given key, or null if the key is not found.
 * @since 3.5.0
 */
operator fun PropertyResolver.get(key: String) = getProperty(key)

/**
 * Retrieves a property value identified by the specified key and casts it to the required type.
 *
 * @param T The expected type of the property value.
 * @param key The key identifying the property to retrieve.
 * @return The property value cast to the specified type, or null if the property is not found or cannot be cast.
 * @since 3.5.0
 */
inline fun <reified T : Any> PropertyResolver.getProperty(key: String) = getProperty(key, T::class.java)
/**
 * Retrieves the property value associated with the given key.
 * If the property is not found, the value provided by the defaultValue supplier is returned.
 *
 * @param key the key of the property to retrieve
 * @param defaultValue a supplier that provides a default value to return when the property is not found
 * @return the property value associated with the key, or the value from the defaultValue supplier if the key is not present
 * @since 3.5.0
 */
fun PropertyResolver.getPropertyOrDefault(key: String, defaultValue: Supplier<String>) = getProperty(key) ?: defaultValue()
/**
 * Retrieves the property associated with the given key as the specified type, or returns the default value
 * provided by the supplier if the property is not found or cannot be cast to the specified type.
 *
 * @param T the type of the property to be retrieved
 * @param key the key of the property to retrieve
 * @param defaultValue a supplier providing the default value to return if the property is unavailable
 * @return the property value cast to the specified type, or the default value provided by the supplier
 * @since 3.5.0
 */
inline fun <reified T : Any> PropertyResolver.getPropertyOrDefault(key: String, defaultValue: Supplier<T>) = getProperty(key, T::class.java) ?: defaultValue()
/**
 * Retrieves the property value associated with the given key.
 * If the property is not found, the provided exception supplier is invoked to throw an exception.
 *
 * @param key The key associated with the property to retrieve.
 * @param lazyException A supplier that provides the exception to throw when the property is not found. Defaults to throwing `NoSuchEnvPropertyException`.
 * @throws Throwable The exception provided by the `lazyException` supplier if the property is not found.
 * @return The value of the property associated with the specified key.
 * @since 3.5.0
 */
fun PropertyResolver.getPropertyOrThrow(key: String, lazyException: ThrowableSupplier = { NoSuchEnvPropertyException(propertyName = key) }) =
    getProperty(key) ?: throw lazyException()
/**
 * Retrieves the property value associated with the specified key or throws an exception if the property is not found.
 *
 * @param key the name of the property to retrieve.
 * @param internalErrorCode an optional internal error code to pass to the exception if the property is not found.
 * @throws NoSuchEnvPropertyException if the specified property is not available.
 * @since 3.5.0
 */
fun PropertyResolver.getPropertyOrThrow(key: String, internalErrorCode: String?) =
    getProperty(key) ?: throw NoSuchEnvPropertyException(propertyName = key, internalErrorCode = internalErrorCode)
/**
 * Retrieves the value of a property with the specified key or throws an exception if the property is not found.
 *
 * @param key The key of the property to retrieve.
 * @param lazyMessage A supplier that provides the exception message in case the property is not found.
 * @throws NoSuchEnvPropertyException If the property with the specified key does not exist.
 * @since 3.5.0
 */
@JvmName("getPropertyOrThrowLazyMessage")
fun PropertyResolver.getPropertyOrThrow(key: String, lazyMessage: Supplier<String>) =
    getProperty(key) ?: throw NoSuchEnvPropertyException(propertyName = key, message = lazyMessage())
/**
 * Retrieves the property corresponding to the given key from the PropertyResolver.
 * If the property is not found, throws a NoSuchEnvPropertyException with the provided error code and message.
 *
 * @param key The key of the property to retrieve.
 * @param internalErrorCode An optional error code to include in the exception if the property is not found.
 * @param lazyMessage A supplier function that provides a detailed error message when the property is missing.
 * @throws NoSuchEnvPropertyException If the property with the specified key is not found.
 * @since 3.5.0
 */
fun PropertyResolver.getPropertyOrThrow(key: String, internalErrorCode: String?, lazyMessage: Supplier<String>) =
    getProperty(key) ?: throw NoSuchEnvPropertyException(propertyName = key, internalErrorCode = internalErrorCode, message = lazyMessage())
/**
 * Retrieves a property from the PropertyResolver and casts it to the specified type.
 * If the property is not found, an exception is thrown, created by the provided lazyException supplier.
 *
 * @param key The name of the property to retrieve.
 * @param lazyException A supplier that provides a Throwable to be thrown if the property is not found. Defaults to throwing NoSuchEnvPropertyException.
 * @return The property value cast to the specified type.
 * @throws Throwable If the property is not found in the PropertyResolver.
 * @since 3.5.0
 */
inline fun <reified T : Any> PropertyResolver.getPropertyOrThrow(key: String, lazyException: ThrowableSupplier = { NoSuchEnvPropertyException(propertyName = key) }) =
    getProperty(key, T::class.java) ?: throw lazyException()
/**
 * Retrieves a property value of the specified type associated with the provided key.
 * If the property is not found, this method throws a NoSuchEnvPropertyException.
 *
 * @param key The key of the property to retrieve.
 * @param internalErrorCode An optional error code to include in the exception if the property is not found.
 * @throws NoSuchEnvPropertyException if the property with the specified key is not found.
 * @since 3.5.0
 */
inline fun <reified T : Any> PropertyResolver.getPropertyOrThrow(key: String, internalErrorCode: String?) =
    getProperty(key, T::class.java) ?: throw NoSuchEnvPropertyException(propertyName = key, internalErrorCode = internalErrorCode)
/**
 * Retrieves a property value associated with the specified key and casts it to the expected type.
 * Throws a [NoSuchEnvPropertyException] if the property is not found.
 *
 * @param key The key to retrieve the property value for.
 * @param lazyMessage A lambda supplier that provides the exception message if the property is not found.
 * @return The property value cast to the expected type [T].
 * @throws NoSuchEnvPropertyException if the property is not found for the specified key.
 * @since 3.5.0
 */
@JvmName("findByIdOrThrowLazyMessage")
inline fun <reified T : Any> PropertyResolver.getPropertyOrThrow(key: String, lazyMessage: Supplier<String>) =
    getProperty(key, T::class.java) ?: throw NoSuchEnvPropertyException(propertyName = key, message = lazyMessage())
/**
 * Retrieves a property value of the specified type associated with the given key from the PropertyResolver.
 * If the property is not found, a NoSuchEnvPropertyException is thrown with the provided error code and
 * message.
 *
 * @param T The type of the property value to retrieve.
 * @param key The key of the property to retrieve.
 * @param internalErrorCode An optional error code to include in the exception if the property is not found.
 * @param lazyMessage A supplier function that provides a detailed error message for the exception.
 * @throws NoSuchEnvPropertyException if the property is not found.
 * @since 3.5.0
 */
inline fun <reified T : Any> PropertyResolver.getPropertyOrThrow(key: String, internalErrorCode: String?, lazyMessage: Supplier<String>) =
    getProperty(key, T::class.java) ?: throw NoSuchEnvPropertyException(propertyName = key, internalErrorCode = internalErrorCode, message = lazyMessage())

/**
 * Attempts to retrieve the property value associated with the given key.
 * Returns the property value wrapped in an `Either` if found, or a `NotFound` object if not found.
 *
 * @param key The key of the property to retrieve.
 * @return An `Either` containing the property value as a string if successful,
 *         or a `NotFound` instance if the property is not found.
 * @since 5.1.0
 */
fun PropertyResolver.getPropertyOrError(key: String): Either<NotFound, String> =
    tryOrError({ NotFound(key) }) { getPropertyOrThrow(key) }
/**
 * Attempts to retrieve a property from the PropertyResolver and cast it to the specified type.
 * If the property retrieval fails due to an invalid format or missing property, it returns an error wrapped in an Either type.
 *
 * Possible errors:
 * - [InvalidTypeFormat] - The property value could not be cast to the specified type.
 * - [NotFound] - The property was not found.
 *
 * @param key The name of the property to retrieve.
 * @return An Either containing either the successfully retrieved property cast to the specified type,
 *         or an Error if the property cannot be retrieved or cast.
 * @since 5.1.0
 */
@JvmName("getPropertyOrErrorTyped")
inline fun <reified T : Any> PropertyResolver.getPropertyOrError(key: String): Either<Error, T> =
    tryOrError<T, Error>(
        { InvalidTypeFormat(key, typeOf<T>(), it.message) },
        specificCases = NoSuchEnvPropertyException::class mapWith { NotFound(key) }
    ) { getPropertyOrThrow<T>(key) }

/**
 * Checks if the specified property key exists in the resolver.
 *
 * @param key The property key to check for existence.
 * @return `true` if the property key exists, `false` otherwise.
 * @since 3.5.0
 */
operator fun PropertyResolver.contains(key: String) = containsProperty(key)

/**
 * Resolves placeholder values within the string using the provided context of `PropertyResolver`.
 *
 * This function parses the string for placeholder syntax and replaces them with corresponding
 * values resolved from the supplied `PropertyResolver` context. Placeholders are typically
 * denoted in a recognized format, and their values are fetched or substituted based on the
 * configuration and logic defined in the resolver.
 *
 * The function operates in the context of `PropertyResolver`, allowing the resolution process
 * to access any necessary properties, variables, or other data managed by the resolver implementation.
 *
 * @receiver The string in which placeholders are to be resolved.
 * @return A new string with all placeholders replaced by their resolved values.
 * @since 3.5.0
 */
context(resolver: PropertyResolver)
fun String.resolvePlaceholders() = resolver.resolvePlaceholders(this)
/**
 * Resolves all placeholders in this string using the provided PropertyResolver context.
 * If any placeholders cannot be resolved, the specified exception supplier is used to
 * throw an exception.
 *
 * @param lazyException A supplier that returns the exception to be thrown if a placeholder
 * cannot be resolved. Defaults to providing a NoSuchEnvPropertyException.
 * @since 3.5.0
 */
context(resolver: PropertyResolver)
fun String.resolvePlaceholdersOrThrow(lazyException: ExceptionSupplier = { NoSuchEnvPropertyException() }) = tryOrThrow(
    lazyException = { lazyException() },
    only = [IllegalArgumentException::class]
) { resolver.resolveRequiredPlaceholders(this) }