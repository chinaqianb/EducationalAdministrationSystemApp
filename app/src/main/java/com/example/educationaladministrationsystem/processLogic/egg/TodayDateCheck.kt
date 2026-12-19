package com.example.educationaladministrationsystem.processLogic.egg

import java.time.LocalDate

object TodayDateCheck {
    private val today= LocalDate.now()
    fun checkActivity(): String{
        return ""
    }

    /**
     * 元旦
     */
    private fun isYearOfFirstDay(): Boolean{
        return today.monthValue==1&&today.dayOfMonth==1
    }

    /**
     * 今年最后一天
     */
    private fun isYearOfLastDay(): Boolean{
        return today.monthValue==12&&today.dayOfMonth==31
    }

    /**
     * 五一
     */
    private fun isMayDay(): Boolean{
        return today.monthValue==5&&today.dayOfMonth==1
    }

    /**
     * 十 一
     */
    private fun isTenDay(): Boolean{
        return today.monthValue==10&&today.dayOfMonth==1
    }

}