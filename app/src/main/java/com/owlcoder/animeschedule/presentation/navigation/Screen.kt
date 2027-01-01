package com.owlcoder.animeschedule.presentation.navigation

sealed class Screen(val route: String) {
    data object Schedule : Screen("schedule")
    data object Search : Screen("search")
    data object MyList : Screen("mylist")
    data object Settings : Screen("settings")
    data class Detail(val animeId: Int = 0) : Screen("detail/{animeId}") {
        companion object {
            const val ROUTE = "detail/{animeId}?isMalId={isMalId}"
            fun createRoute(animeId: Int, isMalId: Boolean = false) = "detail/$animeId?isMalId=$isMalId"
        }
    }
    data class Watch(val url: String = "") : Screen("watch/{url}") {
        companion object {
            const val ROUTE = "watch/{url}"
            /** Navigation decodes the argument once, so spaces must travel as %20 rather than "+". */
            fun createRoute(url: String) =
                "watch/${java.net.URLEncoder.encode(url, "UTF-8").replace("+", "%20")}"
        }
    }
}

/** True for top-level destinations; full-screen tasks own the whole app shell. */
fun shouldShowBottomBar(route: String?): Boolean {
    val destination = route?.substringBefore('?') ?: return true
    return !destination.startsWith("detail/") && !destination.startsWith("watch/")
}
