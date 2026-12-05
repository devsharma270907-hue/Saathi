
package com.saathi

object ScamDetector {

    private val indicators = mapOf(
        "digital arrest" to "Suspicious arrest claim",
        "under investigation" to "Fear-based manipulation",
        "transfer money" to "Financial coercion",
        "do not disconnect" to "Psychological pressure",
        "do not tell" to "Social isolation",
        "arrest warrant" to "Suspicious authority claim",
        "verification fee" to "Suspicious payment demand",
        "transfer immediately" to "Financial urgency",
        "do not inform" to "Social isolation",
        "send otp" to "Sensitive information request",
        "share your otp" to "Sensitive information request",
        "account will be blocked" to "Threat and urgency",
        "legal action" to "Legal threat",
        "money laundering" to "Criminal accusation",
        "police custody" to "Fear manipulation",
        "keep this confidential" to "Social isolation",
        "security deposit" to "Suspicious financial demand",
        "arrested immediately" to "Threat and urgency"
    )

    fun detect(message: String): List<String> {
        return indicators
            .filter { (phrase, _) ->
                message.contains(
                    phrase,
                    ignoreCase = true
                )
            }
            .values
            .distinct()
    }

    fun isSuspicious(message: String): Boolean {
        return detect(message).size >= 2
    }

    fun getRiskScore(message: String): Int {
        return (detect(message).size * 25)
            .coerceAtMost(100)
    }

    fun getRiskLevel(message: String): String {
        return when (getRiskScore(message)) {
            in 0..25 -> "LOW"
            in 26..50 -> "SUSPICIOUS"
            in 51..75 -> "HIGH"
            else -> "CRITICAL"
        }
    }
}


