package com.yojh454.xogame;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private final Button[] cells = new Button[9];
    private final char[] board = new char[9];
    private TextView status, score;
    private String level = "سهل";
    private boolean playerTurn = true, gameOver = false;
    private int wins=0, draws=0, losses=0;
    private LinearLayout root;
    private final Random random = new Random();

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(18,38,56));
        getWindow().setNavigationBarColor(Color.rgb(18,38,56));
        build(); reset();
    }
    private TextView text(String s,int size,int color) {
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER); return t;
    }
    private void build() {
        root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER); root.setPadding(20,18,20,18); root.setBackgroundColor(Color.rgb(18,38,56));
        setContentView(root);
        TextView title=text("لعبة أكس أو",30,Color.WHITE); title.setTypeface(null,Typeface.BOLD);
        root.addView(title,new LinearLayout.LayoutParams(-1,58));
        root.addView(text("اختر مستوى الصعوبة",16,Color.LTGRAY),new LinearLayout.LayoutParams(-1,40));
        LinearLayout levels=new LinearLayout(this); levels.setGravity(Gravity.CENTER);
        for(String l:new String[]{"سهل","متوسط","صعب"}) {
            Button b=button(l); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,48,1); p.setMargins(4,4,4,10); levels.addView(b,p);
            b.setOnClickListener(v->{level=l; reset();});
        }
        root.addView(levels);
        status=text("دورك الآن",19,Color.WHITE); root.addView(status,new LinearLayout.LayoutParams(-1,48));
        GridLayout grid=new GridLayout(this); grid.setColumnCount(3); grid.setRowCount(3);
        for(int i=0;i<9;i++) {
            final int n=i; Button b=button(""); b.setTextSize(38); b.setTypeface(null,Typeface.BOLD);
            b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(235,242,248)));
            GridLayout.LayoutParams p=new GridLayout.LayoutParams(); p.width=0; p.height=0;
            p.columnSpec=GridLayout.spec(i%3,1f); p.rowSpec=GridLayout.spec(i/3,1f); p.setMargins(5,5,5,5);
            grid.addView(b,p); cells[i]=b; b.setOnClickListener(v->play(n));
        }
        LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(-1,0,1); gp.setMargins(0,8,0,8); root.addView(grid,gp);
        score=text("فوزك: 0   تعادل: 0   خسارة: 0",16,Color.WHITE); root.addView(score,new LinearLayout.LayoutParams(-1,42));
        Button again=button("لعبة جديدة"); root.addView(again,new LinearLayout.LayoutParams(-1,52)); again.setOnClickListener(v->reset());
        root.addView(text("أنت X  •  الكمبيوتر O",14,Color.LTGRAY),new LinearLayout.LayoutParams(-1,34));
    }
    private Button button(String s) {
        Button b=new Button(this); b.setText(s); b.setTextSize(16); b.setAllCaps(false);
        b.setTextColor(Color.rgb(18,38,56));
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(65,190,170)));
        return b;
    }
    private void reset() {
        Arrays.fill(board,' '); playerTurn=true; gameOver=false;
        for(Button b:cells){b.setText("");b.setEnabled(true);b.setTextColor(Color.rgb(18,38,56));}
        status.setText("المستوى: "+level+" — دورك (X)");
        updateScore();
    }
    private void play(int i) {
        if(gameOver || !playerTurn || board[i]!=' ') return;
        move(i,'X'); if(checkGameEnd()) return;
        playerTurn=false; status.setText("يفكر الكمبيوتر…");
        new android.os.Handler().postDelayed(()->{
            int m=computerMove(); if(m>=0)move(m,'O'); checkGameEnd(); playerTurn=true;
        },350);
    }
    private void move(int i,char c) { board[i]=c; cells[i].setText(String.valueOf(c)); cells[i].setTextColor(c=='X'?Color.rgb(25,115,190):Color.rgb(210,105,55)); }
    private boolean checkGameEnd() {
        char w=winner();
        if(w!=' ') {
            gameOver=true;
            if(w=='X'){wins++;status.setText("مبروك! لقد فزت 🎉");}
            else {losses++;status.setText("فاز الكمبيوتر. حاول مرة أخرى!");}
            disable(); updateScore(); return true;
        }
        for(char c:board) if(c==' ') return false;
        gameOver=true; draws++; status.setText("تعادل! أحسنت اللعب."); disable(); updateScore(); return true;
    }
    private void updateScore(){score.setText("فوزك: "+wins+"   تعادل: "+draws+"   خسارة: "+losses);}
    private void disable(){for(Button b:cells)b.setEnabled(false);}
    private char winner() {
        int[][] lines={{0,1,2},{3,4,5},{6,7,8},{0,3,6},{1,4,7},{2,5,8},{0,4,8},{2,4,6}};
        for(int[] a:lines) if(board[a[0]]!=' '&&board[a[0]]==board[a[1]]&&board[a[1]]==board[a[2]])return board[a[0]];
        return ' ';
    }
    private int computerMove() {
        ArrayList<Integer> empty=new ArrayList<>(); for(int i=0;i<9;i++)if(board[i]==' ')empty.add(i);
        if(empty.isEmpty())return -1;
        if(level.equals("سهل"))return empty.get(random.nextInt(empty.size()));
        if(level.equals("متوسط")) {
            for(int i:empty){board[i]='O';if(winner()=='O'){board[i]=' ';return i;}board[i]=' ';}
            for(int i:empty){board[i]='X';if(winner()=='X'){board[i]=' ';return i;}board[i]=' ';}
            if(board[4]==' ')return 4;
            return empty.get(random.nextInt(empty.size()));
        }
        int best=-2, choice=empty.get(0);
        for(int i:empty){board[i]='O';int val=minimax(false,0);board[i]=' ';if(val>best){best=val;choice=i;}}
        return choice;
    }
    private int minimax(boolean max,int depth) {
        char w=winner(); if(w=='O')return 10-depth; if(w=='X')return depth-10;
        boolean full=true;for(char c:board)if(c==' '){full=false;break;}if(full)return 0;
        int best=max?-100:100;
        for(int i=0;i<9;i++)if(board[i]==' '){board[i]=max?'O':'X';int v=minimax(!max,depth+1);board[i]=' ';best=max?Math.max(best,v):Math.min(best,v);}
        return best;
    }
}
