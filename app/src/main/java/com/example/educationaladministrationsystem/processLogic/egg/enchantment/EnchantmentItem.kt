package com.example.educationaladministrationsystem.processLogic.egg.enchantment

import android.content.Context
import android.graphics.*
import android.os.Build
import android.util.Log
import com.example.educationaladministrationsystem.R

object EnchantmentItem {
    private var glintBitmap: Bitmap?=null
    private fun getEnchantmentGlintImage(context: Context): Bitmap{
        return glintBitmap ?:BitmapFactory.decodeResource(context.resources,R.drawable.enchanted_glint_item)
            .also { glintBitmap=it }
    }
    private fun initGlint(): String{
        return """
            uniform shader content;

            uniform shader glintTexture;
            
            uniform float time;
           
            uniform float intensity;
         
            uniform float2 resolution;
         

           
            float2 rotate(float2 uv, float angle) {
                float s = sin(angle);
                float c = cos(angle);
                return float2(uv.x * c - uv.y * s, uv.x * s + uv.y * c);
            }

            half4 main(float2 fragCoord) {
               
                half4 baseColor = content.eval(fragCoord);

               
                if (baseColor.a < 0.01) {
                    return baseColor;
                }

               
                float2 uv = fragCoord / resolution; 

               
                float2 uv1 = rotate(uv, 0.78) + float2(-time * 0.15, -time * 0.05); 
               
                float2 uv2 = rotate(uv, -0.5) + float2(time * 0.2, -time * 0.1);

              
                half3 glint1 = glintTexture.eval(uv1 * 128.0).rgb;
                half3 glint2 = glintTexture.eval(uv2 * 128.0).rgb;

               
                half3 combinedGlint = (glint1 + glint2) * 0.5 * intensity;
                half3 finalGlint = combinedGlint * combinedGlint;

            
                baseColor.rgb += finalGlint * baseColor.a;

                return baseColor;
            }
        """
    }
    fun buildRender(context: Context,insert:(RuntimeShader)-> Unit={}): RuntimeShader?{
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val runtimeShader = RuntimeShader(initGlint())
            //输入底片图像
            val glintShader = BitmapShader(getEnchantmentGlintImage(context), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
            runtimeShader.setInputBuffer("glintTexture",glintShader)
            //光照强度
            runtimeShader.setFloatUniform("intensity", 1.0f)
            //设置
            insert(runtimeShader)
            return runtimeShader
        }else{
            Log.d("enchantment","can't render by render low")
            return null
        }
    }
}