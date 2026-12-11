package com.example.pyclone

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.*
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
import java.io.File
import kotlin.concurrent.thread

class MainActivity : Activity() {

    private lateinit var editor: EditText
    private lateinit var output: TextView
    private val file by lazy { File(filesDir, "main.py") }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!Python.isStarted()) Python.start(AndroidPlatform(this))

        val mono = Typeface.MONOSPACE
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#1E1E1E"))
        }

        // Toolbar
        val bar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        fun btn(label: String, onClick: () -> Unit) = Button(this).apply {
            text = label
            layoutParams = LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f)
            setOnClickListener { onClick() }
        }
        bar.addView(btn("▶ Run") { runCode() })
        bar.addView(btn("Save") { save() })
        bar.addView(btn("Open") { load() })
        bar.addView(btn("Clear") { output.text = "" })

        // Editor
        editor = EditText(this).apply {
            typeface = mono
            textSize = 14f
            setTextColor(Color.parseColor("#D4D4D4"))
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            gravity = Gravity.TOP or Gravity.START
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or
                InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            setHorizontallyScrolling(true)
            setText(if (file.exists()) file.readText() else "print('Hello from Python!')\n")
        }

        // Console
        output = TextView(this).apply {
            typeface = mono
            textSize = 13f
            setTextColor(Color.parseColor("#9CDCFE"))
            setPadding(16, 8, 16, 8)
            setTextIsSelectable(true)
        }
        val outScroll = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#111111"))
            addView(output)
        }

        // Quick-insert row for symbols that are awkward on phone keyboards
        val keys = HorizontalScrollView(this)
        val keyRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf("    ", "(", ")", "[", "]", "{", "}", ":", "\"", "'", "=", "_", "#").forEach { k ->
            keyRow.addView(Button(this).apply {
                text = if (k.isBlank()) "TAB" else k
                isAllCaps = false
                setOnClickListener { editor.text.insert(editor.selectionStart.coerceAtLeast(0), k) }
            })
        }
        keys.addView(keyRow)

        root.addView(bar, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        root.addView(editor, LinearLayout.LayoutParams(MATCH_PARENT, 0, 3f))
        root.addView(keys, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        root.addView(outScroll, LinearLayout.LayoutParams(MATCH_PARENT, 0, 2f))
        setContentView(root)
    }

    private fun runCode() {
        val code = editor.text.toString()
        output.text = "Running…\n"
        thread {
            val result = try {
                Python.getInstance().getModule("runner").callAttr("run", code).toString()
            } catch (e: Exception) { e.toString() }
            runOnUiThread { output.text = result }
        }
    }

    private fun save() {
        file.writeText(editor.text.toString())
        Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show()
    }

    private fun load() {
        if (file.exists()) editor.setText(file.readText())
        else Toast.makeText(this, "Nothing saved yet", Toast.LENGTH_SHORT).show()
    }
}
