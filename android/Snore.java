package org.urmila.nudge;

import java.io.*;
import java.util.*;

/** Snoring from one minute of sound: 243 features, followed by the bundled forest. */
class Snore {
    static final int T=1200,G=7;
    private static final int[][] B={{0,1},{1,3},{2,7},{7,15},{8,11},{11,15},{0,16}};
    final double cut;
    private final double[] fir;
    private final short[][] feature;
    private final double[][] threshold;
    private final int[][] left,right;
    private final float[][] value;
    private final double[] cos=new double[800],sin=new double[800],window=new double[800];
    private final ArrayDeque<double[]> before=new ArrayDeque<>();

    Snore(InputStream raw) throws IOException {
        DataInputStream in=new DataInputStream(new BufferedInputStream(raw,1<<16));
        cut=in.readDouble();
        fir=new double[in.readInt()];
        for (int i=0;i<fir.length;i++) fir[i]=in.readDouble();
        int n=in.readInt();
        feature=new short[n][]; threshold=new double[n][]; left=new int[n][]; right=new int[n][]; value=new float[n][];
        for (int t=0;t<n;t++) {
            int k=in.readInt();
            feature[t]=new short[k]; threshold[t]=new double[k]; left[t]=new int[k]; right[t]=new int[k]; value[t]=new float[k];
            for (int i=0;i<k;i++) {
                feature[t][i]=in.readShort(); threshold[t][i]=in.readDouble();
                left[t][i]=in.readInt(); right[t][i]=in.readInt(); value[t][i]=in.readFloat();
            }
        }
        in.close();
        for (int i=0;i<800;i++) {
            cos[i]=Math.cos(2*Math.PI*i/800); sin[i]=-Math.sin(2*Math.PI*i/800);
            window[i]=.5-.5*Math.cos(2*Math.PI*i/799);
        }
    }
    void forget() { before.clear(); }

    /** Chance of snoring in the last of a run of consecutive minutes. pcm is 60 s at 48 or 16 kHz. */
    double score(short[] pcm) {
        double[] now=features(envelope(pcm)),x=new double[now.length*3];
        for (int i=0;i<now.length;i++) {
            double sum=now[i],top=now[i];
            Iterator<double[]> p=before.iterator();
            for (int k=0;k<2;k++) { double v=p.hasNext()?p.next()[i]:now[i]; sum+=v; top=Math.max(top,v); }
            x[i]=now[i]; x[now.length+i]=sum/3; x[2*now.length+i]=top;
        }
        before.addFirst(now);
        if (before.size()>2) before.removeLast();
        double all=0;
        for (int t=0;t<feature.length;t++) {
            int i=0;
            while (left[t][i]>=0) i=(float)x[feature[t][i]]<=threshold[t][i]?left[t][i]:right[t][i];
            all+=value[t][i];
        }
        return all/feature.length;
    }

    private double[][] envelope(short[] pcm) {
        double[] x=new double[960000];
        if (pcm.length==960000) for (int i=0;i<x.length;i++) x[i]=pcm[i];
        else {
            int half=fir.length/2;
            for (int k=0;k<x.length;k++) {
                double s=0;
                for (int j=0,at=3*k+half;j<fir.length;j++,at--) if (at>=0 && at<pcm.length) s+=fir[j]*pcm[at];
                x[k]=s;
            }
        }
        double[][] e=new double[T][16];
        double[] in=new double[800],re=new double[800],im=new double[800];
        for (int t=0;t<T;t++) {
            for (int i=0;i<800;i++) in[i]=x[t*800+i]*window[i];
            fft(in,0,1,re,im,0,800);
            for (int b=0;b<16;b++) {
                double s=0;
                for (int i=b*25;i<b*25+25;i++) s+=re[i]*re[i]+im[i]*im[i];
                e[t][b]=10*Math.log10(1+s/25);
            }
        }
        return e;
    }
    private void fft(double[] in,int at,int step,double[] re,double[] im,int o,int n) {
        if (n==1) { re[o]=in[at]; im[o]=0; return; }
        int p=n%2==0?2:5,m=n/p,w=800/n;
        for (int i=0;i<p;i++) fft(in,at+i*step,step*p,re,im,o+i*m,m);
        double[] a=new double[p],b=new double[p];
        for (int k=0;k<m;k++) {
            for (int i=0;i<p;i++) { a[i]=re[o+i*m+k]; b[i]=im[o+i*m+k]; }
            for (int q=0;q<p;q++) {
                double r=0,s=0;
                for (int i=0;i<p;i++) {
                    int z=(int)((long)i*(k+q*m)*w%800);
                    r+=a[i]*cos[z]-b[i]*sin[z]; s+=a[i]*sin[z]+b[i]*cos[z];
                }
                re[o+q*m+k]=r; im[o+q*m+k]=s;
            }
        }
    }

    private static double pct(double[] sorted,double p) {
        double at=(sorted.length-1)*p/100; int i=(int)at;
        return i+1<sorted.length?sorted[i]+(sorted[i+1]-sorted[i])*(at-i):sorted[i];
    }
    private static double median(double[] v) { double[] s=v.clone(); Arrays.sort(s); return pct(s,50); }

    private static double[] features(double[][] x) {
        double[][] z=new double[16][T],e=new double[G][T],u=new double[G][T];
        for (int b=0;b<16;b++) {
            for (int t=0;t<T;t++) z[b][t]=x[t][b];
            double m=median(z[b]);
            for (int t=0;t<T;t++) z[b][t]-=m;
        }
        double[] f=new double[81],mean=new double[91],norm=new double[G];
        double[][] r2=new double[G][91];
        for (int g=0;g<G;g++) {
            double[] abs=new double[T];
            for (int t=0;t<T;t++) {
                double s=0;
                for (int b=B[g][0];b<B[g][1];b++) s+=z[b][t];
                e[g][t]=s/(B[g][1]-B[g][0]); abs[t]=Math.abs(e[g][t]);
            }
            double scale=.3+median(abs),avg=0;
            for (int t=0;t<T;t++) { u[g][t]=Math.max(-4,Math.min(10,e[g][t]/scale)); avg+=u[g][t]/T; }
            for (int t=0;t<T;t++) { u[g][t]-=avg; norm[g]+=u[g][t]*u[g][t]; }
            double[] ac=new double[421];
            for (int l=0;l<=420;l++) {
                double s=0;
                for (int t=0;t+l<T;t++) s+=u[g][t]*u[g][t+l];
                ac[l]=s/Math.max(norm[g],1e-8);
            }
            double best1=-9,best2=-9; int k=0;
            for (int i=0;i<91;i++) {
                int l=50+i;
                r2[g][i]=ac[l]+.6*ac[2*l]+.3*ac[3*l];
                mean[i]+=r2[g][i]/G;
                best1=Math.max(best1,ac[l]);
                if (r2[g][i]>best2) { best2=r2[g][i]; k=i; }
            }
            f[g]=best1; f[G+g]=best2; f[2*G+g]=k/20.; f[3*G+g]=ac[3]; f[4*G+g]=ac[10];
            double[] s=e[g].clone(); Arrays.sort(s);
            double[] q={pct(s,80),pct(s,90),pct(s,95),pct(s,99)};
            for (int i=0;i<4;i++) f[(5+i)*G+g]=q[i];
            int on=0,flips=0; boolean was=false;
            for (int t=0;t<T;t++) {
                boolean is=e[g][t]>.5*q[2];
                if (is) on++;
                if (t>0 && is!=was) flips++;
                was=is;
            }
            f[9*G+g]=on/(double)T; f[10*G+g]=flips/2.;
        }
        f[77]=-9; for (double v:mean) f[77]=Math.max(f[77],v);
        int[][] pair={{1,3},{3,5},{0,3}};
        for (int i=0;i<3;i++) {
            double s=0;
            for (int t=0;t<T;t++) s+=u[pair[i][0]][t]*u[pair[i][1]][t];
            f[78+i]=s/(Math.sqrt(norm[pair[i][0]])*Math.sqrt(norm[pair[i][1]])+1e-6);
        }
        for (int i=0;i<f.length;i++) if (Double.isNaN(f[i])) f[i]=0;
        return f;
    }

    /** Nudge policy. Times in ms; called once per judged minute with the minute's end. */
    static class Rule {
        long start,last=Long.MIN_VALUE/2,valid=last,until=last;
        int tries;
        final List<Long> events=new ArrayList<>();
        int minutes(long now) { return start==0?0:(int)((now-start+5000)/60000); }
        boolean step(long now,boolean snore,boolean back,int wait,int cool,int retry,int cap) {
            if (now-last>65000) start=0;
            last=now;
            if (!snore || !back) { start=0; if (!back) tries=0; return false; }
            if (now-valid>120000) tries=0;
            valid=now;
            if (start==0) start=now-60000;
            if (now-start+5000<wait*60000L || events.size()>=cap || now<until || tries>retry) return false;
            events.add(now); tries++; until=now+cool*60000L;
            return true;
        }
    }
}
