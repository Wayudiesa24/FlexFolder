package com.wayudiesa.flexfolder;
public class GridPolicyTest {
    public static void main(String[] args){
        GridPolicy.Result a=GridPolicy.calculate(120,120,false,0,0,false,4);
        check(a.cols==2&&a.rows==2&&a.visible==4&&!a.overflow,"2x2 fits four apps");
        GridPolicy.Result b=GridPolicy.calculate(120,120,false,0,0,false,8);
        check(b.visible==3&&b.overflow,"Overflow reserves one slot");
        GridPolicy.Result c=GridPolicy.calculate(180,120,false,0,0,false,6);
        check(c.cols==3&&c.rows==2&&c.visible==6,"Wider widget adds column");
        GridPolicy.Result d=GridPolicy.calculate(64,64,false,5,5,true,100);
        check(d.cols==1&&d.rows==1&&d.visible==0&&d.overflow,"Tiny widget remains openable");
        GridPolicy.Result e=GridPolicy.calculate(500,500,false,0,0,false,0);
        check(e.cols==1&&e.rows==1&&!e.overflow,"Empty widget shows setup tile");
        int cases=0;
        for(int w=48;w<=500;w+=13)for(int h=48;h<=500;h+=17)for(int n=0;n<=60;n++)for(int pref=0;pref<=5;pref++){
            GridPolicy.Result r=GridPolicy.calculate(w,h,true,pref,pref,true,n);
            check(r.cols>=1&&r.cols<=5&&r.rows>=1&&r.rows<=5&&r.visible>=0&&r.visible<=r.capacity&&r.visible<=n,"Grid bounds");
            check(!r.overflow||r.visible==r.capacity-1,"Overflow invariant");cases++;
        }
        System.out.println("Passed 5 targeted tests and "+cases+" grid invariant cases.");
    }
    static void check(boolean good,String message){if(!good)throw new AssertionError(message);}
}
