package com.example.sppg.utils

import org.json.JSONObject

/*
 * ========================================================================================
 * VERSI SPEED LKS (AKTIF) — HANYA 1 EXTENSION (3 BARIS)!
 * ========================================================================================
 * KENAPA MENDING DIPANGKAS?
 * - Di org.json bawaan Android, optInt(), optDouble(), optBoolean(), optJSONObject(), dan
 *   optJSONArray() SUDAH aman terhadap null!
 * - SATU-SATUNYA perangkap org.json Android adalah optString("notes") yang mengembalikan
 *   teks literal "null" saat nilai JSON adalah null.
 * - Jadi kita cukup bikin 1 extension super pendek `str(key)` saja!
 */
fun JSONObject.str(key: String, default: String = ""): String =
    if (isNull(key)) default else optString(key, default)

/*
 * ========================================================================================
 * VERSI PANJANG PDF (DI-COMMENT — TIDAK DIHAPUS)
 * ========================================================================================
 * Extension lengkap seperti di bawah bagus kalau punya 10 model class terpisah.
 * Di versi Speed LKS, semua sudah tergantikan cukup oleh str() + optInt/optDouble bawaan!
 *
fun JSONObject.stringOrNull(key: String): String? =
    if (isNull(key)) null else getString(key)

fun JSONObject.stringOr(key: String, default: String = ""): String =
    stringOrNull(key) ?: default

fun JSONObject.intOr(key: String, default: Int = 0): Int =
    if (isNull(key)) default else getInt(key)

fun JSONObject.doubleOr(key: String, default: Double = 0.0): Double =
    if (isNull(key)) default else getDouble(key)

fun JSONObject.booleanOr(key: String, default: Boolean = false): Boolean =
    if (isNull(key)) default else getBoolean(key)

fun JSONObject.objectOrNull(key: String): JSONObject? =
    if (isNull(key)) null else getJSONObject(key)

fun JSONObject.arrayOrEmpty(key: String): JSONArray =
    if (isNull(key)) JSONArray() else getJSONArray(key)

fun <T> JSONArray.mapObjects(transform: (JSONObject) -> T): List<T> =
    List(length()) { i -> transform(getJSONObject(i)) }

fun JSONArray.toStringList(): List<String> =
    List(length()) { i -> getString(i) }
*/
