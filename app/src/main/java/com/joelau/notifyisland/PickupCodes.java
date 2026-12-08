package com.joelau.notifyisland;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Pure parser for pickup-code notifications and SMS. No Android or notification access here. */
final class PickupCodes {
    static final String KEY_PREFIX="pickup:";
    static final long TTL_MS=48L*60*60*1000;
    private static final Pattern STRONG=Pattern.compile(
            "取件码|取货码|提货码|取件号|取货号|提货号|柜机取件|驿站取件|快递柜取件|凭码取件|凭码领取|取件|快递已到|快递到达|快递到了|包裹已到|包裹到达|包裹到了|已到驿站|已到快递柜");
    private static final Pattern TOKEN=Pattern.compile(
            "(?<![0-9A-Za-z])("+
            "[0-9]{1,4}(?:-[0-9]{1,4}){1,3}"+
            "|[A-Za-z]-[0-9]{1,4}(?:-[0-9]{1,4}){1,2}"+
            "|[A-Za-z][0-9]{1,4}(?:-[0-9]{1,4}){1,2}"+
            "|[A-Za-z]{1,3}[0-9]{3,8}"+
            "|[0-9]{4,8}"+
            ")(?![0-9A-Za-z])");
    private static final Pattern STATION=Pattern.compile(
            "(菜鸟驿站|丰巢智能柜|丰巢|兔喜|妈妈驿站|快递超市|快递柜|智能柜|驿站)(?:[（(][^）)]{1,16}[）)])?");
    private static final Pattern CLEARED=Pattern.compile(
            "已取出|已取件|已领取|已签收|已失效|已过期|已取消|已作废|已使用|取件成功");
    private static final Pattern VERIFY=Pattern.compile("验证码|校验码|动态码|登录码|支付密码");

    static final class Match {
        final String code,station,courier; final boolean cleared;
        Match(String code,String station,boolean cleared,String courier){this.code=code;this.station=station;this.cleared=cleared;this.courier=courier;}
    }

    /** Known courier brands, keyed by the package that owns the notification when possible. */
    static String courierForPackage(String pkg){
        if(pkg==null)return null;
        if(pkg.equals("com.jingdong.app.mall")||pkg.startsWith("com.jd."))return "jd";
        if(pkg.startsWith("com.sf."))return "sf";
        if(pkg.startsWith("com.cainiao."))return "cainiao";
        if(pkg.startsWith("com.fengchao."))return "fengchao";
        if(pkg.startsWith("com.zto."))return "zto";
        if(pkg.startsWith("com.yto."))return "yto";
        if(pkg.startsWith("com.sto."))return "sto";
        if(pkg.startsWith("com.yunda."))return "yunda";
        if(pkg.startsWith("com.jt.")||pkg.startsWith("com.jtexpress"))return "jt";
        if(pkg.startsWith("com.deppon."))return "deppon";
        if(pkg.startsWith("com.chinapost.")||pkg.startsWith("com.ems."))return "ems";
        if(pkg.startsWith("com.tuxi."))return "tuxi";
        return null;
    }

    /** Preferred app package for a courier, so an SMS can borrow the installed app's official icon. */
    static String packageFor(String courier){
        if(courier==null)return null;
        return switch(courier){
            case "jd" -> "com.jingdong.app.mall";
            case "sf" -> "com.sf.activity";
            case "cainiao" -> "com.cainiao.wireless";
            case "fengchao" -> "com.fengchao.yidiantong";
            case "zto" -> "com.zto.assistant";
            case "yto" -> "com.yto.speed";
            case "sto" -> "com.sto.stoapp";
            case "yunda" -> "com.yunda.activity";
            case "jt" -> "com.jt.android";
            case "deppon" -> "com.deppon.app";
            case "ems" -> "com.chinapost.android";
            case "tuxi" -> "com.tuxi.android";
            default -> null;
        };
    }

    private static String detectCourier(String title,String body,String alt,String pkg){
        String byPackage=courierForPackage(pkg);
        if(byPackage!=null)return byPackage;
        String text=(title==null?"":title)+'\n'+(body==null?"":body)+'\n'+(alt==null?"":alt);
        String upper=text.toUpperCase(java.util.Locale.ROOT);
        if(text.contains("京东"))return "jd";
        if(text.contains("顺丰")||upper.contains("SF"))return "sf";
        if(text.contains("菜鸟"))return "cainiao";
        if(text.contains("丰巢"))return "fengchao";
        if(text.contains("中通")||upper.contains("ZTO"))return "zto";
        if(text.contains("圆通")||upper.contains("YTO"))return "yto";
        if(text.contains("申通")||upper.contains("STO"))return "sto";
        if(text.contains("韵达")||upper.contains("YUNDA"))return "yunda";
        if(text.contains("极兔")||upper.contains("J&T"))return "jt";
        if(text.contains("德邦"))return "deppon";
        if(upper.contains("EMS")||text.contains("邮政"))return "ems";
        if(text.contains("兔喜"))return "tuxi";
        return null;
    }

    static boolean isPickupKey(String key){return key!=null&&key.startsWith(KEY_PREFIX);}

    static Match parse(String title,String body,String alt,String label){
        String text=narrow((title==null?"":title)+'\n'+(body==null?"":body)+'\n'+(alt==null?"":alt));
        boolean named=STRONG.matcher(text).find();
        boolean placed=STATION.matcher(text).find();
        boolean cleared=CLEARED.matcher(text).find();
        // A removal notice often repeats only the code and "已取出", without saying "取件码".
        // It is still parsed; IslandHost only clears when this code matches the pinned one.
        if(!named&&!placed&&!cleared)return null;
        // A verification code is never a pickup code unless the text also names a pickup code.
        if(!named&&!placed&&VERIFY.matcher(text).find())return null;
        int bestScore=-1;String best=null;int bestPos=-1;
        Matcher token=TOKEN.matcher(text);
        while(token.find()){
            String candidate=token.group(1);
            if(!valid(candidate,text))continue;
            int distance=named?near(text,token.start(),token.end()):0;
            if(distance>42)continue;
            int score=(candidate.contains("-")?5:2)
                    +(candidate.replace("-","").length()>=6?2:0)
                    +(distance<=12?6:distance<=24?4:1)
                    +(STATION.matcher(text).find()?2:0);
            if(score>bestScore){bestScore=score;best=candidate;bestPos=token.start();}
        }
        if(best==null)return null;
        best=best.toUpperCase(java.util.Locale.ROOT);
        String courier=detectCourier(title,body,alt,label);
        if(cleared)return new Match(best,null,true,courier);
        String station=null;
        Matcher sm=STATION.matcher(text);
        if(sm.find())station=sm.group().trim();
        if(station!=null&&station.length()>30)station=station.substring(0,30);
        return new Match(best,station,false,courier);
    }

    private static boolean valid(String candidate,String text){
        String digits=candidate.replace("-","").replaceAll("[A-Za-z]","");
        int n=digits.length();
        if(n<4||n>8)return false;
        // Never mistake a phone number, waybill, order number or date for a pickup code.
        if(digits.matches("1[3-9][0-9]{9}")||digits.length()>=10)return false;
        if(candidate.matches("20[0-9]{2}-[0-9]{1,2}-[0-9]{1,2}"))return false;
        if(candidate.matches("[0-9]{4}")&&text.matches("(?s).*\\b(19|20)[0-9]{2}\\s*年.*"))return false;
        return true;
    }

    private static int near(String text,int start,int end){
        int best=Integer.MAX_VALUE;
        Matcher kw=STRONG.matcher(text);
        while(kw.find()){
            int d=kw.start()>=end?kw.start()-end:start>=kw.end()?start-kw.end():0;
            if(d<best)best=d;
        }
        return best;
    }

    private static String narrow(String s){
        StringBuilder out=new StringBuilder(s.length());
        for(int i=0;i<s.length();i++){
            char c=s.charAt(i);
            if(c>='０'&&c<='９')c=(char)('0'+(c-'０'));
            else if(c=='－')c='-';
            else if(c=='：')c=':';
            else if(c=='\u00a0')c=' ';
            out.append(c);
        }
        return out.toString();
    }
}
