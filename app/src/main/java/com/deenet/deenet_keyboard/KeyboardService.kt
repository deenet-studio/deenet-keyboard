package com.deenet.deenet_keyboard

import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.InputConnection
import android.widget.Button
import android.widget.GridLayout

class KeyboardService : InputMethodService() {

    private lateinit var translator: KeyboardTranslator
    private var isRussian = true
    private var keyboardView: View? = null
    private var btnLang: Button? = null
    private val keyButtons = mutableListOf<Button>()

    override fun onCreate() {
        super.onCreate()
        translator = KeyboardTranslator()
        val prefs = getSharedPreferences("deenet_prefs", MODE_PRIVATE)
        isRussian = prefs.getBoolean("is_russian", true)
    }

    override fun onCreateInputView(): View {
        val view = layoutInflater.inflate(R.layout.keyboard_view, null)
        keyboardView = view
        setupKeyboard(view)
        return view
    }

    private fun setupKeyboard(view: View) {
        btnLang = view.findViewById(R.id.btn_lang)
        val btnDelete = view.findViewById<Button>(R.id.btn_delete)
        val btnHide = view.findViewById<Button>(R.id.btn_hide)
        val btnSpace = view.findViewById<Button>(R.id.btn_space)
        val btnEnter = view.findViewById<Button>(R.id.btn_enter)
        val grid = view.findViewById<GridLayout>(R.id.keys_grid)

        btnLang?.setOnClickListener { toggleLanguage() }
        btnDelete.setOnClickListener { deleteLast() }
        btnHide.setOnClickListener { requestHideSelf(0) }
        btnSpace.setOnClickListener { commitText(" ") }
        btnEnter.setOnClickListener { sendEnter() }

        initKeyGrid(grid)
        updateUI()
    }

    private fun initKeyGrid(grid: GridLayout) {
        grid.removeAllViews()
        keyButtons.clear()
        
        // We always use 33 keys for Russian as base count
        val totalKeys = 33
        for (i in 0 until totalKeys) {
            val button = Button(this).apply {
                setBackgroundResource(R.drawable.key_selector)
                setTextColor(0xFFFFFFFF.toInt())
                textSize = 16f
                setPadding(0, 0, 0, 0)
                val params = GridLayout.LayoutParams().apply {
                    width = 0
                    height = resources.getDimensionPixelSize(android.R.dimen.app_icon_size)
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(1, 1, 1, 1)
                }
                layoutParams = params
            }
            keyButtons.add(button)
            grid.addView(button)
        }
    }

    private fun updateUI() {
        btnLang?.text = if (isRussian) "RU" else "EN"
        val keys = if (isRussian) translator.russianKeys else translator.englishKeys
        
        for (i in keyButtons.indices) {
            if (i < keys.size) {
                val keyText = keys[i]
                keyButtons[i].text = keyText
                keyButtons[i].visibility = View.VISIBLE
                keyButtons[i].setOnClickListener { commitText(keyText) }
            } else {
                keyButtons[i].visibility = View.GONE
            }
        }
    }

    private fun toggleLanguage() {
        isRussian = !isRussian
        saveState()
        updateUI()
    }

    private fun saveState() {
        getSharedPreferences("deenet_prefs", MODE_PRIVATE)
            .edit()
            .putBoolean("is_russian", isRussian)
            .apply()
    }

    private fun commitText(text: String) {
        currentInputConnection?.commitText(text, 1)
    }

    private fun deleteLast() {
        currentInputConnection?.deleteSurroundingText(1, 0)
    }

    private fun sendEnter() {
        val ic = currentInputConnection ?: return
        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (keyCode == KeyEvent.KEYCODE_ESCAPE) {
            requestHideSelf(0)
            return true
        }

        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (isInputViewShown) {
                requestHideSelf(0)
                return true
            }
            return false
        }

        if (isLanguageSwitch(keyCode, event)) {
            toggleLanguage()
            return true
        }

        if (keyCode == KeyEvent.KEYCODE_DEL) {
            deleteLast()
            return true
        }

        val char = event.unicodeChar.toChar()
        if (char != '\u0000' && isRussian) {
            val translated = translator.translate(char)
            if (translated != char) {
                commitText(translated.toString())
                return true
            }
        }

        return super.onKeyDown(keyCode, event)
    }

    private fun isLanguageSwitch(keyCode: Int, event: KeyEvent): Boolean {
        val meta = event.metaState
        val isMeta = (meta and KeyEvent.META_META_ON) != 0 || (meta and KeyEvent.META_CTRL_ON) != 0
        if (isMeta && keyCode == KeyEvent.KEYCODE_SPACE) return true
        
        val isAlt = (meta and KeyEvent.META_ALT_ON) != 0
        val isShift = (meta and KeyEvent.META_SHIFT_ON) != 0
        if (isAlt && (keyCode == KeyEvent.KEYCODE_SHIFT_LEFT || keyCode == KeyEvent.KEYCODE_SHIFT_RIGHT)) return true
        if (isShift && (keyCode == KeyEvent.KEYCODE_ALT_LEFT || keyCode == KeyEvent.KEYCODE_ALT_RIGHT)) return true
        
        return false
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean {
        if (keyCode == KeyEvent.KEYCODE_ESCAPE) {
            return true
        }
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            return isInputViewShown
        }
        return super.onKeyUp(keyCode, event)
    }

    override fun onEvaluateInputViewShown(): Boolean {
        super.onEvaluateInputViewShown()
        return true
    }
    
    override fun onEvaluateFullscreenMode(): Boolean = false
}

class KeyboardTranslator {
    val russianKeys = listOf(
        "Й", "Ц", "У", "К", "Е", "Н", "Г", "Ш", "Щ", "З", "Х", "Ъ",
        "Ф", "Ы", "В", "А", "П", "Р", "О", "Л", "Д", "Ж", "Э",
        "Я", "Ч", "С", "М", "И", "Т", "Ь", "Б", "Ю", "."
    )
    val englishKeys = listOf(
        "Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P", "[", "]",
        "A", "S", "D", "F", "G", "H", "J", "K", "L", ";", "'",
        "Z", "X", "C", "V", "B", "N", "M", ",", ".", "/"
    )

    private val ruMap = mapOf(
        'q' to 'й', 'w' to 'ц', 'e' to 'у', 'r' to 'к', 't' to 'е', 'y' to 'н', 'u' to 'г', 'i' to 'ш', 'o' to 'щ', 'p' to 'з', '[' to 'х', ']' to 'ъ',
        'a' to 'ф', 's' to 'ы', 'd' to 'в', 'f' to 'а', 'g' to 'п', 'h' to 'р', 'j' to 'о', 'k' to 'л', 'l' to 'д', ';' to 'ж', '\'' to 'э',
        'z' to 'я', 'x' to 'ч', 'c' to 'с', 'v' to 'м', 'b' to 'и', 'n' to 'т', 'm' to 'ь', ',' to 'б', '.' to 'ю', '/' to '.'
    )
    private val ruMapShift = mapOf(
        'Q' to 'Й', 'W' to 'Ц', 'E' to 'У', 'R' to 'К', 'T' to 'Е', 'Y' to 'Н', 'U' to 'Г', 'I' to 'Ш', 'O' to 'Щ', 'P' to 'З', '{' to 'Х', '}' to 'Ъ',
        'A' to 'Ф', 'S' to 'Ы', 'D' to 'В', 'F' to 'А', 'G' to 'П', 'H' to 'Р', 'J' to 'О', 'K' to 'Л', 'L' to 'Д', ':' to 'Ж', '\"' to 'Э',
        'Z' to 'Я', 'X' to 'Ч', 'C' to 'С', 'V' to 'М', 'B' to 'И', 'N' to 'Т', 'M' to 'Ь', '<' to 'Б', '>' to 'Ю', '?' to ','
    )

    fun translate(c: Char): Char {
        return if (c.isUpperCase()) ruMapShift[c] ?: ruMap[c.lowercaseChar()]?.uppercaseChar() ?: c
        else ruMap[c] ?: c
    }
}
