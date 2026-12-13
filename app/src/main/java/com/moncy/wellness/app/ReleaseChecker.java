package com.moncy.wellness.app;
import java.io.*;
import java.net.*;
import org.json.*;
final class ReleaseChecker {
 static final class Result {final String message,apk;final boolean error;Result(String m,String a,boolean e){message=m;apk=a;error=e;}}
 static int compare(String a,String b){String[] x=a.replaceFirst("^v","").split("\\."),y=b.replaceFirst("^v","").split("\\.");for(int i=0;i<3;i++){int q=Integer.compare(Integer.parseInt(x[i]),Integer.parseInt(y[i]));if(q!=0)return q;}return 0;}
 static Result check(String repo,String installed){HttpURLConnection conn=null;try{
 conn=(HttpURLConnection)new URL("https://api.github.com/repos/"+repo+"/releases/latest").openConnection();conn.setConnectTimeout(10000);conn.setReadTimeout(10000);conn.setInstanceFollowRedirects(false);conn.setRequestProperty("Accept","application/vnd.github+json");conn.setRequestProperty("User-Agent","MoncyWellnessAndroid");
 int status=conn.getResponseCode();if(status==404)return new Result("Installed: "+installed+"\nNo stable release has been published yet.",null,false);if(status!=200)throw new IOException("HTTP "+status);
 ByteArrayOutputStream buf=new ByteArrayOutputStream();try(InputStream in=conn.getInputStream()){byte[] chunk=new byte[4096];int n;while((n=in.read(chunk))!=-1){if(buf.size()+n>1000000)throw new IOException("Response too large");buf.write(chunk,0,n);}}
 JSONObject release=new JSONObject(buf.toString("UTF-8"));String tag=release.optString("tag_name");if(!tag.matches("v?[0-9]{1,8}\\.[0-9]{1,8}\\.[0-9]{1,8}")||release.optBoolean("draft")||release.optBoolean("prerelease"))throw new IOException("Unsupported release");
 if(compare(tag,installed)<=0)return new Result("Installed: "+installed+"\nYou are running the latest stable version.",null,false);
 JSONArray assets=release.getJSONArray("assets");String apk=null;for(int i=0;i<assets.length();i++){JSONObject a=assets.getJSONObject(i);if(!a.optString("name").equals("Moncy-Wellness.apk"))continue;String expected="https://github.com/"+repo+"/releases/download/"+tag+"/Moncy-Wellness.apk";if(expected.equals(a.optString("browser_download_url")))apk=expected;}
 if(apk==null)return new Result("Version "+tag+" is published, but no approved Android APK was found.",null,true);
 String body=release.optString("body","");if(body.length()>1500)body=body.substring(0,1500)+"…";
 return new Result("Installed: "+installed+"\nAvailable: "+tag+"\n\n"+body+"\n\nAndroid will verify the APK signature. Save your unfinished work first.",apk,false);
 }catch(Exception e){return new Result("Unable to check updates. Check your connection and try again.",null,true);}finally{if(conn!=null)conn.disconnect();}}
}