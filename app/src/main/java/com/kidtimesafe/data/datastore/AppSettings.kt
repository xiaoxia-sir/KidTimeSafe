package com.kidtimesafe.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "kid_time_safe_settings")

class AppSettings(private val context: Context) {

    private object Keys {
        val PARENT_PIN_HASH = stringPreferencesKey("parent_pin_hash")
        val PARENT_PIN_SALT = stringPreferencesKey("parent_pin_salt")
        val IS_SETUP_COMPLETE = booleanPreferencesKey("is_setup_complete")
        val IS_IN_CHILD_MODE = booleanPreferencesKey("is_in_child_mode")
        val WHITELIST_PACKAGES = stringSetPreferencesKey("whitelist_packages")

        // 解锁模式
        val UNLOCK_MODE = stringPreferencesKey("unlock_mode") // quiz / exam

        // 快速答题模式
        val AGE_GROUP = stringPreferencesKey("age_group")
        val QUESTION_TYPES = stringSetPreferencesKey("question_types")
        val QUESTION_COUNT = intPreferencesKey("question_count")
        val DIFFICULTY = stringPreferencesKey("difficulty")
        val QUIZ_FIXED_MINUTES = intPreferencesKey("quiz_fixed_minutes")

        // 试卷模式
        val ACTIVE_EXAM_ID = longPreferencesKey("active_exam_id")

        // 通用
        val DAILY_LIMIT_MINUTES = intPreferencesKey("daily_limit_minutes")
        val EMERGENCY_CONTACT = stringPreferencesKey("emergency_contact")
        val REMAINING_SECONDS = longPreferencesKey("remaining_seconds")

        // 密码锁定
        val FAILED_ATTEMPTS = intPreferencesKey("failed_attempts")
        val LOCK_UNTIL = longPreferencesKey("lock_until")
    }

    // ===== 密码 =====
    val parentPinHash: Flow<String> = context.dataStore.data.map { it[Keys.PARENT_PIN_HASH] ?: "" }
    val parentPinSalt: Flow<String> = context.dataStore.data.map { it[Keys.PARENT_PIN_SALT] ?: "" }

    suspend fun saveParentPin(hash: String, salt: String) {
        context.dataStore.edit {
            it[Keys.PARENT_PIN_HASH] = hash
            it[Keys.PARENT_PIN_SALT] = salt
        }
    }

    val isSetupComplete: Flow<Boolean> = context.dataStore.data.map { it[Keys.IS_SETUP_COMPLETE] ?: false }

    suspend fun setSetupComplete(complete: Boolean) {
        context.dataStore.edit { it[Keys.IS_SETUP_COMPLETE] = complete }
    }

    // ===== 儿童模式 =====
    val isInChildMode: Flow<Boolean> = context.dataStore.data.map { it[Keys.IS_IN_CHILD_MODE] ?: false }

    suspend fun setInChildMode(inChildMode: Boolean) {
        context.dataStore.edit { it[Keys.IS_IN_CHILD_MODE] = inChildMode }
    }

    // ===== 白名单 =====
    val whitelistPackages: Flow<Set<String>> = context.dataStore.data.map { it[Keys.WHITELIST_PACKAGES] ?: emptySet() }

    suspend fun saveWhitelistPackages(packages: Set<String>) {
        context.dataStore.edit { it[Keys.WHITELIST_PACKAGES] = packages }
    }

    // ===== 解锁模式 =====
    val unlockMode: Flow<String> = context.dataStore.data.map { it[Keys.UNLOCK_MODE] ?: "quiz" }

    suspend fun setUnlockMode(mode: String) {
        context.dataStore.edit { it[Keys.UNLOCK_MODE] = mode }
    }

    // ===== 快速答题配置 =====
    val ageGroup: Flow<String> = context.dataStore.data.map { it[Keys.AGE_GROUP] ?: "7-9" }
    val questionTypes: Flow<Set<String>> = context.dataStore.data.map { it[Keys.QUESTION_TYPES] ?: setOf("math") }
    val questionCount: Flow<Int> = context.dataStore.data.map { it[Keys.QUESTION_COUNT] ?: 5 }
    val difficulty: Flow<String> = context.dataStore.data.map { it[Keys.DIFFICULTY] ?: "basic" }
    val quizFixedMinutes: Flow<Int> = context.dataStore.data.map { it[Keys.QUIZ_FIXED_MINUTES] ?: 30 }

    suspend fun saveQuizSettings(ageGroup: String, types: Set<String>, count: Int, difficulty: String, minutes: Int) {
        context.dataStore.edit {
            it[Keys.AGE_GROUP] = ageGroup
            it[Keys.QUESTION_TYPES] = types
            it[Keys.QUESTION_COUNT] = count
            it[Keys.DIFFICULTY] = difficulty
            it[Keys.QUIZ_FIXED_MINUTES] = minutes
        }
    }

    // ===== 试卷模式 =====
    val activeExamId: Flow<Long> = context.dataStore.data.map { it[Keys.ACTIVE_EXAM_ID] ?: 0L }

    suspend fun setActiveExamId(examId: Long) {
        context.dataStore.edit { it[Keys.ACTIVE_EXAM_ID] = examId }
    }

    // ===== 通用配置 =====
    val dailyLimitMinutes: Flow<Int> = context.dataStore.data.map { it[Keys.DAILY_LIMIT_MINUTES] ?: 120 }

    suspend fun setDailyLimitMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.DAILY_LIMIT_MINUTES] = minutes }
    }

    val emergencyContact: Flow<String> = context.dataStore.data.map { it[Keys.EMERGENCY_CONTACT] ?: "" }

    suspend fun setEmergencyContact(phone: String) {
        context.dataStore.edit { it[Keys.EMERGENCY_CONTACT] = phone }
    }

    val remainingSeconds: Flow<Long> = context.dataStore.data.map { it[Keys.REMAINING_SECONDS] ?: 0L }

    suspend fun setRemainingSeconds(seconds: Long) {
        context.dataStore.edit { it[Keys.REMAINING_SECONDS] = seconds }
    }

    // ===== 密码锁定 =====
    val failedAttempts: Flow<Int> = context.dataStore.data.map { it[Keys.FAILED_ATTEMPTS] ?: 0 }
    val lockUntil: Flow<Long> = context.dataStore.data.map { it[Keys.LOCK_UNTIL] ?: 0L }

    suspend fun recordFailedAttempt() {
        context.dataStore.edit {
            val attempts = (it[Keys.FAILED_ATTEMPTS] ?: 0) + 1
            it[Keys.FAILED_ATTEMPTS] = attempts
            if (attempts >= 5) {
                it[Keys.LOCK_UNTIL] = System.currentTimeMillis() + 10 * 60 * 1000 // 10分钟
            }
        }
    }

    suspend fun resetFailedAttempts() {
        context.dataStore.edit {
            it[Keys.FAILED_ATTEMPTS] = 0
            it[Keys.LOCK_UNTIL] = 0L
        }
    }
}
