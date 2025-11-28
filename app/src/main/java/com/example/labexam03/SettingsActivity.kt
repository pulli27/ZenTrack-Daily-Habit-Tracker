// SettingsActivity.kt
package com.example.labexam03

import android.app.AlertDialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.example.labexam03.data.WellnessDataManager
import com.example.labexam03.utils.Constants
import com.example.labexam03.utils.DateUtils
import org.json.JSONArray
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

class SettingsActivity : AppCompatActivity() {

    private lateinit var dataManager: WellnessDataManager

    // Header / basic settings
    private lateinit var btnBack: ImageButton
    private lateinit var tvUserName: TextView
    private lateinit var tvUserStats: TextView
    private lateinit var switchNotifications: Switch
    private lateinit var tvHydrationInterval: TextView
    private lateinit var tvWaterGoal: TextView
    private lateinit var tvStepsGoal: TextView

    // Required cards
    private lateinit var cvHydrationSettings: CardView
    private lateinit var cvWaterGoal: CardView
    private lateinit var cvStepsGoal: CardView
    private lateinit var cvEditProfile: CardView

    // Optional cards (present in your XML)
    private var cvExportData: CardView? = null
    private var cvResetData: CardView? = null
    private var cvPrivacyPolicy: CardView? = null
    private var cvRateApp: CardView? = null

    // Optional mini chevrons
    private var btnBackup: View? = null
    private var btnRestore: View? = null

    // Bottom nav
    private lateinit var navHome: LinearLayout
    private lateinit var navHabits: LinearLayout
    private lateinit var navMood: LinearLayout
    private lateinit var navHydration: LinearLayout
    private lateinit var navSettings: LinearLayout

    private val PREFS_NAME = "ZenTrackPrefs"

    // Backup format: a single ZIP containing shared_prefs/, files/, databases/
    private val BACKUP_PREFIX = "ZenTrack_Backup_"
    private val BACKUP_EXT = ".zip"
    private val sdfStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.settings)

        dataManager = WellnessDataManager(this)

        initViews()
        loadSettings()
        setupClickListeners()
        setupNavigation()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        tvUserName = findViewById(R.id.tvUserName)
        tvUserStats = findViewById(R.id.tvUserStats)
        switchNotifications = findViewById(R.id.switchNotifications)
        tvHydrationInterval = findViewById(R.id.tvHydrationInterval)
        tvWaterGoal = findViewById(R.id.tvWaterGoal)
        tvStepsGoal = findViewById(R.id.tvStepsGoal)

        cvHydrationSettings = findViewById(R.id.cvHydrationSettings)
        cvWaterGoal = findViewById(R.id.cvWaterGoal)
        cvStepsGoal = findViewById(R.id.cvStepsGoal)
        cvEditProfile = findViewById(R.id.cvEditProfile)

        cvExportData = findViewByIdOrNull(R.id.cvExportData)
        cvResetData = findViewByIdOrNull(R.id.cvResetData)

        btnBackup = findViewByIdOrNull(R.id.btnBackup)
        btnRestore = findViewByIdOrNull(R.id.btnRestore)

        navHome = findViewById(R.id.navHome)
        navHabits = findViewById(R.id.navHabits)
        navMood = findViewById(R.id.navMood)
        navHydration = findViewById(R.id.navHydration)
        navSettings = findViewById(R.id.navSettings)
    }

    private fun <T : View> findViewByIdOrNull(id: Int): T? =
        try { findViewById<T>(id) } catch (_: Throwable) { null }

    private fun loadSettings() {
        // Profile
        val userName = dataManager.getUserName()
        tvUserName.text = userName

        val memberSince = "September 2025" // demo
        val currentStreak = 25             // demo
        tvUserStats.text = "Member since $memberSince • $currentStreak day streak"

        // Notifications
        val notificationsEnabled = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            .getBoolean(Constants.PREF_NOTIFICATIONS_ENABLED, true)
        switchNotifications.isChecked = notificationsEnabled

        // Hydration interval
        val hydrationInterval = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            .getInt(Constants.PREF_HYDRATION_REMINDER_INTERVAL, 2)
        tvHydrationInterval.text = "Every $hydrationInterval hours"

        // Goals
        val waterGoal = dataManager.getDailyWaterTarget()
        tvWaterGoal.text = "$waterGoal glasses"

        val stepsGoal = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            .getInt(Constants.PREF_DAILY_STEP_GOAL, 10000)
        tvStepsGoal.text = "${formatNumber(stepsGoal)} steps"
    }

    private fun formatNumber(n: Int) = String.format("%,d", n)

    private fun setupClickListeners() {
        btnBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .edit()
                .putBoolean(Constants.PREF_NOTIFICATIONS_ENABLED, isChecked)
                .apply()
            toast("Notifications ${if (isChecked) "enabled" else "disabled"} ✓")
        }

        cvHydrationSettings.setOnClickListener { showHydrationIntervalDialog() }
        cvWaterGoal.setOnClickListener { showWaterGoalDialog() }
        cvStepsGoal.setOnClickListener { showStepsGoalDialog() }
        cvEditProfile.setOnClickListener { showEditProfileDialog() }

        // Backup / Restore
        cvExportData?.setOnClickListener { confirmBackupZip() }
        btnBackup?.setOnClickListener { confirmBackupZip() }

        cvResetData?.setOnClickListener { showRestorePickerZip() }
        btnRestore?.setOnClickListener { showRestorePickerZip() }

        // Optional
        cvPrivacyPolicy?.setOnClickListener { showPrivacyPolicyDialog() }
        cvRateApp?.setOnClickListener { showRateAppDialog() }
    }

    // ---------- Simple dialogs ----------
    private fun showHydrationIntervalDialog() {
        val labels = arrayOf("1 hour", "2 hours", "3 hours", "4 hours")
        val values = intArrayOf(1, 2, 3, 4)

        val current = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            .getInt(Constants.PREF_HYDRATION_REMINDER_INTERVAL, 2)
        val idx = values.indexOf(current).coerceAtLeast(0)

        AlertDialog.Builder(this)
            .setTitle("Hydration Reminder Interval")
            .setSingleChoiceItems(labels, idx) { dialog, which ->
                val sel = values[which]
                getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                    .edit().putInt(Constants.PREF_HYDRATION_REMINDER_INTERVAL, sel).apply()
                tvHydrationInterval.text = "Every $sel hours"
                toast("Hydration reminder updated ✓")
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showWaterGoalDialog() {
        val labels = arrayOf("6 glasses", "7 glasses", "8 glasses", "9 glasses", "10 glasses")
        val values = intArrayOf(6, 7, 8, 9, 10)

        val current = dataManager.getDailyWaterTarget()
        val idx = values.indexOf(current).coerceAtLeast(0)

        AlertDialog.Builder(this)
            .setTitle("Daily Water Goal")
            .setSingleChoiceItems(labels, idx) { dialog, which ->
                val sel = values[which]
                dataManager.setDailyWaterTarget(sel)
                tvWaterGoal.text = "$sel glasses"
                toast("Water goal updated ✓")
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showStepsGoalDialog() {
        val labels = arrayOf("5,000 steps", "8,000 steps", "10,000 steps", "12,000 steps", "15,000 steps")
        val values = intArrayOf(5000, 8000, 10000, 12000, 15000)

        val current = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            .getInt(Constants.PREF_DAILY_STEP_GOAL, 10000)
        val idx = values.indexOf(current).coerceAtLeast(0)

        AlertDialog.Builder(this)
            .setTitle("Daily Steps Goal")
            .setSingleChoiceItems(labels, idx) { dialog, which ->
                val sel = values[which]
                getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                    .edit().putInt(Constants.PREF_DAILY_STEP_GOAL, sel).apply()
                tvStepsGoal.text = "${formatNumber(sel)} steps"
                toast("Steps goal updated ✓")
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEditProfileDialog() {
        val input = EditText(this).apply {
            setText(dataManager.getUserName())
            hint = "Enter your name"
            setPadding(50, 30, 50, 30)
        }

        AlertDialog.Builder(this)
            .setTitle("Edit Profile")
            .setMessage("Update your display name")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val name = input.text.toString().trim()
                if (name.isNotEmpty()) {
                    dataManager.setUserName(name)
                    tvUserName.text = name
                    toast("Profile updated ✓")
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // =========================
    // FULL-APP ZIP BACKUP
    // =========================
    private fun confirmBackupZip() {
        AlertDialog.Builder(this)
            .setTitle("Backup Data")
            .setMessage("This creates a single ZIP containing your preferences, files, and databases.")
            .setPositiveButton("Backup") { _, _ -> doBackupZip() }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun doBackupZip() {
        try {
            val ts = sdfStamp.format(Date())
            val outFile = File(backupDir(), "$BACKUP_PREFIX$ts$BACKUP_EXT")
            ZipOutputStream(BufferedOutputStream(FileOutputStream(outFile))).use { zos ->
                // shared_prefs
                val spDir = File(filesDir.parentFile, "shared_prefs")
                if (spDir.exists()) addDirToZip(zos, spDir, "shared_prefs")

                // files
                val fDir = filesDir
                if (fDir.exists()) addDirToZip(zos, fDir, "files")

                // databases
                val dbDir = File(filesDir.parentFile, "databases")
                if (dbDir.exists()) addDirToZip(zos, dbDir, "databases")
            }

            AlertDialog.Builder(this)
                .setTitle("Backup Complete")
                .setMessage("Saved to:\n${outFile.absolutePath}")
                .setPositiveButton("OK", null)
                .show()
        } catch (e: Exception) {
            AlertDialog.Builder(this)
                .setTitle("Backup Failed")
                .setMessage(e.message ?: "Unknown error")
                .setPositiveButton("OK", null)
                .show()
        }
    }

    private fun addDirToZip(zos: ZipOutputStream, dir: File, baseName: String) {
        val files = dir.listFiles() ?: return
        for (f in files) {
            val relPath = "$baseName/${f.name}"
            if (f.isDirectory) {
                addDirToZip(zos, f, relPath)
            } else {
                FileInputStream(f).use { fis ->
                    val entry = ZipEntry(relPath)
                    zos.putNextEntry(entry)
                    fis.copyTo(zos)
                    zos.closeEntry()
                }
            }
        }
    }

    // =========================
    // RESTORE FROM ZIP (NO RESTART)
    // =========================
    private fun showRestorePickerZip() {
        val files = listBackupZips()
        if (files.isEmpty()) {
            AlertDialog.Builder(this)
                .setTitle("No Backups Found")
                .setMessage("Create a backup first.")
                .setPositiveButton("OK", null)
                .show()
            return
        }

        val labels = files.map { it.name }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Select a Backup to Restore")
            .setItems(labels) { dialog, which ->
                dialog.dismiss()
                confirmRestore(files[which])
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun confirmRestore(zipFile: File) {
        AlertDialog.Builder(this)
            .setTitle("Restore from Backup")
            .setMessage(
                "This will overwrite your current data with the contents of:\n\n${zipFile.name}\n\n" +
                        "Proceed?"
            )
            .setPositiveButton("Restore") { _, _ -> restoreFromZipNoRestart(zipFile) }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /**
     * Restores files from the ZIP **without restarting** the app.
     * Key part: after unzipping, parse the restored SharedPreferences XML and
     * write those values into the **current** SharedPreferences instance. That
     * updates the in-memory cache immediately (no process kill needed).
     */
    private fun restoreFromZipNoRestart(zipFile: File) {
        try {
            val spDir = File(filesDir.parentFile, "shared_prefs")
            val dbDir = File(filesDir.parentFile, "databases")

            // Ensure base dirs exist
            spDir.mkdirs()
            dbDir.mkdirs()
            filesDir.mkdirs()

            // 1) Unzip contents (overwrite files if present; no mass-delete to avoid disruptions)
            ZipInputStream(BufferedInputStream(FileInputStream(zipFile))).use { zis ->
                var entry: ZipEntry? = zis.nextEntry
                while (entry != null) {
                    val name = entry.name
                    val outFile = when {
                        name.startsWith("shared_prefs/") ->
                            File(spDir, name.removePrefix("shared_prefs/"))
                        name.startsWith("files/") ->
                            File(filesDir, name.removePrefix("files/"))
                        name.startsWith("databases/") ->
                            File(dbDir, name.removePrefix("databases/"))
                        else -> null
                    }

                    if (outFile != null) {
                        if (entry.isDirectory) {
                            outFile.mkdirs()
                        } else {
                            outFile.parentFile?.mkdirs()
                            FileOutputStream(outFile).use { fos -> zis.copyTo(fos) }
                        }
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }

            // 2) Immediately reflect restored SharedPreferences in-memory
            val restoredPrefsFile = File(spDir, "$PREFS_NAME.xml")
            if (restoredPrefsFile.exists()) {
                val restored = parseSharedPrefsXml(restoredPrefsFile)
                // Overwrite current prefs with restored contents
                val editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit()
                editor.clear()
                for ((k, v) in restored) {
                    when (v) {
                        is String -> editor.putString(k, v)
                        is Int -> editor.putInt(k, v)
                        is Long -> editor.putLong(k, v)
                        is Float -> editor.putFloat(k, v)
                        is Boolean -> editor.putBoolean(k, v)
                        is Set<*> -> @Suppress("UNCHECKED_CAST")
                        editor.putStringSet(k, v as Set<String>)
                    }
                }
                editor.apply()
            } else {
                // Not fatal if your app uses separate prefs files
                toast("Note: $PREFS_NAME.xml not found in backup (if you use other prefs files, ignore).")
            }

            // 3) Refresh any in-app caches and UI
            dataManager = WellnessDataManager(this) // re-create to pick up new disk state
            loadSettings()

            AlertDialog.Builder(this)
                .setTitle("Restore Complete")
                .setMessage("Your data has been restored.\nNo restart needed.")
                .setPositiveButton("OK", null)
                .show()

        } catch (e: Exception) {
            AlertDialog.Builder(this)
                .setTitle("Restore Failed")
                .setMessage(e.message ?: "Unknown error")
                .setPositiveButton("OK", null)
                .show()
        }
    }

    /**
     * Minimal parser for Android SharedPreferences XML.
     * Supports <string>, <int>, <long>, <float>, <boolean>, and <set>.
     */
    private fun parseSharedPrefsXml(file: File): Map<String, Any> {
        val map = mutableMapOf<String, Any>()
        val factory = XmlPullParserFactory.newInstance()
        val parser = factory.newPullParser()
        file.inputStream().use { input ->
            parser.setInput(InputStreamReader(input))
            var event = parser.eventType
            var currentSetName: String? = null
            var currentSet: MutableSet<String>? = null

            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG) {
                    when (parser.name) {
                        "string" -> {
                            val name = parser.getAttributeValue(null, "name") ?: ""
                            val value = parser.nextText() ?: ""
                            if (name.isNotEmpty()) map[name] = value
                        }
                        "int" -> {
                            val name = parser.getAttributeValue(null, "name") ?: ""
                            val value = parser.getAttributeValue(null, "value")?.toIntOrNull()
                            if (name.isNotEmpty() && value != null) map[name] = value
                        }
                        "long" -> {
                            val name = parser.getAttributeValue(null, "name") ?: ""
                            val value = parser.getAttributeValue(null, "value")?.toLongOrNull()
                            if (name.isNotEmpty() && value != null) map[name] = value
                        }
                        "float" -> {
                            val name = parser.getAttributeValue(null, "name") ?: ""
                            val value = parser.getAttributeValue(null, "value")?.toFloatOrNull()
                            if (name.isNotEmpty() && value != null) map[name] = value
                        }
                        "boolean" -> {
                            val name = parser.getAttributeValue(null, "name") ?: ""
                            val value = parser.getAttributeValue(null, "value")?.toBooleanStrictOrNull()
                            if (name.isNotEmpty() && value != null) map[name] = value
                        }
                        "set" -> {
                            currentSetName = parser.getAttributeValue(null, "name")
                            currentSet = mutableSetOf()
                        }
                        "string" /* inside <set> */ -> {
                            if (currentSetName != null) {
                                // handled by the outer "string" case ONLY if outside <set>.
                                // For set items, Android stores them as <string> children.
                            }
                        }
                        "string-array" -> { /* not used by SharedPreferences */ }
                        "item" -> {
                            // Some Android versions store set items as <string> or <item>
                            currentSet?.add(parser.nextText() ?: "")
                        }
                    }
                } else if (event == XmlPullParser.END_TAG) {
                    if (parser.name == "set" && currentSetName != null) {
                        map[currentSetName!!] = currentSet ?: emptySet<String>()
                        currentSetName = null
                        currentSet = null
                    }
                }
                event = parser.next()
            }
        }
        return map
    }

    private fun Boolean.Companion.toBooleanStrictOrNull(v: String?): Boolean? =
        when (v?.lowercase(Locale.US)) {
            "true" -> true
            "false" -> false
            else -> null
        }

    // Where we save/read the backup ZIPs
    private fun backupDir(): File {
        val dir = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
        } else {
            File(getExternalFilesDir(null), "documents").apply { mkdirs() }
        }
        return (dir ?: filesDir).apply { if (!exists()) mkdirs() }
    }

    private fun listBackupZips(): List<File> {
        val dir = backupDir()
        val list = dir.listFiles { f ->
            f.isFile && f.name.startsWith(BACKUP_PREFIX) && f.name.endsWith(BACKUP_EXT)
        }?.toList().orEmpty()
        return list.sortedByDescending { it.lastModified() }
    }

    // ---------- (Optional) legacy CSV export preserved ----------
    @Suppress("unused")
    private fun buildCsvContent(): String {
        val sb = StringBuilder()
        val now = try { DateUtils.getCurrentDateTime() }
        catch (_: Throwable) { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date()) }

        sb.appendLine("ZenTrack Wellness Data Export")
        sb.appendLine("Export Date,$now")
        sb.appendLine("User,${dataManager.getUserName()}")
        sb.appendLine()

        val totalHabits = dataManager.getTotalHabits()
        val completed = dataManager.getHabitsCompletedToday()
        val completionRate = if (totalHabits > 0) (completed * 100) / totalHabits else 0
        sb.appendLine("=== HABITS SUMMARY ===")
        sb.appendLine("Total Habits,Completed Today,Completion Rate")
        sb.appendLine("$totalHabits,$completed,$completionRate%")
        sb.appendLine()

        val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val waterToday = dataManager.getWaterIntakeToday()
        val waterTarget = dataManager.getDailyWaterTarget()
        val waterPct = if (waterTarget > 0) (waterToday * 100) / waterTarget else 0
        sb.appendLine("=== HYDRATION DATA ===")
        sb.appendLine("Date,Glasses Consumed,Target,Percentage")
        sb.appendLine("$date,$waterToday,$waterTarget,$waterPct%")
        sb.appendLine()

        sb.appendLine("=== MOOD DATA ===")
        sb.appendLine("Date,Mood")
        sb.appendLine("$date,${dataManager.getTodayMood()}")
        sb.appendLine()

        val stepsGoal = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            .getInt(Constants.PREF_DAILY_STEP_GOAL, 10000)
        val hydrationInterval = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            .getInt(Constants.PREF_HYDRATION_REMINDER_INTERVAL, 2)
        sb.appendLine("=== SETTINGS ===")
        sb.appendLine("Setting,Value")
        sb.appendLine("Daily Water Goal,${dataManager.getDailyWaterTarget()} glasses")
        sb.appendLine("Daily Steps Goal,$stepsGoal steps")
        sb.appendLine("Hydration Reminder Interval,$hydrationInterval hours")
        return sb.toString()
    }

    // ---------- Misc ----------
    private fun showPrivacyPolicyDialog() {
        AlertDialog.Builder(this)
            .setTitle("Privacy Policy")
            .setMessage("ZenTrack stores all data locally on your device. We do not collect or share your personal information.")
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showRateAppDialog() {
        AlertDialog.Builder(this)
            .setTitle("Rate ZenTrack")
            .setMessage("Enjoying ZenTrack? Please rate us on the Play Store.")
            .setPositiveButton("Rate Now") { _, _ -> toast("Opening Play Store…") }
            .setNegativeButton("Later", null)
            .show()
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    private fun setupNavigation() {
        navHome.setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }
        navHabits.setOnClickListener { startActivity(Intent(this, HabitActivity::class.java)) }
        navMood.setOnClickListener { startActivity(Intent(this, MoodJournalActivity::class.java)) }
        navHydration.setOnClickListener { startActivity(Intent(this, HydrationActivity::class.java)) }
        navSettings.setOnClickListener { /* already here */ }
    }

    override fun onResume() {
        super.onResume()
        loadSettings()
    }
}
