package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.model.Field
import com.example.data.model.Section
import org.json.JSONArray
import org.json.JSONObject

class Converters {

    @TypeConverter
    fun fromSectionList(sections: List<Section>?): String {
        if (sections == null) return "[]"
        val mainArray = JSONArray()
        for (sec in sections) {
            val secObj = JSONObject().apply {
                put("id", sec.id)
                put("sectionTitle", sec.sectionTitle)
                put("isSystemDefault", sec.isSystemDefault)
                
                val fieldsArray = JSONArray()
                for (field in sec.fields) {
                    val fieldObj = JSONObject().apply {
                        put("id", field.id)
                        put("fieldLabel", field.fieldLabel)
                        put("fieldValue", field.fieldValue)
                        put("fieldType", field.fieldType)
                    }
                    fieldsArray.put(fieldObj)
                }
                put("fields", fieldsArray)
            }
            mainArray.put(secObj)
        }
        return mainArray.toString()
    }

    @TypeConverter
    fun toSectionList(jsonStr: String?): List<Section> {
        if (jsonStr.isNullOrEmpty()) return emptyList()
        val sections = mutableListOf<Section>()
        try {
            val mainArray = JSONArray(jsonStr)
            for (i in 0 until mainArray.length()) {
                val secObj = mainArray.getJSONObject(i)
                val id = secObj.optString("id", "")
                val sectionTitle = secObj.optString("sectionTitle", "")
                val isSystemDefault = secObj.optBoolean("isSystemDefault", false)
                
                val fieldsList = mutableListOf<Field>()
                val fieldsArray = secObj.optJSONArray("fields")
                if (fieldsArray != null) {
                    for (j in 0 until fieldsArray.length()) {
                        val fieldObj = fieldsArray.getJSONObject(j)
                        val fId = fieldObj.optString("id", "")
                        val fLabel = fieldObj.optString("fieldLabel", "")
                        val fValue = fieldObj.optString("fieldValue", "")
                        val fType = fieldObj.optString("fieldType", "TEXT")
                        fieldsList.add(Field(fId, fLabel, fValue, fType))
                    }
                }
                sections.add(Section(id, sectionTitle, isSystemDefault, fieldsList))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return sections
    }
}
