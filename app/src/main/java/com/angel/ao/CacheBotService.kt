
package com.angel.ao

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast

class CacheBotService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if(event == null) return
        val root = rootInActiveWindow ?: return
        
        // Buscar boton Borrar caché / Clear cache en pantalla
        val clearCacheNodes = root.findAccessibilityNodeInfosByText("Borrar caché")
        val clearCacheNodesEn = root.findAccessibilityNodeInfosByText("Clear cache")
        val storageNodes = root.findAccessibilityNodeInfosByText("Almacenamiento")
        val storageNodesEn = root.findAccessibilityNodeInfosByText("Storage")
        
        // Si estamos en detalles de app, buscar Almacenamiento
        if(storageNodes.isNotEmpty() || storageNodesEn.isNotEmpty()){
            val node = (storageNodes + storageNodesEn).firstOrNull()
            node?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            return
        }
        
        // Si estamos en almacenamiento, buscar Borrar caché
        val allClear = clearCacheNodes + clearCacheNodesEn
        if(allClear.isNotEmpty()){
            for(node in allClear){
                if(node.isClickable && node.isEnabled){
                    node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    Toast.makeText(this, "AO Bot: Caché borrado - solo caché, no documentos personales", Toast.LENGTH_SHORT).show()
                    
                    // Pasar a siguiente app en cola
                    val prefs = getSharedPreferences("ao_bot", Context.MODE_PRIVATE)
                    val queue = prefs.getStringSet("queue", emptySet())?.toMutableList() ?: mutableListOf()
                    if(queue.isNotEmpty()){
                        queue.removeAt(0)
                        prefs.edit().putStringSet("queue", queue.toSet()).apply()
                        if(queue.isNotEmpty()){
                            val nextPkg = queue.first()
                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                            intent.data = Uri.parse("package:$nextPkg")
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            startActivity(intent)
                        } else {
                            Toast.makeText(this, "¡Limpieza completada! No se borraron fotos ni documentos.", Toast.LENGTH_LONG).show()
                        }
                    }
                    break
                }
            }
        }
    }
    override fun onInterrupt() {}
}
