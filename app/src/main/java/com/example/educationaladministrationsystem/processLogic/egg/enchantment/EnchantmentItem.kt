package com.example.educationaladministrationsystem.processLogic.egg.enchantment

import android.content.Context
import android.graphics.*
import android.os.Build
import android.util.Log
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.IntSize
import com.example.educationaladministrationsystem.R
import org.intellij.lang.annotations.Language

object EnchantmentItem {
    private var glintBitmap: Bitmap?=null
    private fun getEnchantmentGlintImage(context: Context): Bitmap{
        return glintBitmap ?:BitmapFactory.decodeResource(context.resources,R.drawable.enchanted_glint_item)
            .also { glintBitmap=it }
    }

    /**
     * 更贴近原版的渲染
     */
    @Language("AGSL")
    private fun initGlint(): String{
        return """
uniform shader content;
uniform shader glintTexture;
uniform float  time;
uniform float  intensity;
uniform float2 resolution;

// ⚠ 原版是 8.0（针对 3D 物品面 UV），2D 后处理里要降到 1.0 左右
const float GLINT_SCALE     = 1.0;
const float GLINT_ROT       = 0.17453292519943295; // PI / 18
const float GLINT_SPEED     = 1.5;
const float GLINT_TILE_SIZE = 128.0;

half4 main(float2 coord) {
    half4 color = content.eval(coord);
    float2 uv = coord / resolution;

    float millis = time * 1000.0 * GLINT_SPEED * 8.0;
    float layerOffset0 = fract(millis / 110000.0);
    float layerOffset1 = fract(millis / 30000.0);

    float c = cos(GLINT_ROT);
    float s = sin(GLINT_ROT);
    float2 p = uv * GLINT_SCALE;
    float2 r = float2(c * p.x - s * p.y, s * p.x + c * p.y);
    float2 glintUV = r + float2(-layerOffset0, layerOffset1);

    float2 glintCoord = fract(glintUV) * GLINT_TILE_SIZE;
    half4 glintSample = glintTexture.eval(glintCoord);

    half alpha = half(intensity);
    half4 glintColor = glintSample * alpha;

    // ⚠ 只在原图不透明区域叠加
    half mask = step(0.01, color.a);

    // 原版平方叠加，但乘 mask 防止漏到透明区
    color.rgb += glintColor.rgb * glintColor.rgb * mask;

    // ⚠ 删掉 color.a = max(...)，不要给透明区抬 alpha
    return color;
}
        """
    }

    /**
     * 贴近图片的渲染
     */
    @Language("AGSL")
    private fun initGlintV2(): String{
        return """
uniform shader content;
uniform shader glintTexture;
uniform float  time;
uniform float  intensity;
uniform float2 resolution;

const float GLINT_SCALE     = 1.0;
const float GLINT_ROT       = 0.17453292519943295;
const float GLINT_SPEED     = 1.5;
const float GLINT_TILE_SIZE = 128.0;

// 4×4 盒式平均，总模糊半径约 ±4 贴图像素（覆盖 8px）
// 128 贴图里细线周期约 3~4px，会被平均掉；粗线间距 30~40px 保留
half4 sampleGlintFiltered(float2 glintUV) {
    half4 acc = half4(0.0);
    const float texel = 1.0 / 128.0;
    for (int i = 0; i < 4; i++) {
        for (int j = 0; j < 4; j++) {
            float2 offset = (float2(float(i), float(j)) - 1.5) * texel * 2.0;
            float2 c = fract(glintUV + offset) * GLINT_TILE_SIZE;
            acc += glintTexture.eval(c);
        }
    }
    return acc / 16.0;
}

half4 main(float2 coord) {
    half4 color = content.eval(coord);
    float2 uv = coord / resolution;

    float millis = time * 1000.0 * GLINT_SPEED * 8.0;
    float layerOffset0 = fract(millis / 110000.0);
    float layerOffset1 = fract(millis / 30000.0);

    float c = cos(GLINT_ROT);
    float s = sin(GLINT_ROT);
    float2 p = uv * GLINT_SCALE;
    float2 r = float2(c * p.x - s * p.y, s * p.x + c * p.y);
    float2 glintUV = r + float2(-layerOffset0, layerOffset1);

    half4 glintSample = sampleGlintFiltered(glintUV);

    half alpha = half(intensity);
    half4 glintColor = glintSample * alpha;

    half mask = smoothstep(0.1, 0.5, color.a);
    color.rgb += glintColor.rgb * glintColor.rgb * mask;

    return color;
}
        """
    }
    fun buildRender(context: Context,insert:(RuntimeShader)-> Unit={}): RuntimeShader?{
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val runtimeShader = RuntimeShader(initGlintV2())
            //输入底片图像
            val glintShader = BitmapShader(getEnchantmentGlintImage(context), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
            runtimeShader.setInputBuffer("glintTexture",glintShader)
            //光照强度
            runtimeShader.setFloatUniform("intensity", 0.8f)
            //设置
            insert(runtimeShader)
            return runtimeShader
        }else{
            Log.d("enchantment","can't render by render low")
            return null
        }
    }
    fun Modifier.renderLayer(glint: RuntimeShader?, time: Float): Modifier=graphicsLayer {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && glint != null) {
            glint.setFloatUniform("resolution", floatArrayOf(size.width, size.height))
            glint.setFloatUniform("time", time)
            renderEffect = RenderEffect.createRuntimeShaderEffect(
                glint, "content"
            ).asComposeRenderEffect()
        }
    }
    fun Modifier.renderLayer(glint: RuntimeShader?, time: Float,norSize: IntSize): Modifier=graphicsLayer {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && glint != null) {
            glint.setFloatUniform("resolution", floatArrayOf(norSize.width.toFloat(), norSize.height.toFloat()))
            glint.setFloatUniform("time", time)
            renderEffect = RenderEffect.createRuntimeShaderEffect(
                glint, "content"
            ).asComposeRenderEffect()
        }
    }

}