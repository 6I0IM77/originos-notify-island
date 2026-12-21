package com.joelau.notifyisland;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/** Second-level page for checking the GitHub release without leaving the app. */
public class UpdateActivity extends Activity {
    private static final String REPO="https://github.com/6I0IM77/originos-notify-island";
    private static final String API="https://api.github.com/repos/6I0IM77/originos-notify-island/releases/latest";
    private boolean dark;
    private int background,surface,foreground,secondary,accent,tint,border,iconTint,onPrimary,surfaceHigh;
    private TextView updateButton,result;
    private String latestUrl=REPO;

    @Override protected void onCreate(Bundle state){
        super.onCreate(state);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        dark=(getResources().getConfiguration().uiMode&android.content.res.Configuration.UI_MODE_NIGHT_MASK)==android.content.res.Configuration.UI_MODE_NIGHT_YES;
        // Material You tonal palette, identical to the main settings page.
        background=MonetColors.surface(this,dark);surface=MonetColors.surfaceContainer(this,dark);foreground=MonetColors.onSurface(this,dark);
        secondary=MonetColors.onSurfaceVariant(this,dark);border=MonetColors.outlineVariant(this,dark);
        accent=MonetColors.primary(this,dark);tint=MonetColors.primaryContainer(this,dark);
        iconTint=MonetColors.onPrimaryContainer(this,dark);onPrimary=MonetColors.onPrimary(this,dark);surfaceHigh=MonetColors.surfaceContainerHigh(this,dark);
        build();
    }

    private void build(){
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setClipToPadding(false);scroll.setVerticalScrollBarEnabled(false);scroll.setBackgroundColor(background);
        LinearLayout body=column();body.setPadding(dp(20),dp(22),dp(20),dp(28));scroll.addView(body);setContentView(scroll);
        scroll.setOnApplyWindowInsetsListener((v,insets)->{android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());v.setPadding(bars.left,bars.top,bars.right,bars.bottom);return insets;});scroll.requestApplyInsets();
        WindowInsetsController controller=getWindow().getInsetsController();if(controller!=null)controller.setSystemBarsAppearance(dark?0:WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS,WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);

        LinearLayout top=row();
        TextView back=text("‹",28,secondary,true);back.setGravity(Gravity.CENTER);back.setContentDescription("返回");back.setBackground(ripple(Color.TRANSPARENT,22));back.setOnClickListener(v->finish());top.addView(back,new LinearLayout.LayoutParams(dp(44),dp(44)));
        LinearLayout topText=column();topText.setPadding(dp(6),0,0,0);top.addView(topText,new LinearLayout.LayoutParams(0,-2,1));
        topText.addView(text("检测更新",28,foreground,true));
        TextView note=text("查看当前版本与 GitHub 最新发布",13,secondary,false);note.setPadding(0,dp(6),0,0);topText.addView(note);
        FrameLayout iconWrap=new FrameLayout(this);iconWrap.setBackground(shape(tint,20,0));
        ImageView topIcon=new ImageView(this);topIcon.setImageResource(R.drawable.ic_update);topIcon.setColorFilter(iconTint);topIcon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);iconWrap.addView(topIcon,new FrameLayout.LayoutParams(dp(24),dp(24),Gravity.CENTER));top.addView(iconWrap,new LinearLayout.LayoutParams(dp(40),dp(40)));
        body.addView(top,new LinearLayout.LayoutParams(-1,-2));
        space(body,24);

        LinearLayout current=panel();current.setPadding(dp(24),dp(24),dp(24),dp(22));
        TextView versionLabel=text("当前版本",13,secondary,true);versionLabel.setGravity(Gravity.CENTER);current.addView(versionLabel,new LinearLayout.LayoutParams(-1,-2));
        // Only the version number is shown here; the internal test number is never displayed.
        TextView version=text(versionName(),30,foreground,true);version.setGravity(Gravity.CENTER);version.setPadding(0,dp(8),0,0);current.addView(version,new LinearLayout.LayoutParams(-1,-2));
        TextView installed=text("已安装到此设备",12,secondary,false);installed.setGravity(Gravity.CENTER);installed.setPadding(0,dp(6),0,0);current.addView(installed,new LinearLayout.LayoutParams(-1,-2));

        updateButton=text("检测更新",15,onPrimary,true);updateButton.setGravity(Gravity.CENTER);updateButton.setMinHeight(dp(52));updateButton.setBackground(shape(accent,26,0));updateButton.setContentDescription("检测更新");
        updateButton.setOnClickListener(v->checkLatest());
        LinearLayout.LayoutParams buttonParams=new LinearLayout.LayoutParams(-1,dp(52));buttonParams.topMargin=dp(22);current.addView(updateButton,buttonParams);

        result=text("正在获取仓库最新版本…",13,secondary,false);result.setPadding(0,dp(14),0,0);result.setLineSpacing(dp(3),1);result.setClickable(false);current.addView(result);
        body.addView(current,new LinearLayout.LayoutParams(-1,-2));
        space(body,14);

        LinearLayout repo=panel();repo.setPadding(dp(24),dp(20),dp(24),dp(20));
        repo.addView(text("GitHub 仓库",13,secondary,true));
        TextView address=text("https://github.com/6I0IM77/originos-notify-island",15,accent,true);address.setTextIsSelectable(true);address.setPadding(0,dp(8),0,0);address.setOnClickListener(v->open(REPO));repo.addView(address);
        TextView repoNote=text("点击地址可在浏览器中打开仓库",12,secondary,false);repoNote.setPadding(0,dp(6),0,0);repo.addView(repoNote);
        body.addView(repo,new LinearLayout.LayoutParams(-1,-2));
        space(body,24);
        TextView footer=text("开源项目 · 数据只在本机处理",12,secondary,false);footer.setGravity(Gravity.CENTER);body.addView(footer);
        scroll.post(this::checkLatest);
    }

    private void checkLatest(){
        if(updateButton==null||!updateButton.isEnabled())return;
        updateButton.setEnabled(false);updateButton.setAlpha(.58f);updateButton.setText("检测中…");
        updateButton.setOnClickListener(v->checkLatest());
        result.setTextColor(secondary);result.setText("正在获取 GitHub 上的最新版本…");result.setClickable(false);result.setOnClickListener(null);
        new Thread(()->{
            String tag=null,html=REPO,asset=null,error=null;
            try{
                HttpURLConnection connection=(HttpURLConnection)new URL(API).openConnection();
                connection.setConnectTimeout(9000);connection.setReadTimeout(9000);
                connection.setRequestProperty("Accept","application/vnd.github+json");
                connection.setRequestProperty("User-Agent","OriginOS-Notify-Island/"+versionName());
                int code=connection.getResponseCode();
                if(code==200){
                    String body=read(connection.getInputStream());JSONObject object=new JSONObject(body);
                    tag=object.optString("tag_name","");if(tag.isEmpty())tag=null;
                    String h=object.optString("html_url","");if(!h.isEmpty())html=h;
                    JSONArray assets=object.optJSONArray("assets");
                    if(assets!=null)for(int i=0;i<assets.length();i++){
                        JSONObject item=assets.optJSONObject(i);String name=item==null?null:item.optString("name","");
                        if(name!=null&&name.toLowerCase(java.util.Locale.ROOT).endsWith(".apk")){asset=item.optString("browser_download_url","");break;}
                    }
                }else error="HTTP "+code;
                connection.disconnect();
            }catch(Exception e){error=e.getClass().getSimpleName();}
            final String ft=tag,fh=html,fa=asset,fe=error;
            runOnUiThread(()->{
                updateButton.setEnabled(true);updateButton.setAlpha(1f);updateButton.setText("检测更新");updateButton.setOnClickListener(v->checkLatest());
                if(ft==null){
                    result.setTextColor(secondary);
                    result.setText("检测失败，请检查网络后重试"+(fe==null?"":"（"+fe+"）"));
                    result.setClickable(false);result.setOnClickListener(null);
                    return;
                }
                int cmp=compareVersions(ft,versionName());
                if(cmp>0){
                    latestUrl=fa==null||fa.isEmpty()?fh:fa;
                    result.setTextColor(accent);
                    result.setText("发现新版本 "+ft+"  ·  点击这里前往下载");
                    result.setClickable(true);
                    result.setOnClickListener(v->open(latestUrl));
                    updateButton.setText("立即更新到 "+ft);
                    updateButton.setOnClickListener(v->open(latestUrl));
                }else if(cmp==0){
                    latestUrl=fh;
                    result.setTextColor(secondary);
                    result.setText("当前已是最新版本  ·  "+ft);
                    result.setClickable(false);result.setOnClickListener(null);
                }else{
                    latestUrl=fh;
                    result.setTextColor(secondary);
                    result.setText("GitHub 最新版本 "+ft+"  ·  当前版本更高");
                    result.setClickable(false);result.setOnClickListener(null);
                }
            });
        },"update-check").start();
    }

    private String versionName(){try{return getPackageManager().getPackageInfo(getPackageName(),0).versionName;}catch(Exception e){return "0.1.33";}}
    private String versionCode(){try{return String.valueOf(getPackageManager().getPackageInfo(getPackageName(),0).getLongVersionCode());}catch(Exception e){return "39";}}
    private static String read(InputStream input)throws Exception{
        try(BufferedReader reader=new BufferedReader(new InputStreamReader(input,"UTF-8"))){StringBuilder out=new StringBuilder();String line;while((line=reader.readLine())!=null)out.append(line);return out.toString();}
    }
    private static int compareVersions(String a,String b){
        String[] x=a.replaceFirst("^[vV]","").split("[.-]"),y=b.replaceFirst("^[vV]","").split("[.-]");
        for(int i=0;i<Math.max(x.length,y.length);i++){
            int xi=i<x.length?parseInt(x[i]):0,yi=i<y.length?parseInt(y[i]):0;
            if(xi!=yi)return xi>yi?1:-1;
        }
        return 0;
    }
    private static int parseInt(String s){try{return Integer.parseInt(s.replaceAll("[^0-9].*",""));}catch(Exception e){return 0;}}
    private void open(String url){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(ActivityNotFoundException ignored){Toast("未找到浏览器");}}
    private void Toast(String message){android.widget.Toast.makeText(this,message,android.widget.Toast.LENGTH_SHORT).show();}
    private void space(LinearLayout parent,int height){View v=new View(this);parent.addView(v,new LinearLayout.LayoutParams(1,dp(height)));}
    private LinearLayout panel(){LinearLayout panel=column();panel.setBackground(shape(surface,28,0));return panel;}
    private LinearLayout column(){LinearLayout v=new LinearLayout(this);v.setOrientation(LinearLayout.VERTICAL);return v;}
    private LinearLayout row(){LinearLayout v=new LinearLayout(this);v.setOrientation(LinearLayout.HORIZONTAL);v.setGravity(Gravity.CENTER_VERTICAL);return v;}
    private TextView text(String value,int size,int color,boolean bold){TextView v=new TextView(this);v.setText(value);v.setTextSize(size);v.setTextColor(color);v.setIncludeFontPadding(false);if(bold)v.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));return v;}
    private GradientDrawable shape(int color,int radius,int stroke){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));if(stroke!=0)d.setStroke(dp(1),stroke);return d;}
    private android.graphics.drawable.Drawable ripple(int color,int radius){return new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(MonetColors.stateLayer(this,dark)),shape(color,radius,0),shape(Color.WHITE,radius,0));}
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
}
