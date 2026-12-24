package com.example.educationaladministrationsystem.width.jumpRoutes

object Routes{
    const val EAS_WEB="eas_web"
    const val CLASS_TABLE="class_table"
    const val MY_PAGE="my_page"
    object MyPage {
        //my_page
        const val SETTING = "settings"
        const val ABOUT_US = "about_us"
        const val HELP = "help"
        const val HELP_PAGE = "help_page/{id}"
        fun helpPage(id: Int): String="help_page/$id"
    }
    object Setting{
        //setting
        const val LOGIN_SETTING="login_setting"
        const val CLASS_TABLE_SETTING="class_table_setting"
        const val MY_USER_SETTING="my_user_setting"
        const val VERSION_INFO_SETTING="version_info_setting"
    }
}