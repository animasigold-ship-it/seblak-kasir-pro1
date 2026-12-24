package com.seblak.kasir

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.*
import java.text.NumberFormat
import java.util.Locale

class MainActivity : Activity() {
    private val red = Color.rgb(190, 25, 35)
    private val prefs by lazy { getSharedPreferences("seblak_data", MODE_PRIVATE) }
    private val menu = linkedMapOf("Seblak Original" to 10000, "Seblak Ceker" to 15000,
        "Seblak Seafood" to 18000, "Seblak Komplit" to 20000, "Seblak Tulang" to 16000)
    private val cart = linkedMapOf<String, Int>()
    private var spicy = 2
    private var sales = 0
    private var count = 0
    private lateinit var body: LinearLayout
    private fun rp(n: Int) = "Rp " + NumberFormat.getNumberInstance(Locale("id","ID")).format(n)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sales = prefs.getInt("sales", 0); count = prefs.getInt("count", 0)
        home()
    }
    private fun page(title: String) {
        val outer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(0xFFFFF6F2.toInt()) }
        outer.addView(TextView(this).apply {
            text = "🍜 SEBLAK\\n$title"; textSize = 23f; setTextColor(-1)
            setTypeface(null, Typeface.BOLD); setPadding(20,22,16,22); setBackgroundColor(red)
        })
        val scroll = ScrollView(this)
        body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(16,16,16,24) }
        scroll.addView(body); outer.addView(scroll, LinearLayout.LayoutParams(-1,0,1f))
        val nav = LinearLayout(this).apply { gravity = Gravity.CENTER; setBackgroundColor(-1) }
        listOf("Beranda","Kasir","Menu","Laporan").forEach { label ->
            nav.addView(Button(this).apply {
                text=label; setTextColor(red); textSize=11f
                setOnClickListener { when(label) { "Beranda"->home(); "Kasir"->cashier(); "Menu"->menus(); else->report() } }
            }, LinearLayout.LayoutParams(0,-2,1f))
        }
        outer.addView(nav); setContentView(outer)
    }
    private fun title(s:String) { body.addView(TextView(this).apply { text=s; textSize=20f; setTextColor(0xFF78000A.toInt()); setTypeface(null,Typeface.BOLD); setPadding(0,10,0,10) }) }
    private fun text(s:String, size:Float=16f) { body.addView(TextView(this).apply { text=s; textSize=size; setTextColor(Color.DKGRAY); setPadding(4,8,4,8) }) }
    private fun btn(s:String, action:()->Unit) { body.addView(Button(this).apply { text=s; setTextColor(-1); setBackgroundColor(red); setOnClickListener { action() } }) }
    private fun msg(s:String) = Toast.makeText(this,s,Toast.LENGTH_LONG).show()

    private fun home() {
        page("KASIR PRO"); title("Dashboard"); text("Total penjualan"); text(rp(sales),26f)
        text("Jumlah transaksi: $count"); btn("Mulai transaksi") { cashier() }
        text("Kasir SEBLAK offline. Data ringkasan tersimpan di HP.")
    }
    private fun cashier() {
        page("KASIR"); title("Pilih menu"); text("Level pedas: $spicy")
        body.addView(SeekBar(this).apply { max=5; progress=spicy
            setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(v:SeekBar?, p:Int, u:Boolean) { spicy=p }
                override fun onStartTrackingTouch(v:SeekBar?) {}
                override fun onStopTrackingTouch(v:SeekBar?) {}
            })
        })
        menu.forEach { (name,price) ->
            val row=LinearLayout(this).apply { gravity=Gravity.CENTER_VERTICAL }
            row.addView(TextView(this).apply { text="$name\\n${rp(price)}"; textSize=15f; setTextColor(Color.DKGRAY) },LinearLayout.LayoutParams(0,-2,1f))
            row.addView(Button(this).apply { text="−"; setOnClickListener { val n=(cart[name]?:0)-1; if(n<=0)cart.remove(name) else cart[name]=n; cashier() } })
            row.addView(TextView(this).apply { text="${cart[name]?:0}"; textSize=17f; setTextColor(Color.BLACK); setPadding(8,0,8,0) })
            row.addView(Button(this).apply { text="+"; setOnClickListener { cart[name]=(cart[name]?:0)+1; cashier() } })
            body.addView(row)
        }
        val total=cart.entries.sumOf { (n,q)->(menu[n]?:0)*q }
        title("Total: ${rp(total)}")
        val paid=EditText(this).apply { hint="Uang diterima (angka saja)"; inputType=2 }; body.addView(paid)
        btn("BAYAR & SIMPAN") {
            val cash=paid.text.toString().toIntOrNull()?:0
            when { total==0 -> msg("Keranjang kosong"); cash<total -> msg("Uang belum cukup"); else ->
                { sales+=total; count++; prefs.edit().putInt("sales",sales).putInt("count",count).apply()
                  val change=cash-total; cart.clear(); msg("Transaksi tersimpan. Kembalian ${rp(change)}"); home() } }
        }
    }
    private fun menus() { page("MENU"); title("Daftar menu"); menu.forEach { (n,p)->text("$n — ${rp(p)}") }; text("Daftar menu bawaan versi awal.") }
    private fun report() { page("LAPORAN"); title("Ringkasan penjualan"); text("Total: ${rp(sales)}",24f); text("Transaksi: $count")
        btn("Reset laporan") { sales=0; count=0; prefs.edit().putInt("sales",0).putInt("count",0).apply(); report() }
    }
}
