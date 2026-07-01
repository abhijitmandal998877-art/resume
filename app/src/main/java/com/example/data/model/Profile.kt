package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "profiles")
data class Profile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val photoPath: String? = null,
    val showPhoto: Boolean = true,
    val photoShape: String = "CIRCLE", // "CIRCLE" or "SQUARE"
    val accentColor: String = "#0D6EFD", // default neon blue
    val pageSize: String = "A4", // "A4" or "LETTER"
    val sections: List<Section> = emptyList()
)

data class Section(
    val id: String = UUID.randomUUID().toString(),
    val sectionTitle: String,
    val isSystemDefault: Boolean = false,
    val fields: List<Field> = emptyList()
)

data class Field(
    val id: String = UUID.randomUUID().toString(),
    val fieldLabel: String,
    val fieldValue: String,
    val fieldType: String = "TEXT" // "TEXT", "DATE", "MULTI_LINE"
) {
    companion object {
        const val TYPE_TEXT = "TEXT"
        const val TYPE_DATE = "DATE"
        const val TYPE_MULTI_LINE = "MULTI_LINE"
    }
}
