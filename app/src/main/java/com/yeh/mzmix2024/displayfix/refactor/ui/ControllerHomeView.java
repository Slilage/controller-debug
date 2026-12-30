package com.yeh.mzmix2024.displayfix.refactor.ui;
import android.animation.ValueAnimator;import android.content.Context;import android.graphics.*;
import android.graphics.drawable.GradientDrawable;import android.view.*;import android.widget.*;
import java.util.function.IntConsumer;
/** White liquid-glass controller tuning: bus current limit only.
 *  DIS 0xA6, 40-120A. Elegant, aligned fixed-slot numbers,
 *  spring entrance, gloss sweep, press rebound, linear number move. */
public final class ControllerHomeView extends ScrollView{
 public final TextView statusView,connectLabel,readLabel,writeLabel,vehicleStatusView;
 public final View connectButton,readButton,writeButton;
 public final LinearLayout riskRow;
 public final SliderView slider;
 private final TextView currentView,targetView,riskText;
 private GlassPanel card;private boolean liveState,riskConfirmed;
 private float shownCurrent=-1,shownTarget=85;
 public ControllerHomeView(Context c){super(c);setFillViewport(true);
  GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
   new int[]{Color.rgb(248,249,251),Color.rgb(236,239,244)});setBackground(bg);
  LinearLayout root=new LinearLayout(c);root.setOrientation(LinearLayout.VERTICAL);
  root.setPadding(dp(22),dp(28),dp(22),dp(20));addView(root,new LayoutParams(-1,-2));
  LinearLayout header=row(c);
  TextView mark=text(c,"MZ MIX 2024",15,Theme.GREY);mark.setLetterSpacing(0.3f);
  header.addView(mark,new LinearLayout.LayoutParams(0,-2,1f));
  TextView mcu=text(c,"MCU",15,Theme.DIM);mcu.setLetterSpacing(0.22f);header.addView(mcu);
  root.addView(header);
  TextView title=text(c,"控制器调试",40,Theme.INK);title.setPadding(0,dp(10),0,0);root.addView(title);
  TextView sub=text(c,"电机控制器 · 母线限流",17,Theme.GREY);sub.setPadding(0,dp(6),0,0);root.addView(sub);
  card=new GlassPanel(c);card.setPadding(dp(20),dp(18),dp(20),dp(16));
  LinearLayout.LayoutParams clp=new LinearLayout.LayoutParams(-1,-2);clp.setMargins(0,dp(18),0,0);
  card.setLayoutParams(clp);root.addView(card);
  LinearLayout sr=row(c);
  TextView st=text(c,"当前母线限流",16,Theme.GREY);sr.addView(st,new LinearLayout.LayoutParams(0,-2,1f));
  vehicleStatusView=text(c,"未连接",14,Theme.DIM);sr.addView(vehicleStatusView);card.addView(sr);
  currentView=text(c,"-- A",64,Theme.INK);currentView.setGravity(Gravity.CENTER);
  currentView.setPadding(0,dp(8),0,dp(2));card.addView(currentView);
  card.addView(hair(c));
  TextView tt=text(c,"目标母线限流",16,Theme.GREY);tt.setPadding(0,dp(10),0,0);card.addView(tt);
  targetView=text(c,"85 A",64,Theme.INK);targetView.setGravity(Gravity.CENTER);
  targetView.setPadding(0,dp(4),0,0);card.addView(targetView);
  slider=new SliderView(c);card.addView(slider,new LinearLayout.LayoutParams(-1,dp(76)));
  slider.setOnValue(v->{animateTarget(v);updateRiskVisibility();});
  LinearLayout scale=row(c);
  scale.addView(text(c,"40A",14,Theme.DIM),new LinearLayout.LayoutParams(0,-2,1f));
  TextView mid=text(c,"85A",14,Theme.DIM);mid.setGravity(Gravity.CENTER);
  scale.addView(mid,new LinearLayout.LayoutParams(0,-2,1f));
  TextView end=text(c,"120A",14,Theme.DIM);end.setGravity(Gravity.END);
  scale.addView(end,new LinearLayout.LayoutParams(0,-2,1f));card.addView(scale);
  TextView note=text(c,"40–85A 公开验证区间 · DIS 0xA6 直写回读",14,Theme.GREY);
  note.setGravity(Gravity.CENTER);note.setPadding(0,dp(12),0,0);card.addView(note);
  // Risk confirm row, only above 85A (original page rule).
  riskRow=row(c);riskRow.setPadding(dp(14),dp(12),dp(14),dp(12));
  GradientDrawable rg=new GradientDrawable();rg.setCornerRadius(dp(18));
  rg.setColor(Color.rgb(255,251,235));rg.setStroke(Math.max(1,dp(1)),Color.rgb(232,220,180));
  riskRow.setBackground(rg);
  riskText=text(c,"○  超过 85A，我确认高值风险",16,Theme.INK);
  riskRow.addView(riskText,new LinearLayout.LayoutParams(0,-2,1f));
  riskRow.setClickable(true);
  riskRow.setOnClickListener(v->{riskConfirmed=!riskConfirmed;refreshRisk();press(v);});
  LinearLayout.LayoutParams rlp=new LinearLayout.LayoutParams(-1,-2);rlp.setMargins(0,dp(14),0,0);
  riskRow.setLayoutParams(rlp);riskRow.setVisibility(GONE);root.addView(riskRow);
  statusView=text(c,"请扫描并连接 MZ MIX 2024",17,Theme.INK);statusView.setGravity(Gravity.CENTER);
  statusView.setPadding(0,dp(14),0,dp(12));root.addView(statusView);
  connectLabel=button(c,"连接车辆  →",true);connectButton=connectLabel;root.addView(connectButton);
  LinearLayout br=row(c);LinearLayout.LayoutParams blp=new LinearLayout.LayoutParams(-1,-2);
  blp.setMargins(0,dp(12),0,0);br.setLayoutParams(blp);
  readLabel=button(c,"读取当前值",false);readButton=readLabel;
  writeLabel=button(c,"写入并回读",true);writeButton=writeLabel;
  br.addView(readButton,new LinearLayout.LayoutParams(0,dp(60),1f));
  View gap=new View(c);br.addView(gap,new LinearLayout.LayoutParams(dp(12),1));
  br.addView(writeButton,new LinearLayout.LayoutParams(0,dp(60),1f));root.addView(br);
  // Unopened items from original page, shown honestly.
  GlassPanel info=new GlassPanel(c);info.setPadding(dp(20),dp(14),dp(20),dp(14));
  LinearLayout.LayoutParams ilp=new LinearLayout.LayoutParams(-1,-2);ilp.setMargins(0,dp(16),0,0);
  info.setLayoutParams(ilp);root.addView(info);
  info.addView(infoRow(c,"相线电流","未开放"));info.addView(hair(c));
  info.addView(infoRow(c,"弱磁","未开放"));info.addView(hair(c));
  info.addView(infoRow(c,"电机自学习 / 正反转","未开放"));
  TextView foot=text(c,"写入前确认车辆静止 · P 档 · 非充电",14,Theme.DIM);
  foot.setGravity(Gravity.CENTER);foot.setPadding(0,dp(14),0,0);root.addView(foot);
  entrance(header,0);entrance(title,1);entrance(sub,2);entrance(card,3);
  entrance(statusView,5);entrance(connectButton,6);entrance(br,7);entrance(info,8);
  postDelayed(()->card.sweepGloss(),420);}
 private View infoRow(Context c,String a,String b){LinearLayout r=row(c);r.setPadding(0,dp(8),0,dp(8));
  r.addView(text(c,a,17,Theme.INK),new LinearLayout.LayoutParams(0,-2,1f));
  r.addView(text(c,b,15,Theme.DIM));return r;}
 private TextView button(Context c,String label,boolean dark){
  TextView t=text(c,label,19,dark?Color.WHITE:Theme.INK);t.setGravity(Gravity.CENTER);
  GradientDrawable g=new GradientDrawable();g.setCornerRadius(dp(999));
  if(dark)g.setColor(Theme.INK);else{g.setColor(Color.WHITE);g.setStroke(Math.max(1,dp(1)),Theme.LINE);}
  t.setBackground(g);t.setClickable(true);t.setFocusable(true);
  t.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(64)));
  t.setOnTouchListener((v,e)->{if(e.getAction()==MotionEvent.ACTION_DOWN)pressDown(v);
   else if(e.getAction()==MotionEvent.ACTION_UP||e.getAction()==MotionEvent.ACTION_CANCEL)pressUp(v);
   return false;});return t;}
 private void press(View v){pressDown(v);v.postDelayed(()->pressUp(v),90);}
 private void pressDown(View v){v.animate().scaleX(0.98f).scaleY(0.95f).setDuration(140)
  .setInterpolator(Motion.EASE_OUT_EXPO).start();}
 private void pressUp(View v){v.animate().scaleX(1).scaleY(1).setDuration(560)
  .setInterpolator(Motion.SPRING).start();}
 public int target(){return slider.value();}
 public boolean riskOk(){return target()<=85||riskConfirmed;}
 private void updateRiskVisibility(){
  boolean show=target()>85;
  if(show&&riskRow.getVisibility()!=VISIBLE){riskRow.setVisibility(VISIBLE);
   riskRow.setAlpha(0);riskRow.setTranslationY(dp(8));
   riskRow.animate().alpha(1).translationY(0).setDuration(360)
    .setInterpolator(Motion.SPRING_SOFT).start();}
  else if(!show)riskRow.setVisibility(GONE);}
 private void refreshRisk(){riskText.setText(riskConfirmed
  ?"●  超过 85A，我确认高值风险":"○  超过 85A，我确认高值风险");}
 public void setCurrent(int amps){
  float from=shownCurrent<0?amps:shownCurrent;shownCurrent=amps;
  ValueAnimator a=ValueAnimator.ofFloat(from,amps);a.setDuration(420);
  a.setInterpolator(Motion.EASE_OUT_EXPO);
  a.addUpdateListener(x->currentView.setText(Math.round((float)x.getAnimatedValue())+" A"));a.start();
  slider.setValueAnimated(amps);}
 private void animateTarget(int v){
  float from=shownTarget;shownTarget=v;
  ValueAnimator a=ValueAnimator.ofFloat(from,v);a.setDuration(240);
  a.setInterpolator(Motion.EASE_OUT_EXPO);
  a.addUpdateListener(x->targetView.setText(Math.round((float)x.getAnimatedValue())+" A"));a.start();}
 public void setVehicleStatus(String s){
  if(s.equals(vehicleStatusView.getText().toString()))return;
  vehicleStatusView.animate().alpha(0).translationY(dp(3)).setDuration(120)
   .withEndAction(()->{vehicleStatusView.setText(s);vehicleStatusView.setTranslationY(-dp(3));
    vehicleStatusView.animate().alpha(1).translationY(0).setDuration(280)
     .setInterpolator(Motion.EASE_OUT_EXPO).start();}).start();}
 public void setLive(boolean live){
  if(live&&!liveState){card.sweepGloss();
   card.animate().scaleX(1.006f).scaleY(1.006f).setDuration(180)
    .setInterpolator(Motion.EASE_OUT_EXPO)
    .withEndAction(()->card.animate().scaleX(1).scaleY(1).setDuration(520)
     .setInterpolator(Motion.SPRING).start()).start();}
  liveState=live;}
 public void setStatus(String s){if(s.equals(statusView.getText().toString()))return;
  statusView.animate().alpha(0).translationY(dp(4)).setDuration(130).withEndAction(()->{
   statusView.setText(s);statusView.setTranslationY(-dp(4));
   statusView.animate().alpha(1).translationY(0).setDuration(300)
    .setInterpolator(Motion.EASE_OUT_EXPO).start();}).start();}
 private void entrance(View v,int i){v.setAlpha(0);v.setTranslationY(dp(18));
  v.setScaleX(0.985f);v.setScaleY(0.985f);
  v.animate().alpha(1).translationY(0).scaleX(1).scaleY(1)
   .setStartDelay(60L+i*65).setDuration(640).setInterpolator(Motion.SPRING_SOFT).start();}
 private View hair(Context c){View v=new View(c);v.setBackgroundColor(Theme.LINE);
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,Math.max(1,dp(1)));
  lp.setMargins(0,dp(8),0,dp(2));v.setLayoutParams(lp);return v;}
 private LinearLayout row(Context c){LinearLayout r=new LinearLayout(c);
  r.setOrientation(LinearLayout.HORIZONTAL);r.setGravity(Gravity.CENTER_VERTICAL);return r;}
 private TextView text(Context c,String v,int sp,int color){TextView t=new TextView(c);
  t.setText(v);t.setTextSize(sp);t.setTextColor(color);t.setTypeface(Theme.font(c));
  t.setIncludeFontPadding(false);return t;}
 private int dp(int v){return Math.round(v*getResources().getDisplayMetrics().density);}
 /** Custom slider: thick track, 85A verified-zone mark, spring thumb. */
 public static final class SliderView extends View{
  private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
  private int value=85;private float shown=85,thumbScale=1f;
  private IntConsumer listener;private ValueAnimator anim;
  SliderView(Context c){super(c);setClickable(true);}
  void setOnValue(IntConsumer l){listener=l;}
  int value(){return value;}
  void setValueAnimated(int v){value=Math.max(40,Math.min(120,v));
   if(listener!=null)listener.accept(value);
   if(anim!=null)anim.cancel();
   anim=ValueAnimator.ofFloat(shown,value);anim.setDuration(520);
   anim.setInterpolator(Motion.SPRING_SOFT);
   anim.addUpdateListener(a->{shown=(float)a.getAnimatedValue();invalidate();});anim.start();}
  private float xFor(float v){float pad=dp(26);return pad+(getWidth()-2*pad)*(v-40)/80f;}
  private int valueFor(float x){float pad=dp(26);
   float f=(x-pad)/Math.max(1,getWidth()-2*pad);
   return Math.max(40,Math.min(120,Math.round(40+f*80)));}
  public boolean onTouchEvent(MotionEvent e){
   if(e.getAction()==MotionEvent.ACTION_DOWN||e.getAction()==MotionEvent.ACTION_MOVE){
    int v=valueFor(e.getX());
    if(e.getAction()==MotionEvent.ACTION_DOWN){
     ValueAnimator s=ValueAnimator.ofFloat(thumbScale,1.18f);s.setDuration(160);
     s.setInterpolator(Motion.EASE_OUT_EXPO);
     s.addUpdateListener(a->{thumbScale=(float)a.getAnimatedValue();invalidate();});s.start();}
    if(v!=value){value=v;shown=v;if(listener!=null)listener.accept(v);invalidate();}
    getParent().requestDisallowInterceptTouchEvent(true);return true;}
   if(e.getAction()==MotionEvent.ACTION_UP||e.getAction()==MotionEvent.ACTION_CANCEL){
    ValueAnimator s=ValueAnimator.ofFloat(thumbScale,1f);s.setDuration(520);
    s.setInterpolator(Motion.SPRING);
    s.addUpdateListener(a->{thumbScale=(float)a.getAnimatedValue();invalidate();});s.start();
    performClick();return true;}
   return super.onTouchEvent(e);}
  public boolean performClick(){super.performClick();return true;}
  protected void onDraw(Canvas cv){float cy=getHeight()/2f;
   float x0=xFor(40),x1=xFor(120),x85=xFor(85),xt=xFor(shown);
   p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
   p.setColor(Theme.LINE);p.setStrokeWidth(dp(10));cv.drawLine(x0,cy,x1,cy,p);
   p.setColor(Color.rgb(198,205,216));cv.drawLine(x0,cy,x85,cy,p);
   p.setColor(Theme.INK);cv.drawLine(x0,cy,xt,cy,p);
   // 85A mark
   p.setStrokeWidth(dp(3));p.setColor(Theme.GREY);
   cv.drawLine(x85,cy-dp(13),x85,cy+dp(13),p);
   // thumb: white knob, black ring
   p.setStyle(Paint.Style.FILL);p.setColor(Color.WHITE);
   cv.drawCircle(xt,cy,dp(17)*thumbScale,p);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(4));p.setColor(Theme.INK);
   cv.drawCircle(xt,cy,dp(17)*thumbScale,p);
   p.setStyle(Paint.Style.FILL);cv.drawCircle(xt,cy,dp(4)*thumbScale,p);}
  private int dp(int v){return Math.round(v*getResources().getDisplayMetrics().density);}}
}
