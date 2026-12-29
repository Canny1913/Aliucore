package com.aliucord.entities

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.res.AssetFileDescriptor
import android.content.res.AssetManager
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.content.res.Resources
import android.content.res.TypedArray
import android.content.res.XmlResourceParser
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Bundle
import android.util.AttributeSet
import android.util.DisplayMetrics
import android.util.TypedValue
import android.view.ContextThemeWrapper
import androidx.annotation.RequiresApi
import androidx.annotation.StyleRes
import com.aliucord.ARTUtils
import java.io.InputStream
import java.lang.reflect.Field

class PluginContext internal constructor(private val ctx: Context, @StyleRes themeId: Int = 0, private val pluginClassLoader: ClassLoader?, pluginRes: Resources?) : ContextThemeWrapper(ctx, themeId) {
    private var mergedResources: MergedPluginResources? = null

    init {
        if (pluginRes != null)  this.mergedResources = MergedPluginResources(ctx.resources, pluginRes)
    }

    internal constructor(ctx: Activity, pluginClassLoader: ClassLoader?, pluginAssetsPath: String) : this(ctx, ctx.themeResId, pluginClassLoader, ARTUtils.loadResourceTable(ctx, listOf(pluginAssetsPath)))
    internal constructor(ctx: Activity, pluginClassLoader: ClassLoader?, pluginAssets: AssetManager) : this(ctx, ctx.themeResId, pluginClassLoader, Resources(pluginAssets, ctx.resources.displayMetrics, ctx.resources.configuration))
    internal constructor(ctx: Activity, pluginClassLoader: ClassLoader?, pluginRes: Resources) : this(ctx, ctx.themeResId, pluginClassLoader, pluginRes)
    internal constructor(ctx: Activity) : this(ctx, ctx.themeResId, null, null)

    override fun getResources(): Resources = mergedResources ?: super.getResources()

    internal fun getPluginResources() = mergedResources?.pluginRes ?: resources
    override fun getClassLoader(): ClassLoader? = pluginClassLoader ?: ctx.classLoader
}


class MergedPluginResources(
    internal val appRes: Resources,
    internal val pluginRes: Resources
) : Resources(ARTUtils.emptyAssetManager(),  null, null) {

    private fun route(id: Int): Resources =
        if ((id ushr 24 and 0xFF) == 0x69) { pluginRes } else { appRes }

    private inline fun <T> tryAthenB(block: (Resources) -> T): T =
        try { block(pluginRes) } catch (_: NotFoundException) { block(appRes) }


    override fun getText(id: Int): CharSequence = route(id).getText(id)
    override fun getText(id: Int, def: CharSequence?): CharSequence =
        route(id).getText(id, def)
    override fun getString(id: Int): String = route(id).getString(id)
    override fun getString(id: Int, vararg formatArgs: Any?): String =
        route(id).getString(id, *formatArgs)
    override fun getQuantityString(id: Int, quantity: Int, vararg formatArgs: Any?): String =
        route(id).getQuantityString(id, quantity, *formatArgs)
    override fun getQuantityString(id: Int, quantity: Int): String =
        route(id).getQuantityString(id, quantity)
    override fun getDimension(id: Int): Float = route(id).getDimension(id)
    override fun getDimensionPixelOffset(id: Int): Int = route(id).getDimensionPixelOffset(id)
    override fun getDimensionPixelSize(id: Int): Int = route(id).getDimensionPixelSize(id)
    override fun getColor(id: Int, theme: Theme?): Int = route(id).getColor(id, theme)
    override fun getColorStateList(id: Int, theme: Theme?): ColorStateList = route(id).getColorStateList(id, theme)
    override fun getDrawableForDensity(id: Int, density: Int, theme: Theme?): Drawable? = route(id).getDrawableForDensity(id, density, theme)
    override fun getDrawable(id: Int, theme: Theme?): Drawable? = route(id).getDrawable(id, theme)
    override fun getXml(id: Int): XmlResourceParser = route(id).getXml(id)
    override fun obtainTypedArray(id: Int): TypedArray = route(id).obtainTypedArray(id)
    override fun getValue(id: Int, outValue: TypedValue, resolveRefs: Boolean) = route(id).getValue(id, outValue, resolveRefs)
    override fun openRawResource(id: Int): InputStream = route(id).openRawResource(id)
    override fun getResourceName(id: Int): String = route(id).getResourceName(id)
    override fun getIdentifier(name: String, defStyle: String?, defPackage: String?): Int =
        if (defPackage == "com.discord" || defPackage == "android") appRes.getIdentifier(name, defStyle, defPackage)
            else pluginRes.getIdentifier(name, defStyle, defPackage)

    override fun getAnimation(id: Int): XmlResourceParser = route(id).getAnimation(id)
    override fun getBoolean(id: Int): Boolean = route(id).getBoolean(id)
    override fun getConfiguration(): Configuration? = super.configuration
    override fun getDisplayMetrics(): DisplayMetrics? = super.displayMetrics
    @RequiresApi(Build.VERSION_CODES.Q)
    override fun getFloat(id: Int): Float = route(id).getFloat(id)
    @RequiresApi(Build.VERSION_CODES.O)
    override fun getFont(id: Int): Typeface = route(id).getFont(id)
    override fun getFraction(id: Int, base: Int, pbase: Int): Float = route(id).getFraction(id, base, pbase)
    override fun getIntArray(id: Int): IntArray = route(id).getIntArray(id)
    override fun getInteger(id: Int): Int = route(id).getInteger(id)
    override fun getLayout(id: Int): XmlResourceParser = route(id).getLayout(id)
    override fun getQuantityText(id: Int, quantity: Int): CharSequence = route(id).getQuantityText(id, quantity)
    override fun getResourceEntryName(resid: Int): String? = route(resid).getResourceEntryName(resid)
    override fun getResourcePackageName(resid: Int): String? = route(resid).getResourcePackageName(resid)
    override fun getResourceTypeName(resid: Int): String? = route(resid).getResourceTypeName(resid)
    override fun getStringArray(id: Int): Array<out String?> = route(id).getStringArray(id)
    override fun getTextArray(id: Int): Array<out CharSequence?> = route(id).getTextArray(id)
    override fun getValue(name: String?, outValue: TypedValue?, resolveRefs: Boolean) = tryAthenB { it.getValue(name, outValue, resolveRefs) }
    override fun getValueForDensity(id: Int, density: Int, outValue: TypedValue?, resolveRefs: Boolean) = route(id).getValueForDensity(id, density, outValue, resolveRefs)
    override fun obtainAttributes(set: AttributeSet?, attrs: IntArray?): TypedArray? = tryAthenB { it.obtainAttributes(set, attrs) }
    override fun openRawResource(id: Int, value: TypedValue?): InputStream = route(id).openRawResource(id, value)
    override fun openRawResourceFd(id: Int): AssetFileDescriptor? = route(id).openRawResourceFd(id)
    override fun parseBundleExtra(tagName: String?, attrs: AttributeSet?, outBundle: Bundle?) = tryAthenB { it.parseBundleExtra(tagName, attrs, outBundle) }
    override fun parseBundleExtras(parser: XmlResourceParser?, outBundle: Bundle?) = tryAthenB { it.parseBundleExtras(parser, outBundle) }
}
@SuppressLint("PrivateApi")
val themeResField: Field = ContextThemeWrapper::class.java.getDeclaredField("mThemeResource").apply { isAccessible = true }

var ContextThemeWrapper.themeResId: Int
    get() = themeResField[this] as Int
    set(value) {
        themeResField[this] = value
    }
