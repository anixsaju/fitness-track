package com.example

import com.example.data.LocalDateKeys
import com.example.data.MinutesValidationResult
import com.example.data.MinutesValidator
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CampusFitUnitTest {

  @Test
  fun `minutes validator accepts boundary whole numbers`() {
    assertEquals(MinutesValidationResult.Valid(1), MinutesValidator.validate("1"))
    assertEquals(MinutesValidationResult.Valid(30), MinutesValidator.validate(" 30 "))
    assertEquals(MinutesValidationResult.Valid(1440), MinutesValidator.validate("1440"))
  }

  @Test
  fun `minutes validator rejects empty decimals negatives and out of range`() {
    assertTrue(MinutesValidator.validate("") is MinutesValidationResult.Invalid)
    assertTrue(MinutesValidator.validate("   ") is MinutesValidationResult.Invalid)
    assertTrue(MinutesValidator.validate("0") is MinutesValidationResult.Invalid)
    assertTrue(MinutesValidator.validate("-5") is MinutesValidationResult.Invalid)
    assertTrue(MinutesValidator.validate("12.5") is MinutesValidationResult.Invalid)
    assertTrue(MinutesValidator.validate("1441") is MinutesValidationResult.Invalid)
    assertTrue(MinutesValidator.validate("abc") is MinutesValidationResult.Invalid)
  }

  @Test
  fun `last seven days ends with today and crosses month boundary`() {
    val utc = TimeZone.getTimeZone("UTC")
    val days = LocalDateKeys.lastSevenDayKeys("2027-01-03", utc)
    assertEquals(
      listOf(
        "2026-12-28",
        "2026-12-29",
        "2026-12-30",
        "2026-12-31",
        "2027-01-01",
        "2027-01-02",
        "2027-01-03",
      ),
      days,
    )
  }
}
