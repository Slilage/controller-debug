package com.yeh.mzmix2024.displayfix.refactor.ui;
import com.yeh.mzmix2024.displayfix.refactor.ble.*;
import com.yeh.mzmix2024.displayfix.refactor.session.VehicleSession;
import android.app.Activity;import android.app.AlertDialog;import android.bluetooth.BluetoothAdapter;
import android.content.Intent;import android.os.*;import android.view.WindowManager;import android.widget.FrameLayout;
import java.util.List;
/** Controller debug only: MZ MIX 2024 bus current limit,
 *  DIS board 0x01 register 0xA6, 40-120A. Read on connect,
 *  write cmd 0x02 u16 LE, wait 450ms, independent readback,
 *  success only when readback equals target. Fully offline:
 *  no network permission, no cloud, no update check. */
public final class MainActivity extends Activity implements VehicleSession.Observer{
 private static final int BOARD=0x01,REG=0xA6;
 private VehicleSession session;private ControllerHomeView home;
 private boolean selectionShowing,busy,readOnConnect;
 private final Handler handler=new Handler(Looper.getMainLooper());
 protected void onCreate(Bundle b){super.onCreate(b);
  getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  if(Build.VERSION.SDK_INT>=30){WindowManager.LayoutParams lp=getWindow().getAttributes();
   lp.preferredRefreshRate=120f;getWindow().setAttributes(lp);}
  session=VehicleSession.get(this);home=new ControllerHomeView(this);
  home.connectButton.setOnClickListener(v->onConnect());
  home.readButton.setOnClickListener(v->readCurrent());
  home.writeButton.setOnClickListener(v->writeTarget());
  FrameLayout f=new FrameLayout(this);f.setBackgroundColor(android.graphics.Color.rgb(242,244,247));
  f.addView(home,new FrameLayout.LayoutParams(-1,-1));setContentView(f);
  session.addObserver(this);home.setStatus(session.status());}
 private void onConnect(){if(!BlePermissions.has(this)){requestPermissions(BlePermissions.required(),1);return;}
  if(!session.bluetoothEnabled()){home.setStatus("请开启蓝牙后重试");
   try{startActivityForResult(new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE),2);}catch(Exception ignored){}return;}
  if(session.isAuthenticated()){readCurrent();return;}
  if(session.isConnected()&&session.hasIdentity())session.pairManual();
  else session.manualScan();}
 public void onRequestPermissionsResult(int code,String[] perms,int[] results){
  super.onRequestPermissionsResult(code,perms,results);
  if(BlePermissions.has(this))onConnect();}
 public void onSessionChanged(){runOnUiThread(()->{home.setStatus(session.status());
  home.connectLabel.setText(session.isAuthenticated()?"已连接车辆":"连接车辆  →");
  home.setVehicleStatus(session.isAuthenticated()?"已连接":"未连接");
  home.setLive(session.isAuthenticated());
  maybeShowSelection();
  if(session.isAuthenticated()&&!readOnConnect){readOnConnect=true;readCurrent();}
  if(!session.isAuthenticated())readOnConnect=false;});}
 private void maybeShowSelection(){if(!session.selectionPending()||selectionShowing||isFinishing())return;
  List<VehicleHit> list=session.hits();if(list.isEmpty())return;selectionShowing=true;
  String[] labels=new String[list.size()];
  for(int i=0;i<list.size();i++)labels[i]="MZ MIX 2024\n"+list.get(i).name+"  "+list.get(i).rssi+" dBm";
  new AlertDialog.Builder(this,android.R.style.Theme_Material_Dialog_Alert).setTitle("选择 MZ MIX 2024")
   .setItems(labels,(d,w)->{selectionShowing=false;session.connectHit(list.get(w));})
   .setNegativeButton("取消",(d,w)->selectionShowing=false)
   .setOnDismissListener(d->selectionShowing=false).show();}
 private void readCurrent(){
  if(busy)return;
  if(!session.isAuthenticated()){home.setStatus("请先连接车辆");return;}
  busy=true;home.setStatus("正在读取当前母线限流…");
  session.readRegister(BOARD,REG).whenComplete((fr,e)->runOnUiThread(()->{busy=false;
   if(e==null&&fr!=null&&fr.length>=9){
    int amps=(fr[7]&255)|((fr[8]&255)<<8);
    home.setCurrent(amps);home.setStatus("当前母线限流 "+amps+" A");}
   else home.setStatus("读取失败，请确认车辆通电后重试");}));}
 private void writeTarget(){
  if(busy)return;
  if(!session.isAuthenticated()){home.setStatus("请先连接车辆");return;}
  int target=home.target();
  if(target<40||target>120){home.setStatus("目标需在 40–120A");return;}
  if(!home.riskOk()){home.setStatus("超过 85A，请先确认高值风险");return;}
  busy=true;home.setStatus("正在写入 "+target+" A…");
  session.writeRegister(BOARD,REG,target).whenComplete((fr,e)->{
   handler.postDelayed(()->{
    session.readRegister(BOARD,REG).whenComplete((fr2,e2)->runOnUiThread(()->{busy=false;
     if(e2==null&&fr2!=null&&fr2.length>=9){
      int amps=(fr2[7]&255)|((fr2[8]&255)<<8);
      home.setCurrent(amps);
      home.setStatus(amps==target?"写入成功 · 回读 "+amps+" A"
       :"回读 "+amps+" A，与目标 "+target+" A 不一致");}
     else home.setStatus("写入后回读失败，请重新读取确认");}));
   },450);});}
 protected void onDestroy(){handler.removeCallbacksAndMessages(null);
  if(session!=null)session.removeObserver(this);super.onDestroy();}
}
