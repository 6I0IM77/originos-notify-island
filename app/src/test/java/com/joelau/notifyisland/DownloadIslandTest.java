package com.joelau.notifyisland;

import android.app.Notification;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=35,application=android.app.Application.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class DownloadIslandTest {
    private Context context(){return RuntimeEnvironment.getApplication();}
    private LinearLayout layout(LinearLayout row,int width,int height){
        row.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height,View.MeasureSpec.EXACTLY));
        row.layout(0,0,width,height);return row;
    }
    @Test public void parsesDeterminateAndIndeterminateProgressOnlyWhileActive(){
        Bundle extras=new Bundle();
        extras.putInt(Notification.EXTRA_PROGRESS_MAX,100);
        extras.putInt(Notification.EXTRA_PROGRESS,45);
        extras.putBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE,false);
        DownloadStatus status=DownloadStatus.parse(extras);
        assertNotNull(status);assertEquals(45,status.progress);assertEquals(100,status.max);
        assertEquals(45,status.percent());assertEquals("45%",status.text());

        extras.putInt(Notification.EXTRA_PROGRESS,100);
        assertNull("finished progress is not downloading",DownloadStatus.parse(extras));
        extras.putInt(Notification.EXTRA_PROGRESS,101);
        assertNull(DownloadStatus.parse(extras));

        Bundle unknown=new Bundle();
        unknown.putBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE,true);
        DownloadStatus waiting=DownloadStatus.parse(unknown);
        assertNotNull(waiting);assertTrue(waiting.indeterminate);assertEquals("下载中",waiting.text());
        assertEquals(0,waiting.percent());

        assertNull(DownloadStatus.parse(null));
        assertNull(DownloadStatus.parse(new Bundle()));
        Bundle textOnly=new Bundle();textOnly.putString(Notification.EXTRA_TEXT,"downloading");
        assertNull("a plain text notification is not a progress bar",DownloadStatus.parse(textOnly));
    }
    @Test public void percentIsRoundedAndCappedBeforeCompletion(){
        assertEquals(0,DownloadStatus.percent(0,100,false));
        assertEquals(33,DownloadStatus.percent(1,3,false));
        assertEquals(99,DownloadStatus.percent(999,1000,false));
        assertEquals(100,DownloadStatus.percent(100,100,false));
        assertEquals(0,DownloadStatus.percent(5,0,false));
    }
    private LinearLayout half(String title,boolean left,int progress,boolean indeterminate)throws Exception{
        return MessageViews.half(context(),310,70,left,"com.example.browser",title,"45%",null,
                MessageDisplay.CONTENT,null,()->0,null,false,progress,indeterminate);
    }
    @Test public void rightHalfShowsRingAndPercentWithStableWidth()throws Exception{
        LinearLayout row=layout(half("电影.mkv",false,45,false),310,70);
        assertEquals(2,row.getChildCount());
        assertTrue(row.getChildAt(0) instanceof MessageViews.ProgressRingView);
        assertTrue(row.getChildAt(1) instanceof MessageViews.DownloadPercent);
        MessageViews.ProgressRingView ring=(MessageViews.ProgressRingView)row.getChildAt(0);
        TextView pct=(TextView)row.getChildAt(1);
        assertEquals(45,ring.getProgress());assertFalse(ring.isIndeterminate());
        assertEquals("45%",pct.getText().toString());
        int ringWidth=ring.getWidth(),percentWidth=pct.getWidth();
        assertTrue(ringWidth>0);assertTrue(percentWidth>0);
        assertTrue(ring.getRight()<=pct.getLeft());
        assertTrue(pct.getRight()<=row.getWidth()-row.getPaddingRight());

        ring.setProgress(88,false);pct.setProgress(88,false);
        assertEquals(88,ring.getProgress());assertEquals("88%",pct.getText().toString());
        layout(row,310,70);
        assertEquals("progress updates must not change the capsule layout",ringWidth,ring.getWidth());
        assertEquals(percentWidth,pct.getWidth());

        ring.setProgress(0,true);pct.setProgress(0,true);
        assertTrue(ring.isIndeterminate());assertEquals("下载中",pct.getText().toString());
        layout(row,310,70);
        assertEquals(ringWidth,ring.getWidth());assertEquals(percentWidth,pct.getWidth());
        assertTrue(row.getContentDescription().toString().contains("正在下载"));
    }
    private LinearLayout rightWithToggles(boolean ring,boolean percent)throws Exception{
        return MessageViews.half(context(),310,70,false,"com.example.browser","浏览器","45%",null,
                MessageDisplay.CONTENT,null,()->0,null,false,45,false,ring,percent);
    }
    @Test public void ringAndPercentCanBeToggledIndependently()throws Exception{
        LinearLayout ringOnly=layout(rightWithToggles(true,false),310,70);
        assertEquals(1,ringOnly.getChildCount());
        assertTrue(ringOnly.getChildAt(0) instanceof MessageViews.ProgressRingView);
        LinearLayout percentOnly=layout(rightWithToggles(false,true),310,70);
        assertEquals(1,percentOnly.getChildCount());
        assertTrue(percentOnly.getChildAt(0) instanceof MessageViews.DownloadPercent);
        assertEquals("45%",((TextView)percentOnly.getChildAt(0)).getText().toString());
        LinearLayout neither=layout(rightWithToggles(false,false),310,70);
        assertEquals(1,neither.getChildCount());
        assertTrue(neither.getChildAt(0) instanceof MessageViews.TextSlot);
        assertTrue(((TextView)neither.getChildAt(0)).getText().toString().startsWith("下载中"));

        int h=70;
        int both=MessageViews.downloadHalfWidth(context(),1080,100,h,"浏览器",false,false,
                MessageViews.DEFAULT_FIXED_WIDTH,true,true);
        int ring=MessageViews.downloadHalfWidth(context(),1080,100,h,"浏览器",false,false,
                MessageViews.DEFAULT_FIXED_WIDTH,true,false);
        int pct=MessageViews.downloadHalfWidth(context(),1080,100,h,"浏览器",false,false,
                MessageViews.DEFAULT_FIXED_WIDTH,false,true);
        int none=MessageViews.downloadHalfWidth(context(),1080,100,h,"浏览器",false,false,
                MessageViews.DEFAULT_FIXED_WIDTH,false,false);
        assertTrue(both>ring);assertTrue(both>pct);assertTrue(ring>0);assertTrue(pct>0);assertTrue(none>0);
    }
    @Test public void leftHalfShowsFileTitleAndAdaptiveWidthReservesRing(){
        try{
            LinearLayout left=layout(half("电影.mkv",true,45,false),310,70);
            assertEquals(2,left.getChildCount());
            assertTrue(left.getChildAt(0) instanceof IslandIconView);
            assertTrue(left.getChildAt(1) instanceof TextView);
            assertEquals("电影.mkv",((TextView)left.getChildAt(1)).getText().toString());

            int h=70;
            int right=MessageViews.downloadHalfWidth(context(),1080,100,h,"电影.mkv",false,false,MessageViews.DEFAULT_FIXED_WIDTH);
            assertTrue(right>=MessageViews.ringSize(h)+MessageViews.percentWidth(context(),h));
            int leftWidth=MessageViews.downloadHalfWidth(context(),1080,100,h,"电影.mkv",false,true,MessageViews.DEFAULT_FIXED_WIDTH);
            assertTrue(leftWidth>h);
            int fixed=MessageViews.downloadHalfWidth(context(),1080,100,h,"电影.mkv",true,false,MessageViews.DEFAULT_FIXED_WIDTH);
            assertEquals(MessageViews.fixedIslandWidth(1080,100,h,MessageViews.DEFAULT_FIXED_WIDTH),fixed);
        }catch(Exception e){throw new AssertionError(e);}
    }
}