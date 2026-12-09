package com.example.widget

import android.app.AlertDialog
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.example.data.DuljahPreferencesRepository
import kotlinx.coroutines.launch

class TasbihResetConfirmationActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setFinishOnTouchOutside(false)

        AlertDialog.Builder(this)
            .setTitle("تأكيد تصفير السبحة")
            .setMessage("سيُعاد العدد الحالي والجولات إلى الصفر. هل تريد المتابعة؟")
            .setNegativeButton("إلغاء") { _, _ -> finish() }
            .setPositiveButton("تصفير") { _, _ ->
                lifecycleScope.launch {
                    DuljahPreferencesRepository(applicationContext).resetTasbihSession(resetRounds = true)
                    finish()
                }
            }
            .setOnCancelListener { finish() }
            .show()
    }
}
