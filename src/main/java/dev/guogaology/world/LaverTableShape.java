package dev.guogaology.world;

/** Supports inset from the three corners of the real data triangle (no dummy apex row). */
public final class LaverTableShape {
    private LaverTableShape(){}
    public static int[][] legs(int rows){
        if(rows<3)throw new IllegalArgumentException("A generated table needs at least three rows");
        int back=rows-1,edge=back>=3?1:0;
        return new int[][]{{1,0},{back,edge},{back,back-edge}};
    }

    // Upright music boards stand on two inset posts. Very wide boards have an
    // extra pair under the middle of the sill. No music cell doubles as a post.
    static boolean uprightPost(int n,int col){
        int edge=Math.min(col,n-col);
        return edge==n/7 || n>=36 && edge==n*3/8;
    }
    public static int[][] supports(int n,boolean upright) {
        if(!upright)return legs(n);
        int[][] out=new int[n>=36?4:2][];
        int next=0;
        for(int col=0;col<=n;col++)if(uprightPost(n,col))out[next++]=new int[]{n,col};
        return out;
    }
}
