package com.moncy.wellness.app;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;
final class PremiumHome extends FrameLayout {
 interface Actions{void open(String destination);void theme(boolean space);}
 private final Actions actions; private boolean space;private LinearLayout col;private TextView greeting,date;private Hero hero;
 PremiumHome(Context c,boolean s,Actions a){super(c);actions=a;space=s;build();}
 static int color(String x){return Color.parseColor(x);}
 int dp(float x){return Math.round(x*getResources().getDisplayMetrics().density);}
 String ink(){return space?"#EAE5FF":"#F7DDD0";}String muted(){return space?"#B5BDD9":"#CDB0BE";}String accent(){return space?"#C7BAF5":"#E8B393";}String tile(){return space?"#222A42":"#352332";}String edge(){return space?"#3C4563":"#614052";}
 static GradientDrawable surface(String fill,String line,int radius){GradientDrawable g=new GradientDrawable();g.setColor(color(fill));g.setCornerRadius(radius);g.setStroke(1,color(line));return g;}
 private GradientDrawable gradient(String a,String b,int radius){GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{color(a),color(b)});g.setCornerRadius(dp(radius));return g;}
 TextView text(String s,int size,String color,boolean serif){TextView v=new TextView(getContext());v.setText(s);v.setTextSize(size);v.setTextColor(color(color));if(serif)v.setTypeface(Typeface.create("serif",Typeface.NORMAL));return v;}
 void setSpace(boolean s){space=s;build();}
 void refreshGreeting(){if(greeting==null)return;int h=Calendar.getInstance().get(Calendar.HOUR_OF_DAY);greeting.setText((h<12?"Good morning":h<17?"Good afternoon":h<21?"Good evening":"Good night")+",\nMoncy darling.");date.setText(new SimpleDateFormat("EEEE, d MMMM",Locale.getDefault()).format(new Date()));}
 private LinearLayout.LayoutParams lp(int width,int height,int top){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(width,height);p.topMargin=dp(top);return p;}
 private void build(){
 removeAllViews();setBackground(gradient(space?"#111628":"#20131F",space?"#1C2337":"#2C1928",0));
 ScrollView scroll=new ScrollView(getContext());scroll.setFillViewport(true);scroll.setVerticalScrollBarEnabled(false);addView(scroll,new LayoutParams(-1,-1));
 col=new LinearLayout(getContext());col.setOrientation(LinearLayout.VERTICAL);col.setPadding(dp(18),dp(12),dp(18),dp(24));scroll.addView(col,new ScrollView.LayoutParams(-1,-2));
 LinearLayout eyebrow=new LinearLayout(getContext());eyebrow.setGravity(Gravity.CENTER_VERTICAL);date=text("",12,muted(),false);eyebrow.addView(date,new LinearLayout.LayoutParams(0,-2,1));TextView switcher=text(space?"☾  SPACE  ▾":"✿  BLOOM  ▾",12,accent(),false);switcher.setGravity(Gravity.CENTER);switcher.setPadding(dp(12),dp(8),dp(12),dp(8));switcher.setBackground(surface(tile(),edge(),dp(20)));switcher.setOnClickListener(v->{v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);actions.theme(!space);});eyebrow.addView(switcher);col.addView(eyebrow);
 greeting=text("",32,ink(),true);greeting.setLineSpacing(0,1.05f);col.addView(greeting,lp(-1,-2,14));refreshGreeting();
 TextView intro=text("Welcome to your inner universe.",14,muted(),false);col.addView(intro,lp(-1,-2,6));
 hero=new Hero(getContext(),space);hero.setContentDescription(space?"Illustration of a cat under a moon and stars":"Illustration of a sleeping cat among tulips");col.addView(hero,lp(-1,dp(185),19));
 TextView under=text(space?"The stars have room for all of you.":"You are allowed to bloom slowly.",15,accent(),true);under.setGravity(Gravity.CENTER);under.setPadding(0,dp(8),0,dp(3));col.addView(under);
 LinearLayout section=new LinearLayout(getContext());section.setGravity(Gravity.CENTER_VERTICAL);TextView today=text("Your little rituals",22,ink(),true);section.addView(today,new LinearLayout.LayoutParams(0,-2,1));TextView open=text("View shared home ›",12,accent(),false);open.setPadding(dp(4),dp(10),0,dp(10));open.setOnClickListener(v->actions.open("home"));section.addView(open);col.addView(section,lp(-1,-2,15));
 LinearLayout pair=new LinearLayout(getContext());pair.setBaselineAligned(false);col.addView(pair,lp(-1,-2,10));small(pair,"water","Hydration","Check your water log","health",true);small(pair,"heart","State of mind","Check in with yourself","home",false);
 full("journal","Dear diary","A little space for every thought.","Open my journal","journal");
 LinearLayout pair2=new LinearLayout(getContext());pair2.setBaselineAligned(false);col.addView(pair2,lp(-1,-2,10));small(pair2,"planner","My day","Plan at your own pace","planner",true);small(pair2,"flower","Self care","Find a little comfort","selfcare",false);
 TextView note=text("YOUR PACE · YOUR SPACE · YOUR STORY",10,muted(),false);note.setLetterSpacing(.15f);note.setGravity(Gravity.CENTER);col.addView(note,lp(-1,-2,22));
 }
 private void click(View v,String dest){v.setFocusable(true);v.setOnClickListener(w->{w.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);w.animate().scaleX(.98f).scaleY(.98f).setDuration(80).withEndAction(()->{w.animate().scaleX(1).scaleY(1).setDuration(120).start();actions.open(dest);}).start();});}
 private LinearLayout card(){LinearLayout b=new LinearLayout(getContext());b.setOrientation(LinearLayout.VERTICAL);b.setPadding(dp(13),dp(13),dp(13),dp(13));b.setBackground(surface(tile(),edge(),dp(19)));return b;}
 private void small(LinearLayout parent,String icon,String name,String note,String dest,boolean first){LinearLayout b=card();LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-1,1);if(first)p.rightMargin=dp(9);parent.addView(b,p);ImageView iv=new ImageView(getContext());iv.setImageDrawable(new NavIcon(icon.equals("water")?5:icon.equals("heart")?2:icon.equals("planner")?3:6,color(accent())));b.addView(iv,new LinearLayout.LayoutParams(dp(28),dp(28)));b.addView(text(name,16,ink(),true),lp(-1,-2,8));b.addView(text(note,12,muted(),false),lp(-1,-2,4));click(b,dest);}
 private void full(String icon,String name,String note,String call,String dest){LinearLayout b=card();b.setBackground(gradient(space?"#343454":"#583447",space?"#252C43":"#392634",20));col.addView(b,lp(-1,-2,11));LinearLayout row=new LinearLayout(getContext());row.setGravity(Gravity.CENTER_VERTICAL);ImageView iv=new ImageView(getContext());iv.setImageDrawable(new NavIcon(1,color(accent())));row.addView(iv,new LinearLayout.LayoutParams(dp(34),dp(34)));LinearLayout words=new LinearLayout(getContext());words.setOrientation(LinearLayout.VERTICAL);LinearLayout.LayoutParams wp=new LinearLayout.LayoutParams(0,-2,1);wp.leftMargin=dp(11);row.addView(words,wp);words.addView(text(name,22,ink(),true));words.addView(text(note,12,muted(),false));b.addView(row);TextView button=text(call+"  ›",14,accent(),false);button.setGravity(Gravity.CENTER);button.setPadding(dp(8),dp(10),dp(8),dp(10));button.setBackground(surface(space?"#46466C":"#704B5E",space?"#68678C":"#93677D",dp(13)));b.addView(button,lp(-1,-2,12));click(b,dest);}
 static final class NavIcon extends Drawable{
  final int kind,tint;final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
  NavIcon(int k,int c){kind=k;tint=c;}
  private void line(Canvas c,float... a){Path q=new Path();q.moveTo(a[0],a[1]);for(int i=2;i<a.length;i+=2)q.lineTo(a[i],a[i+1]);c.drawPath(q,p);}
  @Override public void draw(Canvas c){Rect b=getBounds();c.save();c.translate(b.left,b.top);c.scale(b.width()/24f,b.height()/24f);p.setColor(tint);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.55f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
   switch(kind){case 0:line(c,3,11,12,3,21,11);line(c,5,10,5,21,10,21,10,15,14,15,14,21,19,21,19,10);break;
   case 1:c.drawRoundRect(5,3,20,21,2,2,p);line(c,9,3,9,21);line(c,12,8,17,8);line(c,12,12,17,12);break;
   case 2:{Path q=new Path();q.moveTo(12,20);q.cubicTo(1,13,1,5,7,5);q.cubicTo(10,5,12,8,12,8);q.cubicTo(12,8,14,5,17,5);q.cubicTo(23,5,23,13,12,20);c.drawPath(q,p);break;}
   case 3:c.drawRoundRect(3,5,21,21,2,2,p);line(c,3,10,21,10);line(c,8,3,8,7);line(c,16,3,16,7);line(c,8,15,10,17,15,13);break;
   case 4:p.setStyle(Paint.Style.FILL);for(int i=0;i<3;i++)c.drawCircle(5+7*i,12,1.7f,p);break;
   case 5:{Path q=new Path();q.moveTo(12,2);q.cubicTo(10,7,4,12,4,15);q.cubicTo(4,25,20,25,20,15);q.cubicTo(20,12,14,7,12,2);c.drawPath(q,p);break;}
   default:for(int i=0;i<5;i++){c.save();c.rotate(i*72,12,12);c.drawOval(9,3,15,11,p);c.restore();}c.drawCircle(12,12,2,p);
   }c.restore();}
  @Override public void setAlpha(int a){p.setAlpha(a);}@Override public void setColorFilter(ColorFilter f){p.setColorFilter(f);}@Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
  @Override public int getIntrinsicWidth(){return 24;}@Override public int getIntrinsicHeight(){return 24;}
 }
 static final class Hero extends View{
  final boolean space;final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);final Random rand=new Random(117);
  Hero(Context c,boolean s){super(c);space=s;setLayerType(View.LAYER_TYPE_SOFTWARE,null);}
  void fill(int color){p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(color);}
  void oval(Canvas c,float x,float y,float rx,float ry,int color){fill(color);c.drawOval(x-rx,y-ry,x+rx,y+ry,p);}
  void stroke(Canvas c,Path q,int color,float width){p.setShader(null);p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(width);p.setStrokeCap(Paint.Cap.ROUND);c.drawPath(q,p);p.setStyle(Paint.Style.FILL);}
  @Override protected void onDraw(Canvas c){super.onDraw(c);c.save();c.scale(getWidth()/360f,getHeight()/185f);Path clip=new Path();clip.addRoundRect(0,0,360,185,22,22,Path.Direction.CW);c.clipPath(clip);
   p.setStyle(Paint.Style.FILL);p.setShader(new LinearGradient(0,0,360,185,new int[]{color(space?"#10172B":"#563448"),color(space?"#323755":"#241928")},null,Shader.TileMode.CLAMP));c.drawRect(0,0,360,185,p);p.setShader(null);
   int glow=color(space?"#B5B9E7":"#D7A786");p.setShader(new RadialGradient(270,55,90,new int[]{glow,0x00ffffff},null,Shader.TileMode.CLAMP));p.setAlpha(55);c.drawCircle(270,55,90,p);p.setAlpha(255);p.setShader(null);
   rand.setSeed(117);for(int i=0;i<45;i++){float x=rand.nextFloat()*360,y=rand.nextFloat()*130;oval(c,x,y,i%7==0?1.6f:.65f,i%7==0?1.6f:.65f,color(space?"#B6BCDE":"#CFA693"));}
   if(space){oval(c,272,49,29,29,color("#D6CDE8"));oval(c,283,40,26,26,color("#2D334D"));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1);p.setColor(color("#717B9D"));c.drawOval(210,18,345,120,p);p.setStyle(Paint.Style.FILL);}else{for(int i=0;i<6;i++){tulip(c,25+i*18,141-(i%3)*13,0.8f+(i%2)*.25f);}for(int i=0;i<4;i++)tulip(c,306+i*13,149-(i%2)*18,.8f);}
   oval(c,197,155,98,20,color(space?"#24273C":"#352333"));oval(c,197,151,92,17,color(space?"#53516D":"#795467"));
   // A hand-drawn sleeping companion, deliberately decorative rather than the live website pet.
   oval(c,202,128,67,28,color("#AF8F80"));oval(c,209,122,60,25,color("#C7AC96"));
   Path tail=new Path();tail.moveTo(250,130);tail.cubicTo(294,118,291,154,247,147);stroke(c,tail,color("#A58578"),12);
   if(space){oval(c,148,110,43,43,color("#727C9E"));oval(c,148,108,39,39,color("#AFB7D4"));oval(c,148,108,35,35,color("#414B68"));}
   int fur=color("#D7BCA2");Path ears=new Path();ears.moveTo(113,102);ears.lineTo(112,75);ears.quadTo(127,77,138,92);ears.lineTo(158,91);ears.quadTo(169,75,182,77);ears.lineTo(179,105);ears.close();fill(fur);c.drawPath(ears,p);
   Path inner=new Path();inner.moveTo(117,83);inner.lineTo(120,96);inner.lineTo(130,94);inner.close();inner.moveTo(176,83);inner.lineTo(166,94);inner.lineTo(176,96);inner.close();fill(color("#B88989"));c.drawPath(inner,p);
   oval(c,147,112,36,27,fur);oval(c,148,123,20,10,color("#E8D0B7"));
   Path eyes=new Path();eyes.moveTo(125,111);eyes.quadTo(132,118,139,111);eyes.moveTo(156,111);eyes.quadTo(163,118,170,111);stroke(c,eyes,color("#755850"),1.7f);
   oval(c,148,118,3,2,color("#AC7778"));Path mouth=new Path();mouth.moveTo(148,120);mouth.quadTo(145,125,142,122);mouth.moveTo(148,120);mouth.quadTo(151,125,154,122);stroke(c,mouth,color("#87645C"),1);
   for(int i=0;i<3;i++){Path whisk=new Path();whisk.moveTo(129,121+i*2);whisk.lineTo(109,117+i*5);whisk.moveTo(165,121+i*2);whisk.lineTo(185,117+i*5);stroke(c,whisk,color("#9A7F72"),.8f);}
   oval(c,171,143,19,8,color("#E1C7AA"));
   c.restore();
  }
  void tulip(Canvas c,float x,float y,float size){c.save();c.translate(x,y);c.scale(size,size);Path stem=new Path();stem.moveTo(0,0);stem.quadTo(-4,-25,0,-49);stroke(c,stem,color("#819486"),2);Path leaf=new Path();leaf.moveTo(0,-11);leaf.quadTo(-20,-14,-16,-32);leaf.quadTo(-1,-27,0,-11);leaf.moveTo(0,-17);leaf.quadTo(18,-20,16,-35);leaf.quadTo(4,-32,0,-17);fill(color("#647E73"));c.drawPath(leaf,p);Path petal=new Path();petal.moveTo(0,-43);petal.cubicTo(-15,-46,-14,-62,-12,-67);petal.quadTo(-5,-63,0,-57);petal.quadTo(7,-64,12,-67);petal.cubicTo(16,-52,9,-43,0,-43);fill(color("#C3889C"));c.drawPath(petal,p);oval(c,0,-56,6,12,color("#E4A8B1"));c.restore();}
 }
}
