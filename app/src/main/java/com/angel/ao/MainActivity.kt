
package com.angel.ao

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MobileAds.initialize(this){}
        val layout = LinearLayout(this).apply{ orientation=LinearLayout.VERTICAL; setPadding(32,80,32,32); setBackgroundColor(0xFF0F0F12.toInt())}
        val scroll = ScrollView(this)
        
        val title = TextView(this).apply{ text="🤖 AO Bot Cleaner Beta2\nBorrado de caché de juegos y apps"; setTextColor(0xFFFFFFFF.toInt()); textSize=18f }
        val explain = TextView(this).apply{ text="Este bot NO borra fotos, videos ni documentos. Solo borra caché de juegos y apps que tú elijas. Verás todo en pantalla y te pedirá permiso para cada app.\n\n1. Activa el servicio de accesibilidad\n2. Elige que juegos limpiar\n3. El bot abre cada app y pulsa 'Borrar caché' frente a ti"; setTextColor(0xFF8EEFFF.toInt()); textSize=12f; setPadding(0,12,0,12)}
        
        val enableBot = Button(this).apply{
            text = "1️⃣ ACTIVAR BOT (Permiso accesibilidad)"
            setBackgroundColor(0xFF00D4FF.toInt())
            setOnClickListener{
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                Toast.makeText(context,"Activa 'AO Bot Cleaner' y dale permitir",Toast.LENGTH_LONG).show()
            }
        }
        
        val adTop = AdView(this).apply{ adUnitId="ca-app-pub-3719684679877956/8153563972"; setAdSize(com.google.android.gms.ads.AdSize.BANNER)}
        adTop.loadAd(AdRequest.Builder().build())
        
        val listLabel = TextView(this).apply{ text="\nJuegos y apps con caché pesado:"; setTextColor(0xFFFFFFFF.toInt()) }
        layout.addView(title); layout.addView(explain); layout.addView(enableBot); layout.addView(adTop); layout.addView(listLabel)
        
        val pm = packageManager
        val targetApps = listOf("com.MobileLegends.hades","com.pubg.krmobile","com.freefire","com.garena.game.codm","com.whatsapp","com.zhiliaoapp.musically","com.instagram.android","com.google.android.youtube","com.supercell.clashofclans")
        val selected = mutableListOf<String>()
        
        for(pkg in targetApps){
            try{
                val ai = pm.getApplicationInfo(pkg,0)
                val label = pm.getApplicationLabel(ai).toString()
                val row = LinearLayout(this).apply{ orientation=LinearLayout.HORIZONTAL }
                val check = CheckBox(this).apply{
                    text = label
                    setTextColor(0xFFFFFFFF.toInt())
                    setOnCheckedChangeListener{_,isChecked-> if(isChecked) selected.add(pkg) else selected.remove(pkg)}
                }
                row.addView(check); layout.addView(row)
            }catch(e:Exception){}
        }
        
        val cleanWithBot = Button(this).apply{
            text = "🤖 LIMPIAR CON BOT EN PANTALLA"
            setBackgroundColor(0xFF7C4DFF.toInt()); setTextColor(0xFFFFFFFF.toInt())
            setOnClickListener{
                if(selected.isEmpty()){ Toast.makeText(context,"Elige al menos 1 app",Toast.LENGTH_SHORT).show(); return@setOnClickListener }
                // Guardar lista y lanzar bot
                val prefs = getSharedPreferences("ao_bot", Context.MODE_PRIVATE)
                prefs.edit().putStringSet("queue", selected.toSet()).apply()
                // Abrir primera app
                val first = selected.first()
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                intent.data = Uri.parse("package:$first")
                startActivity(intent)
                Toast.makeText(context,"Bot iniciado: Verás como abre el almacenamiento y pulsa borrar caché frente a ti. Solo caché, no documentos.",Toast.LENGTH_LONG).show()
            }
        }
        layout.addView(cleanWithBot)
        
        val adBottom = AdView(this).apply{ adUnitId="ca-app-pub-3719684679877956/7260118852"; setAdSize(com.google.android.gms.ads.AdSize.LARGE_BANNER)}
        adBottom.loadAd(AdRequest.Builder().build())
        layout.addView(adBottom)
        
        scroll.addView(layout)
        setContentView(scroll)
    }
}
