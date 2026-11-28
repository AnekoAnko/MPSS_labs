package com.example.lab7_autorotatemanager.domain.model

/**
 * Expected, user-facing problem (configuration, business rule): its message is shown as is.
 * Any other exception is treated as technical and shown as a generic message.
 */
open class BusinessException(message: String) : Exception(message)

/** FIREBASE_DB_URL is missing in local.properties. */
class CloudNotConfiguredException : BusinessException("Хмару не налаштовано: додайте FIREBASE_DB_URL у local.properties")
