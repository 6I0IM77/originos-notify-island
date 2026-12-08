package com.joelau.notifyisland;

import android.content.Context;
import android.graphics.Color;

/** Resolves the system's Material You / Monet accent palette so UI icons follow the wallpaper theme. */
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
