package com.example.collagealert

import com.example.collagealert.data.model.RealtimeAlert
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DepartmentAndNotificationVerificationTest {

    @Test
    fun testDepartmentFilteringLogic_AllTarget_MatchesAnyStudentDepartment() {
        val notice = RealtimeAlert(
            id = "notice-1",
            title = "University Wide Holiday",
            message = "All classes suspended tomorrow.",
            targetDepartment = "ALL"
        )

        val matchesSoftwareEng = matchesDepartment(notice, "Software Engineering")
        val matchesCompSci = matchesDepartment(notice, "Computer Science")

        assertTrue("Target ALL should match Software Engineering student", matchesSoftwareEng)
        assertTrue("Target ALL should match Computer Science student", matchesCompSci)
    }

    @Test
    fun testDepartmentFilteringLogic_SpecificDepartment_MatchesOnlyTarget() {
        val noticeSE = RealtimeAlert(
            id = "notice-2",
            title = "SE Lab Exam",
            message = "Lab exam in Block 4.",
            targetDepartment = "Software Engineering"
        )

        val matchesSEStudent = matchesDepartment(noticeSE, "Software Engineering")
        val matchesCSStudent = matchesDepartment(noticeSE, "Computer Science")

        assertTrue("SE notice should match SE student", matchesSEStudent)
        assertFalse("SE notice should NOT match CS student", matchesCSStudent)
    }

    private fun matchesDepartment(notice: RealtimeAlert, studentDepartment: String): Boolean {
        val dept = notice.displayDepartment
        return dept.equals("ALL", ignoreCase = true) ||
                studentDepartment.equals("ALL", ignoreCase = true) ||
                dept.equals(studentDepartment, ignoreCase = true)
    }
}
