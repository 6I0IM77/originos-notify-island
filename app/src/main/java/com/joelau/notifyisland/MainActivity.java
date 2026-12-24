package com.joelau.notifyisland;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;
import org.json.*;
import io.github.libxposed.service.XposedService;

public final class MainActivity extends Activity implements App.Listener {
    private SharedPreferences prefs;
    private LinearLayout content,timer;
    private TextView status,sourceStatus,islandStatus,selectedLabel,timeLabel,enabledTitle;
    private View moduleDot,sourceDot,islandDot;
    private SeekBar time;
    private TextView[] leftOptions,rightOptions;
    private int leftIndex,rightIndex;
    private SeekBar delay;
    private TextView delayLabel;
    private XposedService service;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private String source="等待系统钩子响应",island="等待系统钩子响应";
    private boolean visible,dark,savingCoffee;
    private int background,surface,foreground,secondary,border,accent,tint,iconTint;
    private int surfaceHigh,surfaceHighest,secondaryContainer,onSecondaryContainer,iconContainer,onIconContainer;
    private long sourceReplyAt,islandReplyAt;
    private final Runnable poll=this::ping;
    private final BroadcastReceiver receiver=new BroadcastReceiver(){public void onReceive(Context c,Intent i){
        String role=i.getStringExtra("role"),detail=i.getStringExtra("detail");
        if(detail==null)return;
        if("source".equals(role)){source=detail;sourceReplyAt=SystemClock.elapsedRealtime();}
        if("island".equals(role)){island=detail;islandReplyAt=SystemClock.elapsedRealtime();}updateStatus();
    }};
    @Override public void onCreate(Bundle b){
        requestWindowFeature(Window.FEATURE_NO_TITLE);super.onCreate(b);if(getActionBar()!=null)getActionBar().hide();
        getWindow().setDecorFitsSystemWindows(false);prefs=getSharedPreferences("local_settings",0);build();checkForUpdatePrompt();
    }
    @Override public void onStart(){
        super.onStart();visible=true;source="正在检测通知采集…";island="正在检测原子岛服务…";sourceReplyAt=0;islandReplyAt=0;
        registerReceiver(receiver,new IntentFilter(Wire.ID+".STATUS"),Context.RECEIVER_NOT_EXPORTED);App.add(this);
    }
    @Override public void onStop(){visible=false;App.remove(this);unregisterReceiver(receiver);handler.removeCallbacksAndMessages(null);super.onStop();}
    @Override public void onDestroy(){worker.shutdownNow();super.onDestroy();}
    @Override public void changed(XposedService s){runOnUiThread(()->{
        if(!visible)return;service=s;
        if(s!=null){
            SharedPreferences remote=s.getRemotePreferences(Wire.PREFS);
            if(!remote.contains("initialized")){
                remote.edit().putBoolean("enabled",prefs.getBoolean("enabled",true)).putBoolean("show_count",prefs.getBoolean("show_count",true))
                    .putBoolean("wide",prefs.getBoolean("wide",false)).putInt("wide_width",wideWidth()).putBoolean("permanent",prefs.getBoolean("permanent",false))
                    .putString(MessageDisplay.LEFT_PREF,displayMode().avatarLeft?MessageDisplay.LEFT_AVATAR:MessageDisplay.LEFT_ICON)
                    .putString(MessageDisplay.RIGHT_PREF,displayMode().contentRight?MessageDisplay.RIGHT_CONTENT:MessageDisplay.RIGHT_NAME)
                    .putBoolean("call_island",prefs.getBoolean("call_island",true))
                    .putBoolean("call_contact_avatar",prefs.getBoolean("call_contact_avatar",true))
                    .putInt("call_settle_ms",prefs.getInt("call_settle_ms",300))
                    .putBoolean("download_island",prefs.getBoolean("download_island",true))
                    .putBoolean("download_ring",prefs.getBoolean("download_ring",true))
                    .putBoolean("download_percent",prefs.getBoolean("download_percent",true))
                    .putBoolean("custom_bg",prefs.getBoolean("custom_bg",false))
                    .putBoolean("pickup_code",prefs.getBoolean("pickup_code",true))
                    .putInt("show_seconds",prefs.getInt("show_seconds",8)).putStringSet("scope_packages",new HashSet<>(prefs.getStringSet("scope_packages",Wire.DEFAULTS)))
                    .putString("bridge_token",UUID.randomUUID().toString()).putBoolean("initialized",true).apply();
            }
            prefs=remote;build();
        }else{source="LSP 未连接，等待通知采集";island="LSP 未连接，等待显示服务";}
        handler.removeCallbacks(poll);if(s!=null)ping();updateStatus();
    });}

    private void build(){
        dark=(getResources().getConfiguration().uiMode&android.content.res.Configuration.UI_MODE_NIGHT_MASK)==android.content.res.Configuration.UI_MODE_NIGHT_YES;
        // Material You tonal palette: every surface and foreground role follows the wallpaper.
        background=MonetColors.surface(this,dark);surface=MonetColors.surfaceContainer(this,dark);foreground=MonetColors.onSurface(this,dark);
        secondary=MonetColors.onSurfaceVariant(this,dark);border=MonetColors.outlineVariant(this,dark);
        accent=MonetColors.primary(this,dark);tint=MonetColors.primaryContainer(this,dark);
        surfaceHigh=MonetColors.surfaceContainerHigh(this,dark);surfaceHighest=MonetColors.surfaceContainerHighest(this,dark);
        secondaryContainer=MonetColors.secondaryContainer(this,dark);onSecondaryContainer=MonetColors.onSecondaryContainer(this,dark);
        iconContainer=MonetColors.primaryContainer(this,dark);onIconContainer=MonetColors.onPrimaryContainer(this,dark);iconTint=onIconContainer;
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setClipToPadding(false);scroll.setVerticalScrollBarEnabled(false);scroll.setBackgroundColor(background);
        content=column();content.setPadding(dp(20),dp(22),dp(20),dp(28));scroll.addView(content);setContentView(scroll);
        scroll.setOnApplyWindowInsetsListener((v,insets)->{Insets bars=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());v.setPadding(bars.left,bars.top,bars.right,bars.bottom);return insets;});scroll.requestApplyInsets();
        WindowInsetsController controller=getWindow().getInsetsController();
        if(controller!=null)controller.setSystemBarsAppearance(dark?0:WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS,WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);

        LinearLayout heading=row();heading.setGravity(Gravity.CENTER_VERTICAL);heading.setPadding(dp(4),dp(4),dp(2),dp(20));LinearLayout titles=column();heading.addView(titles,new LinearLayout.LayoutParams(0,-2,1));
        titles.addView(text("原子岛通知",30,foreground,true));TextView subtitle=text("重要消息，一眼即达",14,secondary,false);subtitle.setPadding(0,dp(6),0,0);titles.addView(subtitle);
        LinearLayout updateShortcut=column();updateShortcut.setGravity(Gravity.CENTER);updateShortcut.setPadding(0,0,0,0);updateShortcut.setBackground(ripple(Color.TRANSPARENT,20));
        FrameLayout updateBadge=new FrameLayout(this);updateBadge.setBackground(shape(secondaryContainer,20,0));
        ImageView updateIcon=new ImageView(this);updateIcon.setImageResource(R.drawable.ic_update);updateIcon.setColorFilter(onSecondaryContainer);updateIcon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        updateBadge.addView(updateIcon,new FrameLayout.LayoutParams(dp(22),dp(22),Gravity.CENTER));
        updateShortcut.addView(updateBadge,new LinearLayout.LayoutParams(dp(40),dp(40)));
        TextView updateLabel=text("检测更新",11,secondary,true);updateLabel.setGravity(Gravity.CENTER);updateLabel.setPadding(0,dp(4),0,0);updateShortcut.addView(updateLabel);
        updateShortcut.setContentDescription("检测更新");updateShortcut.setOnClickListener(v->startActivity(new Intent(this,UpdateActivity.class)));
        heading.addView(updateShortcut,new LinearLayout.LayoutParams(dp(72),dp(72)));content.addView(heading);

        LinearLayout enable=panel();enable.setBackground(shape(tint,28,0));LinearLayout enableRow=row();enableRow.setPadding(dp(20),dp(20),dp(16),dp(20));LinearLayout enableText=column();
        enabledTitle=text("",22,onIconContainer,true);enableText.addView(enabledTitle);TextView enableNote=text("让选中应用的消息显示在原子岛",13,onIconContainer,false);enableNote.setAlpha(.78f);enableNote.setPadding(0,dp(6),dp(12),0);enableText.addView(enableNote);
        enableRow.addView(enableText,new LinearLayout.LayoutParams(0,-2,1));Switch master=toggle("启用原子岛通知",prefs.getBoolean("enabled",true));enableRow.addView(master);
        enabledTitle.setText(master.isChecked()?"原子岛通知已开启":"原子岛通知已关闭");master.setOnCheckedChangeListener((v,checked)->{prefs.edit().putBoolean("enabled",checked).apply();enabledTitle.setText(checked?"原子岛通知已开启":"原子岛通知已关闭");reload();});
        enable.addView(enableRow);enableRow.setOnClickListener(v->master.toggle());

        LinearLayout stateHeading=section("运行状态");TextView refresh=text("刷新",13,accent,true);refresh.setMinHeight(dp(48));refresh.setGravity(Gravity.CENTER);refresh.setPadding(dp(12),0,dp(2),0);refresh.setBackground(ripple(Color.TRANSPARENT,20));
        refresh.setOnClickListener(v->{if(service!=null){source="正在检测通知采集…";island="正在检测原子岛服务…";updateStatus();ping();}else Toast.makeText(this,"请先在 LSPosed 中启用模块并重启",Toast.LENGTH_SHORT).show();});stateHeading.addView(refresh);
        LinearLayout states=panel();moduleDot=new View(this);sourceDot=new View(this);islandDot=new View(this);
        status=statusRow(states,"模块",moduleDot);divider(states,18);sourceStatus=statusRow(states,"采集",sourceDot);divider(states,18);islandStatus=statusRow(states,"显示",islandDot);

        section("消息岛 · 内容","决定胶囊里显示什么、显示多少");

        LinearLayout display=panel();
        LinearLayout apps=settingRow(display,"apps","选择应用",null);
        LinearLayout appLines=(LinearLayout)apps.getChildAt(1);selectedLabel=text("",13,secondary,false);selectedLabel.setPadding(0,dp(5),0,0);appLines.addView(selectedLabel);updateSelected();
        apps.addView(glyphView("chevron",secondary,20));apps.setBackground(ripple(Color.TRANSPARENT,24));apps.setOnClickListener(v->selectApps());divider(display,72);

        MessageDisplay style=displayMode();
        leftIndex=style.avatarLeft?0:1;rightIndex=style.contentRight?1:0;
        leftOptions=displayOption(display,"avatar","左侧显示","优先显示联系人头像，取不到时退回应用图标",
                new String[]{"联系人头像","应用图标"},leftIndex,
                i->{leftIndex=i;applyDisplay(i==0?MessageDisplay.LEFT_AVATAR:MessageDisplay.LEFT_ICON,rightIndex==0?MessageDisplay.RIGHT_NAME:MessageDisplay.RIGHT_CONTENT);});
        divider(display,72);
        rightOptions=displayOption(display,"sender","右侧显示","选消息内容时，联系人名字自动放到左侧",
                new String[]{"联系人名字","消息内容"},rightIndex,
                i->{rightIndex=i;applyDisplay(leftIndex==0?MessageDisplay.LEFT_AVATAR:MessageDisplay.LEFT_ICON,i==0?MessageDisplay.RIGHT_NAME:MessageDisplay.RIGHT_CONTENT);});
        divider(display,72);
        addSwitch(display,"count","show_count","未读数量","在消息岛右侧显示消息数量",true);divider(display,72);
        final LinearLayout downloadRow=settingRow(display,"download","下载岛","选中应用正在下载时，在原子岛显示下载进度");
        final Switch downloadSwitch=toggle("下载岛",prefs.getBoolean("download_island",true));downloadRow.addView(downloadSwitch);divider(display,72);
        final LinearLayout ringRow=subSettingRow(display,"显示圆环","在下载岛右侧显示圆环进度");
        final Switch ringSwitch=toggle("显示圆环",prefs.getBoolean("download_ring",true));ringRow.addView(ringSwitch);divider(display,72);
        final LinearLayout percentRow=subSettingRow(display,"显示百分比","在下载岛右侧显示百分比数字；两项都关闭时显示「下载中」");
        final Switch percentSwitch=toggle("显示百分比",prefs.getBoolean("download_percent",true));percentRow.addView(percentSwitch);divider(display,72);
        Runnable applySubState=()->{
            boolean on=downloadSwitch.isChecked();
            ringSwitch.setEnabled(on);ringSwitch.setAlpha(on?1f:.42f);ringRow.setEnabled(on);ringRow.setAlpha(on?1f:.42f);
            percentSwitch.setEnabled(on);percentSwitch.setAlpha(on?1f:.42f);percentRow.setEnabled(on);percentRow.setAlpha(on?1f:.42f);
        };
        applySubState.run();
        downloadSwitch.setOnCheckedChangeListener((v,checked)->{prefs.edit().putBoolean("download_island",checked).apply();applySubState.run();reload();});
        downloadRow.setOnClickListener(v->downloadSwitch.toggle());
        ringSwitch.setOnCheckedChangeListener((v,checked)->{prefs.edit().putBoolean("download_ring",checked).apply();reload();});
        ringRow.setOnClickListener(v->{if(ringSwitch.isEnabled())ringSwitch.toggle();});
        percentSwitch.setOnCheckedChangeListener((v,checked)->{prefs.edit().putBoolean("download_percent",checked).apply();reload();});
        percentRow.setOnClickListener(v->{if(percentSwitch.isEnabled())percentSwitch.toggle();});
        LinearLayout wideRow=settingRow(display,"wide","固定原子岛长度","使用固定的胶囊尺寸，关闭后按内容自动适应；超出可用宽度的文字滚动显示");
        Switch wideSwitch=toggle("固定原子岛长度",prefs.getBoolean("wide",false));wideRow.addView(wideSwitch);
        LinearLayout lengthBlock=column();lengthBlock.setPadding(dp(18),dp(4),dp(18),dp(16));display.addView(lengthBlock);
        LinearLayout lengthHead=row();lengthHead.addView(text("原子岛长度",16,foreground,true),new LinearLayout.LayoutParams(0,-2,1));
        TextView lengthLabel=text("",13,onSecondaryContainer,true);lengthLabel.setPadding(dp(12),dp(6),dp(12),dp(6));lengthLabel.setBackground(shape(secondaryContainer,14,0));lengthHead.addView(lengthLabel);lengthBlock.addView(lengthHead);
        SeekBar length=new SeekBar(this);length.setMax((MessageViews.MAX_FIXED_WIDTH-MessageViews.MIN_FIXED_WIDTH)/MessageViews.FIXED_WIDTH_STEP);
        length.setProgress((wideWidth()-MessageViews.MIN_FIXED_WIDTH)/MessageViews.FIXED_WIDTH_STEP);
        length.setProgressTintList(ColorStateList.valueOf(accent));length.setThumbTintList(ColorStateList.valueOf(accent));length.setProgressBackgroundTintList(ColorStateList.valueOf(surfaceHighest));length.setContentDescription("原子岛长度，29% 至 60%");
        LinearLayout.LayoutParams lengthParams=new LinearLayout.LayoutParams(-1,dp(48));lengthParams.topMargin=dp(6);lengthBlock.addView(length,lengthParams);
        lengthLabel.setText(fixedWidthPercent(length.getProgress())+"%");
        LinearLayout lengthEnds=row();lengthEnds.addView(text("29%（最短）",12,secondary,false),new LinearLayout.LayoutParams(0,-2,1));lengthEnds.addView(text("60%（最长）",12,secondary,false));lengthBlock.addView(lengthEnds);
        lengthBlock.setVisibility(wideSwitch.isChecked()?View.VISIBLE:View.GONE);
        length.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int n,boolean user){lengthLabel.setText(fixedWidthPercent(n)+"%");}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){prefs.edit().putInt("wide_width",MessageViews.MIN_FIXED_WIDTH+s.getProgress()*MessageViews.FIXED_WIDTH_STEP).apply();reload();}});
        wideSwitch.setOnCheckedChangeListener((v,checked)->{prefs.edit().putBoolean("wide",checked).apply();lengthBlock.setVisibility(checked?View.VISIBLE:View.GONE);reload();});wideRow.setOnClickListener(v->wideSwitch.toggle());

        section("消息岛 · 外观","原子岛的背景由谁绘制");
        LinearLayout backgroundPanel=panel();
        addSwitch(backgroundPanel,"palette","custom_bg","自定义原子岛背景","开启后胶囊按发送人头像或应用图标的环境色绘制，展开卡片沿用取色渐变；关闭后完全使用系统原生原子岛背景",false);

        section("通话岛 · 实时状态","微信、QQ 等第三方语音通话的岛内显示");
        LinearLayout callPanel=panel();
        addSwitch(callPanel,"call","call_island","通话上岛","语音或视频通话时，左侧显示联系人与头像、右侧实时显示通话时长，通话结束自动撤岛；仅对「选择应用」中勾选的应用生效",true);divider(callPanel,72);
        addSwitch(callPanel,"avatar","call_contact_avatar","显示联系人头像","优先使用通话通知带出的联系人头像，取不到时退回应用图标；关闭后始终显示应用图标",true);divider(callPanel,18);
        LinearLayout delayBlock=column();delayBlock.setPadding(dp(18),dp(18),dp(18),dp(16));callPanel.addView(delayBlock);
        LinearLayout delayHead=row();delayHead.addView(text("计时延迟",16,foreground,true),new LinearLayout.LayoutParams(0,-2,1));
        delayLabel=text("",13,onSecondaryContainer,true);delayLabel.setPadding(dp(12),dp(6),dp(12),dp(6));delayLabel.setBackground(shape(secondaryContainer,14,0));delayHead.addView(delayLabel);delayBlock.addView(delayHead);
        TextView delayNote=text("对方接听后延迟多久才开始计时。通话应用自己的计时通常晚于接听动作，调大这个值可让两端显示对齐",13,secondary,false);
        delayNote.setLineSpacing(dp(2),1);delayNote.setPadding(0,dp(6),0,0);delayBlock.addView(delayNote);
        delay=new SeekBar(this);delay.setMax(16);delay.setProgress(Math.max(0,Math.min(16,prefs.getInt("call_settle_ms",300)/50)));delay.setProgressTintList(ColorStateList.valueOf(accent));delay.setThumbTintList(ColorStateList.valueOf(accent));delay.setProgressBackgroundTintList(ColorStateList.valueOf(surfaceHighest));delay.setContentDescription("通话计时延迟，0 至 800 毫秒");
        LinearLayout.LayoutParams delayParams=new LinearLayout.LayoutParams(-1,dp(48));delayParams.topMargin=dp(6);delayBlock.addView(delay,delayParams);
        delayLabel.setText(getString(R.string.millis_value,delay.getProgress()*50));
        LinearLayout delayEnds=row();delayEnds.addView(text("0 毫秒",12,secondary,false),new LinearLayout.LayoutParams(0,-2,1));delayEnds.addView(text("800 毫秒",12,secondary,false));delayBlock.addView(delayEnds);
        delay.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int n,boolean user){delayLabel.setText(getString(R.string.millis_value,n*50));}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){prefs.edit().putInt("call_settle_ms",s.getProgress()*50).apply();reload();}});

        section("取件码岛","自动识别购物、快递通知和短信里的取件码");
        LinearLayout pickupPanel=panel();
        addSwitch(pickupPanel,"express","pickup_code","自动识别取件码","识别到取件码后常驻原子岛；点开卡片可复制或标记已取件，48 小时后自动消失",true);

        section("充电岛","充电时常驻原子岛，点开可查看电量详情");
        LinearLayout chargePanel=panel();
        addSwitch(chargePanel,"bolt","charging_island_pinned","充电常驻","充电时在原子岛紧凑胶囊显示电量与快充状态，点击展开充电卡片；关闭后不介入系统充电岛",false);

        section("停留与消失","消息岛出现之后怎么收起");
        LinearLayout duration=panel();
        addSwitch(duration,"pin","permanent","消息常驻","保留至点击、关闭或原通知移除",false);divider(duration,18);
        timer=column();timer.setPadding(dp(18),dp(18),dp(18),dp(16));duration.addView(timer);LinearLayout timeHeading=row();timeHeading.addView(text("停留时间",16,foreground,true),new LinearLayout.LayoutParams(0,-2,1));
        timeLabel=text("",13,onSecondaryContainer,true);timeLabel.setPadding(dp(12),dp(6),dp(12),dp(6));timeLabel.setBackground(shape(secondaryContainer,14,0));timeHeading.addView(timeLabel);timer.addView(timeHeading);
        time=new SeekBar(this);time.setMax(27);time.setProgress(Math.max(0,Math.min(27,prefs.getInt("show_seconds",8)-3)));time.setProgressTintList(ColorStateList.valueOf(accent));time.setThumbTintList(ColorStateList.valueOf(accent));time.setProgressBackgroundTintList(ColorStateList.valueOf(surfaceHighest));time.setContentDescription("消息停留时间，3 至 30 秒");
        LinearLayout.LayoutParams sliderParams=new LinearLayout.LayoutParams(-1,dp(48));sliderParams.topMargin=dp(6);timer.addView(time,sliderParams);timeLabel.setText(getString(R.string.seconds_value,time.getProgress()+3));
        LinearLayout ends=row();ends.addView(text("3 秒",12,secondary,false),new LinearLayout.LayoutParams(0,-2,1));ends.addView(text("30 秒",12,secondary,false));timer.addView(ends);updateTimer();
        time.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int n,boolean user){timeLabel.setText(getString(R.string.seconds_value,n+3));}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){prefs.edit().putInt("show_seconds",s.getProgress()+3).apply();reload();}});

        LinearLayout privacy=row();privacy.setGravity(Gravity.TOP);privacy.setPadding(dp(6),dp(24),dp(6),dp(18));
        FrameLayout shieldWrap=new FrameLayout(this);shieldWrap.setBackground(shape(secondaryContainer,18,0));
        shieldWrap.addView(glyphView("shield",onSecondaryContainer,16),new FrameLayout.LayoutParams(dp(16),dp(16),Gravity.CENTER));privacy.addView(shieldWrap,new LinearLayout.LayoutParams(dp(36),dp(36)));
        LinearLayout notes=column();
        notes.addView(text("仅在本机处理通知",14,foreground,true));
        TextView setup=text("首次启用\n在LSPosed勾选系统界面与系统界面组件，重启手机。",12,secondary,false);setup.setLineSpacing(dp(3),1);setup.setPadding(0,dp(10),0,0);notes.addView(setup);
        TextView details=text("查看消息详情\n点击消息岛展开卡片详情，长按消息岛默认小窗打开；卡片详情直接下拉也可以小窗打开。",12,secondary,false);details.setLineSpacing(dp(3),1);details.setPadding(0,dp(10),0,0);notes.addView(details);
        TextView callNote=text("通话上岛\n点一下通话岛，直接回到应用内的接听 / 挂断页面，缩成小窗或切到后台时同样有效。",12,secondary,false);callNote.setLineSpacing(dp(3),1);callNote.setPadding(0,dp(10),0,0);notes.addView(callNote);
        LinearLayout.LayoutParams noteParams=new LinearLayout.LayoutParams(0,-2,1);noteParams.leftMargin=dp(12);privacy.addView(notes,noteParams);content.addView(privacy);
        Button support=new Button(this);support.setText("支持我一下，请我喝杯咖啡吧~");support.setTextSize(14);support.setTextColor(onSecondaryContainer);support.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));support.setAllCaps(false);support.setStateListAnimator(null);support.setGravity(Gravity.CENTER);support.setMinHeight(dp(56));support.setPadding(dp(16),dp(12),dp(16),dp(12));support.setBackground(pill(secondaryContainer,0,28));
        support.setCompoundDrawablesRelativeWithIntrinsicBounds(new UiGlyph("coffee",onSecondaryContainer,dp(20)),null,null,null);support.setCompoundDrawablePadding(dp(8));support.setOnClickListener(v->showCoffee());content.addView(support,new LinearLayout.LayoutParams(-1,-2));updateStatus();
    }
    /** 启动时静默检查 GitHub 最新 Release；有更高版本时拉取更新说明并以弹窗提示。 */
    private void checkForUpdatePrompt(){
        final String current=versionName();
        if(current.isEmpty())return;
        final SharedPreferences promptPrefs=getSharedPreferences("update_prompt",0);
        worker.execute(()->{
            String tag=null,name=null,notes=null,html=null,apk=null;
            try{
                HttpURLConnection connection=(HttpURLConnection)new URL("https://api.github.com/repos/6I0IM77/originos-notify-island/releases/latest").openConnection();
                connection.setConnectTimeout(9000);connection.setReadTimeout(9000);
                connection.setRequestProperty("Accept","application/vnd.github+json");
                connection.setRequestProperty("User-Agent","OriginOS-Notify-Island/"+current);
                if(connection.getResponseCode()==200){
                    JSONObject object=new JSONObject(readText(connection.getInputStream()));
                    String t=object.optString("tag_name","");if(!t.isEmpty())tag=t;
                    name=object.optString("name","");
                    notes=object.optString("body","");
                    String h=object.optString("html_url","");if(!h.isEmpty())html=h;
                    JSONArray assets=object.optJSONArray("assets");
                    if(assets!=null)for(int i=0;i<assets.length();i++){
                        JSONObject item=assets.optJSONObject(i);String assetName=item==null?null:item.optString("name","");
                        if(assetName!=null&&assetName.toLowerCase(Locale.ROOT).endsWith(".apk")){apk=item.optString("browser_download_url","");break;}
                    }
                }
                connection.disconnect();
            }catch(Exception ignored){return;}
            if(tag==null||compareVersions(tag,current)<=0)return;
            final String ft=tag,fn=name,fb=notes,fh=html,fa=apk;
            final String url=(fa==null||fa.isEmpty())?(fh==null||fh.isEmpty()?"https://github.com/6I0IM77/originos-notify-island":fh):fa;
            runOnUiThread(()->{
                if(isFinishing()||isDestroyed())return;
                long now=System.currentTimeMillis();
                long lastAt=promptPrefs.getLong("last_prompt_at",0L);
                // 同一时间窗口内只自动弹出一次，避免每次打开应用都打扰。
                if(lastAt>0&&now>=lastAt&&now-lastAt<UPDATE_PROMPT_INTERVAL_MS)return;
                promptPrefs.edit().putString("last_prompted",ft).putLong("last_prompt_at",now).apply();
                showUpdatePromptDialog(ft,fn,fb,url);
            });
        });
    }
    private static final long UPDATE_PROMPT_INTERVAL_MS=24L*60L*60L*1000L;
    /** 使用与设置页、检测更新页一致的 Material You 卡片风格展示更新说明。 */
    private void showUpdatePromptDialog(String tag,String name,String notes,String url){
        int onPrimary=MonetColors.onPrimary(this,dark);
        Dialog dialog=new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout card=column();card.setBackground(shape(surfaceHigh,28,0));card.setPadding(dp(24),dp(24),dp(24),dp(22));
        LinearLayout header=row();
        FrameLayout badge=new FrameLayout(this);badge.setBackground(shape(tint,20,0));
        ImageView updateIcon=new ImageView(this);updateIcon.setImageResource(R.drawable.ic_update);updateIcon.setColorFilter(iconTint);updateIcon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        badge.addView(updateIcon,new FrameLayout.LayoutParams(dp(22),dp(22),Gravity.CENTER));
        header.addView(badge,new LinearLayout.LayoutParams(dp(44),dp(44)));
        LinearLayout heading=column();LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(0,-2,1);hp.leftMargin=dp(14);header.addView(heading,hp);
        heading.addView(text("发现新版本",20,foreground,true));
        TextView version=text(tag,13,onIconContainer,true);version.setPadding(dp(10),dp(4),dp(10),dp(4));version.setBackground(pill(tint,0,14));
        LinearLayout.LayoutParams vp=new LinearLayout.LayoutParams(-2,-2);vp.topMargin=dp(7);heading.addView(version,vp);
        card.addView(header);
        if(name!=null&&!name.isEmpty()&&!name.equalsIgnoreCase(tag)){
            TextView title=text(name,14,secondary,true);title.setPadding(0,dp(14),0,0);card.addView(title);
        }
        final int maxNotesHeight=Math.min(dp(300),Math.round(getResources().getDisplayMetrics().heightPixels*0.36f));
        ScrollView notesScroll=new ScrollView(this){
            @Override protected void onMeasure(int widthSpec,int heightSpec){
                super.onMeasure(widthSpec,MeasureSpec.makeMeasureSpec(maxNotesHeight,MeasureSpec.AT_MOST));
            }
        };
        notesScroll.setFillViewport(false);notesScroll.setVerticalScrollBarEnabled(false);notesScroll.setClipToOutline(true);
        notesScroll.setBackground(shape(surface,20,border));
        TextView message=text(plainReleaseNotes(notes),14,foreground,false);message.setLineSpacing(dp(4),1);message.setPadding(dp(16),dp(14),dp(16),dp(14));
        notesScroll.addView(message,new ScrollView.LayoutParams(-1,-2));
        LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2);sp.topMargin=dp(16);card.addView(notesScroll,sp);
        LinearLayout actions=row();LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,-2);ap.topMargin=dp(18);card.addView(actions,ap);
        TextView later=text("稍后",14,onSecondaryContainer,true);later.setGravity(Gravity.CENTER);later.setMinHeight(dp(50));later.setBackground(pill(secondaryContainer,0,25));
        later.setOnClickListener(v->dialog.dismiss());
        TextView go=text("前往更新",14,onPrimary,true);go.setGravity(Gravity.CENTER);go.setMinHeight(dp(50));go.setBackground(pill(accent,0,25));
        go.setOnClickListener(v->{dialog.dismiss();openUpdateUrl(url);});
        LinearLayout.LayoutParams lp1=new LinearLayout.LayoutParams(0,dp(50),1);actions.addView(later,lp1);
        LinearLayout.LayoutParams lp2=new LinearLayout.LayoutParams(0,dp(50),1);lp2.leftMargin=dp(10);actions.addView(go,lp2);
        dialog.setContentView(card);dialog.setCanceledOnTouchOutside(true);dialog.show();
        Window window=dialog.getWindow();
        if(window!=null){
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(Math.min(getResources().getDisplayMetrics().widthPixels-dp(36),dp(420)),ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setDimAmount(0.45f);
        }
    }
    private String versionName(){try{return getPackageManager().getPackageInfo(getPackageName(),0).versionName;}catch(Exception e){return "";}}
    private static String readText(InputStream input)throws Exception{
        try(BufferedReader reader=new BufferedReader(new InputStreamReader(input,"UTF-8"))){StringBuilder out=new StringBuilder();String line;while((line=reader.readLine())!=null)out.append(line).append('\n');return out.toString();}
    }
    private static String plainReleaseNotes(String markdown){
        if(markdown==null||markdown.trim().isEmpty())return "本次更新包含问题修复与稳定性改进。";
        String normalized=markdown.replace("\r\n","\n").replace('\r','\n');
        StringBuilder out=new StringBuilder();
        for(String line:normalized.split("\n",-1)){
            String text=line.trim();
            if(text.startsWith("```"))continue;
            text=text.replaceFirst("^#{1,6}\\s*","");
            text=text.replaceFirst("^[-*+]\\s+","• ");
            text=text.replace("**","").replace("__","").replace("`","");
            text=text.replaceAll("\\[([^\\]]+)\\]\\([^)]+\\)","$1");
            out.append(text).append('\n');
        }
        String result=out.toString().trim().replaceAll("\\n{3,}","\n\n");
        return result.isEmpty()?"本次更新包含问题修复与稳定性改进。":result;
    }
    private static int compareVersions(String a,String b){
        String[] x=a.replaceFirst("^[vV]","").split("[.-]"),y=b.replaceFirst("^[vV]","").split("[.-]");
        for(int i=0;i<Math.max(x.length,y.length);i++){
            int xi=i<x.length?parseVersionPart(x[i]):0,yi=i<y.length?parseVersionPart(y[i]):0;
            if(xi!=yi)return xi>yi?1:-1;
        }
        return 0;
    }
    private static int parseVersionPart(String s){try{return Integer.parseInt(s.replaceAll("[^0-9].*",""));}catch(Exception e){return 0;}}
    private void openUpdateUrl(String url){
        try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}
        catch(Exception ignored){Toast.makeText(this,"未找到浏览器",Toast.LENGTH_SHORT).show();}
    }
    /** Preferences are stored in the module process; ask it to repaint the current pill. */
    private void reload(){
        try{
            // 带上左右显示选项的当前值：模块进程里的 RemotePreferences 可能还是旧缓存，
            // 由它在收到广播后写回并重绘当前岛，设置才会立刻生效。
            MessageDisplay style=displayMode();
            sendBroadcast(new Intent(Wire.RELOAD).setPackage(Wire.SYSUI).putExtra("op","reload")
                .putExtra("left",style.avatarLeft?MessageDisplay.LEFT_AVATAR:MessageDisplay.LEFT_ICON)
                .putExtra("right",style.contentRight?MessageDisplay.RIGHT_CONTENT:MessageDisplay.RIGHT_NAME)
                .putExtra("custom_bg",prefs.getBoolean("custom_bg",false))
                .putExtra("wide_width",wideWidth()));
        }catch(Throwable ignored){}
    }
    private int wideWidth(){return MessageViews.clampFixedWidth(prefs.getInt("wide_width",MessageViews.DEFAULT_FIXED_WIDTH));}
    private static int fixedWidthPercent(int progress){
        int width=MessageViews.MIN_FIXED_WIDTH+progress*MessageViews.FIXED_WIDTH_STEP;
        return Math.round(100f*width/1260f);
    }
    /** 显示样式改动：带上新值并让模块重建当前岛，立即可见。 */
    private void applyDisplay(String left,String right){
        try{
            prefs.edit().putString(MessageDisplay.LEFT_PREF,left).putString(MessageDisplay.RIGHT_PREF,right).apply();
            sendBroadcast(new Intent(Wire.RELOAD).setPackage(Wire.SYSUI).putExtra("op","apply")
                    .putExtra("left",left).putExtra("right",right).putExtra("wide_width",wideWidth()));
        }catch(Throwable ignored){}
    }
    private void updateTimer(){if(time!=null){boolean enabled=!prefs.getBoolean("permanent",false);time.setEnabled(enabled);timer.setAlpha(enabled?1:.42f);}}
    private MessageDisplay displayMode(){return MessageDisplay.read(prefs);}
    private void updateStatus(){
        if(status==null)return;status.setText(service==null?"LSP 未连接":"LSP 已连接");sourceStatus.setText(source);islandStatus.setText(island);
        int on=accent,off=MonetColors.outline(this,dark),bad=MonetColors.error(this,dark);
        moduleDot.setBackground(shape(service==null?bad:on,8,0));sourceDot.setBackground(shape(source.contains("已连接")?on:off,8,0));islandDot.setBackground(shape(island.contains("已连接")?on:off,8,0));
    }
    private void ping(){
        if(service==null||!visible)return;handler.removeCallbacks(poll);Intent base=new Intent(Wire.ID+".STATUS").setPackage(getPackageName());PendingIntent reply=PendingIntent.getBroadcast(this,47,base,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_MUTABLE);
        String token=prefs.getString("bridge_token","");long sentAt=SystemClock.elapsedRealtime();for(String pkg:new String[]{Wire.SYSUI,Wire.PLUGIN})sendBroadcast(new Intent(Wire.PING).setPackage(pkg).addFlags(Intent.FLAG_RECEIVER_FOREGROUND).putExtra("token",token).putExtra("reply",reply));
        handler.postDelayed(()->{if(!visible||service==null)return;if(sourceReplyAt<sentAt)source="通知采集暂未响应，请检查系统界面作用域";if(islandReplyAt<sentAt)island="原子岛服务暂未响应，可能尚未启动或已空闲退出";updateStatus();},4000);handler.postDelayed(poll,5000);
    }
    private LinearLayout section(String title){
        LinearLayout line=column();line.setPadding(dp(6),dp(24),dp(4),dp(8));TextView label=text(title,14,accent,true);label.setLetterSpacing(0.02f);line.addView(label);content.addView(line);return line;
    }
    private LinearLayout section(String title,String caption){
        LinearLayout line=column();line.setPadding(dp(6),dp(24),dp(4),dp(8));TextView label=text(title,14,accent,true);label.setLetterSpacing(0.02f);line.addView(label);
        TextView note=text(caption,12,secondary,false);note.setPadding(0,dp(4),0,0);line.addView(note);content.addView(line);return line;
    }
    private LinearLayout panel(){LinearLayout panel=column();panel.setBackground(shape(surface,28,0));content.addView(panel,new LinearLayout.LayoutParams(-1,-2));return panel;}
    private TextView statusRow(LinearLayout parent,String label,View dot){
        LinearLayout row=row();row.setPadding(dp(18),dp(14),dp(18),dp(14));row.addView(dot,new LinearLayout.LayoutParams(dp(8),dp(8)));TextView title=text(label,13,secondary,false);title.setPadding(dp(12),0,dp(14),0);row.addView(title);
        TextView value=text("",13,foreground,true);value.setGravity(Gravity.END);row.addView(value,new LinearLayout.LayoutParams(0,-2,1));parent.addView(row);return value;
    }
    /** 与其它设置行同一套图标+标题样式，下面是两选一的分段控件。 */
    private TextView[] displayOption(LinearLayout parent,String glyph,String title,String detail,String[] labels,int selected,java.util.function.IntConsumer pick){
        LinearLayout block=column();block.setPadding(dp(18),dp(18),dp(18),dp(15));parent.addView(block,new LinearLayout.LayoutParams(-1,-2));
        LinearLayout head=row();
        FrameLayout icon=new FrameLayout(this);icon.setBackground(shape(iconContainer,20,0));
        icon.addView(glyphView(glyph,onIconContainer,22),new FrameLayout.LayoutParams(dp(22),dp(22),Gravity.CENTER));
        head.addView(icon,new LinearLayout.LayoutParams(dp(40),dp(40)));
        LinearLayout lines=column();lines.setPadding(dp(14),0,dp(12),0);head.addView(lines,new LinearLayout.LayoutParams(0,-2,1));
        lines.addView(text(title,16,foreground,true));
        TextView note=text(detail,13,secondary,false);note.setPadding(0,dp(5),0,0);lines.addView(note);
        block.addView(head);
        LinearLayout chips=row();LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.topMargin=dp(14);block.addView(chips,cp);
        TextView[] cells=new TextView[labels.length];
        for(int i=0;i<labels.length;i++){
            TextView chip=text(labels[i],14,secondary,true);chip.setGravity(Gravity.CENTER);chip.setPadding(dp(2),dp(10),dp(2),dp(10));chip.setMinHeight(dp(40));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);if(i>0)lp.leftMargin=dp(8);chips.addView(chip,lp);cells[i]=chip;
            final int index=i;
            chip.setOnClickListener(v->{pick.accept(index);paintOptions(cells,index);});
        }
        paintOptions(cells,selected);
        return cells;
    }

    private void paintOptions(TextView[] cells,int selected){
        if(cells==null)return;
        for(int i=0;i<cells.length;i++){
            boolean on=i==selected;
            cells[i].setTextColor(on?onSecondaryContainer:secondary);
            cells[i].setBackground(on?pill(secondaryContainer,0,20):pill(Color.TRANSPARENT,MonetColors.outline(this,dark),20));
        }
    }

    private LinearLayout settingRow(LinearLayout parent,String glyph,String title,String detail){
        LinearLayout row=row();row.setPadding(dp(18),dp(16),dp(16),dp(16));row.setMinimumHeight(dp(76));FrameLayout icon=new FrameLayout(this);icon.setBackground(shape(iconContainer,20,0));icon.addView(glyphView(glyph,onIconContainer,22),new FrameLayout.LayoutParams(dp(22),dp(22),Gravity.CENTER));row.addView(icon,new LinearLayout.LayoutParams(dp(40),dp(40)));
        LinearLayout lines=column();lines.setPadding(dp(14),0,dp(12),0);row.addView(lines,new LinearLayout.LayoutParams(0,-2,1));lines.addView(text(title,16,foreground,true));
        if(detail!=null){TextView description=text(detail,13,secondary,false);description.setPadding(0,dp(5),0,0);description.setLineSpacing(dp(2),1);lines.addView(description);}parent.addView(row);return row;
    }
    /** 二级附属开关：与主开关同卡片，缩进到主标题下方，不单独占用一个图标位。 */
    private LinearLayout subSettingRow(LinearLayout parent,String title,String detail){
        LinearLayout row=row();row.setPadding(dp(86),dp(11),dp(16),dp(11));row.setMinimumHeight(dp(58));
        LinearLayout lines=column();row.addView(lines,new LinearLayout.LayoutParams(0,-2,1));
        lines.addView(text(title,15,foreground,true));
        if(detail!=null){TextView description=text(detail,12,secondary,false);description.setPadding(0,dp(3),0,0);description.setLineSpacing(dp(1),1);lines.addView(description);}
        parent.addView(row);return row;
    }
    private void addSwitch(LinearLayout parent,String glyph,String key,String title,String detail,boolean def){
        LinearLayout row=settingRow(parent,glyph,title,detail);Switch control=toggle(title,prefs.getBoolean(key,def));row.addView(control);control.setOnCheckedChangeListener((v,checked)->{prefs.edit().putBoolean(key,checked).apply();if(key.equals("permanent"))updateTimer();reload();});row.setOnClickListener(v->control.toggle());
    }
    private Switch toggle(String description,boolean checked){
        Switch control=new Switch(this);control.setChecked(checked);control.setContentDescription(description);control.setMinHeight(dp(48));control.setMinWidth(dp(48));
        // Keep the original platform drawable dimensions and insets from 0.1.12. Only
        // tint changes; replacing intrinsic track/thumb sizes enlarges Android Switch.
        // Material You mapping: primary track + on-primary thumb when on, outline thumb
        // on a surface-container-highest track when off.
        control.setThumbTintList(new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{MonetColors.onPrimary(this,dark),MonetColors.outline(this,dark)}));
        control.setTrackTintMode(PorterDuff.Mode.SRC_IN);
        control.setTrackTintList(new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{accent,surfaceHighest}));return control;
    }
    private void divider(LinearLayout parent,int inset){View line=new View(this);line.setBackgroundColor(border);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(1));lp.leftMargin=dp(inset);lp.rightMargin=dp(18);parent.addView(line,lp);}
    private void updateSelected(){if(selectedLabel!=null)selectedLabel.setText(getString(R.string.selected_apps,prefs.getStringSet("scope_packages",Wire.DEFAULTS).size()));}

    private void selectApps(){
        LinearLayout box=column();box.setPadding(dp(24),dp(8),dp(24),0);EditText search=new EditText(this);search.setSingleLine();search.setTextSize(15);search.setTextColor(foreground);search.setHintTextColor(secondary);search.setHint("搜索应用名称或包名");search.setPadding(dp(18),0,dp(18),0);search.setBackground(shape(surfaceHighest,26,0));box.addView(search,new LinearLayout.LayoutParams(-1,dp(52)));
        LinearLayout actions=row();actions.setPadding(0,dp(6),0,0);TextView resultCount=text("",12,secondary,false);actions.addView(resultCount,new LinearLayout.LayoutParams(0,-2,1));
        Button selectAll=selectionButton("全选"),inverse=selectionButton("反选");selectAll.setEnabled(false);inverse.setEnabled(false);actions.addView(selectAll);actions.addView(inverse);box.addView(actions);
        TextView loading=text("正在读取应用列表…",13,secondary,false);loading.setPadding(0,dp(12),0,0);box.addView(loading);ListView list=new ListView(this);list.setDivider(null);list.setClipToPadding(false);list.setPadding(0,dp(8),0,0);
        int listHeight=Math.max(150,Math.min(390,Math.round(getResources().getDisplayMetrics().heightPixels/getResources().getDisplayMetrics().density)-350));box.addView(list,new LinearLayout.LayoutParams(-1,dp(listHeight)));
        final AppSelection.Draft[] draft={null};
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("选择应用").setView(box)
            .setNegativeButton("取消",null).setPositiveButton("完成",(d,which)->{
                if(draft[0]!=null){prefs.edit().putStringSet("scope_packages",draft[0].snapshot()).apply();updateSelected();reload();}
            }).create();
        dialog.setCanceledOnTouchOutside(true);dialog.setOnDismissListener(d->{if(draft[0]!=null)draft[0].discard();});
        dialog.show();styleDialog(dialog);dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
        worker.execute(()->{
            PackageManager pm=getPackageManager();Set<String> launchers=new HashSet<>();
            for(ResolveInfo entry:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0))if(entry.activityInfo!=null)launchers.add(entry.activityInfo.packageName);
            ArrayList<ApplicationInfo> all=new ArrayList<>();Set<String> eligible=new HashSet<>();
            for(ApplicationInfo a:pm.getInstalledApplications(0))if(AppSelection.include((a.flags&ApplicationInfo.FLAG_SYSTEM)!=0,(a.flags&ApplicationInfo.FLAG_UPDATED_SYSTEM_APP)!=0,launchers.contains(a.packageName),a.enabled)){
                all.add(a);eligible.add(a.packageName);
            }
            Set<String> selected=new HashSet<>();Map<String,String> names=new HashMap<>();for(ApplicationInfo a:all)names.put(a.packageName,a.loadLabel(pm).toString());
            Comparator<ApplicationInfo> order=Comparator.<ApplicationInfo,Boolean>comparing(a->!selected.contains(a.packageName)).thenComparing(a->names.get(a.packageName),java.text.Collator.getInstance());all.sort(order);
            runOnUiThread(()->{
                if(isDestroyed()||!dialog.isShowing())return;loading.setVisibility(View.GONE);
                draft[0]=new AppSelection.Draft(prefs.getStringSet("scope_packages",Wire.DEFAULTS),eligible);
                selected.addAll(draft[0].snapshot());dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
                all.sort(order);ArrayList<ApplicationInfo> shown=new ArrayList<>(all);
                BaseAdapter adapter=new BaseAdapter(){
                    public int getCount(){return shown.size();}public Object getItem(int p){return shown.get(p);}public long getItemId(int p){return p;}
                    public View getView(int p,View old,ViewGroup parent){
                        ApplicationInfo a=shown.get(p);LinearLayout row=row();row.setPadding(0,dp(11),0,dp(11));ImageView icon=new ImageView(MainActivity.this);icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
                        try{icon.setImageDrawable(DesktopIcons.load(MainActivity.this,a.packageName));}catch(PackageManager.NameNotFoundException ignored){icon.setImageDrawable(a.loadIcon(getPackageManager()));}row.addView(icon,new LinearLayout.LayoutParams(dp(40),dp(40)));
                        LinearLayout lines=column();lines.setPadding(dp(14),0,dp(8),0);row.addView(lines,new LinearLayout.LayoutParams(0,-2,1));TextView name=text(names.get(a.packageName),15,foreground,true);name.setMaxLines(2);name.setEllipsize(TextUtils.TruncateAt.END);lines.addView(name);
                        TextView pkg=text(a.packageName,11,secondary,false);pkg.setSingleLine();pkg.setEllipsize(TextUtils.TruncateAt.MIDDLE);pkg.setPadding(0,dp(4),0,0);lines.addView(pkg);CheckBox cb=new CheckBox(MainActivity.this);cb.setButtonTintList(ColorStateList.valueOf(accent));cb.setChecked(selected.contains(a.packageName));cb.setClickable(false);cb.setFocusable(false);row.addView(cb);return row;
                    }
                };list.setAdapter(adapter);
                // Sort once from saved choices above; editing changes checks,
                // never row order. A completed selection is sorted on reopening.
                Runnable refreshList=()->{adapter.notifyDataSetChanged();resultCount.setText(getString(R.string.app_search_results,shown.size()));selectAll.setEnabled(!shown.isEmpty());inverse.setEnabled(!shown.isEmpty());};
                java.util.function.Consumer<Boolean> bulkEdit=flip->{
                    ArrayList<String> keys=new ArrayList<>();for(ApplicationInfo a:shown)keys.add(a.packageName);
                    draft[0].bulk(keys,flip);selected.clear();selected.addAll(draft[0].snapshot());refreshList.run();
                };
                selectAll.setOnClickListener(v->bulkEdit.accept(false));inverse.setOnClickListener(v->bulkEdit.accept(true));refreshList.run();
                list.setOnItemClickListener((p,v,pos,id)->{
                    String pkg=shown.get(pos).packageName;draft[0].bulk(Collections.singletonList(pkg),true);
                    selected.clear();selected.addAll(draft[0].snapshot());refreshList.run();
                });
                search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int af){}public void onTextChanged(CharSequence s,int st,int before,int count){String q=s.toString().trim().toLowerCase(Locale.ROOT);shown.clear();for(ApplicationInfo a:all)if(names.get(a.packageName).toLowerCase(Locale.ROOT).contains(q)||a.packageName.toLowerCase(Locale.ROOT).contains(q))shown.add(a);refreshList.run();}public void afterTextChanged(Editable e){}});
                if(search.length()>0){String query=search.getText().toString();search.setText("");search.setText(query);search.setSelection(query.length());}
            });
        });
    }
    private Button selectionButton(String title){Button b=new Button(this);b.setText(title);b.setTextSize(13);b.setTextColor(new ColorStateList(new int[][]{new int[]{android.R.attr.state_enabled},new int[]{}},new int[]{accent,secondary}));b.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));b.setAllCaps(false);b.setMinWidth(dp(56));b.setMinimumWidth(dp(56));b.setMinHeight(dp(48));b.setPadding(dp(10),0,dp(10),0);b.setBackground(ripple(Color.TRANSPARENT,20));b.setStateListAnimator(null);return b;}
    private void showCoffee(){
        LinearLayout box=column();box.setPadding(dp(24),dp(8),dp(24),dp(4));
        TextView message=text("这个模块免费、开源，代码全部在 GitHub 上。如果它帮到了你，可以随意打赏，金额不限，不打赏也不影响任何功能。",13,secondary,false);message.setGravity(Gravity.CENTER);message.setLineSpacing(dp(2),1);message.setPadding(0,0,0,dp(4));box.addView(message);
        box.addView(coffeeBlock("原作者","joelau（原项目作者）","原作者的收款码，长按保存到相册",R.drawable.coffee_qr,R.raw.coffee_qr_original,"原子岛通知-原作者二维码"));
        box.addView(coffeeBlock("现作者","6I0IM77（当前维护者）","现作者的收款码，长按保存到相册",R.drawable.donate_qr,R.raw.donate_qr_original,"原子岛通知-现作者二维码"));
        TextView hint=text("长按对应二维码，即可保存到相册",13,secondary,false);hint.setGravity(Gravity.CENTER);hint.setPadding(0,dp(10),0,dp(2));box.addView(hint);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);scroll.addView(box);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("感谢你的支持").setView(scroll).setPositiveButton("关闭",null).create();dialog.show();styleDialog(dialog);
    }
    private LinearLayout coffeeBlock(String role,String who,String label,int drawable,int raw,String album){
        LinearLayout block=column();block.setPadding(0,dp(16),0,0);
        LinearLayout caption=row();caption.setGravity(Gravity.CENTER);
        TextView roleView=text(role,13,accent,true);caption.addView(roleView);TextView whoView=text(" · "+who,13,secondary,false);caption.addView(whoView);block.addView(caption);
        ImageView qr=new ImageView(this);qr.setImageResource(drawable);qr.setAdjustViewBounds(true);qr.setMaxHeight(dp(240));qr.setScaleType(ImageView.ScaleType.FIT_CENTER);qr.setContentDescription(label);
        qr.setPadding(0,dp(8),0,0);qr.setOnLongClickListener(v->{saveCoffeeQr(raw,album);return true;});block.addView(qr,new LinearLayout.LayoutParams(-1,-2));
        return block;
    }
    private void saveCoffeeQr(int rawRes,String album){
        if(savingCoffee)return;savingCoffee=true;
        Context application=getApplicationContext();
        worker.execute(()->{
            String result;
            try{CoffeeQrSaver.save(application,rawRes,album);result="二维码已保存到相册 · Pictures/原子岛通知";}
            catch(Exception ex){result="保存失败，请检查手机剩余空间后重试";}
            final String message=result;
            runOnUiThread(()->{savingCoffee=false;Toast.makeText(application,message,Toast.LENGTH_LONG).show();});
        });
    }
    private void styleDialog(AlertDialog dialog){Window window=dialog.getWindow();if(window!=null){window.setBackgroundDrawable(shape(surfaceHigh,28,0));window.setLayout(Math.min(getResources().getDisplayMetrics().widthPixels-dp(36),dp(420)),-2);}dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(accent);dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(accent);}
    private LinearLayout column(){LinearLayout v=new LinearLayout(this);v.setOrientation(LinearLayout.VERTICAL);return v;}
    private LinearLayout row(){LinearLayout v=new LinearLayout(this);v.setOrientation(LinearLayout.HORIZONTAL);v.setGravity(Gravity.CENTER_VERTICAL);return v;}
    private TextView text(String value,int size,int color,boolean bold){TextView v=new TextView(this);v.setText(value);v.setTextSize(size);v.setTextColor(color);v.setIncludeFontPadding(false);if(bold)v.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));return v;}
    private GradientDrawable shape(int color,int radius,int stroke){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));if(stroke!=0)d.setStroke(dp(1),stroke);return d;}
    private Drawable ripple(int color,int radius){return new RippleDrawable(ColorStateList.valueOf(MonetColors.stateLayer(this,dark)),shape(color,radius,0),shape(Color.WHITE,radius,0));}
    private Drawable pill(int fill,int stroke,int radius){return new RippleDrawable(ColorStateList.valueOf(MonetColors.stateLayer(this,dark)),shape(fill,radius,stroke),shape(fill==0?Color.WHITE:fill,radius,0));}
    private View glyphView(String name,int color,int size){
        ImageView view=new ImageView(this);
        if("express".equals(name)){
            view.setImageDrawable(IslandIcons.pickupBoxDrawable(this));
            view.setScaleType(ImageView.ScaleType.FIT_CENTER);
        }else view.setImageDrawable(new UiGlyph(name,color,dp(size)));
        if("express".equals(name))view.setColorFilter(color, PorterDuff.Mode.SRC_IN);
        view.setLayoutParams(new LinearLayout.LayoutParams(dp(size),dp(size)));
        view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return view;
    }
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}

    /** Small line icons drawn locally; no downloaded icon font or UI dependency. */
    private static final class UiGlyph extends Drawable {
        private final String name;private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);private final int size;
        UiGlyph(String name,int color,int size){this.name=name;this.size=size;paint.setColor(color);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(2.0f);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);setBounds(0,0,size,size);}
        @Override public void draw(Canvas canvas){
            Rect b=getBounds();int save=canvas.save();canvas.translate(b.left,b.top);canvas.scale(b.width()/24f,b.height()/24f);Path p=new Path();
            switch(name){
                case "apps"->{for(int y:new int[]{4,14})for(int x:new int[]{4,14})canvas.drawRoundRect(x,y,x+6,y+6,2f,2f,paint);}
                case "count"->{canvas.drawRoundRect(3,5,21,19,4,4,paint);canvas.drawLine(8,10,16,10,paint);canvas.drawLine(8,14,12,14,paint);}
                case "download"->{p.moveTo(12,3);p.lineTo(12,14);p.moveTo(8,10);p.lineTo(12,14);p.lineTo(16,10);canvas.drawPath(p,paint);p.reset();p.moveTo(4,17);p.lineTo(4,20);p.lineTo(20,20);p.lineTo(20,17);canvas.drawPath(p,paint);}
                case "ring"->canvas.drawCircle(12,12,7,paint);
                case "percent"->{canvas.drawLine(5,19,19,5,paint);canvas.drawCircle(7.5f,7.5f,2f,paint);canvas.drawCircle(16.5f,16.5f,2f,paint);}
                case "avatar"->{canvas.drawRoundRect(3,3,21,21,5,5,paint);canvas.drawCircle(12,9,3,paint);canvas.drawArc(6,13,18,23,200,140,false,paint);}
                case "sender"->{canvas.drawCircle(8,8,3,paint);canvas.drawArc(2,13,14,23,190,160,false,paint);canvas.drawLine(16,8,22,8,paint);canvas.drawLine(16,13,22,13,paint);canvas.drawLine(16,18,20,18,paint);}
                case "wide"->{canvas.drawRoundRect(2,6,22,18,4,4,paint);canvas.drawLine(7,12,17,12,paint);p.moveTo(9,10);p.lineTo(7,12);p.lineTo(9,14);p.moveTo(15,10);p.lineTo(17,12);p.lineTo(15,14);canvas.drawPath(p,paint);}
                case "palette"->{canvas.drawCircle(12,12,9,paint);canvas.drawCircle(8,9,1.5f,paint);canvas.drawCircle(13,7,1.5f,paint);canvas.drawCircle(17,11,1.5f,paint);canvas.drawCircle(16,16,1.5f,paint);p.moveTo(9,16);p.lineTo(12,19);canvas.drawPath(p,paint);}
                case "pin"->{p.moveTo(8,3);p.lineTo(16,3);p.lineTo(15,10);p.lineTo(18,14);p.lineTo(6,14);p.lineTo(9,10);p.close();p.moveTo(12,14);p.lineTo(12,22);canvas.drawPath(p,paint);}
                case "box"->{canvas.drawRect(3.7f,10.1f,15.9f,20.5f,paint);p.moveTo(3.7f,10.1f);p.lineTo(7.7f,6.6f);p.lineTo(19.9f,6.6f);p.lineTo(15.9f,10.1f);p.close();canvas.drawPath(p,paint);p.reset();p.moveTo(15.9f,10.1f);p.lineTo(19.9f,6.6f);p.lineTo(19.9f,17f);p.lineTo(15.9f,20.5f);p.close();canvas.drawPath(p,paint);p.reset();p.moveTo(11.8f,6.6f);p.lineTo(9.8f,10.1f);p.lineTo(9.8f,20.5f);canvas.drawPath(p,paint);canvas.drawRoundRect(12.1f,14.4f,15.3f,17.3f,0.6f,0.6f,paint);}
                case "call"->{p.moveTo(6,3);p.lineTo(10,3);p.lineTo(11,8);p.lineTo(8,9);p.quadTo(9,15,15,16);p.lineTo(16,13);p.lineTo(21,14);p.lineTo(21,18);p.quadTo(21,21,18,21);p.quadTo(7,20,3,9);p.quadTo(2,5,6,3);canvas.drawPath(p,paint);}
                case "chevron"->{p.moveTo(9,5);p.lineTo(15,12);p.lineTo(9,19);canvas.drawPath(p,paint);}
                case "shield"->{p.moveTo(12,2);p.lineTo(20,5);p.lineTo(19,14);p.quadTo(17,19,12,22);p.quadTo(7,19,5,14);p.lineTo(4,5);p.close();canvas.drawPath(p,paint);p.reset();p.moveTo(8,12);p.lineTo(11,15);p.lineTo(16,9);canvas.drawPath(p,paint);}
                case "coffee"->{p.moveTo(4,8);p.lineTo(18,8);p.lineTo(18,14);p.quadTo(18,19,13,19);p.lineTo(9,19);p.quadTo(4,19,4,14);p.close();p.moveTo(18,9);p.cubicTo(24,8,24,15,18,15);p.moveTo(3,22);p.lineTo(20,22);p.moveTo(8,2);p.lineTo(8,4);p.moveTo(13,2);p.lineTo(13,4);canvas.drawPath(p,paint);}
                case "bolt"->{p.moveTo(13,3);p.lineTo(6,13);p.lineTo(11,13);p.lineTo(9,21);p.lineTo(18,10);p.lineTo(12,10);p.close();canvas.drawPath(p,paint);}
                default->{}
            }canvas.restoreToCount(save);
        }
        @Override public int getIntrinsicWidth(){return size;}@Override public int getIntrinsicHeight(){return size;}
        @Override public void setAlpha(int alpha){paint.setAlpha(alpha);}@Override public void setColorFilter(ColorFilter filter){paint.setColorFilter(filter);}@Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }
}

