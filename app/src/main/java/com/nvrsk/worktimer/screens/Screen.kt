package com.nvrsk.worktimer.screens

enum class Screen(val route: String, val title: String) {
    Timer("timer", "Timer"),
    WorkSheetView("worksheet", "Work Sheet"),
    WeeklyCalendar("weekly_calendar", "Расписание"),
    SignIn("signin", "Sign In"),
    Settings("settings", "Settings");

    companion object {
        fun getByRoute(route: String?): Screen? = Screen.entries.firstOrNull { it.route == route }
        fun getTitleByRoute(route: String?): String = getByRoute(route)?.title ?: ""
    }
}

