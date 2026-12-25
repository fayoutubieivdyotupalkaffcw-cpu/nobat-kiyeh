package ir.nobatkiyeh.app

import org.junit.Assert.assertEquals
import org.junit.Test

class CharacterLibraryTest {
    @Test
    fun catalogContainsExactlyFifteenDistinctCharactersPerGender() {
        assertEquals((0..29).toList(), customerCharacterLibrary.map { it.id })
        assertEquals(15, customerCharacterLibrary.count { it.gender == CharacterGender.FEMALE })
        assertEquals(15, customerCharacterLibrary.count { it.gender == CharacterGender.MALE })
        assertEquals(30, customerCharacterLibrary.map { it.visualSignature() }.distinct().size)
    }
}
