package com.aliucord

import android.content.Context
import android.content.res.AssetManager
import android.content.res.Resources
import android.os.Build
import com.aliucord.utils.ReflectUtils
import dalvik.system.BaseDexClassLoader
import java.io.File
import java.lang.reflect.Method

object ARTUtils {
    /**
     * Load a custom [Resources] instance
     * @param context Base context for initializing resources
     * @param assetPaths List of asset paths
     */
    @JvmStatic
    fun loadAssetManager(context: Context, assetPaths: List<String?>): AssetManager? {
        val assets = assetConstructor.newInstance()

        assetPaths.forEach {
            assetManagerAddMethod(assets, it)
        }

        return assets
    }
    /**
     * Load a custom [Resources] instance
     * @param context Base context for initializing resources
     * @param assetPaths List of asset paths
     */
    @JvmStatic
    fun loadResourceTable(context: Context, assetPaths: List<String>): Resources? {
        val assets = loadAssetManager(context, assetPaths) ?: return null
        @Suppress("DEPRECATION")
        return Resources(
            /* assets = */ assets,
            /* metrics = */ context.resources.displayMetrics,
            /* config = */ context.resources.configuration,
        )
    }

    internal fun getDexPaths(): List<File> {
        val pathList = ReflectUtils.getField(
            BaseDexClassLoader::class.java,
            this.javaClass.classLoader,
            "pathList",
        )!!

        @Suppress("UNCHECKED_CAST")
        val dexElements = ReflectUtils.getField(
            pathList,
            "dexElements",
        )!! as Array<Any>


        return dexElements.map { element ->
            ReflectUtils.getField(element, DEX_ELEMENT_PATH_FIELD_NAME)!! as File
        }
    }
    private val DEX_ELEMENT_PATH_FIELD_NAME = when {
        Build.VERSION.SDK_INT < 23 -> "file"
        Build.VERSION.SDK_INT < 26 -> "zip"
        else -> "path"
    }
    fun emptyAssetManager(): AssetManager = AssetManager::class.java.getMethod("getSystem").invoke(null) as AssetManager
    private val assetConstructor = AssetManager::class.java.getDeclaredConstructor()

    val assetManagerAddMethod: Method = AssetManager::class.java
        .getMethod("addAssetPath", String::class.java)
}
