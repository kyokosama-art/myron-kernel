package io.qqlite.runtime

import com.highcapable.yukihookapi.annotation.xposed.InjectYukiHookWithXposed
import com.highcapable.yukihookapi.hook.factory.configs
import com.highcapable.yukihookapi.hook.factory.encase
import com.highcapable.yukihookapi.hook.log.YLog
import com.highcapable.yukihookapi.hook.xposed.proxy.IYukiHookXposedInit

@InjectYukiHookWithXposed(modulePackageName = "io.qqlite.runtime")
object HookEntry : IYukiHookXposedInit {
    override fun onInit() = configs {
        debugLog { tag = "QQLite" }
    }

    override fun onHook() = encase {
        loadApp(name = "com.tencent.mobileqq") {
            if (processName != packageName) return@loadApp
            // 宿主进程内需显式指定模块包名，才能读到 LSPosed 共享配置
            val kv = prefs(Config.PREFS, modulePackageName)
            val enabled = Feature.entries
                .associateWith { kv.getBoolean(it.key, it.default) }
                .filterValues { it }
                .keys
            onAppLifecycle {
                onCreate {
                    // 同步执行，保证 Hook 早于首页和消息推送；首次扫描会慢几秒
                    runCatching {
                        val found = TargetCache(this).resolveAll()
                        installHooks(this.classLoader, found, enabled)
                    }.onFailure { YLog.error("初始化失败", it) }
                }
            }
        }
    }
}
