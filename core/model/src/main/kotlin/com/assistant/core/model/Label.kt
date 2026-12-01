package com.assistant.core.model

import kotlinx.serialization.Serializable

/** Ordered trust levels: higher ordinal = more tainted. */
@Serializable
enum class Trust {
    USER,
    SYSTEM,
    EXTERNAL,
}

/** Ordered sensitivity levels: higher ordinal = more sensitive. */
@Serializable
enum class Sensitivity {
    PUBLIC,
    PERSONAL,
    PRIVATE,
}

@Serializable
enum class RiskTier {
    READ,
    DRAFT,
    REVERSIBLE,
    IRREVERSIBLE,
    FINANCIAL_SECURITY,
}

@Serializable
enum class Egress {
    NONE,
    USER_ONLY,
    NETWORK,
    EXTERNAL_PARTY,
}

@Serializable
enum class Idempotency {
    PURE,
    KEYED,
    /** Requires reconcile() after a crash before any retry. */
    NONE,
}

/**
 * Lattice label tracking trust, sensitivity, and provenance sources.
 * Join is associative, commutative, and idempotent.
 */
@Serializable
data class Label(
    val trust: Trust,
    val sensitivity: Sensitivity,
    val sources: Set<String> = emptySet(),
) {
    infix fun join(other: Label): Label = Label(
        trust = if (trust >= other.trust) trust else other.trust,
        sensitivity = if (sensitivity >= other.sensitivity) sensitivity else other.sensitivity,
        sources = sources + other.sources,
    )

    companion object {
        val SYSTEM_PUBLIC = Label(Trust.SYSTEM, Sensitivity.PUBLIC, setOf("system"))
        val USER_PUBLIC = Label(Trust.USER, Sensitivity.PUBLIC, setOf("user"))
    }
}
