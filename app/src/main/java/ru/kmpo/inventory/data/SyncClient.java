package ru.kmpo.inventory.data;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;
public final class SyncClient {
    private static final int MAX=20*1024*1024;
    private SyncClient(){}
    public static JSONObject exchange(String base,String key,JSONObject upload) throws Exception {
        URL url=new URL(base.replaceAll("/+$","")+"/api/v1/inventory");
        if(!"https".equals(url.getProtocol()) && !("http".equals(url.getProtocol()) && ("10.0.2.2".equals(url.getHost())||"127.0.0.1".equals(url.getHost())||"localhost".equals(url.getHost())))) throw new IOException("HTTPS required except emulator/localhost");
        if(url.getUserInfo()!=null||url.getQuery()!=null||url.getRef()!=null) throw new IOException("Invalid endpoint");
        HttpURLConnection c=(HttpURLConnection)url.openConnection();
        try {
            c.setConnectTimeout(6000);c.setReadTimeout(10000);c.setInstanceFollowRedirects(false);
            c.setRequestProperty("Authorization","Bearer "+key);
            c.setRequestProperty("Accept","application/json");
            if(upload!=null){byte[] b=upload.toString().getBytes(StandardCharsets.UTF_8);if(b.length>MAX)throw new IOException("Snapshot too large"); c.setRequestMethod("PUT");c.setDoOutput(true);c.setFixedLengthStreamingMode(b.length);c.setRequestProperty("Content-Type","application/json");try(OutputStream out=c.getOutputStream()){out.write(b);}}
            int code=c.getResponseCode();if(code!=200)throw new IOException("HTTP "+code);
            try(InputStream in=c.getInputStream(); ByteArrayOutputStream out=new ByteArrayOutputStream()) { byte[] buffer=new byte[8192];int n;while((n=in.read(buffer))!=-1){if(out.size()+n>MAX)throw new IOException("Snapshot too large");out.write(buffer,0,n);}return new JSONObject(out.toString("UTF-8")); }
        }finally{c.disconnect();}
    }
}
