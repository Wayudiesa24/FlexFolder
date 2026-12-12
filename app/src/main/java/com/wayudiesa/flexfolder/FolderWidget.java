package com.wayudiesa.flexfolder;
import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.content.res.Configuration;
import android.os.Bundle;
import android.net.Uri;
import android.view.View;
import android.widget.RemoteViews;
public class FolderWidget extends AppWidgetProvider {
    static final String ID=AppWidgetManager.EXTRA_APPWIDGET_ID;
    static int clamp(int n,int min,int max){return Math.max(min,Math.min(max,n));}
    static Intent edit(Context c,int id){return new Intent(c,ConfigActivity.class).putExtra(ID,id).putExtra("edit",true);}
    static PendingIntent action(Context c,Intent i,int id,String key) {
        i.setData(Uri.parse("flexfolder://widget/"+id+"/"+Uri.encode(key)));
        return PendingIntent.getActivity(c,0,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    }
    static PendingIntent appAction(Context c,String key,int id){
        Intent launch=AppCatalog.launch(key); if(launch==null)return action(c,edit(c,id),id,"edit");
        return PendingIntent.getActivity(c,31*id+key.hashCode(),launch,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    }
    @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){for(int id:ids)update(c,m,id,m.getAppWidgetOptions(id));}
    @Override public void onAppWidgetOptionsChanged(Context c,AppWidgetManager m,int id,Bundle b){update(c,m,id,b);}
    @Override public void onDeleted(Context c,int[] ids){for(int id:ids)FolderData.remove(c,id);}
    @Override public void onRestored(Context c,int[] oldIds,int[] newIds){for(int i=0;i<Math.min(oldIds.length,newIds.length);i++){FolderData.load(c,oldIds[i]).save(c,newIds[i]);if(oldIds[i]!=newIds[i])FolderData.remove(c,oldIds[i]);}}
    static void update(Context c,AppWidgetManager m,int id,Bundle b){
        FolderData f=FolderData.load(c,id);
        int minW=b.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,120), maxW=b.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH,minW);
        int minH=b.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT,120), maxH=b.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT,minH);
        boolean landscape=c.getResources().getConfiguration().orientation==Configuration.ORIENTATION_LANDSCAPE;
        int w=Math.max(48,landscape?maxW:minW), h=Math.max(48,landscape?minH:maxH);
        if(minW!=maxW||minH!=maxH){
            RemoteViews land=render(c,id,f,Math.max(48,maxW),Math.max(48,minH));
            RemoteViews port=render(c,id,f,Math.max(48,minW),Math.max(48,maxH));
            m.updateAppWidget(id,new RemoteViews(land,port));
        }else m.updateAppWidget(id,render(c,id,f,w,h));
    }
    private static RemoteViews render(Context c,int id,FolderData f,int w,int h){
        int layout=R.layout.widget_glass;
        switch(f.theme){case "dark":layout=R.layout.widget_dark;break;case "light":layout=R.layout.widget_light;break;case "clear":layout=R.layout.widget_clear;break;case "blue":layout=R.layout.widget_blue;break;}
        RemoteViews root=new RemoteViews(c.getPackageName(),layout);
        PendingIntent edit=action(c,edit(c,id),id,"edit"), open=action(c,new Intent(c,FolderActivity.class).putExtra(ID,id),id,"open");
        int text=f.darkText?0xff202532:0xffffffff;
        boolean header=f.header&&h>=84;
        root.setViewVisibility(R.id.folder_header,header?View.VISIBLE:View.GONE);
        root.setTextViewText(R.id.folder_header,f.name+"  ›");root.setTextColor(R.id.folder_header,text);root.setOnClickPendingIntent(R.id.folder_header,open);
        root.setOnClickPendingIntent(R.id.widget_root,f.apps.isEmpty()?edit:open);
        root.removeAllViews(R.id.folder_rows);
        GridPolicy.Result g=GridPolicy.calculate(w,h,header,f.columns,f.rows,f.labels,f.apps.size());
        int cols=g.cols, rows=g.rows, capacity=g.capacity, visible=g.visible;
        boolean overflow=g.overflow, labels=g.labels;
        AppCatalog.IconPack pack=new AppCatalog.IconPack(c,f.pack);
        for(int y=0;y<rows;y++){
            RemoteViews row=new RemoteViews(c.getPackageName(),R.layout.widget_row);
            for(int x=0;x<cols;x++){
                int pos=y*cols+x;
                if(pos<visible){
                    String key=f.apps.get(pos);AppCatalog.Entry e=AppCatalog.entry(c,key);
                    RemoteViews cell=new RemoteViews(c.getPackageName(),R.layout.widget_cell);
                    cell.setImageViewBitmap(R.id.cell_icon,AppCatalog.bitmap(pack.icon(e),72));
                    setupCell(cell,e.label,labels,text,appAction(c,key,id));row.addView(R.id.row_cells,cell);
                }else if((overflow&&pos==capacity-1)||(f.apps.isEmpty()&&pos==0)){
                    RemoteViews cell=new RemoteViews(c.getPackageName(),R.layout.widget_cell);
                    cell.setImageViewResource(R.id.cell_icon,f.apps.isEmpty()?R.drawable.ic_folder:R.drawable.ic_more);
                    setupCell(cell,f.apps.isEmpty()?"Set up":"+"+(f.apps.size()-visible),labels||f.apps.isEmpty(),text,f.apps.isEmpty()?edit:open);row.addView(R.id.row_cells,cell);
                }else row.addView(R.id.row_cells,new RemoteViews(c.getPackageName(),R.layout.widget_blank));
            }
            root.addView(R.id.folder_rows,row);
        }
        return root;
    }
    private static void setupCell(RemoteViews cell,String label,boolean show,int color,PendingIntent intent){
        cell.setTextViewText(R.id.cell_label,label);cell.setTextColor(R.id.cell_label,color);cell.setViewVisibility(R.id.cell_label,show?View.VISIBLE:View.GONE);
        cell.setContentDescription(R.id.cell_root,label);cell.setOnClickPendingIntent(R.id.cell_root,intent);
    }
}
