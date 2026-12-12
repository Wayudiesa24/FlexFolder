package com.wayudiesa.flexfolder;
/** Pure sizing policy, independently testable without an Android SDK. */
final class GridPolicy {
    static final class Result {
        final int cols,rows,capacity,visible; final boolean overflow,labels;
        Result(int c,int r,int count,boolean l){cols=c;rows=r;capacity=c*r;overflow=count>capacity;visible=overflow?capacity-1:Math.min(capacity,count);labels=l;}
    }
    static int clamp(int x,int min,int max){return Math.max(min,Math.min(x,max));}
    static Result calculate(int w,int h,boolean header,int preferredColumns,int preferredRows,boolean labels,int count){
        int availableH=Math.max(35,h-10-(header?22:0)), availableW=Math.max(35,w-10);
        int cols=clamp(preferredColumns==0?Math.round(availableW/56f):preferredColumns,1,5);
        int rows=clamp(preferredRows==0?Math.round(availableH/56f):preferredRows,1,5);
        cols=Math.min(cols,Math.max(1,availableW/30));rows=Math.min(rows,Math.max(1,availableH/(labels?39:30)));
        if(count==0){cols=1;rows=1;}
        return new Result(cols,rows,count,labels&&availableH/rows>=42&&availableW/cols>=44);
    }
}
