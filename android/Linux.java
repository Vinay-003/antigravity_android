package dev.phone.agn;
import java.util.*;
import java.util.zip.*;
import java.io.*;
import android.content.Context;
import android.system.Os;

class Linux {
 final String secret=UUID.randomUUID().toString();
 final File root;
 final Context app;
 Linux(Context c){app=c;root=new File(c.getFilesDir(),"runtime");}
 void prepare()throws Exception{
   if(new File(root,"ok2").exists())return;
   for(String s:"root root/.gemini tmp proc sys dev phone tools tools/bin usr".split(" "))new File(root,s).mkdirs();
   try(ZipInputStream z=new ZipInputStream(app.getAssets().open("linux.zip"))){
     ZipEntry e; byte[] b=new byte[131072];
     while((e=z.getNextEntry())!=null){
       if(e.isDirectory())continue;
       File f=new File(root,e.getName());
       if(!f.getCanonicalPath().startsWith(root+"/"))throw new IOException();
       f.getParentFile().mkdirs();
       try(FileOutputStream out=new FileOutputStream(f)){int n;while((n=z.read(b))>0)out.write(b,0,n);}
       f.setExecutable(true,true);
     }
   }
   for(String name:"sh ls cat grep find sed head tail sort wc mkdir mv cp rm touch env id uname pwd date sleep cut tr echo stat du df which xargs tee tar gzip unzip sha256sum awk chmod basename dirname readlink realpath test diff vi ln rmdir printf".split(" ")){
      File f=new File(root,"bin/"+name);if(!f.exists())Os.symlink("busybox",f.toString());
   }
   if(!new File(root,"usr/bin").exists())Os.symlink("../bin",root+"/usr/bin");
   java.nio.file.Files.write(new File(root,"root/.gemini/GEMINI.md").toPath(),"You are on Android. Work in /phone, the user's real selected folder. Never modify other folders except /tools for shared dependencies. Ask before deleting or replacing media. This runtime provides bash and BusyBox.".getBytes());
   new File(root,"ok2").createNewFile();
 }
 Process start(File folder,String...cmd)throws Exception{
   String h=root+"/host";
   List<String> args=new ArrayList<>(Arrays.asList(h+"/proot","-0","-r",root.toString(),"-b","/dev","-b","/proc","-b","/sys","-b",folder.getCanonicalPath()+":/phone","-w","/phone","/bin/env","-i","HOME=/root","USER=root","PATH=/tools/bin:/bin","SHELL=/bin/bash","TERM=dumb","TMPDIR=/tmp","LANG=C.UTF-8","SSL_CERT_FILE=/etc/ssl/certs/ca-certificates.crt","GOMAXPROCS=4","ANTIGRAVITY_SERVER_CSRF_TOKEN="+secret,"AGY_REQUIRE_AUTHENTICATED_UI_BOOTSTRAP=1"));
   args.addAll(Arrays.asList(cmd));
   ProcessBuilder p=new ProcessBuilder(args).directory(root);
   p.environment().put("LD_LIBRARY_PATH",h);
   p.environment().put("PROOT_TMP_DIR",root+"/tmp");
   p.environment().put("PROOT_LOADER",h+"/loader");
   p.environment().put("PROOT_NO_SECCOMP","1");
   p.redirectErrorStream(true);
   return p.start();
 }
}
