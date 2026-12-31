package org.urmila.nudge;
import java.io.FileInputStream;

public class Check {
    static boolean run(Session s,int x) {
        for (int i=1;i<=3;i++) {
            long t=60000L*i+10000;
            s.pose(t,x,-1000,0);
            s.minute(t,0.9,0.47);
            int reply=s.pose(t+100,x,-1000,0);
            if (i<3) assert reply==0;
            if (i==3 && reply>0) {
                assert s.pose(t+200,x,-1000,reply)==0;
                return true;
            }
        }
        return false;
    }
    public static void main(String[] args) throws Exception {
        Snore m=new Snore(new FileInputStream("android/assets/snore.bin"));
        assert m.cut>0.47 && m.cut<0.48;
        double quiet=m.score(new short[48000*60]);
        assert quiet<m.cut;
        assert run(new Session(true),0);
        assert !run(new Session(false),0);
        assert !run(new Session(true),-532);
        assert !run(new Session(true),1192);
        Session s=new Session(true);
        assert !s.test(100);
        s.pose(1000,0,-980,0);
        assert s.test(1200);
        assert s.roll(7000)==null;
        assert s.pose(12000,0,-980,0)==0;
        Snore.Rule r=new Snore.Rule();
        for (int i=1;i<=180;i++) {
            boolean fire=r.step(10000+60000L*i,true,i%10!=0,3,45,0,3);
            assert fire==(i==3 || i==48 || i==93) : i;
        }
        System.out.println("Checks passed. Silence score "+quiet);
    }
}
