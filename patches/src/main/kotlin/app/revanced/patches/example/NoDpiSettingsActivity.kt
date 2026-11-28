package app.revanced.patches.nodpi

import android.app.Activity
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView

class NoDpiSettingsActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val textView = TextView(this)
        textView.text = "NoDPI Settings"
        textView.textSize = 20f
        setContentView(textView)
    }
    
    companion object {
        fun addSettings(activity: Activity) {
            // Добавляем пункт настроек в меню YouTube
            // Это упрощённая версия - в реальности нужно модифицировать XML настроек
        }
    }
}
