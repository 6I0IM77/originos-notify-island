package com.joelau.notifyisland;

import android.content.Context;
import android.graphics.Color;

/** Resolves the system's Material You / Monet palette so UI follows the wallpaper theme. */
final class MonetColors {
    private MonetColors(){}

    static boolean dark(Context context){
        return (context.getResources().getConfiguration().uiMode&android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                ==android.content.res.Configuration.UI_MODE_NIGHT_YES;
    }

    static int accent(Context context,boolean dark){
        int color=system(context,dark?"system_accent1_200":"system_accent1_600",dark?0xffa9baff:0xff5267c9);
        return readable(color,dark);
    }

    static int container(Context context,boolean dark){
        return system(context,dark?"system_accent1_900":"system_accent1_100",dark?0xff293249:0xffedf1ff);
    }

    static int onAccent(Context context,boolean dark){
        return system(context,"system_accent1_100",0xffffffff);
    }

    static int ripple(Context context,int darkAlpha,int lightAlpha){
        int color=accent(context,dark(context));
        return Color.argb(dark(context)?darkAlpha:lightAlpha,Color.red(color),Color.green(color),Color.blue(color));
    }

    // ---------------------------------------------------------------------
    // Material You (Material 3) tonal roles. Every value comes from the
    // platform's dynamic colour resources; the hex fallbacks only appear on
    // devices that do not expose a role, so the UI never loses contrast.
    // ---------------------------------------------------------------------

    static int primary(Context context,boolean dark){return accent(context,dark);}

    static int onPrimary(Context context,boolean dark){
        return system(context,dark?"system_accent1_900":"system_accent1_100",dark?0xff1b1b2f:0xffffffff);
    }

    static int primaryContainer(Context context,boolean dark){
        return system(context,dark?"system_accent1_800":"system_accent1_100",dark?0xff303a5f:0xffdde1ff);
    }

    static int onPrimaryContainer(Context context,boolean dark){
        return system(context,dark?"system_accent1_100":"system_accent1_900",dark?0xffdde1ff:0xff151b3d);
    }

    static int secondaryContainer(Context context,boolean dark){
        return system(context,dark?"system_accent2_700":"system_accent2_100",dark?0xff43485e:0xffe2e2f4);
    }

    static int onSecondaryContainer(Context context,boolean dark){
        return system(context,dark?"system_accent2_100":"system_accent2_900",dark?0xffe2e2f4:0xff181a2c);
    }

    static int surface(Context context,boolean dark){
        return system(context,dark?"system_neutral1_900":"system_neutral1_50",dark?0xff14161c:0xfff8f8fb);
    }

    static int surfaceContainer(Context context,boolean dark){
        return system(context,dark?"system_neutral1_800":"system_neutral1_100",dark?0xff1d2026:0xfff0f1f5);
    }

    static int surfaceContainerHigh(Context context,boolean dark){
        return system(context,dark?"system_neutral1_700":"system_neutral1_200",dark?0xff262a31:0xffe9eaf0);
    }

    static int surfaceContainerHighest(Context context,boolean dark){
        return system(context,dark?"system_neutral1_600":"system_neutral1_300",dark?0xff30343c:0xffe2e3ea);
    }

    static int onSurface(Context context,boolean dark){
        return system(context,dark?"system_neutral1_50":"system_neutral1_900",dark?0xffeef0f5:0xff1c1f26);
    }

    static int onSurfaceVariant(Context context,boolean dark){
        return system(context,dark?"system_neutral2_200":"system_neutral2_600",dark?0xffa9b0bd:0xff6a7280);
    }

    static int outline(Context context,boolean dark){
        return system(context,dark?"system_neutral2_500":"system_neutral2_400",dark?0xff5b6470:0xffc2c8d2);
    }

    static int outlineVariant(Context context,boolean dark){
        return system(context,dark?"system_neutral2_700":"system_neutral2_200",dark?0xff3a424d:0xffe1e4ea);
    }

    static int error(Context context,boolean dark){
        return system(context,dark?"system_error_200":"system_error_600",dark?0xffffb4ab:0xffba1a1a);
    }

    /** Standard 12% on-surface state layer used by Material 3 ripples. */
    static int stateLayer(Context context,boolean dark){
        int color=onSurface(context,dark);
        return Color.argb(0x1f,Color.red(color),Color.green(color),Color.blue(color));
    }

    private static int system(Context context,String name,int fallback){
        try{
            int id=context.getResources().getIdentifier(name,"color","android");
            if(id!=0)return context.getResources().getColor(id,context.getTheme());
        }catch(Throwable ignored){}
        return fallback;
    }

    /** Keep the system hue, but lift/darken it when a theme is too close to its background. */
    private static int readable(int color,boolean dark){
        double luminance=(0.2126*Color.red(color)+0.7152*Color.green(color)+0.0722*Color.blue(color))/255d;
        if(dark&&luminance<0.52d)return blend(color,Color.WHITE,0.45f);
        if(!dark&&luminance>0.62d)return blend(color,Color.BLACK,0.35f);
        return color;
    }

    private static int blend(int from,int to,float amount){
        float f=Math.max(0f,Math.min(1f,amount));
        return Color.argb(
                Math.round(Color.alpha(from)*(1-f)+Color.alpha(to)*f),
                Math.round(Color.red(from)*(1-f)+Color.red(to)*f),
                Math.round(Color.green(from)*(1-f)+Color.green(to)*f),
                Math.round(Color.blue(from)*(1-f)+Color.blue(to)*f));
    }
}
