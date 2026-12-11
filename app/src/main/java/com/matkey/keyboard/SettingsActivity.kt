package com.matkey.keyboard

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*
import android.content.Context

class SettingsActivity : Activity() {
    private val p by lazy { getSharedPreferences("matkey", Context.MODE_PRIVATE) }
    private val accent = Color.rgb(112, 91, 255)
    private lateinit var body: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
    }

    private fun buildScreen() {
        val scroll = ScrollView(this).apply { setBackgroundColor(Color.rgb(13, 16, 29)) }
        body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(30))
        }
        scroll.addView(body)
        setContentView(scroll)

        body.addView(TextView(this).apply {
            text = "MatKey Pro"
            textSize = 29f; setTextColor(Color.WHITE); gravity = Gravity.CENTER_VERTICAL
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        })
        body.addView(TextView(this).apply {
            text = "مرکز کنترل و شخصی‌سازی کیبورد"
            textSize = 14f; setTextColor(Color.LTGRAY); setPadding(0, dp(5), 0, dp(18))
        })

        section("شروع و فعال‌سازی")
        action("فعال‌سازی و انتخاب MatKey Pro") {
            val imm = getSystemService(INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
            val serviceId = "$packageName/.MatKeyService"
            val isEnabled = imm.enabledInputMethodList.any { it.id == serviceId }
            if (isEnabled) {
                imm.showInputMethodPicker()
            } else {
                AlertDialog.Builder(this)
                    .setTitle("فعال‌سازی MatKey Pro")
                    .setMessage("در صفحه‌ای که باز می‌شود، MatKey Pro را روشن کن و سپس به برنامه برگرد. دوباره همین دکمه را بزن تا کیبورد را انتخاب کنی. اندروید برای امنیت اجازه فعال‌سازی خودکار کیبورد را نمی‌دهد.")
                    .setPositiveButton("رفتن به تنظیمات") { _, _ ->
                        startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
                    }
                    .setNegativeButton("بعداً", null)
                    .show()
            }
        }

        section("ظاهر و شخصی‌سازی")
        choice("قالب رنگی", "theme", arrayOf("Midnight","Ocean","Lavender","Forest","Sunset","Rose Gold","Light"), arrayOf("midnight","ocean","lavender","forest","sunset","rose","light"))
        choice("فونت نوشته‌های کلیدها", "font", arrayOf("پیش‌فرض سیستم","Sans Serif","Serif","Monospace","Rounded"), arrayOf("default","sans","serif","mono","rounded"))
        choice("اندازه کلیدها", "keySize", arrayOf("کوچک","معمولی","بزرگ"), arrayOf("small","normal","large"))
        choice("گردی گوشه کلیدها", "radius", arrayOf("کم","متوسط","زیاد","کاملاً گرد"), arrayOf("8","14","20","28"))
        choice("شفافیت کلیدها", "keyAlpha", arrayOf("شفاف","متعادل","پررنگ"), arrayOf("150","205","245"))
        choice("رنگ نوشته کلیدها", "labelColor", arrayOf("سفید","مشکی","طلایی","یخی"), arrayOf("white","black","gold","ice"))
        choice("حاشیه کلیدها", "border", arrayOf("خاموش","ظریف","مشخص"), arrayOf("0","1","2"))
        action("انتخاب تصویر پس‌زمینه از گالری") { pickBackground() }
        action("حذف تصویر پس‌زمینه") {
            p.edit().remove("backgroundUri").apply()
            toast("پس‌زمینه سفارشی حذف شد")
        }
        toggle("نمایش پیش‌نمایش ردیف اعداد", "numberRow", true)
        toggle("حالت فشرده و جمع‌وجور", "compact", false)
        choice("چیدمان یک‌دستی", "oneHand", arrayOf("خاموش","راست‌چین","چپ‌چین"), arrayOf("off","right","left"))

        section("تایپ و رفتار")
        choice("زبان پیش‌فرض", "language", arrayOf("فارسی","English"), arrayOf("fa","en"))
        toggle("تغییر خودکار حروف بزرگ در انگلیسی", "autoCaps", true)
        toggle("نگه‌داشتن کلید برای نمادهای جایگزین", "longPress", true)
        toggle("نمایش نوار ابزار بالای کیبورد", "toolbar", true)
        toggle("نمایش پنل ایموجی", "emoji", true)

        section("صدا و لرزش")
        toggle("صدای فشردن کلید", "sound", false)
        choice("نوع صدای کلید", "soundType", arrayOf("کلیک","ملایم","تیک"), arrayOf("click","soft","tick"))
        choice("شدت صدای کلید", "soundVolume", arrayOf("کم","متوسط","زیاد"), arrayOf("0.25","0.55","1.0"))
        toggle("لرزش هنگام لمس کلید", "haptic", true)
        choice("مدت لرزش", "vibration", arrayOf("کوتاه","معمولی","قوی"), arrayOf("10","20","35"))

        section("حریم خصوصی")
        info("MatKey Pro برای وارد کردن متن، محتوای کلید فشرده‌شده را به فیلد فعال دستگاه می‌فرستد. این نسخه مجوز اینترنت ندارد و متن تایپ‌شده را ذخیره یا ارسال نمی‌کند.")
        action("نمایش اطلاعات نسخه") {
            AlertDialog.Builder(this).setTitle("MatKey Pro 3.0")
                .setMessage("نسخه 3.0.0\\nکیبورد فارسی و انگلیسی با تنظیمات شخصی‌سازی")
                .setPositiveButton("باشه", null).show()
        }
        action("بازنشانی همه تنظیمات") {
            AlertDialog.Builder(this).setTitle("بازنشانی تنظیمات؟")
                .setMessage("همه انتخاب‌ها به حالت اولیه برمی‌گردند.")
                .setNegativeButton("انصراف", null)
                .setPositiveButton("بازنشانی") { _, _ ->
                    p.edit().clear().apply()
                    buildScreen()
                    toast("تنظیمات بازنشانی شد")
                }.show()
        }
    }

    private fun section(title: String) {
        body.addView(TextView(this).apply {
            text = title; textSize = 17f; setTextColor(Color.rgb(180, 168, 255))
            setPadding(0, dp(22), 0, dp(8)); typeface = android.graphics.Typeface.DEFAULT_BOLD
        })
    }

    private fun action(title: String, run: () -> Unit) {
        val b = Button(this).apply {
            text = title; isAllCaps = false; textSize = 14f
            setTextColor(Color.WHITE); background = android.graphics.drawable.GradientDrawable().apply {
                setColor(Color.rgb(35, 40, 62)); cornerRadius = dp(14).toFloat()
            }
            setOnClickListener { run() }
        }
        body.addView(b, LinearLayout.LayoutParams(-1, dp(52)).apply { bottomMargin = dp(8) })
    }

    private fun toggle(title: String, key: String, def: Boolean) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(4), dp(8), dp(4))
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(Color.rgb(27, 32, 51)); cornerRadius = dp(13).toFloat()
            }
        }
        val label = TextView(this).apply {
            text = title; textSize = 14f; setTextColor(Color.WHITE)
        }
        val sw = Switch(this).apply {
            isChecked = p.getBoolean(key, def)
            setOnCheckedChangeListener { _, checked -> p.edit().putBoolean(key, checked).apply() }
        }
        row.addView(label, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(sw)
        body.addView(row, LinearLayout.LayoutParams(-1, dp(56)).apply { bottomMargin = dp(7) })
    }

    private fun choice(title: String, key: String, labels: Array<String>, values: Array<String>) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(12), dp(8), dp(12), dp(7))
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(Color.rgb(27, 32, 51)); cornerRadius = dp(13).toFloat()
            }
        }
        row.addView(TextView(this).apply {
            text = title; textSize = 14f; setTextColor(Color.WHITE)
        })
        val spinner = Spinner(this)
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, labels)
        val current = p.getString(key, values[0])
        spinner.setSelection(values.indexOf(current).coerceAtLeast(0))
        spinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                p.edit().putString(key, values[position]).apply()
            }
        }
        row.addView(spinner)
        body.addView(row, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(7) })
    }

    private fun info(text: String) {
        body.addView(TextView(this).apply {
            this.text = text; textSize = 13f; setTextColor(Color.LTGRAY)
            setPadding(dp(13), dp(13), dp(13), dp(13))
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(Color.rgb(27, 32, 51)); cornerRadius = dp(13).toFloat()
            }
        })
    }

    private fun pickBackground() {
        val i = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE); type = "image/*"
        }
        startActivityForResult(i, 41)
    }

    @Deprecated("Deprecated in Android")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 41 && resultCode == RESULT_OK) {
            data?.data?.let { uri: Uri ->
                try {
                    contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: Exception) {}
                p.edit().putString("backgroundUri", uri.toString()).apply()
                toast("تصویر پس‌زمینه ذخیره شد")
            }
        }
    }

    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
