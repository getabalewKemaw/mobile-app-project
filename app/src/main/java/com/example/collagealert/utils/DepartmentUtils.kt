package com.example.collagealert.utils

object DepartmentUtils {

    fun matchesDepartment(targetDepartment: String, userDepartment: String): Boolean {
        return targetDepartment.equals("ALL", ignoreCase = true) ||
            userDepartment.equals("ALL", ignoreCase = true) ||
            targetDepartment.equals(userDepartment, ignoreCase = true)
    }
}
