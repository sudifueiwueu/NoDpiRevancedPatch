package app.revanced.patches.nodpi

import app.revanced.patcher.data.BytecodeContext
import app.revanced.patcher.extensions.InstructionExtensions.addInstructions
import app.revanced.patcher.extensions.InstructionExtensions.getInstruction
import app.revanced.patcher.extensions.InstructionExtensions.getInstructions
import app.revanced.patcher.extensions.InstructionExtensions.replaceInstruction
import app.revanced.patcher.patch.BytecodePatch
import app.revanced.patcher.patch.Patch
import app.revanced.patcher.patch.annotation.Patch
import org.jf.dexlib2.iface.instruction.OneRegisterInstruction
import org.jf.dexlib2.iface.instruction.ReferenceInstruction
import org.jf.dexlib2.iface.reference.MethodReference

@Patch(
    name = "NoDPI Integration",
    description = "Integrates NoDPI bypass directly into YouTube",
    dependencies = [],
    compatiblePackages = [
        CompatiblePackage(
            name = "com.google.android.youtube",
            versions = ["18.0.0", "18.49.37", "19.0.0", "19.49.37"]
        )
    ]
)
@Suppress("unused")
object NoDpiPatch : BytecodePatch(
    setOf("com.google.android.apps.youtube.app.common.YoutubeApplication")
) {
    override fun execute(context: BytecodeContext) {
        // 1. Находим метод onCreate в YoutubeApplication
        val applicationClass = context.classes.first { 
            it.type.contains("YoutubeApplication") 
        }
        
        val onCreateMethod = applicationClass.methods.first { 
            it.name == "onCreate" 
        }
        
        // 2. Внедряем вызов NoDpiManager.start(this) в начало onCreate
        onCreateMethod.addInstructions(0, listOf(
            "invoke-static {p0}, Lapp/revanced/patches/nodpi/NoDpiManager;->start(Landroid/content/Context;)V"
        ))
        
        // 3. Модифицируем Cronet initialization для использования прокси
        patchCronetInitialization(context)
        
        // 4. Добавляем настройки в UI
        addNoDpiSettings(context)
        
        // 5. Внедряем NoDPI-классы в APK
        context.addClasses(setOf(
            NoDpiManager::class.java,
            ProxyManager::class.java,
            NoDpiProxyServer::class.java,
            NoDpiSettingsActivity::class.java
        ))
    }
    
    private fun patchCronetInitialization(context: BytecodeContext) {
        // Ищем класс CronetEngine.Builder или аналогичный
        val cronetClass = context.classes.find { 
            it.type.contains("Cronet") || it.type.contains("cronet")
        } ?: return
        
        // Находим метод build() и добавляем настройку прокси
        cronetClass.methods.find { it.name == "build" }?.let { buildMethod ->
            buildMethod.addInstructions(0, listOf(
                "invoke-static {}, Lapp/revanced/patches/nodpi/ProxyManager;->getProxy()Ljava/net/Proxy;",
                "move-result-object v0",
                "if-eqz v0, :no_proxy",
                "invoke-virtual {p0, v0}, Lorg/chromium/net/CronetEngine\$Builder;->setProxy(Ljava/net/Proxy;)Lorg/chromium/net/CronetEngine\$Builder;",
                ":no_proxy"
            ))
        }
    }
    
    private fun addNoDpiSettings(context: BytecodeContext) {
        // Добавляем пункт настроек в меню YouTube
        val settingsClass = context.classes.find {
            it.type.contains("SettingsActivity") || it.type.contains("settings")
        } ?: return
        
        // Внедряем вызов NoDpiSettingsActivity
        settingsClass.methods.find { it.name == "onCreate" }?.let { method ->
            method.addInstructions(5, listOf(
                "invoke-static {p0}, Lapp/revanced/patches/nodpi/NoDpiSettingsActivity;->addSettings(Landroid/app/Activity;)V"
            ))
        }
    }
}

data class CompatiblePackage(
    val name: String,
    val versions: Array<String>
)
