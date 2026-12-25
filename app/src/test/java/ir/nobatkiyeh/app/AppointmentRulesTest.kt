package ir.nobatkiyeh.app

import org.junit.Assert.assertThrows
import org.junit.Test
import java.util.Calendar

class AppointmentRulesTest {
    @Test
    fun acceptsBookingInsideConfiguredHoursAndWorkingDay() {
        val appointment = Calendar.getInstance().apply {
            set(2026, Calendar.MARCH, 3, 10, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val weekdayBit = 1 shl (appointment.get(Calendar.DAY_OF_WEEK) - 1)

        validateAppointment(
            BusinessEntity(workingDaysMask = weekdayBit, opensAtMinute = 9 * 60, closesAtMinute = 12 * 60),
            appointment.timeInMillis,
            60
        )
    }

    @Test
    fun rejectsBookingThatEndsAfterClosingTime() {
        val appointment = Calendar.getInstance().apply {
            set(2026, Calendar.MARCH, 3, 11, 30)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val weekdayBit = 1 shl (appointment.get(Calendar.DAY_OF_WEEK) - 1)

        assertThrows(IllegalArgumentException::class.java) {
            validateAppointment(
                BusinessEntity(workingDaysMask = weekdayBit, opensAtMinute = 9 * 60, closesAtMinute = 12 * 60),
                appointment.timeInMillis,
                60
            )
        }
    }

    @Test
    fun rejectsBookingOnClosedDay() {
        val appointment = Calendar.getInstance().apply {
            set(2026, Calendar.MARCH, 3, 10, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val openDay = 1 shl (appointment.get(Calendar.DAY_OF_WEEK) - 1)

        assertThrows(IllegalArgumentException::class.java) {
            validateAppointment(
                BusinessEntity(workingDaysMask = openDay.inv() and 127),
                appointment.timeInMillis,
                30
            )
        }
    }
}
