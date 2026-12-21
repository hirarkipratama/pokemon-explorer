package dev.hirarki.magnex.core.config

enum class AppEnvironment(val id: String) {
    PRODUCTION("production"),
    UAT("uat"),
    BVT("bvt"),
    ;

    companion object {
        fun fromId(id: String): AppEnvironment =
            entries.firstOrNull { it.id == id }
                ?: throw IllegalArgumentException("Unsupported app environment: $id")
    }
}

data class AppConfig(
    val environment: AppEnvironment,
    val apiBaseUrl: String,
    val enableDebugLogging: Boolean = environment != AppEnvironment.PRODUCTION,
) {
    init {
        require(apiBaseUrl.startsWith("https://") || apiBaseUrl.startsWith("http://")) {
            "API base URL must use HTTP or HTTPS"
        }
        require(environment != AppEnvironment.PRODUCTION || apiBaseUrl.startsWith("https://")) {
            "Production API base URL must use HTTPS"
        }
    }

    companion object {
        fun from(
            environmentId: String,
            apiBaseUrl: String,
        ) = AppConfig(
            environment = AppEnvironment.fromId(environmentId),
            apiBaseUrl = apiBaseUrl,
        )
    }
}
