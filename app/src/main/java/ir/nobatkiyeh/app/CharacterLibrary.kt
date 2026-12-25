package ir.nobatkiyeh.app

enum class CharacterGender { FEMALE, MALE }

data class CustomerCharacter(
    val id: Int,
    val gender: CharacterGender,
    val skin: Long,
    val hair: Long,
    val clothing: Long,
    val hairstyle: Int,
    val faceShape: Int,
    val facialHair: Int,
    val accessory: Int
) {
    fun visualSignature(): List<Any> =
        listOf(gender, skin, hair, clothing, hairstyle, faceShape, facialHair, accessory)
}

private fun woman(
    id: Int, skin: Long, hair: Long, clothing: Long,
    hairstyle: Int, faceShape: Int, accessory: Int
) = CustomerCharacter(
    id, CharacterGender.FEMALE, skin, hair, clothing, hairstyle, faceShape, 0, accessory
)

private fun man(
    id: Int, skin: Long, hair: Long, clothing: Long,
    hairstyle: Int, faceShape: Int, facialHair: Int, accessory: Int
) = CustomerCharacter(
    id, CharacterGender.MALE, skin, hair, clothing, hairstyle, faceShape, facialHair, accessory
)

val customerCharacterLibrary = listOf(
    woman(0, 0xFFF3D7C0, 0xFF39271F, 0xFF3C6170, 0, 0, 0),
    woman(1, 0xFFE8BFA3, 0xFF1E1B1A, 0xFF9B5770, 1, 1, 1),
    woman(2, 0xFFD8A887, 0xFF704B37, 0xFF587A67, 2, 2, 2),
    woman(3, 0xFFC99277, 0xFF211E24, 0xFF705D93, 3, 3, 3),
    woman(4, 0xFFA96F56, 0xFF965D37, 0xFFBD765A, 4, 0, 4),
    woman(5, 0xFFF0CEB3, 0xFF3B2A25, 0xFF495D91, 1, 2, 0),
    woman(6, 0xFFD5A78A, 0xFF4F372F, 0xFFB58B56, 2, 3, 1),
    woman(7, 0xFFE7BD9C, 0xFF201B1B, 0xFF5B7184, 3, 0, 2),
    woman(8, 0xFFB77D68, 0xFF6D382B, 0xFF806552, 4, 1, 3),
    woman(9, 0xFFECCBB5, 0xFF34251F, 0xFF526D65, 0, 2, 4),
    woman(10, 0xFFF1C9B0, 0xFF8A6349, 0xFF976478, 2, 0, 1),
    woman(11, 0xFFBB876E, 0xFF241E1D, 0xFF52608C, 3, 2, 3),
    woman(12, 0xFFE3C0A5, 0xFF684A37, 0xFF6D7770, 4, 3, 0),
    woman(13, 0xFFC8957B, 0xFF3B2929, 0xFF9A6256, 1, 0, 2),
    woman(14, 0xFFECD0B9, 0xFF5A382B, 0xFF536F83, 0, 1, 4),
    man(15, 0xFFECCBB5, 0xFF292320, 0xFF3B526D, 0, 0, 1, 0),
    man(16, 0xFFCF9F81, 0xFF4A3025, 0xFF775746, 1, 1, 2, 1),
    man(17, 0xFFF1D8C5, 0xFF6B4C3A, 0xFF405F57, 2, 2, 0, 2),
    man(18, 0xFFB77B61, 0xFF22232B, 0xFF554E73, 3, 3, 3, 3),
    man(19, 0xFFDBB69C, 0xFF8A5739, 0xFF8B5C4D, 4, 0, 1, 4),
    man(20, 0xFFC58E71, 0xFF3A2C2B, 0xFF3D6776, 1, 2, 2, 0),
    man(21, 0xFFF0CDB5, 0xFF5C4336, 0xFF795B83, 2, 3, 0, 1),
    man(22, 0xFFA96F57, 0xFF302622, 0xFF585C67, 3, 0, 3, 2),
    man(23, 0xFFE4C4AC, 0xFF704A37, 0xFF996F3F, 4, 1, 1, 3),
    man(24, 0xFFD4A68B, 0xFF262126, 0xFF486A5D, 0, 2, 2, 4),
    man(25, 0xFFF2D6BE, 0xFF53382C, 0xFF344A68, 2, 1, 0, 3),
    man(26, 0xFFD9AD91, 0xFF735039, 0xFF7C5947, 3, 2, 3, 0),
    man(27, 0xFFBF896D, 0xFF302522, 0xFF44675C, 4, 3, 1, 1),
    man(28, 0xFFE7C3A6, 0xFF4A332B, 0xFF61547D, 0, 0, 2, 2),
    man(29, 0xFFC4977B, 0xFF80583E, 0xFF94614E, 1, 3, 0, 4)
)
