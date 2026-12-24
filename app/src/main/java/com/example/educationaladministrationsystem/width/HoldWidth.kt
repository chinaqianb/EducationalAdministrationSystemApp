package com.example.educationaladministrationsystem.width

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.educationaladministrationsystem.width.classTable.ClassTable
import com.example.educationaladministrationsystem.width.eASWeb.EASWeb
import com.example.educationaladministrationsystem.width.helpPage.HelpMdFilePage
import com.example.educationaladministrationsystem.width.helpPage.HelpPage
import com.example.educationaladministrationsystem.width.jumpRoutes.Routes
import com.example.educationaladministrationsystem.width.myPage.MyPage
import com.example.educationaladministrationsystem.width.settings.*
import com.composables.icons.lucide.R.drawable as Lucide

class HoldWidth {

    @Composable
    fun HoldLoad(){
        val navController= rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoutes=navBackStackEntry?.destination?.route
        val snackbar= remember { SnackbarHostState() }
        Scaffold(
            snackbarHost = { SnackbarHost(snackbar) },
            floatingActionButton = {
//                if (currentRoutes == Routes.EAS_WEB ||currentRoutes== Routes.MY_PAGE){
                if (currentRoutes== Routes.EAS_WEB)
                    GoBtn{
                        navController.navigate(Routes.MY_PAGE){
                popUpTo(navController.graph.findStartDestination().id){saveState=true}
                        launchSingleTop=true
                            restoreState=true} }
            else if(currentRoutes== Routes.MY_PAGE)
                BackBtn { navController.popBackStack(Routes.EAS_WEB,false) }
            else if(currentRoutes== Routes.MyPage.SETTING)
                BackBtn { navController.navigate(Routes.MY_PAGE) }
            else BackBtn { navController.popBackStack()
//                {
//                    popUpTo(navController.graph.findStartDestination().id){saveState=true}
//                    launchSingleTop=true
//                    restoreState=true}
                    }
//                }
            },
            floatingActionButtonPosition = FabPosition.Center
        ) { paddingValues ->
            InitNav(paddingValues,navController,snackbar)


        }
    }
    @Composable
    private fun InitNav(paddingValues: PaddingValues,navController: NavHostController,snackbar: SnackbarHostState) {

//        val navBackStackEntry = remember { navController.getBackStackEntry(Routes.MY_PAGE)
//        }
        //fuck
//        val viewModel: MyPageViewModel = viewModel(navBackStackEntry)

        NavHost(
            navController = navController,
            startDestination = Routes.EAS_WEB
        ){
            composable(Routes.EAS_WEB){
                EASWeb().InitEAS(paddingValues,true)
            }
            composable(Routes.CLASS_TABLE){
                ClassTable().InitClassTable(paddingValues)
            }
            composable(Routes.MY_PAGE) {
                MyPage().InitMyPage(paddingValues) { str -> navController.navigate(str) }
            }
            //My_page
            composable(Routes.MyPage.SETTING) {
                Settings().InitSettings(paddingValues){str->navController.navigate(str)}
            }
            composable(Routes.MyPage.ABOUT_US) {
                AboutUs().InitAboutUs(paddingValues)
//                Column(Modifier.padding(paddingValues)){Text("here is about_us")}
            }
            //setting
            composable(Routes.Setting.LOGIN_SETTING){
                LoginSetting().InitLoginSetting(paddingValues)
            }
            composable(Routes.Setting.CLASS_TABLE_SETTING){
                ClassTableSetting().InitClassTableSetting(paddingValues)
            }
            composable(Routes.Setting.MY_USER_SETTING){
                MyPageSetting().InitMyPage(paddingValues)
            }
            composable(Routes.Setting.VERSION_INFO_SETTING){
                VersionInfoSetting().InitVersionInfoSetting(paddingValues)
            }
            composable(Routes.MyPage.HELP){
                HelpPage().InitHelpPage(paddingValues){id->navController.navigate(Routes.MyPage.helpPage(id))}
            }
            composable(Routes.MyPage.HELP_PAGE, arguments =
            listOf(navArgument("id"){type= NavType.IntType})
            ){
                    navBackStackEntry->
                val id= navBackStackEntry.arguments?.getInt("id")?:-1
                HelpMdFilePage().InitMdPage(id,paddingValues = paddingValues)
            }

        }
    }
    @Composable
    private fun JumpButton(imageId: Int,str: String,onClickHandle:()-> Unit){
        ExtendedFloatingActionButton(
            onClick = {onClickHandle()},
            icon={ Icon(imageVector = ImageVector.vectorResource(imageId) ,contentDescription=str) },
            text ={ Text(str) }
        )
    }
    enum class ImageIcon(val lucideIcon: Int) {
        GO(Lucide.lucide_ic_user),
        BACK(Lucide.lucide_ic_chevron_left)
    }
    @Composable
    private fun GoBtn(onClickHandle:()-> Unit){
        JumpButton(ImageIcon.GO.lucideIcon,"我的",onClickHandle)
    }
    @Composable
    private fun BackBtn(onClickHandle:()-> Unit){
        JumpButton( ImageIcon.BACK.lucideIcon,"返回",onClickHandle)

    }

}