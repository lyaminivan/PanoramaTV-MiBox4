package com.gathin.tvhome;

import android.content.Intent;
import io.github.nottoobright.koipond.PondView;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=28,qualifiers="w960dp-h540dp-land-television-xhdpi")
public class MediaTest {
    @Test public void pondPreviewUsesLocalRendererAndLeavesDefaultUntouched(){
        var ctx=RuntimeEnvironment.getApplication();
        var intent=new Intent(ctx,ClockActivity.class).putExtra("preview",Saver.POND);
        try(var controller=Robolectric.buildActivity(ClockActivity.class,intent).setup()){
            var activity=controller.get();
            assertTrue(activity.renderer instanceof PondView);
            assertNull(activity.slides);
            assertEquals(Saver.PLACES,new Saver(ctx).selected());
            controller.pause();
            assertTrue(activity.isFinishing());
        }
    }

    @Test public void everyBundledAlbumAndLivePosterIsAvailable() throws Exception {
        var ctx=RuntimeEnvironment.getApplication();
        var saver=new Saver(ctx);
        var scenes=new java.util.HashSet<Integer>();
        for(int scene:Saver.GRID){
            assertTrue(scenes.add(scene));
            assertFalse(saver.title(scene).isEmpty());
            if(scene==Saver.CALENDAR||scene==Saver.ORRERY)continue; // Date-based or drawn on demand.
            int[] ids=Saver.photos(scene)?Saver.album(scene):new int[]{scene*10};
            for(int id:ids){
                String file=Saver.file(id/10,id%10);
                try(var in=ctx.getAssets().open(file)){
                    assertTrue(file,in.read()!=-1);
                }
            }
        }
        assertEquals(ctx.getResources().getStringArray(R.array.pano_saver_titles).length,scenes.size());
    }

    @Test public void unavailableSceneFallsBackToPlaces(){
        var saver=new Saver(RuntimeEnvironment.getApplication());
        for(int id:new int[]{-1,5,11,Integer.MAX_VALUE}){
            saver.prefs.edit().putInt("defaultScene",id).apply();
            assertEquals(Saver.PLACES,saver.selected());
            assertEquals(Saver.PLACES,Saver.resolve(id));
        }
    }

    @Test public void savedIdsSurviveTheGalleryChange(){
        var saver=new Saver(RuntimeEnvironment.getApplication());
        assertArrayEquals(new int[]{9,10,0,1,2,3,4,6,7,8},Saver.GRID);
        for(int id:Saver.GRID){
            saver.prefs.edit().putInt("defaultScene",id).apply();
            assertEquals(id,saver.selected());
        }
        assertEquals("By calendar",saver.title(10));
        assertEquals("Winter cabin",saver.title(8));
    }
}
