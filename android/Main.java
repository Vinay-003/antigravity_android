package dev.phone.agn;
import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import java.io.*;
import java.net.*;
import java.util.*;
import org.json.JSONObject;

public class Main extends Activity {
 WebView web;TextView status;Linux linux;volatile Process server;String origin;
 public void onCreate(Bundle b){
  super.onCreate(b);linux=new Linux(this);
  LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setBackgroundColor(0xff141518);
  status=new TextView(this);status.setTextColor(0xffa3edce);status.setPadding(32,25,32,25);status.setText("Starting Antigravity…");box.addView(status);
  web=new WebView(this);box.addView(web,new LinearLayout.LayoutParams(-1,0,1));setContentView(box);
  WebSettings settings=web.getSettings();settings.setJavaScriptEnabled(true);settings.setDomStorageEnabled(true);settings.setAllowFileAccess(false);settings.setAllowContentAccess(false);
  web.setWebViewClient(new WebViewClient(){
    public boolean shouldOverrideUrlLoading(WebView w,WebResourceRequest req){
     Uri u=req.getUrl();if(u.toString().startsWith(origin+"/"))return false;
     if(req.isForMainFrame()&&"https".equals(u.getScheme()))try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception ignored){}
     return true;
    }
  });
  status.setOnClickListener(v->choose());
  launch();
 }
 void choose(){
  if(!Environment.isExternalStorageManager()){startActivity(new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,Uri.parse("package:"+getPackageName())));return;}
  new AlertDialog.Builder(this).setTitle("Workspace at /phone").setItems(new String[]{"Internal storage","Choose one folder","Private workspace","Test shared storage"},(d,i)->{
    if(i==1){startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE),1);return;}
    if(i==3){testStorage();return;}
    getPreferences(0).edit().putString("folder",i==0?"/":"").apply();recreate();
  }).setNegativeButton("Cancel",null).show();
 }
 void testStorage(){
  if(!getPreferences(0).getString("folder","").equals("/")){Toast.makeText(this,"Choose Internal storage first",1).show();return;}
  new Thread(()->{
   String result;
   try{
    File root=Environment.getExternalStorageDirectory();
    File folder=new File(root,"Documents/AGY-Test");
    if(!folder.isDirectory()&&!folder.mkdirs())throw new IOException("Test folder unavailable");
    File tmp=File.createTempFile("hub-test-", ".txt",folder);
    try{
     String x="Documents/AGY-Test/"+tmp.getName();
     Process p=linux.start(root,"/bin/bash","-ec","test -d Movies && test -d Download && test -d DCIM || exit 2; echo mounted > "+x+"; grep -q mounted "+x+"; echo updated > "+x);
     if(p.waitFor()!=0||!new String(java.nio.file.Files.readAllBytes(tmp.toPath())).trim().equals("updated"))throw new IOException("Mount check failed");
    }finally{java.nio.file.Files.delete(tmp.toPath());}
    result="Passed · Movies, Download and DCIM visible. Temporary file written, read, updated and deleted.";
   }catch(Exception e){result=e.toString();}
   String message=result;runOnUiThread(()->new AlertDialog.Builder(this).setMessage(message).setPositiveButton("OK",null).show());
  }).start();
 }
 public void onActivityResult(int c,int r,Intent data){
  super.onActivityResult(c,r,data);if(r!=RESULT_OK||data==null)return;
  try{String id=android.provider.DocumentsContract.getTreeDocumentId(data.getData());if(!id.startsWith("primary:"))throw new Exception();
   String name=Folder.checked(id.substring(8));getPreferences(0).edit().putString("folder",name).apply();recreate();
  }catch(Exception e){Toast.makeText(this,"Select a folder in internal storage",1).show();}
 }
 void launch(){
  new Thread(()->{try{
   linux.prepare();
   File folder=new File(getFilesDir(),"workspace");folder.mkdirs();String label="Private workspace";
   String name=getPreferences(0).getString("folder","");
   if(!name.isEmpty()&&Environment.isExternalStorageManager()){File f=name.equals("/")?Environment.getExternalStorageDirectory():new File(Environment.getExternalStorageDirectory(),name);if(f.isDirectory()){folder=f;label=name.equals("/")?"Internal storage":name;}}
   int port;try(ServerSocket s=new ServerSocket(0,1,InetAddress.getByName("127.0.0.1"))){port=s.getLocalPort();}
   origin="http://127.0.0.1:"+port;
   server=linux.start(folder,"/bin/language_server","--standalone","--override_ide_name","antigravity","--subclient_type","hub","--override_ide_version","2.43.1","--override_user_agent_name","antigravity","--http_server_port",String.valueOf(port),"--app_data_dir","antigravity","--api_server_url","https://generativelanguage.googleapis.com","--cloud_code_endpoint","https://daily-cloudcode-pa.googleapis.com","--enable_sidecars","--exit_on_stdin_close");
   Process p=server;
   new Thread(()->{try{while(p.getInputStream().read(new byte[8192])!=-1){}}catch(Exception ignored){}}).start();
   for(int i=0;i<120;i++){
    if(isDestroyed()){p.destroy();return;}
    if(!p.isAlive())throw new IOException("Server stopped "+p.exitValue());
    HttpURLConnection h=(HttpURLConnection)new URL(origin+"/auth/mint").openConnection(Proxy.NO_PROXY);
    h.setInstanceFollowRedirects(false);h.setRequestMethod("POST");h.setRequestProperty("x-codeium-csrf-token",linux.secret);h.setRequestProperty("Content-Type","application/json");h.setConnectTimeout(500);h.setReadTimeout(2000);
    try{
     int rc=h.getResponseCode();if(rc!=200)throw new IOException("Bootstrap "+rc);
     String token=new JSONObject(new BufferedReader(new InputStreamReader(h.getInputStream())).readLine()).getString("bootstrapToken");
     String title=label+"  ·  /phone   ▾";
     runOnUiThread(()->{status.setText(title);web.loadUrl(origin+"/#t="+Uri.encode(token));});return;
    }catch(ConnectException e){Thread.sleep(250);}finally{h.disconnect();}
   }throw new IOException("Timeout");
  }catch(Exception e){runOnUiThread(()->status.setText(e.toString()));}}).start();
 }
 protected void onDestroy(){if(server!=null){try{server.getOutputStream().close();}catch(Exception ignored){}server.destroy();}web.destroy();super.onDestroy();}
}
