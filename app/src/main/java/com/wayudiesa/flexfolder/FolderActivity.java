package com.wayudiesa.flexfolder;
import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.*;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
public class FolderActivity extends Activity {
    private int id;
    @Override public void onCreate(Bundle b){super.onCreate(b);id=getIntent().getIntExtra(FolderWidget.ID,AppWidgetManager.INVALID_APPWIDGET_ID);if(id==AppWidgetManager.INVALID_APPWIDGET_ID)finish();}
    @Override public void onResume(){super.onResume();if(isFinishing())return;FolderData f=FolderData.load(this,id);LinearLayout outer=Ui.column(this);Ui.padding(outer,18);LinearLayout title=Ui.row(this);LinearLayout words=Ui.column(this);Ui.heading(words,f.name,f.apps.size()+" apps");title.addView(words,new LinearLayout.LayoutParams(0,-2,1));title.addView(Ui.button(this,"Edit",()->startActivity(FolderWidget.edit(this,id))));outer.addView(title);
        ScrollView scroll=new ScrollView(this);LinearLayout grid=Ui.column(this);scroll.addView(grid);outer.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));AppCatalog.IconPack pack=new AppCatalog.IconPack(this,f.pack);int cols=Math.max(3,Math.min(6,getResources().getConfiguration().screenWidthDp/88));
        for(int start=0;start<f.apps.size();start+=cols){LinearLayout row=Ui.row(this);for(int x=0;x<cols;x++){int index=start+x;LinearLayout cell=Ui.column(this);cell.setGravity(Gravity.CENTER);Ui.padding(cell,6);row.addView(cell,new LinearLayout.LayoutParams(0,Ui.dp(this,94),1));if(index>=f.apps.size())continue;
            String key=f.apps.get(index);AppCatalog.Entry e=AppCatalog.entry(this,key);ImageView icon=new ImageView(this);icon.setImageDrawable(pack.icon(e));icon.setScaleType(ImageView.ScaleType.FIT_CENTER);cell.addView(icon,new LinearLayout.LayoutParams(Ui.dp(this,48),Ui.dp(this,48)));TextView name=Ui.text(this,e.label,12,false);name.setMaxLines(2);name.setGravity(Gravity.CENTER);cell.addView(name);cell.setContentDescription(e.label);cell.setOnClickListener(v->{try{Intent launch=AppCatalog.launch(key);if(launch==null)throw new ActivityNotFoundException();startActivity(launch);finish();}catch(Exception ex){Toast.makeText(this,"App is no longer available. Edit this folder to remove it.",Toast.LENGTH_LONG).show();}});}
            grid.addView(row);}
        if(f.apps.isEmpty())grid.addView(Ui.hint(this,"This folder is empty. Tap Edit to add apps."));outer.addView(Ui.button(this,"Close",this::finish));setContentView(outer);}
}
